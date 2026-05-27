package com.zerocode.studio.ui.screens.home

import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zerocode.studio.data.model.AiProvider
import com.zerocode.studio.data.model.GenerationState
import com.zerocode.studio.data.repository.AiRepository
import com.zerocode.studio.data.repository.CodeExecutionRepository
import com.zerocode.studio.data.preferences.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import com.zerocode.studio.data.repository.WorkspaceRepository
import com.zerocode.studio.data.repository.SearchRepository
import com.zerocode.studio.data.local.ProotManager
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val aiRepository: AiRepository,
    private val workspaceRepository: WorkspaceRepository,
    private val codeExecutionRepository: CodeExecutionRepository,
    private val searchRepository: SearchRepository,
    private val userPreferences: UserPreferences,
    val prootManager: ProotManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<GenerationState>(GenerationState.Idle)
    val uiState: StateFlow<GenerationState> = _uiState.asStateFlow()

    private val _prompt = MutableStateFlow("")
    val prompt: StateFlow<String> = _prompt.asStateFlow()

    private val _workspaceSelected = MutableStateFlow(workspaceRepository.getWorkspaceUri() != null)
    val workspaceSelected: StateFlow<Boolean> = _workspaceSelected.asStateFlow()

    private val _files = MutableStateFlow<List<DocumentFile>>(emptyList())
    val files: StateFlow<List<DocumentFile>> = _files.asStateFlow()

    private val _openFiles = MutableStateFlow<List<DocumentFile>>(emptyList())
    val openFiles: StateFlow<List<DocumentFile>> = _openFiles.asStateFlow()

    private val _selectedFile = MutableStateFlow<DocumentFile?>(null)
    val selectedFile: StateFlow<DocumentFile?> = _selectedFile.asStateFlow()

    private val _fileContent = MutableStateFlow("")
    val fileContent: StateFlow<String> = _fileContent.asStateFlow()

    private val _terminalOutput = MutableStateFlow("")
    val terminalOutput: StateFlow<String> = _terminalOutput.asStateFlow()

    private val _isExecuting = MutableStateFlow(false)
    val isExecuting: StateFlow<Boolean> = _isExecuting.asStateFlow()

    private val _bottomPaneState = MutableStateFlow(BottomPaneState.HIDDEN)
    val bottomPaneState: StateFlow<BottomPaneState> = _bottomPaneState.asStateFlow()

    private val _chatHistory = MutableStateFlow<List<com.zerocode.studio.data.model.ChatMessage>>(emptyList())
    val chatHistory: StateFlow<List<com.zerocode.studio.data.model.ChatMessage>> = _chatHistory.asStateFlow()

    private val _isChatting = MutableStateFlow(false)
    val isChatting: StateFlow<Boolean> = _isChatting.asStateFlow()

    private val _streamingResponse = MutableStateFlow("")
    val streamingResponse: StateFlow<String> = _streamingResponse.asStateFlow()

    private val _isAskMode = MutableStateFlow(false)
    val isAskMode: StateFlow<Boolean> = _isAskMode.asStateFlow()

    // Model/Provider state for chat panel
    private val _currentProvider = MutableStateFlow(AiProvider.OPENROUTER)
    val currentProvider: StateFlow<AiProvider> = _currentProvider.asStateFlow()

    private val _currentModel = MutableStateFlow(AiProvider.OPENROUTER.defaultModel)
    val currentModel: StateFlow<String> = _currentModel.asStateFlow()

    private val _availableModels = MutableStateFlow<List<String>>(AiProvider.OPENROUTER.models)
    val availableModels: StateFlow<List<String>> = _availableModels.asStateFlow()

    init {
        if (_workspaceSelected.value) {
            loadWorkspace()
        }
        
        // Initialize PRoot
        viewModelScope.launch {
            try {
                prootManager.statusMessage.collect { status ->
                    if (status.isNotBlank()) {
                        _terminalOutput.value += "[PRoot Setup] $status\n"
                    }
                }
            } catch (e: Exception) {
                // Ignore collection errors
            }
        }

        viewModelScope.launch {
            try {
                prootManager.initialize()
            } catch (e: Exception) {
                _terminalOutput.value += "PRoot Initialization Error: ${e.message}\n"
            }
        }

        // Observe provider and models reactively
        viewModelScope.launch {
            userPreferences.llmProvider.collectLatest { providerName ->
                val provider = try { AiProvider.valueOf(providerName) } catch (e: Exception) { AiProvider.OPENROUTER }
                _currentProvider.value = provider
                
                val flow = when (provider) {
                    AiProvider.NVIDIA -> userPreferences.syncedModelsNvidia
                    AiProvider.OPENAI -> userPreferences.syncedModelsOpenAi
                    AiProvider.GROQ -> userPreferences.syncedModelsGroq
                    AiProvider.OPENROUTER -> userPreferences.syncedModelsOpenRouter
                    AiProvider.GEMINI -> userPreferences.syncedModelsGemini
                    AiProvider.ANTHROPIC -> userPreferences.syncedModelsAnthropic
                    AiProvider.DEEPSEEK -> userPreferences.syncedModelsDeepSeek
                    AiProvider.MISTRAL -> userPreferences.syncedModelsMistral
                    AiProvider.COHERE -> userPreferences.syncedModelsCohere
                    AiProvider.TOGETHER -> userPreferences.syncedModelsTogether
                    AiProvider.FIREWORKS -> userPreferences.syncedModelsFireworks
                }
                
                flow.collectLatest { synced ->
                    val customProviders = userPreferences.customProviders.firstOrNull() ?: emptyList()
                    val customProvider = customProviders.find { it.id == providerName }
                    if (customProvider != null) {
                        _availableModels.value = customProvider.models.map { it.id }
                    } else {
                        val baseModels = if (synced.isNotEmpty()) synced else provider.models
                        val models = mutableListOf("Auto").apply { addAll(baseModels) }
                        _availableModels.value = models
                    }
                }
            }
        }

        viewModelScope.launch {
            userPreferences.llmModel.collectLatest { savedModel ->
                val uuidRegex = Regex("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$")
                if (savedModel.isBlank() || savedModel.matches(uuidRegex)) {
                    val providerName = userPreferences.llmProvider.firstOrNull() ?: "OPENROUTER"
                    val provider = try { AiProvider.valueOf(providerName) } catch (e: Exception) { AiProvider.OPENROUTER }
                    _currentModel.value = provider.defaultModel
                } else {
                    _currentModel.value = savedModel
                }
            }
        }
    }

    fun changeProvider(provider: AiProvider) {
        _currentProvider.value = provider
        _currentModel.value = provider.defaultModel
        viewModelScope.launch {
            userPreferences.saveLlmProvider(provider.name)
            userPreferences.saveLlmModel(provider.defaultModel)
        }
    }

    fun changeModel(model: String) {
        _currentModel.value = model
        viewModelScope.launch {
            userPreferences.saveLlmModel(model)
        }
    }

    fun setWorkspaceUri(uri: Uri) {
        workspaceRepository.setWorkspaceUri(uri)
        _workspaceSelected.value = true
        loadWorkspace()
    }

    fun clearWorkspace() {
        workspaceRepository.clearWorkspace()
        _workspaceSelected.value = false
        _files.value = emptyList()
        _openFiles.value = emptyList()
        _selectedFile.value = null
        _fileContent.value = ""
    }

    fun loadWorkspace() {
        val currentFiles = workspaceRepository.listFiles()
        _files.value = currentFiles
        
        // Clean up open files if they were deleted outside the app
        val validOpenFiles = _openFiles.value.filter { openFile -> 
            currentFiles.any { it.uri == openFile.uri }
        }
        if (validOpenFiles.size != _openFiles.value.size) {
            _openFiles.value = validOpenFiles
        }

        if (currentFiles.isNotEmpty() && _selectedFile.value == null && _openFiles.value.isEmpty()) {
            val firstFile = currentFiles.firstOrNull { !it.isDirectory } ?: currentFiles.first()
            if (!firstFile.isDirectory) selectFile(firstFile)
        } else if (_selectedFile.value != null && !validOpenFiles.contains(_selectedFile.value)) {
            _selectedFile.value = validOpenFiles.lastOrNull()
            if (_selectedFile.value != null) {
                loadFileContent(_selectedFile.value!!)
            } else {
                _fileContent.value = ""
            }
        }
    }

    fun selectFile(file: DocumentFile) {
        if (file.isDirectory) return // We don't open directories in editor
        
        // Add to tabs if not already open
        if (!_openFiles.value.any { it.uri == file.uri }) {
            _openFiles.value = _openFiles.value + file
        }
        
        _selectedFile.value = file
        loadFileContent(file)
    }

    fun closeFile(file: DocumentFile) {
        val currentOpen = _openFiles.value.toMutableList()
        val index = currentOpen.indexOfFirst { it.uri == file.uri }
        if (index != -1) {
            currentOpen.removeAt(index)
            _openFiles.value = currentOpen
            
            // If we closed the currently selected file, pick a new one
            if (_selectedFile.value?.uri == file.uri) {
                if (currentOpen.isNotEmpty()) {
                    // Pick the tab to the left (or right if it was index 0)
                    val newIndex = if (index > 0) index - 1 else 0
                    selectFile(currentOpen[newIndex])
                } else {
                    _selectedFile.value = null
                    _fileContent.value = ""
                }
            }
        }
    }

    private fun loadFileContent(file: DocumentFile) {
        workspaceRepository.readFile(file).onSuccess { content ->
            _fileContent.value = content
        }.onFailure {
            _fileContent.value = "// Error loading file"
        }
    }

    fun updateFileContent(newContent: String) {
        _fileContent.value = newContent
    }

    fun saveCurrentFile() {
        val file = _selectedFile.value ?: return
        workspaceRepository.writeFile(file, _fileContent.value)
    }

    fun createNewFile(fileName: String) {
        workspaceRepository.createFile(fileName)
        loadWorkspace()
        val newFile = _files.value.find { it.name == fileName }
        if (newFile != null && !newFile.isDirectory) {
            selectFile(newFile)
        }
    }

    fun deleteFile(file: DocumentFile) {
        workspaceRepository.deleteFile(file)
        closeFile(file)
        loadWorkspace()
    }

    fun renameFile(file: DocumentFile, newName: String) {
        workspaceRepository.renameFile(file, newName).onSuccess { renamedFile ->
            // Update in openFiles list
            val currentOpen = _openFiles.value.toMutableList()
            val index = currentOpen.indexOfFirst { it.uri == file.uri }
            if (index != -1) {
                currentOpen[index] = renamedFile
                _openFiles.value = currentOpen
            }

            if (_selectedFile.value?.uri == file.uri) {
                _selectedFile.value = renamedFile
            }
            loadWorkspace()
        }
    }

    fun onPromptChange(value: String) {
        _prompt.value = value
        if (_uiState.value is GenerationState.Error) {
            _uiState.value = GenerationState.Idle
        }
    }

    fun isExecutable(fileName: String): Boolean {
        return codeExecutionRepository.isExecutable(fileName)
    }

    fun setBottomPaneState(state: BottomPaneState) {
        _bottomPaneState.value = state
    }
    
    fun toggleTerminal() {
        if (_bottomPaneState.value == BottomPaneState.TERMINAL) {
            _bottomPaneState.value = BottomPaneState.HIDDEN
        } else {
            _bottomPaneState.value = BottomPaneState.TERMINAL
        }
    }
    
    fun toggleCopilot() {
        if (_bottomPaneState.value == BottomPaneState.COPILOT) {
            _bottomPaneState.value = BottomPaneState.HIDDEN
        } else {
            _bottomPaneState.value = BottomPaneState.COPILOT
        }
    }

    fun runCode() {
        val file = _selectedFile.value ?: return
        val fileName = file.name ?: return
        val code = _fileContent.value

        if (!isExecutable(fileName)) return

        _bottomPaneState.value = BottomPaneState.TERMINAL
        _isExecuting.value = true
        _terminalOutput.value = "> Running $fileName...\n\n"

        viewModelScope.launch {
            val result = codeExecutionRepository.executeCode(fileName, code)
            _isExecuting.value = false

            result.fold(
                onSuccess = { runResult ->
                    val out = runResult.output
                    _terminalOutput.value += if (out.isEmpty()) "[Process exited with code ${runResult.code ?: 0}]" else out
                },
                onFailure = { error ->
                    _terminalOutput.value += "Error: ${error.message}"
                }
            )
        }
    }

    fun executeTerminalCommand(command: String) {
        if (command.isBlank()) return
        
        _bottomPaneState.value = BottomPaneState.TERMINAL
        _terminalOutput.value += "\n$ $command\n"
        _isExecuting.value = true

        viewModelScope.launch {
            val result = codeExecutionRepository.executeCode("cmd.sh", command)
            _isExecuting.value = false

            result.fold(
                onSuccess = { runResult ->
                    val out = runResult.output
                    _terminalOutput.value += if (out.isEmpty()) "[Process exited with code ${runResult.code ?: 0}]" else out
                },
                onFailure = { error ->
                    _terminalOutput.value += "Error: ${error.message}"
                }
            )
        }
    }

    fun generateApp() {
        val promptText = _prompt.value.trim()
        if (promptText.isBlank()) return

        viewModelScope.launch {
            _uiState.value = GenerationState.Loading

            val result = aiRepository.generateProject(promptText)

            result.fold(
                onSuccess = { projectId ->
                    val project = aiRepository.getProject(projectId)
                    if (project != null) {
                        workspaceRepository.writeFileByName("App.tsx", project.appTsx)
                        workspaceRepository.writeFileByName("package.json", project.packageJson)
                        workspaceRepository.writeFileByName("app.json", project.appJson)
                        loadWorkspace()
                        val appTsxFile = _files.value.find { it.name == "App.tsx" }
                        if (appTsxFile != null) {
                            selectFile(appTsxFile)
                        }
                    }

                    _uiState.value = GenerationState.Success(
                        project = com.zerocode.studio.data.model.GeneratedProject(
                            appTsx = project?.appTsx ?: "", 
                            packageJson = project?.packageJson ?: "", 
                            appJson = project?.appJson ?: "", 
                            prompt = promptText
                        ),
                        projectId = projectId
                    )
                },
                onFailure = { error ->
                    _uiState.value = GenerationState.Error(
                        error.message ?: "Kuch error aa gaya. Dobara try karein."
                    )
                }
            )
        }
    }

    fun resetState() {
        _uiState.value = GenerationState.Idle
    }

    fun toggleAskMode() {
        _isAskMode.value = !_isAskMode.value
    }

    fun sendChatMessage(message: String) {
        if (message.isBlank()) return

        val currentHistory = _chatHistory.value.toMutableList()
        currentHistory.add(com.zerocode.studio.data.model.ChatMessage(role = "user", content = message))
        _chatHistory.value = currentHistory
        _isChatting.value = true

        viewModelScope.launch {
            val systemPrompt = buildString {
                append("You are an AI coding assistant inside ZeroCode Studio, a mobile IDE.\n")
                
                if (!_isAskMode.value) {
                    val activeFile = _selectedFile.value
                    if (activeFile != null) {
                        append("The user is currently viewing the file: ${activeFile.name}\n")
                        append("File Content:\n```\n${_fileContent.value}\n```\n")
                    } else {
                        append("The user currently has no file open.\n")
                    }

                    val terminalOut = _terminalOutput.value
                    if (terminalOut.isNotBlank()) {
                        append("Recent Terminal Output / Errors:\n```\n${terminalOut.takeLast(2000)}\n```\n")
                    }

                    append("Behavior Guidelines:\n")
                    append("1. To CREATE a new file, output exactly:\n[CREATE_FILE: filename.ext]\n<entire file content>\n[/CREATE_FILE]\n")
                    append("2. To EDIT an existing file, output exactly:\n[EDIT_FILE: filename.ext]\n<entire new file content>\n[/EDIT_FILE]\n")
                    append("3. ALWAYS use these tags to write code for the user. The IDE will automatically apply the changes to the user's workspace.\n")
                    append("4. Take your time to think and plan carefully before generating code.\n")
                    append("5. To execute a script internally (for your own testing), output exactly:\n[RUN_CODE: language]\n<code here>\n[/RUN_CODE]\n")
                    append("6. To search the web for real-time information or API docs, output exactly:\n[SEARCH: your query here]\nThe system will execute the search and provide you the results in the next message.\n")
                } else {
                    append("You are currently in 'Ask' mode. Be concise, fast, and conversational. Answer the user's questions directly. Do NOT use tags like [CREATE_FILE] or [EDIT_FILE] or try to write extensive project code unless explicitly asked to explain a snippet.")
                }
            }

            val messagesToSend = mutableListOf<com.zerocode.studio.data.model.ChatMessage>()
            messagesToSend.add(com.zerocode.studio.data.model.ChatMessage(role = "system", content = systemPrompt))
            
            if (_isAskMode.value) {
                // In Ask mode, only send the last 4 messages to keep the prompt extremely small and fast
                messagesToSend.addAll(_chatHistory.value.takeLast(4))
            } else {
                messagesToSend.addAll(_chatHistory.value)
            }

            try {
                _streamingResponse.value = ""
                var reply = ""
                val startTime = System.currentTimeMillis()
                var ttft = -1L
                
                aiRepository.generateChatStream(messagesToSend, isAskMode = _isAskMode.value).collect { delta ->
                    if (ttft == -1L && delta.isNotEmpty()) {
                        ttft = System.currentTimeMillis() - startTime
                    }
                    reply += delta
                    _streamingResponse.value = reply
                }

                val totalTime = System.currentTimeMillis() - startTime
                val ttftDisplay = if (ttft != -1L) "${ttft}ms" else "N/A"
                val totalDisplay = String.format("%.2fs", totalTime / 1000.0)
                val metricsString = "\n\n⏱️ `TTFT: $ttftDisplay | Total: $totalDisplay`"
                
                reply += metricsString

                // Add the final complete reply to history
                val finalHistory = _chatHistory.value.toMutableList()
                finalHistory.add(com.zerocode.studio.data.model.ChatMessage(role = "assistant", content = reply))
                _chatHistory.value = finalHistory
                _streamingResponse.value = ""
                
                _isChatting.value = false

                var fileChangesMade = false
                var changeSummary = ""
                
                val createFileRegex = """\[CREATE_FILE:\s*([a-zA-Z0-9_.-]+)\]([\s\S]*?)\[/CREATE_FILE\]""".toRegex()
                val editFileRegex = """\[EDIT_FILE:\s*([a-zA-Z0-9_.-]+)\]([\s\S]*?)\[/EDIT_FILE\]""".toRegex()
                
                createFileRegex.findAll(reply).forEach { match ->
                    val fileName = match.groupValues[1].trim()
                    val content = match.groupValues[2].trim()
                    workspaceRepository.writeFileByName(fileName, content)
                    fileChangesMade = true
                    changeSummary += "✅ Created file: $fileName\n"
                }
                
                editFileRegex.findAll(reply).forEach { match ->
                    val fileName = match.groupValues[1].trim()
                    val content = match.groupValues[2].trim()
                    workspaceRepository.writeFileByName(fileName, content)
                    
                    val currentActive = _selectedFile.value
                    if (currentActive?.name == fileName) {
                        _fileContent.value = content
                    }
                    fileChangesMade = true
                    changeSummary += "📝 Edited file: $fileName\n"
                }
                
                if (fileChangesMade) {
                    loadWorkspace()
                }

                val searchRegex = """\[SEARCH:\s*(.*?)\]""".toRegex()
                val searchMatch = searchRegex.find(reply)

                if (searchMatch != null) {
                    val query = searchMatch.groupValues[1].trim()
                    
                    val newHistory = _chatHistory.value.toMutableList()
                    newHistory.add(com.zerocode.studio.data.model.ChatMessage(role = "assistant", content = "🔍 *Searching the web for: $query...*"))
                    _chatHistory.value = newHistory

                    viewModelScope.launch {
                        val searchResult = searchRepository.performSearch(query)
                        
                        val postSearchHistory = _chatHistory.value.toMutableList()
                        postSearchHistory.removeLast() // Remove the 🔍 message
                        
                        val systemFeedback = "Web Search Results for '$query':\n```\n$searchResult\n```\nNow answer the user's question or complete the task using this information."
                        postSearchHistory.add(com.zerocode.studio.data.model.ChatMessage(role = "system", content = systemFeedback))
                        _chatHistory.value = postSearchHistory

                        _isChatting.value = true
                        sendChatMessage("") // Continue chat
                    }
                    return@launch
                }

                val runCodeRegex = """\[RUN_CODE:\s*([a-zA-Z]+)\]([\s\S]*?)\[/RUN_CODE\]""".toRegex()
                val match = runCodeRegex.find(reply)

                if (match != null) {
                    val language = match.groupValues[1].trim()
                    val codeToRun = match.groupValues[2].trim()
                    
                    val newHistory = _chatHistory.value.toMutableList()
                    // Let user see the AI is running code
                    newHistory.add(com.zerocode.studio.data.model.ChatMessage(role = "assistant", content = "⏳ *Executing $language code...*"))
                    _chatHistory.value = newHistory

                    viewModelScope.launch {
                        val executionResult = codeExecutionRepository.executeCode("ai_temp.$language", codeToRun)
                        val outputString = executionResult.fold(
                            onSuccess = { it.output },
                            onFailure = { it.message ?: "Unknown execution error" }
                        )

                        // Append the output to chat history and send back to AI automatically
                        val postExecHistory = _chatHistory.value.toMutableList()
                        postExecHistory.removeLast() // Remove the ⏳ message
                        
                        val systemFeedback = "Execution Output:\n```\n$outputString\n```\nNow explain or continue based on this output."
                        postExecHistory.add(com.zerocode.studio.data.model.ChatMessage(role = "system", content = systemFeedback))
                        _chatHistory.value = postExecHistory

                        // Recursively call sendChatMessage without user input but with updated history
                        _isChatting.value = true
                        sendChatMessage("")
                    }

                } else {
                    val cleanReply = reply.replace(createFileRegex, "").replace(editFileRegex, "").trim()
                    val newHistory = _chatHistory.value.toMutableList()
                    // Remove the raw reply from the end since we are replacing it
                    newHistory.removeLast()
                    
                    if (cleanReply.isNotBlank()) {
                        newHistory.add(com.zerocode.studio.data.model.ChatMessage(role = "assistant", content = cleanReply))
                    } else if (!fileChangesMade) {
                        newHistory.add(com.zerocode.studio.data.model.ChatMessage(role = "assistant", content = reply))
                    }
                    
                    if (fileChangesMade) {
                        newHistory.add(com.zerocode.studio.data.model.ChatMessage(role = "assistant", content = changeSummary.trim()))
                    }
                    
                    _chatHistory.value = newHistory
                }
            } catch (e: retrofit2.HttpException) {
                _isChatting.value = false
                val newHistory = _chatHistory.value.toMutableList()
                val errorBody = try { e.response()?.errorBody()?.string() } catch (ex: Exception) { null } ?: "Unknown API Error"
                var parsedMessage = errorBody
                try {
                    val json = org.json.JSONObject(errorBody)
                    if (json.has("error")) {
                        val errorObj = json.optJSONObject("error")
                        if (errorObj != null && errorObj.has("message")) {
                            parsedMessage = errorObj.optString("message", parsedMessage)
                        } else {
                            val errorStr = json.optString("error")
                            if (errorStr.isNotEmpty()) parsedMessage = errorStr
                        }
                    } else if (json.has("message")) {
                        parsedMessage = json.optString("message", parsedMessage)
                    }
                } catch (ex: Exception) {}
                
                if (parsedMessage.length > 500) parsedMessage = parsedMessage.substring(0, 500) + "..."
                newHistory.add(com.zerocode.studio.data.model.ChatMessage(role = "assistant", content = "API Error ${e.code()}:\n$parsedMessage"))
                _chatHistory.value = newHistory
            } catch (e: Exception) {
                _isChatting.value = false
                val newHistory = _chatHistory.value.toMutableList()
                val lastMessage = newHistory.lastOrNull()
                if (lastMessage?.role == "assistant" && lastMessage.content.isBlank()) {
                    newHistory.removeLast()
                }
                newHistory.add(com.zerocode.studio.data.model.ChatMessage(role = "assistant", content = "Error: ${e.message}"))
                _chatHistory.value = newHistory
            }
        }
    }

    fun clearChat() {
        _chatHistory.value = emptyList()
    }
}

enum class BottomPaneState {
    HIDDEN,
    TERMINAL,
    COPILOT
}
