package com.zerocode.studio.data.local

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.Base64
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class LocalExecutionService @Inject constructor(
    @ApplicationContext private val context: Context,
    private val languageManager: LanguageManager
) {
    private var webView: WebView? = null
    private var isReady = false

    private var pendingCode: String? = null
    private var pendingLanguage: String? = null
    private var pendingCallback: ((Result<String>) -> Unit)? = null

    init {
        // WebView must be instantiated on the main thread
        Handler(Looper.getMainLooper()).post {
            webView = WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.cacheMode = WebSettings.LOAD_NO_CACHE
                settings.allowFileAccess = true
                settings.allowFileAccessFromFileURLs = true
                settings.allowUniversalAccessFromFileURLs = true
                addJavascriptInterface(AndroidRunnerBridge(), "AndroidRunner")
                
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        isReady = true
                        executePendingIfReady()
                    }
                }
                
                loadUrl(languageManager.getRunnerFileUrl())
            }
        }
    }

    suspend fun executeCode(language: String, code: String): Result<String> {
        return suspendCancellableCoroutine { continuation ->
            val callback: (Result<String>) -> Unit = { result ->
                if (continuation.isActive) {
                    continuation.resume(result)
                }
            }

            Handler(Looper.getMainLooper()).post {
                if (isReady && pendingCallback == null) {
                    runInWebView(language, code, callback)
                } else {
                    pendingCode = code
                    pendingLanguage = language
                    pendingCallback = callback
                    // Wait for page to finish loading or previous execution to finish
                }
            }
        }
    }

    private fun executePendingIfReady() {
        if (isReady && pendingCallback != null && pendingCode != null && pendingLanguage != null) {
            val code = pendingCode!!
            val lang = pendingLanguage!!
            val cb = pendingCallback!!
            
            pendingCode = null
            pendingLanguage = null
            pendingCallback = null
            
            runInWebView(lang, code, cb)
        }
    }

    private fun runInWebView(language: String, code: String, callback: (Result<String>) -> Unit) {
        val encodedCode = Base64.getEncoder().encodeToString(code.toByteArray())
        
        // Pass the callback to the bridge
        (webView?.context as? Context)?.let {
            val bridge = webView?.let { wv -> 
                // We set a temporary callback reference 
                // Note: since this is a singleton, we assume only one execution at a time.
                currentCallback = callback
            }
        }
        
        val jsCall = when (language.lowercase()) {
            "python", "py" -> "executePython(atob('$encodedCode'));"
            "javascript", "js", "ts", "typescript" -> "executeJS(atob('$encodedCode'));"
            else -> {
                callback(Result.failure(Exception("Unsupported offline language: $language")))
                return
            }
        }
        
        webView?.evaluateJavascript(jsCall, null)
    }

    // Static callback reference for the bridge
    companion object {
        var currentCallback: ((Result<String>) -> Unit)? = null
    }

    private inner class AndroidRunnerBridge {
        @JavascriptInterface
        fun onSuccess(output: String) {
            val finalOutput = output.ifEmpty { "Execution completed with no output." }
            currentCallback?.invoke(Result.success(finalOutput))
            currentCallback = null
            
            // Execute next in queue if any
            Handler(Looper.getMainLooper()).post {
                executePendingIfReady()
            }
        }

        @JavascriptInterface
        fun onError(error: String) {
            currentCallback?.invoke(Result.failure(Exception(error)))
            currentCallback = null
            
            Handler(Looper.getMainLooper()).post {
                executePendingIfReady()
            }
        }
    }
}
