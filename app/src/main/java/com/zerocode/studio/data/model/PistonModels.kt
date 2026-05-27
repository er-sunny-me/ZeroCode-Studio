package com.zerocode.studio.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class PistonExecuteRequest(
    @Json(name = "language") val language: String,
    @Json(name = "version") val version: String,
    @Json(name = "files") val files: List<PistonFile>
)

@JsonClass(generateAdapter = true)
data class PistonFile(
    @Json(name = "name") val name: String,
    @Json(name = "content") val content: String
)

@JsonClass(generateAdapter = true)
data class PistonExecuteResponse(
    @Json(name = "language") val language: String,
    @Json(name = "version") val version: String,
    @Json(name = "run") val run: PistonRunResult,
    @Json(name = "compile") val compile: PistonRunResult? = null
)

@JsonClass(generateAdapter = true)
data class PistonRunResult(
    @Json(name = "stdout") val stdout: String,
    @Json(name = "stderr") val stderr: String,
    @Json(name = "output") val output: String,
    @Json(name = "code") val code: Int?,
    @Json(name = "signal") val signal: String?
)
