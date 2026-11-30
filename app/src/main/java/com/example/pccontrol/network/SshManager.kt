package com.example.pccontrol.network

import android.util.Log
import com.example.pccontrol.model.AuthMethod
import com.example.pccontrol.model.ConnectionConfig
import com.example.pccontrol.ui.screens.FileItem
import com.example.pccontrol.ui.screens.ProcessItem
import com.jcraft.jsch.ChannelExec
import com.jcraft.jsch.ChannelShell
import com.jcraft.jsch.JSch
import com.jcraft.jsch.KeyPair
import com.jcraft.jsch.Session
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.InputStreamReader
import java.io.OutputStream
import java.util.Locale
import java.util.Properties
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

data class AudioState(
    val volume: Float = 0.50f,
    val isMuted: Boolean = false
)

data class LiveMetrics(
    val cpuUsage: Float = 0f,
    val ramUsage: Float = 0f,
    val ramText: String = "",
    val gpuUsage: Float = 0f
)

enum class MediaAction {
    PLAY_PAUSE,
    PREVIOUS,
    NEXT,
    MUTE_TOGGLE,
    VOLUME_UP,
    VOLUME_DOWN,
    SET_VOLUME
}

object SshManager {

    private const val TAG = "SshManager"

    // ---------------------------------------------------------------------
    // Persistent shell state
    // ---------------------------------------------------------------------

    private const val HEADLESS_PREFIX = "conhost.exe --headless "
    private const val SHELL_INIT_TIMEOUT_MS = 8_000L
    private const val SHELL_COMMAND_TIMEOUT_MS = 30_000L
    // cmd.exe's hard limit is 8191 chars per line; stay well below it.
    private const val MAX_SHELL_LINE_LENGTH = 7_500

    /**
     * Run once inside the persistent shell: hides the console window that the shell lives in
     * (and its owner window, which is the Windows Terminal window when Terminal is the default host).
     * Prints "HWND:<handle>" so the result can be checked in Logcat (0 = no console window found).
     */
    private val HIDE_CONSOLE_SCRIPT = """
        Add-Type -Name W -Namespace N -MemberDefinition '[DllImport("kernel32.dll")] public static extern IntPtr GetConsoleWindow(); [DllImport("user32.dll")] public static extern bool ShowWindow(IntPtr h,int c); [DllImport("user32.dll")] public static extern IntPtr GetWindow(IntPtr h,uint c);'
        ${'$'}h = [N.W]::GetConsoleWindow()
        if (${'$'}h -ne [IntPtr]::Zero) {
            [void][N.W]::ShowWindow(${'$'}h, 0)
            ${'$'}o = [N.W]::GetWindow(${'$'}h, 4)
            if (${'$'}o -ne [IntPtr]::Zero) { [void][N.W]::ShowWindow(${'$'}o, 0) }
        }
        "HWND:" + ${'$'}h.ToInt64()
    """.trimIndent()

    /** Thrown when the shell never echoed our marker (e.g. the remote shell is not cmd.exe). */
    private class ShellTimeoutException(message: String) : IOException(message)

    private class ShellConnection(
        val key: String,
        val fingerprint: Int,
        val session: Session,
        val channel: ChannelShell,
        val input: InputStream,
        val output: OutputStream
    ) {
        val mutex = Mutex()
        fun isAlive(): Boolean = session.isConnected && channel.isConnected && !channel.isClosed
    }

    private data class ShellResult(val output: String, val exitCode: Int)

    private val shells = ConcurrentHashMap<String, ShellConnection>()
    private val unsupportedShellKeys: MutableSet<String> = ConcurrentHashMap.newKeySet()
    private val shellCreateLock = Mutex()

    fun isWindowsHost(config: ConnectionConfig): Boolean {
        val osStr = config.os.trim()
        return osStr.isBlank() || osStr.contains("Win", ignoreCase = true)
    }

    init {
        try {
            JSch.setLogger(object : com.jcraft.jsch.Logger {
                override fun isEnabled(level: Int): Boolean = true
                override fun log(level: Int, message: String) {
                    val priority = when (level) {
                        com.jcraft.jsch.Logger.DEBUG -> Log.DEBUG
                        com.jcraft.jsch.Logger.INFO -> Log.INFO
                        com.jcraft.jsch.Logger.WARN -> Log.WARN
                        com.jcraft.jsch.Logger.ERROR -> Log.ERROR
                        else -> Log.VERBOSE
                    }
                    Log.println(priority, "JSch", message)
                }
            })
            Log.d(TAG, "Registered JSch internal logger to Logcat under tag 'JSch'")
        } catch (e: Exception) {
            Log.w(TAG, "Failed to register JSch logger: ${e.message}")
        }
    }

    // ---------------------------------------------------------------------
    // PowerShell helpers
    // ---------------------------------------------------------------------

