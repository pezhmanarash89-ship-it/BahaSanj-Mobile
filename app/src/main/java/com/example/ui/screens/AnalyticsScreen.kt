package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AssetCategory
import com.example.domain.analytics.AssetAnalyticsSummary
import com.example.domain.analytics.MovingAverageWindow
import com.example.domain.analytics.TimeRangeFilter
import com.example.domain.analytics.TrendSignal
import com.example.domain.jalali.PersianDigits
import com.example.ui.components.ComparisonLineChart
import com.example.ui.components.DarkFilterChip
import com.example.ui.components.PercentageBadge
import com.example.ui.components.PriceTrackCard
import com.example.ui.localization.LocalAppStrings
import com.example.ui.theme.BlueBright
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.CardBorderSubtle
import com.example.ui.theme.EmeraldBadgeBg
import com.example.ui.theme.EmeraldPositive
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBadgeBg
import com.example.ui.theme.NavyRowSurface
import com.example.ui.theme.RedBadgeBg
import com.example.ui.theme.RedNegative
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.viewmodel.PriceTrackUiState

private val SERIES_COLORS = listOf(
    BlueBright,
    EmeraldPositive,
    GoldAccent,
    Color(0xFFC084FC),
    RedNegative
)

@Composable
fun AnalyticsScreen(
    state: PriceTrackUiState,
    onCategorySelected: (AssetCategory) -> Unit,
    onAssetSelected: (Long) -> Unit,
    onTimeRangeSelected: (TimeRangeFilter) -> Unit,
    onMaWindowSelected: (MovingAverageWindow) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val usePersian = state.preferences.usePersianDigits
    val activeAsset = state.selectedAsset
    val stats = state.stats

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = strings.analyticsTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Text(
                    text = strings.analyticsSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        // Category filter chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AssetCategory.entries.forEach { cat ->
                    DarkFilterChip(
                        label = strings.categoryTitle(cat),
                        selected = state.selectedCategory == cat,
                        onClick = { onCategorySelected(cat) }
                    )
                }
            }
        }

        // Time range & MA selector
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TimeRangeFilter.entries.forEach { range ->
                    DarkFilterChip(
                        label = strings.timeRangeLabel(range),
                        selected = state.selectedTimeRange == range,
                        onClick = { onTimeRangeSelected(range) },
                        accentColor = BluePrimary
                    )
                }
                MovingAverageWindow.entries.filter { it != MovingAverageWindow.OFF }.forEach { w ->
                    DarkFilterChip(
                        label = "MA ${strings.maWindowShortLabel(w)}",
                        selected = state.selectedMaWindow == w,
                        onClick = { onMaWindowSelected(w) },
                        accentColor = EmeraldPositive
                    )
                }
            }
        }

        // Technical Summary for Active Asset
        if (activeAsset != null) {
            item {
                val (trendFg, trendBg) = when (stats.trendSignal) {
                    TrendSignal.BULLISH -> EmeraldPositive to EmeraldBadgeBg
                    TrendSignal.BEARISH -> RedNegative to RedBadgeBg
                    TrendSignal.SIDEWAYS -> GoldAccent to GoldBadgeBg
                    TrendSignal.INSUFFICIENT -> TextSecondary to NavyRowSurface
                }

                PriceTrackCard(contentPadding = PaddingValues(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Insights, contentDescription = null, tint = BlueBright)
                            Column {
                                Text(activeAsset.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text("${strings.techSummaryPrefix} ${strings.timeRangeLabel(state.selectedTimeRange)}", color = TextSecondary, fontSize = 11.sp)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(trendBg)
                                .border(1.dp, trendFg.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(strings.trendLabel(stats.trendSignal), color = trendFg, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DetailMetricBox(
                            icon = Icons.Rounded.Speed,
                            title = strings.volatilityLabel,
                            value = stats.volatilityPercent?.let {
                                PersianDigits.formatPercent(it, usePersian).removePrefix("+")
                            } ?: "—",
                            tint = GoldAccent,
                            modifier = Modifier.weight(1f)
                        )
                        DetailMetricBox(
                            icon = Icons.Rounded.Timeline,
                            title = strings.maLabel,
                            value = stats.latestMaValue?.let {
                                PersianDigits.formatPrice(it, usePersian, compact = true)
                            } ?: "—",
                            tint = EmeraldPositive,
                            modifier = Modifier.weight(1f)
                        )
                        DetailMetricBox(
                            icon = Icons.Rounded.AutoGraph,
                            title = strings.observationsLabel,
                            value = PersianDigits.formatPrice(stats.observationCount.toDouble(), usePersian),
                            tint = BlueBright,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (stats.minDate != null && stats.maxDate != null) {
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${strings.minPriceDatePrefix} ${if (usePersian) PersianDigits.toPersian(stats.minDate) else stats.minDate}",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                            Text(
                                text = "${strings.maxPriceDatePrefix} ${if (usePersian) PersianDigits.toPersian(stats.maxDate) else stats.maxDate}",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        // Cross-Asset Comparison Chart (% return normalized)
        item {
            val compSeries = state.categorySummaries.take(5).mapIndexed { idx, summary ->
                Triple(
                    summary.assetName,
                    SERIES_COLORS[idx % SERIES_COLORS.size],
                    summary.normalizedSparkline
                )
            }
            PriceTrackCard(contentPadding = PaddingValues(14.dp)) {
                Text(
                    text = strings.comparisonChartTitle(strings.categoryTitle(state.selectedCategory)),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = strings.comparisonChartSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextTertiary
                )
                Spacer(Modifier.height(8.dp))
                ComparisonLineChart(
                    seriesList = compSeries,
                    usePersianDigits = usePersian
                )
            }
        }

        // Ranked List of Category Assets
        item {
            Text(
                text = strings.rankingTitle(strings.categoryTitle(state.selectedCategory)),
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        val ranked = state.categorySummaries.sortedByDescending { it.periodChangePercent ?: Double.NEGATIVE_INFINITY }
        if (ranked.isEmpty()) {
            item {
                PriceTrackCard {
                    Text(
                        strings.noAssetsInCategory,
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            items(ranked, key = { it.assetId }) { summary ->
                AssetRankingRow(
                    summary = summary,
                    selected = summary.assetId == activeAsset?.id,
                    usePersianDigits = usePersian,
                    onClick = { onAssetSelected(summary.assetId) }
                )
            }
        }
    }
}

@Composable
private fun DetailMetricBox(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(NavyRowSurface)
            .border(1.dp, CardBorderSubtle, RoundedCornerShape(12.dp))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Text(value, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1)
        Text(title, color = TextSecondary, fontSize = 10.sp, maxLines = 1)
    }
}

@Composable
private fun AssetRankingRow(
    summary: AssetAnalyticsSummary,
    selected: Boolean,
    usePersianDigits: Boolean,
    onClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    val border = if (selected) BlueBright else CardBorderSubtle
    PriceTrackCard(
        cornerRadius = 14.dp,
        borderColor = border,
        contentPadding = PaddingValues(12.dp),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = summary.assetName,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${strings.averageShort}: ${summary.averagePrice?.let { PersianDigits.formatPrice(it, usePersianDigits, compact = true) } ?: "—"} ${summary.unit} • ${strings.trendLabel(summary.trendSignal)}",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = summary.latestPrice?.let {
                        "${PersianDigits.formatPrice(it, usePersianDigits, compact = true)} ${summary.unit}"
                    } ?: "—",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                PercentageBadge(
                    percentChange = summary.periodChangePercent,
                    usePersianDigits = usePersianDigits,
                    large = false
                )
            }
        }
    }
}
