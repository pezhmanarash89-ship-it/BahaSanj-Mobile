package com.example.domain.analytics

import com.example.data.model.PriceRecordEntity
import com.example.domain.jalali.SolarHijri
import kotlin.math.sqrt

enum class TimeRangeFilter(val label: String, val days: Int?) {
    ONE_MONTH("۱ ماه", 30),
    THREE_MONTHS("۳ ماه", 90),
    SIX_MONTHS("۶ ماه", 180),
    ONE_YEAR("۱ سال", 365),
    ALL("همه", null)
}

enum class MovingAverageWindow(val label: String, val shortLabel: String, val days: Int?) {
    OFF("خاموش", "خاموش", null),
    MA_7("۷ روزه", "۷ روزه", 7),
    MA_30("۳۰ روزه", "۳۰ روزه", 30),
    MA_90("۹۰ روزه", "۹۰ روزه", 90)
}

enum class TrendSignal(val label: String) {
    BULLISH("روند صعودی"),
    BEARISH("روند نزولی"),
    SIDEWAYS("روند متعادل"),
    INSUFFICIENT("داده ناکافی")
}

data class EnrichedPricePoint(
    val record: PriceRecordEntity,
    val changePercentFromPrevious: Double?,
    val movingAverage: Double?,
    val isDuplicateDate: Boolean
)

data class AssetStatistics(
    val latestPrice: Double?,
    val averagePrice: Double?,
    val minPrice: Double?,
    val maxPrice: Double?,
    val minDate: String?,
    val maxDate: String?,
    val periodChangePercent: Double?,
    val periodChangeAbsolute: Double?,
    val volatilityPercent: Double?,
    val observationCount: Int,
    val trendSignal: TrendSignal,
    val latestMaValue: Double?
)

data class AssetAnalyticsSummary(
    val assetId: Long,
    val assetName: String,
    val unit: String,
    val latestPrice: Double?,
    val periodChangePercent: Double?,
    val averagePrice: Double?,
    val minPrice: Double?,
    val maxPrice: Double?,
    val volatilityPercent: Double?,
    val observationCount: Int,
    val trendSignal: TrendSignal,
    val normalizedSparkline: List<Double>
)

/**
 * Pure financial analytics engine computing all KPIs, moving averages, and period deltas
 * strictly from database records (no hardcoded analytics).
 */
object PriceAnalyticsEngine {

    fun filterByRange(
        records: List<PriceRecordEntity>,
        range: TimeRangeFilter,
        referenceEpochMillis: Long? = null
    ): List<PriceRecordEntity> {
        val sorted = sortChronological(records)
        val days = range.days ?: return sorted
        if (sorted.isEmpty()) return emptyList()
        val anchor = referenceEpochMillis ?: maxOf(
            System.currentTimeMillis(),
            sorted.last().recordedAtEpochMillis
        )
        val cutoff = anchor - days.toLong() * 86_400_000L
        val filtered = sorted.filter { it.recordedAtEpochMillis >= cutoff }
        // If user has historical data older than the cutoff only, still keep empty so UI shows honest state.
        return filtered
    }

    fun sortChronological(records: List<PriceRecordEntity>): List<PriceRecordEntity> {
        return records.sortedWith(
            compareBy<PriceRecordEntity> { it.jalaliDateKey }
                .thenBy { it.recordedAtEpochMillis }
                .thenBy { it.id }
        )
    }

    fun sortNewestFirst(records: List<PriceRecordEntity>): List<PriceRecordEntity> {
        return records.sortedWith(
            compareByDescending<PriceRecordEntity> { it.jalaliDateKey }
                .thenByDescending { it.recordedAtEpochMillis }
                .thenByDescending { it.id }
        )
    }

    /**
     * Computes chronological enriched points including observation-over-observation % delta,
     * duplicate-date markers, and calendar-window moving average (falling back cleanly to rolling
     * observations within the window).
     */
    fun computeEnrichedSeries(
        allAssetRecords: List<PriceRecordEntity>,
        range: TimeRangeFilter,
        maWindow: MovingAverageWindow
    ): List<EnrichedPricePoint> {
        val allSorted = sortChronological(allAssetRecords)
        if (allSorted.isEmpty()) return emptyList()

        val duplicateDates = allSorted
            .groupingBy { it.jalaliDateKey }
            .eachCount()
            .filterValues { it > 1 }
            .keys

        // Build full-history lookup for accurate moving averages even near left edge of filtered range
        val fullEnriched = allSorted.mapIndexed { index, record ->
            val prev = if (index > 0) allSorted[index - 1].value else null
            val delta = if (prev != null && prev != 0.0) {
                ((record.value - prev) / prev) * 100.0
            } else {
                null
            }
            val ma = maWindow.days?.let { windowDays ->
                computeCalendarMovingAverage(allSorted, index, windowDays)
            }
            EnrichedPricePoint(
                record = record,
                changePercentFromPrevious = delta,
                movingAverage = ma,
                isDuplicateDate = record.jalaliDateKey in duplicateDates
            )
        }

        val rangeIds = filterByRange(allSorted, range).map { it.id }.toSet()
        return fullEnriched.filter { it.record.id in rangeIds }
    }

