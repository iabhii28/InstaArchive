package com.abhii.instaarchive.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.abhii.instaarchive.data.AppRoute
import com.abhii.instaarchive.ui.components.AppState
import com.abhii.instaarchive.ui.components.AssetAvatar
import com.abhii.instaarchive.ui.components.LocalHapticEnabled
import com.abhii.instaarchive.ui.components.M3GroupCard
import com.abhii.instaarchive.ui.components.M3GroupDivider
import com.abhii.instaarchive.ui.components.M3SheetDrawer
import com.abhii.instaarchive.ui.components.SettingRowItem
import com.abhii.instaarchive.ui.components.performSoftHaptic
import com.abhii.instaarchive.ui.theme.DmSansFontFamily
import com.abhii.instaarchive.ui.theme.InstaArchiveTheme
import com.abhii.instaarchive.util.FileUtils

/** Exact port of src/views/AboutView.tsx */
@Composable
fun AboutScreen(
    appState: AppState,
    onNavigate: (AppRoute) -> Unit
) {
    val colors = InstaArchiveTheme.colors
    val t = appState.translations
    val dev = appState.appConfig.developer
    val context = LocalContext.current
    val view = LocalView.current
    val hapticEnabled = LocalHapticEnabled.current

    var donateOpen by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        M3GroupCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 76.dp)
                    .background(colors.surface)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AssetAvatar(
                    assetPath = dev.avatar,
                    fallbackText = dev.name,
                    size = 48.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = t.about.developer,
                        style = TextStyle(
                            fontFamily = DmSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = colors.onSurfaceVariant
                        )
                    )
                    Text(
                        text = dev.name,
                        style = TextStyle(
                            fontFamily = DmSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            color = colors.onSurface
                        )
                    )
                    Text(
                        text = t.about.leadDeveloperBio,
                        style = TextStyle(
                            fontFamily = DmSansFontFamily,
                            fontSize = 12.sp,
                            color = colors.onSurfaceVariant
                        )
                    )
                }
            }

            M3GroupDivider()
            SettingRowItem(
                title = t.about.developerProfile,
                subtitle = t.about.developerProfileSub,
                iconRes = R.drawable.ic_lucide_user,
                onClick = { onNavigate(AppRoute.DEVELOPER) }
            )
            M3GroupDivider()
            SettingRowItem(
                title = t.about.credits,
                subtitle = t.about.creditsSub,
                iconRes = R.drawable.ic_lucide_award,
                onClick = { onNavigate(AppRoute.CREDITS) }
            )
            M3GroupDivider()
            SettingRowItem(
                title = t.about.contributors,
                subtitle = t.about.contributorsSub,
                iconRes = R.drawable.ic_lucide_users,
                onClick = { onNavigate(AppRoute.CONTRIBUTORS) }
            )
            M3GroupDivider()
            SettingRowItem(
                title = t.about.donateUs,
                subtitle = t.about.donateUsSub,
                iconRes = R.drawable.ic_lucide_heart,
                onClick = { donateOpen = true }
            )
            M3GroupDivider()
            ExternalLinkRow(
                title = t.about.telegramChannel,
                subtitle = dev.telegramHandle,
                iconRes = R.drawable.ic_lucide_send,
                onClick = {
                    performSoftHaptic(view, hapticEnabled)
                    FileUtils.openExternalUrl(context, dev.telegramUrl)
                }
            )
            M3GroupDivider()
            ExternalLinkRow(
                title = t.about.sourceCode,
                subtitle = dev.sourceCodeLabel,
                iconRes = R.drawable.ic_lucide_code_2,
                onClick = {
                    performSoftHaptic(view, hapticEnabled)
                    FileUtils.openExternalUrl(context, dev.sourceCodeUrl)
                }
            )
        }
    }

    M3SheetDrawer(
        open = donateOpen,
        title = t.about.donateUs,
        onClose = { donateOpen = false }
    ) {
        Text(
            text = t.about.donateBody,
            style = TextStyle(
                fontFamily = DmSansFontFamily,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                color = colors.onSurfaceVariant
            )
        )
        Spacer(modifier = Modifier.height(20.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .height(44.dp)
                    .clip(CircleShape)
                    .clickable { donateOpen = false }
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = t.about.close,
                    style = TextStyle(
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        color = colors.onSurface
                    )
                )
            }
            Row(
                modifier = Modifier
                    .height(44.dp)
                    .clip(CircleShape)
                    .background(colors.primary)
                    .clickable {
                        performSoftHaptic(view, hapticEnabled)
                        donateOpen = false
                        FileUtils.openExternalUrl(context, dev.donateUrl)
                    }
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_lucide_heart),
                    contentDescription = null,
                    tint = colors.onPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = t.about.support,
                    style = TextStyle(
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = colors.onPrimary
                    )
                )
            }
        }
    }
}

@Composable
private fun ExternalLinkRow(
    title: String,
    subtitle: String,
    @DrawableRes iconRes: Int,
    onClick: () -> Unit
) {
    val colors = InstaArchiveTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .background(colors.surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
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
                text = title,
                style = TextStyle(
                    fontFamily = DmSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    color = colors.onSurface
                )
            )
            Text(
                text = subtitle,
                style = TextStyle(
                    fontFamily = DmSansFontFamily,
                    fontSize = 13.sp,
                    color = colors.onSurfaceVariant
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            painter = painterResource(id = R.drawable.ic_lucide_external_link),
            contentDescription = null,
            tint = colors.onSurfaceVariant.copy(alpha = 0.70f),
            modifier = Modifier.size(16.dp)
        )
    }
}
