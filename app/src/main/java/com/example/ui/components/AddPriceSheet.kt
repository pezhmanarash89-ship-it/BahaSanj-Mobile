package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AssetEntity
import com.example.data.model.PriceRecordEntity
import com.example.domain.jalali.JalaliDate
import com.example.domain.jalali.PersianDigits
import com.example.domain.jalali.SolarHijri
import com.example.ui.localization.AppLanguage
import com.example.ui.localization.LocalAppStrings
import com.example.ui.theme.BlueBright
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardBorderSubtle
import com.example.ui.theme.EmeraldPositive
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.NavyRowSurface
import com.example.ui.theme.RedNegative
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPriceBottomSheet(
    assets: List<AssetEntity>,
    initialAssetId: Long?,
    editingRecord: PriceRecordEntity?,
    usePersianDigits: Boolean,
    onCheckDuplicate: suspend (assetId: Long, dateKey: String) -> PriceRecordEntity?,
    onSave: (
        editingRecordId: Long?,
        assetId: Long,
        value: Double,
        jalaliDateKey: String,
        unit: String,
        source: String,
        note: String,
        replaceRecordId: Long?
    ) -> Unit,
    onCreateAssetRequested: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val isEnglish = strings.language == AppLanguage.ENGLISH
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    val defaultAsset = remember(assets, initialAssetId, editingRecord) {
        when {
            editingRecord != null -> assets.firstOrNull { it.id == editingRecord.assetId }
            initialAssetId != null -> assets.firstOrNull { it.id == initialAssetId }
            else -> assets.firstOrNull()
        } ?: assets.firstOrNull()
    }

    var selectedAsset by remember { mutableStateOf(defaultAsset) }
    var valueText by remember {
        mutableStateOf(
            if (editingRecord != null) {
                PersianDigits.formatPrice(editingRecord.value, usePersianDigits = false).replace(",", "")
            } else ""
        )
    }
    var selectedDate by remember {
        mutableStateOf(
            editingRecord?.let { SolarHijri.parseIsoKey(it.jalaliDateKey) } ?: SolarHijri.today()
        )
    }
    var unitText by remember {
        mutableStateOf(
            editingRecord?.unit
                ?: defaultAsset?.unit
                ?: strings.categoryDefaultUnit(com.example.data.model.AssetCategory.OTHER)
        )
    }
    var sourceText by remember {
        mutableStateOf(
            editingRecord?.source
                ?: defaultAsset?.defaultSource
                ?: strings.defaultSourceManual
        )
    }
    var noteText by remember { mutableStateOf(editingRecord?.note ?: "") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var duplicateCandidate by remember { mutableStateOf<PriceRecordEntity?>(null) }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = BlueBright,
        unfocusedBorderColor = CardBorder,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedContainerColor = NavyRowSurface,
        unfocusedContainerColor = NavyRowSurface,
        focusedLabelColor = BlueBright,
        unfocusedLabelColor = TextSecondary,
        cursorColor = BlueBright
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = NavyElevated,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (editingRecord != null) strings.editPriceTitle else strings.addPriceTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary
            )

            if (assets.isEmpty()) {
                Text(
                    text = strings.createFirstAssetPrompt,
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
                PrimaryGradientButton(
                    text = strings.createFirstAssetButton,
                    onClick = {
                        onDismiss()
                        onCreateAssetRequested()
                    }
                )
            } else {
                // Asset Selection chips
                Text(strings.selectAssetLabel, style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    assets.forEach { asset ->
                        val isSelected = selectedAsset?.id == asset.id
                        DarkFilterChip(
                            label = "${strings.categoryTitle(asset.category)} • ${asset.name}",
                            selected = isSelected,
                            onClick = {
                                selectedAsset = asset
                                if (editingRecord == null) {
                                    unitText = asset.unit
                                    sourceText = asset.defaultSource
                                }
                            }
                        )
                    }
                }

                // Price Value input (accepts Persian and English digits)
                OutlinedTextField(
                    value = valueText,
                    onValueChange = {
                        valueText = it
                        errorMessage = null
                    },
                    label = { Text(strings.numericValueLabel) },
                    placeholder = { Text(strings.numericValuePlaceholder, color = TextTertiary) },
                    suffix = { Text(unitText, color = EmeraldPositive, fontSize = 12.sp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = textFieldColors,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("price_value_input")
                )

                val parsedPreview = PersianDigits.parseDoubleOrNull(valueText)
                if (parsedPreview != null) {
                    Text(
                        text = "${strings.previewValuePrefix} ${PersianDigits.formatPrice(parsedPreview, usePersianDigits)} $unitText",
                        color = EmeraldPositive,
                        fontSize = 11.5.sp
                    )
                }

                if (errorMessage != null) {
                    Text(errorMessage!!, color = RedNegative, fontSize = 12.sp)
                }

                // Date Picker Row (auto-filled with today's Solar Hijri date)
                Text(strings.dateLabel, style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(NavyRowSurface)
                        .border(1.dp, CardBorder, RoundedCornerShape(14.dp))
                        .clickable { showDatePicker = true }
                        .padding(horizontal = 14.dp)
                        .testTag("jalali_date_selector"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = strings.changeDateLabel,
                            tint = BlueBright,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = selectedDate.formatLong(usePersianDigits, isEnglish),
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = if (selectedDate == SolarHijri.today()) strings.todayChangeLabel else strings.changeDateLabel,
                        color = EmeraldPositive,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Unit selector chips
                val unitOptions = selectedAsset?.category?.let { strings.categoryUnitOptions(it) }
                    ?: strings.categoryUnitOptions(com.example.data.model.AssetCategory.OTHER)
                Text(strings.unitLabel, style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    unitOptions.forEach { u ->
                        DarkFilterChip(
                            label = u,
                            selected = unitText == u,
                            onClick = { unitText = u },
                            accentColor = EmeraldPositive
                        )
                    }
                }

                // Source selector chips
                val sourceOptions = selectedAsset?.category?.let { strings.categorySourceOptions(it) }
                    ?: strings.categorySourceOptions(com.example.data.model.AssetCategory.OTHER)
                Text(strings.sourceLabel, style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    sourceOptions.forEach { s ->
                        DarkFilterChip(
                            label = s,
                            selected = sourceText == s,
                            onClick = { sourceText = s }
                        )
                    }
                }

                // Optional notes
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text(strings.noteLabel) },
                    placeholder = { Text(strings.notePlaceholder, color = TextTertiary) },
                    minLines = 2,
                    maxLines = 3,
                    colors = textFieldColors,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("price_note_input")
                )

                Spacer(Modifier.height(4.dp))

                PrimaryGradientButton(
                    text = if (editingRecord != null) strings.saveChangesButton else strings.savePriceButton,
                    leadingIcon = Icons.Rounded.Check,
                    onClick = {
                        val asset = selectedAsset
                        val numeric = PersianDigits.parseDoubleOrNull(valueText)
                        when {
                            asset == null -> errorMessage = strings.errSelectAsset
                            numeric == null || numeric <= 0.0 -> errorMessage = strings.errInvalidNumber
                            else -> {
                                val dateKey = selectedDate.toIsoKey()
                                if (editingRecord != null) {
                                    onSave(
                                        editingRecord.id,
                                        asset.id,
                                        numeric,
                                        dateKey,
                                        unitText,
                                        sourceText,
                                        noteText,
                                        null
                                    )
                                    onDismiss()
                                } else {
                                    scope.launch {
                                        val dup = onCheckDuplicate(asset.id, dateKey)
                                        if (dup != null) {
                                            duplicateCandidate = dup
                                        } else {
                                            onSave(
                                                null,
                                                asset.id,
                                                numeric,
                                                dateKey,
                                                unitText,
                                                sourceText,
                                                noteText,
                                                null
                                            )
                                            onDismiss()
                                        }
                                    }
                                }
                            }
                        }
                    },
                    modifier = Modifier.testTag("save_price_button")
                )
            }
        }
    }

    if (showDatePicker) {
        JalaliDatePickerDialog(
            initialDate = selectedDate,
            usePersianDigits = usePersianDigits,
            onDismiss = { showDatePicker = false },
            onConfirm = {
                selectedDate = it
                showDatePicker = false
            }
        )
    }

    val dup = duplicateCandidate
    if (dup != null) {
        val asset = selectedAsset
        val numeric = PersianDigits.parseDoubleOrNull(valueText) ?: 0.0
        AlertDialog(
            onDismissRequest = { duplicateCandidate = null },
            containerColor = NavyElevated,
            icon = {
                Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = GoldAccent)
            },
            title = {
                Text(strings.duplicateTitle, color = TextPrimary)
            },
            text = {
                Text(
                    "${asset?.name ?: ""} • ${selectedDate.formatNumeric(usePersianDigits)} — ${PersianDigits.formatPrice(dup.value, usePersianDigits)} ${dup.unit}",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (asset != null) {
                            onSave(
                                null,
                                asset.id,
                                numeric,
                                selectedDate.toIsoKey(),
                                unitText,
                                sourceText,
                                noteText,
                                dup.id
                            )
                        }
                        duplicateCandidate = null
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
                ) {
                    Text(strings.updateExistingButton, color = TextPrimary)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        if (asset != null) {
                            onSave(
                                null,
                                asset.id,
                                numeric,
                                selectedDate.toIsoKey(),
                                unitText,
                                sourceText,
                                noteText,
                                null
                            )
                        }
                        duplicateCandidate = null
                        onDismiss()
                    }
                ) {
                    Text(strings.saveAsNewButton, color = EmeraldPositive)
                }
            }
        )
    }
}
