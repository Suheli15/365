package com.example.ui

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.auth.attemptAutoSignIn
import com.example.auth.performSignOut
import com.example.data.AppLanguage
import com.example.data.DashboardStats
import com.example.data.PreferencesStore
import com.example.data.SavingsEntry
import com.example.data.SavingsRepository
import com.example.data.ThemeMode
import com.example.data.UiState
import com.example.data.stringsFor
import com.example.ui.components.ConfirmCutDialog
import com.example.ui.components.ConfirmDeleteEntryDialog
import com.example.ui.components.LookupImpossibleDialog
import com.example.ui.components.NumberDetailDialog
import com.example.ui.screens.AllNumbersScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MarkNumberScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.theme.TakaTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

enum class AppTab(
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME(Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    STATS(Icons.Filled.BarChart, Icons.Outlined.BarChart, "nav_stats"),
    HISTORY(Icons.Filled.History, Icons.Outlined.History, "nav_history"),
    SETTINGS(Icons.Filled.Settings, Icons.Outlined.Settings, "nav_settings")
}

@Composable
fun MainApp(
    preferencesStore: PreferencesStore,
    language: AppLanguage,
    isDarkTheme: Boolean,
    onSelectLanguageFromAuth: (AppLanguage) -> Unit,
    onToggleThemeFromAuth: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (Firebase.auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            language = language,
            isDarkTheme = isDarkTheme,
            onSelectLanguage = onSelectLanguageFromAuth,
            onToggleTheme = onToggleThemeFromAuth,
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        key(user.uid) {
            AuthenticatedApp(
                user = user,
                preferencesStore = preferencesStore,
                onSignOut = {
                    performSignOut(
                        credentialManager = credentialManager,
                        scope = scope,
                        onSignOutComplete = { currentUser = null }
                    )
                }
            )
        }
    }
}

@Composable
private fun AuthenticatedApp(
    user: FirebaseUser,
    preferencesStore: PreferencesStore,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val viewModel: SavingsViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                SavingsViewModel(
                    repository = SavingsRepository(db),
                    preferencesStore = preferencesStore,
                    currentUserId = user.uid
                )
            }
        }
    )

    val statsState by viewModel.statsState.collectAsStateWithLifecycle()
    val prefs by viewModel.localPrefs.collectAsStateWithLifecycle()
    val isMutating by viewModel.isMutating.collectAsStateWithLifecycle()
    val pendingCut by viewModel.pendingCut.collectAsStateWithLifecycle()
    val lookupError by viewModel.lookupError.collectAsStateWithLifecycle()
    val strings = remember(prefs.language) { stringsFor(prefs.language) }

    var currentTab by remember { mutableStateOf(AppTab.HOME) }
    var showAllNumbers by remember { mutableStateOf(false) }
    var showMarkNumber by remember { mutableStateOf(false) }
    var detailEntry by remember { mutableStateOf<SavingsEntry?>(null) }
    var pendingDeleteEntry by remember { mutableStateOf<SavingsEntry?>(null) }
    var pendingCsvContent by remember { mutableStateOf<String?>(null) }

    val csvSaverLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        val content = pendingCsvContent
        pendingCsvContent = null
        if (uri != null && content != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(content.toByteArray(Charsets.UTF_8))
                }
                Toast.makeText(
                    context,
                    if (strings.isBangla) "CSV সংরক্ষিত হয়েছে।" else "CSV file saved.",
                    Toast.LENGTH_SHORT
                ).show()
            } catch (_: Exception) {
                Toast.makeText(
                    context,
                    if (strings.isBangla) "CSV সংরক্ষণ করা যায়নি।" else "Failed to save CSV.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.ShowMessage -> {
                    val result = snackbarHostState.showSnackbar(
                        message = event.message,
                        actionLabel = if (event.undoNumbers != null) strings.undo else null,
                        duration = if (event.undoNumbers != null) SnackbarDuration.Long else SnackbarDuration.Short
                    )
                    if (result == SnackbarResult.ActionPerformed && event.undoNumbers != null) {
                        viewModel.undoNumbers(event.undoNumbers)
                    }
                }
                is UiEvent.ExportCsv -> {
                    pendingCsvContent = event.csvContent
                    csvSaverLauncher.launch(event.fileName)
                }
                is UiEvent.CutCompleted -> {
                    showMarkNumber = false
                }
            }
        }
    }

    val isFullSubscreen = showAllNumbers || showMarkNumber

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.navigationBarsPadding()
                )
            },
            bottomBar = {
                if (!useRail && !isFullSubscreen) {
                    BottomBarWithCenterFab(
                        currentTab = currentTab,
                        strings = strings,
                        onSelectTab = { currentTab = it },
                        onFabClick = { showMarkNumber = true }
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.navigationBarsPadding(),
                        header = {
                            FloatingActionButton(
                                onClick = { showMarkNumber = true },
                                containerColor = TakaTheme.extra.headerGreen,
                                contentColor = Color.White,
                                shape = CircleShape,
                                modifier = Modifier
                                    .padding(top = 12.dp)
                                    .testTag("fab_mark_number")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = strings.markNumberTitle)
                            }
                        }
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab && !isFullSubscreen
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    showAllNumbers = false
                                    showMarkNumber = false
                                    currentTab = tab
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tabLabel(tab, strings)
                                    )
                                },
                                label = { Text(tabLabel(tab, strings)) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .background(TakaTheme.extra.headerGreen)
                        .statusBarsPadding()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    when (val state = statsState) {
                        is UiState.Loading -> {
                            Column(
                                modifier = Modifier.align(Alignment.Center),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                Text(
                                    text = if (strings.isBangla) "হিসাব লোড হচ্ছে..." else "Loading your savings...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        is UiState.Error -> {
                            Column(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = if (strings.isBangla) "ডেটা লোড করা যায়নি" else "Failed to load data",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.error
                                )
                                Text(
                                    text = state.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(onClick = onSignOut) {
                                    Text(strings.logout)
                                }
                            }
                        }
                        is UiState.Success -> {
                            val stats: DashboardStats = state.data
                            when {
                                showMarkNumber -> MarkNumberScreen(
                                    stats = stats,
                                    strings = strings,
                                    isMutating = isMutating,
                                    onBack = { showMarkNumber = false },
                                    onSubmitAmount = { viewModel.submitAmount(it) }
                                )
                                showAllNumbers -> AllNumbersScreen(
                                    stats = stats,
                                    strings = strings,
                                    onBack = { showAllNumbers = false },
                                    onQuickCutNumber = { viewModel.requestCutSingleNumber(it) },
                                    onSelectCutEntry = { detailEntry = it }
                                )
                                else -> when (currentTab) {
                                    AppTab.HOME -> HomeScreen(
                                        stats = stats,
                                        strings = strings,
                                        displayName = user.displayName,
                                        userEmail = user.email,
                                        backupEnabled = prefs.backupEnabled,
                                        onOpenAllNumbers = { showAllNumbers = true },
                                        onOpenSettings = { currentTab = AppTab.SETTINGS },
                                        onQuickCutNumber = { viewModel.requestCutSingleNumber(it) },
                                        onSelectCutEntry = { detailEntry = it }
                                    )
                                    AppTab.STATS -> StatsScreen(
                                        stats = stats,
                                        strings = strings,
                                        onBack = { currentTab = AppTab.HOME },
                                        onExportCsv = { viewModel.requestCsvExport() }
                                    )
                                    AppTab.HISTORY -> HistoryScreen(
                                        stats = stats,
                                        strings = strings,
                                        language = prefs.language,
                                        onBack = { currentTab = AppTab.HOME },
                                        onExportCsv = { viewModel.requestCsvExport() },
                                        onSelectCutEntry = { detailEntry = it },
                                        onDeleteEntryRequest = { pendingDeleteEntry = it }
                                    )
                                    AppTab.SETTINGS -> SettingsScreen(
                                        displayName = user.displayName,
                                        email = user.email,
                                        cutCount = stats.cutCount,
                                        prefs = prefs,
                                        strings = strings,
                                        onUpdateTheme = { mode: ThemeMode -> viewModel.updateThemeMode(mode) },
                                        onUpdateLanguage = { lang: AppLanguage -> viewModel.updateLanguage(lang) },
                                        onUpdateBackup = { viewModel.updateBackupEnabled(it) },
                                        onUpdateReminder = { enabled, hour, minute ->
                                            viewModel.updateReminder(enabled, hour, minute)
                                        },
                                        onExportCsv = { viewModel.requestCsvExport() },
                                        onSignOut = onSignOut,
                                        onResetAllData = { viewModel.resetAllData() }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingCut?.let { pending ->
        ConfirmCutDialog(
            pending = pending,
            strings = strings,
            onConfirm = { viewModel.confirmCut() },
            onDismiss = { viewModel.dismissPendingCut() }
        )
    }

    lookupError?.let { err ->
        LookupImpossibleDialog(
            error = err,
            strings = strings,
            onPickAmount = { amt -> viewModel.submitAmount(amt.toString()) },
            onDismiss = { viewModel.dismissLookupError() }
        )
    }

    detailEntry?.let { entry ->
        NumberDetailDialog(
            entry = entry,
            strings = strings,
            onDeleteRequest = {
                detailEntry = null
                pendingDeleteEntry = entry
            },
            onDismiss = { detailEntry = null }
        )
    }

    pendingDeleteEntry?.let { entry ->
        ConfirmDeleteEntryDialog(
            entry = entry,
            strings = strings,
            onConfirm = {
                pendingDeleteEntry = null
                viewModel.deleteEntry(entry)
            },
            onDismiss = { pendingDeleteEntry = null }
        )
    }
}

private fun tabLabel(tab: AppTab, strings: com.example.data.AppStrings): String = when (tab) {
    AppTab.HOME -> strings.navHome
    AppTab.STATS -> strings.navStats
    AppTab.HISTORY -> strings.navHistory
    AppTab.SETTINGS -> strings.navSettings
}

/**
 * Custom bottom bar matching the reference design:
 * Home | Stats | Raised Center Deep-Green '+' FAB | History | Settings
 */
@Composable
private fun BottomBarWithCenterFab(
    currentTab: AppTab,
    strings: com.example.data.AppStrings,
    onSelectTab: (AppTab) -> Unit,
    onFabClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .navigationBarsPadding()
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, TakaTheme.extra.border),
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(66.dp)
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomNavItem(
                    tab = AppTab.HOME,
                    label = tabLabel(AppTab.HOME, strings),
                    selected = currentTab == AppTab.HOME,
                    onClick = { onSelectTab(AppTab.HOME) },
                    modifier = Modifier.weight(1f)
                )
                BottomNavItem(
                    tab = AppTab.STATS,
                    label = tabLabel(AppTab.STATS, strings),
                    selected = currentTab == AppTab.STATS,
                    onClick = { onSelectTab(AppTab.STATS) },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.weight(0.9f))
                BottomNavItem(
                    tab = AppTab.HISTORY,
                    label = tabLabel(AppTab.HISTORY, strings),
                    selected = currentTab == AppTab.HISTORY,
                    onClick = { onSelectTab(AppTab.HISTORY) },
                    modifier = Modifier.weight(1f)
                )
                BottomNavItem(
                    tab = AppTab.SETTINGS,
                    label = tabLabel(AppTab.SETTINGS, strings),
                    selected = currentTab == AppTab.SETTINGS,
                    onClick = { onSelectTab(AppTab.SETTINGS) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Raised center '+' circular deep forest green button
        FloatingActionButton(
            onClick = onFabClick,
            shape = CircleShape,
            containerColor = TakaTheme.extra.headerGreen,
            contentColor = Color.White,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-18).dp)
                .size(56.dp)
                .testTag("fab_mark_number")
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = strings.markNumberTitle,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    tab: AppTab,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val color = if (selected) MaterialTheme.colorScheme.primary else TakaTheme.extra.textMuted
    Column(
        modifier = modifier
            .heightIn(min = 52.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp)
            .testTag(tab.testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
            contentDescription = label,
            tint = color,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = color,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1
        )
    }
}
