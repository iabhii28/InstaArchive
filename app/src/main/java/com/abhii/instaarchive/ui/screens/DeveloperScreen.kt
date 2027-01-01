package com.abhii.instaarchive.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.abhii.instaarchive.R
import com.abhii.instaarchive.ui.components.AppState
import com.abhii.instaarchive.ui.components.AssetAvatar
import com.abhii.instaarchive.ui.components.LocalHapticEnabled
import com.abhii.instaarchive.ui.components.M3GroupCard
import com.abhii.instaarchive.ui.components.M3GroupDivider
import com.abhii.instaarchive.ui.components.SectionHeader
import com.abhii.instaarchive.ui.components.performSoftHaptic
import com.abhii.instaarchive.ui.theme.DmSansFontFamily
import com.abhii.instaarchive.ui.theme.InstaArchiveTheme
import com.abhii.instaarchive.ui.theme.JetBrainsMonoFontFamily
import com.abhii.instaarchive.ui.theme.PlusJakartaSansFontFamily
import com.abhii.instaarchive.util.FileUtils

/** Exact port of src/views/DeveloperView.tsx */
@Composable
fun DeveloperScreen(appState: AppState) {
    val colors = InstaArchiveTheme.colors
    val t = appState.translations
    val dev = appState.appConfig.developer
    val context = LocalContext.current
    val view = LocalView.current
    val hapticEnabled = LocalHapticEnabled.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.outlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AssetAvatar(
                    assetPath = dev.avatar,
                    fallbackText = dev.name,
                    size = 96.dp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = dev.name,
                    style = TextStyle(
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = colors.onSurface
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = dev.handle,
                    style = TextStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 13.sp,
                        color = colors.primary
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = t.about.leadDeveloperBio,
                    style = TextStyle(
                        fontFamily = DmSansFontFamily,
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        color = colors.onSurfaceVariant
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(max = 380.dp)
                )
            }
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            SectionHeader(title = t.developer.socialMedia)
            M3GroupCard {
                DeveloperSocialRow(
                    name = "GitHub",
                    handle = dev.handle,
                    description = t.developer.githubSub,
                    iconRes = R.drawable.ic_lucide_code_2,
                    onClick = {
                        performSoftHaptic(view, hapticEnabled)
                        FileUtils.openExternalUrl(context, dev.githubUrl)
                    }
                )
                M3GroupDivider()
                DeveloperSocialRow(
                    name = "Telegram",
                    handle = dev.telegramHandle,
                    description = t.developer.telegramSub,
                    iconRes = R.drawable.ic_lucide_send,
                    onClick = {
                        performSoftHaptic(view, hapticEnabled)
                        FileUtils.openExternalUrl(context, dev.telegramUrl)
                    }
                )
            }
        }
    }
}

@Composable
private fun DeveloperSocialRow(
    name: String,
    handle: String,
    description: String,
    iconRes: Int,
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = name,
                    style = TextStyle(
                        fontFamily = DmSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp,
                        color = colors.onSurface
                    )
                )
                Text(
                    text = handle,
                    style = TextStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        color = colors.onSurfaceVariant
                    )
                )
            }
            Text(
                text = description,
                style = TextStyle(
                    fontFamily = DmSansFontFamily,
                    fontSize = 13.sp,
                    color = colors.onSurfaceVariant
                )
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
