package com.abhii.instaarchive.util

import android.content.Context
import android.util.Base64
import com.abhii.instaarchive.data.FileKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.security.SecureRandom
import java.util.zip.Deflater
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

data class PackedZipResult(
    val bytes: ByteArray,
    val comment: String,
    val entries: List<String>
)

data class UnpackedEntryItem(
    val entryName: String,
    val outputName: String,
    val fileKind: FileKind,
    val content: String,
    val sizeBytes: Int,
    val encrypted: Boolean
)

data class UnpackedZipResult(
    val rawComment: String,
    val decryptedComment: String?,
    val commentVerified: Boolean,
    val entries: List<UnpackedEntryItem>
)

/**
 * Byte-compatible InstaPrime AES-256-CBC ZIP codec matching src/utils/instaPrimeCodec.ts.
 */
object InstaPrimeCodec {
    private val AES_KEY_BYTES = ByteArray(32) { it.toByte() } // 0x00..0x1F
    private val SECRET_KEY = SecretKeySpec(AES_KEY_BYTES, "AES")
    private val SECURE_RANDOM = SecureRandom()

    const val COMMENT_PLAIN = "Created By Ravi Varma"
    val ENTRY_NAMES = listOf("mc_overrides.igprime", "id_name_mapping.igprime")

    private fun bytesToBase64Wrapped(bytes: ByteArray): String {
        val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
        if (b64.isEmpty()) return ""
        val sb = StringBuilder(b64.length + b64.length / 76 + 2)
        var i = 0
        while (i < b64.length) {
            val end = minOf(i + 76, b64.length)
            sb.append(b64, i, end).append('\n')
            i = end
        }
        return sb.toString()
    }

    private fun base64ToBytes(text: String): ByteArray {
        val cleaned = text.replace(Regex("\\s+"), "")
        return Base64.decode(cleaned, Base64.DEFAULT)
    }

    fun encryptPayload(data: ByteArray, customIv: ByteArray? = null): String {
        val iv = if (customIv != null) customIv.copyOf(16) else ByteArray(16).also { SECURE_RANDOM.nextBytes(it) }
        val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
        cipher.init(Cipher.ENCRYPT_MODE, SECRET_KEY, IvParameterSpec(iv))
        val encrypted = cipher.doFinal(data)
        val blob = ByteArray(16 + encrypted.size)
        System.arraycopy(iv, 0, blob, 0, 16)
        System.arraycopy(encrypted, 0, blob, 16, encrypted.size)
        return bytesToBase64Wrapped(blob)
    }

    fun decryptPayload(base64Text: String): ByteArray {
        val blob = base64ToBytes(base64Text)
        if (blob.size < 32) {
            throw IllegalArgumentException("Encrypted payload is too short or corrupted.")
        }
        val iv = blob.copyOfRange(0, 16)
        val ciphertext = blob.copyOfRange(16, blob.size)
        val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
        cipher.init(Cipher.DECRYPT_MODE, SECRET_KEY, IvParameterSpec(iv))
        return cipher.doFinal(ciphertext)
    }

    suspend fun packZip(
        mcOverridesContent: String,
        idNameMappingContent: String
    ): PackedZipResult = withContext(Dispatchers.Default) {
        val encryptedComment = encryptPayload(COMMENT_PLAIN.toByteArray(Charsets.UTF_8))
        val zipComment = "File Hash: $encryptedComment"
        val mcEncrypted = encryptPayload(mcOverridesContent.toByteArray(Charsets.UTF_8))
        val mappingEncrypted = encryptPayload(idNameMappingContent.toByteArray(Charsets.UTF_8))

        val baos = ByteArrayOutputStream()
        ZipOutputStream(baos).use { zos ->
            zos.setLevel(Deflater.DEFAULT_COMPRESSION)
            zos.setComment(zipComment)

            zos.putNextEntry(ZipEntry(ENTRY_NAMES[0]))
            zos.write(mcEncrypted.toByteArray(Charsets.UTF_8))
            zos.closeEntry()

            zos.putNextEntry(ZipEntry(ENTRY_NAMES[1]))
            zos.write(mappingEncrypted.toByteArray(Charsets.UTF_8))
            zos.closeEntry()
        }

        PackedZipResult(
            bytes = baos.toByteArray(),
            comment = zipComment,
            entries = ENTRY_NAMES
        )
    }

    private fun inferOutputMeta(entryName: String): Pair<String, FileKind> {
        val baseName = entryName.substringAfterLast('/')
        val lower = baseName.lowercase()
        return when {
            lower.contains("mc_overrides") -> "mc_overrides.json" to FileKind.BACKUP_JSON
            lower.contains("id_name_mapping") -> "id_name_mapping.json" to FileKind.ID_MAPPING
            lower.endsWith(".igprime") -> "${baseName.dropLast(".igprime".length)}.json" to FileKind.BACKUP_JSON
            else -> baseName to FileKind.BACKUP_JSON
        }
    }

    suspend fun unpackZip(context: Context, zipBytes: ByteArray): UnpackedZipResult =
        withContext(Dispatchers.IO) {
            val tmpFile = File.createTempFile("instaprime_", ".zip", context.cacheDir)
            try {
                tmpFile.writeBytes(zipBytes)
                ZipFile(tmpFile).use { zipFile ->
                    val rawComment = zipFile.comment.orEmpty()
                    var decryptedComment: String? = null
                    var commentVerified = false
                    if (rawComment.isNotBlank()) {
                        try {
                            val stripped = if (rawComment.startsWith("File Hash: ")) {
                                rawComment.removePrefix("File Hash: ")
                            } else {
                                rawComment
                            }
                            decryptedComment = String(decryptPayload(stripped), Charsets.UTF_8)
                            commentVerified = decryptedComment == COMMENT_PLAIN
                        } catch (_: Exception) {
                            decryptedComment = null
                            commentVerified = false
                        }
                    }

                    val entries = mutableListOf<UnpackedEntryItem>()
                    val enumEntries = zipFile.entries()
                    while (enumEntries.hasMoreElements()) {
                        val zipEntry = enumEntries.nextElement()
                        if (zipEntry.isDirectory) continue
                        val rawText = zipFile.getInputStream(zipEntry).use {
                            it.bufferedReader(Charsets.UTF_8).readText()
                        }
                        val (outputName, fileKind) = inferOutputMeta(zipEntry.name)
                        var decoded = rawText
                        var encrypted = false
                        try {
                            val plainBytes = decryptPayload(rawText)
                            decoded = String(plainBytes, Charsets.UTF_8)
                            encrypted = true
                        } catch (_: Exception) {
                            encrypted = false
                        }
                        entries.add(
                            UnpackedEntryItem(
                                entryName = zipEntry.name,
                                outputName = outputName,
                                fileKind = fileKind,
                                content = decoded,
                                sizeBytes = decoded.toByteArray(Charsets.UTF_8).size,
                                encrypted = encrypted
                            )
                        )
                    }

                    if (entries.isEmpty()) {
                        throw IllegalArgumentException("No files found inside the selected ZIP archive.")
                    }

                    UnpackedZipResult(
                        rawComment = rawComment,
                        decryptedComment = decryptedComment,
                        commentVerified = commentVerified,
                        entries = entries
                    )
                }
            } finally {
                if (tmpFile.exists()) tmpFile.delete()
            }
        }
}
