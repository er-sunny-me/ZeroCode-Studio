package com.zerocode.studio.data.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

// Tavily DTOs
data class TavilySearchRequest(
    val query: String,
    val search_depth: String = "basic",
    val include_answer: Boolean = true,
    val include_images: Boolean = false,
    val include_raw_content: Boolean = false,
    val max_results: Int = 5
)

data class TavilySearchResponse(
    val query: String,
    val answer: String?,
    val results: List<TavilyResult>
)

data class TavilyResult(
    val title: String,
    val url: String,
    val content: String,
    val score: Double,
    val raw_content: String?
)

// Brave DTOs
data class BraveSearchResponse(
    val web: BraveWebResult?
)

data class BraveWebResult(
    val results: List<BraveResultItem>
)

data class BraveResultItem(
    val title: String,
    val url: String,
    val description: String
)

// Firecrawl DTOs
data class FirecrawlSearchRequest(
    val query: String,
    val pageOptions: FirecrawlPageOptions? = null,
    val searchOptions: FirecrawlSearchOptions? = null
)

data class FirecrawlPageOptions(
    val fetchPageContent: Boolean = true
)

data class FirecrawlSearchOptions(
    val limit: Int = 5
)

data class FirecrawlSearchResponse(
    val success: Boolean,
    val data: List<FirecrawlResultItem>?
)

data class FirecrawlResultItem(
    val url: String,
    val markdown: String?,
    val title: String?,
    val description: String?
)

interface SearchApiService {

    @POST("https://api.tavily.com/search")
    suspend fun searchTavily(
        @Header("Authorization") bearerToken: String,
        @Header("Content-Type") contentType: String = "application/json",
        @Body request: TavilySearchRequest
    ): Response<TavilySearchResponse>

    @GET("https://api.search.brave.com/res/v1/web/search")
    suspend fun searchBrave(
        @Header("X-Subscription-Token") apiKey: String,
        @Header("Accept") accept: String = "application/json",
        @Query("q") query: String
    ): Response<BraveSearchResponse>

    @POST("https://api.firecrawl.dev/v1/search")
    suspend fun searchFirecrawl(
        @Header("Authorization") bearerToken: String,
        @Header("Content-Type") contentType: String = "application/json",
        @Body request: FirecrawlSearchRequest
    ): Response<FirecrawlSearchResponse>

}
