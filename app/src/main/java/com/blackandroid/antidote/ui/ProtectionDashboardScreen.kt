package com.blackandroid.antidote.ui

import android.content.res.Configuration
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun ProtectionDashboard(
    isAntidoteServiceEnabled: Boolean,
    isBlockUnknown: Boolean,
    isBlockSavedSeries: Boolean,
    isShowInLogs: Boolean,
    isHangupCall: Boolean,
    blockedCount: Int,
    onAntidoteServiceChanged: (Boolean) -> Unit,
    onBlockUnknownChanged: (Boolean) -> Unit,
    onBlockSavedSeriesChanged: (Boolean) -> Unit,
    onShowInLogsChanged: (Boolean) -> Unit,
    onHangupCallChanged: (Boolean) -> Unit
) {
    val bannerContainerColor = if (isAntidoteServiceEnabled) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
    val bannerContentColor = if (isAntidoteServiceEnabled) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
    val bannerTitle = if (isAntidoteServiceEnabled) "Protection Active" else "Protection Not Active"
    val bannerSubtitle = if (isAntidoteServiceEnabled) "Total $blockedCount spam calls intercepted" else "Turn on Antidote Service to start screening"

    val controlsAlpha = if (isAntidoteServiceEnabled) 1f else 0.4f
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        if (isLandscape) {
            // Landscape Mode: Left Pane Fixed (Master Switch & Status), Right Pane Scrollable (Call Screening List)
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Left Pane: Status & Master Control (Fixed / Non-scrolling)
                Column(
                    modifier = Modifier
                        .weight(0.4f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Master Service Switch Card (Top)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        tonalElevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Antidote Service",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Master call blocking switch",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                            Switch(
                                checked = isAntidoteServiceEnabled,
                                onCheckedChange = onAntidoteServiceChanged
                            )
                        }
                    }

                    // Status Banner Card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(32.dp),
                        color = bannerContainerColor,
                        tonalElevation = if (isAntidoteServiceEnabled) 6.dp else 0.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = bannerTitle,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = bannerContentColor
                                ),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = bannerSubtitle,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = bannerContentColor.copy(alpha = 0.8f)
                                ),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Right Pane: AI Call Screening Controls (Scrollable Vertical List)
                Column(
                    modifier = Modifier
                        .weight(0.6f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "AI Call Screening Controls",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )

                    SettingCard(
                        title = "Block Unknown Numbers",
                        subtitle = "Automatically reject private & unsaved callers",
                        checked = isBlockUnknown,
                        onChanged = onBlockUnknownChanged,
                        enabled = isAntidoteServiceEnabled,
                        alpha = controlsAlpha
                    )
                    SettingCard(
                        title = "Block Saved Series",
                        subtitle = "Block calls matching saved country codes/series",
                        checked = isBlockSavedSeries,
                        onChanged = onBlockSavedSeriesChanged,
                        enabled = isAntidoteServiceEnabled,
                        alpha = controlsAlpha
                    )
                    SettingCard(
                        title = "Show in Call Logs",
                        subtitle = "Keep rejected calls in device call history",
                        checked = isShowInLogs,
                        onChanged = onShowInLogsChanged,
                        enabled = isAntidoteServiceEnabled,
                        alpha = controlsAlpha
                    )
                    SettingCard(
                        title = "Instant Hangup / Busy Signal",
                        subtitle = "Instantly reject & hang up vs ring silently in background",
                        checked = isHangupCall,
                        onChanged = onHangupCallChanged,
                        enabled = isAntidoteServiceEnabled,
                        alpha = controlsAlpha
                    )
                }
            }
        } else {
            // Portrait Mode: Entire UI Scrollable
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Status Banner Card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(32.dp),
                        color = bannerContainerColor,
                        tonalElevation = if (isAntidoteServiceEnabled) 4.dp else 0.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = bannerTitle,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = bannerContentColor
                                    )
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = bannerSubtitle,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = bannerContentColor.copy(alpha = 0.8f)
                                    )
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(56.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Security,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                        }
                    }

                    // Master Service Switch Card (Top)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Antidote Service",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Master switch to enable/disable call blocking",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                            Switch(
                                checked = isAntidoteServiceEnabled,
                                onCheckedChange = onAntidoteServiceChanged
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "AI Call Screening Controls",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )

                    SettingCard(
                        title = "Block Unknown Numbers",
                        subtitle = "Automatically reject private & unsaved callers",
                        checked = isBlockUnknown,
                        onChanged = onBlockUnknownChanged,
                        enabled = isAntidoteServiceEnabled,
                        alpha = controlsAlpha
                    )
                    SettingCard(
                        title = "Block Saved Series",
                        subtitle = "Block calls matching saved country codes/series",
                        checked = isBlockSavedSeries,
                        onChanged = onBlockSavedSeriesChanged,
                        enabled = isAntidoteServiceEnabled,
                        alpha = controlsAlpha
                    )
                    SettingCard(
                        title = "Show in Call Logs",
                        subtitle = "Keep rejected calls in device call history",
                        checked = isShowInLogs,
                        onChanged = onShowInLogsChanged,
                        enabled = isAntidoteServiceEnabled,
                        alpha = controlsAlpha
                    )
                    SettingCard(
                        title = "Instant Hangup / Busy Signal",
                        subtitle = "Instantly reject & hang up vs ring silently in background",
                        checked = isHangupCall,
                        onChanged = onHangupCallChanged,
                        enabled = isAntidoteServiceEnabled,
                        alpha = controlsAlpha
                    )
                }
            }
        }
    }
}

@Composable
fun SettingCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    onChanged: (Boolean) -> Unit,
    enabled: Boolean,
    alpha: Float
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(alpha),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onChanged,
                enabled = enabled
            )
        }
    }
}
