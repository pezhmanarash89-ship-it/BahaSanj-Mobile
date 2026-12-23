package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AssetCategory
import com.example.data.model.AssetEntity
import com.example.data.model.PriceRecordEntity
import com.example.domain.analytics.PriceAnalyticsEngine
import com.example.domain.jalali.PersianDigits
import com.example.domain.jalali.SolarHijri
import com.example.ui.components.DarkFilterChip
import com.example.ui.components.JalaliDatePickerDialog
import com.example.ui.components.PercentageBadge
import com.example.ui.components.PriceTrackCard
import com.example.ui.localization.LocalAppStrings
import com.example.ui.theme.BlueBright
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardBorderSubtle
import com.example.ui.theme.EmeraldPositive
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBadgeBg
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.NavyRowSurface
import com.example.ui.theme.RedNegative
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.viewmodel.HistorySortOrder
import com.example.ui.viewmodel.PriceTrackUiState

private data class HistoryEntryView(
    val record: PriceRecordEntity,
    val asset: AssetEntity?,
    val deltaPercent: Double?,
    val isDuplicateDate: Boolean
)

@Composable
fun HistoryScreen(
    state: PriceTrackUiState,
    onSearchChanged: (String) -> Unit,
    onCategoryFilterChanged: (AssetCategory?) -> Unit,
    onAssetFilterChanged: (Long?) -> Unit,
    onDateRangeChanged: (String?, String?) -> Unit,
    onSortOrderChanged: (HistorySortOrder) -> Unit,
    onClearFilters: () -> Unit,
    onEditRecord: (PriceRecordEntity) -> Unit,
    onDeleteRecord: (PriceRecordEntity) -> Unit,
    onBuildCsvExport: () -> String,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val usePersian = state.preferences.usePersianDigits
    val assetMap = remember(state.allAssets) { state.allAssets.associateBy { it.id } }

    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }
    var recordToDelete by remember { mutableStateOf<PriceRecordEntity?>(null) }

    // Pre-compute per-asset observation-over-observation deltas & duplicate dates
    val entries = remember(
        state.allRecords,
        assetMap,
        state.historySearchQuery,
        state.historyCategoryFilter,
        state.historyAssetFilterId,
        state.historyStartDateKey,
        state.historyEndDateKey,
        state.historySortOrder
    ) {
        val grouped = state.allRecords.groupBy { it.assetId }
        val enrichedList = mutableListOf<HistoryEntryView>()
        grouped.forEach { (_, recs) ->
            val sorted = PriceAnalyticsEngine.sortChronological(recs)
            val dupKeys = sorted.groupingBy { it.jalaliDateKey }.eachCount().filterValues { it > 1 }.keys
            sorted.forEachIndexed { idx, rec ->
                val prev = if (idx > 0) sorted[idx - 1].value else null
                val delta = if (prev != null && prev != 0.0) ((rec.value - prev) / prev) * 100.0 else null
                enrichedList.add(
                    HistoryEntryView(
                        record = rec,
                        asset = assetMap[rec.assetId],
                        deltaPercent = delta,
                        isDuplicateDate = rec.jalaliDateKey in dupKeys
                    )
                )
            }
        }

        val query = state.historySearchQuery.trim().lowercase()
        val filtered = enrichedList.filter { item ->
            val catOk = state.historyCategoryFilter == null || item.asset?.category == state.historyCategoryFilter
            val assetOk = state.historyAssetFilterId == null || item.record.assetId == state.historyAssetFilterId
            val startOk = state.historyStartDateKey == null || item.record.jalaliDateKey >= state.historyStartDateKey
            val endOk = state.historyEndDateKey == null || item.record.jalaliDateKey <= state.historyEndDateKey
            val searchOk = query.isEmpty() ||
                (item.asset?.name?.lowercase()?.contains(query) == true) ||
                item.record.source.lowercase().contains(query) ||
                item.record.note.lowercase().contains(query) ||
                item.record.jalaliDateKey.contains(PersianDigits.toEnglish(query))
            catOk && assetOk && startOk && endOk && searchOk
        }

        when (state.historySortOrder) {
            HistorySortOrder.NEWEST -> filtered.sortedWith(
                compareByDescending<HistoryEntryView> { it.record.jalaliDateKey }
                    .thenByDescending { it.record.id }
            )
            HistorySortOrder.OLDEST -> filtered.sortedWith(
                compareBy<HistoryEntryView> { it.record.jalaliDateKey }
                    .thenBy { it.record.id }
            )
            HistorySortOrder.HIGHEST -> filtered.sortedByDescending { it.record.value }
            HistorySortOrder.LOWEST -> filtered.sortedBy { it.record.value }
        }
    }

    val hasActiveFilter = state.historySearchQuery.isNotBlank() ||
        state.historyCategoryFilter != null ||
        state.historyAssetFilterId != null ||
        state.historyStartDateKey != null ||
        state.historyEndDateKey != null

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(strings.historyTitle, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                    Text(
                        "${PersianDigits.formatPrice(entries.size.toDouble(), usePersian)} ${strings.historyCountSuffix}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                IconButton(
                    onClick = {
                        val csv = onBuildCsvExport()
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/csv"
                            putExtra(Intent.EXTRA_SUBJECT, strings.exportSubjectCsv)
                            putExtra(Intent.EXTRA_TEXT, csv)
                        }
                        context.startActivity(Intent.createChooser(intent, strings.exportShareTitleCsv))
                    },
                    modifier = Modifier.testTag("export_csv_button")
                ) {
                    Icon(Icons.Outlined.FileDownload, contentDescription = strings.exportCsvButton, tint = EmeraldPositive)
                }
            }
        }

        // Search input
        item {
            OutlinedTextField(
                value = state.historySearchQuery,
                onValueChange = onSearchChanged,
                placeholder = { Text(strings.searchPlaceholder, color = TextTertiary, fontSize = 12.5.sp) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = TextSecondary) },
                trailingIcon = {
                    if (state.historySearchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChanged("") }) {
                            Icon(Icons.Outlined.Close, contentDescription = strings.clearFilters, tint = TextSecondary)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BlueBright,
                    unfocusedBorderColor = CardBorder,
                    focusedContainerColor = NavyRowSurface,
                    unfocusedContainerColor = NavyRowSurface,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier.fillMaxWidth().testTag("history_search_input")
            )
        }

        // Category Filter Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DarkFilterChip(
                    label = strings.allCategoriesChip,
                    selected = state.historyCategoryFilter == null,
                    onClick = { onCategoryFilterChanged(null) }
                )
                AssetCategory.entries.forEach { cat ->
                    DarkFilterChip(
                        label = strings.categoryTitle(cat),
                        selected = state.historyCategoryFilter == cat,
                        onClick = { onCategoryFilterChanged(cat) }
                    )
                }
            }
        }

        // Solar Hijri Date Range Filter & Clear
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DateRangeButton(
                    label = state.historyStartDateKey?.let {
                        "${if (usePersian) PersianDigits.toPersian(it) else it}"
                    } ?: strings.fromDate,
                    onClick = { showStartPicker = true },
                    modifier = Modifier.weight(1f)
                )
                DateRangeButton(
                    label = state.historyEndDateKey?.let {
                        "${if (usePersian) PersianDigits.toPersian(it) else it}"
                    } ?: strings.toDate,
                    onClick = { showEndPicker = true },
                    modifier = Modifier.weight(1f)
                )
                if (hasActiveFilter) {
                    TextButton(onClick = onClearFilters, modifier = Modifier.height(48.dp)) {
                        Text(strings.clearFilters, color = RedNegative, fontSize = 12.sp)
                    }
                }
            }
        }

        // Sort order chips
        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HistorySortOrder.entries.forEach { order ->
                    DarkFilterChip(
                        label = strings.sortOrderLabel(order),
                        selected = state.historySortOrder == order,
                        onClick = { onSortOrderChanged(order) },
                        accentColor = EmeraldPositive
                    )
                }
            }
        }

        if (entries.isEmpty()) {
            item {
                PriceTrackCard(contentPadding = PaddingValues(24.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(strings.noFilteredRecords, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                        Text(strings.adjustFiltersHint, color = TextSecondary, fontSize = 12.sp)
                    }
                }
            }
        } else {
            items(entries, key = { it.record.id }) { entry ->
                FullHistoryRecordCard(
                    entry = entry,
                    usePersianDigits = usePersian,
                    onEdit = { onEditRecord(entry.record) },
                    onDelete = { recordToDelete = entry.record }
                )
            }
        }
    }

    if (showStartPicker) {
        JalaliDatePickerDialog(
            initialDate = state.historyStartDateKey?.let { SolarHijri.parseIsoKey(it) }
                ?: SolarHijri.addMonths(SolarHijri.today(), -3),
            usePersianDigits = usePersian,
            title = strings.startDatePickerTitle,
            onDismiss = { showStartPicker = false },
            onConfirm = {
                onDateRangeChanged(it.toIsoKey(), state.historyEndDateKey)
                showStartPicker = false
            }
        )
    }

    if (showEndPicker) {
        JalaliDatePickerDialog(
            initialDate = state.historyEndDateKey?.let { SolarHijri.parseIsoKey(it) } ?: SolarHijri.today(),
            usePersianDigits = usePersian,
            title = strings.endDatePickerTitle,
            onDismiss = { showEndPicker = false },
            onConfirm = {
                onDateRangeChanged(state.historyStartDateKey, it.toIsoKey())
                showEndPicker = false
            }
        )
    }

    val pending = recordToDelete
    if (pending != null) {
        AlertDialog(
            onDismissRequest = { recordToDelete = null },
            containerColor = NavyElevated,
            title = { Text(strings.confirmDeleteRecordTitle, color = TextPrimary) },
            text = {
                Text(
                    "${if (usePersian) PersianDigits.toPersian(pending.jalaliDateKey) else pending.jalaliDateKey} — ${PersianDigits.formatPrice(pending.value, usePersian)} ${pending.unit}",
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteRecord(pending)
                        recordToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RedNegative)
                ) { Text(strings.deleteButton, color = TextPrimary) }
            },
            dismissButton = {
                TextButton(onClick = { recordToDelete = null }) { Text(strings.cancelButton, color = TextSecondary) }
            }
        )
    }
}

