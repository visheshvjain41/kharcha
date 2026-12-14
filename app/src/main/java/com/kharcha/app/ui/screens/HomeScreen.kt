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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.List
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kharcha.app.ui.demo.CategoryTotal
import com.kharcha.app.ui.demo.ExpenseCategory
import com.kharcha.app.ui.demo.formatRupees
import com.kharcha.app.ui.theme.KharchaAccent
import com.kharcha.app.ui.theme.KharchaAlert
import com.kharcha.app.ui.theme.KharchaBackground
import com.kharcha.app.ui.theme.KharchaCard
import com.kharcha.app.ui.theme.KharchaDivider
import com.kharcha.app.ui.theme.KharchaTextPrimary
import com.kharcha.app.ui.theme.KharchaTextSecondary

@Composable
fun HomeScreen(
    spentToday: Long,
    dailyLimit: Long,
    spentThisMonth: Long,
    monthlyBudget: Long,
    categoryTotals: List<CategoryTotal>,
    uncategorizedCount: Int,
    onOpenSettings: () -> Unit,
    onUncategorizedClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val remainingToday = (dailyLimit - spentToday).coerceAtLeast(0)
    val dailyProgress = if (dailyLimit > 0) (spentToday.toFloat() / dailyLimit.toFloat()).coerceIn(0f, 1f) else 0f
    val monthProgress = if (monthlyBudget > 0) (spentThisMonth.toFloat() / monthlyBudget.toFloat()).coerceIn(0f, 1f) else 0f
    val maxCategoryAmount = (categoryTotals.maxOfOrNull { it.amount } ?: 1).coerceAtLeast(1)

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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Kharcha",
                    style = MaterialTheme.typography.titleLarge,
                    color = KharchaTextPrimary
                )
                IconButton(onClick = onOpenSettings) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Settings",
                        tint = KharchaTextPrimary
                    )
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = KharchaCard,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "You can spend today",
                        style = MaterialTheme.typography.bodyMedium,
                        color = KharchaTextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = formatRupees(remainingToday),
                        style = MaterialTheme.typography.displayLarge,
                        color = KharchaAccent
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "${formatRupees(spentToday)} of ${formatRupees(dailyLimit)} spent today",
                        style = MaterialTheme.typography.bodyMedium,
                        color = KharchaTextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    KharchaProgressBar(progress = dailyProgress)
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = KharchaCard,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = "This month",
                            style = MaterialTheme.typography.bodyMedium,
                            color = KharchaTextSecondary
                        )
                        Text(
                            text = "${formatRupees(spentThisMonth)} of ${formatRupees(monthlyBudget)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = KharchaTextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    KharchaProgressBar(progress = monthProgress)
                }
            }
        }

        if (uncategorizedCount > 0) {
            item {
                val label = if (uncategorizedCount == 1) {
                    "1 payment needs a category"
                } else {
                    "$uncategorizedCount payments need a category"
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = KharchaCard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(onClick = onUncategorizedClick)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(KharchaAlert.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Warning,
                                contentDescription = null,
                                tint = KharchaAlert,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleMedium,
                            color = KharchaTextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowRight,
                            contentDescription = "Review uncategorized payment",
                            tint = KharchaTextSecondary
                        )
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
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Categories",
                        style = MaterialTheme.typography.titleMedium,
                        color = KharchaTextPrimary
                    )
                    categoryTotals.forEach { item ->
                        CategoryBarRow(
                            category = item.category,
                            amount = item.amount,
                            ratio = item.amount.toFloat() / maxCategoryAmount.toFloat()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KharchaProgressBar(progress: Float) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(KharchaDivider)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(KharchaAccent)
        )
    }
}

@Composable
private fun CategoryBarRow(
    category: ExpenseCategory,
    amount: Long,
    ratio: Float
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = categoryIcon(category),
                contentDescription = null,
                tint = KharchaTextSecondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = category.label,
                style = MaterialTheme.typography.bodyLarge,
                color = KharchaTextPrimary,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = formatRupees(amount),
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = KharchaTextPrimary
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(KharchaDivider)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(ratio.coerceIn(0f, 1f))
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(KharchaAccent)
            )
        }
    }
}

private fun categoryIcon(category: ExpenseCategory): ImageVector = when (category) {
    ExpenseCategory.FOOD -> Icons.Rounded.Favorite
    ExpenseCategory.GROCERIES -> Icons.Rounded.ShoppingCart
    ExpenseCategory.TRAVEL -> Icons.Rounded.Place
    ExpenseCategory.SHOPPING -> Icons.Rounded.ShoppingCart
    ExpenseCategory.OTHER -> Icons.Rounded.List
}
