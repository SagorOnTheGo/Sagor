package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.preferences.CurrencyOption
import kotlin.math.roundToLong

@Composable
fun BudgetDialog(
    currentBudget: Double?,
    currency: CurrencyOption,
    onDismiss: () -> Unit,
    onSaveBudget: (Double?) -> Unit
) {
    var inputText by remember(currentBudget) {
        mutableStateOf(
            if (currentBudget != null && currentBudget > 0.0) {
                if (currentBudget % 1.0 == 0.0) currentBudget.roundToLong().toString()
                else currentBudget.toString()
            } else ""
        )
    }

    val parsedAmount = inputText.toDoubleOrNull()
    val isValid = inputText.isBlank() || (parsedAmount != null && parsedAmount > 0.0)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Monthly Spending Limit",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Set a monthly target in ${currency.displayName} (${currency.symbol}) to track your spending progress.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { raw ->
                        if (raw.all { it.isDigit() || it == '.' } && raw.count { it == '.' } <= 1) {
                            inputText = raw
                        }
                    },
                    label = { Text("Budget amount") },
                    prefix = { Text("${currency.symbol} ") },
                    placeholder = { Text("e.g., 25000") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("budget_amount_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val value = if (inputText.isBlank()) null else parsedAmount
                    onSaveBudget(value)
                },
                enabled = isValid,
                modifier = Modifier.testTag("save_budget_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            if (currentBudget != null) {
                TextButton(
                    onClick = { onSaveBudget(null) },
                    modifier = Modifier.testTag("clear_budget_button")
                ) {
                    Text("Remove")
                }
            } else {
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    )
}
