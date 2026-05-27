package com.zerocode.studio.data.local

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProotExecutionService @Inject constructor(
    @ApplicationContext private val context: Context,
    private val prootManager: ProotManager
) {
    suspend fun executeCommand(command: String, workspaceDir: File): Result<Pair<String, Int>> = withContext(Dispatchers.IO) {
        if (!prootManager.isReady.value) {
            return@withContext Result.failure(Exception("PRoot Environment is not ready yet. Please wait..."))
        }

        try {
            val prootBinary = prootManager.prootBinary.absolutePath
            val rootfsDir = prootManager.rootfsDir.absolutePath
            
            val tmpDir = File(prootManager.prootDir, "tmp")
            if (!tmpDir.exists()) tmpDir.mkdirs()

            // Setup proot command
            // -r: specify rootfs
            // -0: simulate root privileges
            // -b: bind mount standard dirs
            // -w: set working directory
            val pb = if (command == "debug") {
                ProcessBuilder(prootBinary, "--help")
            } else {
                ProcessBuilder(
                    prootBinary,
                    "-v", "1",
                    "--rootfs=$rootfsDir",
                    "-0",
                    "-b", "/dev",
                    "-b", "/sys",
                    "-b", "/proc",
                    "-b", "${workspaceDir.absolutePath}:/workspace",
                    "-w", "/workspace",
                    "/bin/bash", "-c", "echo '[Local Execution Started]'; $command"
                )
            }
            pb.environment()["PROOT_NO_SECCOMP"] = "1"
            pb.environment()["PROOT_TMP_DIR"] = tmpDir.absolutePath
            pb.environment()["TMPDIR"] = tmpDir.absolutePath
            pb.environment()["PATH"] = "/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin"
            pb.environment()["HOME"] = "/root"
            pb.environment()["LANG"] = "en_US.UTF-8"
            
            pb.redirectErrorStream(true) // merge stderr and stdout
            val process = pb.start()

            val reader = BufferedReader(InputStreamReader(process.inputStream))
            val output = StringBuilder()
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                output.append(line).append("\n")
            }
            
            val exitCode = process.waitFor()
            Result.success(Pair(output.toString(), exitCode))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
