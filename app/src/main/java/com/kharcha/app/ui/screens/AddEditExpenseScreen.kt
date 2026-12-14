package com.kharcha.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.kharcha.app.ui.demo.wholeRupeesToPaise
import com.kharcha.app.ui.demo.CaptureSource
import com.kharcha.app.ui.demo.Expense
import com.kharcha.app.ui.demo.ExpenseCategory
import com.kharcha.app.ui.demo.PaymentMethod
import com.kharcha.app.ui.theme.KharchaAccent
import com.kharcha.app.ui.theme.KharchaBackground
import com.kharcha.app.ui.theme.KharchaCard
import com.kharcha.app.ui.theme.KharchaCardElevated
import com.kharcha.app.ui.theme.KharchaDivider
import com.kharcha.app.ui.theme.KharchaOnAccent
import com.kharcha.app.ui.theme.KharchaTextPrimary
import com.kharcha.app.ui.theme.KharchaTextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddEditExpenseScreen(
    existingExpense: Expense?,
    onSave: (Expense) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var amountText by remember(existingExpense?.id) {
        mutableStateOf(existingExpense?.amount?.div(100)?.toString() ?: "")
    }
    var merchantName by remember(existingExpense?.id) {
        mutableStateOf(existingExpense?.merchant ?: "")
    }
    var selectedCategory by remember(existingExpense?.id) {
        mutableStateOf(existingExpense?.category)
    }
    var selectedMethod by remember(existingExpense?.id) {
        mutableStateOf(existingExpense?.paymentMethod ?: PaymentMethod.UPI)
    }
    var notSpending by remember(existingExpense?.id) {
        mutableStateOf(existingExpense?.notSpending ?: false)
    }
    var fixedCost by remember(existingExpense?.id) {
        mutableStateOf(existingExpense?.fixedCost ?: false)
    }

    val parsedAmount = wholeRupeesToPaise(amountText) ?: 0
    val isValid = parsedAmount > 0 && merchantName.isNotBlank()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(KharchaBackground),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = KharchaTextPrimary
                    )
                }
                Text(
                    text = if (existingExpense == null) "Add expense" else "Edit expense",
                    style = MaterialTheme.typography.titleLarge,
                    color = KharchaTextPrimary
                )
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = KharchaCard,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { input ->
                            amountText = input.filter { it.isDigit() }
                        },
                        label = { Text("Amount (₹)") },
                        prefix = { Text("₹ ") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = kharchaFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = merchantName,
                        onValueChange = { merchantName = it },
                        label = { Text("Name") },
                        singleLine = true,
                        colors = kharchaFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = KharchaCard,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Category",
                        style = MaterialTheme.typography.titleMedium,
                        color = KharchaTextPrimary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ExpenseCategory.entries.forEach { category ->
                            val selected = selectedCategory == category
                            FilterChip(
                                selected = selected,
                                onClick = { selectedCategory = category },
                                label = { Text(category.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = KharchaCardElevated,
                                    labelColor = KharchaTextPrimary,
                                    selectedContainerColor = KharchaAccent,
                                    selectedLabelColor = KharchaOnAccent
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) KharchaAccent else KharchaDivider
                                )
                            )
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = KharchaCard,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Payment method",
                        style = MaterialTheme.typography.titleMedium,
                        color = KharchaTextPrimary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PaymentMethod.entries.forEach { method ->
                            val selected = selectedMethod == method
                            FilterChip(
                                selected = selected,
                                onClick = { selectedMethod = method },
                                label = { Text(method.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = KharchaCardElevated,
                                    labelColor = KharchaTextPrimary,
                                    selectedContainerColor = KharchaAccent,
                                    selectedLabelColor = KharchaOnAccent
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) KharchaAccent else KharchaDivider
                                )
                            )
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = KharchaCard,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ToggleRow(
                        title = "Not spending",
                        subtitle = "Exclude transfers or repayments from daily limits",
                        checked = notSpending,
                        onCheckedChange = { notSpending = it }
                    )
                    ToggleRow(
                        title = "Fixed cost",
                        subtitle = "Count as recurring monthly commitment",
                        checked = fixedCost,
                        onCheckedChange = { fixedCost = it }
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = {
                    val saved = Expense(
                        id = existingExpense?.id ?: "e_${System.currentTimeMillis()}",
                        merchant = merchantName.trim(),
                        amount = parsedAmount,
                        category = selectedCategory,
                        dayLabel = existingExpense?.dayLabel ?: "Today",
                        dayOrder = existingExpense?.dayOrder ?: 0,
                        time = existingExpense?.time ?: "Just now",
                        paymentMethod = selectedMethod,
                        source = existingExpense?.source ?: CaptureSource.MANUAL,
                        appName = existingExpense?.appName ?: "Manual",
                        notSpending = notSpending,
                        fixedCost = fixedCost
                    )
                    onSave(saved)
                },
                enabled = isValid,
                colors = ButtonDefaults.buttonColors(
                    containerColor = KharchaAccent,
                    contentColor = KharchaOnAccent,
                    disabledContainerColor = KharchaCardElevated,
                    disabledContentColor = KharchaTextSecondary
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    text = if (existingExpense == null) "Save expense" else "Save changes",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = KharchaTextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = KharchaTextSecondary
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = KharchaOnAccent,
                checkedTrackColor = KharchaAccent,
                uncheckedThumbColor = KharchaTextSecondary,
                uncheckedTrackColor = KharchaCardElevated
            )
        )
    }
}

@Composable
private fun kharchaFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = KharchaTextPrimary,
    unfocusedTextColor = KharchaTextPrimary,
    focusedBorderColor = KharchaAccent,
    unfocusedBorderColor = KharchaDivider,
    focusedLabelColor = KharchaAccent,
    unfocusedLabelColor = KharchaTextSecondary,
    cursorColor = KharchaAccent
)
