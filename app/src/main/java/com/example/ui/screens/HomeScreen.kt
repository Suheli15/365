package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppStrings
import com.example.data.DashboardStats
import com.example.data.DhakaTime
import com.example.data.SavingsEntry
import com.example.ui.components.BankingCard
import com.example.ui.components.CutNumberCell
import com.example.ui.components.MosqueHorizonSilhouette
import com.example.ui.components.ProgressRing
import com.example.ui.components.SavingsJarIllustration
import com.example.ui.theme.DisplayLatinFontFamily
import com.example.ui.theme.TakaTheme

@Composable
fun HomeScreen(
    stats: DashboardStats,
    strings: AppStrings,
    displayName: String?,
    userEmail: String?,
    backupEnabled: Boolean,
    onOpenAllNumbers: () -> Unit,
    onOpenSettings: () -> Unit,
    onQuickCutNumber: (Int) -> Unit,
    onSelectCutEntry: (SavingsEntry) -> Unit
) {
    val firstName = remember(displayName, userEmail) {
        displayName?.trim()?.split(" ")?.firstOrNull()?.takeIf { it.isNotBlank() }
            ?: userEmail?.substringBefore("@")?.takeIf { it.isNotBlank() }
            ?: if (strings.isBangla) "বন্ধু" else "Friend"
    }
    val avatarInitial = firstName.firstOrNull()?.uppercaseChar()?.toString() ?: "U"

    val animatedProgress by animateFloatAsState(
        targetValue = (stats.progressPercent / 100f).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "home_bar_anim"
    )

    val previewTopNumbers = remember { (1..18).toList() }
    val previewTailNumbers = remember { (360..365).toList() }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = 96.dp)
        ) {
            // Deep Forest Green Top App Bar matching 02. Home Dashboard
            item(key = "top_bar") {
                Surface(
                    color = TakaTheme.extra.headerGreen,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onOpenAllNumbers,
                            modifier = Modifier.testTag("home_menu_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Menu,
                                contentDescription = strings.viewAll,
                                tint = Color.White
                            )
                        }
                        SavingsJarIllustration(size = 28.dp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.appTitle,
                            fontFamily = DisplayLatinFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("home_bell_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = strings.notificationSettings,
                                tint = Color.White
                            )
                        }
                        Box(
                            modifier = Modifier
                                .padding(end = 6.dp)
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f))
                                .clickable(onClick = onOpenSettings)
                                .testTag("home_avatar_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = avatarInitial,
                                fontFamily = DisplayLatinFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Soft Sage Greeting Banner with Mosque Silhouette Horizon
            item(key = "greeting_hero") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    if (TakaTheme.extra.isDark) Color(0xFF13261E) else Color(0xFFE5EFE8),
                                    MaterialTheme.colorScheme.background
                                )
                            )
                        )
                        .height(142.dp)
                ) {
                    MosqueHorizonSilhouette(
                        color = if (TakaTheme.extra.isDark) {
                            Color(0xFF28553F).copy(alpha = 0.35f)
                        } else {
                            Color(0xFF8FB29F).copy(alpha = 0.38f)
                        },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .width(190.dp)
                            .height(106.dp)
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(start = 20.dp, end = 120.dp, top = 20.dp)
                    ) {
                        Text(
                            text = "${strings.greeting}\n$firstName!",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            lineHeight = 29.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = strings.greetingSub,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Overlapping Floating Summary Card matching 02. Home Dashboard
            item(key = "floating_summary") {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .offset(y = (-22).dp)
                ) {
                    BankingCard(
                        contentPadding = PaddingValues(18.dp),
                        shadowElevation = if (TakaTheme.extra.isDark) 0.dp else 4.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ProgressRing(
                                progressPercent = stats.progressPercent,
                                completeLabel = strings.complete,
                                size = 84.dp,
                                strokeWidth = 8.dp
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = strings.saved,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = DhakaTime.formatTaka(stats.totalSaved),
                                            fontFamily = DisplayLatinFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = strings.remaining,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = DhakaTime.formatTaka(stats.remainingAmount),
                                            fontFamily = DisplayLatinFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                LinearProgressIndicator(
                                    progress = { animatedProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(CircleShape),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = TakaTheme.extra.heroTrack
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = strings.numbersLeft(stats.remainingCount),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Icon(
                                        imageVector = if (backupEnabled) Icons.Outlined.CloudDone else Icons.Outlined.CloudOff,
                                        contentDescription = if (backupEnabled) "Backup active" else "Backup off",
                                        tint = if (backupEnabled) TakaTheme.extra.success else TakaTheme.extra.warning,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Warm Cream Streak Banner Pill matching 02. Home Dashboard
            item(key = "streak_banner") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .offset(y = (-8).dp),
                    shape = RoundedCornerShape(14.dp),
                    color = TakaTheme.extra.goldContainer,
                    border = BorderStroke(1.dp, TakaTheme.extra.gold.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = null,
                            tint = Color(0xFFD96B27),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.streakBanner(stats.currentStreakDays),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Challenge Board Card matching 02. Home Dashboard
            item(key = "challenge_board") {
                BankingCard(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(top = 6.dp),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = null,
                                tint = TakaTheme.extra.gold,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.challengeBoard,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        TextButton(
                            onClick = onOpenAllNumbers,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("open_all_numbers_button")
                        ) {
                            Text(
                                text = strings.viewAll,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // 6-column tactile grid keeping 48dp accessible touch targets
                    previewTopNumbers.chunked(6).forEachIndexed { idx, rowNums ->
                        if (idx > 0) Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowNums.forEach { num ->
                                val cutEntry = stats.cutMap[num]
                                CutNumberCell(
                                    number = num,
                                    isCut = cutEntry != null,
                                    compact = true,
                                    onClick = {
                                        if (cutEntry != null) onSelectCutEntry(cutEntry)
                                        else onQuickCutNumber(num)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Ellipsis separator row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "•   •   •",
                            color = TakaTheme.extra.textMuted,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Tail row 360..365
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        previewTailNumbers.forEach { num ->
                            val cutEntry = stats.cutMap[num]
                            CutNumberCell(
                                number = num,
                                isCut = cutEntry != null,
                                compact = true,
                                onClick = {
                                    if (cutEntry != null) onSelectCutEntry(cutEntry)
                                    else onQuickCutNumber(num)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Legend Row: Saved / Pending
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.legendSaved,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(TakaTheme.extra.pendingCellBg)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.legendPending,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Smart Suggestion strip below board
            item(key = "smart_tip_card") {
                BankingCard(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(top = 12.dp),
                    containerColor = TakaTheme.extra.surfaceSubtle,
                    borderColor = TakaTheme.extra.border,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Text(
                        text = if (strings.isBangla) stats.smartTip else {
                            val largest = (365 downTo 1).firstOrNull { it !in stats.cutMap }
                            if (largest != null) {
                                "Smart tip: Mark larger numbers early to ease pressure later (next top target: ${DhakaTime.formatTaka(largest)})."
                            } else {
                                "Congratulations! All 365 numbers completed."
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
