package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.AppStrings
import com.example.data.DashboardStats
import com.example.data.DhakaTime
import com.example.data.HistoryFilter
import com.example.data.SavingsEntry
import com.example.data.TOTAL_CHALLENGE_NUMBERS
import com.example.ui.components.BankingCard
import com.example.ui.theme.DisplayLatinFontFamily
import com.example.ui.theme.TakaTheme

@Composable
fun HistoryScreen(
    stats: DashboardStats,
    strings: AppStrings,
    language: AppLanguage,
    onBack: () -> Unit,
    onExportCsv: () -> Unit,
    onSelectCutEntry: (SavingsEntry) -> Unit,
    onDeleteEntryRequest: (SavingsEntry) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(HistoryFilter.ALL) }
    var selectedCustomMonth by remember { mutableStateOf<String?>(null) }

    val availableMonths by remember(stats.sortedEntries) {
        derivedStateOf {
            stats.sortedEntries.mapNotNull { it.cutMonthDhaka.takeIf { m -> m.length == 7 } }
                .distinct()
                .sortedDescending()
        }
    }

    val filteredEntries by remember(
        stats.sortedEntries,
        searchQuery,
        selectedFilter,
        selectedCustomMonth
    ) {
        derivedStateOf {
            val curMonth = DhakaTime.currentMonthKey()
            val curYear = DhakaTime.currentYearKey()
            val q = searchQuery.trim().lowercase()
            stats.sortedEntries.filter { entry ->
                val matchesFilter = when (selectedFilter) {
                    HistoryFilter.ALL -> true
                    HistoryFilter.THIS_MONTH -> entry.cutMonthDhaka == curMonth
                    HistoryFilter.THIS_YEAR -> entry.cutDateDhaka.startsWith(curYear)
                    HistoryFilter.CUSTOM ->
                        selectedCustomMonth == null || entry.cutMonthDhaka == selectedCustomMonth
                }
                val matchesSearch = if (q.isEmpty()) true else {
                    entry.numberInt.toString().contains(q) ||
                        entry.cutDateDhaka.contains(q) ||
                        entry.cutTimeLabel.lowercase().contains(q)
                }
                matchesFilter && matchesSearch
            }
        }
    }

    val filteredTotal = remember(filteredEntries) { filteredEntries.sumOf { it.amountInt } }

    Column(modifier = Modifier.fillMaxSize()) {
        // Deep Green Header Bar matching 05. History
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
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = strings.historyTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onExportCsv,
                    modifier = Modifier.testTag("history_export_csv_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarMonth,
                        contentDescription = strings.downloadCsv,
                        tint = Color.White
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Search box
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("history_search_input"),
                placeholder = {
                    Text(
                        text = strings.searchTransactions,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TakaTheme.extra.textMuted
                    )
                },
                leadingIcon = {
                    Icon(Icons.Outlined.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Outlined.Clear, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = TakaTheme.extra.border,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Filter Pills: All | This Month | This Year | Custom
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val filterItems = listOf(
                    HistoryFilter.ALL to strings.filterAll,
                    HistoryFilter.THIS_MONTH to strings.filterThisMonth,
                    HistoryFilter.THIS_YEAR to strings.filterThisYear,
                    HistoryFilter.CUSTOM to strings.filterCustom
                )
                items(filterItems) { (filter, label) ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(label) },
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TakaTheme.extra.headerGreen,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("history_filter_${filter.name.lowercase()}")
                    )
                }
            }

            if (selectedFilter == HistoryFilter.CUSTOM && availableMonths.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(availableMonths) { m ->
                        FilterChip(
                            selected = selectedCustomMonth == m,
                            onClick = {
                                selectedCustomMonth = if (selectedCustomMonth == m) null else m
                            },
                            label = { Text(DhakaTime.formatMonthTitle(m, language)) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (filteredEntries.isEmpty()) {
                BankingCard(
                    modifier = Modifier.padding(top = 12.dp),
                    contentPadding = PaddingValues(28.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (stats.sortedEntries.isEmpty()) strings.emptyHistory else strings.noMatches,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    item(key = "history_rows_card") {
                        BankingCard(contentPadding = PaddingValues(vertical = 4.dp)) {
                            filteredEntries.forEachIndexed { idx, entry ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSelectCutEntry(entry) }
                                        .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${strings.numberPrefix}${entry.numberInt}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = strings.marked,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = DhakaTime.formatTaka(entry.amountInt),
                                            fontFamily = DisplayLatinFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = DhakaTime.formatShortDateLabel(entry.cutDateDhaka, language),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteEntryRequest(entry) },
                                        modifier = Modifier.testTag("delete_history_${entry.numberInt}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = strings.deleteLabel,
                                            tint = TakaTheme.extra.textMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                if (idx < filteredEntries.lastIndex) {
                                    HorizontalDivider(
                                        color = TakaTheme.extra.border,
                                        modifier = Modifier.padding(horizontal = 14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sticky Summary Footer Bar matching 05. History
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 0.dp),
            color = TakaTheme.extra.surfaceSubtle,
            border = BorderStroke(1.dp, TakaTheme.extra.border)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = strings.totalSaved,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = DhakaTime.formatTaka(filteredTotal),
                        fontFamily = DisplayLatinFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${stats.cutCount} / $TOTAL_CHALLENGE_NUMBERS",
                        fontFamily = DisplayLatinFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = strings.daysCompleted,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
