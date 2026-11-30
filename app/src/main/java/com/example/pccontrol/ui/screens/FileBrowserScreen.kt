package com.example.pccontrol.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pccontrol.model.getAccentColor
import com.example.pccontrol.network.SshManager
import com.example.pccontrol.repository.ConnectionRepository
import com.example.pccontrol.ui.components.BaseCard
import com.example.pccontrol.ui.components.BaseScreenElement
import com.example.pccontrol.ui.components.CardLevel
import com.example.pccontrol.ui.components.FormTextField
import com.example.pccontrol.ui.theme.ErrorRed
import com.example.pccontrol.ui.theme.PcIcons
import kotlinx.coroutines.launch

data class FileItem(
    val name: String,
    val path: String,
    val isDirectory: Boolean,
    val sizeText: String = "",
    val modifiedText: String = "2026-03-10 14:20",
    val content: String = ""
)

@Composable
fun FileBrowserScreen(
    connectionId: String,
    repository: ConnectionRepository,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    cardOpacity: Float = 1.0f,
    showAccentGlow: Boolean = true
) {
    val connections by repository.connections.collectAsState()
    val connection = remember(connections, connectionId) {
        connections.find { it.id == connectionId }
    }

    val themePrimary = MaterialTheme.colorScheme.primary
    val pcAccentColor = remember(connection?.accentColorHex, themePrimary) {
        connection?.getAccentColor(themePrimary) ?: themePrimary
    }

    val pcName = connection?.name ?: "PC Control"
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    val isWindowsHost = remember(connection?.os) {
        val osName = connection?.os ?: ""
        osName.isBlank() || osName.contains("Win", ignoreCase = true)
    }

    var currentPath by remember(isWindowsHost) {
        mutableStateOf(if (isWindowsHost) "C:\\" else "/")
    }
    var isLoading by remember { mutableStateOf(true) }
    var searchQuery by remember { mutableStateOf("") }
    var editingFile by remember { mutableStateOf<FileItem?>(null) }
    var fileContentState by remember { mutableStateOf("") }
    var fileListState by remember { mutableStateOf<List<FileItem>>(emptyList()) }

    // Dialog states for creation, rename, and delete
    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var showCreateFileDialog by remember { mutableStateOf(false) }
    var renamingItem by remember { mutableStateOf<FileItem?>(null) }
    var deletingItem by remember { mutableStateOf<FileItem?>(null) }

    var newFolderNameInput by remember { mutableStateOf("") }
    var newFileInputName by remember { mutableStateOf("") }
    var renameInputName by remember { mutableStateOf("") }

    fun refreshDirectory() {
        if (connection != null) {
            scope.launch {
                isLoading = true
                fileListState = SshManager.getFileList(connection, currentPath)
                isLoading = false
            }
        } else {
            isLoading = false
        }
    }

    LaunchedEffect(currentPath, connection) {
        refreshDirectory()
    }

    val filteredFiles = remember(fileListState, searchQuery) {
        val filtered = if (searchQuery.isBlank()) fileListState
        else fileListState.filter { it.name.contains(searchQuery, ignoreCase = true) }

        filtered.sortedWith(
            compareByDescending<FileItem> { it.isDirectory }
                .thenBy { it.name.lowercase() }
        )
    }

    // Dialog: Create Folder
    if (showCreateFolderDialog) {
        AlertDialog(
            onDismissRequest = { showCreateFolderDialog = false },
            title = { Text(text = "Create New Folder", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "Location: $currentPath", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FormTextField(
                        value = newFolderNameInput,
                        onValueChange = { newFolderNameInput = it },
                        placeholder = "New folder name...",
                        leadingIcon = PcIcons.FolderOpen
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        val folderName = newFolderNameInput.trim()
                        if (folderName.isNotBlank() && connection != null) {
                            val sep = if (isWindowsHost) "\\" else "/"
                            val targetPath = if (currentPath.endsWith(sep)) "$currentPath$folderName" else "$currentPath$sep$folderName"
                            scope.launch {
                                SshManager.createDirectory(connection, targetPath)
                                refreshDirectory()
                            }
                        }
                        newFolderNameInput = ""
                        showCreateFolderDialog = false
                    }
                ) {
                    Text("Create", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateFolderDialog = false; newFolderNameInput = "" }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Dialog: Create File
    if (showCreateFileDialog) {
        AlertDialog(
            onDismissRequest = { showCreateFileDialog = false },
            title = { Text(text = "Create New File", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "Location: $currentPath", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FormTextField(
                        value = newFileInputName,
                        onValueChange = { newFileInputName = it },
                        placeholder = "New file name (e.g. notes.txt)...",
                        leadingIcon = PcIcons.Document
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        val fileName = newFileInputName.trim()
                        if (fileName.isNotBlank() && connection != null) {
                            val sep = if (isWindowsHost) "\\" else "/"
                            val targetPath = if (currentPath.endsWith(sep)) "$currentPath$fileName" else "$currentPath$sep$fileName"
                            scope.launch {
                                SshManager.createFile(connection, targetPath)
                                refreshDirectory()
                            }
                        }
                        newFileInputName = ""
                        showCreateFileDialog = false
                    }
                ) {
                    Text("Create", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateFileDialog = false; newFileInputName = "" }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Dialog: Rename
    if (renamingItem != null) {
        val targetItem = renamingItem!!
        AlertDialog(
            onDismissRequest = { renamingItem = null },
            title = { Text(text = "Rename '${targetItem.name}'", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "Path: ${targetItem.path}", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FormTextField(
                        value = renameInputName,
                        onValueChange = { renameInputName = it },
                        placeholder = "New name...",
                        leadingIcon = PcIcons.Edit
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        val newName = renameInputName.trim()
                        if (newName.isNotBlank() && connection != null) {
                            scope.launch {
                                SshManager.renameItem(connection, targetItem.path, newName)
                                refreshDirectory()
                            }
                        }
                        renamingItem = null
                        renameInputName = ""
                    }
                ) {
                    Text("Rename", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { renamingItem = null; renameInputName = "" }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Dialog: Delete Confirmation
    if (deletingItem != null) {
        val targetItem = deletingItem!!
        AlertDialog(
            onDismissRequest = { deletingItem = null },
            title = { Text(text = "Delete ${if (targetItem.isDirectory) "Folder" else "File"}?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "Are you sure you want to permanently delete '${targetItem.name}'?\n\nPath: ${targetItem.path}",
                    fontSize = 12.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        if (connection != null) {
                            scope.launch {
                                SshManager.deleteItem(connection, targetItem.path)
                                refreshDirectory()
                            }
                        }
                        deletingItem = null
                    }
                ) {
                    Text("Delete", color = ErrorRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingItem = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Dialog: Edit File Content
    if (editingFile != null) {
        val fileToEdit = editingFile!!
        AlertDialog(
            onDismissRequest = { editingFile = null },
            title = {
                Text(text = "Edit File: ${fileToEdit.name}", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = fileToEdit.path,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FormTextField(
                        value = fileContentState,
                        onValueChange = { fileContentState = it },
                        placeholder = "File contents...",
                        leadingIcon = PcIcons.Document,
                        singleLine = false,
                        minLines = 6
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        scope.launch {
                            if (connection != null) {
                                SshManager.saveFileContent(connection, fileToEdit.path, fileContentState)
                                refreshDirectory()
                            }
                        }
                        editingFile = null
                    }
                ) {
                    Text("Save Changes", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        editingFile = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    BaseScreenElement(
        title = "File Browser & Editor",
        subtitle = "Remote File Explorer • $pcName",
        onNavigateBack = onNavigateBack,
        cardOpacity = cardOpacity,
        showAccentGlow = showAccentGlow,
        accentColor = pcAccentColor,
        glowColor = pcAccentColor,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Path Bar with Up Directory button
            BaseCard(
                modifier = Modifier.fillMaxWidth(),
                level = CardLevel.Primary,
                cardOpacity = cardOpacity,
                showAccentGlow = showAccentGlow,
                glowColor = pcAccentColor,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            val isWin = currentPath.contains("\\") || currentPath.endsWith(":")
                            val sep = if (isWin) "\\" else "/"
                            val trimmed = currentPath.trimEnd('\\', '/')
                            if (trimmed.contains(sep)) {
                                val parent = trimmed.substringBeforeLast(sep)
                                currentPath = if (isWin && parent.endsWith(":")) "$parent\\" else if (parent.isBlank()) sep else parent
                            } else if (isWin && trimmed.isNotBlank()) {
                                currentPath = "C:\\"
                            } else if (!isWin) {
                                currentPath = "/"
                            }
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = PcIcons.ArrowUp,
                            contentDescription = "Up Directory",
                            tint = pcAccentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = currentPath,
                        fontSize = 12.5.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Quick Create Action Buttons (+ Folder, + File)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BaseCard(
                    level = CardLevel.Nested,
                    cardOpacity = cardOpacity,
                    showAccentGlow = showAccentGlow,
                    glowColor = pcAccentColor,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        newFolderNameInput = ""
                        showCreateFolderDialog = true
                    }
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(PcIcons.Plus, contentDescription = null, tint = pcAccentColor, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("+ New Folder", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = pcAccentColor)
                    }
                }

                BaseCard(
                    level = CardLevel.Nested,
                    cardOpacity = cardOpacity,
                    showAccentGlow = showAccentGlow,
                    glowColor = pcAccentColor,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        newFileInputName = ""
                        showCreateFileDialog = true
                    }
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(PcIcons.Plus, contentDescription = null, tint = pcAccentColor, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("+ New File", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = pcAccentColor)
                    }
                }
            }

            // Quick Shortcut Chips
            val sshUser = remember(connection?.sshUser) {
                connection?.sshUser?.takeIf { it.isNotBlank() } ?: "admin"
            }
            data class PathShortcut(val label: String, val path: String)

            val shortcuts = remember(isWindowsHost, sshUser) {
                if (isWindowsHost) {
                    listOf(
                        PathShortcut("Desktop", "C:\\Users\\$sshUser\\Desktop"),
                        PathShortcut("Downloads", "C:\\Users\\$sshUser\\Downloads"),
                        PathShortcut("Documents", "C:\\Users\\$sshUser\\Documents"),
                        PathShortcut("Pictures", "C:\\Users\\$sshUser\\Pictures"),
                        PathShortcut("C:\\", "C:\\"),
                        PathShortcut("C:\\Users", "C:\\Users")
                    )
                } else {
                    listOf(
                        PathShortcut("Desktop", "/home/$sshUser/Desktop"),
                        PathShortcut("Downloads", "/home/$sshUser/Downloads"),
                        PathShortcut("Documents", "/home/$sshUser/Documents"),
                        PathShortcut("Home", "/home/$sshUser"),
                        PathShortcut("/", "/")
                    )
                }
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(shortcuts) { sc ->
                    BaseCard(
                        level = CardLevel.Nested,
                        cardOpacity = cardOpacity,
                        showAccentGlow = showAccentGlow,
                        glowColor = pcAccentColor,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            currentPath = sc.path
                        }
                    ) {
                        Text(
                            text = sc.label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = pcAccentColor
                        )
                    }
                }
            }

            // Search Bar
            FormTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = "Search files or folders in directory...",
                leadingIcon = PcIcons.Search,
                trailingIcon = if (searchQuery.isNotEmpty()) PcIcons.Clear else null,
                onTrailingIconClick = { searchQuery = "" },
                cardOpacity = cardOpacity,
                accentColor = pcAccentColor,
                modifier = Modifier.fillMaxWidth()
            )

            // File Items List or Loading / Empty State
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            color = pcAccentColor,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(38.dp)
                        )
                        Text(
                            text = "Loading directory contents from $pcName...",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else if (filteredFiles.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (searchQuery.isNotBlank()) "No files match '$searchQuery'" else "Directory is empty.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 20.dp)
                ) {
                    items(filteredFiles, key = { it.path }) { item ->
                        BaseCard(
                            modifier = Modifier.fillMaxWidth(),
                            level = CardLevel.Primary,
                            cardOpacity = cardOpacity,
                            showAccentGlow = showAccentGlow,
                            glowColor = pcAccentColor,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                if (item.isDirectory) {
                                    currentPath = item.path
                                } else {
                                    editingFile = item
                                    fileContentState = item.content
                                    scope.launch {
                                        if (connection != null) {
                                            val remoteContent = SshManager.getFileContent(connection, item.path)
                                            if (remoteContent.isNotBlank()) {
                                                fileContentState = remoteContent
                                            }
                                        }
                                    }
                                }
                            }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (item.isDirectory) pcAccentColor.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (item.isDirectory) PcIcons.FolderOpen else PcIcons.Document,
                                            contentDescription = null,
                                            tint = if (item.isDirectory) pcAccentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(10.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.name,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = if (item.isDirectory) "Directory • ${item.modifiedText}" else "${item.sizeText} • ${item.modifiedText}",
                                            fontSize = 10.5.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                // Per-item Action Bar (Copy File / Copy Path, Edit, Rename, Delete)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (item.isDirectory) {
                                        // Copy Path button for directory
                                        IconButton(
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                clipboardManager.setText(AnnotatedString(item.path))
                                                Toast.makeText(context, "Copied folder path: ${item.path}", Toast.LENGTH_SHORT).show()
                                            },
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Icon(
                                                imageVector = PcIcons.FolderOpen,
                                                contentDescription = "Copy Folder Path",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    } else {
                                        // Copy File to Phone Clipboard & Share button
                                        IconButton(
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                if (connection != null) {
                                                    Toast.makeText(context, "Downloading '${item.name}' to phone...", Toast.LENGTH_SHORT).show()
                                                    scope.launch {
                                                        val localFile = java.io.File(context.cacheDir, item.name)
                                                        val success = SshManager.downloadFile(connection, item.path, localFile)
                                                        if (success && localFile.exists()) {
                                                            copyFileToPhoneClipboardAndShare(context, localFile, item.name)
                                                        } else {
                                                            Toast.makeText(context, "Failed to download '${item.name}'", Toast.LENGTH_SHORT).show()
                                                        }
                                                    }
                                                } else {
                                                    Toast.makeText(context, "No active connection", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Icon(
                                                imageVector = PcIcons.Document,
                                                contentDescription = "Copy File to Clipboard & Share",
                                                tint = pcAccentColor,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }

                                        // Edit File button
                                        IconButton(
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                editingFile = item
                                                fileContentState = item.content
                                                scope.launch {
                                                    if (connection != null) {
                                                        val remoteContent = SshManager.getFileContent(connection, item.path)
                                                        if (remoteContent.isNotBlank()) {
                                                            fileContentState = remoteContent
                                                        }
                                                    }
                                                }
                                            },
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Icon(
                                                imageVector = PcIcons.Edit,
                                                contentDescription = "Edit File",
                                                tint = pcAccentColor.copy(alpha = 0.8f),
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }

                                    // Rename button (using Tag icon to distinguish from Edit File content)
                                    IconButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            renameInputName = item.name
                                            renamingItem = item
                                        },
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(
                                            imageVector = PcIcons.Tag,
                                            contentDescription = "Rename",
                                            tint = pcAccentColor.copy(alpha = 0.8f),
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }

                                // Delete button (works for files and folders)
                                IconButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        deletingItem = item
                                    },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(
                                        imageVector = PcIcons.Trash,
                                        contentDescription = "Delete",
                                        tint = ErrorRed,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
}

private fun copyFileToPhoneClipboardAndShare(
    context: android.content.Context,
    localFile: java.io.File,
    fileName: String
) {
    try {
        val authority = "${context.packageName}.fileprovider"
        val contentUri = androidx.core.content.FileProvider.getUriForFile(context, authority, localFile)
        val extension = fileName.substringAfterLast('.', "").lowercase()
        val mimeType = android.webkit.MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension) ?: "*/*"

        val clipboardManager = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
        val clipData = android.content.ClipData.newUri(context.contentResolver, fileName, contentUri)
        clipboardManager.setPrimaryClip(clipData)

        Toast.makeText(context, "Copied '$fileName' to phone clipboard!", Toast.LENGTH_SHORT).show()

        val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(android.content.Intent.EXTRA_STREAM, contentUri)
            addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooserIntent = android.content.Intent.createChooser(shareIntent, "Share '$fileName'")
        chooserIntent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooserIntent)
    } catch (e: Exception) {
        android.util.Log.e("FileBrowser", "Failed to copy file to clipboard/share: ${e.message}", e)
        Toast.makeText(context, "Error sharing file: ${e.message}", Toast.LENGTH_LONG).show()
    }
}
