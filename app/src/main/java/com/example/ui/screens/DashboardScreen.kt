package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AssetCategory
import com.example.data.model.AssetEntity
import com.example.data.model.PriceRecordEntity
import com.example.domain.analytics.EnrichedPricePoint
import com.example.domain.analytics.MovingAverageWindow
import com.example.domain.analytics.TimeRangeFilter
import com.example.domain.jalali.PersianDigits
import com.example.ui.components.CategoryThumbnail
import com.example.ui.components.DarkFilterChip
import com.example.ui.components.InteractivePriceChart
import com.example.ui.components.PercentageBadge
import com.example.ui.components.PriceTrackCard
import com.example.ui.components.PriceTrackHeader
import com.example.ui.components.PrimaryGradientButton
import com.example.ui.components.StatMetricCard
import com.example.ui.components.categoryIcon
import com.example.ui.components.categoryIconTint
import com.example.ui.localization.LocalAppStrings
import com.example.ui.theme.BlueBright
import com.example.ui.theme.BlueDeep
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardBorderSubtle
import com.example.ui.theme.EmeraldPositive
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.NavyRowSurface
import com.example.ui.theme.NavySurfaceInner
import com.example.ui.theme.RedNegative
import com.example.ui.theme.StatBlueBottom
import com.example.ui.theme.StatBlueTop
import com.example.ui.theme.StatGoldBottom
import com.example.ui.theme.StatGoldTop
import com.example.ui.theme.StatSlateBottom
import com.example.ui.theme.StatSlateTop
import com.example.ui.theme.StatTealBottom
import com.example.ui.theme.StatTealTop
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.viewmodel.PriceTrackUiState

