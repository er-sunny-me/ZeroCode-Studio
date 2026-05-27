package com.zerocode.studio.ui.screens.settings

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zerocode.studio.data.model.AiProvider
import com.zerocode.studio.data.model.CustomProvider
import com.zerocode.studio.ui.components.GradientButton
import com.zerocode.studio.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var apiKeyVisible by remember { mutableStateOf(false) }
    var expoTokenVisible by remember { mutableStateOf(false) }

    var expandedProvider by remember { mutableStateOf(false) }
    var expandedModel by remember { mutableStateOf(false) }
    
    val isPythonInstalled by viewModel.isPythonInstalled.collectAsStateWithLifecycle()
    val isDownloading by viewModel.isDownloading.collectAsStateWithLifecycle()
    val downloadProgress by viewModel.downloadProgress.collectAsStateWithLifecycle()
    val downloadError by viewModel.downloadError.collectAsStateWithLifecycle()

    var showCustomProviderDialog by remember { mutableStateOf(false) }
    var editingCustomProvider by remember { mutableStateOf<CustomProvider?>(null) }
    val isCustomProviderSelected = uiState.customProviders.any { it.id == uiState.llmProviderId }

    if (showCustomProviderDialog) {
        CustomProviderDialog(
            initialProvider = editingCustomProvider,
            onDismiss = {
                showCustomProviderDialog = false
                editingCustomProvider = null
            },
            onSave = { provider ->
                viewModel.saveCustomProvider(provider)
                viewModel.onProviderChange(provider.id, provider.models.firstOrNull()?.id ?: "")
                showCustomProviderDialog = false
                editingCustomProvider = null
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PitchBlack)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextSecondary)
                }
                Text(
                    "Settings ⚙️",
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    fontSize = 20.sp
                )
            }

            Spacer(Modifier.height(8.dp))

            // API Keys section
            SectionHeader("🔑 API Keys")

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                // AI Provider & Model
                SettingsCard {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🤖", fontSize = 18.sp)
                            Spacer(Modifier.width(8.dp))
                            Text("AI Provider", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.height(12.dp))
                        
                        // Provider Dropdown
                        val selectedProviderName = if (isCustomProviderSelected) {
                            uiState.customProviders.find { it.id == uiState.llmProviderId }?.displayName ?: uiState.llmProviderId
                        } else {
                            try { AiProvider.valueOf(uiState.llmProviderId).displayName } catch (e: Exception) { "OpenRouter" }
                        }

                        ExposedDropdownMenuBox(
                            expanded = expandedProvider,
                            onExpandedChange = { expandedProvider = !expandedProvider }
                        ) {
                            OutlinedTextField(
                                value = selectedProviderName,
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedProvider) },
                                modifier = Modifier.menuAnchor().fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    cursorColor = CrimsonRed,
                                    focusedBorderColor = CrimsonRed,
                                    unfocusedBorderColor = BorderColor
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                            ExposedDropdownMenu(
                                expanded = expandedProvider,
                                onDismissRequest = { expandedProvider = false },
                                modifier = Modifier.background(CardSurface)
                            ) {
                                AiProvider.values().forEach { provider ->
                                    DropdownMenuItem(
                                        text = { Text(provider.displayName, color = TextPrimary) },
                                        onClick = {
                                            viewModel.onProviderChange(provider.name, provider.defaultModel)
                                            expandedProvider = false
                                        }
                                    )
                                }
                                
                                if (uiState.customProviders.isNotEmpty()) {
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = BorderColor)
                                    uiState.customProviders.forEach { customProvider ->
                                        DropdownMenuItem(
                                            text = { Text(customProvider.displayName, color = TextPrimary) },
                                            onClick = {
                                                viewModel.onProviderChange(customProvider.id, customProvider.models.firstOrNull()?.id ?: "")
                                                expandedProvider = false
                                            }
                                        )
                                    }
                                }
                                
                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = BorderColor)
                                DropdownMenuItem(
                                    text = { Text("+ Add custom provider", color = CrimsonRed) },
                                    onClick = {
                                        expandedProvider = false
                                        editingCustomProvider = null
                                        showCustomProviderDialog = true
                                    }
                                )
                            }
                        }

                        if (isCustomProviderSelected) {
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = {
                                        editingCustomProvider = uiState.customProviders.find { it.id == uiState.llmProviderId }
                                        showCustomProviderDialog = true
                                    }
                                ) {
                                    Text("Edit provider", color = NeonRed, fontSize = 12.sp)
                                }
                                TextButton(
                                    onClick = {
                                        viewModel.deleteCustomProvider(uiState.llmProviderId)
                                    }
                                ) {
                                    Text("Delete provider", color = ErrorRed, fontSize = 12.sp)
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Model", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.weight(1f))
                            if (uiState.isSyncingModels) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), color = CrimsonRed, strokeWidth = 2.dp)
                            } else {
                                IconButton(onClick = viewModel::syncModels, modifier = Modifier.size(24.dp)) {
                                    Icon(Icons.Default.Refresh, contentDescription = "Sync Models", tint = NeonRed)
                                }
                            }
                        }
                        if (uiState.syncError != null) {
                            Spacer(Modifier.height(4.dp))
                            Text(uiState.syncError!!, color = ErrorRed, fontSize = 12.sp)
                        }
                        Spacer(Modifier.height(8.dp))

                        // Model Dropdown
                        // Model Dropdown
                        Box(modifier = Modifier.fillMaxWidth().clickable { expandedModel = true }) {
                            OutlinedTextField(
                                value = uiState.llmModel,
                                onValueChange = {},
                                readOnly = true,
                                enabled = false,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedModel) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    disabledTextColor = TextPrimary,
                                    disabledBorderColor = BorderColor,
                                    disabledTrailingIconColor = TextSecondary
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }

                        if (expandedModel) {
                            androidx.compose.ui.window.Dialog(onDismissRequest = { expandedModel = false }) {
                                var searchQuery by remember { mutableStateOf("") }
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .fillMaxHeight(0.8f)
                                        .background(CardSurface, RoundedCornerShape(12.dp))
                                        .padding(16.dp)
                                ) {
                                    OutlinedTextField(
                                        value = searchQuery,
                                        onValueChange = { searchQuery = it },
                                        modifier = Modifier.fillMaxWidth(),
                                        placeholder = { Text("Search models...", color = TextMuted) },
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = TextPrimary,
                                            unfocusedTextColor = TextPrimary,
                                            cursorColor = CrimsonRed,
                                            focusedBorderColor = CrimsonRed,
                                            unfocusedBorderColor = BorderColor
                                        ),
                                        shape = RoundedCornerShape(8.dp),
                                        singleLine = true
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                                        items(uiState.availableModels.filter { it.contains(searchQuery, ignoreCase = true) }) { model ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        viewModel.onModelChange(model)
                                                        expandedModel = false
                                                    }
                                                    .padding(vertical = 12.dp, horizontal = 8.dp)
                                            ) {
                                                Text(
                                                    model,
                                                    color = if (model == uiState.llmModel) CrimsonRed else TextPrimary,
                                                    fontSize = 14.sp,
                                                    fontWeight = if (model == uiState.llmModel) FontWeight.Bold else FontWeight.Normal
                                                )
                                            }
                                            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(BorderColor.copy(alpha = 0.5f)))
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                        
                        if (!isCustomProviderSelected) {
                            val provider = try { AiProvider.valueOf(uiState.llmProviderId) } catch (e: Exception) { AiProvider.OPENROUTER }
                            val (keyTitle, keyHint, keyValue, onKeyChange) = when (provider) {
                                AiProvider.NVIDIA -> listOf("NVIDIA API Key", "nvapi-...", uiState.nvidiaKey, viewModel::onNvidiaKeyChange)
                                AiProvider.OPENAI -> listOf("OpenAI API Key", "sk-...", uiState.openaiKey, viewModel::onOpenAiKeyChange)
                                AiProvider.GROQ -> listOf("Groq API Key", "gsk_...", uiState.groqKey, viewModel::onGroqKeyChange)
                                AiProvider.OPENROUTER -> listOf("OpenRouter API Key", "sk-or-v1-...", uiState.openRouterKey, viewModel::onOpenRouterKeyChange)
                                AiProvider.GEMINI -> listOf("Gemini API Key", "AIza...", uiState.geminiKey, viewModel::onGeminiKeyChange)
                                AiProvider.ANTHROPIC -> listOf("Anthropic API Key", "sk-ant-...", uiState.anthropicKey, viewModel::onAnthropicKeyChange)
                                AiProvider.DEEPSEEK -> listOf("DeepSeek API Key", "sk-...", uiState.deepseekKey, viewModel::onDeepSeekKeyChange)
                                AiProvider.MISTRAL -> listOf("Mistral API Key", "...", uiState.mistralKey, viewModel::onMistralKeyChange)
                                AiProvider.COHERE -> listOf("Cohere API Key", "...", uiState.cohereKey, viewModel::onCohereKeyChange)
                                AiProvider.TOGETHER -> listOf("Together API Key", "...", uiState.togetherKey, viewModel::onTogetherKeyChange)
                                AiProvider.FIREWORKS -> listOf("Fireworks API Key", "fw_...", uiState.fireworksKey, viewModel::onFireworksKeyChange)
                            }

                            Text(keyTitle as String, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(8.dp))
                            ApiKeyTextField(
                                value = keyValue as String,
                                onValueChange = onKeyChange as (String) -> Unit,
                                placeholder = keyHint as String,
                                isVisible = apiKeyVisible,
                                onVisibilityToggle = { apiKeyVisible = !apiKeyVisible }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Expo Token
                SettingsCard {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("📱", fontSize = 18.sp)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Expo Access Token",
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "expo.dev → Account → Access Tokens",
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                        Spacer(Modifier.height(12.dp))
                        ApiKeyTextField(
                            value = uiState.expoToken,
                            onValueChange = viewModel::onExpoTokenChange,
                            placeholder = "expo_xxxxxxxxxxxxxxxxxxxxxxxx",
                            isVisible = expoTokenVisible,
                            onVisibilityToggle = { expoTokenVisible = !expoTokenVisible }
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Expo Username
                SettingsCard {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("👤", fontSize = 18.sp)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Expo Username",
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("Aapka expo.dev username", color = TextMuted, fontSize = 12.sp)
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = uiState.expoUsername,
                            onValueChange = viewModel::onExpoUsernameChange,
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("myusername", color = TextMuted, fontSize = 14.sp) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                cursorColor = CrimsonRed,
                                focusedBorderColor = CrimsonRed,
                                unfocusedBorderColor = BorderColor
                            ),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // Real-time Search APIs
            SectionHeader("🔍 Real-time Search APIs")
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                SettingsCard {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🌐", fontSize = 18.sp)
                            Spacer(Modifier.width(8.dp))
                            Text("Active Search Provider", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.height(12.dp))
                        
                        var expandedSearchProvider by remember { mutableStateOf(false) }
                        val searchProviders = listOf("NONE", "TAVILY", "BRAVE", "FIRECRAWL")
                        
                        ExposedDropdownMenuBox(
                            expanded = expandedSearchProvider,
                            onExpandedChange = { expandedSearchProvider = !expandedSearchProvider }
                        ) {
                            OutlinedTextField(
                                value = uiState.activeSearchProvider,
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedSearchProvider) },
                                modifier = Modifier.menuAnchor().fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    cursorColor = CrimsonRed,
                                    focusedBorderColor = CrimsonRed,
                                    unfocusedBorderColor = BorderColor
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                            ExposedDropdownMenu(
                                expanded = expandedSearchProvider,
                                onDismissRequest = { expandedSearchProvider = false },
                                modifier = Modifier.background(CardSurface)
                            ) {
                                searchProviders.forEach { provider ->
                                    DropdownMenuItem(
                                        text = { Text(provider, color = TextPrimary) },
                                        onClick = {
                                            viewModel.onActiveSearchProviderChange(provider)
                                            expandedSearchProvider = false
                                        }
                                    )
                                }
                            }
                        }
                        
                        Spacer(Modifier.height(12.dp))
                        
                        if (uiState.activeSearchProvider == "TAVILY") {
                            Text("Tavily API Key", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(8.dp))
                            ApiKeyTextField(
                                value = uiState.tavilyKey,
                                onValueChange = viewModel::onTavilyKeyChange,
                                placeholder = "tvly-...",
                                isVisible = apiKeyVisible,
                                onVisibilityToggle = { apiKeyVisible = !apiKeyVisible }
                            )
                        }

                        if (uiState.activeSearchProvider == "BRAVE") {
                            Text("Brave API Key", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(8.dp))
                            ApiKeyTextField(
                                value = uiState.braveKey,
                                onValueChange = viewModel::onBraveKeyChange,
                                placeholder = "BSA...",
                                isVisible = apiKeyVisible,
                                onVisibilityToggle = { apiKeyVisible = !apiKeyVisible }
                            )
                        }

                        if (uiState.activeSearchProvider == "FIRECRAWL") {
                            Text("Firecrawl API Key", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(8.dp))
                            ApiKeyTextField(
                                value = uiState.firecrawlKey,
                                onValueChange = viewModel::onFirecrawlKeyChange,
                                placeholder = "fc-...",
                                isVisible = apiKeyVisible,
                                onVisibilityToggle = { apiKeyVisible = !apiKeyVisible }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // Language Manager
            SectionHeader("📦 Language Manager")
            SettingsCard(modifier = Modifier.padding(horizontal = 20.dp)) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🐍", fontSize = 18.sp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Python Offline Engine",
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Download the Skulpt engine (~1.5 MB) to run Python code 100% offline.",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                    Spacer(Modifier.height(16.dp))

                    if (isPythonInstalled) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Installed", color = SuccessGreen, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        }
                    } else if (isDownloading) {
                        Column {
                            LinearProgressIndicator(
                                progress = downloadProgress,
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                color = CrimsonRed,
                                trackColor = CardSurface
                            )
                            Spacer(Modifier.height(8.dp))
                            Text("Downloading... ${(downloadProgress * 100).toInt()}%", color = TextMuted, fontSize = 12.sp)
                        }
                    } else {
                        Column {
                            Button(
                                onClick = viewModel::downloadPython,
                                colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(if (downloadError != null) "Retry Download" else "Download", color = Color.White)
                            }
                            if (downloadError != null) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "Error: $downloadError",
                                    color = ErrorRed,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // Save button
            AnimatedVisibility(
                visible = uiState.isSaved,
                modifier = Modifier.padding(horizontal = 20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SuccessGreen.copy(alpha = 0.1f))
                        .border(1.dp, SuccessGreen.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null,
                            tint = SuccessGreen, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Settings save ho gayi! ✓", color = SuccessGreen, fontWeight = FontWeight.SemiBold)
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            GradientButton(
                text = "💾  Save Settings",
                onClick = viewModel::saveSettings,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(56.dp)
            )

            Spacer(Modifier.height(32.dp))

            // How to get keys section
            SectionHeader("📖 Keys Kaise Milenge?")

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                HelpCard(
                    step = "1",
                    title = "NVIDIA API Key",
                    description = "build.nvidia.com → Sign Up → Dashboard → Get API Key"
                )
                Spacer(Modifier.height(10.dp))
                HelpCard(
                    step = "2",
                    title = "Groq / OpenAI Key",
                    description = "console.groq.com / platform.openai.com → API Keys → Create"
                )
                Spacer(Modifier.height(10.dp))
                HelpCard(
                    step = "3",
                    title = "Expo Account",
                    description = "expo.dev → Sign Up → Account Settings → Access Tokens"
                )
            }

            Spacer(Modifier.height(24.dp))

            // App info
            SectionHeader("ℹ️ App Info")
            SettingsCard(modifier = Modifier.padding(horizontal = 20.dp)) {
                Column {
                    InfoRow("Version", "1.0.0")
                    InfoRow("Build Service", "EAS Build")
                    InfoRow("Made with", "❤️ + Kotlin + Compose")
                }
            }

            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        color = TextSecondary,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
    )
}

@Composable
private fun SettingsCard(
    modifier: Modifier = Modifier.padding(horizontal = 20.dp),
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(modifier)
            .clip(RoundedCornerShape(16.dp))
            .background(CardSurface)
            .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
            .padding(20.dp)
    ) {
        content()
    }
}

@Composable
private fun ApiKeyTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isVisible: Boolean,
    onVisibilityToggle: () -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(placeholder, color = TextMuted, fontSize = 12.sp) },
        visualTransformation = if (isVisible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = onVisibilityToggle) {
                Icon(
                    if (isVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription = "Toggle visibility",
                    tint = TextSecondary
                )
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            cursorColor = CrimsonRed,
            focusedBorderColor = CrimsonRed,
            unfocusedBorderColor = BorderColor
        ),
        shape = RoundedCornerShape(12.dp),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
    )
}

@Composable
private fun HelpCard(step: String, title: String, description: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CardSurface)
            .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(androidx.compose.foundation.shape.CircleShape)
                .background(CrimsonRed.copy(alpha = 0.2f))
                .border(1.dp, CrimsonRed, androidx.compose.foundation.shape.CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(step, color = CrimsonRed, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Spacer(Modifier.height(3.dp))
            Text(description, color = TextSecondary, fontSize = 12.sp, lineHeight = 18.sp)
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = TextSecondary, fontSize = 13.sp)
        Text(value, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}