    /**
     * Averages all observations within [windowDays] calendar days ending at [endIndex].
     * For the very first point returns its own value so the dashed MA curve anchors cleanly.
     */
    private fun computeCalendarMovingAverage(
        sorted: List<PriceRecordEntity>,
        endIndex: Int,
        windowDays: Int
    ): Double {
        val endMillis = sorted[endIndex].recordedAtEpochMillis
        val windowStart = endMillis - windowDays.toLong() * 86_400_000L
        var sum = 0.0
        var count = 0
        var i = endIndex
        while (i >= 0 && sorted[i].recordedAtEpochMillis >= windowStart) {
            sum += sorted[i].value
            count++
            i--
        }
        // If sparse monthly records exist and window only captured 1 point, blend with up to 2 prior
        // observations only when windowDays >= 30 so monthly real-estate/asset series still show a meaningful trendline.
        if (count == 1 && endIndex > 0 && windowDays >= 30) {
            val fallbackCount = when (windowDays) {
                30 -> 2
                90 -> 4
                else -> 1
            }
            val start = (endIndex - fallbackCount + 1).coerceAtLeast(0)
            sum = 0.0
            count = 0
            for (k in start..endIndex) {
                sum += sorted[k].value
                count++
            }
        }
        return if (count > 0) sum / count else sorted[endIndex].value
    }

    fun computeStatistics(series: List<EnrichedPricePoint>): AssetStatistics {
        if (series.isEmpty()) {
            return AssetStatistics(
                latestPrice = null,
                averagePrice = null,
                minPrice = null,
                maxPrice = null,
                minDate = null,
                maxDate = null,
                periodChangePercent = null,
                periodChangeAbsolute = null,
                volatilityPercent = null,
                observationCount = 0,
                trendSignal = TrendSignal.INSUFFICIENT,
                latestMaValue = null
            )
        }
        val values = series.map { it.record.value }
        val first = series.first().record
        val latest = series.last().record
        val avg = values.average()
        val minPoint = series.minByOrNull { it.record.value }!!.record
        val maxPoint = series.maxByOrNull { it.record.value }!!.record

        val absChange = latest.value - first.value
        val pctChange = if (series.size >= 2 && first.value != 0.0) {
            (absChange / first.value) * 100.0
        } else {
            null
        }

        val volatility = if (values.size >= 2 && avg != 0.0) {
            val variance = values.map { (it - avg) * (it - avg) }.average()
            (sqrt(variance) / avg) * 100.0
        } else {
            0.0
        }

        val latestMa = series.last().movingAverage
        val trend = when {
            series.size < 2 -> TrendSignal.INSUFFICIENT
            (pctChange ?: 0.0) > 1.5 && (latestMa == null || latest.value >= latestMa) -> TrendSignal.BULLISH
            (pctChange ?: 0.0) < -1.5 && (latestMa == null || latest.value <= latestMa) -> TrendSignal.BEARISH
            (pctChange ?: 0.0) > 2.5 -> TrendSignal.BULLISH
            (pctChange ?: 0.0) < -2.5 -> TrendSignal.BEARISH
            else -> TrendSignal.SIDEWAYS
        }

        return AssetStatistics(
            latestPrice = latest.value,
            averagePrice = avg,
            minPrice = minPoint.value,
            maxPrice = maxPoint.value,
            minDate = minPoint.jalaliDateKey,
            maxDate = maxPoint.jalaliDateKey,
            periodChangePercent = pctChange,
            periodChangeAbsolute = absChange,
            volatilityPercent = volatility,
            observationCount = series.size,
            trendSignal = trend,
            latestMaValue = latestMa
        )
    }

    fun normalizeForComparison(series: List<EnrichedPricePoint>): List<Double> {
        if (series.isEmpty()) return emptyList()
        val base = series.first().record.value
        if (base == 0.0) return series.map { 0.0 }
        return series.map { ((it.record.value - base) / base) * 100.0 }
    }

    /** Formats a Jalali key concisely for X-axis labels (e.g., "آبان" or "15 Aban"). */
    fun formatAxisDateLabel(
        jalaliDateKey: String,
        showDay: Boolean,
        usePersianDigits: Boolean,
        isEnglish: Boolean = false
    ): String {
        val date = SolarHijri.parseIsoKey(jalaliDateKey) ?: return jalaliDateKey
        return if (showDay) date.formatDayMonth(usePersianDigits, isEnglish) else date.localizedMonthName(isEnglish)
    }
}
