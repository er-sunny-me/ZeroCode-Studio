package com.zerocode.studio.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.zerocode.studio.data.model.CustomProvider

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "zerocode_prefs")

@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext private val context: Context,
    private val moshi: Moshi
) {
    companion object {
        val NVIDIA_API_KEY = stringPreferencesKey("nvidia_api_key")
        val OPENAI_API_KEY = stringPreferencesKey("openai_api_key")
        val GROQ_API_KEY = stringPreferencesKey("groq_api_key")
        val OPENROUTER_API_KEY = stringPreferencesKey("openrouter_api_key")
        val GEMINI_API_KEY = stringPreferencesKey("gemini_api_key")
        val ANTHROPIC_API_KEY = stringPreferencesKey("anthropic_api_key")
        val DEEPSEEK_API_KEY = stringPreferencesKey("deepseek_api_key")
        val MISTRAL_API_KEY = stringPreferencesKey("mistral_api_key")
        val COHERE_API_KEY = stringPreferencesKey("cohere_api_key")
        val TOGETHER_API_KEY = stringPreferencesKey("together_api_key")
        val FIREWORKS_API_KEY = stringPreferencesKey("fireworks_api_key")
        
        val LLM_PROVIDER = stringPreferencesKey("llm_provider")
        val LLM_MODEL = stringPreferencesKey("llm_model")
        val EXPO_TOKEN = stringPreferencesKey("expo_token")
        val EXPO_USERNAME = stringPreferencesKey("expo_username")
        
        val SYNCED_MODELS_NVIDIA = stringPreferencesKey("synced_models_nvidia")
        val SYNCED_MODELS_OPENAI = stringPreferencesKey("synced_models_openai")
        val SYNCED_MODELS_GROQ = stringPreferencesKey("synced_models_groq")
        val SYNCED_MODELS_OPENROUTER = stringPreferencesKey("synced_models_openrouter")
        val SYNCED_MODELS_GEMINI = stringPreferencesKey("synced_models_gemini")
        val SYNCED_MODELS_ANTHROPIC = stringPreferencesKey("synced_models_anthropic")
        val SYNCED_MODELS_DEEPSEEK = stringPreferencesKey("synced_models_deepseek")
        val SYNCED_MODELS_MISTRAL = stringPreferencesKey("synced_models_mistral")
        val SYNCED_MODELS_COHERE = stringPreferencesKey("synced_models_cohere")
        val SYNCED_MODELS_TOGETHER = stringPreferencesKey("synced_models_together")
        val SYNCED_MODELS_FIREWORKS = stringPreferencesKey("synced_models_fireworks")
        
        val CUSTOM_PROVIDERS = stringPreferencesKey("custom_providers")
        
        val TAVILY_API_KEY = stringPreferencesKey("tavily_api_key")
        val BRAVE_API_KEY = stringPreferencesKey("brave_api_key")
        val FIRECRAWL_API_KEY = stringPreferencesKey("firecrawl_api_key")
        val ACTIVE_SEARCH_PROVIDER = stringPreferencesKey("active_search_provider")
    }

    private val customProvidersAdapter = moshi.adapter<List<CustomProvider>>(
        Types.newParameterizedType(List::class.java, CustomProvider::class.java)
    )

    val nvidiaApiKey: Flow<String> = context.dataStore.data
        .map { it[NVIDIA_API_KEY] ?: "" }

    val openaiApiKey: Flow<String> = context.dataStore.data
        .map { it[OPENAI_API_KEY] ?: "" }

    val groqApiKey: Flow<String> = context.dataStore.data
        .map { it[GROQ_API_KEY] ?: "" }

    val openRouterApiKey: Flow<String> = context.dataStore.data
        .map { it[OPENROUTER_API_KEY] ?: "" }

    val geminiApiKey: Flow<String> = context.dataStore.data
        .map { it[GEMINI_API_KEY] ?: "" }

    val anthropicApiKey: Flow<String> = context.dataStore.data
        .map { it[ANTHROPIC_API_KEY] ?: "" }

    val deepseekApiKey: Flow<String> = context.dataStore.data
        .map { it[DEEPSEEK_API_KEY] ?: "" }

    val mistralApiKey: Flow<String> = context.dataStore.data
        .map { it[MISTRAL_API_KEY] ?: "" }

    val cohereApiKey: Flow<String> = context.dataStore.data
        .map { it[COHERE_API_KEY] ?: "" }

    val togetherApiKey: Flow<String> = context.dataStore.data
        .map { it[TOGETHER_API_KEY] ?: "" }

    val fireworksApiKey: Flow<String> = context.dataStore.data
        .map { it[FIREWORKS_API_KEY] ?: "" }

    val llmProvider: Flow<String> = context.dataStore.data
        .map { it[LLM_PROVIDER] ?: "OPENROUTER" }

    val llmModel: Flow<String> = context.dataStore.data
        .map { it[LLM_MODEL] ?: "" }

    val expoToken: Flow<String> = context.dataStore.data
        .map { it[EXPO_TOKEN] ?: "" }

    val expoUsername: Flow<String> = context.dataStore.data
        .map { it[EXPO_USERNAME] ?: "" }

    val syncedModelsNvidia: Flow<List<String>> = context.dataStore.data
        .map { it[SYNCED_MODELS_NVIDIA]?.split(",")?.filter { s -> s.isNotBlank() } ?: emptyList() }

    val syncedModelsOpenAi: Flow<List<String>> = context.dataStore.data
        .map { it[SYNCED_MODELS_OPENAI]?.split(",")?.filter { s -> s.isNotBlank() } ?: emptyList() }

    val syncedModelsGroq: Flow<List<String>> = context.dataStore.data
        .map { it[SYNCED_MODELS_GROQ]?.split(",")?.filter { s -> s.isNotBlank() } ?: emptyList() }

    val syncedModelsOpenRouter: Flow<List<String>> = context.dataStore.data
        .map { it[SYNCED_MODELS_OPENROUTER]?.split(",")?.filter { s -> s.isNotBlank() } ?: emptyList() }

    val syncedModelsGemini: Flow<List<String>> = context.dataStore.data
        .map { it[SYNCED_MODELS_GEMINI]?.split(",")?.filter { s -> s.isNotBlank() } ?: emptyList() }

    val syncedModelsAnthropic: Flow<List<String>> = context.dataStore.data
        .map { it[SYNCED_MODELS_ANTHROPIC]?.split(",")?.filter { s -> s.isNotBlank() } ?: emptyList() }

    val syncedModelsDeepSeek: Flow<List<String>> = context.dataStore.data
        .map { it[SYNCED_MODELS_DEEPSEEK]?.split(",")?.filter { s -> s.isNotBlank() } ?: emptyList() }

    val syncedModelsMistral: Flow<List<String>> = context.dataStore.data
        .map { it[SYNCED_MODELS_MISTRAL]?.split(",")?.filter { s -> s.isNotBlank() } ?: emptyList() }

    val syncedModelsCohere: Flow<List<String>> = context.dataStore.data
        .map { it[SYNCED_MODELS_COHERE]?.split(",")?.filter { s -> s.isNotBlank() } ?: emptyList() }

    val syncedModelsTogether: Flow<List<String>> = context.dataStore.data
        .map { it[SYNCED_MODELS_TOGETHER]?.split(",")?.filter { s -> s.isNotBlank() } ?: emptyList() }

    val syncedModelsFireworks: Flow<List<String>> = context.dataStore.data
        .map { it[SYNCED_MODELS_FIREWORKS]?.split(",")?.filter { s -> s.isNotBlank() } ?: emptyList() }

    val tavilyApiKey: Flow<String> = context.dataStore.data.map { it[TAVILY_API_KEY] ?: "" }
    val braveApiKey: Flow<String> = context.dataStore.data.map { it[BRAVE_API_KEY] ?: "" }
    val firecrawlApiKey: Flow<String> = context.dataStore.data.map { it[FIRECRAWL_API_KEY] ?: "" }
    val activeSearchProvider: Flow<String> = context.dataStore.data.map { it[ACTIVE_SEARCH_PROVIDER] ?: "NONE" }

    val customProviders: Flow<List<CustomProvider>> = context.dataStore.data
        .map { prefs ->
            val json = prefs[CUSTOM_PROVIDERS]
            if (json.isNullOrBlank()) emptyList()
            else {
                try {
                    customProvidersAdapter.fromJson(json) ?: emptyList()
                } catch (e: Exception) {
                    emptyList()
                }
            }
        }

    suspend fun saveCustomProvider(provider: CustomProvider) {
        context.dataStore.edit { prefs ->
            val json = prefs[CUSTOM_PROVIDERS]
            val currentList = if (json.isNullOrBlank()) emptyList() else {
                try { customProvidersAdapter.fromJson(json) ?: emptyList() } catch (e: Exception) { emptyList() }
            }
            val newList = currentList.toMutableList()
            val index = newList.indexOfFirst { it.id == provider.id }
            if (index != -1) {
                newList[index] = provider
            } else {
                newList.add(provider)
            }
            prefs[CUSTOM_PROVIDERS] = customProvidersAdapter.toJson(newList)
        }
    }

    suspend fun deleteCustomProvider(providerId: String) {
        context.dataStore.edit { prefs ->
            val json = prefs[CUSTOM_PROVIDERS]
            val currentList = if (json.isNullOrBlank()) emptyList() else {
                try { customProvidersAdapter.fromJson(json) ?: emptyList() } catch (e: Exception) { emptyList() }
            }
            val newList = currentList.filter { it.id != providerId }
            prefs[CUSTOM_PROVIDERS] = customProvidersAdapter.toJson(newList)
        }
    }

    suspend fun saveNvidiaApiKey(key: String) {
        context.dataStore.edit { it[NVIDIA_API_KEY] = key }
    }

    suspend fun saveOpenAiApiKey(key: String) {
        context.dataStore.edit { it[OPENAI_API_KEY] = key }
    }

    suspend fun saveGroqApiKey(key: String) {
        context.dataStore.edit { it[GROQ_API_KEY] = key }
    }

    suspend fun saveOpenRouterApiKey(key: String) {
        context.dataStore.edit { it[OPENROUTER_API_KEY] = key }
    }

    suspend fun saveGeminiApiKey(key: String) {
        context.dataStore.edit { it[GEMINI_API_KEY] = key }
    }

    suspend fun saveAnthropicApiKey(key: String) {
        context.dataStore.edit { it[ANTHROPIC_API_KEY] = key }
    }

    suspend fun saveDeepSeekApiKey(key: String) {
        context.dataStore.edit { it[DEEPSEEK_API_KEY] = key }
    }

    suspend fun saveMistralApiKey(key: String) {
        context.dataStore.edit { it[MISTRAL_API_KEY] = key }
    }

    suspend fun saveCohereApiKey(key: String) {
        context.dataStore.edit { it[COHERE_API_KEY] = key }
    }

    suspend fun saveTogetherApiKey(key: String) {
        context.dataStore.edit { it[TOGETHER_API_KEY] = key }
    }

    suspend fun saveFireworksApiKey(key: String) {
        context.dataStore.edit { it[FIREWORKS_API_KEY] = key }
    }

    suspend fun saveLlmProvider(provider: String) {
        context.dataStore.edit { it[LLM_PROVIDER] = provider }
    }

    suspend fun saveLlmModel(model: String) {
        context.dataStore.edit { it[LLM_MODEL] = model }
    }

    suspend fun saveExpoToken(token: String) {
        context.dataStore.edit { it[EXPO_TOKEN] = token }
    }

    suspend fun saveExpoUsername(username: String) {
        context.dataStore.edit { it[EXPO_USERNAME] = username }
    }

    suspend fun saveSyncedModels(provider: String, models: List<String>) {
        val joined = models.joinToString(",")
        context.dataStore.edit {
            when (provider) {
                "NVIDIA" -> it[SYNCED_MODELS_NVIDIA] = joined
                "OPENAI" -> it[SYNCED_MODELS_OPENAI] = joined
                "GROQ" -> it[SYNCED_MODELS_GROQ] = joined
                "OPENROUTER" -> it[SYNCED_MODELS_OPENROUTER] = joined
                "GEMINI" -> it[SYNCED_MODELS_GEMINI] = joined
                "ANTHROPIC" -> it[SYNCED_MODELS_ANTHROPIC] = joined
                "DEEPSEEK" -> it[SYNCED_MODELS_DEEPSEEK] = joined
                "MISTRAL" -> it[SYNCED_MODELS_MISTRAL] = joined
                "COHERE" -> it[SYNCED_MODELS_COHERE] = joined
                "TOGETHER" -> it[SYNCED_MODELS_TOGETHER] = joined
                "FIREWORKS" -> it[SYNCED_MODELS_FIREWORKS] = joined
            }
        }
    }

    suspend fun saveTavilyApiKey(key: String) {
        context.dataStore.edit { it[TAVILY_API_KEY] = key }
    }

    suspend fun saveBraveApiKey(key: String) {
        context.dataStore.edit { it[BRAVE_API_KEY] = key }
    }

    suspend fun saveFirecrawlApiKey(key: String) {
        context.dataStore.edit { it[FIRECRAWL_API_KEY] = key }
    }

    suspend fun saveActiveSearchProvider(provider: String) {
        context.dataStore.edit { it[ACTIVE_SEARCH_PROVIDER] = provider }
    }

    suspend fun clearAll() {
        context.dataStore.edit { it.clear() }
    }
}
