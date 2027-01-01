package com.abhii.instaarchive.util

import com.abhii.instaarchive.data.MappingLookupIndex
import org.json.JSONArray
import org.json.JSONObject

enum class FlagCategoryId(val label: String) {
    META_AI("Meta AI"),
    FEED("Feed"),
    STORIES("Stories"),
    REELS("Reels"),
    DIRECT("Direct & Messages"),
    STORE("Store & Shopping"),
    SEARCH("Search & Explore"),
    CAMERA("Camera & Creation"),
    AUDIO("Audio & Music"),
    LIVE_CALLS("Live & Calls"),
    PROFILE("Profile & Accounts"),
    ADS("Ads & Business"),
    NOTIFICATIONS("Notifications"),
    PRIVACY("Privacy & Security"),
    THREADS("Threads & Social"),
    UI("UI & Navigation"),
    PERFORMANCE("Performance & System"),
    OTHER("Other")
}

private data class CategoryRule(val id: FlagCategoryId, val keywords: Regex)

private val FLAG_CATEGORY_RULES = listOf(
    CategoryRule(
        FlagCategoryId.META_AI,
        Regex("(^|_)(meta_?ai|ai_?agent|ai_?studio|ai_?character|genai|imagine|llama|llm|chatbot|ask_?meta|ai_?sticker|ai_?background|ai_?restyle|ai_?write|copilot|assistant|magic_?mod|backdrop_?ai|aistudio|metaai|ai_?summary|ai_?search|ai_?edit)(_|$)|(^ig_ai_)|(_ai_)", RegexOption.IGNORE_CASE)
    ),
    CategoryRule(
        FlagCategoryId.STORE,
        Regex("(^|_)(shop|store|shopping|product|checkout|merchant|commerce|payment|pay|payout|monetiz|marketplace|catalog|tag_?product|cart|order|bag|wishlist|storefront|affiliate|gift|star|subscription|creator_?market)(_|$)|ig_product|commerce", RegexOption.IGNORE_CASE)
    ),
    CategoryRule(
        FlagCategoryId.STORIES,
        Regex("(^|_)(story|stories|reel_?tray|highlight|close_?friend|add_?yours|superlive|story_?sticker|story_?reply|story_?mention|archive_?story)(_|$)|ig_stories|storyviewer|story_tray", RegexOption.IGNORE_CASE)
    ),
    CategoryRule(
        FlagCategoryId.REELS,
        Regex("(^|_)(reels|reel|clips|short_?video|remix|sundial|igtv|sequence|video_?feed|reels_?tab|clips_?viewer)(_|$)|ig_clips", RegexOption.IGNORE_CASE)
    ),
    CategoryRule(
        FlagCategoryId.DIRECT,
        Regex("(^|_)(direct|dm|messaging|inbox|mailbox|e2ee|armadillo|msys|disappearing|vanish|chat|notes|note|voice_?message|typing_?indicator|group_?chat|broadcast_?channel|thread_?list|message_?request)(_|$)|ig_direct", RegexOption.IGNORE_CASE)
    ),
    CategoryRule(
        FlagCategoryId.FEED,
        Regex("(^|_)(feed|timeline|home_?feed|main_?feed|carousel|suggested_?post|following_?feed|favorites_?feed|ranking|newsfeed|post|posts|like_?count|comment|comments|caption|reshare)(_|$)|ig_feed", RegexOption.IGNORE_CASE)
    ),
    CategoryRule(
        FlagCategoryId.SEARCH,
        Regex("(^|_)(search|explore|discovery|discover|hashtag|keyword|topsearch|typeahead|recommended|trend|trending|maps|location)(_|$)|ig_search|ig_explore", RegexOption.IGNORE_CASE)
    ),
    CategoryRule(
        FlagCategoryId.CAMERA,
        Regex("(^|_)(camera|creation|composer|editor|filter|effect|ar|spark_?ar|gallery|media_?picker|capture|sticker|draw|brush|boomerang|photomash|upload|transcod|codec|hdr|photo|draft|template|collage|crop)(_|$)|ig_camera|ig_creation", RegexOption.IGNORE_CASE)
    ),
    CategoryRule(
        FlagCategoryId.AUDIO,
        Regex("(^|_)(audio|music|sound|song|lyrics|volume|voice|microphone|mute_?audio|ringtone|soundtrack|beat|spotify)(_|$)|ig_music|ig_audio", RegexOption.IGNORE_CASE)
    ),
    CategoryRule(
        FlagCategoryId.LIVE_CALLS,
        Regex("(^|_)(live|ig_?live|rtc|webrtc|call|calls|video_?call|audio_?call|cohost|rooms|stream|streaming|broadcast)(_|$)", RegexOption.IGNORE_CASE)
    ),
    CategoryRule(
        FlagCategoryId.PROFILE,
        Regex("(^|_)(profile|bio|avatar|username|account|switcher|badge|verified|meta_?verified|follow|follower|following|contact|contacts|login|logout|signup|auth|onboarding|account_?center|identity|fx)(_|$)|ig_profile", RegexOption.IGNORE_CASE)
    ),
    CategoryRule(
        FlagCategoryId.ADS,
        Regex("(^|_)(ads|ad|advert|sponsored|promoted|boost|business|insights|analytics|brand|campaign|cta|lead_?gen|professional|creator_?tool|dashboard|b2b)(_|$)|ig_ads", RegexOption.IGNORE_CASE)
    ),
    CategoryRule(
        FlagCategoryId.NOTIFICATIONS,
        Regex("(^|_)(notif|notification|notifications|push|badge_?count|alert|reminder|activity_?feed|news_?inbox|toast)(_|$)|ig_notif", RegexOption.IGNORE_CASE)
    ),
    CategoryRule(
        FlagCategoryId.PRIVACY,
        Regex("(^|_)(privacy|security|block|restrict|report|safety|moderation|consent|gdpr|teen|supervision|parental|two_?factor|2fa|passkey|checkpoint|encrypt|hidden_?word|sensitive|integrity|spam|abuse)(_|$)", RegexOption.IGNORE_CASE)
    ),
    CategoryRule(
        FlagCategoryId.THREADS,
        Regex("(^|_)(threads|barcelona|fediverse|text_?post|share_?to|whatsapp|facebook|fb|cross_?app|crosspost|invite|referral|collab|mention)(_|$)", RegexOption.IGNORE_CASE)
    ),
    CategoryRule(
        FlagCategoryId.UI,
        Regex("(^|_)(ui|theme|dark_?mode|color|font|tab_?bar|navbar|bottom_?bar|navigation|nav|header|button|icon|layout|grid|modal|sheet|tooltip|animation|haptic|accessibility|a11y|i18n|locale|language|rtl|redesign|surface|banner|card|icon_?pack)(_|$)", RegexOption.IGNORE_CASE)
    ),
    CategoryRule(
        FlagCategoryId.PERFORMANCE,
        Regex("(^|_)(perf|latency|cache|prefetch|preload|memory|cpu|gpu|network|http|graphql|grpc|retry|timeout|backoff|logging|logger|debug|telemetry|qpl|crash|oom|battery|storage|disk|sqlite|sync|worker|scheduler|startup|cold_?start|infra|client_?infra|reliability|disk_?cache|bandwidth)(_|$)", RegexOption.IGNORE_CASE)
    )
)

