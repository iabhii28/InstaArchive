package com.abhii.instaarchive.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abhii.instaarchive.R
import com.abhii.instaarchive.data.AppRoute
import com.abhii.instaarchive.data.TranslationDict
import com.abhii.instaarchive.ui.components.M3GroupCard
import com.abhii.instaarchive.ui.components.M3GroupDivider
import com.abhii.instaarchive.ui.components.FeatureRow
import com.abhii.instaarchive.ui.theme.InstaArchiveTheme
import com.abhii.instaarchive.ui.theme.PlusJakartaSansFontFamily

/** Exact port of src/views/ConvertView.tsx */
@Composable
fun ConvertScreen(
    t: TranslationDict,
    onNavigate: (AppRoute) -> Unit,
    isWideScreen: Boolean
) {
    val colors = InstaArchiveTheme.colors
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
            M3GroupCard {
                FeatureRow(
                    title = t.routes.ibackupToJson,
                    iconRes = R.drawable.ic_lucide_file_json_2,
                    onClick = { onNavigate(AppRoute.TOOL_IBACKUP_TO_JSON) }
                )
                M3GroupDivider()
                FeatureRow(
                    title = t.routes.jsonToIbackup,
                    iconRes = R.drawable.ic_lucide_file_code_2,
                    onClick = { onNavigate(AppRoute.TOOL_JSON_TO_IBACKUP) }
                )
            }

            M3GroupCard {
                FeatureRow(
                    title = t.routes.jsonToZip,
                    iconRes = R.drawable.ic_lucide_file_archive,
                    onClick = { onNavigate(AppRoute.TOOL_JSON_TO_ZIP) }
                )
                M3GroupDivider()
                FeatureRow(
                    title = t.routes.zipToJson,
                    iconRes = R.drawable.ic_lucide_folder_open,
                    onClick = { onNavigate(AppRoute.TOOL_ZIP_TO_JSON) }
                )
            }

            M3GroupCard {
                FeatureRow(
                    title = t.routes.jsonToAir,
                    iconRes = R.drawable.ic_lucide_file_code_2,
                    onClick = { onNavigate(AppRoute.TOOL_JSON_TO_AIR) }
                )
                M3GroupDivider()
                FeatureRow(
                    title = t.routes.airToJson,
                    iconRes = R.drawable.ic_lucide_file_json_2,
                    onClick = { onNavigate(AppRoute.TOOL_AIR_TO_JSON) }
                )
            }

            M3GroupCard {
                FeatureRow(
                    title = t.routes.eclipseConvert,
                    iconRes = R.drawable.ic_lucide_shield_check,
                    onClick = { onNavigate(AppRoute.TOOL_ECLIPSE_CONVERT) }
                )
            }
    }
}
