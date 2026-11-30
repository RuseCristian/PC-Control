package com.example.pccontrol.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.PaddingValues
import com.example.pccontrol.model.AuthMethod
import com.example.pccontrol.model.WolMethod
import com.example.pccontrol.network.ConnectionHealthChecker
import com.example.pccontrol.repository.ConnectionRepository
import com.example.pccontrol.ui.components.BaseScreenElement
import com.example.pccontrol.ui.components.CardLevel
import com.example.pccontrol.ui.components.ChipInputGroup
import com.example.pccontrol.ui.components.ColorPickerPalette
import com.example.pccontrol.ui.components.FormTabBar
import com.example.pccontrol.ui.components.FormTextField
import com.example.pccontrol.ui.components.BaseCard
import com.example.pccontrol.ui.components.SquarishButton
import com.example.pccontrol.ui.components.SquarishButtonVariant
import com.example.pccontrol.ui.theme.ErrorRed
import com.example.pccontrol.ui.theme.PcIcons
import com.example.pccontrol.viewmodel.ConnectionFormState
import com.example.pccontrol.viewmodel.ConnectionFormViewModel
import com.example.pccontrol.viewmodel.FormTab

@Composable
fun AddConnectionScreen(
    viewModel: ConnectionFormViewModel,
    repository: ConnectionRepository,
    onNavigateBack: () -> Unit,
    healthChecker: ConnectionHealthChecker? = null,
    modifier: Modifier = Modifier,
    cardOpacity: Float = 1.0f,
    showAccentGlow: Boolean = true
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadForCreate()
    }

    ConnectionFormScreenContent(
        title = "Add Connection",
        actionButtonText = "Add",
        uiState = uiState,
        repository = repository,
        viewModel = viewModel,
        onNavigateBack = onNavigateBack,
        healthChecker = healthChecker,
        cardOpacity = cardOpacity,
        showAccentGlow = showAccentGlow,
        modifier = modifier
    )
}

