package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.StorageSyncInfo
import com.example.domain.jalali.PersianDigits
import com.example.ui.localization.AppLanguage
import com.example.ui.localization.LocalAppStrings
import com.example.ui.theme.BlueBright
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardBorderSubtle
import com.example.ui.theme.EmeraldBadgeBg
import com.example.ui.theme.EmeraldPositive
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.NavyRowSurface
import com.example.ui.theme.RedBadgeBg
import com.example.ui.theme.RedNegative
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.viewmodel.NotificationItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsSheet(
    notifications: List<NotificationItem>,
    usePersianDigits: Boolean,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = NavyElevated,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = BlueBright)
                Text(strings.notificationsTitle, style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
            }
            Spacer(Modifier.height(4.dp))
            if (notifications.isEmpty()) {
                Text(strings.notificationsEmpty, color = TextSecondary)
            } else {
                notifications.forEach { item ->
                    val iconTint = when (item.isPositive) {
                        true -> EmeraldPositive
                        false -> RedNegative
                        null -> BlueBright
                    }
                    val iconBg = when (item.isPositive) {
                        true -> EmeraldBadgeBg
                        false -> RedBadgeBg
                        null -> NavyRowSurface
                    }
                    val icon = when (item.isPositive) {
                        true -> Icons.Rounded.TrendingUp
                        false -> Icons.Rounded.TrendingDown
                        null -> Icons.Rounded.Storage
                    }
                    PriceTrackCard(
                        cornerRadius = 14.dp,
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(iconBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                                Text(item.message, color = TextSecondary, fontSize = 11.5.sp)
                                Text(
                                    text = if (usePersianDigits) PersianDigits.toPersian(item.dateLabel) else item.dateLabel,
                                    color = TextTertiary,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSyncSheet(
    displayName: String,
    syncInfo: StorageSyncInfo,
    usePersianDigits: Boolean,
    onLanguageSelected: (AppLanguage) -> Unit,
    onSaveDisplayName: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val resolvedName = displayName.ifBlank { strings.defaultUserName }
    var nameInput by remember(displayName) { mutableStateOf(displayName) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = NavyElevated,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(NavyRowSurface)
                        .border(1.dp, CardBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Person, contentDescription = null, tint = BlueBright, modifier = Modifier.size(28.dp))
                }
                Column {
                    Text(resolvedName, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Text("${strings.workspaceSubtitle} • ${strings.appName}", color = TextSecondary, fontSize = 11.5.sp)
                }
            }

            // Quick language switcher inside profile sheet
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DarkFilterChip(
                    label = AppLanguage.PERSIAN.nativeName,
                    selected = strings.language == AppLanguage.PERSIAN,
                    onClick = { onLanguageSelected(AppLanguage.PERSIAN) },
                    accentColor = BlueBright,
                    modifier = Modifier.weight(1f)
                )
                DarkFilterChip(
                    label = AppLanguage.ENGLISH.nativeName,
                    selected = strings.language == AppLanguage.ENGLISH,
                    onClick = { onLanguageSelected(AppLanguage.ENGLISH) },
                    accentColor = EmeraldPositive,
                    modifier = Modifier.weight(1f)
                )
            }

            PriceTrackCard(
                cornerRadius = 14.dp,
                borderColor = CardBorderSubtle,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.CloudOff, contentDescription = null, tint = EmeraldPositive)
                    Column {
                        Text(syncInfo.modeLabel, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text(
                            strings.storageModeDescription,
                            color = TextSecondary,
                            fontSize = 11.5.sp
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    MiniStat(strings.storageAssetsLabel, PersianDigits.formatPrice(syncInfo.totalAssets.toDouble(), usePersianDigits))
                    MiniStat(strings.storageRecordsLabel, PersianDigits.formatPrice(syncInfo.totalRecords.toDouble(), usePersianDigits))
                    MiniStat(strings.storagePendingLabel, PersianDigits.formatPrice(syncInfo.pendingChangesCount.toDouble(), usePersianDigits))
                }
            }

            OutlinedTextField(
                value = nameInput,
                onValueChange = { nameInput = it },
                label = { Text(strings.displayNameLabel) },
                placeholder = { Text(strings.defaultUserName, color = TextTertiary) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BlueBright,
                    unfocusedBorderColor = CardBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = NavyRowSurface,
                    unfocusedContainerColor = NavyRowSurface
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    onSaveDisplayName(nameInput)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text(strings.profileSaveButton, color = TextPrimary, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = EmeraldPositive, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text(label, color = TextSecondary, fontSize = 11.sp)
    }
}
