package com.zerocode.studio.data.api

import com.zerocode.studio.data.model.PistonExecuteRequest
import com.zerocode.studio.data.model.PistonExecuteResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface PistonApiService {
    @POST("api/v2/piston/execute")
    suspend fun executeCode(
        @Body request: PistonExecuteRequest
    ): Response<PistonExecuteResponse>
}
