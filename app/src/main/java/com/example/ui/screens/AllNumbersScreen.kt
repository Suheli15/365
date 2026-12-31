package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppStrings
import com.example.data.DashboardStats
import com.example.data.NumberFilter
import com.example.data.NumberRange
import com.example.data.SavingsEntry
import com.example.data.TOTAL_CHALLENGE_NUMBERS
import com.example.ui.components.CutNumberCell
import com.example.ui.theme.DisplayLatinFontFamily
import com.example.ui.theme.TakaTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AllNumbersScreen(
    stats: DashboardStats,
    strings: AppStrings,
    onBack: () -> Unit,
    onQuickCutNumber: (Int) -> Unit,
    onSelectCutEntry: (SavingsEntry) -> Unit
) {
    BackHandler(onBack = onBack)

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(NumberFilter.ALL) }
    var selectedRange by remember { mutableStateOf<NumberRange?>(null) }

    val filteredNumbers by remember(stats.cutMap, searchQuery, selectedFilter, selectedRange) {
        derivedStateOf {
            val baseRange = selectedRange?.let { it.start..it.end } ?: 1..TOTAL_CHALLENGE_NUMBERS
            val q = searchQuery.trim()
            baseRange.filter { num ->
                val isCut = num in stats.cutMap
                val matchesFilter = when (selectedFilter) {
                    NumberFilter.ALL -> true
                    NumberFilter.REMAINING -> !isCut
                    NumberFilter.CUT -> isCut
                }
                val matchesSearch = q.isEmpty() || num.toString().contains(q)
                matchesFilter && matchesSearch
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Deep Green Header Bar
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
                    onClick = onBack,
                    modifier = Modifier.testTag("all_numbers_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.allNumbersTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    Text(
                        text = "${stats.cutCount} ${strings.legendSaved} • ${stats.remainingCount} ${strings.legendPending}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.16f),
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text(
                        text = "${filteredNumbers.size}",
                        fontFamily = DisplayLatinFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { raw -> searchQuery = raw.filter { it.isDigit() }.take(3) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("all_numbers_search_input"),
                placeholder = {
                    Text(
                        text = strings.searchNumberHint,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TakaTheme.extra.textMuted
                    )
                },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Outlined.Clear, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = TakaTheme.extra.border,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )

            Spacer(modifier = Modifier.height(6.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    NumberFilter.ALL to strings.filterAll,
                    NumberFilter.REMAINING to strings.filterRemaining,
                    NumberFilter.CUT to strings.filterCut
                ).forEach { (filter, label) ->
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
                            .testTag("filter_${filter.name.lowercase()}")
                    )
                }
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                item(key = "range_all") {
                    FilterChip(
                        selected = selectedRange == null,
                        onClick = { selectedRange = null },
                        label = {
                            Text("1–365", fontFamily = DisplayLatinFontFamily, fontSize = 12.sp)
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
                items(NumberRange.entries) { range ->
                    FilterChip(
                        selected = selectedRange == range,
                        onClick = {
                            selectedRange = if (selectedRange == range) null else range
                        },
                        label = {
                            Text(range.label, fontFamily = DisplayLatinFontFamily, fontSize = 12.sp)
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("range_${range.start}_${range.end}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            if (filteredNumbers.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = TakaTheme.extra.textMuted,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = strings.noMatches,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 56.dp),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(items = filteredNumbers, key = { it }) { num ->
                        val cutEntry = stats.cutMap[num]
                        CutNumberCell(
                            number = num,
                            isCut = cutEntry != null,
                            onClick = {
                                if (cutEntry != null) onSelectCutEntry(cutEntry)
                                else onQuickCutNumber(num)
                            }
                        )
                    }
                }
            }
        }
    }
}
