package com.zerocode.studio.data.local

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LanguageManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val okHttpClient: OkHttpClient
) {
    private val executionDir = File(context.filesDir, "execution")

    private val _isPythonInstalled = MutableStateFlow(checkPythonInstalled())
    val isPythonInstalled: StateFlow<Boolean> = _isPythonInstalled.asStateFlow()

    private val _downloadProgress = MutableStateFlow(0f)
    val downloadProgress: StateFlow<Float> = _downloadProgress.asStateFlow()

    private val _isDownloading = MutableStateFlow(false)
    val isDownloading: StateFlow<Boolean> = _isDownloading.asStateFlow()

    private val _downloadError = MutableStateFlow<String?>(null)
    val downloadError: StateFlow<String?> = _downloadError.asStateFlow()

    init {
        if (!executionDir.exists()) {
            executionDir.mkdirs()
        }
        val runnerFile = File(executionDir, "runner.html")
        runnerFile.writeText(RUNNER_HTML)
    }

    private fun checkPythonInstalled(): Boolean {
        val skulpt = File(executionDir, "skulpt.min.js")
        val stdlib = File(executionDir, "skulpt-stdlib.js")
        val runner = File(executionDir, "runner.html")
        return skulpt.exists() && stdlib.exists() && runner.exists()
    }

    suspend fun downloadPythonOfflineSupport(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            _isDownloading.value = true
            _downloadError.value = null
            _downloadProgress.value = 0.1f

            // Write runner.html
            val runnerFile = File(executionDir, "runner.html")
            runnerFile.writeText(RUNNER_HTML)
            _downloadProgress.value = 0.2f

            // Download skulpt.min.js
            val skulptUrl = "https://cdn.jsdelivr.net/npm/skulpt@1.2.0/dist/skulpt.min.js"
            downloadFile(skulptUrl, File(executionDir, "skulpt.min.js"))
            _downloadProgress.value = 0.6f

            // Download skulpt-stdlib.js
            val stdlibUrl = "https://cdn.jsdelivr.net/npm/skulpt@1.2.0/dist/skulpt-stdlib.js"
            downloadFile(stdlibUrl, File(executionDir, "skulpt-stdlib.js"))
            _downloadProgress.value = 1.0f

            _isPythonInstalled.value = true
            Result.success(Unit)
        } catch (e: Exception) {
            e.printStackTrace()
            _downloadError.value = e.message ?: "Unknown error"
            Result.failure(e)
        } finally {
            _isDownloading.value = false
        }
    }

    private fun downloadFile(url: String, dest: File) {
        val request = Request.Builder().url(url).build()
        val response = okHttpClient.newCall(request).execute()
        if (!response.isSuccessful) throw Exception("Failed to download $url")
        
        response.body?.byteStream()?.use { input ->
            dest.outputStream().use { output ->
                input.copyTo(output)
            }
        } ?: throw Exception("Empty body for $url")
    }

    fun getRunnerFileUrl(): String {
        return "file://${File(executionDir, "runner.html").absolutePath}"
    }

    companion object {
        private const val RUNNER_HTML = """<!DOCTYPE html>
<html>
<head>
    <meta charset="utf-8">
    <script src="skulpt.min.js"></script>
    <script src="skulpt-stdlib.js"></script>
    <script type="text/javascript">
        var outputBuffer = "";
        function printLine(text) { outputBuffer += text; }

        function executePython(code) {
            outputBuffer = "";
            try {
                Sk.configure({
                    output: printLine,
                    read: function(x) {
                        if (Sk.builtinFiles === undefined || Sk.builtinFiles["files"][x] === undefined) {
                            throw "File not found: '" + x + "'";
                        }
                        return Sk.builtinFiles["files"][x];
                    }
                });

                var myPromise = Sk.misceval.asyncToPromise(function() {
                    return Sk.importMainWithBody("<stdin>", false, code, true);
                });

                myPromise.then(function(mod) {
                    if (window.AndroidRunner) window.AndroidRunner.onSuccess(outputBuffer);
                }, function(err) {
                    if (window.AndroidRunner) window.AndroidRunner.onError(err.toString());
                });
            } catch(e) {
                if (window.AndroidRunner) window.AndroidRunner.onError(e.toString());
            }
        }

        function executeJS(code) {
            outputBuffer = "";
            var oldLog = console.log;
            console.log = function() {
                var args = Array.from(arguments);
                var str = args.map(function(arg) {
                    return typeof arg === 'object' ? JSON.stringify(arg) : String(arg);
                }).join(' ');
                outputBuffer += str + "\n";
            };

            try {
                var fn = new Function(code);
                fn();
                if (window.AndroidRunner) window.AndroidRunner.onSuccess(outputBuffer);
            } catch (err) {
                if (window.AndroidRunner) window.AndroidRunner.onError(err.toString());
            } finally {
                console.log = oldLog;
            }
        }
    </script>
</head>
<body></body>
</html>"""
    }
}
