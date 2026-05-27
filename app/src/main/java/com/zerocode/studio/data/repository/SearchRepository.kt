package com.zerocode.studio.data.repository

import com.zerocode.studio.data.api.FirecrawlPageOptions
import com.zerocode.studio.data.api.FirecrawlSearchOptions
import com.zerocode.studio.data.api.FirecrawlSearchRequest
import com.zerocode.studio.data.api.SearchApiService
import com.zerocode.studio.data.api.TavilySearchRequest
import com.zerocode.studio.data.preferences.UserPreferences
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SearchRepository @Inject constructor(
    private val apiService: SearchApiService,
    private val userPreferences: UserPreferences
) {
    suspend fun performSearch(query: String): String {
        val provider = userPreferences.activeSearchProvider.firstOrNull() ?: "NONE"
        if (provider == "NONE") {
            return "Search is disabled. Inform the user that they must select a search provider in settings."
        }

        return try {
            when (provider) {
                "TAVILY" -> {
                    val apiKey = userPreferences.tavilyApiKey.firstOrNull() ?: ""
                    if (apiKey.isBlank()) return "Tavily API key is missing. Ask user to add it in settings."
                    
                    val request = TavilySearchRequest(query = query)
                    val response = apiService.searchTavily("Bearer $apiKey", request = request)
                    
                    if (response.isSuccessful) {
                        val body = response.body()
                        if (body != null) {
                            val sb = StringBuilder()
                            if (!body.answer.isNullOrBlank()) {
                                sb.append("AI Answer: ").append(body.answer).append("\n\n")
                            }
                            body.results.forEach { res ->
                                sb.append("Source: ").append(res.title).append(" (").append(res.url).append(")\n")
                                sb.append("Snippet: ").append(res.content).append("\n\n")
                            }
                            sb.toString()
                        } else "No results found from Tavily."
                    } else {
                        "Tavily Search API Error: ${response.code()} ${response.message()}"
                    }
                }
                "BRAVE" -> {
                    val apiKey = userPreferences.braveApiKey.firstOrNull() ?: ""
                    if (apiKey.isBlank()) return "Brave API key is missing. Ask user to add it in settings."
                    
                    val response = apiService.searchBrave(apiKey = apiKey, query = query)
                    if (response.isSuccessful) {
                        val body = response.body()
                        if (body?.web?.results != null && body.web.results.isNotEmpty()) {
                            val sb = StringBuilder()
                            body.web.results.forEach { res ->
                                sb.append("Source: ").append(res.title).append(" (").append(res.url).append(")\n")
                                sb.append("Snippet: ").append(res.description).append("\n\n")
                            }
                            sb.toString()
                        } else "No results found from Brave Search."
                    } else {
                        "Brave Search API Error: ${response.code()} ${response.message()}"
                    }
                }
                "FIRECRAWL" -> {
                    val apiKey = userPreferences.firecrawlApiKey.firstOrNull() ?: ""
                    if (apiKey.isBlank()) return "Firecrawl API key is missing. Ask user to add it in settings."
                    
                    val request = FirecrawlSearchRequest(
                        query = query,
                        pageOptions = FirecrawlPageOptions(fetchPageContent = true),
                        searchOptions = FirecrawlSearchOptions(limit = 3)
                    )
                    
                    val response = apiService.searchFirecrawl("Bearer $apiKey", request = request)
                    if (response.isSuccessful) {
                        val body = response.body()
                        if (body != null && body.success && !body.data.isNullOrEmpty()) {
                            val sb = StringBuilder()
                            body.data.take(3).forEach { res ->
                                sb.append("Source: ").append(res.title ?: "Unknown").append(" (").append(res.url).append(")\n")
                                sb.append("Description: ").append(res.description ?: "N/A").append("\n")
                                if (!res.markdown.isNullOrBlank()) {
                                    sb.append("Content: ").append(res.markdown.take(1500)).append("...\n\n")
                                } else {
                                    sb.append("\n")
                                }
                            }
                            sb.toString()
                        } else "No results found from Firecrawl."
                    } else {
                        "Firecrawl Search API Error: ${response.code()} ${response.message()}"
                    }
                }
                else -> "Unknown search provider: $provider"
            }
        } catch (e: Exception) {
            "Search failed due to network or internal error: ${e.message}"
        }
    }
}
