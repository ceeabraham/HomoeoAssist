package com.homeoassist.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.homeoassist.data.repository.PrescriptionInput

@Composable
fun PrescriptionEditorRow(
    prescription: PrescriptionInput,
    onChange: (PrescriptionInput) -> Unit,
    onRemove: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Column(modifier = Modifier.padding(12.dp)) {
            LabeledField(
                label = "Remedy",
                value = prescription.remedyName,
                onValueChange = { onChange(prescription.copy(remedyName = it)) },
                singleLine = true
            )
            DropdownField(
                label = "Potency",
                value = prescription.potency,
                options = listOf("6", "30", "200", "1M", "10M", "CM", "LM", "6X", "12X", "Q"),
                onValueChange = { onChange(prescription.copy(potency = it)) }
            )
            LabeledField(
                label = "Quantity (drops/pills/tabs)",
                value = prescription.quantityText.orEmpty(),
                onValueChange = { onChange(prescription.copy(quantityText = it)) },
                singleLine = true
            )
            val isMotherTincture = prescription.potency == "Q" || prescription.remedyName.trim().endsWith("Q", ignoreCase = true)
            DropdownField(
                label = "Water / instructions",
                value = prescription.temperature ?: if (isMotherTincture) "Normal water" else "None",
                options = if (isMotherTincture) {
                    listOf("Normal water", "Lukewarm water", "Hot water")
                } else {
                    listOf("None", "Suck tablets", "Normal water", "Lukewarm water", "Hot water")
                },
                onValueChange = { value ->
                    onChange(prescription.copy(temperature = value.takeUnless { it == "None" }))
                }
            )
            DropdownField(
                label = "Administration",
                value = prescription.administration,
                options = listOf("Before Food", "After Food", "Empty Stomach", "External"),
                onValueChange = { onChange(prescription.copy(administration = it)) }
            )
            Text("Timing", style = androidx.compose.material3.MaterialTheme.typography.labelMedium)
            LazyRow {
                items(listOf("Morning", "Afternoon", "Evening", "Night")) { time ->
                    val selected = prescription.timing.split(',').map { it.trim() }.contains(time)
                    FilterChip(
                        selected = selected,
                        onClick = {
                            val current = prescription.timing.split(',').map { it.trim() }
                                .filter { it.isNotBlank() }.toMutableSet()
                            if (!current.add(time)) current.remove(time)
                            onChange(prescription.copy(timing = current.joinToString(",")))
                        },
                        label = { Text(time) },
                        modifier = Modifier.padding(end = 4.dp)
                    )
                }
            }
            DropdownField(
                label = "Duration",
                value = "${prescription.durationDays} Days",
                options = listOf("7 Days", "15 Days", "30 Days"),
                onValueChange = { value ->
                    value.substringBefore(' ').toIntOrNull()?.let { days ->
                        onChange(prescription.copy(durationDays = days))
                    }
                }
            )
            LabeledField(
                label = "Custom duration days",
                value = prescription.durationDays.toString(),
                onValueChange = { onChange(prescription.copy(durationDays = it.toIntOrNull() ?: 1)) },
                singleLine = true,
                number = true
            )
            DropdownField(
                label = "Repeat",
                value = prescription.repeatFrequency,
                options = listOf("Daily", "Weekly", "Monthly", "Single Dose", "Custom"),
                onValueChange = { onChange(prescription.copy(repeatFrequency = it)) }
            )
            LabeledField(
                label = "Remarks",
                value = prescription.remarks,
                onValueChange = { onChange(prescription.copy(remarks = it)) }
            )
            if (onRemove != null) {
                OutlinedButton(onClick = onRemove, modifier = Modifier.padding(top = 8.dp)) {
                    Text("Remove remedy")
                }
            }
        }
    }
}