@Composable
fun DashboardScreen(
    state: PriceTrackUiState,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit,
    onCategorySelected: (AssetCategory) -> Unit,
    onAssetSelected: (Long) -> Unit,
    onAddAssetClick: () -> Unit,
    onEditAssetClick: (AssetEntity) -> Unit,
    onTimeRangeSelected: (TimeRangeFilter) -> Unit,
    onMaWindowSelected: (MovingAverageWindow) -> Unit,
    onChartPointSelected: (Int?) -> Unit,
    onAddPriceClick: () -> Unit,
    onEditRecordClick: (PriceRecordEntity) -> Unit,
    onDeleteRecord: (PriceRecordEntity) -> Unit,
    onViewAllHistoryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val usePersian = state.preferences.usePersianDigits
    val activeAsset = state.selectedAsset
    val unitLabel = activeAsset?.unit ?: state.selectedCategory.defaultUnit
    var recordToDelete by remember { mutableStateOf<PriceRecordEntity?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // A. Header
        item {
            PriceTrackHeader(
                hasUnreadAlerts = state.notifications.any { it.isPositive != null },
                onNotificationsClick = onNotificationsClick,
                onProfileClick = onProfileClick
            )
        }

        // B. 6-Category Horizontal Pill Navigation Bar
        item {
            CategorySelectorBar(
                selectedCategory = state.selectedCategory,
                onCategorySelected = onCategorySelected,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }

        // C. Asset Selector Strip within Category + Quick Add Asset
        item {
            AssetSelectorStrip(
                assets = state.categoryAssets,
                selectedAssetId = activeAsset?.id,
                onAssetSelected = onAssetSelected,
                onAddAssetClick = onAddAssetClick,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
        }

        // D. Dedicated Price Analytics Card
        item {
            PriceTrackCard(
                modifier = Modifier.padding(horizontal = 12.dp),
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(14.dp)
            ) {
                // Hero Asset Row: Thumbnail + Category/Asset Name + % Change Pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CategoryThumbnail(
                        category = state.selectedCategory,
                        modifier = Modifier.width(106.dp).height(76.dp)
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = strings.categoryTitle(state.selectedCategory),
                            color = TextPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = activeAsset?.name ?: strings.noAssetSelected,
                                color = TextSecondary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (activeAsset != null) {
                                IconButton(
                                    onClick = { onEditAssetClick(activeAsset) },
                                    modifier = Modifier.testTag("edit_selected_asset_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Edit,
                                        contentDescription = strings.cdEdit,
                                        tint = TextTertiary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Percentage Change Badge matching mockup
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        PercentageBadge(
                            percentChange = state.stats.periodChangePercent,
                            usePersianDigits = usePersian,
                            large = true
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = strings.vsPeriodStart,
                            color = TextSecondary,
                            fontSize = 10.sp,
                            maxLines = 1
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Interactive Line Chart (with MA dashed overlay & legend & tooltip)
                InteractivePriceChart(
                    series = state.chartSeries,
                    unit = unitLabel,
                    maWindow = state.selectedMaWindow,
                    selectedIndex = state.selectedChartIndex,
                    usePersianDigits = usePersian,
                    onPointSelected = onChartPointSelected
                )

                Spacer(Modifier.height(8.dp))

                // Compact Filter Row: Time Range + Moving Average window selector
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TimeRangeFilter.entries.forEach { range ->
                        DarkFilterChip(
                            label = strings.timeRangeLabel(range),
                            selected = state.selectedTimeRange == range,
                            onClick = { onTimeRangeSelected(range) },
                            accentColor = BluePrimary
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    MovingAverageWindow.entries.forEach { window ->
                        DarkFilterChip(
                            label = if (window == MovingAverageWindow.OFF) strings.maOffChip else "MA ${strings.maWindowShortLabel(window)}",
                            selected = state.selectedMaWindow == window,
                            onClick = { onMaWindowSelected(window) },
                            accentColor = EmeraldPositive
                        )
                    }
                }
            }
        }

        // E. Statistical Summary — 4 compact metric cards in a row (calculated strictly from DB)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatMetricCard(
                    icon = Icons.Rounded.TrendingUp,
                    iconTint = BlueBright,
                    valueText = state.stats.latestPrice?.let {
                        PersianDigits.formatPrice(it, usePersian, compact = true)
                    } ?: "—",
                    label = strings.statLatest,
                    unitSubtitle = unitLabel,
                    topColor = StatBlueTop,
                    bottomColor = StatBlueBottom,
                    modifier = Modifier.weight(1f)
                )
                StatMetricCard(
                    icon = Icons.Rounded.Functions,
                    iconTint = Color(0xFFB5C7DE),
                    valueText = state.stats.averagePrice?.let {
                        PersianDigits.formatPrice(it, usePersian, compact = true)
                    } ?: "—",
                    label = strings.statAverage,
                    unitSubtitle = unitLabel,
                    topColor = StatSlateTop,
                    bottomColor = StatSlateBottom,
                    modifier = Modifier.weight(1f)
                )
                StatMetricCard(
                    icon = Icons.Rounded.ArrowDownward,
                    iconTint = EmeraldPositive,
                    valueText = state.stats.minPrice?.let {
                        PersianDigits.formatPrice(it, usePersian, compact = true)
                    } ?: "—",
                    label = strings.statMin,
                    unitSubtitle = unitLabel,
                    topColor = StatTealTop,
                    bottomColor = StatTealBottom,
                    modifier = Modifier.weight(1f)
                )
                StatMetricCard(
                    icon = Icons.Rounded.EmojiEvents,
                    iconTint = GoldAccent,
                    valueText = state.stats.maxPrice?.let {
                        PersianDigits.formatPrice(it, usePersian, compact = true)
                    } ?: "—",
                    label = strings.statMax,
                    unitSubtitle = unitLabel,
                    topColor = StatGoldTop,
                    bottomColor = StatGoldBottom,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // F. Historical Price Records Card
        item {
            PriceTrackCard(
                modifier = Modifier.padding(horizontal = 12.dp),
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = TextPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = strings.sectionHistory,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                    }

                    Row(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onViewAllHistoryClick)
                            .padding(horizontal = 8.dp)
                            .testTag("view_all_history_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = strings.actionViewAll,
                            color = BlueBright,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = null,
                            tint = BlueBright,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))

                if (state.recentHistory.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = strings.noRecordsYet,
                            color = TextSecondary,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.recentHistory.forEach { point ->
                            DashboardHistoryRow(
                                point = point,
                                usePersianDigits = usePersian,
                                onEdit = { onEditRecordClick(point.record) },
                                onDelete = { recordToDelete = point.record }
                            )
                        }
                    }
                }
            }
        }

        // G. Prominent Add New Price Button
        item {
            PrimaryGradientButton(
                text = strings.ctaAddPrice,
                onClick = onAddPriceClick,
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .testTag("add_new_price_cta")
            )
        }
    }

    val pendingDel = recordToDelete
    if (pendingDel != null) {
        AlertDialog(
            onDismissRequest = { recordToDelete = null },
            containerColor = NavyElevated,
            title = { Text(strings.confirmDeleteRecordTitle, color = TextPrimary) },
            text = {
                Text(
                    "${if (usePersian) PersianDigits.toPersian(pendingDel.jalaliDateKey) else pendingDel.jalaliDateKey} — ${PersianDigits.formatPrice(pendingDel.value, usePersian)} ${pendingDel.unit}",
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteRecord(pendingDel)
                        recordToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RedNegative)
                ) {
                    Text(strings.deleteButton, color = TextPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { recordToDelete = null }) {
                    Text(strings.cancelButton, color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun CategorySelectorBar(
    selectedCategory: AssetCategory,
    onCategorySelected: (AssetCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val barShape = RoundedCornerShape(18.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(barShape)
            .background(NavySurfaceInner)
            .border(1.dp, CardBorderSubtle, barShape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AssetCategory.entries.forEach { category ->
            val selected = category == selectedCategory
            val labelColor by animateColorAsState(
                targetValue = if (selected) TextPrimary else TextSecondary,
                animationSpec = spring(),
                label = "catLabel"
            )
            val iconColor by animateColorAsState(
                targetValue = if (selected) TextPrimary else categoryIconTint(category),
                animationSpec = spring(),
                label = "catIcon"
            )
            val itemShape = RoundedCornerShape(14.dp)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(60.dp)
                    .clip(itemShape)
                    .then(
                        if (selected) {
                            Modifier
                                .background(
                                    Brush.verticalGradient(listOf(BlueBright, BlueDeep))
                                )
                                .border(1.dp, Color(0xFF7FD0FF).copy(alpha = 0.5f), itemShape)
                        } else {
                            Modifier
                        }
                    )
                    .clickable { onCategorySelected(category) }
                    .testTag("category_tab_${category.id.lowercase()}"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = categoryIcon(category),
                    contentDescription = strings.categoryTitle(category),
                    tint = iconColor,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = strings.categoryTitle(category),
                    color = labelColor,
                    fontSize = 10.5.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun AssetSelectorStrip(
    assets: List<AssetEntity>,
    selectedAssetId: Long?,
    onAssetSelected: (Long) -> Unit,
    onAddAssetClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        assets.forEach { asset ->
            val selected = asset.id == selectedAssetId
            DarkFilterChip(
                label = asset.name,
                selected = selected,
                onClick = { onAssetSelected(asset.id) },
                accentColor = BlueBright,
                modifier = Modifier.testTag("asset_chip_${asset.id}")
            )
        }
        // Add Asset button
        Box(
            modifier = Modifier
                .height(48.dp)
                .clickable(onClick = onAddAssetClick)
                .testTag("add_asset_button"),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(NavyRowSurface)
                    .border(1.dp, EmeraldPositive.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = strings.cdAddAsset,
                    tint = EmeraldPositive,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = strings.newAssetChip,
                    color = EmeraldPositive,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun DashboardHistoryRow(
    point: EnrichedPricePoint,
    usePersianDigits: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val strings = LocalAppStrings.current
    var menuExpanded by remember { mutableStateOf(false) }
    val dateDisplay = if (usePersianDigits) {
        PersianDigits.toPersian(point.record.jalaliDateKey)
    } else {
        point.record.jalaliDateKey
    }
    val valueDisplay = "${PersianDigits.formatPrice(point.record.value, usePersianDigits)} ${point.record.unit}"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(NavyRowSurface.copy(alpha = 0.72f))
            .border(1.dp, CardBorderSubtle, RoundedCornerShape(12.dp))
            .padding(start = 10.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Calendar + Solar Hijri date
        Row(
            modifier = Modifier.weight(1.1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.CalendarToday,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = dateDisplay,
                color = TextPrimary,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }

        // Percentage delta vs previous observation
        Box(
            modifier = Modifier.weight(0.75f),
            contentAlignment = Alignment.Center
        ) {
            PercentageBadge(
                percentChange = point.changePercentFromPrevious,
                usePersianDigits = usePersianDigits,
                large = false
            )
        }

        // Recorded value + unit
        Text(
            text = valueDisplay,
            color = TextPrimary,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1.2f)
        )

        // Overflow menu (Edit / Delete) with guaranteed 48.dp touch target
        Box {
            IconButton(
                onClick = { menuExpanded = true },
                modifier = Modifier.testTag("record_menu_${point.record.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = strings.cdMoreOptions,
                    tint = TextSecondary,
                    modifier = Modifier.size(19.dp)
                )
            }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                modifier = Modifier.background(NavyElevated)
            ) {
                DropdownMenuItem(
                    text = { Text(strings.cdEdit, color = TextPrimary) },
                    leadingIcon = { Icon(Icons.Outlined.Edit, contentDescription = null, tint = BlueBright) },
                    onClick = {
                        menuExpanded = false
                        onEdit()
                    }
                )
                DropdownMenuItem(
                    text = { Text(strings.cdDelete, color = RedNegative) },
                    leadingIcon = { Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = RedNegative) },
                    onClick = {
                        menuExpanded = false
                        onDelete()
                    }
                )
            }
        }
    }
}
