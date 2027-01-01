package com.abhii.instaarchive.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.math.max

object GitHubStoreService {
    const val REPO_OWNER = "iabhii28"
    const val REPO_NAME = "InstaArchive"
    private const val GIT_TREE_API =
        "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/git/trees/HEAD?recursive=1"
    private const val MAPPING_CONTENTS_API =
        "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/contents/mapping"
    private const val JSDELIVR_TREE_MAIN =
        "https://data.jsdelivr.com/v1/packages/gh/$REPO_OWNER/$REPO_NAME@main?structure=flat"
    private const val JSDELIVR_TREE_MASTER =
        "https://data.jsdelivr.com/v1/packages/gh/$REPO_OWNER/$REPO_NAME@master?structure=flat"
    private val UPDATE_JSON_URLS = listOf(
        "https://raw.githubusercontent.com/$REPO_OWNER/$REPO_NAME/main/update.json",
        "https://raw.githubusercontent.com/$REPO_OWNER/$REPO_NAME/master/update.json",
        "https://cdn.jsdelivr.net/gh/$REPO_OWNER/$REPO_NAME@main/update.json"
    )
    private const val CACHE_PREFS = "insta_archive_mapping_list_cache_v3"
    private const val CACHE_TTL_MS = 2L * 60L * 1000L

    private fun encodeRepoPath(path: String): String =
        path.split("/")
            .filter { it.isNotEmpty() }
            .joinToString("/") { URLEncoder.encode(it, "UTF-8").replace("+", "%20") }

    private fun buildRawUrl(path: String, branch: String = "main"): String =
        "https://raw.githubusercontent.com/$REPO_OWNER/$REPO_NAME/$branch/${encodeRepoPath(path)}"

    private fun buildHtmlUrl(path: String, branch: String = "main"): String =
        "https://github.com/$REPO_OWNER/$REPO_NAME/blob/$branch/${encodeRepoPath(path)}"

    private fun httpGet(urlString: String, accept: String? = null): String? {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10_000
                readTimeout = 15_000
                useCaches = false
                setRequestProperty("Cache-Control", "no-store")
                if (accept != null) setRequestProperty("Accept", accept)
            }
            if (conn.responseCode in 200..299) {
                conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            } else {
                null
            }
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    private fun toVersionLabel(fileName: String): String =
        fileName.replace(Regex("\\.(json|txt)$", RegexOption.IGNORE_CASE), "")

    private fun extractVersionNumbers(label: String): List<Int> =
        Regex("\\d+").findAll(label).mapNotNull { it.value.toIntOrNull() }.toList()

    private fun naturalCompareDesc(a: String, b: String): Int {
        val partsA = Regex("(\\d+|\\D+)").findAll(a.lowercase()).map { it.value }.toList()
        val partsB = Regex("(\\d+|\\D+)").findAll(b.lowercase()).map { it.value }.toList()
        val len = max(partsA.size, partsB.size)
        for (i in 0 until len) {
            val pa = partsA.getOrNull(i) ?: return 1
            val pb = partsB.getOrNull(i) ?: return -1
            val na = pa.toLongOrNull()
            val nb = pb.toLongOrNull()
            val cmp = if (na != null && nb != null) {
                nb.compareTo(na)
            } else {
                pb.compareTo(pa)
            }
            if (cmp != 0) return cmp
        }
        return 0
    }

    fun compareMappingVersionsDesc(a: RepoMappingAsset, b: RepoMappingAsset): Int {
        val aNums = extractVersionNumbers(a.versionLabel.ifEmpty { a.name })
        val bNums = extractVersionNumbers(b.versionLabel.ifEmpty { b.name })
        if (aNums.isNotEmpty() && bNums.isNotEmpty()) {
            val len = max(aNums.size, bNums.size)
            for (i in 0 until len) {
                val av = aNums.getOrElse(i) { 0 }
                val bv = bNums.getOrElse(i) { 0 }
                if (bv != av) return bv - av
            }
        } else if (bNums.size != aNums.size) {
            return bNums.size - aNums.size
        }
        return naturalCompareDesc(a.name, b.name)
    }

