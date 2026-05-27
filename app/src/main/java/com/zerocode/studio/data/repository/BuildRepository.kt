package com.zerocode.studio.data.repository

import android.content.Context
import com.zerocode.studio.data.api.EasApiService
import com.zerocode.studio.data.local.ProjectDao
import com.zerocode.studio.data.model.BuildProgress
import com.zerocode.studio.data.model.BuildStatus
import com.zerocode.studio.data.model.toBuildStatus
import com.zerocode.studio.data.preferences.UserPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BuildRepository @Inject constructor(
    private val easApiService: EasApiService,
    private val projectDao: ProjectDao,
    private val userPreferences: UserPreferences,
    private val okHttpClient: OkHttpClient,
    @ApplicationContext private val context: Context
) {

    /**
     * Full build pipeline as a Flow of BuildProgress updates.
     * Steps: ZIP → Upload to EAS → Poll build status → Return APK URL
     */
    fun buildProject(projectId: Long): Flow<BuildProgress> = flow {

        emit(BuildProgress(BuildStatus.ZIPPING, "Project zip kar rahe hain...", 0.05f,
            listOf("📁 Files prepare ho rahe hain...")))

        // Step 1: Load project from DB
        val project = projectDao.getProjectById(projectId)
            ?: run {
                emit(BuildProgress(BuildStatus.FAILED, "Project nahi mila", errorMessage = "Project DB mein nahi hai"))
                return@flow
            }

        val expoToken = userPreferences.expoToken.firstOrNull() ?: ""
        val expoUsername = userPreferences.expoUsername.firstOrNull() ?: "zerocode"

        if (expoToken.isBlank()) {
            emit(BuildProgress(BuildStatus.FAILED, "Expo token nahi mila",
                errorMessage = "Settings mein Expo token add karein"))
            return@flow
        }

        // Step 2: Create ZIP in memory
        emit(BuildProgress(BuildStatus.ZIPPING, "ZIP bana rahe hain...", 0.1f,
            listOf("📁 Files prepare ho rahe hain...", "🗜️ ZIP compress ho raha hai...")))

        val zipBytes = createProjectZip(project.appTsx, project.packageJson, project.appJson, expoUsername)

        emit(BuildProgress(BuildStatus.UPLOADING, "EAS pe upload kar rahe hain...", 0.2f,
            listOf("📁 Files prepare ho rahe hain...",
                "🗜️ ZIP compress ho raha hai... ✅",
                "⬆️ EAS pe upload ho raha hai...")))

        // Step 3: Get EAS upload URL
        val uploadResult = initiateEasUpload(expoToken, expoUsername)
        if (uploadResult == null) {
            emit(BuildProgress(BuildStatus.FAILED, "Upload shuru nahi ho saka",
                errorMessage = "EAS Upload API se URL nahi mila"))
            return@flow
        }

        val (uploadUrl, buildId) = uploadResult

        // Step 4: Upload ZIP to S3
        val uploaded = uploadZipToS3(uploadUrl, zipBytes)
        if (!uploaded) {
            emit(BuildProgress(BuildStatus.FAILED, "Upload fail ho gaya",
                errorMessage = "ZIP upload nahi hua. Network check karein."))
            return@flow
        }

        // Save buildId to DB
        projectDao.updateBuildStatus(projectId, buildId, "QUEUED")

        emit(BuildProgress(BuildStatus.QUEUED, "Build queue mein hai...", 0.35f,
            listOf("📁 Files prepare ho rahe hain... ✅",
                "🗜️ ZIP compress ho gaya ✅",
                "⬆️ EAS pe upload hua ✅",
                "⏳ Build queue mein wait kar raha hai...")))

        // Step 5: Poll build status
        var pollCount = 0
        val maxPolls = 120 // 10 minutes max (5s intervals)

        while (pollCount < maxPolls) {
            delay(5000) // Wait 5 seconds between polls
            pollCount++

            val statusResponse = easApiService.getBuildStatus(
                bearerToken = "Bearer $expoToken",
                buildId = buildId
            )

            if (!statusResponse.isSuccessful) {
                // Continue polling on transient errors
                continue
            }

            val build = statusResponse.body() ?: continue
            val status = build.status.toBuildStatus()
            val progress = when (status) {
                BuildStatus.QUEUED -> 0.4f
                BuildStatus.IN_PROGRESS -> 0.4f + (pollCount.toFloat() / maxPolls) * 0.5f
                BuildStatus.FINISHED -> 1.0f
                BuildStatus.FAILED, BuildStatus.CANCELLED -> 1.0f
                else -> 0.5f
            }

            val logs = buildLogs(status, pollCount)

            when (status) {
                BuildStatus.FINISHED -> {
                    val apkUrl = build.artifacts?.buildUrl ?: ""
                    projectDao.updateApkUrl(buildId, apkUrl)
                    emit(BuildProgress(
                        status = BuildStatus.FINISHED,
                        message = "App ready hai! 🎉",
                        progress = 1.0f,
                        logs = logs + listOf("✅ APK ready hai!"),
                        apkUrl = apkUrl,
                        buildId = buildId
                    ))
                    return@flow
                }
                BuildStatus.FAILED, BuildStatus.CANCELLED -> {
                    emit(BuildProgress(
                        status = BuildStatus.FAILED,
                        message = "Build fail ho gayi",
                        progress = 1.0f,
                        logs = logs,
                        buildId = buildId,
                        errorMessage = "Build ${build.status}. EAS dashboard check karein."
                    ))
                    return@flow
                }
                else -> {
                    emit(BuildProgress(
                        status = status,
                        message = "Compile ho raha hai...",
                        progress = progress.coerceIn(0.35f, 0.95f),
                        logs = logs,
                        buildId = buildId
                    ))
                }
            }
        }

        emit(BuildProgress(BuildStatus.FAILED, "Timeout",
            errorMessage = "Build timeout ho gayi. EAS dashboard check karein."))
    }

    /** Create in-memory ZIP with the 3 generated files */
    private fun createProjectZip(
        appTsx: String,
        packageJson: String,
        appJson: String,
        username: String
    ): ByteArray {
        val baos = ByteArrayOutputStream()
        ZipOutputStream(baos).use { zip ->
            // Add App.tsx
            zip.putNextEntry(ZipEntry("App.tsx"))
            zip.write(appTsx.toByteArray(Charsets.UTF_8))
            zip.closeEntry()

            // Add package.json
            zip.putNextEntry(ZipEntry("package.json"))
            zip.write(packageJson.toByteArray(Charsets.UTF_8))
            zip.closeEntry()

            // Add app.json
            zip.putNextEntry(ZipEntry("app.json"))
            zip.write(appJson.toByteArray(Charsets.UTF_8))
            zip.closeEntry()

            // Add eas.json for build configuration
            val easJson = """
                {
                  "cli": { "version": ">= 5.0.0" },
                  "build": {
                    "apk": {
                      "android": { "buildType": "apk" }
                    }
                  }
                }
            """.trimIndent()
            zip.putNextEntry(ZipEntry("eas.json"))
            zip.write(easJson.toByteArray(Charsets.UTF_8))
            zip.closeEntry()
        }
        return baos.toByteArray()
    }

    /**
     * Call EAS API to initiate an upload and get a presigned URL + buildId.
     * Uses OkHttp directly for fine-grained control.
     */
    private suspend fun initiateEasUpload(token: String, username: String): Pair<String, String>? {
        return try {
            val body = JSONObject().apply {
                put("platform", "android")
                put("buildProfile", "apk")
            }.toString()

            val request = Request.Builder()
                .url("https://api.expo.dev/v2/builds")
                .addHeader("Authorization", "Bearer $token")
                .addHeader("Content-Type", "application/json")
                .post(body.toRequestBody("application/json".toMediaTypeOrNull()))
                .build()

            val response = okHttpClient.newCall(request).execute()
            if (!response.isSuccessful) return null

            val responseBody = response.body?.string() ?: return null
            val json = JSONObject(responseBody)
            val data = json.optJSONObject("data") ?: return null

            val buildId = data.optString("id") ?: return null
            val uploadUrl = data.optString("uploadUrl") ?: return null

            Pair(uploadUrl, buildId)
        } catch (e: Exception) {
            null
        }
    }

    /** Upload ZIP bytes to the pre-signed S3 URL */
    private fun uploadZipToS3(url: String, zipBytes: ByteArray): Boolean {
        return try {
            val requestBody = zipBytes.toRequestBody("application/zip".toMediaTypeOrNull())
            val request = Request.Builder()
                .url(url)
                .put(requestBody)
                .addHeader("Content-Type", "application/zip")
                .build()

            val response = okHttpClient.newCall(request).execute()
            response.isSuccessful
        } catch (e: Exception) {
            false
        }
    }

    /** Generate friendly log messages based on build status */
    private fun buildLogs(status: BuildStatus, pollCount: Int): List<String> {
        val base = listOf(
            "📁 Files prepare ho rahe hain... ✅",
            "🗜️ ZIP compress ho gaya ✅",
            "⬆️ EAS pe upload hua ✅"
        )
        return when (status) {
            BuildStatus.QUEUED -> base + listOf("⏳ Build queue mein wait kar raha hai...")
            BuildStatus.IN_PROGRESS -> base + listOf(
                "⏳ Build queue mein tha... ✅",
                "📦 npm packages install ho rahe hain...",
                if (pollCount > 5) "⚛️ Metro bundler chal raha hai..." else "",
                if (pollCount > 10) "🔨 Android APK compile ho raha hai..." else ""
            ).filter { it.isNotBlank() }
            BuildStatus.FINISHED -> base + listOf(
                "⏳ Build complete hua ✅",
                "📦 Packages install hue ✅",
                "⚛️ Metro bundle bana ✅",
                "🔨 APK compile hua ✅"
            )
            else -> base
        }
    }
}
