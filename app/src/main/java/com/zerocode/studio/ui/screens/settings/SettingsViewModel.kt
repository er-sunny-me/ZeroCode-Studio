package com.zerocode.studio.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zerocode.studio.data.model.AiProvider
import com.zerocode.studio.data.model.CustomProvider
import com.zerocode.studio.data.preferences.UserPreferences
import com.zerocode.studio.data.local.LanguageManager
import com.zerocode.studio.data.repository.AiRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val nvidiaKey: String = "",
    val openaiKey: String = "",
    val groqKey: String = "",
    val openRouterKey: String = "",
    val geminiKey: String = "",
    val anthropicKey: String = "",
    val deepseekKey: String = "",
    val mistralKey: String = "",
    val cohereKey: String = "",
    val togetherKey: String = "",
    val fireworksKey: String = "",
    val tavilyKey: String = "",
    val braveKey: String = "",
    val firecrawlKey: String = "",
    val activeSearchProvider: String = "NONE",
    val llmProviderId: String = AiProvider.OPENROUTER.name,
    val llmModel: String = AiProvider.OPENROUTER.defaultModel,
    val expoToken: String = "",
    val expoUsername: String = "",
    val isSaved: Boolean = false,
    val isSyncingModels: Boolean = false,
    val syncError: String? = null,
    val availableModels: List<String> = emptyList(),
    val customProviders: List<CustomProvider> = emptyList()
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userPreferences: UserPreferences,
    private val languageManager: LanguageManager,
    private val aiRepository: AiRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()
    
    val isPythonInstalled = languageManager.isPythonInstalled
    val isDownloading = languageManager.isDownloading
    val downloadProgress = languageManager.downloadProgress
    val downloadError = languageManager.downloadError

    init {
        viewModelScope.launch {
            userPreferences.nvidiaApiKey.collect { key ->
                _uiState.value = _uiState.value.copy(nvidiaKey = key)
            }
        }
        viewModelScope.launch {
            userPreferences.openaiApiKey.collect { key ->
                _uiState.value = _uiState.value.copy(openaiKey = key)
            }
        }
        viewModelScope.launch {
            userPreferences.groqApiKey.collect { key ->
                _uiState.value = _uiState.value.copy(groqKey = key)
            }
        }
        viewModelScope.launch {
            userPreferences.openRouterApiKey.collect { key ->
                _uiState.value = _uiState.value.copy(openRouterKey = key)
            }
        }
        viewModelScope.launch {
            userPreferences.geminiApiKey.collect { key ->
                _uiState.value = _uiState.value.copy(geminiKey = key)
            }
        }
        viewModelScope.launch {
            userPreferences.anthropicApiKey.collect { key ->
                _uiState.value = _uiState.value.copy(anthropicKey = key)
            }
        }
        viewModelScope.launch {
            userPreferences.deepseekApiKey.collect { key ->
                _uiState.value = _uiState.value.copy(deepseekKey = key)
            }
        }
        viewModelScope.launch {
            userPreferences.mistralApiKey.collect { key ->
                _uiState.value = _uiState.value.copy(mistralKey = key)
            }
        }
        viewModelScope.launch {
            userPreferences.cohereApiKey.collect { key ->
                _uiState.value = _uiState.value.copy(cohereKey = key)
            }
        }
        viewModelScope.launch {
            userPreferences.togetherApiKey.collect { key ->
                _uiState.value = _uiState.value.copy(togetherKey = key)
            }
        }
        viewModelScope.launch {
            userPreferences.fireworksApiKey.collect { key ->
                _uiState.value = _uiState.value.copy(fireworksKey = key)
            }
        }
        viewModelScope.launch {
            userPreferences.tavilyApiKey.collect { key ->
                _uiState.value = _uiState.value.copy(tavilyKey = key)
            }
        }
        viewModelScope.launch {
            userPreferences.braveApiKey.collect { key ->
                _uiState.value = _uiState.value.copy(braveKey = key)
            }
        }
        viewModelScope.launch {
            userPreferences.firecrawlApiKey.collect { key ->
                _uiState.value = _uiState.value.copy(firecrawlKey = key)
            }
        }
        viewModelScope.launch {
            userPreferences.activeSearchProvider.collect { provider ->
                _uiState.value = _uiState.value.copy(activeSearchProvider = provider)
            }
        }
        viewModelScope.launch {
            userPreferences.customProviders.collect { providers ->
                _uiState.value = _uiState.value.copy(customProviders = providers)
                updateAvailableModels()
            }
        }
        viewModelScope.launch {
            userPreferences.llmProvider.collect { providerStr ->
                _uiState.value = _uiState.value.copy(llmProviderId = providerStr)
                updateAvailableModels()
            }
        }
        viewModelScope.launch {
            userPreferences.llmModel.collect { model ->
                _uiState.value = _uiState.value.copy(llmModel = model)
            }
        }
        viewModelScope.launch {
            userPreferences.expoToken.collect { token ->
                _uiState.value = _uiState.value.copy(expoToken = token)
            }
        }
        viewModelScope.launch {
            userPreferences.expoUsername.collect { username ->
                _uiState.value = _uiState.value.copy(expoUsername = username)
            }
        }
        
        viewModelScope.launch {
            // Update available models when provider or synced models change
            launch {
                userPreferences.llmProvider.collect { updateAvailableModels() }
            }
            launch {
                userPreferences.syncedModelsNvidia.collect { updateAvailableModels() }
            }
            launch {
                userPreferences.syncedModelsOpenAi.collect { updateAvailableModels() }
            }
            launch {
                userPreferences.syncedModelsGroq.collect { updateAvailableModels() }
            }
            launch {
                userPreferences.syncedModelsOpenRouter.collect { updateAvailableModels() }
            }
            launch { userPreferences.syncedModelsGemini.collect { updateAvailableModels() } }
            launch { userPreferences.syncedModelsAnthropic.collect { updateAvailableModels() } }
            launch { userPreferences.syncedModelsDeepSeek.collect { updateAvailableModels() } }
            launch { userPreferences.syncedModelsMistral.collect { updateAvailableModels() } }
            launch { userPreferences.syncedModelsCohere.collect { updateAvailableModels() } }
            launch { userPreferences.syncedModelsTogether.collect { updateAvailableModels() } }
            launch { userPreferences.syncedModelsFireworks.collect { updateAvailableModels() } }
        }
    }
    
    private suspend fun updateAvailableModels() {
        val providerId = userPreferences.llmProvider.firstOrNull() ?: "OPENROUTER"
        val customProvider = _uiState.value.customProviders.find { it.id == providerId }
        
        if (customProvider != null) {
            _uiState.value = _uiState.value.copy(availableModels = customProvider.models.map { it.id })
            return
        }
        
        val provider = try { AiProvider.valueOf(providerId) } catch (e: Exception) { AiProvider.OPENROUTER }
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
        val synced = flow.firstOrNull() ?: emptyList()
        val baseModels = if (synced.isNotEmpty()) synced else provider.models
        val models = mutableListOf("Auto").apply { addAll(baseModels) }
        _uiState.value = _uiState.value.copy(availableModels = models)
    }

    fun onNvidiaKeyChange(key: String) {
        _uiState.value = _uiState.value.copy(nvidiaKey = key, isSaved = false)
    }

    fun onOpenAiKeyChange(key: String) {
        _uiState.value = _uiState.value.copy(openaiKey = key, isSaved = false)
    }

    fun onGroqKeyChange(key: String) {
        _uiState.value = _uiState.value.copy(groqKey = key, isSaved = false)
    }

    fun onOpenRouterKeyChange(key: String) {
        _uiState.value = _uiState.value.copy(openRouterKey = key, isSaved = false)
    }

    fun onGeminiKeyChange(key: String) {
        _uiState.value = _uiState.value.copy(geminiKey = key, isSaved = false)
    }

    fun onAnthropicKeyChange(key: String) {
        _uiState.value = _uiState.value.copy(anthropicKey = key, isSaved = false)
    }

    fun onDeepSeekKeyChange(key: String) {
        _uiState.value = _uiState.value.copy(deepseekKey = key, isSaved = false)
    }

    fun onMistralKeyChange(key: String) {
        _uiState.value = _uiState.value.copy(mistralKey = key, isSaved = false)
    }

    fun onCohereKeyChange(key: String) {
        _uiState.value = _uiState.value.copy(cohereKey = key, isSaved = false)
    }

    fun onTogetherKeyChange(key: String) {
        _uiState.value = _uiState.value.copy(togetherKey = key, isSaved = false)
    }

    fun onFireworksKeyChange(key: String) {
        _uiState.value = _uiState.value.copy(fireworksKey = key, isSaved = false)
    }

    fun onTavilyKeyChange(key: String) {
        _uiState.value = _uiState.value.copy(tavilyKey = key, isSaved = false)
    }

    fun onBraveKeyChange(key: String) {
        _uiState.value = _uiState.value.copy(braveKey = key, isSaved = false)
    }

    fun onFirecrawlKeyChange(key: String) {
        _uiState.value = _uiState.value.copy(firecrawlKey = key, isSaved = false)
    }

    fun onActiveSearchProviderChange(provider: String) {
        _uiState.value = _uiState.value.copy(activeSearchProvider = provider, isSaved = false)
    }

    fun onProviderChange(providerId: String, defaultModel: String) {
        _uiState.value = _uiState.value.copy(
            llmProviderId = providerId,
            llmModel = defaultModel,
            isSaved = false
        )
    }

    fun onModelChange(model: String) {
        _uiState.value = _uiState.value.copy(llmModel = model, isSaved = false)
    }

    fun onExpoTokenChange(token: String) {
        _uiState.value = _uiState.value.copy(expoToken = token, isSaved = false)
    }

    fun onExpoUsernameChange(username: String) {
        _uiState.value = _uiState.value.copy(expoUsername = username, isSaved = false)
    }

    fun saveSettings() {
        val state = _uiState.value
        viewModelScope.launch {
            userPreferences.saveNvidiaApiKey(state.nvidiaKey.trim())
            userPreferences.saveOpenAiApiKey(state.openaiKey.trim())
            userPreferences.saveGroqApiKey(state.groqKey.trim())
            userPreferences.saveOpenRouterApiKey(state.openRouterKey.trim())
            userPreferences.saveGeminiApiKey(state.geminiKey.trim())
            userPreferences.saveAnthropicApiKey(state.anthropicKey.trim())
            userPreferences.saveDeepSeekApiKey(state.deepseekKey.trim())
            userPreferences.saveMistralApiKey(state.mistralKey.trim())
            userPreferences.saveCohereApiKey(state.cohereKey.trim())
            userPreferences.saveTogetherApiKey(state.togetherKey.trim())
            userPreferences.saveFireworksApiKey(state.fireworksKey.trim())
            userPreferences.saveTavilyApiKey(state.tavilyKey.trim())
            userPreferences.saveBraveApiKey(state.braveKey.trim())
            userPreferences.saveFirecrawlApiKey(state.firecrawlKey.trim())
            userPreferences.saveActiveSearchProvider(state.activeSearchProvider)
            userPreferences.saveLlmProvider(state.llmProviderId)
            userPreferences.saveLlmModel(state.llmModel)
            
            userPreferences.saveExpoToken(state.expoToken.trim())
            userPreferences.saveExpoUsername(state.expoUsername.trim())
            _uiState.value = _uiState.value.copy(isSaved = true)
        }
    }

    fun clearAll() {
        viewModelScope.launch {
            userPreferences.clearAll()
            _uiState.value = SettingsUiState()
        }
    }
    
    fun downloadPython() {
        viewModelScope.launch {
            languageManager.downloadPythonOfflineSupport()
        }
    }
    
    fun syncModels() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSyncingModels = true, syncError = null)
            val providerId = _uiState.value.llmProviderId
            val customProvider = _uiState.value.customProviders.find { it.id == providerId }
            
            if (customProvider != null) {
                // Custom providers handle model fetching via AiRepository using the new method signature
                val result = aiRepository.getAvailableModels(providerId, customProvider.apiKey)
                result.fold(
                    onSuccess = { models ->
                        // Models for custom providers are usually fetched live or updated via settings, 
                        // but if we want to sync them we could update the custom provider here.
                        // However, standard flow saves to syncedModels preferences.
                        // For custom providers, we can update the custom provider object directly.
                        val updatedProvider = customProvider.copy(models = models.map { com.zerocode.studio.data.model.CustomModel(it, it, false) })
                        userPreferences.saveCustomProvider(updatedProvider)
                        _uiState.value = _uiState.value.copy(isSyncingModels = false, isSaved = true)
                    },
                    onFailure = { error ->
                        _uiState.value = _uiState.value.copy(isSyncingModels = false, syncError = error.message)
                    }
                )
                return@launch
            }

            val provider = try { AiProvider.valueOf(providerId) } catch (e: Exception) { AiProvider.OPENROUTER }
            val apiKey = when (provider) {
                AiProvider.NVIDIA -> _uiState.value.nvidiaKey
                AiProvider.OPENAI -> _uiState.value.openaiKey
                AiProvider.GROQ -> _uiState.value.groqKey
                AiProvider.OPENROUTER -> _uiState.value.openRouterKey
                AiProvider.GEMINI -> _uiState.value.geminiKey
                AiProvider.ANTHROPIC -> _uiState.value.anthropicKey
                AiProvider.DEEPSEEK -> _uiState.value.deepseekKey
                AiProvider.MISTRAL -> _uiState.value.mistralKey
                AiProvider.COHERE -> _uiState.value.cohereKey
                AiProvider.TOGETHER -> _uiState.value.togetherKey
                AiProvider.FIREWORKS -> _uiState.value.fireworksKey
            }
            
            val result = aiRepository.getAvailableModels(provider.name, apiKey)
            result.fold(
                onSuccess = { models ->
                    userPreferences.saveSyncedModels(provider.name, models)
                    _uiState.value = _uiState.value.copy(isSyncingModels = false, isSaved = true)
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(isSyncingModels = false, syncError = error.message)
                }
            )
        }
    }
    
    fun saveCustomProvider(provider: CustomProvider) {
        viewModelScope.launch {
            userPreferences.saveCustomProvider(provider)
        }
    }
    
    fun deleteCustomProvider(providerId: String) {
        viewModelScope.launch {
            userPreferences.deleteCustomProvider(providerId)
            if (_uiState.value.llmProviderId == providerId) {
                userPreferences.saveLlmProvider(AiProvider.OPENROUTER.name)
            }
        }
    }
}