data class AnalysedFlagItem(
    val id: String,
    val configId: String,
    val paramId: String,
    val universe: String,
    val paramName: String,
    val displayValue: String,
    val valueType: String,
    val category: FlagCategoryId,
    val resolved: Boolean
)

data class AnalysedFlagGroup(
    val configId: String,
    val universe: String,
    val category: FlagCategoryId,
    val resolved: Boolean,
    val subFlags: List<AnalysedFlagItem>
)

data class FlagCategoryGroup(
    val id: FlagCategoryId,
    val label: String,
    val items: List<AnalysedFlagItem>,
    val flags: List<AnalysedFlagGroup>
)

data class FlagAnalysisResult(
    val fileName: String,
    val totalFlags: Int,
    val resolvedFlags: Int,
    val totalConfigs: Int,
    val resolvedConfigs: Int,
    val categories: List<FlagCategoryGroup>
)

object FlagAnalyser {
    private fun formatValue(value: Any?): Pair<String, String> = when (value) {
        is Boolean -> value.toString() to "boolean"
        is Number -> value.toString() to "number"
        is String -> {
            val t = value.trim()
            when {
                t == "true" || t == "false" -> t to "boolean"
                t.isNotEmpty() && t.toDoubleOrNull()?.isFinite() == true -> t to "number"
                else -> value to "string"
            }
        }
        null, JSONObject.NULL -> "null" to "json"
        else -> value.toString() to "json"
    }

