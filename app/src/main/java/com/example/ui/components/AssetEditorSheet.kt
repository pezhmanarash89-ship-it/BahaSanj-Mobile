package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AssetCategory
import com.example.data.model.AssetEntity
import com.example.ui.localization.LocalAppStrings
import com.example.ui.theme.BlueBright
import com.example.ui.theme.CardBorder
import com.example.ui.theme.EmeraldPositive
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.NavyRowSurface
import com.example.ui.theme.RedNegative
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssetEditorBottomSheet(
    initialCategory: AssetCategory,
    editingAsset: AssetEntity?,
    onSave: (
        editingAsset: AssetEntity?,
        name: String,
        category: AssetCategory,
        unit: String,
        defaultSource: String,
        description: String
    ) -> Unit,
    onDelete: (AssetEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var category by remember { mutableStateOf(editingAsset?.category ?: initialCategory) }
    var name by remember { mutableStateOf(editingAsset?.name ?: "") }
    var unit by remember { mutableStateOf(editingAsset?.unit ?: strings.categoryDefaultUnit(initialCategory)) }
    var source by remember { mutableStateOf(editingAsset?.defaultSource ?: strings.categorySourceOptions(initialCategory).first()) }
    var description by remember { mutableStateOf(editingAsset?.description ?: "") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (editingAsset != null) strings.editAssetTitle else strings.addAssetTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary
            )

            Text(strings.categoryLabel, style = MaterialTheme.typography.labelLarge, color = TextSecondary)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AssetCategory.entries.forEach { cat ->
                    DarkFilterChip(
                        label = strings.categoryTitle(cat),
                        selected = category == cat,
                        onClick = {
                            category = cat
                            if (editingAsset == null) {
                                unit = strings.categoryDefaultUnit(cat)
                                source = strings.categorySourceOptions(cat).first()
                            }
                        }
                    )
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    errorMsg = null
                },
                label = { Text(strings.assetNameLabel) },
                placeholder = { Text(strings.assetNamePlaceholder, color = TextTertiary) },
                singleLine = true,
                colors = textFieldColors,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("asset_name_input")
            )

            if (errorMsg != null) {
                Text(errorMsg!!, color = RedNegative, fontSize = 12.sp)
            }

            Text(strings.defaultUnitLabel, style = MaterialTheme.typography.labelLarge, color = TextSecondary)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                strings.categoryUnitOptions(category).forEach { u ->
                    DarkFilterChip(
                        label = u,
                        selected = unit == u,
                        onClick = { unit = u },
                        accentColor = EmeraldPositive
                    )
                }
            }

            OutlinedTextField(
                value = source,
                onValueChange = { source = it },
                label = { Text(strings.defaultSourceLabel) },
                singleLine = true,
                colors = textFieldColors,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text(strings.descriptionLabel) },
                minLines = 2,
                maxLines = 3,
                colors = textFieldColors,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(4.dp))

            PrimaryGradientButton(
                text = if (editingAsset != null) strings.saveAssetChangesButton else strings.createAssetButton,
                leadingIcon = Icons.Rounded.Check,
                onClick = {
                    if (name.trim().isEmpty()) {
                        errorMsg = strings.errEmptyAssetName
                    } else {
                        onSave(editingAsset, name, category, unit, source, description)
                        onDismiss()
                    }
                },
                modifier = Modifier.testTag("save_asset_button")
            )

            if (editingAsset != null) {
                OutlinedButton(
                    onClick = { showDeleteConfirm = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = RedNegative)
                    Spacer(Modifier.padding(4.dp))
                    Text(strings.deleteAssetFullButton, color = RedNegative)
                }
            }
        }
    }

    if (showDeleteConfirm && editingAsset != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = NavyElevated,
            title = { Text(strings.confirmDeleteAssetTitle, color = TextPrimary) },
            text = {
                Text(
                    strings.errDeleteAssetBody(editingAsset.name),
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDelete(editingAsset)
                        showDeleteConfirm = false
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RedNegative)
                ) {
                    Text(strings.deleteCompleteButton, color = TextPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(strings.cancelButton, color = TextSecondary)
                }
            }
        )
    }
}
