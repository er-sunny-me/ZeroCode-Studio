package com.zerocode.studio.data.api

import com.zerocode.studio.data.model.EasBuildResponse
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface EasApiService {

    /**
     * Get build status by ID
     * GET https://api.expo.dev/v2/builds/{buildId}
     */
    @GET("v2/builds/{buildId}")
    suspend fun getBuildStatus(
        @Header("Authorization") bearerToken: String,
        @Path("buildId") buildId: String
    ): Response<EasBuildResponse>

    /**
     * Upload the ZIP to a pre-signed S3 URL (PUT)
     * URL comes from EAS upload initiation
     */
    @PUT
    suspend fun uploadZip(
        @Url url: String,
        @Header("Content-Type") contentType: String = "application/zip",
        @Body body: RequestBody
    ): Response<Void>
}
