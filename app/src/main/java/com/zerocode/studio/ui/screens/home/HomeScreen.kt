package com.zerocode.studio.ui.screens.home

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.viewinterop.AndroidView
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebChromeClient
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zerocode.studio.data.model.AiProvider
import com.zerocode.studio.data.model.GenerationState
import com.zerocode.studio.ui.components.CodeEditor
import com.zerocode.studio.ui.components.FileExplorer
import com.zerocode.studio.ui.components.GradientButton
import com.zerocode.studio.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToPreview: (Long) -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    val files by viewModel.files.collectAsStateWithLifecycle()
    val selectedFile by viewModel.selectedFile.collectAsStateWithLifecycle()
    val fileContent by viewModel.fileContent.collectAsStateWithLifecycle()
    val terminalOutput by viewModel.terminalOutput.collectAsStateWithLifecycle()
    val isExecuting by viewModel.isExecuting.collectAsStateWithLifecycle()
    val bottomPaneState by viewModel.bottomPaneState.collectAsStateWithLifecycle()
    
    val chatHistory by viewModel.chatHistory.collectAsStateWithLifecycle()
    val isChatting by viewModel.isChatting.collectAsStateWithLifecycle()
    val isAskMode by viewModel.isAskMode.collectAsStateWithLifecycle()

    val workspaceSelected by viewModel.workspaceSelected.collectAsStateWithLifecycle()

    // Model/provider from ViewModel
    val currentProvider by viewModel.currentProvider.collectAsStateWithLifecycle()
    val currentModel by viewModel.currentModel.collectAsStateWithLifecycle()
    val availableModels by viewModel.availableModels.collectAsStateWithLifecycle()

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current

    val folderLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            viewModel.setWorkspaceUri(uri)
        }
    }

    // Auto-save file content changes
    LaunchedEffect(fileContent) {
        viewModel.saveCurrentFile()
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = DeepObsidian,
                drawerShape = RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp)
            ) {
                FileExplorer(
                    files = files,
                    selectedFile = selectedFile,
                    onFileSelected = {
                        viewModel.selectFile(it)
                        scope.launch { drawerState.close() }
                    },
                    onCreateFile = { viewModel.createNewFile(it) },
                    onDeleteFile = { viewModel.deleteFile(it) },
                    onRenameFile = { file, newName -> viewModel.renameFile(file, newName) },
                    onChangeWorkspace = { folderLauncher.launch(null) },
                    onClearWorkspace = {
                        viewModel.clearWorkspace()
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.fillMaxHeight()
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = selectedFile?.name ?: "ZeroCode Studio",
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu", tint = TextPrimary)
                        }
                    },
                    actions = {
                        // Run button
                        IconButton(onClick = {
                            val fileName = selectedFile?.name ?: ""
                            if (viewModel.isExecutable(fileName)) {
                                viewModel.runCode()
                            } else if (uiState is GenerationState.Success) {
                                onNavigateToPreview((uiState as GenerationState.Success).projectId)
                            }
                        }) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Run", tint = SuccessGreen)
                        }
                        // Settings
                        IconButton(onClick = onNavigateToSettings) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings", tint = TextSecondary)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = DeepObsidian
                    )
                )
            },
            containerColor = DeepObsidian
        ) { padding ->
            Box(modifier = Modifier.padding(padding).fillMaxSize()) {
                if (!workspaceSelected) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.FolderOpen, contentDescription = null, tint = TextMuted, modifier = Modifier.size(64.dp))
                            Spacer(Modifier.height(16.dp))
                            Text("No Workspace Selected", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Text("Open a folder from your device to start coding.", color = TextSecondary, fontSize = 14.sp)
                            Spacer(Modifier.height(24.dp))
                            GradientButton(
                                text = "Open Folder",
                                onClick = { folderLauncher.launch(null) },
                                modifier = Modifier.width(200.dp).height(50.dp)
                            )
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        val showBottomPane = bottomPaneState != BottomPaneState.HIDDEN
                        
                        Box(modifier = Modifier.weight(if (showBottomPane) 0.55f else 1f)) {
                            if (selectedFile != null) {
                                Column(modifier = Modifier.fillMaxSize()) {
                                    // --- TAB BAR ---
                                    var isPreviewMode by remember(selectedFile?.uri) { mutableStateOf(false) }
                                    val openFiles by viewModel.openFiles.collectAsStateWithLifecycle()
                                    if (openFiles.isNotEmpty()) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(CardSurface)
                                                .border(1.dp, BorderColor),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            LazyRow(
                                                modifier = Modifier.weight(1f),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                items(openFiles) { file ->
                                                val isSelectedTab = file.uri == selectedFile?.uri
                                                Row(
                                                    modifier = Modifier
                                                        .background(if (isSelectedTab) DeepObsidian else Color.Transparent)
                                                        .clickable { viewModel.selectFile(file) }
                                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = file.name ?: "Unknown",
                                                        color = if (isSelectedTab) TextPrimary else TextSecondary,
                                                        fontSize = 13.sp,
                                                        modifier = Modifier.padding(end = 8.dp)
                                                    )
                                                    Icon(
                                                        imageVector = Icons.Default.Close,
                                                        contentDescription = "Close Tab",
                                                        tint = if (isSelectedTab) TextSecondary else TextMuted,
                                                        modifier = Modifier
                                                            .size(14.dp)
                                                            .clickable { viewModel.closeFile(file) }
                                                    )
                                                }
                                                if (file != openFiles.last()) {
                                                    Box(modifier = Modifier.height(16.dp).width(1.dp).background(BorderColor))
                                                }
                                            }
                                        }
                                        if (selectedFile?.name?.lowercase()?.endsWith(".html") == true) {
                                            Row(
                                                modifier = Modifier
                                                    .padding(horizontal = 8.dp)
                                                    .background(DeepObsidian, RoundedCornerShape(6.dp))
                                                    .border(1.dp, BorderColor, RoundedCornerShape(6.dp)),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp))
                                                        .background(if (!isPreviewMode) CrimsonRed.copy(alpha = 0.2f) else Color.Transparent)
                                                        .clickable { isPreviewMode = false }
                                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                                ) {
                                                    Text("Code", color = if (!isPreviewMode) CrimsonRed else TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(topEnd = 6.dp, bottomEnd = 6.dp))
                                                        .background(if (isPreviewMode) CrimsonRed.copy(alpha = 0.2f) else Color.Transparent)
                                                        .clickable { isPreviewMode = true }
                                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                                ) {
                                                    Text("Preview", color = if (isPreviewMode) CrimsonRed else TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                        }
                                    }
                                    // --- END TAB BAR ---

                                    Box(modifier = Modifier.weight(1f)) {
                                        if (isPreviewMode) {
                                            AndroidView(
                                                factory = { context ->
                                                    WebView(context).apply {
                                                        settings.javaScriptEnabled = true
                                                        settings.domStorageEnabled = true
                                                        webViewClient = WebViewClient()
                                                        webChromeClient = WebChromeClient()
                                                        setBackgroundColor(android.graphics.Color.WHITE)
                                                    }
                                                },
                                                update = { webView ->
                                                    webView.loadDataWithBaseURL(null, fileContent, "text/html", "UTF-8", null)
                                                },
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        } else {
                                            CodeEditor(
                                                code = fileContent,
                                                onCodeChange = viewModel::updateFileContent
                                            )
                                        }
                                    }
                                }
                            } else {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("No file selected", color = TextMuted)
                                }
                            }
                        }
                        
                        AnimatedVisibility(
                            visible = showBottomPane,
                            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                            modifier = Modifier.weight(0.45f)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(CardSurface)
                                    .border(1.dp, BorderColor)
                            ) {
                                // Bottom Pane Tab Header
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(DeepObsidian),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val isTerminal = bottomPaneState == BottomPaneState.TERMINAL
                                    val isCopilotTab = bottomPaneState == BottomPaneState.COPILOT

                                    Row(
                                        modifier = Modifier
                                            .background(if (isTerminal) CardSurface else Color.Transparent)
                                            .clickable { viewModel.setBottomPaneState(BottomPaneState.TERMINAL) }
                                            .padding(horizontal = 14.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Terminal, contentDescription = "Terminal", tint = if (isTerminal) TextPrimary else TextSecondary, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Terminal", color = if (isTerminal) TextPrimary else TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                    }

                                    Row(
                                        modifier = Modifier
                                            .background(if (isCopilotTab) CardSurface else Color.Transparent)
                                            .clickable { viewModel.setBottomPaneState(BottomPaneState.COPILOT) }
                                            .padding(horizontal = 14.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.SmartToy, contentDescription = "AI", tint = if (isCopilotTab) NeonRed else TextSecondary, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("AI Chat", color = if (isCopilotTab) TextPrimary else TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                    }

                                    Spacer(Modifier.weight(1f))

                                    if (isTerminal) {
                                        if (isExecuting) {
                                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = SuccessGreen, strokeWidth = 2.dp)
                                            Spacer(Modifier.width(12.dp))
                                        }
                                        Icon(
                                            Icons.Default.ContentCopy, 
                                            contentDescription = "Copy Output", 
                                            tint = TextSecondary,
                                            modifier = Modifier.size(18.dp).clickable { 
                                                clipboardManager.setText(AnnotatedString(terminalOutput))
                                            }
                                        )
                                        Spacer(Modifier.width(12.dp))
                                    }

                                    if (isCopilotTab) {
                                        Icon(
                                            Icons.Default.DeleteOutline,
                                            contentDescription = "Clear Chat",
                                            tint = TextSecondary,
                                            modifier = Modifier.size(18.dp).clickable { viewModel.clearChat() }
                                        )
                                        Spacer(Modifier.width(12.dp))
                                    }
                                    
                                    Box(
                                        modifier = Modifier
                                            .clickable { viewModel.setBottomPaneState(BottomPaneState.HIDDEN) }
                                            .padding(end = 12.dp, top = 4.dp, bottom = 4.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Close, 
                                            contentDescription = "Close", 
                                            tint = TextSecondary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                // Bottom Pane Content
                                if (bottomPaneState == BottomPaneState.TERMINAL) {
                                    val scrollState = rememberScrollState()
                                    var commandInput by remember { mutableStateOf("") }
                                    LaunchedEffect(terminalOutput) {
                                        scrollState.animateScrollTo(scrollState.maxValue)
                                    }
                                    Column(modifier = Modifier.fillMaxSize()) {
                                        Box(modifier = Modifier.weight(1f).fillMaxWidth().padding(12.dp)) {
                                            SelectionContainer {
                                                Text(
                                                    text = terminalOutput,
                                                    color = TextPrimary,
                                                    fontSize = 13.sp,
                                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .verticalScroll(scrollState)
                                                )
                                            }
                                        }
                                        // Terminal Input
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(DeepObsidian)
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("$ ", color = NeonRed, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
                                            BasicTextField(
                                                value = commandInput,
                                                onValueChange = { commandInput = it },
                                                textStyle = androidx.compose.ui.text.TextStyle(
                                                    color = TextPrimary,
                                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                                    fontSize = 13.sp
                                                ),
                                                modifier = Modifier.weight(1f).padding(start = 4.dp),
                                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                                keyboardActions = KeyboardActions(onSend = {
                                                    if (commandInput.isNotBlank()) {
                                                        viewModel.executeTerminalCommand(commandInput)
                                                        commandInput = ""
                                                    }
                                                }),
                                                cursorBrush = SolidColor(NeonRed),
                                                decorationBox = { innerTextField ->
                                                    if (commandInput.isEmpty()) {
                                                        Text("Enter command...", color = TextMuted, fontSize = 13.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
                                                    }
                                                    innerTextField()
                                                }
                                            )
                                        }
                                    }
                                } else if (bottomPaneState == BottomPaneState.COPILOT) {
                                    // ====== AI CHAT PANEL ======
                                    var chatInput by remember { mutableStateOf("") }
                                    var showModelPicker by remember { mutableStateOf(false) }
                                    var showProviderPicker by remember { mutableStateOf(false) }

                                    Column(modifier = Modifier.fillMaxSize()) {
                                        // Model selector bar
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(DeepObsidian.copy(alpha = 0.5f))
                                                .padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Provider chip
                                            Box {
                                                Row(
                                                    modifier = Modifier
                                                        .background(CardSurface, RoundedCornerShape(6.dp))
                                                        .border(1.dp, BorderColor, RoundedCornerShape(6.dp))
                                                        .clickable { showProviderPicker = true }
                                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        currentProvider.displayName,
                                                        color = NeonRed,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                                                }
                                                DropdownMenu(
                                                    expanded = showProviderPicker,
                                                    onDismissRequest = { showProviderPicker = false },
                                                    modifier = Modifier.background(CardSurface)
                                                ) {
                                                    AiProvider.values().forEach { provider ->
                                                        DropdownMenuItem(
                                                            text = { Text(provider.displayName, color = TextPrimary, fontSize = 13.sp) },
                                                            onClick = {
                                                                viewModel.changeProvider(provider)
                                                                showProviderPicker = false
                                                            }
                                                        )
                                                    }
                                                }
                                            }

                                            Spacer(Modifier.width(8.dp))

                                            // Model chip
                                            Box {
                                                Row(
                                                    modifier = Modifier
                                                        .background(CardSurface, RoundedCornerShape(6.dp))
                                                        .border(1.dp, BorderColor, RoundedCornerShape(6.dp))
                                                        .clickable { showModelPicker = true }
                                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        currentModel.let { 
                                                            if (it.length > 28) it.takeLast(28) else it
                                                        },
                                                        color = TextSecondary,
                                                        fontSize = 11.sp,
                                                        maxLines = 1
                                                    )
                                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                                                }
                                                if (showModelPicker) {
                                                    androidx.compose.ui.window.Dialog(onDismissRequest = { showModelPicker = false }) {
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
                                                                    cursorColor = NeonRed,
                                                                    focusedBorderColor = NeonRed,
                                                                    unfocusedBorderColor = BorderColor
                                                                ),
                                                                shape = RoundedCornerShape(8.dp),
                                                                singleLine = true
                                                            )
                                                            Spacer(modifier = Modifier.height(12.dp))
                                                            LazyColumn(modifier = Modifier.fillMaxSize()) {
                                                                items(availableModels.filter { it.contains(searchQuery, ignoreCase = true) }) { model ->
                                                                    Row(
                                                                        modifier = Modifier
                                                                            .fillMaxWidth()
                                                                            .clickable {
                                                                                viewModel.changeModel(model)
                                                                                showModelPicker = false
                                                                            }
                                                                            .padding(vertical = 12.dp, horizontal = 8.dp)
                                                                    ) {
                                                                        Text(
                                                                            model,
                                                                            color = if (model == currentModel) NeonRed else TextPrimary,
                                                                            fontSize = 14.sp,
                                                                            fontWeight = if (model == currentModel) FontWeight.Bold else FontWeight.Normal
                                                                        )
                                                                    }
                                                                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(BorderColor.copy(alpha = 0.5f)))
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        // Chat messages
                                        LazyColumn(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 4.dp),
                                            reverseLayout = false
                                        ) {
                                            if (chatHistory.isEmpty()) {
                                                item {
                                                    Box(
                                                        modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                            Icon(
                                                                Icons.Default.SmartToy,
                                                                contentDescription = null,
                                                                tint = TextMuted,
                                                                modifier = Modifier.size(36.dp)
                                                            )
                                                            Spacer(Modifier.height(8.dp))
                                                            Text("Ask anything about your code", color = TextMuted, fontSize = 13.sp)
                                                            Spacer(Modifier.height(4.dp))
                                                            Text("Using: ${currentProvider.displayName}", color = TextMuted, fontSize = 11.sp)
                                                        }
                                                    }
                                                }
                                            }
                                            items(chatHistory) { msg ->
                                                if (msg.role == "system") return@items // Don't show system messages
                                                val isUser = msg.role == "user"
                                                Row(
                                                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                                                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .background(
                                                                if (isUser) CrimsonRed.copy(alpha = 0.15f) else DeepObsidian,
                                                                shape = RoundedCornerShape(
                                                                    topStart = 12.dp,
                                                                    topEnd = 12.dp,
                                                                    bottomStart = if (isUser) 12.dp else 2.dp,
                                                                    bottomEnd = if (isUser) 2.dp else 12.dp
                                                                )
                                                            )
                                                            .border(
                                                                1.dp,
                                                                if (isUser) CrimsonRed.copy(alpha = 0.3f) else BorderColor,
                                                                shape = RoundedCornerShape(
                                                                    topStart = 12.dp,
                                                                    topEnd = 12.dp,
                                                                    bottomStart = if (isUser) 12.dp else 2.dp,
                                                                    bottomEnd = if (isUser) 2.dp else 12.dp
                                                                )
                                                            )
                                                            .padding(12.dp)
                                                            .fillMaxWidth(0.88f)
                                                    ) {
                                                        SelectionContainer {
                                                            Text(
                                                                text = msg.content,
                                                                color = if (isUser) TextPrimary else TextSecondary,
                                                                fontSize = 13.sp,
                                                                lineHeight = 20.sp
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                            if (isChatting) {
                                                item {
                                                    val streamText by viewModel.streamingResponse.collectAsStateWithLifecycle()
                                                    if (streamText.isNotEmpty()) {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                                                            horizontalArrangement = Arrangement.Start
                                                        ) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .background(DeepObsidian, shape = RoundedCornerShape(12.dp, 12.dp, 12.dp, 2.dp))
                                                                    .border(1.dp, BorderColor, shape = RoundedCornerShape(12.dp, 12.dp, 12.dp, 2.dp))
                                                                    .padding(12.dp)
                                                                    .fillMaxWidth(0.88f)
                                                            ) {
                                                                SelectionContainer {
                                                                    Text(
                                                                        text = streamText,
                                                                        color = TextSecondary,
                                                                        fontSize = 13.sp,
                                                                        lineHeight = 20.sp
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    } else {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                                            horizontalArrangement = Arrangement.Start,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            CircularProgressIndicator(modifier = Modifier.size(14.dp), color = NeonRed, strokeWidth = 2.dp)
                                                            Spacer(Modifier.width(8.dp))
                                                            Text("Thinking...", color = TextMuted, fontSize = 12.sp)
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        // Chat input bar
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(DeepObsidian)
                                                .padding(horizontal = 8.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.Bottom
                                        ) {
                                            // Mode Toggle
                                            Box(
                                                modifier = Modifier
                                                    .padding(end = 6.dp, bottom = 4.dp)
                                                    .background(if (isAskMode) SuccessGreen.copy(alpha=0.15f) else NeonRed.copy(alpha=0.15f), RoundedCornerShape(8.dp))
                                                    .border(1.dp, if (isAskMode) SuccessGreen.copy(alpha=0.4f) else NeonRed.copy(alpha=0.4f), RoundedCornerShape(8.dp))
                                                    .clickable { viewModel.toggleAskMode() }
                                                    .padding(horizontal = 10.dp, vertical = 14.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = if (isAskMode) "Ask" else "Code",
                                                    color = if (isAskMode) SuccessGreen else NeonRed,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }

                                            OutlinedTextField(
                                                value = chatInput,
                                                onValueChange = { chatInput = it },
                                                placeholder = { Text("Ask AI...", color = TextMuted, fontSize = 14.sp) },
                                                modifier = Modifier.weight(1f),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = BorderColor,
                                                    unfocusedBorderColor = BorderColor,
                                                    focusedTextColor = TextPrimary,
                                                    unfocusedTextColor = TextPrimary
                                                ),
                                                shape = RoundedCornerShape(12.dp),
                                                maxLines = 3
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            IconButton(
                                                onClick = {
                                                    if (chatInput.isNotBlank() && !isChatting) {
                                                        viewModel.sendChatMessage(chatInput)
                                                        chatInput = ""
                                                    }
                                                },
                                                enabled = chatInput.isNotBlank() && !isChatting
                                            ) {
                                                Icon(
                                                    Icons.Default.Send,
                                                    contentDescription = "Send",
                                                    tint = if (chatInput.isNotBlank() && !isChatting) CrimsonRed else TextMuted
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } // closes Column
                }
                
                if (bottomPaneState == BottomPaneState.HIDDEN) {
                    FloatingActionButton(
                        onClick = { viewModel.toggleCopilot() },
                        containerColor = CardSurface,
                        contentColor = NeonRed,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)
                    ) {
                        Icon(
                            Icons.Default.SmartToy,
                            contentDescription = "AI Chat"
                        )
                    }
                }
            }
        }
    }
}
