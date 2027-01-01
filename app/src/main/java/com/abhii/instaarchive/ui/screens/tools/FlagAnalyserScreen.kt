package com.abhii.instaarchive.ui.screens.tools

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abhii.instaarchive.R
import com.abhii.instaarchive.data.ToastVariant
import com.abhii.instaarchive.ui.components.AppState
import com.abhii.instaarchive.ui.components.CompactPillButton
import com.abhii.instaarchive.ui.components.ErrorBanner
import com.abhii.instaarchive.ui.components.ExpandableDrawer
import com.abhii.instaarchive.ui.components.FilePickerCard
import com.abhii.instaarchive.ui.components.LocalHapticEnabled
import com.abhii.instaarchive.ui.components.LucideInlineSpinner
import com.abhii.instaarchive.ui.components.MappingRequiredGate
import com.abhii.instaarchive.ui.components.MonoBadge
import com.abhii.instaarchive.ui.components.ScreenIntroText
import com.abhii.instaarchive.ui.components.SearchPillField
import com.abhii.instaarchive.ui.components.SecondaryActionButton
import com.abhii.instaarchive.ui.components.StatTile
import com.abhii.instaarchive.ui.components.performSoftHaptic
import com.abhii.instaarchive.ui.theme.DmSansFontFamily
import com.abhii.instaarchive.ui.theme.InstaArchiveTheme
import com.abhii.instaarchive.ui.theme.JetBrainsMonoFontFamily
import com.abhii.instaarchive.ui.theme.PlusJakartaSansFontFamily
import com.abhii.instaarchive.util.AnalysedFlagGroup
import com.abhii.instaarchive.util.FlagAnalyser
import com.abhii.instaarchive.util.FlagAnalysisResult
import com.abhii.instaarchive.util.FlagCategoryGroup
import com.abhii.instaarchive.util.FlagCategoryId
import com.abhii.instaarchive.util.FileUtils
import com.abhii.instaarchive.util.formatCount
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val FLAG_PAGE_SIZE = 40

