package com.zerocode.studio.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

// ========== EAS Build Models ==========

@JsonClass(generateAdapter = true)
data class EasBuildRequest(
    @Json(name = "platform") val platform: String = "android",
    @Json(name = "buildProfile") val buildProfile: String = "apk"
)

@JsonClass(generateAdapter = true)
data class EasUploadResponse(
    @Json(name = "bucketKey") val bucketKey: String,
    @Json(name = "url") val url: String
)

@JsonClass(generateAdapter = true)
data class EasBuildResponse(
    @Json(name = "id") val id: String,
    @Json(name = "status") val status: String,
    @Json(name = "platform") val platform: String,
    @Json(name = "artifacts") val artifacts: BuildArtifacts?
)

@JsonClass(generateAdapter = true)
data class BuildArtifacts(
    @Json(name = "buildUrl") val buildUrl: String?,
    @Json(name = "logsS3KeyPrefix") val logsS3KeyPrefix: String?
)

// ========== Build Status ==========

enum class BuildStatus {
    IDLE,
    ZIPPING,
    UPLOADING,
    QUEUED,
    IN_PROGRESS,
    FINISHED,
    FAILED,
    CANCELLED
}

data class BuildProgress(
    val status: BuildStatus = BuildStatus.IDLE,
    val message: String = "",
    val progress: Float = 0f,
    val logs: List<String> = emptyList(),
    val apkUrl: String? = null,
    val buildId: String? = null,
    val errorMessage: String? = null
)

fun String.toBuildStatus(): BuildStatus = when (this.lowercase()) {
    "queued" -> BuildStatus.QUEUED
    "in-progress", "in_progress" -> BuildStatus.IN_PROGRESS
    "finished" -> BuildStatus.FINISHED
    "errored", "failed" -> BuildStatus.FAILED
    "cancelled" -> BuildStatus.CANCELLED
    else -> BuildStatus.IN_PROGRESS
}
