package com.abhii.instaarchive.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

fun formatByteSize(bytes: Long): String = when {
    bytes < 1024L -> "$bytes B"
    bytes < 1024L * 1024L -> String.format(Locale.US, "%.1f KB", bytes / 1024.0)
    else -> String.format(Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0))
}

fun formatByteSize(bytes: Int): String = formatByteSize(bytes.toLong())

fun formatCount(n: Int): String = String.format(Locale.US, "%,d", n)

object FileUtils {
    private val BLOCKED_EXTS = listOf(
        ".zip", ".rar", ".7z", ".png", ".jpg", ".jpeg", ".webp",
        ".gif", ".pdf", ".mp4", ".mp3", ".apk"
    )

    fun isJsonFile(fileName: String, mimeType: String?): Boolean {
        val lowerName = fileName.lowercase(Locale.ROOT)
        val mime = mimeType?.lowercase(Locale.ROOT).orEmpty()
        if (BLOCKED_EXTS.any { lowerName.endsWith(it) }) return false
        if (
            mime.startsWith("video/") ||
            mime.startsWith("image/") ||
            mime.startsWith("audio/") ||
            mime == "application/zip" ||
            mime == "application/x-zip-compressed" ||
            mime == "application/pdf"
        ) return false
        if (mime.contains("json") || lowerName.endsWith(".json")) return true
        return !lowerName.contains('.') ||
            mime.isEmpty() ||
            mime == "text/plain" ||
            mime == "application/octet-stream"
    }

    fun isIdNameMappingFileName(fileName: String): Boolean {
        val base = fileName.trim().lowercase(Locale.ROOT)
            .replace(Regex("\\.(json|txt|igprime)$", RegexOption.IGNORE_CASE), "")
        return Regex("^id_name_mapping([_\\s(-].*)?$").matches(base)
    }

    fun isIBackupFileName(fileName: String): Boolean =
        fileName.lowercase(Locale.ROOT).endsWith(".ibackup")

    fun isValidJson(content: String): Boolean {
        val clean = content.removePrefix("\uFEFF").trim()
        if (clean.isEmpty()) return false
        return try {
            when {
                clean.startsWith('{') -> {
                    JSONObject(clean)
                    true
                }
                clean.startsWith('[') -> {
                    JSONArray(clean)
                    true
                }
                clean.startsWith('"') && clean.endsWith('"') -> true
                clean == "true" || clean == "false" || clean == "null" -> true
                clean.toDoubleOrNull()?.isFinite() == true -> true
                else -> false
            }
        } catch (_: Exception) {
            false
        }
    }

    fun getDisplayName(context: Context, uri: Uri): String {
        return try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) cursor.getString(idx) else null
                    } else null
                } ?: uri.lastPathSegment?.substringAfterLast('/') ?: "file"
        } catch (_: Exception) {
            uri.lastPathSegment?.substringAfterLast('/') ?: "file"
        }
    }

    suspend fun readUriText(context: Context, uri: Uri): String = withContext(Dispatchers.IO) {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            stream.bufferedReader(Charsets.UTF_8).readText()
        } ?: throw IllegalStateException("Failed to read file")
    }

    suspend fun readUriBytes(context: Context, uri: Uri): ByteArray = withContext(Dispatchers.IO) {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            stream.readBytes()
        } ?: throw IllegalStateException("Failed to read file")
    }

    suspend fun writeUriText(context: Context, uri: Uri, content: String) =
        withContext(Dispatchers.IO) {
            context.contentResolver.openOutputStream(uri, "wt")?.use { out ->
                out.write(content.toByteArray(Charsets.UTF_8))
                out.flush()
            } ?: throw IllegalStateException("Failed to save file")
        }

    suspend fun writeUriBytes(context: Context, uri: Uri, bytes: ByteArray) =
        withContext(Dispatchers.IO) {
            context.contentResolver.openOutputStream(uri, "wt")?.use { out ->
                out.write(bytes)
                out.flush()
            } ?: throw IllegalStateException("Failed to save file")
        }

    fun copyToClipboard(context: Context, text: String): Boolean {
        return try {
            val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            manager.setPrimaryClip(ClipData.newPlainText("Insta Archive", text))
            true
        } catch (_: Exception) {
            false
        }
    }

    fun readClipboardText(context: Context): String? {
        return try {
            val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = manager.primaryClip ?: return null
            if (clip.itemCount <= 0) return null
            clip.getItemAt(0).coerceToText(context)?.toString()
        } catch (_: Exception) {
            null
        }
    }

    fun openExternalUrl(context: Context, url: String): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }
}
