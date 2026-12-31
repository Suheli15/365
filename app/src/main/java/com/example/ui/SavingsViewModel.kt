package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppLanguage
import com.example.data.CutLookupResult
import com.example.data.DashboardStats
import com.example.data.DhakaTime
import com.example.data.LocalPreferences
import com.example.data.PendingCutConfirmation
import com.example.data.PreferencesStore
import com.example.data.SavingsCalculator
import com.example.data.SavingsEntry
import com.example.data.SavingsRepository
import com.example.data.ThemeMode
import com.example.data.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiEvent {
    data class ShowMessage(val message: String, val undoNumbers: List<Int>? = null) : UiEvent
    data class ExportCsv(val fileName: String, val csvContent: String) : UiEvent
    data object CutCompleted : UiEvent
}

class SavingsViewModel(
    private val repository: SavingsRepository,
    private val preferencesStore: PreferencesStore,
    private val currentUserId: String
) : ViewModel() {

    private val _isMutating = MutableStateFlow(false)
    val isMutating: StateFlow<Boolean> = _isMutating.asStateFlow()

    private val _pendingCut = MutableStateFlow<PendingCutConfirmation?>(null)
    val pendingCut: StateFlow<PendingCutConfirmation?> = _pendingCut.asStateFlow()

    private val _lookupError = MutableStateFlow<CutLookupResult.Impossible?>(null)
    val lookupError: StateFlow<CutLookupResult.Impossible?> = _lookupError.asStateFlow()

    private val _lastCutNumbers = MutableStateFlow<List<Int>>(emptyList())
    val lastCutNumbers: StateFlow<List<Int>> = _lastCutNumbers.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    val localPrefs: StateFlow<LocalPreferences> = preferencesStore.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = LocalPreferences()
        )

    val statsState: StateFlow<UiState<DashboardStats>> = repository.observeEntries(currentUserId)
        .map<List<SavingsEntry>, UiState<DashboardStats>> { entries ->
            UiState.Success(SavingsCalculator.computeStats(entries))
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing savings entries", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Failed to load savings data."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    init {
        viewModelScope.launch {
            repository.observeSettings(currentUserId)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    Log.w(TAG, "Settings sync skipped", firestoreError ?: error)
                }
                .collect { remote ->
                    if (remote != null) {
                        preferencesStore.applyRemoteSettings(remote)
                    }
                }
        }
    }

    fun submitAmount(rawText: String) {
        val cleaned = rawText.trim().replace(",", "").replace("৳", "")
        val amount = cleaned.toIntOrNull()
        val isBangla = localPrefs.value.language == AppLanguage.BANGLA
        if (amount == null || amount <= 0) {
            _events.tryEmit(
                UiEvent.ShowMessage(
                    if (isBangla) "অনুগ্রহ করে সঠিক পরিমাণ টাকা লিখুন।"
                    else "Please enter a valid amount greater than 0."
                )
            )
            return
        }
        val currentStats = (statsState.value as? UiState.Success)?.data ?: return
        when (val result = SavingsCalculator.lookupAmount(amount, currentStats.cutMap.keys)) {
            is CutLookupResult.ExactMatch -> {
                _lookupError.value = null
                _pendingCut.value = PendingCutConfirmation(
                    requestedAmount = amount,
                    numbers = listOf(result.number),
                    isSuggestion = false
                )
            }
            is CutLookupResult.SuggestedCombination -> {
                _lookupError.value = null
                _pendingCut.value = PendingCutConfirmation(
                    requestedAmount = result.requestedAmount,
                    numbers = result.numbers,
                    isSuggestion = true,
                    reason = result.reason
                )
            }
            is CutLookupResult.Impossible -> {
                _lookupError.value = result
            }
            is CutLookupResult.Invalid -> {
                _events.tryEmit(UiEvent.ShowMessage(result.message))
            }
        }
    }

    fun requestCutSingleNumber(number: Int) {
        val currentStats = (statsState.value as? UiState.Success)?.data ?: return
        if (number !in 1..365 || number in currentStats.cutMap) return
        _pendingCut.value = PendingCutConfirmation(
            requestedAmount = number,
            numbers = listOf(number),
            isSuggestion = false
        )
    }

    fun dismissPendingCut() {
        _pendingCut.value = null
    }

    fun dismissLookupError() {
        _lookupError.value = null
    }

    fun confirmCut() {
        val pending = _pendingCut.value ?: return
        if (_isMutating.value) return
        _pendingCut.value = null
        _isMutating.value = true
        val isBangla = localPrefs.value.language == AppLanguage.BANGLA

        viewModelScope.launch {
            val result = repository.cutNumbers(currentUserId, pending.numbers)
            _isMutating.value = false
            result.onSuccess { cutNums ->
                _lastCutNumbers.value = cutNums
                val total = cutNums.sum()
                val label = if (isBangla) {
                    if (cutNums.size == 1) {
                        "নম্বর #${cutNums.first()} কেটে ${DhakaTime.formatTaka(total)} সংরক্ষিত হয়েছে।"
                    } else {
                        "${cutNums.joinToString(" + ")} কেটে মোট ${DhakaTime.formatTaka(total)} সংরক্ষিত হয়েছে।"
                    }
                } else {
                    if (cutNums.size == 1) {
                        "Marked #${cutNums.first()} • Saved ${DhakaTime.formatTaka(total)}"
                    } else {
                        "Marked ${cutNums.joinToString(" + ")} • Saved ${DhakaTime.formatTaka(total)}"
                    }
                }
                _events.tryEmit(UiEvent.ShowMessage(label, undoNumbers = cutNums))
                _events.tryEmit(UiEvent.CutCompleted)
            }.onFailure { error ->
                _events.tryEmit(
                    UiEvent.ShowMessage(error.localizedMessage ?: "Failed to save entry.")
                )
            }
        }
    }

    fun undoNumbers(numbers: List<Int>) {
        if (numbers.isEmpty() || _isMutating.value) return
        _isMutating.value = true
        val isBangla = localPrefs.value.language == AppLanguage.BANGLA
        viewModelScope.launch {
            val result = repository.deleteNumbers(currentUserId, numbers)
            _isMutating.value = false
            result.onSuccess {
                if (_lastCutNumbers.value == numbers) {
                    _lastCutNumbers.value = emptyList()
                }
                val msg = if (isBangla) {
                    "নম্বর ${numbers.joinToString(", ")} ফিরিয়ে আনা হয়েছে।"
                } else {
                    "Restored #${numbers.joinToString(", #")}"
                }
                _events.tryEmit(UiEvent.ShowMessage(msg))
            }.onFailure { error ->
                _events.tryEmit(
                    UiEvent.ShowMessage(error.localizedMessage ?: "Failed to restore entry.")
                )
            }
        }
    }

    fun deleteEntry(entry: SavingsEntry) {
        undoNumbers(listOf(entry.numberInt))
    }

    fun resetAllData() {
        if (_isMutating.value) return
        _isMutating.value = true
        val isBangla = localPrefs.value.language == AppLanguage.BANGLA
        viewModelScope.launch {
            val result = repository.resetAllEntries(currentUserId)
            _isMutating.value = false
            result.onSuccess {
                _lastCutNumbers.value = emptyList()
                _events.tryEmit(
                    UiEvent.ShowMessage(
                        if (isBangla) "সব ডেটা রিসেট করা হয়েছে।"
                        else "All savings data has been reset."
                    )
                )
            }.onFailure { error ->
                _events.tryEmit(
                    UiEvent.ShowMessage(error.localizedMessage ?: "Failed to reset data.")
                )
            }
        }
    }

    fun requestCsvExport() {
        val entries = (statsState.value as? UiState.Success)?.data?.sortedEntries ?: emptyList()
        val isBangla = localPrefs.value.language == AppLanguage.BANGLA
        if (entries.isEmpty()) {
            _events.tryEmit(
                UiEvent.ShowMessage(
                    if (isBangla) "ডাউনলোড করার মতো কোনো ইতিহাস নেই।"
                    else "No savings history to export yet."
                )
            )
            return
        }
        val dateKey = DhakaTime.currentDateKey()
        val csv = SavingsCalculator.buildCsvContent(entries)
        _events.tryEmit(UiEvent.ExportCsv("365-taka-challenge-$dateKey.csv", csv))
    }

    fun updateLanguage(language: AppLanguage) {
        viewModelScope.launch {
            preferencesStore.setLanguage(language)
        }
    }

    fun updateThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            preferencesStore.setThemeMode(mode)
            syncSettingsIfBackupOn(localPrefs.value.copy(themeMode = mode))
        }
    }

    fun updateBackupEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesStore.setBackupEnabled(enabled)
            val updated = localPrefs.value.copy(backupEnabled = enabled)
            val res = repository.upsertSettings(currentUserId, updated)
            if (res.isSuccess) {
                val isBangla = localPrefs.value.language == AppLanguage.BANGLA
                val msg = if (enabled) {
                    if (isBangla) "ক্লাউড ব্যাকআপ চালু হয়েছে।" else "Cloud backup enabled."
                } else {
                    if (isBangla) "ক্লাউড ব্যাকআপ বন্ধ হয়েছে।" else "Cloud backup paused."
                }
                _events.tryEmit(UiEvent.ShowMessage(msg))
            }
        }
    }

    fun updateReminder(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            preferencesStore.setReminder(enabled, hour, minute)
            syncSettingsIfBackupOn(
                localPrefs.value.copy(
                    reminderEnabled = enabled,
                    reminderHour = hour,
                    reminderMinute = minute
                )
            )
            val isBangla = localPrefs.value.language == AppLanguage.BANGLA
            val timeStr = DhakaTime.formatReminderTime(hour, minute)
            _events.tryEmit(
                UiEvent.ShowMessage(
                    if (enabled) {
                        if (isBangla) "দৈনিক রিমাইন্ডার: $timeStr" else "Daily reminder set for $timeStr"
                    } else {
                        if (isBangla) "রিমাইন্ডার বন্ধ করা হয়েছে।" else "Daily reminder turned off."
                    }
                )
            )
        }
    }

    private suspend fun syncSettingsIfBackupOn(prefs: LocalPreferences) {
        if (prefs.backupEnabled) {
            repository.upsertSettings(currentUserId, prefs)
        }
    }

    private companion object {
        const val TAG = "SavingsVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