@Composable
fun FlagAnalyserScreen(appState: AppState) {
    MappingRequiredGate(appState = appState) {
        val colors = InstaArchiveTheme.colors
        val t = appState.translations.flagAnalyser
        val common = appState.translations.common
        val context = LocalContext.current
        val view = LocalView.current
        val hapticEnabled = LocalHapticEnabled.current
        val scope = rememberCoroutineScope()

        var isAnalysing by remember { mutableStateOf(false) }
        var errorMsg by remember { mutableStateOf<String?>(null) }
        var result by remember { mutableStateOf<FlagAnalysisResult?>(null) }
        var selectedCategory by remember { mutableStateOf<FlagCategoryId?>(null) }
        var searchQuery by remember { mutableStateOf("") }
        val expandedCategories = remember { mutableStateMapOf<String, Boolean>() }
        val expandedFlags = remember { mutableStateMapOf<String, Boolean>() }
        val categoryVisibleLimits = remember { mutableStateMapOf<String, Int>() }

        val pickLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
            if (uri == null) return@rememberLauncherForActivityResult
            val index = appState.activeMappingIndex ?: run {
                appState.ensureMappingIndexReady()
                errorMsg = t.stillLoading
                return@rememberLauncherForActivityResult
            }
            errorMsg = null
            isAnalysing = true
            scope.launch {
                try {
                    val name = FileUtils.getDisplayName(context, uri)
                    val text = FileUtils.readUriText(context, uri)
                    val analysed = withContext(Dispatchers.Default) {
                        FlagAnalyser.analyseBackupFlags(name, text, index)
                    }
                    result = analysed
                    selectedCategory = null
                    searchQuery = ""
                    expandedCategories.clear()
                    expandedFlags.clear()
                    categoryVisibleLimits.clear()
                    analysed.categories.firstOrNull()?.let { first ->
                        expandedCategories[first.id.name] = true
                    }
                    appState.showToast(
                        "${t.analysedToast} ${formatCount(analysed.totalConfigs)} ${common.flagPlural} (${formatCount(analysed.totalFlags)} ${common.subFlagPlural})",
                        ToastVariant.SUCCESS
                    )
                } catch (e: Exception) {
                    errorMsg = e.message ?: t.failed
                } finally {
                    isAnalysing = false
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val analysis = result
            if (analysis == null) {
                ScreenIntroText(text = t.intro)

                FilePickerCard(
                    title = t.selectFile,
                    subtitle = t.selectSub,
                    iconRes = R.drawable.ic_lucide_scan_search,
                    onClick = { pickLauncher.launch(arrayOf("*/*")) }
                )

                if (isAnalysing) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            LucideInlineSpinner(tint = colors.primary, modifier = Modifier.size(20.dp))
                            Text(
                                text = t.analysing,
                                style = TextStyle(
                                    fontFamily = DmSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp,
                                    color = colors.onSurface
                                )
                            )
                        }
                    }
                }

                errorMsg?.let { ErrorBanner(message = it) }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatTile(
                        label = t.flags,
                        value = formatCount(analysis.totalConfigs),
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = common.subFlags,
                        value = formatCount(analysis.totalFlags),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatTile(
                        label = t.mapped,
                        value = "${formatCount(analysis.resolvedConfigs)}/${formatCount(analysis.totalConfigs)}",
                        modifier = Modifier.weight(1f),
                        accentColor = colors.success
                    )
                    StatTile(
                        label = t.categories,
                        value = formatCount(analysis.categories.size),
                        modifier = Modifier.weight(1f)
                    )
                }

                SearchPillField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = t.searchPlaceholder
                )

                // Horizontal category filter chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CategoryChip(
                        label = "${t.all} (${analysis.totalConfigs})",
                        active = selectedCategory == null,
                        onClick = { selectedCategory = null }
                    )
                    analysis.categories.forEach { cat ->
                        CategoryChip(
                            label = "${cat.label} (${cat.flags.size})",
                            active = selectedCategory == cat.id,
                            onClick = {
                                selectedCategory = cat.id
                                expandedCategories[cat.id.name] = true
                            }
                        )
                    }
                }

                val filteredCategories = remember(analysis, selectedCategory, searchQuery) {
                    val q = searchQuery.trim().lowercase()
                    analysis.categories.mapNotNull { cat ->
                        if (selectedCategory != null && cat.id != selectedCategory) return@mapNotNull null
                        if (q.isEmpty()) return@mapNotNull cat
                        val matchedFlags = cat.flags.mapNotNull { flag ->
                            val parentMatches = flag.universe.lowercase().contains(q) ||
                                flag.configId.lowercase().contains(q)
                            if (parentMatches) {
                                flag
                            } else {
                                val matchedSubs = flag.subFlags.filter { sf ->
                                    sf.paramName.lowercase().contains(q) ||
                                        sf.paramId.lowercase().contains(q) ||
                                        sf.displayValue.lowercase().contains(q)
                                }
                                if (matchedSubs.isNotEmpty()) flag.copy(subFlags = matchedSubs) else null
                            }
                        }
                        if (matchedFlags.isEmpty()) null
                        else cat.copy(
                            flags = matchedFlags,
                            items = matchedFlags.flatMap { it.subFlags }
                        )
                    }
                }

                if (filteredCategories.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.outlineVariant)
                    ) {
                        Text(
                            text = t.noMatches,
                            style = TextStyle(
                                fontFamily = DmSansFontFamily,
                                fontSize = 14.sp,
                                color = colors.onSurfaceVariant
                            ),
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        filteredCategories.forEach { cat ->
                            val forceExpand = searchQuery.isNotBlank() || selectedCategory == cat.id
                            val isCatOpen = forceExpand || (expandedCategories[cat.id.name] == true)
                            val limit = categoryVisibleLimits[cat.id.name] ?: FLAG_PAGE_SIZE

                            CategoryAccordionCard(
                                category = cat,
                                expanded = isCatOpen,
                                forceExpandFlags = searchQuery.isNotBlank(),
                                visibleLimit = limit,
                                flagWordSingular = t.flagSingular,
                                flagWordPlural = t.flagPlural,
                                subFlagWordSingular = common.subFlagSingular,
                                subFlagWordPlural = common.subFlagPlural,
                                paramLabel = common.paramLabel,
                                copyCategoryDesc = t.copyCategory,
                                copyFlagDesc = t.copyFlag,
                                showMoreLabel = t.showMore,
                                remainingLabel = t.remaining,
                                expandedFlags = expandedFlags,
                                onToggleCategory = {
                                    performSoftHaptic(view, hapticEnabled)
                                    expandedCategories[cat.id.name] = !isCatOpen
                                },
                                onCopyCategory = {
                                    val text = formatCategoryForCopy(cat)
                                    if (FileUtils.copyToClipboard(context, text)) {
                                        appState.showToast("${t.copiedCategory} ${cat.label}", ToastVariant.SUCCESS)
                                    }
                                },
                                onToggleFlag = { key ->
                                    performSoftHaptic(view, hapticEnabled)
                                    expandedFlags[key] = !(expandedFlags[key] ?: false)
                                },
                                onCopyFlag = { flag ->
                                    val text = formatFlagGroupForCopy(flag)
                                    if (FileUtils.copyToClipboard(context, text)) {
                                        appState.showToast("${t.copiedFlag} ${flag.universe}", ToastVariant.SUCCESS)
                                    }
                                },
                                onCopySubFlag = { text ->
                                    if (FileUtils.copyToClipboard(context, text)) {
                                        appState.showToast(t.copiedFlag, ToastVariant.SUCCESS)
                                    }
                                },
                                onShowMore = {
                                    categoryVisibleLimits[cat.id.name] = limit + FLAG_PAGE_SIZE
                                }
                            )
                        }
                    }
                }

                SecondaryActionButton(
                    text = t.analyseAnother,
                    iconRes = R.drawable.ic_lucide_refresh_cw,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        result = null
                        errorMsg = null
                        searchQuery = ""
                        selectedCategory = null
                    }
                )
            }
        }
    }
}

