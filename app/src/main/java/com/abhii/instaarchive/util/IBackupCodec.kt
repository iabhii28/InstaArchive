package com.abhii.instaarchive.util

import org.json.JSONArray
import org.json.JSONObject
import org.w3c.dom.Element
import org.w3c.dom.Node
import org.xml.sax.InputSource
import java.io.StringReader
import java.text.Normalizer
import java.time.LocalDate
import javax.xml.parsers.DocumentBuilderFactory

enum class IBackupExportFormat {
    WRAPPED_JSON,
    RAW_JSON,
    PLIST_XML
}

data class IBackupMetadata(
    val name: String,
    val author: String,
    val version: String,
    val changelog: String? = null
)

data class IBackupManifestInfo(
    val name: String,
    val author: String,
    val version: String,
    val changelog: String?
)

sealed interface IBackupToJsonResult {
    data class Success(
        val outputJson: String,
        val detectedFormat: String,
        val flagCount: Int,
        val sizeBytes: Int
    ) : IBackupToJsonResult

    data class Error(val error: String) : IBackupToJsonResult
}

sealed interface JsonBackupInspectionResult {
    data class Success(
        val cleanBackup: JSONObject,
        val cleanJson: String,
        val flagCount: Int,
        val subFlagCount: Int,
        val sizeBytes: Int,
        val existingInfo: IBackupMetadata?
    ) : JsonBackupInspectionResult

    data class Error(val error: String) : JsonBackupInspectionResult
}

sealed interface JsonToIBackupResult {
    data class Success(
        val output: String,
        val fileName: String,
        val format: IBackupExportFormat,
        val flagCount: Int,
        val subFlagCount: Int,
        val sizeBytes: Int,
        val info: IBackupManifestInfo?
    ) : JsonToIBackupResult

    data class Error(val error: String) : JsonToIBackupResult
}

/**
 * Instafel manifest v1 .ibackup + XML Plist codec matching src/utils/iBackupCodec.ts.
 */
object IBackupCodec {
    private fun copyObjectWithoutMetadata(obj: JSONObject): JSONObject {
        val clean = JSONObject()
        val it = obj.keys()
        while (it.hasNext()) {
            val k = it.next()
            if (k == "manifest_version" || k == "info" || k == "_flag_sync_info") continue
            clean.put(k, obj.opt(k))
        }
        val nestedBackup = clean.opt("backup")
        if (nestedBackup is JSONObject) {
            val inner = JSONObject()
            val it2 = nestedBackup.keys()
            while (it2.hasNext()) {
                val k = it2.next()
                if (k == "manifest_version" || k == "info" || k == "_flag_sync_info") continue
                inner.put(k, nestedBackup.opt(k))
            }
            return inner
        }
        return clean
    }

    private fun childElements(el: Element): List<Element> {
        val list = mutableListOf<Element>()
        val nodes = el.childNodes
        for (i in 0 until nodes.length) {
            val n = nodes.item(i)
            if (n.nodeType == Node.ELEMENT_NODE && n is Element) list.add(n)
        }
        return list
    }

    private fun parsePlistNode(node: Element): Any? {
        return when (node.tagName.lowercase()) {
            "dict" -> {
                val result = JSONObject()
                var pendingKey: String? = null
                for (child in childElements(node)) {
                    if (child.tagName.lowercase() == "key") {
                        pendingKey = child.textContent ?: ""
                    } else if (pendingKey != null) {
                        val value = parsePlistNode(child)
                        result.put(pendingKey, value ?: JSONObject.NULL)
                        pendingKey = null
                    }
                }
                result
            }
            "array" -> {
                val arr = JSONArray()
                for (child in childElements(node)) {
                    arr.put(parsePlistNode(child) ?: JSONObject.NULL)
                }
                arr
            }
            "string", "date", "data" -> node.textContent ?: ""
            "integer" -> (node.textContent ?: "").trim().toLongOrNull() ?: 0L
            "real" -> (node.textContent ?: "").trim().toDoubleOrNull() ?: 0.0
            "true" -> true
            "false" -> false
            else -> null
        }
    }

