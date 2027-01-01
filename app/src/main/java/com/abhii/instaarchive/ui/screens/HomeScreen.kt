package com.abhii.instaarchive.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abhii.instaarchive.R
import com.abhii.instaarchive.data.AppRoute
import com.abhii.instaarchive.data.TranslationDict
import com.abhii.instaarchive.ui.components.FeatureRow
import com.abhii.instaarchive.ui.components.M3GroupCard
import com.abhii.instaarchive.ui.components.M3GroupDivider
import com.abhii.instaarchive.ui.theme.InstaArchiveTheme
import com.abhii.instaarchive.ui.theme.PlusJakartaSansFontFamily

private data class HomeToolItem(
    val key: String,
    val title: String,
    @DrawableRes val iconRes: Int,
    val route: AppRoute
)

/** Exact native port of src/views/HomeView.tsx */
@Composable
fun HomeScreen(
    t: TranslationDict,
    onNavigate: (AppRoute) -> Unit
) {
    val colors = InstaArchiveTheme.colors
    val tools = listOf(
        HomeToolItem("improve_size", t.routes.improveSize, R.drawable.ic_lucide_bar_chart_3, AppRoute.TOOL_IMPROVE_SIZE),
        HomeToolItem("compare_backup", t.routes.compare, R.drawable.ic_lucide_git_compare_arrows, AppRoute.TOOL_COMPARE),
        HomeToolItem("merge_backup", t.routes.merge, R.drawable.ic_lucide_layers, AppRoute.TOOL_MERGE),
        HomeToolItem("json_creator", t.routes.jsonCreator, R.drawable.ic_lucide_file_plus_2, AppRoute.TOOL_JSON_CREATOR),
        HomeToolItem("flag_analyser", t.routes.flagAnalyser, R.drawable.ic_lucide_scan_search, AppRoute.TOOL_FLAG_ANALYSER),
        HomeToolItem("compare_mapping", t.routes.compareMapping, R.drawable.ic_lucide_git_compare, AppRoute.TOOL_MAPPING_COMPARE)
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        M3GroupCard {
            tools.forEachIndexed { index, tool ->
                FeatureRow(
                    title = tool.title,
                    iconRes = tool.iconRes,
                    onClick = { onNavigate(tool.route) }
                )
                if (index < tools.lastIndex) {
                    M3GroupDivider()
                }
            }
        }
    }
}
