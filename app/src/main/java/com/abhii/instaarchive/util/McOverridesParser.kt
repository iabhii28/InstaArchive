package com.abhii.instaarchive.util

data class ConfigKeyParts(
    val configId: String,
    val inlineUniverse: String
)

data class OverrideArrayItemParts(
    val paramId: String,
    val inlineParamName: String,
    val valueRaw: String
)

fun splitConfigKey(rawKey: String): ConfigKeyParts {
    val colonIdx = rawKey.indexOf(':')
    if (colonIdx == -1) {
        return ConfigKeyParts(configId = rawKey.trim(), inlineUniverse = "")
    }
    return ConfigKeyParts(
        configId = rawKey.substring(0, colonIdx).trim(),
        inlineUniverse = rawKey.substring(colonIdx + 1).trim()
    )
}

fun splitOverrideArrayItem(rawItem: String): OverrideArrayItemParts? {
    val firstColon = rawItem.indexOf(':')
    if (firstColon == -1) return null
    val secondColon = rawItem.indexOf(':', firstColon + 1)
    if (secondColon == -1) {
        return OverrideArrayItemParts(
            paramId = rawItem.substring(0, firstColon).trim(),
            inlineParamName = "",
            valueRaw = rawItem.substring(firstColon + 1).trim()
        )
    }
    return OverrideArrayItemParts(
        paramId = rawItem.substring(0, firstColon).trim(),
        inlineParamName = rawItem.substring(firstColon + 1, secondColon).trim(),
        valueRaw = rawItem.substring(secondColon + 1).trim()
    )
}