@Composable
private fun DateRangeButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(NavyRowSurface)
            .border(1.dp, CardBorderSubtle, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = BlueBright, modifier = Modifier.size(16.dp))
        Text(label, color = TextPrimary, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun FullHistoryRecordCard(
    entry: HistoryEntryView,
    usePersianDigits: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val strings = LocalAppStrings.current
    val rec = entry.record
    val dateStr = if (usePersianDigits) PersianDigits.toPersian(rec.jalaliDateKey) else rec.jalaliDateKey
    PriceTrackCard(
        cornerRadius = 14.dp,
        contentPadding = PaddingValues(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = entry.asset?.name ?: strings.deletedAssetLabel,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp
                    )
                    if (entry.asset != null) {
                        Text(
                            text = strings.categoryTitle(entry.asset.category),
                            color = BlueBright,
                            fontSize = 10.5.sp
                        )
                    }
                    if (entry.isDuplicateDate) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(GoldBadgeBg)
                                .padding(horizontal = 5.dp, vertical = 1.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(11.dp))
                            Text(strings.duplicateDateBadge, color = GoldAccent, fontSize = 9.5.sp)
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(dateStr, color = TextSecondary, fontSize = 11.5.sp)
                    Text("•", color = TextTertiary, fontSize = 11.sp)
                    Text(rec.source, color = TextTertiary, fontSize = 11.sp)
                }
                if (rec.note.isNotBlank()) {
                    Text(rec.note, color = TextSecondary, fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }

            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "${PersianDigits.formatPrice(rec.value, usePersianDigits)} ${rec.unit}",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                PercentageBadge(
                    percentChange = entry.deltaPercent,
                    usePersianDigits = usePersianDigits,
                    large = false
                )
            }

            Row {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Outlined.Edit, contentDescription = strings.cdEdit, tint = BlueBright, modifier = Modifier.size(19.dp))
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = strings.cdDelete, tint = RedNegative, modifier = Modifier.size(19.dp))
                }
            }
        }
    }
}