    private fun readCache(context: Context): Pair<Long, List<RepoMappingAsset>>? {
        return try {
            val prefs = context.getSharedPreferences(CACHE_PREFS, Context.MODE_PRIVATE)
            val ts = prefs.getLong("timestamp", 0L)
            val raw = prefs.getString("mappings", null) ?: return null
            val arr = JSONArray(raw)
            val list = mutableListOf<RepoMappingAsset>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                list.add(
                    RepoMappingAsset(
                        id = obj.optString("id"),
                        name = obj.optString("name"),
                        path = obj.optString("path"),
                        size = obj.optLong("size", 0L),
                        downloadUrl = obj.optString("downloadUrl"),
                        htmlUrl = obj.optString("htmlUrl").takeIf { it.isNotBlank() },
                        versionLabel = obj.optString("versionLabel")
                    )
                )
            }
            if (ts > 0L && list.isNotEmpty()) ts to list else null
        } catch (_: Exception) {
            null
        }
    }

    private fun writeCache(context: Context, list: List<RepoMappingAsset>) {
        try {
            val arr = JSONArray()
            list.forEach { item ->
                arr.put(
                    JSONObject().apply {
                        put("id", item.id)
                        put("name", item.name)
                        put("path", item.path)
                        put("size", item.size)
                        put("downloadUrl", item.downloadUrl)
                        if (item.htmlUrl != null) put("htmlUrl", item.htmlUrl)
                        put("versionLabel", item.versionLabel)
                    }
                )
            }
            context.getSharedPreferences(CACHE_PREFS, Context.MODE_PRIVATE)
                .edit()
                .putLong("timestamp", System.currentTimeMillis())
                .putString("mappings", arr.toString())
                .apply()
        } catch (_: Exception) {
            // Ignore cache write errors
        }
    }

    private fun fetchRepoBlobs(): Pair<List<Pair<String, Long>>, String> {
        val treeRaw = httpGet(GIT_TREE_API, "application/vnd.github.v3+json")
        if (treeRaw != null) {
            try {
                val data = JSONObject(treeRaw)
                val tree = data.optJSONArray("tree")
                if (tree != null) {
                    val blobs = mutableListOf<Pair<String, Long>>()
                    for (i in 0 until tree.length()) {
                        val item = tree.optJSONObject(i) ?: continue
                        if (item.optString("type") == "blob") {
                            blobs.add(item.optString("path") to item.optLong("size", 0L))
                        }
                    }
                    return blobs to "main"
                }
            } catch (_: Exception) {
                // fall through
            }
        }

        for ((url, branch) in listOf(JSDELIVR_TREE_MAIN to "main", JSDELIVR_TREE_MASTER to "master")) {
            val raw = httpGet(url) ?: continue
            try {
                val data = JSONObject(raw)
                val files = data.optJSONArray("files") ?: continue
                val blobs = mutableListOf<Pair<String, Long>>()
                for (i in 0 until files.length()) {
                    val item = files.optJSONObject(i) ?: continue
                    blobs.add(item.optString("name").trimStart('/') to item.optLong("size", 0L))
                }
                return blobs to branch
            } catch (_: Exception) {
                // try next branch
            }
        }

        throw IllegalStateException("Unable to download resources right now. Please try again.")
    }

    suspend fun fetchRepoMappings(context: Context, forceRefresh: Boolean = false): List<RepoMappingAsset> =
        withContext(Dispatchers.IO) {
            val cached = readCache(context)
            if (!forceRefresh && cached != null && System.currentTimeMillis() - cached.first < CACHE_TTL_MS) {
                return@withContext cached.second.sortedWith(::compareMappingVersionsDesc)
            }

            val contentsRaw = httpGet(MAPPING_CONTENTS_API, "application/vnd.github.v3+json")
            if (contentsRaw != null) {
                try {
                    val arr = JSONArray(contentsRaw)
                    val list = mutableListOf<RepoMappingAsset>()
                    for (i in 0 until arr.length()) {
                        val item = arr.optJSONObject(i) ?: continue
                        val type = item.optString("type")
                        val name = item.optString("name")
                        val lower = name.lowercase()
                        if (type == "file" && (lower.endsWith(".json") || lower.endsWith(".txt"))) {
                            val path = item.optString("path")
                            val dl = item.optString("download_url").takeIf { it.isNotBlank() && it != "null" }
                                ?: buildRawUrl(path, "main")
                            val html = item.optString("html_url").takeIf { it.isNotBlank() && it != "null" }
                                ?: buildHtmlUrl(path, "main")
                            list.add(
                                RepoMappingAsset(
                                    id = path,
                                    name = name,
                                    path = path,
                                    size = item.optLong("size", 0L),
                                    downloadUrl = dl,
                                    htmlUrl = html,
                                    versionLabel = toVersionLabel(name)
                                )
                            )
                        }
                    }
                    val sorted = list.sortedWith(::compareMappingVersionsDesc)
                    if (sorted.isNotEmpty()) {
                        writeCache(context, sorted)
                        return@withContext sorted
                    }
                } catch (_: Exception) {
                    // fall through to mirror
                }
            }

            try {
                val (blobs, branch) = fetchRepoBlobs()
                val list = blobs.filter { (path, _) ->
                    val lower = path.lowercase()
                    lower.startsWith("mapping/") && (lower.endsWith(".json") || lower.endsWith(".txt"))
                }.map { (path, size) ->
                    val name = path.substringAfterLast('/')
                    RepoMappingAsset(
                        id = path,
                        name = name,
                        path = path,
                        size = size,
                        downloadUrl = buildRawUrl(path, branch),
                        htmlUrl = buildHtmlUrl(path, branch),
                        versionLabel = toVersionLabel(name)
                    )
                }.sortedWith(::compareMappingVersionsDesc)
                if (list.isNotEmpty()) {
                    writeCache(context, list)
                    return@withContext list
                }
            } catch (e: Exception) {
                if (cached != null) return@withContext cached.second.sortedWith(::compareMappingVersionsDesc)
                throw e
            }

            cached?.second?.sortedWith(::compareMappingVersionsDesc) ?: emptyList()
        }

    suspend fun fetchLatestRepoMapping(context: Context, forceRefresh: Boolean = false): RepoMappingAsset? =
        fetchRepoMappings(context, forceRefresh).firstOrNull()

    suspend fun downloadMappingContent(asset: RepoMappingAsset): String = withContext(Dispatchers.IO) {
        httpGet(asset.downloadUrl)
            ?: throw IllegalStateException("Unable to download resources right now. Please try again.")
    }

    fun compareVersions(remoteVersion: String, localVersion: String): Int {
        fun clean(v: String): List<Int> =
            v.trim()
                .removePrefix("v")
                .removePrefix("V")
                .split(".")
                .map { it.replace(Regex("[^0-9]"), "").toIntOrNull() ?: 0 }

        val a = clean(remoteVersion)
        val b = clean(localVersion)
        val maxLen = max(a.size, b.size)
        for (i in 0 until maxLen) {
            val av = a.getOrElse(i) { 0 }
            val bv = b.getOrElse(i) { 0 }
            if (av != bv) return av - bv
        }
        return 0
    }

    private fun parseChangelog(raw: Any?): List<String> = when (raw) {
        is JSONArray -> (0 until raw.length()).mapNotNull {
            raw.optString(it).trim().takeIf { s -> s.isNotEmpty() && s != "null" }
        }
        is String -> raw.split(Regex("\\r?\\n"))
            .map { it.replace(Regex("^[-*•]\\s*"), "").trim() }
            .filter { it.isNotEmpty() }
        else -> emptyList()
    }

    suspend fun fetchAppUpdateInfo(): AppUpdateInfo = withContext(Dispatchers.IO) {
        var payload: JSONObject? = null
        val stamp = System.currentTimeMillis()
        for (url in UPDATE_JSON_URLS) {
            val raw = httpGet("$url?t=$stamp") ?: continue
            try {
                payload = JSONObject(raw)
                break
            } catch (_: Exception) {
                // try next mirror
            }
        }

        if (payload == null) {
            return@withContext AppUpdateInfo(
                version = APP_VERSION,
                currentVersion = APP_VERSION,
                hasNewUpdate = false
            )
        }

        val rawVersion = payload.opt("version")
            ?: payload.opt("latest_version")
            ?: payload.opt("latestVersion")
            ?: payload.opt("tag_name")
        val remoteVersion = when (rawVersion) {
            is String -> rawVersion.trim().removePrefix("v").removePrefix("V").ifEmpty { APP_VERSION }
            is Number -> rawVersion.toString()
            else -> APP_VERSION
        }

        fun optClean(vararg keys: String): String? {
            for (k in keys) {
                val s = payload.optString(k)
                if (s.isNotBlank() && s != "null") return s.trim()
            }
            return null
        }

        val downloadUrl = optClean("download_url", "downloadUrl", "apk_url", "url")
        val title = optClean("title", "name")
        val releaseDate = optClean("release_date", "releaseDate", "date")
        val forceUpdate = payload.optBoolean("force_update", false) ||
            payload.optBoolean("forceUpdate", false) ||
            payload.optBoolean("mandatory", false)
        val rawChangelog = payload.opt("changelog")
            ?: payload.opt("release_notes")
            ?: payload.opt("notes")
            ?: payload.opt("changes")

        AppUpdateInfo(
            version = remoteVersion,
            currentVersion = APP_VERSION,
            hasNewUpdate = compareVersions(remoteVersion, APP_VERSION) > 0,
            title = title,
            changelog = parseChangelog(rawChangelog),
            downloadUrl = downloadUrl,
            forceUpdate = forceUpdate,
            releaseDate = releaseDate
        )
    }
}