    private fun classifyFlag(universe: String, paramName: String): FlagCategoryId {
        val haystack = "$universe $paramName".lowercase()
        for (rule in FLAG_CATEGORY_RULES) {
            if (rule.keywords.containsMatchIn(haystack)) return rule.id
        }
        return FlagCategoryId.OTHER
    }

    private fun parseRawBackupInput(fileName: String, rawText: String): JSONObject {
        val clean = rawText.removePrefix("\uFEFF").trim()
        if (clean.isEmpty()) throw IllegalArgumentException("The selected file is empty.")

        if (fileName.lowercase().endsWith(".ibackup")) {
            return when (val out = IBackupCodec.convertIBackupToJson(fileName, clean, false)) {
                is IBackupToJsonResult.Success -> JSONObject(out.outputJson)
                is IBackupToJsonResult.Error -> throw IllegalArgumentException(out.error)
            }
        }

        return try {
            JSONObject(clean)
        } catch (_: Exception) {
            when (val out = IBackupCodec.convertIBackupToJson(fileName, clean, false)) {
                is IBackupToJsonResult.Success -> JSONObject(out.outputJson)
                is IBackupToJsonResult.Error ->
                    throw IllegalArgumentException("Invalid backup file. Please select a valid .json or .ibackup file.")
            }
        }
    }

