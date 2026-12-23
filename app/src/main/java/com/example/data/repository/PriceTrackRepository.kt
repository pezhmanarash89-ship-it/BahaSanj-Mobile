package com.example.data.repository

import com.example.data.local.DemoSeedData
import com.example.data.local.PreferencesManager
import com.example.data.local.PriceTrackDao
import com.example.data.local.UserPreferences
import com.example.data.model.AssetEntity
import com.example.data.model.PriceRecordEntity
import com.example.domain.analytics.MovingAverageWindow
import com.example.domain.analytics.TimeRangeFilter
import com.example.ui.localization.AppLanguage
import com.example.ui.localization.stringsFor
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

/**
 * Single source of truth repository separating UI/ViewModel from SQLite Room persistence,
 * DataStore preferences, and future remote synchronization adapters.
 */
class PriceTrackRepository(
    private val dao: PriceTrackDao,
    private val prefs: PreferencesManager
) {
    val allAssets: Flow<List<AssetEntity>> = dao.observeAllAssets()
    val allRecords: Flow<List<PriceRecordEntity>> = dao.observeAllRecords()
    val pendingRecordsCount: Flow<Int> = dao.observePendingRecordCount()
    val pendingAssetsCount: Flow<Int> = dao.observePendingAssetCount()
    val userPreferences: Flow<UserPreferences> = prefs.preferences

    suspend fun ensureSeeded() {
        DemoSeedData.populateIfEmpty(dao)
    }

    suspend fun resetDemoData() {
        dao.clearAllRecords()
        dao.clearAllAssets()
        DemoSeedData.populateFresh(dao)
    }

    suspend fun clearAllUserData() {
        dao.clearAllRecords()
        dao.clearAllAssets()
    }

    suspend fun findDuplicateRecord(assetId: Long, dateKey: String): PriceRecordEntity? {
        return dao.findRecordByAssetAndDate(assetId, dateKey)
    }

    suspend fun insertAsset(asset: AssetEntity): Long {
        return dao.insertAsset(
            asset.copy(
                updatedAtEpochMillis = System.currentTimeMillis(),
                isPendingSync = true
            )
        )
    }

    suspend fun updateAsset(asset: AssetEntity) {
        dao.updateAsset(
            asset.copy(
                updatedAtEpochMillis = System.currentTimeMillis(),
                isPendingSync = true
            )
        )
    }

    suspend fun deleteAsset(asset: AssetEntity) {
        dao.deleteAsset(asset)
    }

    suspend fun insertRecord(record: PriceRecordEntity): Long {
        return dao.insertRecord(
            record.copy(
                updatedAtEpochMillis = System.currentTimeMillis(),
                isPendingSync = true
            )
        )
    }

    suspend fun updateRecord(record: PriceRecordEntity) {
        dao.updateRecord(
            record.copy(
                updatedAtEpochMillis = System.currentTimeMillis(),
                isPendingSync = true
            )
        )
    }

    suspend fun deleteRecord(record: PriceRecordEntity) {
        dao.deleteRecord(record)
    }

    suspend fun setLanguage(language: AppLanguage) = prefs.setLanguage(language)
    suspend fun setUsePersianDigits(enabled: Boolean) = prefs.setUsePersianDigits(enabled)
    suspend fun setDefaultMaWindow(window: MovingAverageWindow) = prefs.setDefaultMaWindow(window)
    suspend fun setDefaultTimeRange(range: TimeRangeFilter) = prefs.setDefaultTimeRange(range)
    suspend fun setDisplayName(name: String) = prefs.setDisplayName(name)

    fun buildCsvExport(
        assets: List<AssetEntity>,
        records: List<PriceRecordEntity>,
        language: AppLanguage = AppLanguage.PERSIAN
    ): String {
        val s = stringsFor(language)
        val assetMap = assets.associateBy { it.id }
        val sb = StringBuilder()
        sb.append('\uFEFF') // UTF-8 BOM for proper Persian rendering in spreadsheet apps
        sb.appendLine("Asset,Category,JalaliDate,Value,Unit,Source,Note")
        for (rec in records) {
            val asset = assetMap[rec.assetId]
            val name = csvEscape(asset?.name ?: s.unknownAssetLabel)
            val cat = csvEscape(asset?.category?.let { s.categoryTitle(it) } ?: "")
            val src = csvEscape(rec.source)
            val unit = csvEscape(rec.unit)
            val note = csvEscape(rec.note)
            sb.appendLine("$name,$cat,${rec.jalaliDateKey},${rec.value},$unit,$src,$note")
        }
        return sb.toString()
    }

    fun buildJsonBackup(
        assets: List<AssetEntity>,
        records: List<PriceRecordEntity>,
        language: AppLanguage = AppLanguage.PERSIAN
    ): String {
        val s = stringsFor(language)
        val root = JSONObject()
        root.put("app", s.appName)
        root.put("language", language.code)
        root.put("exportedAt", System.currentTimeMillis())
        val assetsArr = JSONArray()
        for (a in assets) {
            assetsArr.put(JSONObject().apply {
                put("id", a.id)
                put("name", a.name)
                put("categoryId", a.categoryId)
                put("unit", a.unit)
                put("defaultSource", a.defaultSource)
                put("description", a.description)
            })
        }
        val recArr = JSONArray()
        for (r in records) {
            recArr.put(JSONObject().apply {
                put("id", r.id)
                put("assetId", r.assetId)
                put("value", r.value)
                put("jalaliDateKey", r.jalaliDateKey)
                put("recordedAtEpochMillis", r.recordedAtEpochMillis)
                put("unit", r.unit)
                put("source", r.source)
                put("note", r.note)
            })
        }
        root.put("assets", assetsArr)
        root.put("priceRecords", recArr)
        return root.toString(2)
    }

    private fun csvEscape(raw: String): String {
        val cleaned = raw.replace("\n", " ").replace("\r", " ")
        return if (cleaned.contains(',') || cleaned.contains('"')) {
            "\"${cleaned.replace("\"", "\"\"")}\""
        } else cleaned
    }
}
