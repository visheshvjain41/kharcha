package com.kharcha.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.List
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kharcha.app.ui.demo.CaptureSource
import com.kharcha.app.ui.demo.Expense
import com.kharcha.app.ui.demo.ExpenseCategory
import com.kharcha.app.ui.demo.LedgerDayGroup
import com.kharcha.app.ui.demo.formatRupees
import com.kharcha.app.ui.theme.KharchaAccent
import com.kharcha.app.ui.theme.KharchaAlert
import com.kharcha.app.ui.theme.KharchaBackground
import com.kharcha.app.ui.theme.KharchaCard
import com.kharcha.app.ui.theme.KharchaCardElevated
import com.kharcha.app.ui.theme.KharchaDivider
import com.kharcha.app.ui.theme.KharchaOnAccent
import com.kharcha.app.ui.theme.KharchaTextPrimary
import com.kharcha.app.ui.theme.KharchaTextSecondary

@Composable
fun LedgerScreen(
    dayGroups: List<LedgerDayGroup>,
    onAddExpense: () -> Unit,
    onEditExpense: (Expense) -> Unit,
    onOpenMonthlyStatement: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(KharchaBackground),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Ledger",
                    style = MaterialTheme.typography.titleLarge,
                    color = KharchaTextPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onAddExpense,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = KharchaAccent,
                            contentColor = KharchaOnAccent
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Add expense",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenMonthlyStatement,
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = KharchaCard,
                            contentColor = KharchaTextPrimary
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, KharchaDivider),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.List,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Monthly statement",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                }
            }
        }

        if (dayGroups.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = KharchaCard,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No expenses recorded",
                            style = MaterialTheme.typography.titleMedium,
                            color = KharchaTextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Tap Add expense to record your first entry.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = KharchaTextSecondary
                        )
                    }
                }
            }
        } else {
            dayGroups.forEach { group ->
                item(key = "header_${group.dayLabel}") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = group.dayLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = KharchaTextPrimary
                        )
                        Text(
                            text = formatRupees(group.totalAmount),
                            style = MaterialTheme.typography.titleMedium,
                            color = KharchaTextSecondary
                        )
                    }
                }

                items(items = group.expenses, key = { it.id }) { expense ->
                    LedgerExpenseRow(
                        expense = expense,
                        onClick = { onEditExpense(expense) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LedgerExpenseRow(
    expense: Expense,
    onClick: () -> Unit
) {
    val isUncategorized = expense.category == null
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = KharchaCard,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if (isUncategorized) KharchaAlert.copy(alpha = 0.16f) else KharchaCardElevated
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = expenseIcon(expense.category),
                    contentDescription = null,
                    tint = if (isUncategorized) KharchaAlert else KharchaTextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = expense.merchant,
                    style = MaterialTheme.typography.titleMedium,
                    color = KharchaTextPrimary
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = expense.category?.label ?: "Needs category",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isUncategorized) KharchaAlert else KharchaTextSecondary
                    )
                    Text(
                        text = "·",
                        style = MaterialTheme.typography.bodyMedium,
                        color = KharchaTextSecondary
                    )
                    Text(
                        text = expense.time,
                        style = MaterialTheme.typography.bodyMedium,
                        color = KharchaTextSecondary
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatRupees(expense.amount),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = KharchaTextPrimary
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "(${expense.source.label})",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (expense.source == CaptureSource.ALERT) KharchaAlert else KharchaTextSecondary
                )
            }
        }
    }
}

private fun expenseIcon(category: ExpenseCategory?): ImageVector = when (category) {
    ExpenseCategory.FOOD -> Icons.Rounded.Favorite
    ExpenseCategory.GROCERIES -> Icons.Rounded.ShoppingCart
    ExpenseCategory.TRAVEL -> Icons.Rounded.Place
    ExpenseCategory.SHOPPING -> Icons.Rounded.ShoppingCart
    ExpenseCategory.OTHER -> Icons.Rounded.List
    null -> Icons.Rounded.Info
}
