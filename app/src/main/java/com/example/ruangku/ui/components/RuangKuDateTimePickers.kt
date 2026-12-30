package com.example.ruangku.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import com.example.ruangku.ui.theme.CrimsonRed
import com.example.ruangku.ui.theme.GrayText
import com.example.ruangku.ui.theme.White
import com.example.ruangku.utils.ValidationUtils
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/**
 * DatePicker Material 3 yang membatasi pilihan hanya pada tahun berjalan
 * (secara dinamis mengikuti zona waktu Asia/Jakarta) dan tidak memperbolehkan
 * tanggal lampau jika allowPastDates = false.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RuangKuDatePickerDialog(
    initialDate: String,
    allowPastDates: Boolean = false,
    restrictToCurrentYear: Boolean = true,
    onDateSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val currentYear = ValidationUtils.getJakartaCurrentYear()
    val todayStr = ValidationUtils.getJakartaTodayString()

    val initialMillis = if (initialDate.matches(Regex("^\\d{4}-\\d{2}-\\d{2}$"))) {
        val parts = initialDate.split("-")
        Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(parts[0].toInt(), parts[1].toInt() - 1, parts[2].toInt(), 12, 0, 0)
        }.timeInMillis
    } else {
        val parts = todayStr.split("-")
        Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(parts[0].toInt(), parts[1].toInt() - 1, parts[2].toInt(), 12, 0, 0)
        }.timeInMillis
    }

    val yearRange = if (restrictToCurrentYear) {
        IntRange(currentYear, currentYear)
    } else {
        IntRange(currentYear - 1, currentYear + 1)
    }

    val selectableDates = object : SelectableDates {
        override fun isSelectableDate(utcTimeMillis: Long): Boolean {
            val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                timeInMillis = utcTimeMillis
            }
            val dateStr = String.format(
                Locale.US,
                "%04d-%02d-%02d",
                utcCal.get(Calendar.YEAR),
                utcCal.get(Calendar.MONTH) + 1,
                utcCal.get(Calendar.DAY_OF_MONTH)
            )
            if (restrictToCurrentYear && utcCal.get(Calendar.YEAR) != currentYear) {
                return false
            }
            if (!allowPastDates && dateStr < todayStr) {
                return false
            }
            return true
        }

        override fun isSelectableYear(year: Int): Boolean {
            return if (restrictToCurrentYear) year == currentYear else year in yearRange
        }
    }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialMillis,
        yearRange = yearRange,
        selectableDates = selectableDates
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val millis = datePickerState.selectedDateMillis
                    if (millis != null) {
                        val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                            timeInMillis = millis
                        }
                        val formatted = String.format(
                            Locale.US,
                            "%04d-%02d-%02d",
                            utcCal.get(Calendar.YEAR),
                            utcCal.get(Calendar.MONTH) + 1,
                            utcCal.get(Calendar.DAY_OF_MONTH)
                        )
                        onDateSelected(formatted)
                    }
                    onDismiss()
                }
            ) {
                Text("Pilih", color = CrimsonRed)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = GrayText)
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RuangKuTimePickerDialog(
    initialTime: String,
    defaultHour: Int = 8,
    onTimeSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val parts = initialTime.split(":")
    val initHour = parts.getOrNull(0)?.toIntOrNull() ?: defaultHour
    val initMinute = parts.getOrNull(1)?.toIntOrNull() ?: 0

    val timePickerState = rememberTimePickerState(
        initialHour = initHour.coerceIn(0, 23),
        initialMinute = initMinute.coerceIn(0, 59),
        is24Hour = true
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = White,
        title = { Text("Pilih Jam (24 Jam)") },
        text = {
            TimePicker(state = timePickerState)
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val formatted = String.format(
                        Locale.US,
                        "%02d:%02d",
                        timePickerState.hour,
                        timePickerState.minute
                    )
                    onTimeSelected(formatted)
                    onDismiss()
                }
            ) {
                Text("Pilih", color = CrimsonRed)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = GrayText)
            }
        }
    )
}
