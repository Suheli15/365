package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppStrings
import com.example.data.ComboReason
import com.example.data.CutLookupResult
import com.example.data.DhakaTime
import com.example.data.PendingCutConfirmation
import com.example.data.SavingsEntry
import com.example.ui.theme.DisplayLatinFontFamily
import com.example.ui.theme.TakaTheme

@Composable
fun BankingCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = TakaTheme.extra.border,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    shadowElevation: Dp = if (TakaTheme.extra.isDark) 0.dp else 1.5.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = shadowElevation
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun ProgressRing(
    progressPercent: Float,
    completeLabel: String,
    modifier: Modifier = Modifier,
    size: Dp = 84.dp,
    strokeWidth: Dp = 8.dp,
    trackColor: Color = TakaTheme.extra.heroTrack,
    progressColor: Color = MaterialTheme.colorScheme.primary,
    textColor: Color = MaterialTheme.colorScheme.onSurface
) {
    val animatedSweep by animateFloatAsState(
        targetValue = (progressPercent.coerceIn(0f, 100f) / 100f) * 360f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "progress_ring_sweep"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            if (animatedSweep > 0.5f) {
                drawArc(
                    color = progressColor,
                    startAngle = -90f,
                    sweepAngle = animatedSweep,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = DhakaTime.formatPercent(progressPercent),
                color = textColor,
                fontFamily = DisplayLatinFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (size >= 110.dp) 22.sp else 15.sp,
                maxLines = 1
            )
            Text(
                text = completeLabel,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontFamily = DisplayLatinFontFamily,
                fontSize = if (size >= 110.dp) 12.sp else 10.sp,
                maxLines = 1
            )
        }
    }
}

/**
 * Tile matching reference Challenge Board: solid deep forest green with white check when saved,
 * soft sage neutral tile with crisp number when pending.
 */
@Composable
fun CutNumberCell(
    number: Int,
    isCut: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val extra = TakaTheme.extra
    val bgColor = if (isCut) MaterialTheme.colorScheme.primary else extra.pendingCellBg
    val borderColor = if (isCut) MaterialTheme.colorScheme.primary else Color.Transparent
    val textColor = if (isCut) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface

    Box(
        modifier = modifier
            .heightIn(min = if (compact) 48.dp else 50.dp)
            .clip(RoundedCornerShape(if (compact) 8.dp else 10.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(if (compact) 8.dp else 10.dp))
            .clickable(onClick = onClick)
            .testTag("number_cell_$number"),
        contentAlignment = Alignment.Center
    ) {
        if (isCut) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = "$number saved",
                tint = textColor,
                modifier = Modifier.size(if (compact) 16.dp else 18.dp)
            )
        } else {
            Text(
                text = "$number",
                fontFamily = DisplayLatinFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = if (compact) 12.sp else 13.sp,
                color = textColor,
                maxLines = 1
            )
        }
    }
}

