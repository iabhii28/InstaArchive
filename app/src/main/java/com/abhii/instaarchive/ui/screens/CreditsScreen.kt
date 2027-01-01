package com.abhii.instaarchive.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abhii.instaarchive.R
import com.abhii.instaarchive.ui.components.AppState
import com.abhii.instaarchive.ui.components.LocalHapticEnabled
import com.abhii.instaarchive.ui.components.M3GroupCard
import com.abhii.instaarchive.ui.components.M3GroupDivider
import com.abhii.instaarchive.ui.components.ScreenIntroText
import com.abhii.instaarchive.ui.components.performSoftHaptic
import com.abhii.instaarchive.ui.theme.DmSansFontFamily
import com.abhii.instaarchive.ui.theme.InstaArchiveTheme
import com.abhii.instaarchive.util.FileUtils

/** Exact port of src/views/CreditsView.tsx */
@Composable
fun CreditsScreen(appState: AppState) {
    val colors = InstaArchiveTheme.colors
    val t = appState.translations
    val context = LocalContext.current
    val view = LocalView.current
    val hapticEnabled = LocalHapticEnabled.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ScreenIntroText(text = t.credits.intro)

        M3GroupCard {
            appState.appConfig.credits.forEachIndexed { idx, item ->
                if (idx > 0) M3GroupDivider()
                val iconRes = when (item.id) {
                    "instafel" -> R.drawable.ic_lucide_file_json_2
                    "instaprime" -> R.drawable.ic_lucide_file_archive
                    "instaair" -> R.drawable.ic_lucide_file_code_2
                    else -> R.drawable.ic_lucide_shield_check
                }
                val roleText = item.role ?: when (item.id) {
                    "instafel" -> t.credits.instafelRole
                    "instaprime" -> t.credits.instaprimeRole
                    "instaair" -> t.credits.instaairRole
                    "eclipse2" -> t.credits.eclipse2Role
                    else -> ""
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 68.dp)
                        .background(colors.surface)
                        .clickable {
                            performSoftHaptic(view, hapticEnabled)
                            FileUtils.openExternalUrl(context, item.url)
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(32.dp), contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(id = iconRes),
                            contentDescription = null,
                            tint = colors.onSurface,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            style = TextStyle(
                                fontFamily = DmSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                color = colors.onSurface
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (roleText.isNotEmpty()) {
                            Text(
                                text = roleText,
                                style = TextStyle(
                                    fontFamily = DmSansFontFamily,
                                    fontSize = 13.sp,
                                    color = colors.onSurfaceVariant
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Icon(
                        painter = painterResource(id = R.drawable.ic_lucide_external_link),
                        contentDescription = null,
                        tint = colors.onSurfaceVariant.copy(alpha = 0.70f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
