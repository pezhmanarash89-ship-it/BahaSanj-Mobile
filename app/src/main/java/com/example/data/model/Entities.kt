package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "assets",
    indices = [Index(value = ["categoryId"])]
)
data class AssetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val categoryId: String,
    val unit: String,
    val defaultSource: String = "ثبت دستی",
    val description: String = "",
    val createdAtEpochMillis: Long = System.currentTimeMillis(),
    val updatedAtEpochMillis: Long = System.currentTimeMillis(),
    val isPendingSync: Boolean = true
) {
    val category: AssetCategory
        get() = AssetCategory.fromId(categoryId)
}

@Entity(
    tableName = "price_records",
    foreignKeys = [
        ForeignKey(
            entity = AssetEntity::class,
            parentColumns = ["id"],
            childColumns = ["assetId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["assetId"]),
        Index(value = ["jalaliDateKey"])
    ]
)
data class PriceRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val assetId: Long,
    val value: Double,
    /** Canonical sortable Solar Hijri date key: YYYY/MM/DD (ASCII). */
    val jalaliDateKey: String,
    /** Noon Tehran epoch millis corresponding to jalaliDateKey. */
    val recordedAtEpochMillis: Long,
    val unit: String,
    val source: String = "ثبت دستی",
    val note: String = "",
    val updatedAtEpochMillis: Long = System.currentTimeMillis(),
    val isPendingSync: Boolean = true
)

/**
 * Represents the local offline-first sync architecture status.
 */
data class StorageSyncInfo(
    val modeLabel: String = "ذخیره‌سازی محلی آفلاین (SQLite)",
    val pendingChangesCount: Int = 0,
    val totalAssets: Int = 0,
    val totalRecords: Int = 0,
    val isCloudConnected: Boolean = false
)
