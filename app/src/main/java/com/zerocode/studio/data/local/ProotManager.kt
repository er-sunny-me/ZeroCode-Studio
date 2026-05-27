package com.zerocode.studio.data.local

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProotManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    // Using a minimal alpine/ubuntu rootfs tarball
    private val rootfsUrl = "https://cdimage.ubuntu.com/ubuntu-base/releases/22.04/release/ubuntu-base-22.04.3-base-arm64.tar.gz"

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _statusMessage = MutableStateFlow("Initializing PRoot...")
    val statusMessage: StateFlow<String> = _statusMessage.asStateFlow()

    val prootDir = File(context.filesDir, "proot_env")
    val rootfsDir = File(prootDir, "ubuntu")
    val prootBinary = File(context.applicationInfo.nativeLibraryDir, "libproot.so")

    suspend fun initialize() = withContext(Dispatchers.IO) {
        if (!prootDir.exists()) prootDir.mkdirs()

        if (!prootBinary.exists()) {
            _statusMessage.value = "Error: libproot.so not found in native libs!"
            return@withContext
        }

        if (!rootfsDir.exists() || rootfsDir.list()?.isEmpty() == true) {
            _statusMessage.value = "Downloading Ubuntu rootfs (~30MB)..."
            val rootfsTarball = File(prootDir, "ubuntu-base.tar.gz")
            if (!rootfsTarball.exists()) {
                downloadFile(rootfsUrl, rootfsTarball)
            }

            _statusMessage.value = "Extracting Ubuntu..."
            rootfsDir.mkdirs()
            // Use Android's built-in tar to extract
            val process = ProcessBuilder(
                "tar", "-xzf", rootfsTarball.absolutePath, "-C", rootfsDir.absolutePath
            ).redirectErrorStream(true).start()
            process.waitFor()

            // Setup basic resolv.conf for internet access
            val resolvConf = File(rootfsDir, "etc/resolv.conf")
            resolvConf.parentFile.mkdirs()
            resolvConf.writeText("nameserver 8.8.8.8\nnameserver 1.1.1.1\n")
            
            // Cleanup
            rootfsTarball.delete()
        }

        _statusMessage.value = "PRoot Ready"
        _isReady.value = true
    }

    private suspend fun downloadFile(urlStr: String, dest: File) = withContext(Dispatchers.IO) {
        val url = URL(urlStr)
        val connection = url.openConnection()
        connection.connect()
        connection.getInputStream().use { input ->
            FileOutputStream(dest).use { output ->
                input.copyTo(output)
            }
        }
    }
}