    private fun parsePlistXmlToObject(xmlText: String): JSONObject {
        val factory = DocumentBuilderFactory.newInstance().apply {
            isNamespaceAware = false
            isExpandEntityReferences = false
            try { setFeature("http://apache.org/xml/features/disallow-doctype-decl", false) } catch (_: Exception) {}
            try { setFeature("http://xml.org/sax/features/external-general-entities", false) } catch (_: Exception) {}
            try { setFeature("http://xml.org/sax/features/external-parameter-entities", false) } catch (_: Exception) {}
            try { setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false) } catch (_: Exception) {}
        }
        val doc = factory.newDocumentBuilder().parse(InputSource(StringReader(xmlText)))
        val plistList = doc.getElementsByTagName("plist")
        if (plistList.length == 0) throw IllegalArgumentException("No <plist> element found.")
        val rootPlist = plistList.item(0) as? Element
            ?: throw IllegalArgumentException("Invalid <plist> element.")
        val rootDict = childElements(rootPlist).firstOrNull { it.tagName.lowercase() == "dict" }
            ?: throw IllegalArgumentException("No root <dict> found in plist.")
        return parsePlistNode(rootDict) as? JSONObject
            ?: throw IllegalArgumentException("Root plist value is not a dictionary.")
    }

    fun convertIBackupToJson(
        fileName: String,
        rawText: String,
        pretty: Boolean = false
    ): IBackupToJsonResult {
        val trimmed = rawText.removePrefix("\uFEFF").trimStart()
        if (trimmed.isEmpty()) {
            return IBackupToJsonResult.Error("Selected .ibackup file is empty.")
        }
        if (trimmed.startsWith("bplist")) {
            return IBackupToJsonResult.Error(
                "This file is a binary plist (bplist) and cannot be read directly."
            )
        }

        // 1. Try JSON directly
        try {
            val parsed = JSONObject(trimmed)
            val clean = copyObjectWithoutMetadata(parsed)
            val outputJson = if (pretty) clean.toString(2) else clean.toString()
            return IBackupToJsonResult.Success(
                outputJson = outputJson,
                detectedFormat = "JSON",
                flagCount = clean.length(),
                sizeBytes = outputJson.toByteArray(Charsets.UTF_8).size
            )
        } catch (_: Exception) {
            // Fall through to XML plist attempt
        }

        // 2. Try XML Plist
        if (trimmed.startsWith("<?xml") || trimmed.contains("<plist")) {
            return try {
                val parsed = parsePlistXmlToObject(trimmed)
                val clean = copyObjectWithoutMetadata(parsed)
                val outputJson = if (pretty) clean.toString(2) else clean.toString()
                IBackupToJsonResult.Success(
                    outputJson = outputJson,
                    detectedFormat = "Plist XML",
                    flagCount = clean.length(),
                    sizeBytes = outputJson.toByteArray(Charsets.UTF_8).size
                )
            } catch (e: Exception) {
                IBackupToJsonResult.Error(
                    "Could not interpret plist XML: ${e.message ?: "malformed XML"}"
                )
            }
        }

        return IBackupToJsonResult.Error(
            "Could not convert \"$fileName\". Make sure it is a valid .ibackup file."
        )
    }

    private fun escapeXml(str: String): String = str
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&apos;")

    private fun valueToPlistXml(value: Any?, indent: Int): String {
        val pad = "\t".repeat(indent)
        val childPad = "\t".repeat(indent + 1)
        return when (value) {
            null, JSONObject.NULL -> "$pad<string></string>"
            is Boolean -> "$pad${if (value) "<true/>" else "<false/>"}"
            is Int, is Long -> "$pad<integer>$value</integer>"
            is Number -> {
                val d = value.toDouble()
                if (!d.isFinite()) "$pad<real>0</real>"
                else if (d % 1.0 == 0.0) "$pad<integer>${d.toLong()}</integer>"
                else "$pad<real>$d</real>"
            }
            is String -> "$pad<string>${escapeXml(value)}</string>"
            is JSONArray -> {
                if (value.length() == 0) "$pad<array/>"
                else {
                    val items = (0 until value.length()).joinToString("\n") {
                        valueToPlistXml(value.opt(it), indent + 1)
                    }
                    "$pad<array>\n$items\n$pad</array>"
                }
            }
            is JSONObject -> {
                if (value.length() == 0) "$pad<dict/>"
                else {
                    val keys = value.keys().asSequence().toList()
                    val body = keys.joinToString("\n") { k ->
                        "$childPad<key>${escapeXml(k)}</key>\n${valueToPlistXml(value.opt(k), indent + 1)}"
                    }
                    "$pad<dict>\n$body\n$pad</dict>"
                }
            }
            else -> "$pad<string>${escapeXml(value.toString())}</string>"
        }
    }

    private fun serializeToPlistXml(obj: JSONObject): String {
        val header =
            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<!DOCTYPE plist PUBLIC \"-//Apple//DTD PLIST 1.0//EN\" \"http://www.apple.com/DTDs/PropertyList-1.0.dtd\">\n" +
                "<plist version=\"1.0\">\n"
        return "$header${valueToPlistXml(obj, 0)}\n</plist>\n"
    }

    private fun countSubFlags(obj: JSONObject): Int {
        var count = 0
        val it = obj.keys()
        while (it.hasNext()) {
            val v = obj.opt(it.next())
            count += when (v) {
                is JSONArray -> if (v.length() > 0) v.length() else 1
                is JSONObject -> if (v.length() > 0) v.length() else 1
                else -> 1
            }
        }
        return count
    }

    private fun normalizeFileSegment(
        value: String,
        fallback: String,
        allowDots: Boolean = false
    ): String {
        val pattern = if (allowDots) Regex("[^a-z0-9.\\s_-]") else Regex("[^a-z0-9\\s_-]")
        val normalized = Normalizer.normalize(value, Normalizer.Form.NFKD)
            .replace(Regex("[\\u0300-\\u036f]"), "")
            .lowercase()
            .replace(pattern, "")
            .replace(Regex("[\\s-]+"), "_")
            .replace(Regex("_+"), "_")
            .replace(Regex("\\.+"), ".")
            .replace(Regex("[\\\\/:*?\"<>|]"), "_")
            .trim('_', '.')
        return normalized.ifEmpty { fallback }
    }

    fun normalizeVersion(rawVersion: String): String {
        val trimmed = rawVersion.trim()
        if (trimmed.isEmpty()) return ""
        val withPrefix = if (trimmed[0].lowercaseChar() == 'v') {
            "v${trimmed.substring(1)}"
        } else {
            "v$trimmed"
        }
        return withPrefix.replace(Regex("\\s+"), "_")
    }

    fun createFileName(backupName: String, version: String): String {
        val safeName = normalizeFileSegment(backupName, "ifl_backup", allowDots = false)
        val safeVersion = normalizeFileSegment(
            normalizeVersion(version).ifEmpty { "v1" },
            "v1",
            allowDots = true
        )
        return "${safeName}_${safeVersion}.ibackup"
    }

    fun inspectJsonBackup(rawJson: String): JsonBackupInspectionResult {
        val cleanRaw = rawJson.removePrefix("\uFEFF").trim()
        if (cleanRaw.isEmpty()) {
            return JsonBackupInspectionResult.Error("Selected JSON file is empty.")
        }
        val root = try {
            JSONObject(cleanRaw)
        } catch (_: Exception) {
            return if (cleanRaw.startsWith("[")) {
                JsonBackupInspectionResult.Error("Expected a JSON object containing backup overrides.")
            } else {
                JsonBackupInspectionResult.Error("Invalid JSON syntax. Please check the file first.")
            }
        }

        val infoObj = root.optJSONObject("info")
        val existingInfo = if (infoObj != null) {
            IBackupMetadata(
                name = infoObj.optString("name").takeIf { it != "null" }.orEmpty(),
                author = infoObj.optString("author").takeIf { it != "null" }.orEmpty(),
                version = infoObj.optString("version").takeIf { it != "null" }.orEmpty(),
                changelog = infoObj.optString("changelog").takeIf { it.isNotBlank() && it != "null" }
            )
        } else null

        val cleanBackup = copyObjectWithoutMetadata(root)
        val flagCount = cleanBackup.length()
        if (flagCount == 0) {
            return JsonBackupInspectionResult.Error("The selected JSON file contains no backup flags.")
        }
        val subFlagCount = countSubFlags(cleanBackup)
        val cleanJson = cleanBackup.toString()

        return JsonBackupInspectionResult.Success(
            cleanBackup = cleanBackup,
            cleanJson = cleanJson,
            flagCount = flagCount,
            subFlagCount = subFlagCount,
            sizeBytes = cleanJson.toByteArray(Charsets.UTF_8).size,
            existingInfo = existingInfo
        )
    }

    fun generateChangelog(
        name: String,
        author: String,
        version: String,
        flagCount: Int,
        subFlagCount: Int,
        topCategories: List<Pair<String, Int>> = emptyList()
    ): String {
        val title = name.trim().ifEmpty { "Instafel Backup" }
        val ver = normalizeVersion(version).ifEmpty { "v1.0" }
        val authorTrim = author.trim()
        val dateStr = LocalDate.now().toString()
        val lines = mutableListOf<String>()
        lines.add("$title ($ver) — $dateStr")
        if (authorTrim.isNotEmpty()) lines.add("Author: $authorTrim")
        lines.add(
            "• Includes ${formatCount(flagCount)} flag${if (flagCount == 1) "" else "s"} and " +
                "${formatCount(subFlagCount)} sub-flag${if (subFlagCount == 1) "" else "s"}."
        )
        if (topCategories.isNotEmpty()) {
            val summary = topCategories.take(5).joinToString(", ") { "${it.first} (${it.second})" }
            lines.add("• Highlights: $summary.")
        }
        lines.add("• Packaged in Instafel .ibackup format (manifest v1).")
        return lines.joinToString("\n").take(2500)
    }

    fun convertJsonToIBackup(
        rawJson: String,
        format: IBackupExportFormat,
        metadata: IBackupMetadata? = null
    ): JsonToIBackupResult {
        val inspection = inspectJsonBackup(rawJson)
        if (inspection is JsonBackupInspectionResult.Error) {
            return JsonToIBackupResult.Error(inspection.error)
        }
        val ok = inspection as JsonBackupInspectionResult.Success

        var output = ""
        var fileName = "backup.ibackup"
        var info: IBackupManifestInfo? = null

        when (format) {
            IBackupExportFormat.WRAPPED_JSON -> {
                val cleanName = (metadata?.name ?: "").trim().take(40)
                val cleanAuthor = (metadata?.author ?: "").trim().take(40)
                val cleanVersion = normalizeVersion((metadata?.version ?: "").take(24))
                val rawChangelog = (metadata?.changelog ?: "").trim().take(2500)

                if (metadata != null && (cleanName.isEmpty() || cleanAuthor.isEmpty() || cleanVersion.isEmpty())) {
                    return JsonToIBackupResult.Error(
                        "Backup name, author name, and version are required to create an .ibackup file."
                    )
                }

                info = IBackupManifestInfo(
                    name = cleanName.ifEmpty { "Insta Archive Backup" },
                    author = cleanAuthor.ifEmpty { "Unknown" },
                    version = cleanVersion.ifEmpty { "v1.0" },
                    changelog = rawChangelog.ifEmpty { null }
                )

                val infoJson = JSONObject().apply {
                    put("id", JSONObject.NULL)
                    put("name", info.name)
                    put("author", info.author)
                    put("version", info.version)
                    put("changelog", info.changelog ?: JSONObject.NULL)
                }

                val envelope = JSONObject().apply {
                    put("manifest_version", 1)
                    put("info", infoJson)
                    put("backup", ok.cleanBackup)
                }

                output = envelope.toString()
                fileName = createFileName(info.name, info.version)
            }
            IBackupExportFormat.RAW_JSON -> {
                output = ok.cleanBackup.toString()
            }
            IBackupExportFormat.PLIST_XML -> {
                output = serializeToPlistXml(ok.cleanBackup)
            }
        }

        return JsonToIBackupResult.Success(
            output = output,
            fileName = fileName,
            format = format,
            flagCount = ok.flagCount,
            subFlagCount = ok.subFlagCount,
            sizeBytes = output.toByteArray(Charsets.UTF_8).size,
            info = info
        )
    }
}
