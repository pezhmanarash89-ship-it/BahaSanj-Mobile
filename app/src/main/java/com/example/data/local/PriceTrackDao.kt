package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.AssetEntity
import com.example.data.model.PriceRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PriceTrackDao {

    @Query("SELECT * FROM assets ORDER BY categoryId ASC, id ASC")
    fun observeAllAssets(): Flow<List<AssetEntity>>

    @Query("SELECT * FROM assets WHERE categoryId = :categoryId ORDER BY id ASC")
    fun observeAssetsByCategory(categoryId: String): Flow<List<AssetEntity>>

    @Query("SELECT * FROM assets WHERE id = :assetId LIMIT 1")
    suspend fun getAssetById(assetId: Long): AssetEntity?

    @Query("SELECT COUNT(*) FROM assets")
    suspend fun countAssets(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAsset(asset: AssetEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssets(assets: List<AssetEntity>): List<Long>

    @Update
    suspend fun updateAsset(asset: AssetEntity)

    @Delete
    suspend fun deleteAsset(asset: AssetEntity)

    @Query("DELETE FROM assets")
    suspend fun clearAllAssets()

    @Query("SELECT * FROM price_records ORDER BY jalaliDateKey DESC, recordedAtEpochMillis DESC, id DESC")
    fun observeAllRecords(): Flow<List<PriceRecordEntity>>

    @Query("SELECT * FROM price_records WHERE assetId = :assetId ORDER BY jalaliDateKey ASC, recordedAtEpochMillis ASC, id ASC")
    fun observeRecordsForAsset(assetId: Long): Flow<List<PriceRecordEntity>>

    @Query("SELECT * FROM price_records WHERE assetId = :assetId AND jalaliDateKey = :dateKey ORDER BY id DESC LIMIT 1")
    suspend fun findRecordByAssetAndDate(assetId: Long, dateKey: String): PriceRecordEntity?

    @Query("SELECT COUNT(*) FROM price_records WHERE isPendingSync = 1")
    fun observePendingRecordCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM assets WHERE isPendingSync = 1")
    fun observePendingAssetCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: PriceRecordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecords(records: List<PriceRecordEntity>)

    @Update
    suspend fun updateRecord(record: PriceRecordEntity)

    @Delete
    suspend fun deleteRecord(record: PriceRecordEntity)

    @Query("DELETE FROM price_records WHERE id = :recordId")
    suspend fun deleteRecordById(recordId: Long)

    @Query("DELETE FROM price_records")
    suspend fun clearAllRecords()
}
