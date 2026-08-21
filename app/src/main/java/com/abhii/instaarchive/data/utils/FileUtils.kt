package com.abhii.instaarchive.data.utils

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter

object FileUtils {

    val JSON_MIME_TYPES = arrayOf("application/json", "text/json", "application/*+json")

    fun getFileName(context: Context, uri: Uri): String {
        var result: String? = null
        if (uri.scheme == "content") {
            try {
                val cursor = context.contentResolver.query(uri, null, null, null, null)
                cursor?.use {
                    if (it.moveToFirst()) {
                        val index = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (index >= 0) {
                            result = it.getString(index)
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        if (result == null) {
            result = uri.lastPathSegment?.substringAfterLast('/')
        }
        return result ?: "unnamed_file.json"
    }

    fun isJsonFile(context: Context, uri: Uri, fileName: String): Boolean {
        // If file extension is explicitly non-json (e.g. .mp4, .jpg, .png, .zip, .txt, .pdf), reject
        val lowerName = fileName.lowercase()
        if (lowerName.contains('.')) {
            val extension = lowerName.substringAfterLast('.', "")
            if (extension.isNotEmpty() && extension != "json") {
                return false
            }
        }

        // Check MIME type if available from ContentResolver
        try {
            val mimeType = context.contentResolver.getType(uri)?.lowercase()
            if (mimeType != null) {
                if (mimeType.startsWith("video/") ||
                    mimeType.startsWith("image/") ||
                    mimeType.startsWith("audio/") ||
                    mimeType == "application/zip" ||
                    mimeType == "application/pdf"
                ) {
                    return false
                }
                if (mimeType.contains("json")) {
                    return true
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return lowerName.endsWith(".json")
    }

    fun isValidJson(content: String): Boolean {
        if (content.isBlank()) return false
        return try {
            val element = JsonParser.parseString(content)
            element.isJsonObject || element.isJsonArray
        } catch (e: Exception) {
            false
        }
    }

    suspend fun readText(context: Context, uri: Uri): String = withContext(Dispatchers.IO) {
        try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BufferedReader(InputStreamReader(stream)).use { reader ->
                    reader.readText()
                }
            } ?: ""
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }

    suspend fun writeText(context: Context, uri: Uri, content: String): Boolean = withContext(Dispatchers.IO) {
        try {
            context.contentResolver.openOutputStream(uri, "wt")?.use { stream ->
                OutputStreamWriter(stream).use { writer ->
                    writer.write(content)
                    writer.flush()
                }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(label, text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
    }
}

