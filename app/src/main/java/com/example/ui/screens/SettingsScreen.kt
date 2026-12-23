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
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AssetEntity
import com.example.domain.analytics.MovingAverageWindow
import com.example.domain.analytics.TimeRangeFilter
import com.example.domain.jalali.PersianDigits
import com.example.ui.components.DarkFilterChip
import com.example.ui.components.PriceTrackCard
import com.example.ui.components.PriceTrackLogoMark
import com.example.ui.components.categoryIcon
import com.example.ui.components.categoryIconTint
import com.example.ui.localization.AppLanguage
import com.example.ui.localization.LocalAppStrings
import com.example.ui.theme.BlueBright
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.CardBorderSubtle
import com.example.ui.theme.EmeraldPositive
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.NavyRowSurface
import com.example.ui.theme.RedNegative
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.viewmodel.PriceTrackUiState

@Composable
fun SettingsScreen(
    state: PriceTrackUiState,
    onAddAssetClick: () -> Unit,
    onEditAssetClick: (AssetEntity) -> Unit,
    onDeleteAsset: (AssetEntity) -> Unit,
    onLanguageSelected: (AppLanguage) -> Unit,
    onTogglePersianDigits: (Boolean) -> Unit,
    onDefaultMaChanged: (MovingAverageWindow) -> Unit,
    onDefaultRangeChanged: (TimeRangeFilter) -> Unit,
    onResetDemoData: () -> Unit,
    onBuildJsonBackup: () -> String,
    onBuildCsvExport: () -> String,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val usePersian = state.preferences.usePersianDigits
    var showResetConfirm by remember { mutableStateOf(false) }
    var assetToDelete by remember { mutableStateOf<AssetEntity?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(strings.settingsTitle, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Text(strings.settingsSubtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }

        // Offline Storage & Sync Status Card
        item {
            PriceTrackCard(contentPadding = PaddingValues(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Outlined.CloudOff, contentDescription = null, tint = EmeraldPositive)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(state.syncInfo.modeLabel, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(
                            strings.storageModeDescription,
                            color = TextSecondary,
                            fontSize = 11.5.sp
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(NavyRowSurface)
                        .border(1.dp, CardBorderSubtle, RoundedCornerShape(12.dp))
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    SyncStatCell(strings.storageAssetsLabel, PersianDigits.formatPrice(state.syncInfo.totalAssets.toDouble(), usePersian))
                    SyncStatCell(strings.storageRecordsLabel, PersianDigits.formatPrice(state.syncInfo.totalRecords.toDouble(), usePersian))
                    SyncStatCell(strings.storagePendingLabel, PersianDigits.formatPrice(state.syncInfo.pendingChangesCount.toDouble(), usePersian))
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val json = onBuildJsonBackup()
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "application/json"
                                putExtra(Intent.EXTRA_SUBJECT, strings.exportSubjectJson)
                                putExtra(Intent.EXTRA_TEXT, json)
                            }
                            context.startActivity(Intent.createChooser(intent, strings.exportShareTitleJson))
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Outlined.FileDownload, contentDescription = null, tint = BlueBright, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.padding(2.dp))
                        Text(strings.backupJsonButton, color = TextPrimary, fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = {
                            val csv = onBuildCsvExport()
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/csv"
                                putExtra(Intent.EXTRA_SUBJECT, strings.exportSubjectCsv)
                                putExtra(Intent.EXTRA_TEXT, csv)
                            }
                            context.startActivity(Intent.createChooser(intent, strings.exportShareTitleCsv))
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Outlined.FileDownload, contentDescription = null, tint = EmeraldPositive, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.padding(2.dp))
                        Text(strings.exportCsvButton, color = TextPrimary, fontSize = 12.sp)
                    }
                }
            }
        }

        // Language, Brand & Calculation Preferences
        item {
            PriceTrackCard(contentPadding = PaddingValues(14.dp)) {
                Text(strings.displaySectionTitle, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Spacer(Modifier.height(10.dp))

                Text(strings.languageLabel, color = TextPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
                Text(strings.languageSubtitle, color = TextSecondary, fontSize = 11.sp)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DarkFilterChip(
                        label = AppLanguage.PERSIAN.nativeName,
                        selected = state.preferences.language == AppLanguage.PERSIAN,
                        onClick = { onLanguageSelected(AppLanguage.PERSIAN) },
                        accentColor = BlueBright,
                        modifier = Modifier.weight(1f).testTag("lang_persian_chip")
                    )
                    DarkFilterChip(
                        label = AppLanguage.ENGLISH.nativeName,
                        selected = state.preferences.language == AppLanguage.ENGLISH,
                        onClick = { onLanguageSelected(AppLanguage.ENGLISH) },
                        accentColor = EmeraldPositive,
                        modifier = Modifier.weight(1f).testTag("lang_english_chip")
                    )
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.persianDigitsLabel, color = TextPrimary, fontSize = 13.5.sp)
                        Text(strings.persianDigitsSubtitle, color = TextSecondary, fontSize = 11.sp)
                    }
                    Switch(
                        checked = usePersian,
                        onCheckedChange = onTogglePersianDigits,
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = BluePrimary,
                            checkedThumbColor = TextPrimary
                        ),
                        modifier = Modifier.testTag("persian_digits_switch")
                    )
                }

                Spacer(Modifier.height(10.dp))
                Text(strings.defaultMaTitle, color = TextSecondary, fontSize = 12.sp)
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MovingAverageWindow.entries.forEach { w ->
                        DarkFilterChip(
                            label = strings.maWindowLabel(w),
                            selected = state.preferences.defaultMaWindow == w,
                            onClick = { onDefaultMaChanged(w) },
                            accentColor = EmeraldPositive
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text(strings.defaultRangeTitle, color = TextSecondary, fontSize = 12.sp)
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TimeRangeFilter.entries.forEach { r ->
                        DarkFilterChip(
                            label = strings.timeRangeLabel(r),
                            selected = state.preferences.defaultTimeRange == r,
                            onClick = { onDefaultRangeChanged(r) },
                            accentColor = BluePrimary
                        )
                    }
                }
            }
        }

        // Assets Manager Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "${strings.manageAssetsTitle} (${PersianDigits.formatPrice(state.allAssets.size.toDouble(), usePersian)})",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onAddAssetClick)
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = EmeraldPositive, modifier = Modifier.size(18.dp))
                    Text(strings.newAssetChip, color = EmeraldPositive, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
                }
            }
        }

        items(state.allAssets, key = { it.id }) { asset ->
            val recCount = state.allRecords.count { it.assetId == asset.id }
            PriceTrackCard(
                cornerRadius = 14.dp,
                contentPadding = PaddingValues(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(NavyRowSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = categoryIcon(asset.category),
                            contentDescription = null,
                            tint = categoryIconTint(asset.category),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f).padding(horizontal = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(asset.name, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                        Text(
                            "${strings.categoryTitle(asset.category)} • ${asset.unit} • ${PersianDigits.formatPrice(recCount.toDouble(), usePersian)} ${strings.obsCountUnit}",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                    IconButton(onClick = { onEditAssetClick(asset) }) {
                        Icon(Icons.Outlined.Edit, contentDescription = strings.cdEdit, tint = BlueBright, modifier = Modifier.size(19.dp))
                    }
                    IconButton(onClick = { assetToDelete = asset }) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = strings.cdDelete, tint = RedNegative, modifier = Modifier.size(19.dp))
                    }
                }
            }
        }

        // Reset demo data
        item {
            PriceTrackCard(contentPadding = PaddingValues(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.resetDemoTitle, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                        Text(strings.resetDemoSubtitle, color = TextSecondary, fontSize = 11.sp)
                    }
                    IconButton(onClick = { showResetConfirm = true }) {
                        Icon(Icons.Outlined.Restore, contentDescription = strings.resetButton, tint = RedNegative)
                    }
                }
            }
        }

        // Unified Global Brand About Card
        item {
            PriceTrackCard(contentPadding = PaddingValues(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PriceTrackLogoMark(modifier = Modifier.size(32.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(strings.aboutVersionTitle, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(strings.aboutDescription, color = TextSecondary, fontSize = 11.5.sp)
                    }
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = NavyElevated,
            title = { Text(strings.resetDemoTitle, color = TextPrimary) },
            text = { Text(strings.resetDemoConfirmBody, color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        onResetDemoData()
                        showResetConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RedNegative)
                ) { Text(strings.resetButton, color = TextPrimary) }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text(strings.cancelButton, color = TextSecondary) }
            }
        )
    }

    val pendingDel = assetToDelete
    if (pendingDel != null) {
        AlertDialog(
            onDismissRequest = { assetToDelete = null },
            containerColor = NavyElevated,
            title = { Text(strings.confirmDeleteAssetTitle, color = TextPrimary) },
            text = { Text(strings.errDeleteAssetBody(pendingDel.name), color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteAsset(pendingDel)
                        assetToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RedNegative)
                ) { Text(strings.deleteButton, color = TextPrimary) }
            },
            dismissButton = {
                TextButton(onClick = { assetToDelete = null }) { Text(strings.cancelButton, color = TextSecondary) }
            }
        )
    }
}

@Composable
private fun SyncStatCell(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = EmeraldPositive, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text(label, color = TextSecondary, fontSize = 11.sp)
    }
}
