package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.AssetCategory
import com.example.data.model.AssetEntity
import com.example.data.model.PriceRecordEntity
import com.example.domain.jalali.SolarHijri

@Database(
    entities = [AssetEntity::class, PriceRecordEntity::class],
    version = 1,
    exportSchema = false
)
abstract class PriceTrackDatabase : RoomDatabase() {
    abstract fun priceTrackDao(): PriceTrackDao

    companion object {
        @Volatile
        private var INSTANCE: PriceTrackDatabase? = null

        fun getInstance(context: Context): PriceTrackDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PriceTrackDatabase::class.java,
                    "pricetrack_offline.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

/**
 * Generates realistic demonstration data anchored dynamically to today's Solar Hijri date
 * so charts, moving averages, and time-range filters are meaningful on first launch.
 */
object DemoSeedData {

    suspend fun populateIfEmpty(dao: PriceTrackDao) {
        if (dao.countAssets() > 0) return
        populateFresh(dao)
    }

    suspend fun populateFresh(dao: PriceTrackDao) {
        val today = SolarHijri.today()

        suspend fun seedAsset(
            name: String,
            category: AssetCategory,
            unit: String,
            source: String,
            description: String,
            points: List<Pair<Int, Double>> // (daysAgo, value)
        ): Long {
            val assetId = dao.insertAsset(
                AssetEntity(
                    name = name,
                    categoryId = category.id,
                    unit = unit,
                    defaultSource = source,
                    description = description,
                    createdAtEpochMillis = SolarHijri.addDays(today, -190).toEpochMillis(),
                    updatedAtEpochMillis = System.currentTimeMillis(),
                    isPendingSync = true
                )
            )
            val records = points.map { (daysAgo, value) ->
                val jDate = SolarHijri.addDays(today, -daysAgo)
                PriceRecordEntity(
                    assetId = assetId,
                    value = value,
                    jalaliDateKey = jDate.toIsoKey(),
                    recordedAtEpochMillis = jDate.toEpochMillis(),
                    unit = unit,
                    source = source,
                    note = "",
                    isPendingSync = true
                )
            }
            dao.insertRecords(records)
            return assetId
        }

        // 1. Real Estate (املاک) — matches the reference dashboard hero series closely!
        seedAsset(
            name = "آپارتمان شمالی",
            category = AssetCategory.REAL_ESTATE,
            unit = "میلیارد تومان",
            source = "مشاور املاک",
            description = "واحد ۱۱۰ متری نوساز منطقه شمالی",
            points = listOf(
                180 to 10.0,
                150 to 11.2,
                120 to 11.5,
                90 to 12.8,
                60 to 13.4,
                30 to 13.3,
                12 to 13.8,
                0 to 14.0
            )
        )
        seedAsset(
            name = "آپارتمان جنوبی",
            category = AssetCategory.REAL_ESTATE,
            unit = "میلیارد تومان",
            source = "مشاور املاک",
            description = "واحد ۹۵ متری بازسازی‌شده",
            points = listOf(
                180 to 8.2,
                150 to 8.5,
                120 to 8.9,
                90 to 9.1,
                60 to 9.0,
                30 to 9.4,
                10 to 9.6,
                0 to 9.8
            )
        )
        seedAsset(
            name = "آپارتمان ۱",
            category = AssetCategory.REAL_ESTATE,
            unit = "میلیارد تومان",
            source = "دیوار / آگهی",
            description = "سرمایه‌گذاری میان‌مدت",
            points = listOf(
                150 to 6.4,
                120 to 6.6,
                90 to 6.9,
                60 to 7.1,
                30 to 7.0,
                0 to 7.4
            )
        )
        seedAsset(
            name = "آپارتمان ۲",
            category = AssetCategory.REAL_ESTATE,
            unit = "میلیارد تومان",
            source = "کارشناس رسمی",
            description = "واحد ۸۰ متری مرکز شهر",
            points = listOf(
                150 to 5.1,
                120 to 5.3,
                90 to 5.2,
                60 to 5.6,
                30 to 5.8,
                0 to 6.0
            )
        )

        // 2. Cars (خودرو)
        seedAsset(
            name = "دنا پلاس توربو",
            category = AssetCategory.CAR,
            unit = "میلیون تومان",
            source = "بازار آزاد",
            description = "مدل ۱۴۰۴ صفر کیلومتر",
            points = listOf(
                150 to 920.0,
                120 to 955.0,
                90 to 940.0,
                60 to 985.0,
                30 to 1015.0,
                14 to 1040.0,
                5 to 1030.0,
                0 to 1065.0
            )
        )
        seedAsset(
            name = "پژو ۲۰۷ پانوراما",
            category = AssetCategory.CAR,
            unit = "میلیون تومان",
            source = "بازار آزاد",
            description = "گیربکس اتوماتیک",
            points = listOf(
                150 to 880.0,
                120 to 900.0,
                90 to 925.0,
                60 to 915.0,
                30 to 950.0,
                0 to 975.0
            )
        )

        // 3. Gold (طلا)
        seedAsset(
            name = "طلای ۱۸ عیار",
            category = AssetCategory.GOLD,
            unit = "میلیون تومان",
            source = "اتحادیه طلا",
            description = "قیمت هر گرم طلای ۱۸ عیار",
            points = listOf(
                150 to 3.85,
                120 to 4.10,
                90 to 4.35,
                60 to 4.22,
                30 to 4.65,
                14 to 4.82,
                7 to 4.76,
                0 to 4.98
            )
        )
        seedAsset(
            name = "سکه امامی",
            category = AssetCategory.GOLD,
            unit = "میلیون تومان",
            source = "بازار آزاد",
            description = "سکه تمام بهار آزادی طرح جدید",
            points = listOf(
                150 to 44.5,
                120 to 46.8,
                90 to 49.2,
                60 to 48.0,
                30 to 52.4,
                14 to 54.1,
                0 to 55.6
            )
        )

        // 4. Foreign Currencies (ارز)
        seedAsset(
            name = "دلار آمریکا",
            category = AssetCategory.CURRENCY,
            unit = "هزار تومان",
            source = "بازار آزاد",
            description = "نرخ نقدی اسکناس",
            points = listOf(
                150 to 58.2,
                120 to 59.8,
                90 to 61.5,
                60 to 60.4,
                30 to 64.2,
                14 to 66.0,
                7 to 65.3,
                0 to 67.5
            )
        )
        seedAsset(
            name = "یورو",
            category = AssetCategory.CURRENCY,
            unit = "هزار تومان",
            source = "صرافی",
            description = "نرخ فروش صرافی",
            points = listOf(
                150 to 63.4,
                120 to 65.1,
                90 to 66.8,
                60 to 65.9,
                30 to 69.5,
                0 to 72.1
            )
        )

        // 5. Indicators (شاخص‌ها)
        seedAsset(
            name = "شاخص کل بورس",
            category = AssetCategory.INDICATOR,
            unit = "میلیون واحد",
            source = "سازمان بورس",
            description = "شاخص کل بازار سهام",
            points = listOf(
                150 to 2.12,
                120 to 2.08,
                90 to 2.21,
                60 to 2.34,
                30 to 2.29,
                14 to 2.42,
                0 to 2.49
            )
        )
        seedAsset(
            name = "شاخص تورم نقطه‌ای",
            category = AssetCategory.INDICATOR,
            unit = "درصد",
            source = "مرکز آمار",
            description = "تورم نقطه‌به‌نقطه ماهانه",
            points = listOf(
                150 to 34.2,
                120 to 33.8,
                90 to 32.9,
                60 to 33.4,
                30 to 32.1,
                0 to 31.6
            )
        )

        // 6. Other Custom Assets (سایر)
        seedAsset(
            name = "لپ‌تاپ کاری",
            category = AssetCategory.OTHER,
            unit = "میلیون تومان",
            source = "فروشگاه",
            description = "پایش قیمت تجهیزات اداری",
            points = listOf(
                120 to 68.0,
                90 to 71.5,
                60 to 70.0,
                30 to 74.5,
                0 to 77.0
            )
        )
    }
}
