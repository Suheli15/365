package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppStrings
import com.example.data.CutLookupResult
import com.example.data.DashboardStats
import com.example.data.DhakaTime
import com.example.data.SavingsCalculator
import com.example.ui.components.MosqueHorizonSilhouette
import com.example.ui.theme.DisplayLatinFontFamily
import com.example.ui.theme.TakaTheme

@Composable
fun MarkNumberScreen(
    stats: DashboardStats,
    strings: AppStrings,
    isMutating: Boolean,
    initialAmount: String = "",
    onBack: () -> Unit,
    onSubmitAmount: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    var amountText by remember { mutableStateOf(initialAmount) }

    val parsedAmount by remember(amountText) {
        derivedStateOf { amountText.toIntOrNull() ?: 0 }
    }

    val liveLookup by remember(parsedAmount, stats.cutMap) {
        derivedStateOf {
            if (parsedAmount > 0) SavingsCalculator.lookupAmount(parsedAmount, stats.cutMap.keys)
            else null
        }
    }

    val appendDigit: (String) -> Unit = { digit ->
        if (amountText.length < 5) {
            amountText = if (amountText == "0") digit else amountText + digit
        }
    }

    val backspace: () -> Unit = {
        if (amountText.isNotEmpty()) {
            amountText = amountText.dropLast(1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Deep Green Header Bar with Mosque Silhouette matching 03. Mark a Number
        Surface(
            color = TakaTheme.extra.headerGreen,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                MosqueHorizonSilhouette(
                    color = Color.White.copy(alpha = 0.14f),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .width(120.dp)
                        .height(54.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("mark_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = strings.markNumberTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp)
                .widthIn(max = 480.dp)
                .align(Alignment.CenterHorizontally),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = strings.enterOrChoose,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Big Display Amount Box matching 03. Mark a Number
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mark_amount_display"),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, TakaTheme.extra.border),
                shadowElevation = if (TakaTheme.extra.isDark) 0.dp else 1.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp, horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (amountText.isEmpty()) "0 ৳" else "${parsedAmount} ৳",
                        fontFamily = DisplayLatinFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 36.sp,
                        color = if (amountText.isEmpty()) TakaTheme.extra.textMuted
                        else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Live lookup status line
            val (statusText, statusColor) = when (val res = liveLookup) {
                is CutLookupResult.ExactMatch ->
                    strings.challengeNumberOf(res.number) to TakaTheme.extra.success
                is CutLookupResult.SuggestedCombination -> {
                    val comboStr = res.numbers.joinToString(" + ")
                    val text = if (res.numbers.size > 1 && parsedAmount <= 365) {
                        strings.alreadyCutCombo(parsedAmount, comboStr)
                    } else {
                        strings.over365Combo(comboStr)
                    }
                    text to TakaTheme.extra.warning
                }
                is CutLookupResult.Impossible -> res.message to MaterialTheme.colorScheme.error
                else -> strings.numbersLeft(stats.remainingCount) to MaterialTheme.colorScheme.onSurfaceVariant
            }
            Text(
                text = statusText,
                style = MaterialTheme.typography.bodySmall,
                color = statusColor,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Quick Preset Chips: 50, 100, 200, 300, 500
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(50, 100, 200, 300, 500).forEach { preset ->
                    val selected = parsedAmount == preset
                    Box(modifier = Modifier.weight(1f)) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { amountText = preset.toString() }
                                .testTag("preset_$preset"),
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) TakaTheme.extra.headerGreen else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (selected) TakaTheme.extra.headerGreen else TakaTheme.extra.border
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$preset",
                                    fontFamily = DisplayLatinFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 4.dp, y = (-4).dp)
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(TakaTheme.extra.success),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(10.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Divider with "or"
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = TakaTheme.extra.border)
                Text(
                    text = strings.orLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = TakaTheme.extra.textMuted,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = TakaTheme.extra.border)
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Custom 3x4 Numeric Keypad matching 03. Mark a Number
            val keyRows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9")
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                keyRows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        row.forEach { digit ->
                            KeypadButton(
                                label = digit,
                                onClick = { appendDigit(digit) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("key_$digit")
                            )
                        }
                    }
                }
                // Bottom Row: Backspace | 0 | Check Confirm
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 56.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = backspace)
                            .testTag("key_backspace"),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, TakaTheme.extra.border)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.Backspace,
                                contentDescription = "Backspace",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    KeypadButton(
                        label = "0",
                        onClick = { appendDigit("0") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("key_0")
                    )
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 56.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = !isMutating && parsedAmount > 0) {
                                onSubmitAmount(amountText)
                            }
                            .testTag("key_confirm"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (parsedAmount > 0) TakaTheme.extra.headerGreen else TakaTheme.extra.barInactive
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = strings.confirm,
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Primary Confirm & Save Button matching 03. Mark a Number
            Button(
                onClick = { onSubmitAmount(amountText) },
                enabled = !isMutating && parsedAmount > 0,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .testTag("cut_number_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TakaTheme.extra.headerGreen,
                    contentColor = Color.White
                )
            ) {
                if (isMutating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = strings.confirmAndSave,
                        style = MaterialTheme.typography.labelLarge,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Bottom preview line: "Marks #300 • New Balance 12,620 ৳"
            val previewNums = when (val res = liveLookup) {
                is CutLookupResult.ExactMatch -> "#${res.number}" to (stats.totalSaved + res.number)
                is CutLookupResult.SuggestedCombination ->
                    res.numbers.joinToString(" + ") to (stats.totalSaved + res.numbers.sum())
                else -> null
            }
            if (previewNums != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = TakaTheme.extra.success,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.marksPreview(previewNums.first, previewNums.second),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun KeypadButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, TakaTheme.extra.border)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(PaddingValues(vertical = 10.dp))
        ) {
            Text(
                text = label,
                fontFamily = DisplayLatinFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 22.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
