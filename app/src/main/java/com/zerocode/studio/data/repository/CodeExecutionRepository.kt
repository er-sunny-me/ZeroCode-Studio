package com.zerocode.studio.data.repository

import com.zerocode.studio.data.api.PistonApiService
import com.zerocode.studio.data.model.PistonExecuteRequest
import com.zerocode.studio.data.model.PistonFile
import com.zerocode.studio.data.model.PistonRunResult
import com.zerocode.studio.data.local.LanguageManager
import com.zerocode.studio.data.local.LocalExecutionService
import com.zerocode.studio.data.local.ProotExecutionService
import com.zerocode.studio.data.local.ProotManager
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CodeExecutionRepository @Inject constructor(
    private val pistonApiService: PistonApiService,
    private val localExecutionService: LocalExecutionService,
    private val languageManager: LanguageManager,
    private val prootManager: ProotManager,
    private val prootExecutionService: ProotExecutionService
) {
    // Map file extensions to Piston language runtime
    private val languageMap = mapOf(
        "py" to Pair("python", "3.10.0"),
        "js" to Pair("node", "18.15.0"), // changed javascript to node for local exec
        "ts" to Pair("ts-node", "5.0.3"),
        "java" to Pair("java", "15.0.2"),
        "cpp" to Pair("g++", "10.2.0"),
        "c" to Pair("gcc", "10.2.0"),
        "go" to Pair("go", "1.16.2"),
        "rs" to Pair("rustc", "1.68.2"),
        "sh" to Pair("bash", "5.2.0")
    )

    fun getLanguageForExtension(extension: String): Pair<String, String>? {
        return languageMap[extension.lowercase()]
    }

    fun isExecutable(fileName: String): Boolean {
        val extension = fileName.substringAfterLast('.', "")
        return languageMap.containsKey(extension)
    }

    suspend fun executeCode(fileName: String, code: String, workspaceDir: File? = null): Result<PistonRunResult> {
        return try {
            val extension = fileName.substringAfterLast('.', "")
            val (language, version) = getLanguageForExtension(extension) 
                ?: return Result.failure(Exception("Unsupported language for extension: $extension"))

            // If PRoot is ready, execute locally in Ubuntu
            if (prootManager.isReady.value) {
                val isTerminalCommand = fileName == "cmd.sh"
                
                if (isTerminalCommand) {
                    val result = prootExecutionService.executeCommand(code, workspaceDir ?: prootManager.prootDir)
                    return result.fold(
                        onSuccess = { (out, exitCode) -> Result.success(PistonRunResult(stdout = out, stderr = "", output = out, code = exitCode, signal = null)) },
                        onFailure = { err -> Result.failure(err) }
                    )
                }

                val command = when(language) {
                    "python" -> "python3 $fileName"
                    "node" -> "node $fileName"
                    "ts-node" -> "ts-node $fileName"
                    "bash" -> "bash $fileName"
                    "java" -> "java $fileName"
                    "g++", "gcc" -> "$language $fileName -o a.out && ./a.out"
                    "go" -> "go run $fileName"
                    "rustc" -> "rustc $fileName && ./${fileName.substringBeforeLast('.')}"
                    else -> "$language $fileName"
                }
                
                val executeDir = workspaceDir ?: prootManager.rootfsDir
                if (workspaceDir == null) {
                    val tempFile = File(executeDir, fileName)
                    tempFile.writeText(code)
                }
                
                val result = prootExecutionService.executeCommand(command, executeDir)
                
                if (workspaceDir == null) {
                    File(executeDir, fileName).delete()
                }

                return result.fold(
                    onSuccess = { (out, exitCode) -> Result.success(PistonRunResult(stdout = out, stderr = "", output = out, code = exitCode, signal = null)) },
                    onFailure = { err -> Result.failure(err) }
                )
            }

            // Fallback to offline webview execution
            if (language in listOf("node", "ts-node") || (language == "python" && languageManager.isPythonInstalled.value)) {
                val localResult = localExecutionService.executeCode(if(language=="node") "javascript" else language, code)
                return localResult.fold(
                    onSuccess = { output -> 
                        Result.success(PistonRunResult(
                            stdout = output,
                            stderr = "",
                            output = output,
                            code = 0,
                            signal = null
                        ))
                    },
                    onFailure = { error ->
                        Result.failure(error)
                    }
                )
            }

            // Fallback to Piston API
            val request = PistonExecuteRequest(
                language = if (language == "node") "javascript" else language,
                version = version,
                files = listOf(
                    PistonFile(
                        name = fileName,
                        content = code
                    )
                )
            )

            val response = pistonApiService.executeCode(request)

            if (response.isSuccessful) {
                val runResult = response.body()?.run
                if (runResult != null) {
                    Result.success(runResult)
                } else {
                    Result.failure(Exception("Failed to parse run result."))
                }
            } else {
                val errorBody = response.errorBody()?.string() ?: "Unknown error"
                Result.failure(Exception("Execution API Error: $errorBody"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
