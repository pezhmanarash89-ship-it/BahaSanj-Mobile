package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AssetEntity
import com.example.data.model.PriceRecordEntity
import com.example.ui.components.AddPriceBottomSheet
import com.example.ui.components.AssetEditorBottomSheet
import com.example.ui.components.BrandSplashOverlay
import com.example.ui.components.NotificationsSheet
import com.example.ui.components.PriceTrackBottomBar
import com.example.ui.components.ProfileSyncSheet
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.BlueBright
import com.example.ui.theme.NavyBackground
import com.example.ui.theme.NavyDeepest
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.PriceTrackTheme
import com.example.ui.theme.RedNegative
import com.example.ui.theme.TextPrimary
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.PriceTrackViewModel
import com.example.ui.viewmodel.UiLoadState
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb())
        )
        setContent {
            PriceTrackApp()
        }
    }
}

@Composable
private fun PriceTrackApp(
    viewModel: PriceTrackViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showSplash by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(950)
        showSplash = false
    }

    var showAddPriceSheet by remember { mutableStateOf(false) }
    var editingRecord by remember { mutableStateOf<PriceRecordEntity?>(null) }

    var showAssetSheet by remember { mutableStateOf(false) }
    var editingAsset by remember { mutableStateOf<AssetEntity?>(null) }

    var showNotificationsSheet by remember { mutableStateOf(false) }
    var showProfileSheet by remember { mutableStateOf(false) }

    PriceTrackTheme(language = state.preferences.language) {
        // Return to Dashboard when pressing back from secondary tabs
        BackHandler(enabled = state.activeTab != AppTab.DASHBOARD) {
            viewModel.selectTab(AppTab.DASHBOARD)
        }

        LaunchedEffect(Unit) {
            viewModel.events.collect { message ->
                snackbarHostState.showSnackbar(message)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(NavyDeepest, NavyBackground, NavyDeepest)
                    )
                )
        ) {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = {
                    SnackbarHost(snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = NavyElevated,
                            contentColor = TextPrimary
                        )
                    }
                },
                bottomBar = {
                    PriceTrackBottomBar(
                        activeTab = state.activeTab,
                        onTabSelected = viewModel::selectTab,
                        onAddPriceClick = {
                            editingRecord = null
                            showAddPriceSheet = true
                        }
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(innerPadding),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 720.dp)
                    ) {
                        when (val status = state.loadState) {
                            is UiLoadState.Loading -> {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(color = BlueBright)
                                }
                            }
                            is UiLoadState.Error -> {
                                Box(
                                    modifier = Modifier.fillMaxSize().padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(status.message, color = RedNegative)
                                    }
                                }
                            }
                            is UiLoadState.Ready -> {
                                Crossfade(targetState = state.activeTab, label = "tabCrossfade") { tab ->
                                    when (tab) {
                                        AppTab.DASHBOARD -> DashboardScreen(
                                            state = state,
                                            onNotificationsClick = { showNotificationsSheet = true },
                                            onProfileClick = { showProfileSheet = true },
                                            onCategorySelected = viewModel::selectCategory,
                                            onAssetSelected = viewModel::selectAsset,
                                            onAddAssetClick = {
                                                editingAsset = null
                                                showAssetSheet = true
                                            },
                                            onEditAssetClick = {
                                                editingAsset = it
                                                showAssetSheet = true
                                            },
                                            onTimeRangeSelected = viewModel::selectTimeRange,
                                            onMaWindowSelected = viewModel::selectMaWindow,
                                            onChartPointSelected = viewModel::selectChartPoint,
                                            onAddPriceClick = {
                                                editingRecord = null
                                                showAddPriceSheet = true
                                            },
                                            onEditRecordClick = {
                                                editingRecord = it
                                                showAddPriceSheet = true
                                            },
                                            onDeleteRecord = viewModel::deletePriceRecord,
                                            onViewAllHistoryClick = viewModel::openFullHistoryForSelectedAsset
                                        )
                                        AppTab.ANALYTICS -> AnalyticsScreen(
                                            state = state,
                                            onCategorySelected = viewModel::selectCategory,
                                            onAssetSelected = viewModel::selectAsset,
                                            onTimeRangeSelected = viewModel::selectTimeRange,
                                            onMaWindowSelected = viewModel::selectMaWindow
                                        )
                                        AppTab.HISTORY -> HistoryScreen(
                                            state = state,
                                            onSearchChanged = viewModel::updateHistorySearch,
                                            onCategoryFilterChanged = viewModel::updateHistoryCategoryFilter,
                                            onAssetFilterChanged = viewModel::updateHistoryAssetFilter,
                                            onDateRangeChanged = viewModel::updateHistoryDateRange,
                                            onSortOrderChanged = viewModel::updateHistorySortOrder,
                                            onClearFilters = viewModel::clearHistoryFilters,
                                            onEditRecord = {
                                                editingRecord = it
                                                showAddPriceSheet = true
                                            },
                                            onDeleteRecord = viewModel::deletePriceRecord,
                                            onBuildCsvExport = viewModel::buildCsvExport
                                        )
                                        AppTab.SETTINGS -> SettingsScreen(
                                            state = state,
                                            onAddAssetClick = {
                                                editingAsset = null
                                                showAssetSheet = true
                                            },
                                            onEditAssetClick = {
                                                editingAsset = it
                                                showAssetSheet = true
                                            },
                                            onDeleteAsset = viewModel::deleteAsset,
                                            onLanguageSelected = viewModel::setLanguage,
                                            onTogglePersianDigits = viewModel::setUsePersianDigits,
                                            onDefaultMaChanged = viewModel::setDefaultMaWindow,
                                            onDefaultRangeChanged = viewModel::setDefaultTimeRange,
                                            onResetDemoData = viewModel::resetDemoData,
                                            onBuildJsonBackup = viewModel::buildJsonBackup,
                                            onBuildCsvExport = viewModel::buildCsvExport
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = showSplash,
                exit = fadeOut()
            ) {
                BrandSplashOverlay()
            }
        }

        if (showAddPriceSheet) {
            AddPriceBottomSheet(
                assets = state.allAssets,
                initialAssetId = state.selectedAssetId,
                editingRecord = editingRecord,
                usePersianDigits = state.preferences.usePersianDigits,
                onCheckDuplicate = viewModel::findDuplicateForDate,
                onSave = viewModel::savePriceRecord,
                onCreateAssetRequested = {
                    editingAsset = null
                    showAssetSheet = true
                },
                onDismiss = {
                    showAddPriceSheet = false
                    editingRecord = null
                }
            )
        }

        if (showAssetSheet) {
            AssetEditorBottomSheet(
                initialCategory = state.selectedCategory,
                editingAsset = editingAsset,
                onSave = viewModel::saveAsset,
                onDelete = viewModel::deleteAsset,
                onDismiss = {
                    showAssetSheet = false
                    editingAsset = null
                }
            )
        }

        if (showNotificationsSheet) {
            NotificationsSheet(
                notifications = state.notifications,
                usePersianDigits = state.preferences.usePersianDigits,
                onDismiss = { showNotificationsSheet = false }
            )
        }

        if (showProfileSheet) {
            ProfileSyncSheet(
                displayName = state.preferences.displayName,
                syncInfo = state.syncInfo,
                usePersianDigits = state.preferences.usePersianDigits,
                onLanguageSelected = viewModel::setLanguage,
                onSaveDisplayName = viewModel::setDisplayName,
                onDismiss = { showProfileSheet = false }
            )
        }
    }
}
