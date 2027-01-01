package com.abhii.instaarchive.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

object AppResourcesLoader {
    suspend fun loadAppConfig(context: Context): AppResourceConfig = withContext(Dispatchers.IO) {
        try {
            val raw = context.assets
                .open("resources/app-config.json")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val root = JSONObject(raw)
            val devObj = root.optJSONObject("developer")
            val defDev = DeveloperConfig()
            val dev = if (devObj != null) {
                DeveloperConfig(
                    name = devObj.optString("name", defDev.name).ifEmpty { defDev.name },
                    handle = devObj.optString("handle", defDev.handle).ifEmpty { defDev.handle },
                    avatar = devObj.optString("avatar", defDev.avatar).ifEmpty { defDev.avatar }
                        .removePrefix("/assets/").removePrefix("/"),
                    githubUrl = devObj.optString("githubUrl", defDev.githubUrl).ifEmpty { defDev.githubUrl },
                    telegramHandle = devObj.optString("telegramHandle", defDev.telegramHandle).ifEmpty { defDev.telegramHandle },
                    telegramUrl = devObj.optString("telegramUrl", defDev.telegramUrl).ifEmpty { defDev.telegramUrl },
                    sourceCodeUrl = devObj.optString("sourceCodeUrl", defDev.sourceCodeUrl).ifEmpty { defDev.sourceCodeUrl },
                    sourceCodeLabel = devObj.optString("sourceCodeLabel", defDev.sourceCodeLabel).ifEmpty { defDev.sourceCodeLabel },
                    donateUrl = devObj.optString("donateUrl", defDev.donateUrl).ifEmpty { defDev.donateUrl }
                )
            } else {
                defDev
            }

            val creditsArr = root.optJSONArray("credits")
            val credits = mutableListOf<CreditConfigItem>()
            if (creditsArr != null) {
                for (i in 0 until creditsArr.length()) {
                    val obj = creditsArr.optJSONObject(i) ?: continue
                    val title = obj.optString("title")
                    val url = obj.optString("url")
                    if (title.isNotBlank() && url.isNotBlank()) {
                        credits.add(
                            CreditConfigItem(
                                id = obj.optString("id"),
                                title = title,
                                role = obj.optString("role").takeIf { it.isNotBlank() && it != "null" },
                                url = url
                            )
                        )
                    }
                }
            }

            AppResourceConfig(
                appName = root.optString("appName", "Insta Archive").ifEmpty { "Insta Archive" },
                developer = dev,
                credits = if (credits.isNotEmpty()) credits else AppResourceConfig().credits
            )
        } catch (_: Exception) {
            AppResourceConfig()
        }
    }

    suspend fun loadContributors(context: Context): List<ContributorItem> =
        withContext(Dispatchers.IO) {
            try {
                val raw = context.assets
                    .open("resources/contributors.json")
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
                val arr = JSONArray(raw)
                val list = mutableListOf<ContributorItem>()
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val name = obj.optString("name").trim()
                    if (name.isEmpty()) continue
                    list.add(
                        ContributorItem(
                            name = name,
                            role = obj.optString("role").takeIf { it.isNotBlank() && it != "null" },
                            avatar = obj.optString("avatar").takeIf { it.isNotBlank() && it != "null" },
                            url = obj.optString("url").takeIf { it.isNotBlank() && it != "null" }
                        )
                    )
                }
                list
            } catch (_: Exception) {
                emptyList()
            }
        }

    suspend fun loadChangelog(context: Context): List<ChangelogSection> =
        withContext(Dispatchers.IO) {
            try {
                val raw = context.assets
                    .open("changelog.md")
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
                val sections = mutableListOf<ChangelogSection>()
                var currentVersion: String? = null
                val currentItems = mutableListOf<String>()

                fun flush() {
                    val v = currentVersion
                    if (!v.isNullOrBlank() && currentItems.isNotEmpty()) {
                        sections.add(ChangelogSection(version = v, items = currentItems.toList()))
                    }
                    currentItems.clear()
                }

                raw.lineSequence().forEach { line ->
                    val trimmed = line.trim()
                    when {
                        trimmed.startsWith("## ") -> {
                            flush()
                            currentVersion = trimmed.removePrefix("## ").trim()
                        }
                        trimmed.startsWith("- ") || trimmed.startsWith("* ") || trimmed.startsWith("• ") -> {
                            val item = trimmed.drop(2).trim()
                            if (item.isNotEmpty()) {
                                if (currentVersion == null) currentVersion = "Updates"
                                currentItems.add(item)
                            }
                        }
                    }
                }
                flush()
                sections
            } catch (_: Exception) {
                emptyList()
            }
        }
}