@Composable
fun GoogleGLogo(modifier: Modifier = Modifier, size: Dp = 20.dp) {
    Canvas(modifier = modifier.size(size)) {
        val stroke = this.size.width * 0.19f
        val inset = stroke / 2f
        val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -45f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(stroke, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 45f,
            sweepAngle = 95f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(stroke, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 140f,
            sweepAngle = 80f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(stroke, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = 220f,
            sweepAngle = 98f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(stroke, cap = StrokeCap.Butt)
        )
        val barTop = (this.size.height - stroke) / 2f
        drawRect(
            color = Color(0xFF4285F4),
            topLeft = Offset(this.size.width * 0.5f, barTop),
            size = Size(this.size.width * 0.45f, stroke)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ConfirmCutDialog(
    pending: PendingCutConfirmation,
    strings: AppStrings,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val total = pending.numbers.sum()
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = if (pending.isSuggestion) Icons.Outlined.AutoAwesome else Icons.Outlined.Savings,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = if (pending.isSuggestion) strings.smartComboTitle else strings.confirmCutTitle,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                val explanation = if (strings.isBangla) {
                    when (pending.reason) {
                        ComboReason.ALREADY_CUT ->
                            "নম্বর ${pending.requestedAmount} ইতিমধ্যেই কাটা আছে। বাকি নম্বর দিয়ে ঠিক ${DhakaTime.formatTaka(total)} মিলাতে এই কম্বিনেশন প্রস্তাব করা হলো:"
                        ComboReason.OVER_365 ->
                            "365-এর বেশি টাকার জন্য সবচেয়ে কম ও বড় নম্বর দিয়ে ঠিক ${DhakaTime.formatTaka(total)} মিলাতে এই কম্বিনেশন প্রস্তাব করা হলো:"
                        null ->
                            "আপনি কি ${DhakaTime.formatTaka(total)} ব্যাংকে রেখে নম্বর #${pending.numbers.first()} কাটতে চান?"
                    }
                } else {
                    when (pending.reason) {
                        ComboReason.ALREADY_CUT ->
                            "Number #${pending.requestedAmount} is already marked. Here's the best combination to match ${DhakaTime.formatTaka(total)}:"
                        ComboReason.OVER_365 ->
                            "Amount exceeds 365. Here's the fewest & largest combination totaling ${DhakaTime.formatTaka(total)}:"
                        null ->
                            "Mark number #${pending.numbers.first()} and save ${DhakaTime.formatTaka(total)}?"
                    }
                }
                Text(
                    text = explanation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pending.numbers.forEach { num ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = TakaTheme.extra.successContainer,
                            border = BorderStroke(1.dp, TakaTheme.extra.success.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = DhakaTime.formatTaka(num),
                                fontFamily = DisplayLatinFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = TakaTheme.extra.success,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
                if (pending.isSuggestion) {
                    Text(
                        text = "${pending.numbers.joinToString(" + ")} = ${DhakaTime.formatTaka(total)}",
                        fontFamily = DisplayLatinFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_cut_button")
            ) {
                Text(strings.confirm)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(strings.cancel)
            }
        }
    )
}

@Composable
fun LookupImpossibleDialog(
    error: CutLookupResult.Impossible,
    strings: AppStrings,
    onPickAmount: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = TakaTheme.extra.warning
            )
        },
        title = {
            Text(
                text = if (strings.isBangla) "টাকাটি মিলানো যায়নি" else "Cannot Match Amount",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = error.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                error.nearestLower?.let { low ->
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onPickAmount(low)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text(
                            if (strings.isBangla) "কাছাকাছি কম: ${DhakaTime.formatTaka(low)}"
                            else "Nearest lower: ${DhakaTime.formatTaka(low)}"
                        )
                    }
                }
                error.nearestHigher?.let { high ->
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onPickAmount(high)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text(
                            if (strings.isBangla) "কাছাকাছি বেশি: ${DhakaTime.formatTaka(high)}"
                            else "Nearest higher: ${DhakaTime.formatTaka(high)}"
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(strings.close)
            }
        }
    )
}

@Composable
fun NumberDetailDialog(
    entry: SavingsEntry,
    strings: AppStrings,
    onDeleteRequest: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        },
        title = {
            Text(
                text = "${strings.numberPrefix}${entry.numberInt}",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Savings,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = DhakaTime.formatTaka(entry.amountInt),
                        fontFamily = DisplayLatinFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarToday,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = entry.cutTimeLabel.ifBlank { entry.cutDateDhaka },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "Asia/Dhaka",
                    style = MaterialTheme.typography.bodySmall,
                    color = TakaTheme.extra.textMuted
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(strings.close)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDeleteRequest,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("restore_number_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(strings.deleteLabel)
            }
        }
    )
}

@Composable
fun ConfirmDeleteEntryDialog(
    entry: SavingsEntry,
    strings: AppStrings,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error
            )
        },
        title = {
            Text(text = strings.deleteTitle, style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Text(
                text = if (strings.isBangla) {
                    "নম্বর #${entry.numberInt} (${DhakaTime.formatTaka(entry.amountInt)}) মুছে ফেললে এটি আবার বাকি তালিকায় ফিরে যাবে।"
                } else {
                    "Deleting #${entry.numberInt} (${DhakaTime.formatTaka(entry.amountInt)}) will restore it to your remaining board."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_delete_entry_button")
            ) {
                Text(strings.confirm)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(strings.cancel)
            }
        }
    )
}