@Composable
fun ConnectionFormScreenContent(
    title: String,
    actionButtonText: String,
    uiState: ConnectionFormState,
    repository: ConnectionRepository,
    viewModel: ConnectionFormViewModel,
    onNavigateBack: () -> Unit,
    healthChecker: ConnectionHealthChecker? = null,
    modifier: Modifier = Modifier,
    cardOpacity: Float = 1.0f,
    showAccentGlow: Boolean = true
) {
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            try {
                val content = context.contentResolver.openInputStream(it)?.use { stream ->
                    stream.bufferedReader().use { reader -> reader.readText() }
                }
                if (!content.isNullOrBlank()) {
                    viewModel.updatePublicKeyPathOrContent(content.trim())
                } else {
                    viewModel.updatePublicKeyPathOrContent(it.path ?: it.toString())
                }
            } catch (e: Exception) {
                viewModel.updatePublicKeyPathOrContent(it.path ?: it.toString())
            }
        }
    }

    val defaultPrimary = MaterialTheme.colorScheme.primary
    val effectiveAccentColor = when {
        uiState.config.accentColorHex.equals("NONE", ignoreCase = true) -> defaultPrimary
        uiState.config.accentColorHex.equals("THEME", ignoreCase = true) -> defaultPrimary
        uiState.config.accentColorHex.isNotBlank() -> {
            try {
                Color(android.graphics.Color.parseColor(uiState.config.accentColorHex))
            } catch (e: Exception) {
                defaultPrimary
            }
        }
        else -> defaultPrimary
    }

    val primaryColor = effectiveAccentColor
    val onSurfaceText = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariantText = MaterialTheme.colorScheme.onSurfaceVariant

    val isActionEnabled = if (uiState.isEditMode) {
        uiState.isValid && uiState.isDirty
    } else {
        uiState.isValid
    }

    val isNoColor = !showAccentGlow || uiState.config.accentColorHex.isBlank() || uiState.config.accentColorHex.equals("NONE", ignoreCase = true)
    val formGlowColor = if (isNoColor) {
        null
    } else {
        effectiveAccentColor
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Connection") },
            text = { Text("Are you sure you want to delete \"${uiState.config.name}\"? This action cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        showDeleteDialog = false
                        viewModel.deleteConnection(repository)
                        onNavigateBack()
                    }
                ) {
                    Text("Delete", color = ErrorRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        showDeleteDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    BaseScreenElement(
        title = title,
        modifier = modifier,
        cardOpacity = cardOpacity,
        showAccentGlow = showAccentGlow,
        glowColor = effectiveAccentColor,
        onNavigateBack = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onNavigateBack()
        },
        navigationIcon = PcIcons.Clear,
        actions = {
            if (uiState.isEditMode) {
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        showDeleteDialog = true
                    },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = PcIcons.Trash,
                        contentDescription = "Delete Connection",
                        tint = ErrorRed,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            SquarishButton(
                text = actionButtonText,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    if (viewModel.saveConnection(repository, healthChecker)) {
                        onNavigateBack()
                    }
                },
                enabled = isActionEnabled,
                variant = SquarishButtonVariant.PRIMARY_CYAN,
                accentColor = primaryColor,
                height = 38.dp,
                cornerRadius = 8.dp
            )
        }
    ) {
        // Tab Bar with icons (General, Auth, Advanced)
        FormTabBar(
            selectedTab = uiState.selectedTab,
            onTabSelect = { tab ->
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.selectTab(tab)
            },
            accentColor = primaryColor,
            cardOpacity = cardOpacity
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Form Tab Content
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (uiState.selectedTab) {
                FormTab.GENERAL -> {
                    // Card 1: Connection Name (Required), Tags
                    item {
                        BaseCard(
                            modifier = Modifier.fillMaxWidth(),
                            cardOpacity = cardOpacity,
                            glowColor = formGlowColor,
                            showAccentGlow = showAccentGlow
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = PcIcons.Computer,
                                        contentDescription = null,
                                        tint = primaryColor,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "IDENTITY & TAGS",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = onSurfaceVariantText,
                                        letterSpacing = 0.8.sp
                                    )
                                }

                                Column {
                                    Text(text = "Connection Name *", fontSize = 12.sp, color = onSurfaceText, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    FormTextField(
                                        value = uiState.config.name,
                                        onValueChange = viewModel::updateName,
                                        placeholder = "e.g. Home-Pc, Ubuntu Server",
                                        leadingIcon = PcIcons.Computer,
                                        cardOpacity = cardOpacity,
                                        accentColor = primaryColor
                                    )
                                }

                                Column {
                                    Text(text = "Operating System", fontSize = 12.sp, color = onSurfaceText, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(6.dp))

                                    // OS selector chips: Windows vs Ubuntu
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        val isWindowsSelected = uiState.config.os.contains("Windows", ignoreCase = true) || uiState.config.os.contains("Win", ignoreCase = true)
                                        val isUbuntuSelected = uiState.config.os.contains("Ubuntu", ignoreCase = true)

                                        BaseCard(
                                            modifier = Modifier.weight(1f),
                                            level = CardLevel.Nested,
                                            selected = isWindowsSelected,
                                            glowColor = primaryColor,
                                            cardOpacity = cardOpacity,
                                            contentPadding = PaddingValues(vertical = 10.dp),
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                viewModel.updateOs("Windows")
                                            }
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center
                                            ) {
                                                Icon(
                                                    imageVector = PcIcons.Windows,
                                                    contentDescription = null,
                                                    tint = if (isWindowsSelected) primaryColor else onSurfaceVariantText,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "WINDOWS",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isWindowsSelected) onSurfaceText else onSurfaceVariantText
                                                )
                                            }
                                        }

                                        BaseCard(
                                            modifier = Modifier.weight(1f),
                                            level = CardLevel.Nested,
                                            selected = isUbuntuSelected,
                                            glowColor = primaryColor,
                                            cardOpacity = cardOpacity,
                                            contentPadding = PaddingValues(vertical = 10.dp),
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                viewModel.updateOs("Ubuntu")
                                            }
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center
                                            ) {
                                                Icon(
                                                    imageVector = PcIcons.Terminal,
                                                    contentDescription = null,
                                                    tint = if (isUbuntuSelected) primaryColor else onSurfaceVariantText,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "UBUNTU",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isUbuntuSelected) onSurfaceText else onSurfaceVariantText
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    FormTextField(
                                        value = uiState.config.os,
                                        onValueChange = viewModel::updateOs,
                                        placeholder = "e.g. Windows 11 Pro, Ubuntu 22.04 LTS",
                                        leadingIcon = if (uiState.config.os.contains("Win", ignoreCase = true)) PcIcons.Windows else PcIcons.Terminal,
                                        cardOpacity = cardOpacity,
                                        accentColor = primaryColor
                                    )
                                }

                                Column {
                                    Text(text = "Tags", fontSize = 12.sp, color = onSurfaceText, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    ChipInputGroup(
                                        tags = uiState.config.tags,
                                        tagInput = uiState.tagInput,
                                        onTagInputChange = viewModel::updateTagInput,
                                        onAddTag = viewModel::addTag,
                                        onRemoveTag = viewModel::removeTag,
                                        accentColor = primaryColor,
                                        cardOpacity = cardOpacity
                                    )
                                }
                            }
                        }
                    }

                    // Card 2: Host Address (Required), Local Address, SSH Port, MAC Address
                    item {
                        BaseCard(
                            modifier = Modifier.fillMaxWidth(),
                            cardOpacity = cardOpacity,
                            glowColor = formGlowColor,
                            showAccentGlow = showAccentGlow
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = PcIcons.Wifi,
                                        contentDescription = null,
                                        tint = primaryColor,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "NETWORK & ADDRESSES",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = onSurfaceVariantText,
                                        letterSpacing = 0.8.sp
                                    )
                                }

                                Column {
                                    Text(text = "Host Address (IP / Domain) *", fontSize = 12.sp, color = onSurfaceText, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    FormTextField(
                                        value = uiState.config.hostAddress,
                                        onValueChange = viewModel::updateHostAddress,
                                        placeholder = "e.g. 192.168.1.100 or ssh.domain.com",
                                        leadingIcon = PcIcons.Wifi,
                                        cardOpacity = cardOpacity,
                                        accentColor = primaryColor
                                    )
                                }

                                Column {
                                    Text(text = "Local Address (Optional)", fontSize = 12.sp, color = onSurfaceText, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    FormTextField(
                                        value = uiState.config.localAddress,
                                        onValueChange = viewModel::updateLocalAddress,
                                        placeholder = "e.g. 192.168.1.105",
                                        leadingIcon = PcIcons.Lan,
                                        cardOpacity = cardOpacity,
                                        accentColor = primaryColor
                                    )
                                }

                                Column {
                                    Text(text = "Wake-on-LAN Mechanism", fontSize = 12.sp, color = onSurfaceText, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(6.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        WolMethod.entries.forEach { method ->
                                            val isSelected = method == uiState.config.wolMethod
                                            val methodIcon = if (method == WolMethod.STANDARD) PcIcons.Bolt else PcIcons.Computer

                                            BaseCard(
                                                modifier = Modifier.weight(1f),
                                                level = CardLevel.Nested,
                                                selected = isSelected,
                                                glowColor = primaryColor,
                                                cardOpacity = cardOpacity,
                                                contentPadding = PaddingValues(vertical = 10.dp),
                                                onClick = {
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    viewModel.updateWolMethod(method)
                                                }
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.Center
                                                ) {
                                                    Icon(
                                                        imageVector = methodIcon,
                                                        contentDescription = null,
                                                        tint = if (isSelected) primaryColor else onSurfaceVariantText,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = method.label.uppercase(),
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isSelected) onSurfaceText else onSurfaceVariantText
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                if (uiState.config.wolMethod == WolMethod.STANDARD) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(text = "SSH Port", fontSize = 12.sp, color = onSurfaceText, fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            FormTextField(
                                                value = uiState.config.sshPort.toString(),
                                                onValueChange = viewModel::updateSshPort,
                                                placeholder = "22",
                                                leadingIcon = PcIcons.Hashtag,
                                                keyboardType = KeyboardType.Number,
                                                cardOpacity = cardOpacity,
                                                accentColor = primaryColor
                                            )
                                        }

                                        Column(modifier = Modifier.weight(1.5f)) {
                                            Text(text = "MAC Address (WoL)", fontSize = 12.sp, color = onSurfaceText, fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            FormTextField(
                                                value = uiState.config.macAddress,
                                                onValueChange = viewModel::updateMacAddress,
                                                placeholder = "00:11:22:33:44:55",
                                                leadingIcon = PcIcons.Cpu,
                                                cardOpacity = cardOpacity,
                                                accentColor = primaryColor
                                            )
                                        }
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(text = "SSH Port", fontSize = 12.sp, color = onSurfaceText, fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            FormTextField(
                                                value = uiState.config.sshPort.toString(),
                                                onValueChange = viewModel::updateSshPort,
                                                placeholder = "22",
                                                leadingIcon = PcIcons.Hashtag,
                                                keyboardType = KeyboardType.Number,
                                                cardOpacity = cardOpacity,
                                                accentColor = primaryColor
                                            )
                                        }

                                        Column(modifier = Modifier.weight(1.5f)) {
                                            Text(text = "MAC Address (Optional)", fontSize = 12.sp, color = onSurfaceText, fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            FormTextField(
                                                value = uiState.config.macAddress,
                                                onValueChange = viewModel::updateMacAddress,
                                                placeholder = "00:11:22:33:44:55",
                                                leadingIcon = PcIcons.Cpu,
                                                cardOpacity = cardOpacity,
                                                accentColor = primaryColor
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1.5f)) {
                                            Text(text = "Hardware Key Combination", fontSize = 12.sp, color = onSurfaceText, fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            FormTextField(
                                                value = uiState.config.externalWakeKey,
                                                onValueChange = viewModel::updateExternalWakeKey,
                                                placeholder = "e.g. A1B2C3D4 or key string",
                                                leadingIcon = PcIcons.Key,
                                                cardOpacity = cardOpacity,
                                                accentColor = primaryColor
                                            )
                                        }

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(text = "Hardware Port", fontSize = 12.sp, color = onSurfaceText, fontWeight = FontWeight.Bold)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            FormTextField(
                                                value = uiState.config.externalWakePort.toString(),
                                                onValueChange = viewModel::updateExternalWakePort,
                                                placeholder = "9090",
                                                leadingIcon = PcIcons.Hashtag,
                                                keyboardType = KeyboardType.Number,
                                                cardOpacity = cardOpacity,
                                                accentColor = primaryColor
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Card 3: Appearance Color Palette
                    item {
                        BaseCard(
                            modifier = Modifier.fillMaxWidth(),
                            cardOpacity = cardOpacity,
                            glowColor = formGlowColor,
                            showAccentGlow = showAccentGlow
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = PcIcons.Palette,
                                        contentDescription = null,
                                        tint = primaryColor,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "BADGE ACCENT COLOR",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = onSurfaceVariantText,
                                        letterSpacing = 0.8.sp
                                    )
                                }
                                ColorPickerPalette(
                                    selectedHex = uiState.config.accentColorHex,
                                    onColorSelect = viewModel::updateAccentColorHex
                                )
                            }
                        }
                    }

                    if (uiState.isEditMode) {
                        item {
                            SquarishButton(
                                text = "Delete Connection",
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    showDeleteDialog = true
                                },
                                icon = PcIcons.Trash,
                                variant = SquarishButtonVariant.DANGER,
                                height = 42.dp,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                FormTab.AUTH -> {
                    // Card 1: SSH User (Required), Auth Method Selector
                    item {
                        BaseCard(
                            modifier = Modifier.fillMaxWidth(),
                            cardOpacity = cardOpacity,
                            glowColor = formGlowColor,
                            showAccentGlow = showAccentGlow
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = PcIcons.User,
                                        contentDescription = null,
                                        tint = primaryColor,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "SSH CREDENTIALS",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = onSurfaceVariantText,
                                        letterSpacing = 0.8.sp
                                    )
                                }

                                Column {
                                    Text(text = "SSH Username *", fontSize = 12.sp, color = onSurfaceText, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    FormTextField(
                                        value = uiState.config.sshUser,
                                        onValueChange = viewModel::updateSshUser,
                                        placeholder = "e.g. root, ubuntu, admin",
                                        leadingIcon = PcIcons.User,
                                        cardOpacity = cardOpacity,
                                        accentColor = primaryColor
                                    )
                                }

                                Column {
                                    Text(text = "Authentication Method", fontSize = 12.sp, color = onSurfaceText, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    BaseCard(
                                        modifier = Modifier.fillMaxWidth(),
                                        level = CardLevel.Nested,
                                        cardOpacity = cardOpacity,
                                        contentPadding = PaddingValues(4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            AuthMethod.entries.forEach { method ->
                                                val isSelected = method == uiState.config.authMethod
                                                val authIcon = if (method == AuthMethod.PASSWORD) PcIcons.Lock else PcIcons.Key
                                                BaseCard(
                                                    modifier = Modifier.weight(1f),
                                                    level = CardLevel.Nested,
                                                    selected = isSelected,
                                                    glowColor = primaryColor,
                                                    cardOpacity = cardOpacity,
                                                    contentPadding = PaddingValues(vertical = 10.dp),
                                                    onClick = {
                                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        viewModel.updateAuthMethod(method)
                                                    }
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = authIcon,
                                                            contentDescription = null,
                                                            tint = if (isSelected) primaryColor else onSurfaceVariantText,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(
                                                            text = method.label.uppercase(),
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (isSelected) onSurfaceText else onSurfaceVariantText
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

                    // Card 2 (Conditional): Password vs Public Key
                    item {
                        BaseCard(
                            modifier = Modifier.fillMaxWidth(),
                            cardOpacity = cardOpacity,
                            glowColor = formGlowColor,
                            showAccentGlow = showAccentGlow
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                if (uiState.config.authMethod == AuthMethod.PASSWORD) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = PcIcons.Lock,
                                            contentDescription = null,
                                            tint = primaryColor,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "PASSWORD AUTHENTICATION",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = onSurfaceVariantText,
                                            letterSpacing = 0.8.sp
                                        )
                                    }

                                    Column {
                                        Text(text = "SSH Password", fontSize = 12.sp, color = onSurfaceText, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        FormTextField(
                                            value = uiState.config.password,
                                            onValueChange = viewModel::updatePassword,
                                            placeholder = "Enter SSH password",
                                            leadingIcon = PcIcons.Lock,
                                            isPassword = true,
                                            isPasswordVisible = uiState.isPasswordVisible,
                                            trailingIcon = PcIcons.Lock,
                                            onTrailingIconClick = viewModel::togglePasswordVisibility,
                                            cardOpacity = cardOpacity,
                                            accentColor = primaryColor
                                        )
                                    }
                                } else {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = PcIcons.Key,
                                            contentDescription = null,
                                            tint = primaryColor,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "PUBLIC KEY AUTHENTICATION",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = onSurfaceVariantText,
                                            letterSpacing = 0.8.sp
                                        )
                                    }

                                    Column {
                                        Text(text = "Public Key Path or Raw String", fontSize = 12.sp, color = onSurfaceText, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        FormTextField(
                                            value = uiState.config.publicKeyPathOrContent,
                                            onValueChange = viewModel::updatePublicKeyPathOrContent,
                                            placeholder = "~/.ssh/id_ed25519 or paste key string",
                                            leadingIcon = PcIcons.Key,
                                            singleLine = false,
                                            minLines = 3,
                                            cardOpacity = cardOpacity,
                                            accentColor = primaryColor
                                        )
                                    }

                                    SquarishButton(
                                        text = "Browse Key File",
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            filePickerLauncher.launch(arrayOf("*/*"))
                                        },
                                        icon = PcIcons.FolderOpen,
                                        variant = SquarishButtonVariant.SECONDARY_DARK,
                                        accentColor = primaryColor,
                                        height = 38.dp,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Column {
                                        Text(text = "Key Passphrase (Optional)", fontSize = 12.sp, color = onSurfaceText, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        FormTextField(
                                            value = uiState.config.passphrase,
                                            onValueChange = viewModel::updatePassphrase,
                                            placeholder = "Passphrase if key is encrypted",
                                            leadingIcon = PcIcons.Lock,
                                            isPassword = true,
                                            isPasswordVisible = uiState.isPasswordVisible,
                                            trailingIcon = PcIcons.Lock,
                                            onTrailingIconClick = viewModel::togglePasswordVisibility,
                                            cardOpacity = cardOpacity,
                                            accentColor = primaryColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                FormTab.ADVANCED -> {
                    item {
                        BaseCard(
                            modifier = Modifier.fillMaxWidth(),
                            cardOpacity = cardOpacity,
                            glowColor = formGlowColor,
                            showAccentGlow = showAccentGlow
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = PcIcons.Document,
                                        contentDescription = null,
                                        tint = primaryColor,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "ADDITIONAL NOTES & DESCRIPTION",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = onSurfaceVariantText,
                                        letterSpacing = 0.8.sp
                                    )
                                }
                                FormTextField(
                                    value = uiState.config.description,
                                    onValueChange = viewModel::updateDescription,
                                    placeholder = "Add server notes, environment details, or instructions...",
                                    leadingIcon = PcIcons.Document,
                                    singleLine = false,
                                    minLines = 4,
                                    cardOpacity = cardOpacity,
                                    accentColor = primaryColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}