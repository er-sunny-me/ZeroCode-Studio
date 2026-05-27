package com.zerocode.studio.data.repository

import com.zerocode.studio.data.api.OpenAiCompatibleApiService
import com.zerocode.studio.data.local.ProjectDao
import com.zerocode.studio.data.local.ProjectEntity
import com.zerocode.studio.data.model.AiProvider
import com.zerocode.studio.data.model.ChatMessage
import com.zerocode.studio.data.model.ChatRequest
import com.zerocode.studio.data.model.GeneratedProject
import com.zerocode.studio.data.preferences.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import org.json.JSONObject
import java.io.BufferedReader
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AiRepository @Inject constructor(
    private val apiService: OpenAiCompatibleApiService,
    private val projectDao: ProjectDao,
    private val userPreferences: UserPreferences
) {

    companion object {
        private val UUID_REGEX = Regex("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$")

        private const val SYSTEM_PROMPT = """You are an expert React Native + Expo developer.
Your task is to generate a COMPLETE, WORKING Expo SDK 51 app based on the user's description.

RULES:
1. Always return EXACTLY valid JSON (no markdown, no explanation, just JSON).
2. The JSON must have these exact keys: "appTsx", "packageJson", "appJson"
3. "appTsx" = Complete App.tsx file with ALL screens implemented (no placeholders)
4. "packageJson" = Valid package.json with all necessary dependencies
5. "appJson" = Valid app.json with Expo configuration

TECH STACK TO USE:
- React Navigation v6 for navigation
- React Native Paper for beautiful UI components
- Expo LinearGradient for gradients
- expo-vector-icons for icons
- AsyncStorage for local data

IMPORTANT:
- Generate real, functional code — not mockups
- Include proper error handling
- Make the UI look beautiful and modern
- App name should reflect the user's request
- Use dark themes where appropriate
- All screens should have proper navigation

Return ONLY the JSON object. No markdown code blocks. No explanation."""
    }

    private fun getValidModel(savedModel: String?, provider: AiProvider): String {
        if (savedModel.isNullOrBlank()) return provider.defaultModel
        if (savedModel.matches(UUID_REGEX)) return provider.defaultModel
        return savedModel
    }

    private suspend fun getApiKey(provider: AiProvider): String {
        return when (provider) {
            AiProvider.NVIDIA -> userPreferences.nvidiaApiKey.firstOrNull() ?: ""
            AiProvider.OPENAI -> userPreferences.openaiApiKey.firstOrNull() ?: ""
            AiProvider.GROQ -> userPreferences.groqApiKey.firstOrNull() ?: ""
            AiProvider.OPENROUTER -> userPreferences.openRouterApiKey.firstOrNull() ?: ""
            AiProvider.GEMINI -> userPreferences.geminiApiKey.firstOrNull() ?: ""
            AiProvider.ANTHROPIC -> userPreferences.anthropicApiKey.firstOrNull() ?: ""
            AiProvider.DEEPSEEK -> userPreferences.deepseekApiKey.firstOrNull() ?: ""
            AiProvider.MISTRAL -> userPreferences.mistralApiKey.firstOrNull() ?: ""
            AiProvider.COHERE -> userPreferences.cohereApiKey.firstOrNull() ?: ""
            AiProvider.TOGETHER -> userPreferences.togetherApiKey.firstOrNull() ?: ""
            AiProvider.FIREWORKS -> userPreferences.fireworksApiKey.firstOrNull() ?: ""
        }
    }

    private fun getProviderAndModel(): Pair<AiProvider, suspend () -> String> {
        return Pair(AiProvider.OPENROUTER) {
            userPreferences.llmModel.firstOrNull() ?: ""
        }
    }

    suspend fun generateProject(userPrompt: String): Result<Long> {
        return try {
            val providerName = userPreferences.llmProvider.firstOrNull() ?: "OPENROUTER"
            val customProviders = userPreferences.customProviders.firstOrNull() ?: emptyList()
            val customProvider = customProviders.find { it.id == providerName }
            
            val savedModel = userPreferences.llmModel.firstOrNull()

            val model: String
            val apiKey: String
            val url: String
            val isAnthropic: Boolean
            val customHeaders: Map<String, String>

            if (customProvider != null) {
                model = if (savedModel.isNullOrBlank() || savedModel.matches(UUID_REGEX)) {
                    customProvider.models.firstOrNull()?.id ?: "unknown"
                } else savedModel
                apiKey = customProvider.apiKey
                url = if (customProvider.baseUrl.endsWith("/")) "${customProvider.baseUrl}v1/chat/completions" else "${customProvider.baseUrl}/v1/chat/completions"
                isAnthropic = false
                customHeaders = customProvider.headers.associate { it.name to it.value }
                
                if (apiKey.isBlank() && customHeaders.isEmpty()) {
                    // API key is optional for custom providers if they use headers
                }
            } else {
                val provider = try { AiProvider.valueOf(providerName) } catch (e: Exception) { AiProvider.OPENROUTER }
                model = getValidModel(savedModel, provider)
                apiKey = getApiKey(provider)
                
                if (apiKey.isBlank()) {
                    return Result.failure(Exception("${provider.displayName} API key nahi mila. Settings mein add karein."))
                }
                
                url = when (provider) {
                    AiProvider.GEMINI -> "${provider.baseUrl}chat/completions"
                    AiProvider.ANTHROPIC -> "${provider.baseUrl}v1/messages"
                    else -> if (provider.baseUrl.endsWith("/")) "${provider.baseUrl}v1/chat/completions" else "${provider.baseUrl}/v1/chat/completions"
                }
                isAnthropic = provider == AiProvider.ANTHROPIC
                customHeaders = emptyMap()
            }

            val request = ChatRequest(
                model = model,
                messages = listOf(
                    ChatMessage(role = "system", content = SYSTEM_PROMPT),
                    ChatMessage(role = "user", content = "Create this app: $userPrompt")
                ),
                maxTokens = 4096,
                temperature = 0.1
            )

            val content = if (isAnthropic) {
                val systemMessage = request.messages.firstOrNull { it.role == "system" }?.content ?: ""
                val userMessages = request.messages.filter { it.role != "system" }.map { 
                    mapOf("role" to it.role, "content" to it.content) 
                }
                val anthropicBody = mapOf(
                    "model" to model,
                    "max_tokens" to request.maxTokens,
                    "temperature" to request.temperature,
                    "system" to systemMessage,
                    "messages" to userMessages
                )
                
                val response = apiService.generateAnthropicCode(
                    url = url,
                    apiKey = apiKey,
                    version = "2023-06-01",
                    request = anthropicBody
                )

                if (!response.isSuccessful) {
                    val errorBody = response.errorBody()?.string() ?: "Unknown error"
                    return Result.failure(Exception("API Error ${response.code()}: $errorBody"))
                }

                val bodyStr = response.body()?.string() ?: ""
                val json = org.json.JSONObject(bodyStr)
                json.optJSONArray("content")?.optJSONObject(0)?.optString("text")
                    ?: return Result.failure(Exception("Empty response from Anthropic"))
            } else {
                val authHeader = if (apiKey.isNotBlank()) "Bearer $apiKey" else null
                val response = apiService.generateCode(
                    url = url,
                    bearerToken = authHeader,
                    customHeaders = customHeaders,
                    request = request
                )

                if (!response.isSuccessful) {
                    val errorBody = response.errorBody()?.string() ?: "Unknown error"
                    return Result.failure(Exception("API Error ${response.code()}: $errorBody"))
                }

                response.body()?.choices?.firstOrNull()?.message?.content
                    ?: return Result.failure(Exception("AI ne koi response nahi diya"))
            }

            val project = parseGeneratedProject(content, userPrompt)
                ?: return Result.failure(Exception("AI response parse nahi hua. Dobara try karein."))

            val entity = ProjectEntity(
                prompt = userPrompt,
                appTsx = project.appTsx,
                packageJson = project.packageJson,
                appJson = project.appJson
            )
            val projectId = projectDao.insertProject(entity)

            Result.success(projectId)

        } catch (e: Exception) {
            Result.failure(Exception("Generation failed: ${e.message}"))
        }
    }

    suspend fun generateChatReply(messages: List<ChatMessage>): Result<String> {
        return try {
            val providerName = userPreferences.llmProvider.firstOrNull() ?: "OPENROUTER"
            val customProviders = userPreferences.customProviders.firstOrNull() ?: emptyList()
            val customProvider = customProviders.find { it.id == providerName }
            
            val savedModel = userPreferences.llmModel.firstOrNull()

            val model: String
            val apiKey: String
            val url: String
            val isAnthropic: Boolean
            val customHeaders: Map<String, String>

            if (customProvider != null) {
                model = if (savedModel.isNullOrBlank() || savedModel.matches(UUID_REGEX)) {
                    customProvider.models.firstOrNull()?.id ?: "unknown"
                } else savedModel
                apiKey = customProvider.apiKey
                url = if (customProvider.baseUrl.endsWith("/")) "${customProvider.baseUrl}v1/chat/completions" else "${customProvider.baseUrl}/v1/chat/completions"
                isAnthropic = false
                customHeaders = customProvider.headers.associate { it.name to it.value }
            } else {
                val provider = try { AiProvider.valueOf(providerName) } catch (e: Exception) { AiProvider.OPENROUTER }
                model = getValidModel(savedModel, provider)
                apiKey = getApiKey(provider)
                
                if (apiKey.isBlank()) {
                    return Result.failure(Exception("${provider.displayName} API key is missing. Go to Settings."))
                }
                
                url = when (provider) {
                    AiProvider.GEMINI -> "${provider.baseUrl}chat/completions"
                    AiProvider.ANTHROPIC -> "${provider.baseUrl}v1/messages"
                    else -> if (provider.baseUrl.endsWith("/")) "${provider.baseUrl}v1/chat/completions" else "${provider.baseUrl}/v1/chat/completions"
                }
                isAnthropic = provider == AiProvider.ANTHROPIC
                customHeaders = emptyMap()
            }

            val request = ChatRequest(
                model = model,
                messages = messages,
                maxTokens = 4096,
                temperature = 0.5
            )

            val content = if (isAnthropic) {
                val systemMessage = request.messages.firstOrNull { it.role == "system" }?.content ?: ""
                val userMessages = request.messages.filter { it.role != "system" }.map { 
                    mapOf("role" to it.role, "content" to it.content) 
                }
                val anthropicBody = mapOf(
                    "model" to model,
                    "max_tokens" to request.maxTokens,
                    "temperature" to request.temperature,
                    "system" to systemMessage,
                    "messages" to userMessages
                )
                
                val response = apiService.generateAnthropicCode(
                    url = url,
                    apiKey = apiKey,
                    version = "2023-06-01",
                    request = anthropicBody
                )

                if (!response.isSuccessful) {
                    val errorBody = response.errorBody()?.string() ?: "Unknown error"
                    return Result.failure(Exception("API Error ${response.code()}: $errorBody"))
                }

                val bodyStr = response.body()?.string() ?: ""
                val json = org.json.JSONObject(bodyStr)
                json.optJSONArray("content")?.optJSONObject(0)?.optString("text")
                    ?: return Result.failure(Exception("Empty response from Anthropic"))
            } else {
                val authHeader = if (apiKey.isNotBlank()) "Bearer $apiKey" else null
                val response = apiService.generateCode(
                    url = url,
                    bearerToken = authHeader,
                    customHeaders = customHeaders,
                    request = request
                )

                if (!response.isSuccessful) {
                    val errorBody = response.errorBody()?.string() ?: "Unknown error"
                    return Result.failure(Exception("API Error ${response.code()}: $errorBody"))
                }

                response.body()?.choices?.firstOrNull()?.message?.content
                    ?: return Result.failure(Exception("Empty response from AI"))
            }

            Result.success(content)
        } catch (e: Exception) {
            Result.failure(Exception("Chat failed: ${e.message}"))
        }
    }

    suspend fun generateChatStream(messages: List<ChatMessage>, isAskMode: Boolean = false): Flow<String> = flow {
        val providerName = userPreferences.llmProvider.firstOrNull() ?: "OPENROUTER"
        val customProviders = userPreferences.customProviders.firstOrNull() ?: emptyList()
        val customProvider = customProviders.find { it.id == providerName }
        
        val savedModel = userPreferences.llmModel.firstOrNull()

        var model: String
        val apiKey: String
        val url: String
        val isAnthropic: Boolean
        val customHeaders: Map<String, String>

        if (customProvider != null) {
            model = if (savedModel.isNullOrBlank() || savedModel.matches(UUID_REGEX)) {
                customProvider.models.firstOrNull()?.id ?: "unknown"
            } else savedModel
            apiKey = customProvider.apiKey
            url = if (customProvider.baseUrl.endsWith("/")) "${customProvider.baseUrl}v1/chat/completions" else "${customProvider.baseUrl}/v1/chat/completions"
            isAnthropic = false
            customHeaders = customProvider.headers.associate { it.name to it.value }
        } else {
            val provider = try { AiProvider.valueOf(providerName) } catch (e: Exception) { AiProvider.OPENROUTER }
            model = getValidModel(savedModel, provider)
            
            if (model == "Auto") {
                model = if (isAskMode) {
                    when (provider) {
                        AiProvider.OPENROUTER -> "google/gemini-flash-1.5"
                        AiProvider.GROQ -> "llama3-8b-8192"
                        AiProvider.OPENAI -> "gpt-4o-mini"
                        AiProvider.ANTHROPIC -> "claude-3-haiku-20240307"
                        else -> provider.defaultModel
                    }
                } else {
                    when (provider) {
                        AiProvider.OPENROUTER -> "deepseek/deepseek-r1-distill-llama-70b"
                        AiProvider.GROQ -> "deepseek-r1-distill-llama-70b"
                        AiProvider.OPENAI -> "o3-mini"
                        else -> provider.defaultModel
                    }
                }
            }

            apiKey = getApiKey(provider)
            
            if (apiKey.isBlank()) {
                throw Exception("${provider.displayName} API key is missing. Go to Settings.")
            }
            
            url = when (provider) {
                AiProvider.GEMINI -> "${provider.baseUrl}chat/completions"
                AiProvider.ANTHROPIC -> "${provider.baseUrl}v1/messages"
                else -> if (provider.baseUrl.endsWith("/")) "${provider.baseUrl}v1/chat/completions" else "${provider.baseUrl}/v1/chat/completions"
            }
            isAnthropic = provider == AiProvider.ANTHROPIC
            customHeaders = if (provider == AiProvider.GEMINI) {
                mapOf("x-goog-api-key" to apiKey)
            } else {
                emptyMap()
            }
        }

        if (isAnthropic) {
            val systemMessage = messages.firstOrNull { it.role == "system" }?.content ?: ""
            val userMessages = messages.filter { it.role != "system" }.map { 
                mapOf("role" to it.role, "content" to it.content) 
            }
            val anthropicBody = mapOf(
                "model" to model,
                "max_tokens" to 4096,
                "temperature" to 0.5,
                "system" to systemMessage,
                "messages" to userMessages,
                "stream" to true
            )
            
            val responseBody = apiService.generateAnthropicCodeStream(
                url = url,
                apiKey = apiKey,
                version = "2023-06-01",
                request = anthropicBody
            )
            
            responseBody.byteStream().bufferedReader().use { reader ->
                var line = reader.readLine()
                while (line != null) {
                    if (line.startsWith("data: ")) {
                        val data = line.substring(6).trim()
                        if (data == "[DONE]") break
                        try {
                            val json = JSONObject(data)
                            if (json.optString("type") == "content_block_delta") {
                                val delta = json.optJSONObject("delta")
                                if (delta?.optString("type") == "text_delta") {
                                    val text = delta.optString("text", "")
                                    if (text.isNotEmpty()) {
                                        emit(text)
                                    }
                                }
                            }
                        } catch (e: Exception) { }
                    }
                    line = reader.readLine()
                }
            }
        } else {
            val request = ChatRequest(
                model = model,
                messages = messages,
                maxTokens = 4096,
                temperature = 0.5,
                stream = true
            )
            
            val authHeader = if (apiKey.isNotBlank()) "Bearer $apiKey" else null
            val responseBody = apiService.generateCodeStream(
                url = url,
                bearerToken = authHeader,
                customHeaders = customHeaders,
                request = request
            )
            
            responseBody.byteStream().bufferedReader().use { reader ->
                var line = reader.readLine()
                while (line != null) {
                    if (line.startsWith("data: ")) {
                        val data = line.substring(6).trim()
                        if (data == "[DONE]") break
                        try {
                            val json = JSONObject(data)
                            val choices = json.optJSONArray("choices")
                            if (choices != null && choices.length() > 0) {
                                val delta = choices.optJSONObject(0)?.optJSONObject("delta")
                                val text = delta?.optString("content", "")
                                if (!text.isNullOrEmpty()) {
                                    emit(text)
                                }
                            }
                        } catch (e: Exception) { }
                    }
                    line = reader.readLine()
                }
            }
        }
    }.flowOn(Dispatchers.IO)
    

    suspend fun getAvailableModels(providerName: String, apiKey: String): Result<List<String>> {
        return try {
            val customProviders = userPreferences.customProviders.firstOrNull() ?: emptyList()
            val customProvider = customProviders.find { it.id == providerName }
            
            val url: String
            val customHeaders: Map<String, String>
            val authHeader: String?
            
            if (customProvider != null) {
                url = if (customProvider.baseUrl.endsWith("/")) {
                    "${customProvider.baseUrl}v1/models"
                } else {
                    "${customProvider.baseUrl}/v1/models"
                }
                customHeaders = customProvider.headers.associate { it.name to it.value }
                authHeader = if (customProvider.apiKey.isNotBlank()) "Bearer ${customProvider.apiKey}" else null
            } else {
                val provider = try { AiProvider.valueOf(providerName) } catch (e: Exception) { AiProvider.OPENROUTER }
                if (apiKey.isBlank()) {
                    return Result.failure(Exception("${provider.displayName} API key is missing."))
                }
    
                url = if (provider.baseUrl.endsWith("/")) {
                    "${provider.baseUrl}v1/models"
                } else {
                    "${provider.baseUrl}/v1/models"
                }
                
                customHeaders = if (provider == AiProvider.GEMINI) {
                    mapOf("x-goog-api-key" to apiKey)
                } else {
                    emptyMap()
                }
                
                authHeader = "Bearer $apiKey"
            }

            val response = apiService.getModels(
                url = url,
                bearerToken = authHeader,
                customHeaders = customHeaders
            )

            if (!response.isSuccessful) {
                val errorBody = response.errorBody()?.string() ?: "Unknown error"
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
                } catch (e: Exception) {
                    // Not a JSON object, leave as is
                }
                
                if (parsedMessage.length > 150) {
                    parsedMessage = parsedMessage.substring(0, 150) + "..."
                }
                
                return Result.failure(Exception("API Error ${response.code()}: $parsedMessage"))
            }

            val models = response.body()?.data?.map { it.id } ?: emptyList()
            if (models.isEmpty()) {
                Result.failure(Exception("No models returned from API"))
            } else {
                val filteredModels = models.filter { !it.matches(UUID_REGEX) }
                
                val sorted = filteredModels.sortedBy { 
                    when {
                        it.contains("coder", ignoreCase = true) -> 0
                        it.contains("instruct", ignoreCase = true) -> 1
                        it.contains("chat", ignoreCase = true) -> 2
                        else -> 3
                    }
                }
                Result.success(sorted)
            }
        } catch (e: Exception) {
            Result.failure(Exception("Failed to fetch models: ${e.message}"))
        }
    }

    suspend fun getProject(projectId: Long): ProjectEntity? {
        return projectDao.getProjectById(projectId)
    }

    private fun parseGeneratedProject(content: String, prompt: String): GeneratedProject? {
        return try {
            val cleaned = content
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()

            val json = JSONObject(cleaned)
            GeneratedProject(
                appTsx = json.getString("appTsx"),
                packageJson = json.getString("packageJson"),
                appJson = json.getString("appJson"),
                prompt = prompt
            )
        } catch (e: Exception) {
            try {
                val start = content.indexOf('{')
                val end = content.lastIndexOf('}')
                if (start >= 0 && end > start) {
                    val jsonStr = content.substring(start, end + 1)
                    val json = JSONObject(jsonStr)
                    GeneratedProject(
                        appTsx = json.getString("appTsx"),
                        packageJson = json.getString("packageJson"),
                        appJson = json.getString("appJson"),
                        prompt = prompt
                    )
                } else null
            } catch (e2: Exception) {
                null
            }
        }
    }
}