@Composable
private fun CategoryChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    val colors = InstaArchiveTheme.colors
    Box(
        modifier = Modifier
            .heightIn(min = 38.dp)
            .clip(CircleShape)
            .background(if (active) colors.primaryContainer else colors.surface)
            .border(1.dp, if (active) colors.primary else colors.outlineVariant, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontFamily = DmSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.5.sp,
                color = if (active) colors.onPrimaryContainer else colors.onSurface
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun CategoryAccordionCard(
    category: FlagCategoryGroup,
    expanded: Boolean,
    forceExpandFlags: Boolean,
    visibleLimit: Int,
    flagWordSingular: String,
    flagWordPlural: String,
    subFlagWordSingular: String,
    subFlagWordPlural: String,
    paramLabel: String,
    copyCategoryDesc: String,
    copyFlagDesc: String,
    showMoreLabel: String,
    remainingLabel: String,
    expandedFlags: Map<String, Boolean>,
    onToggleCategory: () -> Unit,
    onCopyCategory: () -> Unit,
    onToggleFlag: (String) -> Unit,
    onCopyFlag: (AnalysedFlagGroup) -> Unit,
    onCopySubFlag: (String) -> Unit,
    onShowMore: () -> Unit
) {
    val colors = InstaArchiveTheme.colors
    val flagWord = if (category.flags.size == 1) flagWordSingular else flagWordPlural
    val subWord = if (category.items.size == 1) subFlagWordSingular else subFlagWordPlural

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleCategory)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = category.label,
                        style = TextStyle(
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = colors.onSurface
                        )
                    )
                    Text(
                        text = "${category.flags.size} $flagWord · ${category.items.size} $subWord",
                        style = TextStyle(
                            fontFamily = DmSansFontFamily,
                            fontSize = 12.sp,
                            color = colors.onSurfaceVariant
                        )
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onCopyCategory),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_lucide_copy),
                        contentDescription = copyCategoryDesc,
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Icon(
                    painter = painterResource(
                        id = if (expanded) R.drawable.ic_lucide_chevron_up else R.drawable.ic_lucide_chevron_down
                    ),
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }

            ExpandableDrawer(expanded = expanded) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    val page = category.flags.take(visibleLimit)
                    page.forEach { flag ->
                        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
                        val flagKey = "${category.id.name}::${flag.configId}"
                        val isFlagOpen = forceExpandFlags || (expandedFlags[flagKey] == true)
                        FlagGroupRow(
                            flag = flag,
                            expanded = isFlagOpen,
                            subFlagWordSingular = subFlagWordSingular,
                            subFlagWordPlural = subFlagWordPlural,
                            paramLabel = paramLabel,
                            copyFlagDesc = copyFlagDesc,
                            onToggle = { onToggleFlag(flagKey) },
                            onCopyFlag = { onCopyFlag(flag) },
                            onCopySubFlag = onCopySubFlag
                        )
                    }
                    if (category.flags.size > visibleLimit) {
                        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onShowMore)
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$showMoreLabel (${category.flags.size - visibleLimit} $remainingLabel)",
                                style = TextStyle(
                                    fontFamily = DmSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp,
                                    color = colors.primary
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FlagGroupRow(
    flag: AnalysedFlagGroup,
    expanded: Boolean,
    subFlagWordSingular: String,
    subFlagWordPlural: String,
    paramLabel: String,
    copyFlagDesc: String,
    onToggle: () -> Unit,
    onCopyFlag: () -> Unit,
    onCopySubFlag: (String) -> Unit
) {
    val colors = InstaArchiveTheme.colors
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (expanded) colors.bg.copy(alpha = 0.6f) else colors.surface)
                .clickable(onClick = onToggle)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                painter = painterResource(
                    id = if (expanded) R.drawable.ic_lucide_chevron_down else R.drawable.ic_lucide_chevron_right
                ),
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = flag.universe,
                    style = TextStyle(
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.5.sp,
                        color = colors.onSurface
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                val sfWord = if (flag.subFlags.size == 1) subFlagWordSingular else subFlagWordPlural
                Text(
                    text = "#${flag.configId} · ${flag.subFlags.size} $sfWord",
                    style = TextStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = colors.onSurfaceVariant
                    )
                )
            }
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onCopyFlag),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_lucide_copy),
                    contentDescription = copyFlagDesc,
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        ExpandableDrawer(expanded = expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.bg)
                    .padding(start = 36.dp, end = 14.dp, top = 6.dp, bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                flag.subFlags.forEach { sf ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.surface)
                            .border(1.dp, colors.outlineVariant, RoundedCornerShape(12.dp))
                            .clickable {
                                onCopySubFlag("${flag.universe} (${flag.configId}) -> ${sf.paramName} (${sf.paramId}) = ${sf.displayValue}")
                            }
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = sf.paramName,
                                style = TextStyle(
                                    fontFamily = DmSansFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.5.sp,
                                    color = colors.onSurface
                                ),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$paramLabel #${sf.paramId}",
                                style = TextStyle(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.5.sp,
                                    color = colors.onSurfaceVariant
                                )
                            )
                        }
                        val valueColor = when (sf.valueType) {
                            "boolean" -> if (sf.displayValue == "true") colors.success else colors.error
                            "number" -> colors.primary
                            else -> colors.onSurfaceVariant
                        }
                        MonoBadge(
                            text = sf.displayValue.take(28),
                            fg = valueColor,
                            bg = valueColor.copy(alpha = if (colors.isDark) 0.14f else 0.08f)
                        )
                    }
                }
            }
        }
    }
}

private fun formatFlagGroupForCopy(flag: AnalysedFlagGroup): String = buildString {
    appendLine("${flag.universe} (#${flag.configId})")
    flag.subFlags.forEach { sf ->
        appendLine("  - ${sf.paramName} (#${sf.paramId}) = ${sf.displayValue}")
    }
}.trimEnd()

private fun formatCategoryForCopy(cat: FlagCategoryGroup): String = buildString {
    appendLine("=== ${cat.label} (${cat.flags.size} flags, ${cat.items.size} sub-flags) ===")
    cat.flags.forEach { flag ->
        appendLine(formatFlagGroupForCopy(flag))
    }
}.trimEnd()