    fun analyseBackupFlags(
        fileName: String,
        rawText: String,
        mappingIndex: MappingLookupIndex
    ): FlagAnalysisResult {
        val parsed = parseRawBackupInput(fileName, rawText)
        val rootObj = if (parsed.opt("settings") is JSONObject &&
            parsed.opt("version") is Number &&
            parsed.length() <= 3
        ) {
            parsed.getJSONObject("settings")
        } else parsed

        val grouped = linkedMapOf<FlagCategoryId, MutableList<AnalysedFlagItem>>()
        val seenConfigs = linkedSetOf<String>()
        var totalFlags = 0
        var resolvedFlags = 0

        fun pushFlag(
            configId: String,
            paramId: String,
            inlineUniverse: String?,
            inlineParamName: String?,
            rawValue: Any?
        ) {
            val cleanConfigId = configId.trim().ifEmpty { configId }
            val cleanParamId = paramId.trim().ifEmpty { paramId }
            seenConfigs.add(cleanConfigId)

            val mappedConfig = mappingIndex.byId[cleanConfigId]
            val universe = mappedConfig?.universe?.trim().orEmpty()
                .ifEmpty { inlineUniverse?.trim().orEmpty() }
            val paramName = mappedConfig?.params?.get(cleanParamId)?.trim().orEmpty()
                .ifEmpty { inlineParamName?.trim().orEmpty() }
            val resolved = universe.isNotEmpty() || paramName.isNotEmpty()

            val displayUniverse = universe.ifEmpty { "Config #$cleanConfigId" }
            val displayParam = paramName.ifEmpty {
                if (cleanParamId == "_value") cleanConfigId else "Param #$cleanParamId"
            }
            val category = if (resolved) classifyFlag(universe, paramName) else FlagCategoryId.OTHER
            val (displayValue, valueType) = formatValue(rawValue)

            val item = AnalysedFlagItem(
                id = "$cleanConfigId::$cleanParamId::$totalFlags",
                configId = cleanConfigId,
                paramId = cleanParamId,
                universe = displayUniverse,
                paramName = displayParam,
                displayValue = displayValue,
                valueType = valueType,
                category = category,
                resolved = resolved
            )
            totalFlags++
            if (resolved) resolvedFlags++
            grouped.getOrPut(category) { mutableListOf() }.add(item)
        }

        val it = rootObj.keys()
        while (it.hasNext()) {
            val rawConfigKey = it.next()
            val configVal = rootObj.opt(rawConfigKey)
            val (configId, inlineUniverse) = splitConfigKey(rawConfigKey)
            val normalizedConfigId = configId.ifEmpty { rawConfigKey }
            val inlineUni = inlineUniverse.ifEmpty { null }

            when (configVal) {
                is JSONArray -> {
                    for (idx in 0 until configVal.length()) {
                        val entry = configVal.opt(idx)
                        if (entry is String) {
                            val p = splitOverrideArrayItem(entry)
                            if (p != null && p.paramId.isNotEmpty()) {
                                pushFlag(
                                    normalizedConfigId,
                                    p.paramId,
                                    inlineUni,
                                    p.inlineParamName.ifEmpty { null },
                                    p.valueRaw
                                )
                                continue
                            }
                        }
                        pushFlag(normalizedConfigId, "[$idx]", inlineUni, null, entry)
                    }
                }
                is JSONObject -> {
                    val pit = configVal.keys()
                    while (pit.hasNext()) {
                        val paramKey = pit.next()
                        val paramVal = configVal.opt(paramKey)
                        val actual = if (paramVal is JSONObject && paramVal.has("value")) {
                            paramVal.opt("value")
                        } else paramVal
                        pushFlag(normalizedConfigId, paramKey, inlineUni, null, actual)
                    }
                }
                else -> pushFlag(normalizedConfigId, "_value", inlineUni, null, configVal)
            }
        }

        if (totalFlags == 0) {
            throw IllegalArgumentException("No flags found in the selected backup file.")
        }

        val resolvedConfigIds = hashSetOf<String>()
        for (items in grouped.values) {
            for (item in items) {
                if (item.resolved) resolvedConfigIds.add(item.configId)
            }
        }

        val categories = grouped.entries.map { (catId, items) ->
            val sortedItems = items.sortedWith { a, b ->
                val cmp = a.universe.compareTo(b.universe, ignoreCase = true)
                if (cmp != 0) cmp else naturalCompare(a.paramId, b.paramId)
            }
            val byConfig = linkedMapOf<String, MutableList<AnalysedFlagItem>>()
            val configMeta = linkedMapOf<String, Pair<String, Boolean>>()
            for (item in sortedItems) {
                byConfig.getOrPut(item.configId) { mutableListOf() }.add(item)
                val prev = configMeta[item.configId]
                if (prev == null) {
                    configMeta[item.configId] = item.universe to item.resolved
                } else if (!prev.second && item.resolved) {
                    configMeta[item.configId] = item.universe to true
                }
            }
            val flags = byConfig.entries.map { (cid, subs) ->
                val meta = configMeta[cid]!!
                AnalysedFlagGroup(
                    configId = cid,
                    universe = meta.first,
                    category = catId,
                    resolved = meta.second,
                    subFlags = subs.sortedWith { a, b -> naturalCompare(a.paramId, b.paramId) }
                )
            }.sortedWith { a, b ->
                when {
                    a.resolved != b.resolved -> if (a.resolved) -1 else 1
                    else -> {
                        val cmp = a.universe.compareTo(b.universe, ignoreCase = true)
                        if (cmp != 0) cmp else naturalCompare(a.configId, b.configId)
                    }
                }
            }
            FlagCategoryGroup(catId, catId.label, sortedItems, flags)
        }.sortedWith { a, b ->
            when {
                a.id == FlagCategoryId.OTHER -> 1
                b.id == FlagCategoryId.OTHER -> -1
                else -> b.flags.size - a.flags.size
            }
        }

        return FlagAnalysisResult(
            fileName = fileName,
            totalFlags = totalFlags,
            resolvedFlags = resolvedFlags,
            totalConfigs = seenConfigs.size,
            resolvedConfigs = resolvedConfigIds.size,
            categories = categories
        )
    }
}
