package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.domain.jalali.JalaliDate
import com.example.domain.jalali.PersianDigits
import com.example.domain.jalali.SolarHijri
import com.example.ui.localization.AppLanguage
import com.example.ui.localization.LocalAppStrings
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardBorderSubtle
import com.example.ui.theme.EmeraldPositive
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.NavyRowSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Custom dark-navy Iranian Solar Hijri (Jalali) date picker dialog with leap-year accuracy
 * and quick preset buttons (امروز، دیروز، هفته پیش، ماه پیش).
 */
@Composable
fun JalaliDatePickerDialog(
    initialDate: JalaliDate,
    usePersianDigits: Boolean,
    title: String? = null,
    onDismiss: () -> Unit,
    onConfirm: (JalaliDate) -> Unit
) {
    val strings = LocalAppStrings.current
    val isEnglish = strings.language == AppLanguage.ENGLISH
    var year by remember { mutableIntStateOf(initialDate.year) }
    var month by remember { mutableIntStateOf(initialDate.month) }
    var day by remember { mutableIntStateOf(initialDate.day) }

    val maxDay = SolarHijri.daysInMonth(year, month)
    if (day > maxDay) day = maxDay

    val currentSelection = JalaliDate(year, month, day)

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(NavyElevated)
                .border(1.dp, CardBorder, RoundedCornerShape(22.dp))
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title ?: strings.jalaliDatePickerTitle,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = currentSelection.formatLong(usePersianDigits, isEnglish),
                color = EmeraldPositive,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(14.dp))

            // Quick presets
            val today = remember { SolarHijri.today() }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PresetDateChip(strings.presetToday, modifier = Modifier.weight(1f)) {
                    year = today.year; month = today.month; day = today.day
                }
                PresetDateChip(strings.presetYesterday, modifier = Modifier.weight(1f)) {
                    val d = SolarHijri.addDays(today, -1)
                    year = d.year; month = d.month; day = d.day
                }
                PresetDateChip(strings.presetLastWeek, modifier = Modifier.weight(1f)) {
                    val d = SolarHijri.addDays(today, -7)
                    year = d.year; month = d.month; day = d.day
                }
                PresetDateChip(strings.presetLastMonth, modifier = Modifier.weight(1f)) {
                    val d = SolarHijri.addMonths(today, -1)
                    year = d.year; month = d.month; day = d.day
                }
            }

            Spacer(Modifier.height(16.dp))

            // Stepper Columns: Day / Month / Year
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DateStepperColumn(
                    label = strings.dayLabel,
                    displayValue = if (usePersianDigits) PersianDigits.toPersian("$day") else "$day",
                    onIncrement = { day = if (day >= maxDay) 1 else day + 1 },
                    onDecrement = { day = if (day <= 1) maxDay else day - 1 },
                    modifier = Modifier.weight(1f)
                )
                DateStepperColumn(
                    label = strings.monthLabel,
                    displayValue = SolarHijri.monthName(month, isEnglish),
                    onIncrement = {
                        month = if (month >= 12) 1 else month + 1
                        val md = SolarHijri.daysInMonth(year, month)
                        if (day > md) day = md
                    },
                    onDecrement = {
                        month = if (month <= 1) 12 else month - 1
                        val md = SolarHijri.daysInMonth(year, month)
                        if (day > md) day = md
                    },
                    modifier = Modifier.weight(1.2f)
                )
                DateStepperColumn(
                    label = strings.yearLabel,
                    displayValue = if (usePersianDigits) PersianDigits.toPersian("$year") else "$year",
                    onIncrement = {
                        year = (year + 1).coerceAtMost(1450)
                        val md = SolarHijri.daysInMonth(year, month)
                        if (day > md) day = md
                    },
                    onDecrement = {
                        year = (year - 1).coerceAtLeast(1350)
                        val md = SolarHijri.daysInMonth(year, month)
                        if (day > md) day = md
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text(strings.cancelButton, color = TextSecondary)
                }
                Button(
                    onClick = { onConfirm(currentSelection) },
                    colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1.4f).height(48.dp)
                ) {
                    Text(strings.confirmDateButton, fontWeight = FontWeight.Bold, color = TextPrimary)
                }
            }
        }
    }
}

@Composable
private fun PresetDateChip(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(NavyRowSurface)
                .border(1.dp, CardBorderSubtle, RoundedCornerShape(10.dp))
                .padding(vertical = 7.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(label, color = TextSecondary, fontSize = 10.5.sp, maxLines = 1)
        }
    }
}

@Composable
private fun DateStepperColumn(
    label: String,
    displayValue: String,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(NavyRowSurface)
            .border(1.dp, CardBorderSubtle, RoundedCornerShape(14.dp))
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, color = TextSecondary, fontSize = 11.sp)
        IconButton(onClick = onIncrement) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "${strings.increaseLabel} $label",
                tint = TextPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
        Text(
            text = displayValue,
            color = TextPrimary,
            fontSize = 14.5.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
        IconButton(onClick = onDecrement) {
            Icon(
                imageVector = Icons.Rounded.Remove,
                contentDescription = "${strings.decreaseLabel} $label",
                tint = TextPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
