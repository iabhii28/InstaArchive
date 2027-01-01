package com.abhii.instaarchive.ui.components

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.abhii.instaarchive.data.ActiveMappingState
import com.abhii.instaarchive.data.AppResourceConfig
import com.abhii.instaarchive.data.AppResourcesLoader
import com.abhii.instaarchive.data.AppSettings
import com.abhii.instaarchive.data.AppUpdateInfo
import com.abhii.instaarchive.data.GitHubStoreService
import com.abhii.instaarchive.data.MappingLookupIndex
import com.abhii.instaarchive.data.MappingStore
import com.abhii.instaarchive.data.SettingsStore
import com.abhii.instaarchive.data.ThemeMode
import com.abhii.instaarchive.data.ToastItem
import com.abhii.instaarchive.data.ToastVariant
import com.abhii.instaarchive.data.TranslationDict
import com.abhii.instaarchive.data.Translations
import com.abhii.instaarchive.util.IdNameMappingParser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Stable
class AppState(
    private val context: Context,
    private val scope: CoroutineScope
) {
    var settings by mutableStateOf(SettingsStore.load(context))
        private set

    var translations by mutableStateOf(Translations.fallback())
        private set

    var appConfig by mutableStateOf(AppResourceConfig())
        private set

    var activeMapping by mutableStateOf<ActiveMappingState?>(null)
        private set

    var activeMappingIndex by mutableStateOf<MappingLookupIndex?>(null)
        private set

    var isLoadingMapping by mutableStateOf(true)
        private set

    var isDownloadingResources by mutableStateOf(false)
        private set

    var repoMappingsError by mutableStateOf<String?>(null)
        private set

    var updateInfo by mutableStateOf<AppUpdateInfo?>(null)
        private set

    var isCheckingAppUpdate by mutableStateOf(false)
        private set

    var isUpdateModalOpen by mutableStateOf(false)
        private set

    val toasts = mutableStateListOf<ToastItem>()

    private var toastCounter = 0L
    private var mappingCheckedThisSession = false
    private var isEnsuringMapping = false
    private var indexedMappingKey: String? = null
    private var initialized = false

    fun initialize() {
        if (initialized) return
        initialized = true

        scope.launch {
            translations = Translations.load(context, settings.language)
        }

        scope.launch {
            appConfig = AppResourcesLoader.loadAppConfig(context)
        }

        scope.launch {
            val saved = MappingStore.getActiveMapping(context)
            activeMapping = saved
            isLoadingMapping = false
            // Silently check for newer mapping once per session
            ensureLatestMapping(force = false, silent = saved != null)
        }

        if (settings.autoCheckUpdates) {
            scope.launch {
                checkForAppUpdate(openModalIfAvailable = true)
            }
        }
    }

    fun toggleTheme(currentlyDark: Boolean) {
        val next = if (currentlyDark) ThemeMode.WHITE else ThemeMode.BLACK
        updateSettings { it.copy(theme = next) }
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        val next = transform(settings)
        val langChanged = next.language != settings.language
        settings = next
        SettingsStore.save(context, next)
        if (langChanged) {
            scope.launch {
                translations = Translations.load(context, next.language)
            }
        }
    }

    fun showToast(
        message: String,
        variant: ToastVariant = ToastVariant.INFO,
        category: String = "tool"
    ) {
        val isError = variant == ToastVariant.ERROR
        if (!isError) {
            if (!settings.notificationsEnabled) return
            if (category == "tool" && !settings.notifyOnToolComplete) return
        }
        val id = ++toastCounter
        val item = ToastItem(id = id, message = message, variant = variant)
        if (toasts.size >= 3) {
            toasts.removeAt(0)
        }
        toasts.add(item)
        scope.launch {
            delay(3200L)
            dismissToast(id)
        }
    }

    fun dismissToast(id: Long) {
        toasts.removeAll { it.id == id }
    }

    fun ensureMappingIndexReady() {
        val mapping = activeMapping ?: run {
            activeMappingIndex = null
            indexedMappingKey = null
            return
        }
        val key = "${mapping.id}:${mapping.downloadedAt}:${mapping.sizeBytes}"
        if (indexedMappingKey == key && activeMappingIndex != null) return
        indexedMappingKey = key
        scope.launch {
            val built = withContext(Dispatchers.Default) {
                val parsed = IdNameMappingParser.parseMapping(mapping.rawContent)
                IdNameMappingParser.buildLookupIndex(parsed)
            }
            if (indexedMappingKey == key) {
                activeMappingIndex = built
            }
        }
    }

    suspend fun ensureLatestMapping(force: Boolean = false, silent: Boolean = false) {
        if (isEnsuringMapping) return
        if (!force && mappingCheckedThisSession && activeMapping != null) return
        isEnsuringMapping = true
        if (!silent) {
            isDownloadingResources = true
        }
        repoMappingsError = null
        try {
            val latest = GitHubStoreService.fetchLatestRepoMapping(context, forceRefresh = force)
            mappingCheckedThisSession = true
            if (latest == null) {
                if (activeMapping == null) {
                    repoMappingsError = translations.resources.noFilesFound
                }
                return
            }
            val current = activeMapping
            if (!force && current != null && current.id == latest.id && current.sizeBytes.toLong() == latest.size && latest.size > 0L) {
                return
            }
            if (!silent && current != null) {
                isDownloadingResources = true
            }
            val raw = GitHubStoreService.downloadMappingContent(latest)
            val parsed = withContext(Dispatchers.Default) {
                val entries = IdNameMappingParser.parseMapping(raw)
                val index = IdNameMappingParser.buildLookupIndex(entries)
                Triple(entries.size, index.totalParams, index)
            }
            val nextState = ActiveMappingState(
                id = latest.id,
                name = latest.name,
                rawContent = raw,
                entriesCount = parsed.first,
                paramsCount = parsed.second,
                sizeBytes = raw.toByteArray(Charsets.UTF_8).size,
                source = "remote",
                downloadedAt = System.currentTimeMillis()
            )
            MappingStore.saveActiveMapping(context, nextState)
            activeMapping = nextState
            indexedMappingKey = "${nextState.id}:${nextState.downloadedAt}:${nextState.sizeBytes}"
            activeMappingIndex = parsed.third
            repoMappingsError = null
        } catch (e: Exception) {
            if (activeMapping == null) {
                repoMappingsError = e.message ?: translations.resources.downloadFailed
            }
        } finally {
            isDownloadingResources = false
            isEnsuringMapping = false
        }
    }

    fun triggerEnsureLatestMapping(force: Boolean = false) {
        scope.launch {
            ensureLatestMapping(force = force, silent = false)
        }
    }

    suspend fun clearCache() {
        MappingStore.clearActiveMapping(context)
        context.getSharedPreferences("insta_archive_mapping_list_cache_v3", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
        withContext(Dispatchers.IO) {
            context.cacheDir?.deleteRecursively()
        }
        activeMapping = null
        activeMappingIndex = null
        indexedMappingKey = null
        repoMappingsError = null
        mappingCheckedThisSession = false
        showToast(translations.common.cacheCleared, ToastVariant.SUCCESS, category = "system")
    }

    suspend fun checkForAppUpdate(openModalIfAvailable: Boolean = true): AppUpdateInfo? {
        if (isCheckingAppUpdate) return updateInfo
        isCheckingAppUpdate = true
        return try {
            val info = GitHubStoreService.fetchAppUpdateInfo()
            updateInfo = info
            if (info.hasNewUpdate && openModalIfAvailable) {
                isUpdateModalOpen = true
            }
            info
        } catch (_: Exception) {
            null
        } finally {
            isCheckingAppUpdate = false
        }
    }

    fun openUpdateModal() {
        if (updateInfo?.hasNewUpdate == true) {
            isUpdateModalOpen = true
        }
    }

    fun dismissUpdateModal() {
        if (updateInfo?.forceUpdate == true) return
        isUpdateModalOpen = false
    }
}

@Composable
fun rememberAppState(context: Context): AppState {
    val scope = rememberCoroutineScope()
    return remember(context) {
        AppState(context.applicationContext, scope)
    }
}
