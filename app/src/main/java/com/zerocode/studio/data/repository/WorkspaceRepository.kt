package com.zerocode.studio.data.repository

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.webkit.MimeTypeMap
import androidx.documentfile.provider.DocumentFile
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkspaceRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs = context.getSharedPreferences("workspace_prefs", Context.MODE_PRIVATE)

    fun getWorkspaceUri(): Uri? {
        val uriStr = prefs.getString("workspace_uri", null) ?: return null
        return Uri.parse(uriStr)
    }

    fun setWorkspaceUri(uri: Uri) {
        prefs.edit().putString("workspace_uri", uri.toString()).apply()
        // Take persistable permission so we don't lose access
        try {
            val takeFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            context.contentResolver.takePersistableUriPermission(uri, takeFlags)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getWorkspaceDir(): DocumentFile? {
        val uri = getWorkspaceUri() ?: return null
        return DocumentFile.fromTreeUri(context, uri)
    }

    fun listFiles(): List<DocumentFile> {
        val dir = getWorkspaceDir() ?: return emptyList()
        return dir.listFiles().toList()
            .sortedBy { it.name }
            .sortedBy { !it.isDirectory } // Directories first
    }

    fun readFile(file: DocumentFile): Result<String> {
        return try {
            val inputStream = context.contentResolver.openInputStream(file.uri)
            if (inputStream != null) {
                val content = InputStreamReader(inputStream).readText()
                inputStream.close()
                Result.success(content)
            } else {
                Result.failure(Exception("Could not open file input stream"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun writeFile(file: DocumentFile, content: String): Result<Unit> {
        return try {
            val outputStream = context.contentResolver.openOutputStream(file.uri, "wt")
            if (outputStream != null) {
                val writer = OutputStreamWriter(outputStream)
                writer.write(content)
                writer.close()
                Result.success(Unit)
            } else {
                Result.failure(Exception("Could not open file output stream"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun getMimeType(fileName: String): String {
        val extension = fileName.substringAfterLast('.', "")
        if (extension.isEmpty()) return "application/octet-stream"
        
        // Use Android's MimeTypeMap
        val mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension.lowercase())
        if (mime != null) return mime
        
        // Fallbacks for common code files
        return when (extension.lowercase()) {
            "py" -> "text/x-python"
            "js" -> "application/javascript"
            "ts", "tsx" -> "application/typescript"
            "kt" -> "text/x-kotlin"
            "java" -> "text/x-java-source"
            "json" -> "application/json"
            "md" -> "text/markdown"
            else -> "application/octet-stream"
        }
    }

    fun createFile(fileName: String, content: String = ""): Result<DocumentFile> {
        val dir = getWorkspaceDir() ?: return Result.failure(Exception("Workspace not selected"))
        return try {
            // Check if exists first
            var file = dir.findFile(fileName)
            if (file == null) {
                val mimeType = getMimeType(fileName)
                file = dir.createFile(mimeType, fileName)
            }
            if (file != null) {
                writeFile(file, content)
                Result.success(file)
            } else {
                Result.failure(Exception("Failed to create file"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun writeFileByName(fileName: String, content: String): Result<Unit> {
        val dir = getWorkspaceDir() ?: return Result.failure(Exception("Workspace not selected"))
        val file = dir.findFile(fileName)
        return if (file != null) {
            writeFile(file, content)
        } else {
            createFile(fileName, content).map { Unit }
        }
    }

    fun deleteFile(file: DocumentFile): Result<Unit> {
        return try {
            if (file.delete()) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to delete file"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun renameFile(file: DocumentFile, newName: String): Result<DocumentFile> {
        return try {
            if (file.renameTo(newName)) {
                Result.success(file)
            } else {
                Result.failure(Exception("Failed to rename file"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun clearWorkspace() {
        prefs.edit().remove("workspace_uri").apply()
    }
}
