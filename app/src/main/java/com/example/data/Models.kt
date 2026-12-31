package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val TOTAL_CHALLENGE_NUMBERS = 365
const val TOTAL_CHALLENGE_TARGET = 66795 // 365 * 366 / 2

@Keep
@IgnoreExtraProperties
data class SavingsEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val number: Long = 0L,
    val amount: Long = 0L,
    val cutDateDhaka: String = "",
    val cutMonthDhaka: String = "",
    val cutTimeLabel: String = "",
    val batchId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val numberInt: Int get() = number.toInt()
    val amountInt: Int get() = amount.toInt()
}

@Keep
@IgnoreExtraProperties
data class UserSettings(
    val userId: String = "",
    val backupEnabled: Boolean = true,
    val reminderEnabled: Boolean = false,
    val reminderHour: Long = 21L,
    val reminderMinute: Long = 0L,
    val themeMode: String = ThemeMode.LIGHT.value,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

enum class ThemeMode(val value: String) {
    LIGHT("light"),
    DARK("dark"),
    SYSTEM("system");

    companion object {
        fun fromRaw(raw: String?): ThemeMode =
            entries.firstOrNull { it.value == raw } ?: LIGHT
    }
}

enum class AppLanguage(val code: String) {
    ENGLISH("en"),
    BANGLA("bn");

    companion object {
        fun fromRaw(raw: String?): AppLanguage =
            entries.firstOrNull { it.code == raw } ?: ENGLISH
    }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class DailyBarPoint(
    val label: String,
    val amount: Int,
    val isHighlighted: Boolean = false
)

data class DashboardStats(
    val totalSaved: Int = 0,
    val targetAmount: Int = TOTAL_CHALLENGE_TARGET,
    val remainingAmount: Int = TOTAL_CHALLENGE_TARGET,
    val progressPercent: Float = 0f,
    val cutCount: Int = 0,
    val remainingCount: Int = TOTAL_CHALLENGE_NUMBERS,
    val savedThisMonth: Int = 0,
    val averageDeposit: Int = 0,
    val currentStreakDays: Int = 0,
    val breakdownBars: List<DailyBarPoint> = emptyList(),
    val smartTip: String = "",
    val cutMap: Map<Int, SavingsEntry> = emptyMap(),
    val sortedEntries: List<SavingsEntry> = emptyList()
)

sealed interface CutLookupResult {
    data class ExactMatch(val number: Int) : CutLookupResult
    data class SuggestedCombination(
        val requestedAmount: Int,
        val numbers: List<Int>,
        val reason: ComboReason
    ) : CutLookupResult
    data class Impossible(
        val requestedAmount: Int,
        val message: String,
        val nearestLower: Int? = null,
        val nearestHigher: Int? = null
    ) : CutLookupResult
    data class Invalid(val message: String) : CutLookupResult
}

enum class ComboReason {
    ALREADY_CUT,
    OVER_365
}

enum class NumberFilter {
    ALL,
    REMAINING,
    CUT
}

enum class HistoryFilter {
    ALL,
    THIS_MONTH,
    THIS_YEAR,
    CUSTOM
}

enum class NumberRange(val label: String, val start: Int, val end: Int) {
    R1_100("1–100", 1, 100),
    R101_200("101–200", 101, 200),
    R201_300("201–300", 201, 300),
    R301_365("301–365", 301, 365)
}

data class MonthGroup(
    val monthKey: String,
    val displayTitle: String,
    val totalAmount: Int,
    val entries: List<SavingsEntry>
)

data class PendingCutConfirmation(
    val requestedAmount: Int,
    val numbers: List<Int>,
    val isSuggestion: Boolean,
    val reason: ComboReason? = null
)

data class LocalPreferences(
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val backupEnabled: Boolean = true,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 21,
    val reminderMinute: Int = 0
)
