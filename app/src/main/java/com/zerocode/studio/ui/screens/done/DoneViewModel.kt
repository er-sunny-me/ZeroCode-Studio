package com.zerocode.studio.ui.screens.done

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import javax.inject.Inject

data class DoneUiState(
    val apkUrl: String? = null,
    val isDownloading: Boolean = false,
    val downloadProgress: Float = 0f,
    val downloadedFilePath: String? = null,
    val error: String? = null,
    val buildId: String = ""
)

@HiltViewModel
class DoneViewModel @Inject constructor(
    private val okHttpClient: OkHttpClient,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(DoneUiState())
    val uiState: StateFlow<DoneUiState> = _uiState.asStateFlow()

    fun initialize(buildId: String, apkUrl: String?) {
        _uiState.value = DoneUiState(buildId = buildId, apkUrl = apkUrl)
    }

    fun downloadApk() {
        val url = _uiState.value.apkUrl ?: return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isDownloading = true, error = null)

            withContext(Dispatchers.IO) {
                try {
                    val request = Request.Builder().url(url).build()
                    val response = okHttpClient.newCall(request).execute()

                    if (!response.isSuccessful) {
                        _uiState.value = _uiState.value.copy(
                            isDownloading = false,
                            error = "Download fail: ${response.code}"
                        )
                        return@withContext
                    }

                    val body = response.body ?: run {
                        _uiState.value = _uiState.value.copy(
                            isDownloading = false,
                            error = "Empty response"
                        )
                        return@withContext
                    }

                    val contentLength = body.contentLength().toFloat()
                    val file = File(context.getExternalFilesDir("Downloads"), "generated-app.apk")

                    body.byteStream().use { input ->
                        file.outputStream().use { output ->
                            val buffer = ByteArray(8 * 1024)
                            var downloaded = 0L
                            var read: Int
                            while (input.read(buffer).also { read = it } != -1) {
                                output.write(buffer, 0, read)
                                downloaded += read
                                if (contentLength > 0) {
                                    _uiState.value = _uiState.value.copy(
                                        downloadProgress = downloaded / contentLength
                                    )
                                }
                            }
                        }
                    }

                    _uiState.value = _uiState.value.copy(
                        isDownloading = false,
                        downloadProgress = 1f,
                        downloadedFilePath = file.absolutePath
                    )

                } catch (e: Exception) {
                    _uiState.value = _uiState.value.copy(
                        isDownloading = false,
                        error = "Download error: ${e.message}"
                    )
                }
            }
        }
    }

    fun installApk() {
        val path = _uiState.value.downloadedFilePath ?: return
        val file = File(path)
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun shareApkLink() {
        val url = _uiState.value.apkUrl ?: return
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "ZeroCode Studio se generate hua app: $url")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, "Share APK Link").also {
            it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    }
}
