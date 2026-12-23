package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.PreferencesManager
import com.example.data.local.PriceTrackDatabase
import com.example.data.local.UserPreferences
import com.example.data.model.AssetCategory
import com.example.data.model.AssetEntity
import com.example.data.model.PriceRecordEntity
import com.example.data.model.StorageSyncInfo
import com.example.data.repository.PriceTrackRepository
import com.example.domain.analytics.AssetAnalyticsSummary
import com.example.domain.analytics.AssetStatistics
import com.example.domain.analytics.EnrichedPricePoint
import com.example.domain.analytics.MovingAverageWindow
import com.example.domain.analytics.PriceAnalyticsEngine
import com.example.domain.analytics.TimeRangeFilter
import com.example.domain.jalali.SolarHijri
import com.example.ui.localization.AppLanguage
import com.example.ui.localization.stringsFor
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(val label: String) {
    DASHBOARD("داشبورد"),
    ANALYTICS("تحلیل"),
    HISTORY("تاریخچه"),
    SETTINGS("تنظیمات")
}

enum class HistorySortOrder(val label: String) {
    NEWEST("جدیدترین"),
    OLDEST("قدیمی‌ترین"),
    HIGHEST("بیشترین قیمت"),
    LOWEST("کمترین قیمت")
}

data class NotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val dateLabel: String,
    val isPositive: Boolean? = null
)

sealed interface UiLoadState {
    data object Loading : UiLoadState
    data object Ready : UiLoadState
    data class Error(val message: String) : UiLoadState
}

data class PriceTrackUiState(
    val loadState: UiLoadState = UiLoadState.Loading,
    val activeTab: AppTab = AppTab.DASHBOARD,
    val selectedCategory: AssetCategory = AssetCategory.REAL_ESTATE,
    val selectedAssetId: Long? = null,
    val selectedTimeRange: TimeRangeFilter = TimeRangeFilter.SIX_MONTHS,
    val selectedMaWindow: MovingAverageWindow = MovingAverageWindow.MA_30,
    val selectedChartIndex: Int? = null,
    val allAssets: List<AssetEntity> = emptyList(),
    val categoryAssets: List<AssetEntity> = emptyList(),
    val selectedAsset: AssetEntity? = null,
    val allRecords: List<PriceRecordEntity> = emptyList(),
    val chartSeries: List<EnrichedPricePoint> = emptyList(),
    val recentHistory: List<EnrichedPricePoint> = emptyList(),
    val stats: AssetStatistics = PriceAnalyticsEngine.computeStatistics(emptyList()),
    val categorySummaries: List<AssetAnalyticsSummary> = emptyList(),
    val notifications: List<NotificationItem> = emptyList(),
    val syncInfo: StorageSyncInfo = StorageSyncInfo(),
    val preferences: UserPreferences = UserPreferences(),
    // History tab filters
    val historySearchQuery: String = "",
    val historyCategoryFilter: AssetCategory? = null,
    val historyAssetFilterId: Long? = null,
    val historyStartDateKey: String? = null,
    val historyEndDateKey: String? = null,
    val historySortOrder: HistorySortOrder = HistorySortOrder.NEWEST,
    // Undo / snackbar metadata
    val pendingDuplicateRecord: PriceRecordEntity? = null
)

data class DuplicateSaveRequest(
    val existingRecord: PriceRecordEntity,
    val newAssetId: Long,
    val value: Double,
    val jalaliDateKey: String,
    val recordedAtEpochMillis: Long,
    val unit: String,
    val source: String,
    val note: String
)

private data class SelectionState(
    val activeTab: AppTab = AppTab.DASHBOARD,
    val selectedCategory: AssetCategory = AssetCategory.REAL_ESTATE,
    val selectedAssetId: Long? = null,
    val timeRangeOverride: TimeRangeFilter? = null,
    val maWindowOverride: MovingAverageWindow? = null,
    val selectedChartIndex: Int? = null,
    val historySearch: String = "",
    val historyCategory: AssetCategory? = null,
    val historyAssetId: Long? = null,
    val historyStartDate: String? = null,
    val historyEndDate: String? = null,
    val historySort: HistorySortOrder = HistorySortOrder.NEWEST
)

class PriceTrackViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {

    private val repository: PriceTrackRepository = PriceTrackRepository(
        dao = PriceTrackDatabase.getInstance(application).priceTrackDao(),
        prefs = PreferencesManager(application)
    )

    private val selection = MutableStateFlow(SelectionState())
    private val loadError = MutableStateFlow<String?>(null)
    private val isSeeded = MutableStateFlow(false)

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            try {
                repository.ensureSeeded()
            } catch (e: Exception) {
                val s = stringsFor(uiState.value.preferences.language)
                loadError.value = "${s.errDbInit}: ${e.localizedMessage ?: s.unknownAssetLabel}"
            } finally {
                isSeeded.value = true
            }
        }
    }

    private val coreDataFlow = combine(
        repository.allAssets,
        repository.allRecords,
        repository.userPreferences,
        repository.pendingRecordsCount,
        repository.pendingAssetsCount
    ) { assets, records, prefs, pendingRec, pendingAst ->
        CoreDataBundle(assets, records, prefs, pendingRec + pendingAst)
    }.catch { err ->
        val s = stringsFor(uiState.value.preferences.language)
        loadError.value = "${s.errDbRead}: ${err.localizedMessage ?: s.unknownAssetLabel}"
    }

    val uiState: StateFlow<PriceTrackUiState> = combine(
        coreDataFlow,
        selection,
        isSeeded,
        loadError
    ) { bundle, sel, seeded, err ->
        val assets = bundle.assets
        val records = bundle.records
        val prefs = bundle.prefs

        val activeRange = sel.timeRangeOverride ?: prefs.defaultTimeRange
        val activeMa = sel.maWindowOverride ?: prefs.defaultMaWindow

        val categoryAssets = assets.filter { it.categoryId == sel.selectedCategory.id }
        val selectedAsset = categoryAssets.firstOrNull { it.id == sel.selectedAssetId }
            ?: categoryAssets.firstOrNull()

        val assetRecords = if (selectedAsset != null) {
            records.filter { it.assetId == selectedAsset.id }
        } else {
            emptyList()
        }

        val chartSeries = PriceAnalyticsEngine.computeEnrichedSeries(
            allAssetRecords = assetRecords,
            range = activeRange,
            maWindow = activeMa
        )

        val fullAssetSeries = PriceAnalyticsEngine.computeEnrichedSeries(
            allAssetRecords = assetRecords,
            range = TimeRangeFilter.ALL,
            maWindow = activeMa
        )

        val recentHistory = fullAssetSeries.asReversed().take(5)
        val stats = PriceAnalyticsEngine.computeStatistics(chartSeries)

        val categorySummaries = categoryAssets.map { asset ->
            val recs = records.filter { it.assetId == asset.id }
            val enriched = PriceAnalyticsEngine.computeEnrichedSeries(recs, activeRange, activeMa)
            val assetStats = PriceAnalyticsEngine.computeStatistics(enriched)
            AssetAnalyticsSummary(
                assetId = asset.id,
                assetName = asset.name,
                unit = asset.unit,
                latestPrice = assetStats.latestPrice,
                periodChangePercent = assetStats.periodChangePercent,
                averagePrice = assetStats.averagePrice,
                minPrice = assetStats.minPrice,
                maxPrice = assetStats.maxPrice,
                volatilityPercent = assetStats.volatilityPercent,
                observationCount = assetStats.observationCount,
                trendSignal = assetStats.trendSignal,
                normalizedSparkline = PriceAnalyticsEngine.normalizeForComparison(enriched)
            )
        }

        val s = stringsFor(prefs.language)
        val notifications = buildDynamicNotifications(assets, records, bundle.pendingCount, prefs.language)

        val stateStatus = when {
            err != null -> UiLoadState.Error(err)
            !seeded -> UiLoadState.Loading
            else -> UiLoadState.Ready
        }

        PriceTrackUiState(
            loadState = stateStatus,
            activeTab = sel.activeTab,
            selectedCategory = sel.selectedCategory,
            selectedAssetId = selectedAsset?.id,
            selectedTimeRange = activeRange,
            selectedMaWindow = activeMa,
            selectedChartIndex = sel.selectedChartIndex?.takeIf { it in chartSeries.indices },
            allAssets = assets,
            categoryAssets = categoryAssets,
            selectedAsset = selectedAsset,
            allRecords = records,
            chartSeries = chartSeries,
            recentHistory = recentHistory,
            stats = stats,
            categorySummaries = categorySummaries,
            notifications = notifications,
            syncInfo = StorageSyncInfo(
                modeLabel = s.storageModeTitle,
                pendingChangesCount = bundle.pendingCount,
                totalAssets = assets.size,
                totalRecords = records.size,
                isCloudConnected = false
            ),
            preferences = prefs,
            historySearchQuery = sel.historySearch,
            historyCategoryFilter = sel.historyCategory,
            historyAssetFilterId = sel.historyAssetId,
            historyStartDateKey = sel.historyStartDate,
            historyEndDateKey = sel.historyEndDate,
            historySortOrder = sel.historySort
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PriceTrackUiState()
    )

    private fun buildDynamicNotifications(
        assets: List<AssetEntity>,
        records: List<PriceRecordEntity>,
        pendingCount: Int,
        language: AppLanguage
    ): List<NotificationItem> {
        val s = stringsFor(language)
        val list = mutableListOf<NotificationItem>()
        // Surface notable recent price changes across assets
        for (asset in assets.take(8)) {
            val assetRecs = PriceAnalyticsEngine.sortChronological(records.filter { it.assetId == asset.id })
            if (assetRecs.size >= 2) {
                val last = assetRecs.last()
                val prev = assetRecs[assetRecs.size - 2]
                if (prev.value > 0) {
                    val delta = ((last.value - prev.value) / prev.value) * 100.0
                    if (kotlin.math.abs(delta) >= 2.0) {
                        val isUp = delta >= 0
                        list.add(
                            NotificationItem(
                                id = "delta_${asset.id}_${last.id}",
                                title = if (isUp) s.priceUpAlertTitle(asset.name) else s.priceDownAlertTitle(asset.name),
                                message = if (isUp) s.priceUpAlertBody else s.priceDownAlertBody,
                                dateLabel = last.jalaliDateKey,
                                isPositive = isUp
                            )
                        )
                    }
                }
            }
        }
        list.add(
            NotificationItem(
                id = "offline_mode",
                title = s.storageAlertTitle,
                message = s.storageOfflineNote(pendingCount),
                dateLabel = SolarHijri.today().toIsoKey(),
                isPositive = null
            )
        )
        return list.take(6)
    }

    fun selectTab(tab: AppTab) {
        selection.value = selection.value.copy(activeTab = tab)
    }

    fun openFullHistoryForSelectedAsset() {
        val asset = uiState.value.selectedAsset
        selection.value = selection.value.copy(
            activeTab = AppTab.HISTORY,
            historyCategory = asset?.category,
            historyAssetId = asset?.id
        )
    }

    fun selectCategory(category: AssetCategory) {
        selection.value = selection.value.copy(
            selectedCategory = category,
            selectedAssetId = null,
            selectedChartIndex = null
        )
    }

    fun selectAsset(assetId: Long) {
        selection.value = selection.value.copy(
            selectedAssetId = assetId,
            selectedChartIndex = null
        )
    }

    fun selectTimeRange(range: TimeRangeFilter) {
        selection.value = selection.value.copy(
            timeRangeOverride = range,
            selectedChartIndex = null
        )
    }

    fun selectMaWindow(window: MovingAverageWindow) {
        selection.value = selection.value.copy(maWindowOverride = window)
    }

    fun selectChartPoint(index: Int?) {
        selection.value = selection.value.copy(selectedChartIndex = index)
    }

    fun updateHistorySearch(query: String) {
        selection.value = selection.value.copy(historySearch = query)
    }

    fun updateHistoryCategoryFilter(category: AssetCategory?) {
        selection.value = selection.value.copy(
            historyCategory = category,
            historyAssetId = null
        )
    }

    fun updateHistoryAssetFilter(assetId: Long?) {
        selection.value = selection.value.copy(historyAssetId = assetId)
    }

    fun updateHistoryDateRange(startKey: String?, endKey: String?) {
        selection.value = selection.value.copy(
            historyStartDate = startKey,
            historyEndDate = endKey
        )
    }

    fun updateHistorySortOrder(order: HistorySortOrder) {
        selection.value = selection.value.copy(historySort = order)
    }

    fun clearHistoryFilters() {
        selection.value = selection.value.copy(
            historySearch = "",
            historyCategory = null,
            historyAssetId = null,
            historyStartDate = null,
            historyEndDate = null,
            historySort = HistorySortOrder.NEWEST
        )
    }

    suspend fun findDuplicateForDate(assetId: Long, dateKey: String): PriceRecordEntity? {
        return repository.findDuplicateRecord(assetId, dateKey)
    }

    fun savePriceRecord(
        editingRecordId: Long?,
        assetId: Long,
        value: Double,
        jalaliDateKey: String,
        unit: String,
        source: String,
        note: String,
        replaceRecordId: Long? = null
    ) {
        val parsed = SolarHijri.parseIsoKey(jalaliDateKey) ?: SolarHijri.today()
        val epoch = parsed.toEpochMillis()
        val s = stringsFor(uiState.value.preferences.language)
        viewModelScope.launch {
            try {
                when {
                    editingRecordId != null -> {
                        repository.updateRecord(
                            PriceRecordEntity(
                                id = editingRecordId,
                                assetId = assetId,
                                value = value,
                                jalaliDateKey = parsed.toIsoKey(),
                                recordedAtEpochMillis = epoch,
                                unit = unit,
                                source = source.ifBlank { s.defaultSourceManual },
                                note = note.trim()
                            )
                        )
                        _events.emit(s.msgRecordEdited)
                    }
                    replaceRecordId != null -> {
                        repository.updateRecord(
                            PriceRecordEntity(
                                id = replaceRecordId,
                                assetId = assetId,
                                value = value,
                                jalaliDateKey = parsed.toIsoKey(),
                                recordedAtEpochMillis = epoch,
                                unit = unit,
                                source = source.ifBlank { s.defaultSourceManual },
                                note = note.trim()
                            )
                        )
                        _events.emit(s.msgRecordUpdatedDup)
                    }
                    else -> {
                        repository.insertRecord(
                            PriceRecordEntity(
                                assetId = assetId,
                                value = value,
                                jalaliDateKey = parsed.toIsoKey(),
                                recordedAtEpochMillis = epoch,
                                unit = unit,
                                source = source.ifBlank { s.defaultSourceManual },
                                note = note.trim()
                            )
                        )
                        _events.emit(s.msgRecordCreated)
                    }
                }
                // Focus the asset whose record was just saved so the user immediately sees the chart update
                val targetAsset = uiState.value.allAssets.firstOrNull { it.id == assetId }
                if (targetAsset != null) {
                    selection.value = selection.value.copy(
                        selectedCategory = targetAsset.category,
                        selectedAssetId = targetAsset.id,
                        selectedChartIndex = null
                    )
                }
            } catch (e: Exception) {
                _events.emit("Error: ${e.localizedMessage ?: "unknown"}")
            }
        }
    }

    fun deletePriceRecord(record: PriceRecordEntity) {
        val s = stringsFor(uiState.value.preferences.language)
        viewModelScope.launch {
            try {
                repository.deleteRecord(record)
                selection.value = selection.value.copy(selectedChartIndex = null)
                _events.emit(s.msgRecordDeleted)
            } catch (e: Exception) {
                _events.emit("Error: ${e.localizedMessage ?: "unknown"}")
            }
        }
    }

    fun saveAsset(
        editingAsset: AssetEntity?,
        name: String,
        category: AssetCategory,
        unit: String,
        defaultSource: String,
        description: String
    ) {
        val s = stringsFor(uiState.value.preferences.language)
        viewModelScope.launch {
            try {
                if (editingAsset != null) {
                    repository.updateAsset(
                        editingAsset.copy(
                            name = name.trim(),
                            categoryId = category.id,
                            unit = unit.trim(),
                            defaultSource = defaultSource.trim().ifEmpty { s.defaultSourceManual },
                            description = description.trim()
                        )
                    )
                    _events.emit(s.msgAssetEdited(name.trim()))
                } else {
                    val newId = repository.insertAsset(
                        AssetEntity(
                            name = name.trim(),
                            categoryId = category.id,
                            unit = unit.trim(),
                            defaultSource = defaultSource.trim().ifEmpty { s.defaultSourceManual },
                            description = description.trim()
                        )
                    )
                    selection.value = selection.value.copy(
                        selectedCategory = category,
                        selectedAssetId = newId,
                        selectedChartIndex = null
                    )
                    _events.emit(s.msgAssetCreated(name.trim()))
                }
            } catch (e: Exception) {
                _events.emit("Error: ${e.localizedMessage ?: "unknown"}")
            }
        }
    }

    fun deleteAsset(asset: AssetEntity) {
        val s = stringsFor(uiState.value.preferences.language)
        viewModelScope.launch {
            try {
                repository.deleteAsset(asset)
                if (selection.value.selectedAssetId == asset.id) {
                    selection.value = selection.value.copy(selectedAssetId = null, selectedChartIndex = null)
                }
                _events.emit(s.msgAssetDeleted(asset.name))
            } catch (e: Exception) {
                _events.emit("Error: ${e.localizedMessage ?: "unknown"}")
            }
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { repository.setLanguage(language) }
    }

    fun setUsePersianDigits(enabled: Boolean) {
        viewModelScope.launch { repository.setUsePersianDigits(enabled) }
    }

    fun setDefaultMaWindow(window: MovingAverageWindow) {
        viewModelScope.launch {
            repository.setDefaultMaWindow(window)
            selection.value = selection.value.copy(maWindowOverride = null)
        }
    }

    fun setDefaultTimeRange(range: TimeRangeFilter) {
        viewModelScope.launch {
            repository.setDefaultTimeRange(range)
            selection.value = selection.value.copy(timeRangeOverride = null)
        }
    }

    fun setDisplayName(name: String) {
        viewModelScope.launch {
            val s = stringsFor(uiState.value.preferences.language)
            repository.setDisplayName(name)
            _events.emit(s.msgDisplayNameUpdated)
        }
    }

    fun resetDemoData() {
        viewModelScope.launch {
            val s = stringsFor(uiState.value.preferences.language)
            try {
                repository.resetDemoData()
                selection.value = selection.value.copy(
                    selectedCategory = AssetCategory.REAL_ESTATE,
                    selectedAssetId = null,
                    selectedChartIndex = null
                )
                _events.emit(s.msgDemoRestored)
            } catch (e: Exception) {
                _events.emit(s.msgDemoRestoreError)
            }
        }
    }

    fun buildCsvExport(): String {
        val state = uiState.value
        return repository.buildCsvExport(state.allAssets, state.allRecords, state.preferences.language)
    }

    fun buildJsonBackup(): String {
        val state = uiState.value
        return repository.buildJsonBackup(state.allAssets, state.allRecords, state.preferences.language)
    }

    private data class CoreDataBundle(
        val assets: List<AssetEntity>,
        val records: List<PriceRecordEntity>,
        val prefs: UserPreferences,
        val pendingCount: Int
    )
}