    fun encodePowerShellCommand(script: String): String {
        val bytes = script.toByteArray(Charsets.UTF_16LE)
        return android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)
    }

    /**
     * Builds a command that runs the given PowerShell script with NO visible window.
     *
     * "conhost.exe --headless" (Windows 10 1809+ / Windows 11) starts the console
     * application without ever creating a console window, so there is no flash
     * (unlike -WindowStyle Hidden, which hides the window only after it appears).
     *
     * When the command is sent through the persistent shell, the prefix is stripped
     * (see [executeOnPersistentShell]) because the shell already owns a console that
     * the child process simply inherits.
     */
    private fun hiddenPowerShell(script: String): String {
        val encoded = encodePowerShellCommand(script)
        return HEADLESS_PREFIX + "powershell.exe -NoProfile -NonInteractive " +
                "-ExecutionPolicy Bypass -EncodedCommand $encoded"
    }

    private fun sendKeyCommand(keyCode: Int): String =
        hiddenPowerShell("(New-Object -ComObject WScript.Shell).SendKeys([char]$keyCode)")

    private fun setVolumeScript(percent: Int): String =
        "\$w=New-Object -ComObject WScript.Shell; " +
                "1..50 | % { \$w.SendKeys([char]174) }; " +
                "1..${percent / 2} | % { \$w.SendKeys([char]175) }"

    // ---------------------------------------------------------------------
    // Session construction (shared by exec, shell and SFTP)
    // ---------------------------------------------------------------------

    private fun buildSession(config: ConnectionConfig, targetHost: String): Session {
        val userToUse = config.sshUser.ifBlank { "admin" }
        Log.i(TAG, "Target Host: $targetHost | Port: ${config.sshPort} | User: '$userToUse'")
        Log.i(TAG, "Auth Method Selected: ${config.authMethod}")
        Log.i(TAG, "Password Configured: ${config.password.isNotBlank()} (Length: ${config.password.length})")
        Log.i(TAG, "Passphrase Configured: ${config.passphrase.isNotBlank()} (Length: ${config.passphrase.length})")

        val jsch = JSch()

        if (config.authMethod == AuthMethod.PUBLIC_KEY) {
            if (config.publicKeyPathOrContent.isBlank()) {
                Log.w(TAG, "Auth method is PUBLIC_KEY, but publicKeyPathOrContent is BLANK!")
            } else if (config.publicKeyPathOrContent.contains("PRIVATE KEY")) {
                val lines = config.publicKeyPathOrContent.lines().filter { it.isNotBlank() }
                val header = lines.firstOrNull() ?: ""
                val footer = lines.lastOrNull() ?: ""
                Log.i(TAG, "Inline Key Provided: Header='$header', Footer='$footer', Lines=${lines.size}, ByteSize=${config.publicKeyPathOrContent.toByteArray().size}")

                val passBytes = config.passphrase.takeIf { it.isNotBlank() }?.toByteArray()

                try {
                    val keyPair = KeyPair.load(jsch, config.publicKeyPathOrContent.toByteArray(), null)
                    Log.i(TAG, "KeyPair Validation -> KeyType: ${keyPair.getKeyType()}, Encrypted: ${keyPair.isEncrypted}")
                    if (keyPair.isEncrypted) {
                        val decrypted = keyPair.decrypt(passBytes)
                        Log.i(TAG, "KeyPair Decryption with passphrase result: $decrypted")
                    }
                } catch (kpErr: Exception) {
                    Log.e(TAG, "KeyPair pre-validation note/error: ${kpErr.message}", kpErr)
                }

                jsch.addIdentity("custom_key", config.publicKeyPathOrContent.toByteArray(), null, passBytes)
                Log.d(TAG, "Added inline private key identity to JSch")
            } else {
                val passStr = config.passphrase.takeIf { it.isNotBlank() }
                jsch.addIdentity(config.publicKeyPathOrContent, passStr)
                Log.d(TAG, "Added key file path identity to JSch: ${config.publicKeyPathOrContent}")
            }
        }

        val session = jsch.getSession(userToUse, targetHost, config.sshPort)

        if (config.authMethod == AuthMethod.PASSWORD && config.password.isNotBlank()) {
            session.setPassword(config.password)
        }

        val sessionConfig = Properties().apply {
            put("StrictHostKeyChecking", "no")
        }
        session.setConfig(sessionConfig)
        return session
    }

    // ---------------------------------------------------------------------
    // Core SSH execution
    // ---------------------------------------------------------------------

    suspend fun executeCommand(config: ConnectionConfig, command: String): String = withContext(Dispatchers.IO) {
        if (command.isBlank()) return@withContext "Error: Command is empty"
        val targetHost = config.hostAddress.ifBlank { config.localAddress }
        if (targetHost.isBlank()) {
            Log.w(TAG, "No SSH host configured for PC '${config.name}'")
            return@withContext "Error: No host address configured"
        }

        // Windows hosts: reuse one persistent shell (one cmd.exe) instead of one exec channel per command.
        if (isWindowsHost(config) && canUsePersistentShell(command)) {
            val key = shellKey(config, targetHost)
            if (!unsupportedShellKeys.contains(key)) {
                try {
                    return@withContext executeOnPersistentShell(config, targetHost, command)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w(TAG, "Persistent shell failed (${e.message}). Falling back to exec channel.")
                }
            }
        }

        executeViaExecChannel(config, targetHost, command)
    }

    /** Original one-exec-channel-per-command path. Used for Linux hosts and as a fallback. */
    private fun executeViaExecChannel(config: ConnectionConfig, targetHost: String, command: String): String {
        Log.i(TAG, "=== SSH EXEC CONNECTION ATTEMPT START ===")

        var session: Session? = null
        var channel: ChannelExec? = null

        return try {
            session = buildSession(config, targetHost)
            session.connect(7000)
            Log.d(TAG, "SSH Session connected successfully to $targetHost")

            channel = session.openChannel("exec") as ChannelExec
            channel.setCommand(command)

            val inputStream = channel.inputStream
            val errStream = channel.errStream
            channel.connect(5000)
            Log.d(TAG, "SSH Exec channel opened for command: '$command'")

            val reader = BufferedReader(InputStreamReader(inputStream))
            val errReader = BufferedReader(InputStreamReader(errStream))

            val output = StringBuilder()
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                output.append(line).append("\n")
            }

            val errOutput = StringBuilder()
            while (errReader.readLine().also { line = it } != null) {
                errOutput.append(line).append("\n")
            }

            val result = output.toString().trim()
            val errResult = errOutput.toString().trim()

            val finalRes = if (result.isNotEmpty()) result
            else if (errResult.isNotEmpty()) "Error: $errResult"
            else "Command executed successfully (exit code 0)"

            Log.d(TAG, "SSH Execution result for '$command': $finalRes")
            finalRes
        } catch (e: Exception) {
            Log.e(TAG, "SSH connection/execution failed for '$command' on $targetHost: ${e.message}", e)
            "Error: SSH execution failed: ${e.message ?: "connection unavailable"}"
        } finally {
            try {
                channel?.disconnect()
                session?.disconnect()
            } catch (_: Exception) {}
        }
    }

    // ---------------------------------------------------------------------
    // Persistent shell (single cmd.exe per PC)
    // ---------------------------------------------------------------------

    private fun canUsePersistentShell(command: String): Boolean {
        val prepared = command.removePrefix(HEADLESS_PREFIX)
        return !prepared.contains('\n') && !prepared.contains('\r') && prepared.length <= MAX_SHELL_LINE_LENGTH
    }

    private fun shellKey(config: ConnectionConfig, host: String): String =
        "${config.sshUser.ifBlank { "admin" }}@$host:${config.sshPort}"

    private fun credentialFingerprint(config: ConnectionConfig): Int =
        listOf(
            config.authMethod.name,
            config.password,
            config.passphrase,
            config.publicKeyPathOrContent
        ).joinToString("\u0000").hashCode()

    private suspend fun executeOnPersistentShell(
        config: ConnectionConfig,
        targetHost: String,
        command: String
    ): String {
        // The shell already owns a console, children simply inherit it -> no conhost wrapper needed.
        val prepared = command.removePrefix(HEADLESS_PREFIX)
        var lastError: Exception? = null

        for (attempt in 0..1) {
            val (conn, fresh) = acquireShell(config, targetHost)
            try {
                val result = conn.mutex.withLock {
                    // Never cancel mid-command, otherwise the marker would be left in the stream.
                    withContext(NonCancellable) {
                        runOnShell(conn, prepared, SHELL_COMMAND_TIMEOUT_MS)
                    }
                }
                return formatShellResult(result)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Persistent shell command failed (attempt ${attempt + 1}): ${e.message}")
                closeShell(conn)
                lastError = e
                // A freshly opened shell that fails is a real failure; a stale one deserves one retry.
                if (fresh) break
            }
        }
        throw lastError ?: IOException("Persistent shell failed")
    }

    private fun formatShellResult(result: ShellResult): String {
        val out = result.output.trim().removePrefix("\uFEFF")
        return if (result.exitCode != 0) {
            "Error: ${out.ifEmpty { "exit code ${result.exitCode}" }}"
        } else {
            out.ifEmpty { "Command executed successfully (exit code 0)" }
        }
    }

    /** Returns the live shell for this PC (creating it if needed) and whether it was just created. */
    private suspend fun acquireShell(config: ConnectionConfig, targetHost: String): Pair<ShellConnection, Boolean> {
        return shellCreateLock.withLock {
            val key = shellKey(config, targetHost)
            val fingerprint = credentialFingerprint(config)
            val existing = shells[key]
            if (existing != null && existing.fingerprint == fingerprint && existing.isAlive()) {
                return@withLock existing to false
            }
            if (existing != null) {
                Log.i(TAG, "Replacing stale/changed persistent shell for $key")
                closeShell(existing)
            }
            val created = openShell(config, targetHost, key, fingerprint)
            shells[key] = created
            created to true
        }
    }

    private suspend fun openShell(
        config: ConnectionConfig,
        targetHost: String,
        key: String,
        fingerprint: Int
    ): ShellConnection = withContext(Dispatchers.IO) {
        Log.i(TAG, "=== OPENING PERSISTENT SHELL for $key ===")
        val session = buildSession(config, targetHost)
        var channel: ChannelShell? = null
        try {
            session.setServerAliveInterval(15_000)
            session.setServerAliveCountMax(3)
            session.connect(7000)

            channel = session.openChannel("shell") as ChannelShell
            channel.setPty(false)
            val input = channel.inputStream
            val output = channel.outputStream
            channel.connect(5000)

            val conn = ShellConnection(key, fingerprint, session, channel, input, output)

            try {
                // Silence the prompt, then switch to UTF-8. The marker read also swallows the banner.
                output.write("@echo off\r\n".toByteArray(Charsets.UTF_8))
                output.flush()
                withContext(NonCancellable) {
                    conn.mutex.withLock {
                        runOnShell(conn, "chcp 65001 >nul", SHELL_INIT_TIMEOUT_MS)
                        hideShellConsole(conn)
                    }
                }
            } catch (e: ShellTimeoutException) {
                // Connected, but the remote shell doesn't speak cmd.exe -> don't try again for this host.
                Log.w(TAG, "Remote shell for $key did not respond to cmd.exe protocol; disabling persistent shell for it.")
                unsupportedShellKeys.add(key)
                throw e
            }

            Log.i(TAG, "Persistent shell ready for $key")
            conn
        } catch (e: Exception) {
            try {
                channel?.disconnect()
                session.disconnect()
            } catch (_: Exception) {}
            throw e
        }
    }

    /**
     * Writes one command line plus a marker line into the shell and reads until the marker comes back.
     * Caller must hold [ShellConnection.mutex].
     */
    private suspend fun runOnShell(conn: ShellConnection, command: String, timeoutMs: Long): ShellResult {
        // Drop anything left over from a previous command.
        while (conn.input.available() > 0) {
            val skip = ByteArray(conn.input.available().coerceAtMost(8192))
            if (conn.input.read(skip) < 0) break
        }

        val id = UUID.randomUUID().toString().replace("-", "").take(12)
        val marker = "___DONE_${id}___"

        // <NUL keeps powershell.exe from swallowing the shell's stdin; 2>&1 merges errors into the output.
        val payload = "$command <NUL 2>&1\r\necho $marker%errorlevel%\r\n"
        conn.output.write(payload.toByteArray(Charsets.UTF_8))
        conn.output.flush()

        val markerRegex = Regex(Regex.escape(marker) + "(-?\\d+)\\s*\\r?\\n")
        val buffer = ByteArrayOutputStream()
        val chunk = ByteArray(8192)
        val deadline = System.currentTimeMillis() + timeoutMs

        while (true) {
            val available = conn.input.available()
            if (available > 0) {
                val n = conn.input.read(chunk, 0, minOf(available, chunk.size))
                if (n < 0) throw IOException("Shell stream closed")
                buffer.write(chunk, 0, n)

                val text = String(buffer.toByteArray(), Charsets.UTF_8)
                val match = markerRegex.find(text)
                if (match != null) {
                    val exit = match.groupValues[1].toIntOrNull() ?: 0
                    return ShellResult(text.substring(0, match.range.first), exit)
                }
            } else {
                if (!conn.isAlive()) throw IOException("Shell channel closed")
                if (System.currentTimeMillis() > deadline) {
                    throw ShellTimeoutException("Timed out waiting for shell marker after ${timeoutMs}ms")
                }
                delay(15)
            }
        }
    }

    /** Best effort: a failure here only means the window stays visible. Caller must hold the mutex. */
    private suspend fun hideShellConsole(conn: ShellConnection) {
        try {
            val cmd = "powershell.exe -NoProfile -NonInteractive -ExecutionPolicy Bypass " +
                    "-EncodedCommand ${encodePowerShellCommand(HIDE_CONSOLE_SCRIPT)}"
            val result = runOnShell(conn, cmd, 20_000L)
            Log.i(TAG, "Hide console result for ${conn.key}: exit=${result.exitCode} output='${result.output.trim()}'")
        } catch (e: Exception) {
            Log.w(TAG, "Could not hide shell console for ${conn.key}: ${e.message}")
        }
    }

    private fun closeShell(conn: ShellConnection) {
        shells.remove(conn.key, conn)
        try {
            conn.channel.disconnect()
        } catch (_: Exception) {}
        try {
            conn.session.disconnect()
        } catch (_: Exception) {}
        Log.i(TAG, "Closed persistent shell for ${conn.key}")
    }

    /** Closes the persistent shell of one PC (call when leaving its screen or on logout). */
    fun disconnect(config: ConnectionConfig) {
        val host = config.hostAddress.ifBlank { config.localAddress }
        if (host.isBlank()) return
        val key = shellKey(config, host)
        shells[key]?.let { closeShell(it) }
        unsupportedShellKeys.remove(key)
    }

    /** Closes every persistent shell (call from app shutdown / lifecycle). */
    fun disconnectAll() {
        shells.values.toList().forEach { closeShell(it) }
        unsupportedShellKeys.clear()
    }

    // ---------------------------------------------------------------------
    // Media / audio
    // ---------------------------------------------------------------------

    suspend fun executeMediaCommand(config: ConnectionConfig, action: MediaAction, volume: Float = 0.5f): String {
        val isWindows = isWindowsHost(config)
        val command = if (isWindows) {
            when (action) {
                MediaAction.PLAY_PAUSE -> sendKeyCommand(179)
                MediaAction.PREVIOUS -> sendKeyCommand(177)
                MediaAction.NEXT -> sendKeyCommand(176)
                MediaAction.MUTE_TOGGLE -> sendKeyCommand(173)
                MediaAction.VOLUME_UP -> sendKeyCommand(175)
                MediaAction.VOLUME_DOWN -> sendKeyCommand(174)
                MediaAction.SET_VOLUME -> {
                    val percent = (volume * 100).toInt().coerceIn(0, 100)
                    hiddenPowerShell(setVolumeScript(percent))
                }
            }
        } else {
            when (action) {
                MediaAction.PLAY_PAUSE -> "playerctl play-pause || xdotool key XF86AudioPlay"
                MediaAction.PREVIOUS -> "playerctl previous || xdotool key XF86AudioPrev"
                MediaAction.NEXT -> "playerctl next || xdotool key XF86AudioNext"
                MediaAction.MUTE_TOGGLE -> "pactl set-sink-mute @DEFAULT_SINK@ toggle || amixer set Master toggle"
                MediaAction.VOLUME_UP -> "pactl set-sink-volume @DEFAULT_SINK@ +5% || amixer set Master 5%+"
                MediaAction.VOLUME_DOWN -> "pactl set-sink-volume @DEFAULT_SINK@ -5% || amixer set Master 5%-"
                MediaAction.SET_VOLUME -> {
                    val percent = (volume * 100).toInt()
                    "pactl set-sink-volume @DEFAULT_SINK@ ${percent}% || amixer set Master ${percent}%"
                }
            }
        }
        return executeCommand(config, command)
    }

    suspend fun getAudioState(config: ConnectionConfig): AudioState = withContext(Dispatchers.IO) {
        val targetHost = config.hostAddress.ifBlank { config.localAddress }
        if (targetHost.isBlank()) {
            return@withContext AudioState(volume = 0.50f, isMuted = false)
        }

        val isWindows = isWindowsHost(config)
        val cmd = if (isWindows) {
            hiddenPowerShell("Write-Output 'VOL:50%'")
        } else {
            "pactl get-sink-volume @DEFAULT_SINK@ 2>/dev/null || amixer get Master 2>/dev/null; pactl get-sink-mute @DEFAULT_SINK@ 2>/dev/null"
        }

        try {
            val output = executeCommand(config, cmd)
            val parsedVolume = parseVolumeFromOutput(output)
            val parsedMute = parseMuteFromOutput(output)

            AudioState(
                volume = parsedVolume,
                isMuted = parsedMute
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch remote audio state: ${e.message}", e)
            AudioState(volume = 0.50f, isMuted = false)
        }
    }

    suspend fun setMasterVolumeDirect(config: ConnectionConfig, volume: Float): String = withContext(Dispatchers.IO) {
        val percent = (volume * 100).toInt().coerceIn(0, 100)
        Log.i(TAG, "Setting master volume directly to $percent% for PC '${config.name}'")
        val isWindows = isWindowsHost(config)
        val command = if (isWindows) {
            hiddenPowerShell(setVolumeScript(percent))
        } else {
            "pactl set-sink-volume @DEFAULT_SINK@ ${percent}% || amixer set Master ${percent}%"
        }
        executeCommand(config, command)
    }

    // ---------------------------------------------------------------------
    // Live metrics
    // ---------------------------------------------------------------------

    private val METRICS_REGEX = Regex(
        """(\d+(?:\.\d+)?)\|(\d+(?:\.\d+)?)\|(\d+(?:\.\d+)?)\|(\d+(?:\.\d+)?)\|(\d+(?:\.\d+)?)"""
    )

    suspend fun getLiveMetrics(config: ConnectionConfig): LiveMetrics = withContext(Dispatchers.IO) {
        val targetHost = config.hostAddress.ifBlank { config.localAddress }
        if (targetHost.isBlank()) return@withContext LiveMetrics()

        val command = if (isWindowsHost(config)) {
            // '§' stands in for '$' so Kotlin doesn't try to interpolate it
            val psScript = """
            §ProgressPreference = 'SilentlyContinue'
            §c = (Get-CimInstance Win32_Processor | Measure-Object -Property LoadPercentage -Average).Average
            §os = Get-CimInstance Win32_OperatingSystem
            §total = §os.TotalVisibleMemorySize / 1MB
            §used = §total - (§os.FreePhysicalMemory / 1MB)
            §g = 0
            try { §g = [double]((nvidia-smi --query-gpu=utilization.gpu --format=csv,noheader,nounits 2>§null) | Select-Object -First 1) } catch {}
            [string]::Format([cultureinfo]::InvariantCulture, '{0:N1}|{1:N1}|{2:N1}|{3:N1}|{4:N1}', §c, §used, §total, (§used / §total * 100), §g)
        """.trimIndent().replace('§', '$')
            hiddenPowerShell(psScript)
        } else {
            "cpu=\$(top -bn1 | awk '/Cpu\\(s\\)|^%Cpu/{print 100-\$8; exit}'); " +
                    "ram=\$(free -m | awk 'NR==2{printf \"%.1f|%.1f|%.1f\", \$3/1024, \$2/1024, \$3*100/\$2}'); " +
                    "gpu=0; if command -v nvidia-smi >/dev/null 2>&1; then " +
                    "gpu=\$(nvidia-smi --query-gpu=utilization.gpu --format=csv,noheader,nounits 2>/dev/null | head -n1 | tr -dc '0-9.'); fi; " +
                    "echo \"\${cpu:-0}|\$ram|\${gpu:-0}\""
        }

        try {
            val output = executeCommand(config, command)

            // Pull the 5 numbers out of the raw output, ignoring echoed commands,
            // CLIXML progress blobs and the ___DONE___ marker around them.
            val match = METRICS_REGEX.find(output)
            if (match == null) {
                Log.w(TAG, "Live metrics: no match in output")
                return@withContext LiveMetrics()
            }

            val (cpu, usedRam, totalRam, ramPct, gpu) = match.groupValues.drop(1).map { it.toFloat() }
            LiveMetrics(
                cpuUsage = cpu.coerceIn(0f, 100f),
                ramUsage = ramPct.coerceIn(0f, 100f),
                ramText = "%.1f / %.1f GB".format(Locale.US, usedRam, totalRam),
                gpuUsage = gpu.coerceIn(0f, 100f)
            )
        } catch (e: CancellationException) {
            throw e // not an error: the caller cancelled us
        } catch (e: Exception) {
            Log.w(TAG, "Failed to fetch live metrics: ${e.message}")
            LiveMetrics()
        }
    }

    private fun parseVolumeFromOutput(output: String): Float {
        val percentMatch = "(?:VOL:\\s*|volume:\\s*)?(\\d{1,3})%".toRegex(RegexOption.IGNORE_CASE).find(output)
        if (percentMatch != null) {
            val percentVal = percentMatch.groupValues[1].toIntOrNull() ?: 50
            return (percentVal / 100f).coerceIn(0f, 1f)
        }
        return 0.50f
    }

    private fun parseMuteFromOutput(output: String): Boolean {
        val lower = output.lowercase()
        return lower.contains("mute: true") || lower.contains("mute:yes") || lower.contains("mute: yes") || lower.contains("[off]") || lower.contains("muted")
    }

    // ---------------------------------------------------------------------
    // Processes
    // ---------------------------------------------------------------------

    suspend fun getProcessList(config: ConnectionConfig): List<ProcessItem> {
        val isWindows = isWindowsHost(config)
        val command = if (isWindows) {
            val psScript = """
                ${'$'}c = [Math]::Max(1, (Get-CimInstance Win32_ComputerSystem).NumberOfLogicalProcessors)
                ${'$'}procs = Get-CimInstance Win32_PerfFormattedData_PerfProc_Process -ErrorAction SilentlyContinue | Where-Object { ${'$'}_.Name -ne '_Total' -and ${'$'}_.Name -ne 'Idle' }
                if (${'$'}procs) {
                    ${'$'}procs | ForEach-Object {
                        ${'$'}cpu = [math]::Round(${'$'}_.PercentProcessorTime / ${'$'}c, 1)
                        ${'$'}mem = [math]::Round(${'$'}_.WorkingSetPrivate / 1MB)
                        "${'$'}(${'$'}_.IDProcess)|${'$'}(${'$'}_.Name)|${'$'}cpu|${'$'}mem"
                    }
                } else {
                    Get-Process | ForEach-Object {
                        ${'$'}cpu = if (${'$'}_.CPU) { [math]::Round(${'$'}_.CPU / ${'$'}c, 1) } else { 0 }
                        ${'$'}mem = [math]::Round(${'$'}_.WorkingSet64 / 1MB)
                        "${'$'}(${'$'}_.Id)|${'$'}(${'$'}_.ProcessName)|${'$'}cpu|${'$'}mem"
                    }
                }
            """.trimIndent()
            hiddenPowerShell(psScript)
        } else {
            "ps aux --sort=-%cpu | head -n 40"
        }

        Log.i(TAG, "=== GET PROCESS LIST START ===")
        Log.i(TAG, "Target PC: ${config.name} (${config.hostAddress}) | Command: '$command'")
        val output = executeCommand(config, command)
        Log.d(TAG, "Raw process query output length: ${output.length} characters")

        val list = mutableListOf<ProcessItem>()
        if (output.isNotBlank() && !output.startsWith("Error")) {
            val lines = output.lines()
            for (rawLine in lines) {
                val line = rawLine.trim()
                if (line.isBlank() || line.startsWith("\"Id\"") || line.startsWith("Image Name")) continue
                try {
                    if (isWindows) {
                        if (line.contains("|")) {
                            val parts = line.split("|")
                            if (parts.size >= 4) {
                                val pid = parts[0].trim().toIntOrNull() ?: continue
                                val nameRaw = parts[1].trim()
                                val name = if (nameRaw.contains("#")) nameRaw.substringBefore("#") + ".exe" else if (nameRaw.endsWith(".exe", ignoreCase = true)) nameRaw else "$nameRaw.exe"
                                val cpu = parts[2].trim().toFloatOrNull() ?: 0f
                                val memMb = parts[3].trim().toIntOrNull() ?: 0
                                list.add(ProcessItem(pid, name, cpu, memMb, config.sshUser.ifBlank { "admin" }))
                            }
                        } else {
                            val parts = line.replace("\"", "").split(",")
                            if (parts.size >= 4) {
                                val pid = parts[0].trim().toIntOrNull()
                                if (pid != null) {
                                    val nameRaw = parts[1].trim()
                                    val name = if (nameRaw.endsWith(".exe", ignoreCase = true)) nameRaw else "$nameRaw.exe"
                                    val bytes = parts[2].trim().toLongOrNull() ?: 0L
                                    val memMb = (bytes / (1024L * 1024L)).toInt()
                                    val cpuVal = parts[3].trim().toFloatOrNull() ?: 0f
                                    list.add(ProcessItem(pid, name, cpuVal, memMb, config.sshUser.ifBlank { "admin" }))
                                }
                            }
                        }
                    } else {
                        val tokens = line.split("\\s+".toRegex())
                        if (tokens.size >= 11 && tokens[1].toIntOrNull() != null) {
                            val user = tokens[0]
                            val pid = tokens[1].toInt()
                            val cpu = tokens[2].toFloatOrNull() ?: 0f
                            val memMb = (tokens[5].toIntOrNull() ?: 0) / 1024
                            val name = tokens[10].substringAfterLast("/")
                            list.add(ProcessItem(pid, name, cpu, memMb, user))
                        }
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Error parsing process line '$line': ${e.message}")
                }
            }
        }

        Log.i(TAG, "Parsed ${list.size} actual processes from PC '${config.name}'")
        return list
    }

    suspend fun killProcess(config: ConnectionConfig, pid: Int): Boolean {
        val isWindows = isWindowsHost(config)
        val cmd = if (isWindows) "taskkill /F /PID $pid" else "kill -9 $pid"
        Log.i(TAG, "Killing process PID $pid on ${config.name} via command '$cmd'")
        val res = executeCommand(config, cmd)
        return !res.contains("Error", ignoreCase = true)
    }

    // ---------------------------------------------------------------------
    // Files
    // ---------------------------------------------------------------------

    suspend fun getFileList(config: ConnectionConfig, path: String): List<FileItem> {
        val isWindows = isWindowsHost(config)
        val sep = if (isWindows) "\\" else "/"
        val formattedPath = path.trim().let {
            if (isWindows && !it.contains("\\") && !it.endsWith(":")) "$it\\" else it
        }

        val command = if (isWindows) {
            val psScript = """
                Get-ChildItem -LiteralPath '$formattedPath' -ErrorAction SilentlyContinue | ForEach-Object {
                    "${'$'}(${'$'}_.Name)|${'$'}(${'$'}_.PSIsContainer)|${'$'}(${'$'}_.Length)|${'$'}(${'$'}_.LastWriteTime.ToString('yyyy-MM-dd HH:mm'))"
                }
            """.trimIndent()
            hiddenPowerShell(psScript)
        } else {
            "ls -la --time-style=long-iso \"$formattedPath\" 2>/dev/null || ls -la \"$formattedPath\""
        }

        Log.i(TAG, "=== GET FILE LIST START ===")
        Log.i(TAG, "Target PC: ${config.name} | Path: '$path' | Formatted Path: '$formattedPath'")
        Log.i(TAG, "Executing file listing command: '$command'")
        val output = executeCommand(config, command)
        Log.d(TAG, "Raw file listing output:\n$output")

        val list = mutableListOf<FileItem>()
        if (output.isNotBlank() && !output.startsWith("Error")) {
            output.lines().forEach { rawLine ->
                val line = rawLine.trim()
                if (line.isBlank() || line.startsWith("Volume") || line.startsWith("Directory") || line.contains("bytes free") || line.contains("File(s)") || line.contains("Dir(s)")) {
                    return@forEach
                }

                try {
                    if (isWindows) {
                        if (line.contains("|")) {
                            val parts = line.split("|")
                            if (parts.size >= 4) {
                                val name = parts[0].trim()
                                if (name.isNotBlank() && name != "." && name != "..") {
                                    val isDir = parts[1].trim().equals("True", ignoreCase = true)
                                    val lengthBytes = parts[2].trim().toLongOrNull() ?: 0L
                                    val modifiedDate = parts[3].trim().ifBlank { "2026-03-10 12:00" }
                                    val fullPath = if (formattedPath.endsWith(sep)) "$formattedPath$name" else "$formattedPath$sep$name"
                                    list.add(FileItem(name, fullPath, isDir, if (isDir) "" else formatFileSize(lengthBytes), modifiedDate, ""))
                                }
                            }
                        } else if (line.contains("<DIR>")) {
                            val datePart = line.substringBefore("<DIR>").trim()
                            val namePart = line.substringAfter("<DIR>").trim()
                            if (namePart.isNotBlank() && namePart != "." && namePart != "..") {
                                val fullPath = if (formattedPath.endsWith(sep)) "$formattedPath$namePart" else "$formattedPath$sep$namePart"
                                list.add(FileItem(namePart, fullPath, true, "", datePart, ""))
                            }
                        } else {
                            val tokens = line.split("\\s+".toRegex())
                            if (tokens.size >= 3) {
                                val sizeIndex = tokens.indexOfFirst { it.replace("[^0-9]".toRegex(), "").isNotEmpty() && tokens.indexOf(it) >= 2 }
                                if (sizeIndex != -1 && sizeIndex < tokens.size - 1) {
                                    val sizeStrRaw = tokens[sizeIndex].replace("[^0-9]".toRegex(), "")
                                    val sizeBytes = sizeStrRaw.toLongOrNull() ?: 0L
                                    val namePart = tokens.subList(sizeIndex + 1, tokens.size).joinToString(" ")
                                    val datePart = tokens.subList(0, sizeIndex).joinToString(" ")
                                    if (namePart.isNotBlank() && namePart != "." && namePart != "..") {
                                        val fullPath = if (formattedPath.endsWith(sep)) "$formattedPath$namePart" else "$formattedPath$sep$namePart"
                                        list.add(FileItem(namePart, fullPath, false, formatFileSize(sizeBytes), datePart, ""))
                                    }
                                }
                            }
                        }
                    } else {
                        val tokens = line.split("\\s+".toRegex())
                        if (tokens.size >= 8 && !tokens[0].startsWith("total")) {
                            val isDir = tokens[0].startsWith("d")
                            val name = tokens.subList(7, tokens.size).joinToString(" ")
                            if (name != "." && name != "..") {
                                val sizeBytes = tokens[4].toLongOrNull() ?: 0L
                                val modifiedDate = if (tokens.size >= 8) "${tokens[5]} ${tokens[6]}" else "2026-03-10 12:00"
                                val fullPath = if (formattedPath.endsWith(sep)) "$formattedPath$name" else "$formattedPath$sep$name"
                                list.add(FileItem(name, fullPath, isDir, if (isDir) "" else formatFileSize(sizeBytes), modifiedDate, ""))
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Error parsing file line '$line': ${e.message}")
                }
            }
        }

        Log.i(TAG, "Parsed ${list.size} actual file entries for '$formattedPath'")
        return list
    }

    private fun formatFileSize(bytes: Long): String {
        return when {
            bytes >= 1024 * 1024 * 1024 -> "%.1f GB".format(bytes / (1024.0 * 1024.0 * 1024.0))
            bytes >= 1024 * 1024 -> "%.1f MB".format(bytes / (1024.0 * 1024.0))
            bytes >= 1024 -> "%.1f KB".format(bytes / 1024.0)
            else -> "$bytes B"
        }
    }

    suspend fun getFileContent(config: ConnectionConfig, path: String): String {
        val isWindows = isWindowsHost(config)
        val cmd = if (isWindows) {
            hiddenPowerShell("Get-Content -LiteralPath '$path' -Raw")
        } else {
            "cat \"$path\""
        }
        return executeCommand(config, cmd)
    }

    suspend fun downloadFile(config: ConnectionConfig, remotePath: String, localFile: java.io.File): Boolean = withContext(Dispatchers.IO) {
        val targetHost = config.hostAddress.ifBlank { config.localAddress }
        if (targetHost.isBlank()) return@withContext false

        var session: Session? = null
        var channelSftp: com.jcraft.jsch.ChannelSftp? = null

        try {
            session = buildSession(config, targetHost)
            session.connect(7000)

            channelSftp = session.openChannel("sftp") as com.jcraft.jsch.ChannelSftp
            channelSftp.connect(5000)

            val isWindows = isWindowsHost(config)
            var sftpPath = remotePath
            if (isWindows) {
                sftpPath = sftpPath.replace("\\", "/")
                if (!sftpPath.startsWith("/") && sftpPath.contains(":")) {
                    sftpPath = "/" + sftpPath
                }
            }

            java.io.FileOutputStream(localFile).use { fos ->
                channelSftp.get(sftpPath, fos)
            }
            Log.i(TAG, "SFTP download succeeded for '$remotePath' to '${localFile.absolutePath}'")
            true
        } catch (e: Exception) {
            Log.w(TAG, "SFTP download failed for '$remotePath', attempting Base64 fallback: ${e.message}")
            try {
                val isWindows = isWindowsHost(config)
                val cmd = if (isWindows) {
                    hiddenPowerShell("[System.Convert]::ToBase64String([System.IO.File]::ReadAllBytes('$remotePath'))")
                } else {
                    "base64 \"$remotePath\""
                }
                val b64Result = executeCommand(config, cmd)
                if (b64Result.isNotBlank() && !b64Result.startsWith("Error")) {
                    val cleanB64 = b64Result.replace("\n", "").replace("\r", "").trim()
                    val bytes = android.util.Base64.decode(cleanB64, android.util.Base64.DEFAULT)
                    localFile.writeBytes(bytes)
                    Log.i(TAG, "Base64 download fallback succeeded for '$remotePath' (${bytes.size} bytes)")
                    true
                } else false
            } catch (fbErr: Exception) {
                Log.e(TAG, "Base64 download fallback also failed for '$remotePath': ${fbErr.message}")
                false
            }
        } finally {
            try {
                channelSftp?.disconnect()
                session?.disconnect()
            } catch (_: Exception) {}
        }
    }

    suspend fun saveFileContent(config: ConnectionConfig, path: String, content: String): Boolean {
        val isWindows = isWindowsHost(config)
        val base64Content = android.util.Base64.encodeToString(content.toByteArray(Charsets.UTF_8), android.util.Base64.NO_WRAP)
        val cmd = if (isWindows) {
            hiddenPowerShell("[System.IO.File]::WriteAllText('$path', [System.Text.Encoding]::UTF8.GetString([System.Convert]::FromBase64String('$base64Content')))")
        } else {
            "echo \"$base64Content\" | base64 -d > \"$path\""
        }
        val res = executeCommand(config, cmd)
        return !res.contains("Error", ignoreCase = true)
    }

    suspend fun createDirectory(config: ConnectionConfig, path: String): Boolean {
        val isWindows = isWindowsHost(config)
        val cmd = if (isWindows) {
            hiddenPowerShell("New-Item -ItemType Directory -LiteralPath '$path' -Force")
        } else {
            "mkdir -p \"$path\""
        }
        Log.i(TAG, "Creating directory at '$path' via command '$cmd'")
        val res = executeCommand(config, cmd)
        return !res.contains("Error", ignoreCase = true)
    }

    suspend fun createFile(config: ConnectionConfig, path: String): Boolean {
        val isWindows = isWindowsHost(config)
        val cmd = if (isWindows) {
            hiddenPowerShell("New-Item -ItemType File -LiteralPath '$path' -Force")
        } else {
            "touch \"$path\""
        }
        Log.i(TAG, "Creating file at '$path' via command '$cmd'")
        val res = executeCommand(config, cmd)
        return !res.contains("Error", ignoreCase = true)
    }

    suspend fun renameItem(config: ConnectionConfig, oldPath: String, newName: String): Boolean {
        val isWindows = isWindowsHost(config)
        val cmd = if (isWindows) {
            hiddenPowerShell("Rename-Item -LiteralPath '$oldPath' -NewName '$newName' -Force")
        } else {
            "mv \"$oldPath\" \"\$(dirname \"$oldPath\")/$newName\""
        }
        Log.i(TAG, "Renaming '$oldPath' to '$newName' via command '$cmd'")
        val res = executeCommand(config, cmd)
        return !res.contains("Error", ignoreCase = true)
    }

    suspend fun deleteFile(config: ConnectionConfig, path: String): Boolean {
        return deleteItem(config, path)
    }

    suspend fun deleteItem(config: ConnectionConfig, path: String): Boolean {
        val isWindows = isWindowsHost(config)
        val cmd = if (isWindows) {
            hiddenPowerShell("Remove-Item -LiteralPath '$path' -Force -Recurse")
        } else {
            "rm -rf \"$path\""
        }
        Log.i(TAG, "Deleting item at '$path' via command '$cmd'")
        val res = executeCommand(config, cmd)
        return !res.contains("Error", ignoreCase = true)
    }
}
