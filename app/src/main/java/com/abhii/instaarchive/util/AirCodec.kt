package com.abhii.instaarchive.util

import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener
import java.nio.ByteBuffer
import java.nio.charset.CodingErrorAction

sealed class JsonToAirResult {
    data class Success(
        val outputAir: String,
        val keyCount: Int,
        val flagCount: Int,
        val sizeBytes: Int,
        val unwrapped: Boolean
    ) : JsonToAirResult()

    data class Error(val error: String) : JsonToAirResult()
}

sealed class AirToJsonResult {
    data class Success(
        val outputJson: String,
        val detectedFormat: String,
        val keyCount: Int,
        val flagCount: Int,
        val sizeBytes: Int
    ) : AirToJsonResult()

    data class Error(val error: String) : AirToJsonResult()
}

object AirCodec {
    const val AIR_PREFIX = "AIR1:"
    private const val QE_KEY_UNDERSCORE = "_qe_overrides_"
    private const val QE_KEY_PLAIN = "qe_overrides"
    private val WRAPPER_KEYS = listOf("project", "format", "schema", "host")

    private fun stripBomAndTrim(raw: String): String =
        raw.removePrefix("\uFEFF").trim()

    private fun countFlags(obj: JSONObject): Int {
        var count = 0
        val keys = obj.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            if (key == QE_KEY_UNDERSCORE || key == QE_KEY_PLAIN) continue
            val value = obj.opt(key)
            if (value is JSONObject) {
                count += if (value.length() > 0) value.length() else 1
            } else {
                count += 1
            }
        }
        return count
    }

    fun jsonToAir(jsonText: String): JsonToAirResult {
        val cleaned = stripBomAndTrim(jsonText)
        if (cleaned.isEmpty()) {
            return JsonToAirResult.Error("Input JSON file is empty.")
        }

        var obj: JSONObject = try {
            val parsed = JSONTokener(cleaned).nextValue()
            parsed as? JSONObject
                ?: return JsonToAirResult.Error("Top-level JSON must be an object {}.")
        } catch (e: Exception) {
            return JsonToAirResult.Error("Invalid JSON: ${e.message ?: "parse error"}")
        }

        var unwrapped = false
        val maybeOverrides = obj.opt("overrides")
        if (maybeOverrides is JSONObject && WRAPPER_KEYS.any { obj.has(it) }) {
            obj = maybeOverrides
            unwrapped = true
        }

        if (!obj.has(QE_KEY_UNDERSCORE) && !obj.has(QE_KEY_PLAIN)) {
            obj.put(QE_KEY_UNDERSCORE, JSONArray())
        }

        val compactJson = obj.toString()
        val payloadBytes = compactJson.toByteArray(Charsets.UTF_8)
        val encoded = Base64.encodeToString(payloadBytes, Base64.NO_WRAP)
        val airOutput = "$AIR_PREFIX$encoded"

        return JsonToAirResult.Success(
            outputAir = airOutput,
            keyCount = obj.length(),
            flagCount = countFlags(obj),
            sizeBytes = airOutput.toByteArray(Charsets.UTF_8).size,
            unwrapped = unwrapped
        )
    }

    fun airToJson(airText: String, pretty: Boolean = true): AirToJsonResult {
        val cleaned = stripBomAndTrim(airText)
        if (cleaned.isEmpty()) {
            return AirToJsonResult.Error("Input .air file is empty.")
        }
        if (!cleaned.startsWith(AIR_PREFIX)) {
            return AirToJsonResult.Error("Invalid AIR file format (expected AIR1: prefix).")
        }

        val encodedPayload = cleaned.removePrefix(AIR_PREFIX).trim()
        if (encodedPayload.isEmpty()) {
            return AirToJsonResult.Error("AIR payload is empty.")
        }

        val decodedBytes = try {
            Base64.decode(encodedPayload, Base64.DEFAULT)
        } catch (e: Exception) {
            return AirToJsonResult.Error("Failed to decode Base64 payload: ${e.message ?: "invalid data"}")
        }

        val jsonText = try {
            Charsets.UTF_8
                .newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
                .decode(ByteBuffer.wrap(decodedBytes))
                .toString()
                .removePrefix("\uFEFF")
                .trim()
        } catch (_: Exception) {
            return AirToJsonResult.Error("Decoded AIR payload is not valid UTF-8 text.")
        }

        val obj: JSONObject = try {
            val parsed = JSONTokener(jsonText).nextValue()
            parsed as? JSONObject
                ?: return AirToJsonResult.Error("Decoded AIR payload must be a JSON object {}.")
        } catch (e: Exception) {
            return AirToJsonResult.Error("Decoded AIR payload is not valid JSON: ${e.message ?: "parse error"}")
        }

        val outputJson = if (pretty) obj.toString(2) else obj.toString()
        return AirToJsonResult.Success(
            outputJson = outputJson,
            detectedFormat = "AIR1",
            keyCount = obj.length(),
            flagCount = countFlags(obj),
            sizeBytes = outputJson.toByteArray(Charsets.UTF_8).size
        )
    }

    fun createAirFileName(sourceName: String?): String {
        val base = sourceName
            ?.replace(Regex("\\.(json|air|ibackup)$", RegexOption.IGNORE_CASE), "")
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: "backup"
        return "$base.air"
    }

    fun createJsonFileName(sourceName: String?): String {
        val base = sourceName
            ?.replace(Regex("\\.(air|json)$", RegexOption.IGNORE_CASE), "")
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: "backup"
        return "$base.json"
    }
}
