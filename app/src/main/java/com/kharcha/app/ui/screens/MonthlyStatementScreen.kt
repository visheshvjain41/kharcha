package com.kharcha.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kharcha.app.ui.demo.AppTotal
import com.kharcha.app.ui.demo.CategoryTotal
import com.kharcha.app.ui.demo.MerchantTotal
import com.kharcha.app.ui.demo.formatRupees
import com.kharcha.app.ui.theme.KharchaAccent
import com.kharcha.app.ui.theme.KharchaBackground
import com.kharcha.app.ui.theme.KharchaCard
import com.kharcha.app.ui.theme.KharchaDivider
import com.kharcha.app.ui.theme.KharchaOnAccent
import com.kharcha.app.ui.theme.KharchaTextPrimary
import com.kharcha.app.ui.theme.KharchaTextSecondary

@Composable
fun MonthlyStatementScreen(
    monthLabel: String,
    totalSpent: Long,
    categoryTotals: List<CategoryTotal>,
    appTotals: List<AppTotal>,
    topMerchants: List<MerchantTotal>,
    onExportCsv: () -> Unit,
    onBack: () -> Unit,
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
                    text = "Monthly statement",
                    style = MaterialTheme.typography.titleLarge,
                    color = KharchaTextPrimary,
                    modifier = Modifier.weight(1f)
                )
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
                        text = "$monthLabel spending",
                        style = MaterialTheme.typography.bodyMedium,
                        color = KharchaTextSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = formatRupees(totalSpent),
                        style = MaterialTheme.typography.displayLarge,
                        color = KharchaTextPrimary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onExportCsv,
                        enabled = false,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = KharchaAccent,
                            contentColor = KharchaOnAccent
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Export CSV",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Totals by category",
                        style = MaterialTheme.typography.titleMedium,
                        color = KharchaTextPrimary
                    )
                    categoryTotals.forEachIndexed { index, item ->
                        StatementLineItem(
                            title = item.category.label,
                            subtitle = null,
                            amount = item.amount
                        )
                        if (index < categoryTotals.lastIndex) {
                            HorizontalDivider(color = KharchaDivider)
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
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Totals by app",
                        style = MaterialTheme.typography.titleMedium,
                        color = KharchaTextPrimary
                    )
                    appTotals.forEachIndexed { index, item ->
                        val countLabel = if (item.transactionCount == 1) "1 payment" else "${item.transactionCount} payments"
                        StatementLineItem(
                            title = item.appName,
                            subtitle = countLabel,
                            amount = item.amount
                        )
                        if (index < appTotals.lastIndex) {
                            HorizontalDivider(color = KharchaDivider)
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
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Top 5 merchants",
                        style = MaterialTheme.typography.titleMedium,
                        color = KharchaTextPrimary
                    )
                    topMerchants.take(5).forEachIndexed { index, merchant ->
                        val countLabel = if (merchant.transactionCount == 1) "1 visit" else "${merchant.transactionCount} visits"
                        StatementLineItem(
                            title = "${index + 1}. ${merchant.merchant}",
                            subtitle = countLabel,
                            amount = merchant.amount
                        )
                        if (index < topMerchants.take(5).lastIndex) {
                            HorizontalDivider(color = KharchaDivider)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatementLineItem(
    title: String,
    subtitle: String?,
    amount: Long
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = KharchaTextPrimary
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = KharchaTextSecondary
                )
            }
        }
        Text(
            text = formatRupees(amount),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = KharchaTextPrimary
        )
    }
}
