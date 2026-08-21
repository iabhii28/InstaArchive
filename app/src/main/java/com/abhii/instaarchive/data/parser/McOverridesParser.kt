package com.abhii.instaarchive.data.parser

import com.abhii.instaarchive.domain.model.FlagItem
import com.abhii.instaarchive.domain.model.FlagOverride
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser

object McOverridesParser {

    private val gson = Gson()

    /**
     * Parses standard MetaConfig mc_overrides JSON format:
     * {
     *   "config_123": {
     *     "0": { "value": true },
     *     "1": { "value": "custom_string" }
     *   }
     * }
     * Also supports direct key-value formats.
     */
    fun parseJson(rawJson: String): Map<String, Map<String, Any>> {
        val resultMap = mutableMapOf<String, MutableMap<String, Any>>()
        try {
            val element = JsonParser.parseString(rawJson)
            if (!element.isJsonObject) return emptyMap()

            val rootObj = element.asJsonObject
            for ((configKey, configVal) in rootObj.entrySet()) {
                if (configVal.isJsonObject) {
                    val paramMap = mutableMapOf<String, Any>()
                    for ((paramKey, paramVal) in configVal.asJsonObject.entrySet()) {
                        if (paramVal.isJsonObject && paramVal.asJsonObject.has("value")) {
                            val innerVal = paramVal.asJsonObject.get("value")
                            paramMap[paramKey] = extractPrimitive(innerVal)
                        } else if (paramVal.isJsonPrimitive) {
                            paramMap[paramKey] = extractPrimitive(paramVal)
                        } else {
                            paramMap[paramKey] = paramVal.toString()
                        }
                    }
                    resultMap[configKey] = paramMap
                } else if (configVal.isJsonPrimitive) {
                    val rootMap = resultMap.getOrPut("_root") { mutableMapOf() }
                    rootMap[configKey] = extractPrimitive(configVal)
                } else {
                    val rootMap = resultMap.getOrPut("_root") { mutableMapOf() }
                    rootMap[configKey] = configVal.toString()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return resultMap
    }

    private fun extractPrimitive(element: JsonElement): Any {
        return when {
            element.isJsonNull -> "null"
            element.isJsonPrimitive -> {
                val prim = element.asJsonPrimitive
                when {
                    prim.isBoolean -> prim.asBoolean
                    prim.isNumber -> {
                        val num = prim.asDouble
                        if (num % 1.0 == 0.0 && num >= Long.MIN_VALUE && num <= Long.MAX_VALUE) {
                            prim.asLong
                        } else {
                            num
                        }
                    }
                    prim.isString -> prim.asString
                    else -> prim.asString
                }
            }
            else -> element.toString()
        }
    }

    /**
     * Converts raw parsed overrides to flat list of FlagOverride objects
     */
    fun extractOverrides(rawJson: String): List<FlagOverride> {
        val parsed = parseJson(rawJson)
        val overrides = mutableListOf<FlagOverride>()

        for ((configId, params) in parsed) {
            for ((paramId, value) in params) {
                val type = when (value) {
                    is Boolean -> "boolean"
                    is Number -> "number"
                    else -> "string"
                }
                overrides.add(
                    FlagOverride(
                        configId = configId,
                        paramId = paramId,
                        value = value,
                        valueType = type
                    )
                )
            }
        }
        return overrides
    }

    /**
     * Converts structured overrides map back into mc_overrides.json formatted string
     */
    fun toJsonString(overrides: Map<String, Map<String, Any>>, pretty: Boolean = true): String {
        val root = JsonObject()
        for ((configId, params) in overrides) {
            if (configId == "_root") {
                for ((paramId, value) in params) {
                    val valObj = JsonObject()
                    when (value) {
                        is Boolean -> valObj.addProperty("value", value)
                        is Number -> valObj.addProperty("value", value)
                        else -> valObj.addProperty("value", value.toString())
                    }
                    root.add(paramId, valObj)
                }
            } else {
                val configObj = JsonObject()
                for ((paramId, value) in params) {
                    val valObj = JsonObject()
                    when (value) {
                        is Boolean -> valObj.addProperty("value", value)
                        is Number -> valObj.addProperty("value", value)
                        else -> valObj.addProperty("value", value.toString())
                    }
                    configObj.add(paramId, valObj)
                }
                root.add(configId, configObj)
            }
        }

        return if (pretty) {
            val gsonPretty = com.google.gson.GsonBuilder().setPrettyPrinting().create()
            gsonPretty.toJson(root)
        } else {
            gson.toJson(root)
        }
    }
}
