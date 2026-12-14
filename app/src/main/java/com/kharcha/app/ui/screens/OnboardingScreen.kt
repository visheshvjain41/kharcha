package com.kharcha.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import com.kharcha.app.R
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.kharcha.app.ui.demo.wholeRupeesToPaise
import com.kharcha.app.ui.demo.BudgetConfig
import com.kharcha.app.ui.demo.FixedCostItem
import com.kharcha.app.ui.demo.PermissionPlaceholderState
import com.kharcha.app.ui.demo.formatRupees
import com.kharcha.app.ui.theme.KharchaAccent
import com.kharcha.app.ui.theme.KharchaBackground
import com.kharcha.app.ui.theme.KharchaCard
import com.kharcha.app.ui.theme.KharchaCardElevated
import com.kharcha.app.ui.theme.KharchaDivider
import com.kharcha.app.ui.theme.KharchaOnAccent
import com.kharcha.app.ui.theme.KharchaTextPrimary
import com.kharcha.app.ui.theme.KharchaTextSecondary

@Composable
fun OnboardingScreen(
    initialConfig: BudgetConfig,
    initialPermissions: PermissionPlaceholderState,
    consentCopy: String,
    onComplete: (BudgetConfig, PermissionPlaceholderState) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var step by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf(initialConfig.studentName) }
    var moneyInText by remember { mutableStateOf((initialConfig.monthlyBudget / 100).toString()) }
    var cycleStartText by remember { mutableStateOf(initialConfig.cycleStartDay.toString()) }
    var fixedCosts by remember { mutableStateOf(initialConfig.fixedCosts) }
    var newCostName by remember { mutableStateOf("") }
    var newCostAmount by remember { mutableStateOf("") }
    var consentAccepted by remember { mutableStateOf(initialPermissions.consentAccepted) }
    var accessibilityEnabled by remember { mutableStateOf(initialPermissions.accessibilityEnabled) }
    var notificationEnabled by remember { mutableStateOf(initialPermissions.notificationAccessEnabled) }

    val buildUpdatedConfig = {
        val monthly = (wholeRupeesToPaise(moneyInText) ?: initialConfig.monthlyBudget).coerceAtLeast(50000)
        val cycleDay = (cycleStartText.toIntOrNull() ?: initialConfig.cycleStartDay).coerceIn(1, 28)
        BudgetConfig(
            studentName = name.ifBlank { initialConfig.studentName },
            monthlyBudget = monthly,
            dailyLimit = initialConfig.dailyLimit,
            cycleStartDay = cycleDay,
            fixedCosts = fixedCosts
        )
    }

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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            if (step > 0) step -= 1 else onClose()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = KharchaTextPrimary
                        )
                    }
                    Text(
                        text = "Setup",
                        style = MaterialTheme.typography.titleLarge,
                        color = KharchaTextPrimary
                    )
                }
                Text(
                    text = "Step ${step + 1} of 4",
                    style = MaterialTheme.typography.labelMedium,
                    color = KharchaTextSecondary
                )
            }
        }

        when (step) {
            0 -> {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = KharchaCard,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = "Your monthly plan",
                                style = MaterialTheme.typography.headlineMedium,
                                color = KharchaTextPrimary
                            )
                            Text(
                                text = "Set your name, money in, and when your budget cycle resets.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = KharchaTextSecondary
                            )

                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text("Name") },
                                singleLine = true,
                                colors = onboardingFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = moneyInText,
                                onValueChange = { input -> moneyInText = input.filter { it.isDigit() } },
                                label = { Text("Money in this month (₹)") },
                                prefix = { Text("₹ ") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = onboardingFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = cycleStartText,
                                onValueChange = { input -> cycleStartText = input.filter { it.isDigit() } },
                                label = { Text("Cycle start date (day 1-28)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = onboardingFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = KharchaCard,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Fixed costs",
                                style = MaterialTheme.typography.titleMedium,
                                color = KharchaTextPrimary
                            )
                            fixedCosts.forEachIndexed { index, cost ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = cost.name,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = KharchaTextPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = formatRupees(cost.amount),
                                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                        color = KharchaTextPrimary
                                    )
                                    IconButton(
                                        onClick = { fixedCosts = fixedCosts.filterNot { it.id == cost.id } }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Remove ${cost.name}",
                                            tint = KharchaTextSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                if (index < fixedCosts.lastIndex) {
                                    HorizontalDivider(color = KharchaDivider)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = newCostName,
                                    onValueChange = { newCostName = it },
                                    label = { Text("Item") },
                                    singleLine = true,
                                    colors = onboardingFieldColors(),
                                    modifier = Modifier.weight(1.4f)
                                )
                                OutlinedTextField(
                                    value = newCostAmount,
                                    onValueChange = { input -> newCostAmount = input.filter { it.isDigit() } },
                                    label = { Text("₹") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = onboardingFieldColors(),
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = {
                                        val amt = wholeRupeesToPaise(newCostAmount) ?: 0
                                        if (newCostName.isNotBlank() && amt > 0) {
                                            fixedCosts = fixedCosts + FixedCostItem(
                                                id = "fc_${System.currentTimeMillis()}",
                                                name = newCostName.trim(),
                                                amount = amt
                                            )
                                            newCostName = ""
                                            newCostAmount = ""
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Add fixed cost",
                                        tint = KharchaAccent
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Button(
                        onClick = { step = 1 },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = KharchaAccent,
                            contentColor = KharchaOnAccent
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Text(
                            text = "Continue",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            1 -> {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = KharchaCard,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(KharchaAccent.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = KharchaAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Text(
                                text = "On-device capture consent",
                                style = MaterialTheme.typography.headlineMedium,
                                color = KharchaTextPrimary
                            )
                            Text(
                                text = consentCopy,
                                style = MaterialTheme.typography.bodyLarge,
                                color = KharchaTextSecondary
                            )
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                consentAccepted = true
                                step = 2
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = KharchaAccent,
                                contentColor = KharchaOnAccent
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Text(
                                text = "Accept",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                consentAccepted = false
                                accessibilityEnabled = false
                                notificationEnabled = false
                                onComplete(
                                    buildUpdatedConfig(),
                                    PermissionPlaceholderState(
                                        consentAccepted = false,
                                        accessibilityEnabled = false,
                                        notificationAccessEnabled = false
                                    )
                                )
                            },
                            border = BorderStroke(1.dp, KharchaDivider),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = KharchaCard,
                                contentColor = KharchaTextPrimary
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Text(
                                text = "Not now",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }

            2 -> {
                item {
                    PermissionPlaceholderCard(
                        icon = Icons.Rounded.Person,
                        title = "Accessibility access",
                        description = "Demo switch. On your phone:\n" + stringResource(R.string.reader_setup_steps),
                        enabled = accessibilityEnabled,
                        onToggle = { accessibilityEnabled = it }
                    )
                }
                item {
                    Button(
                        onClick = { step = 3 },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = KharchaAccent,
                            contentColor = KharchaOnAccent
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Text(
                            text = "Continue",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            else -> {
                item {
                    PermissionPlaceholderCard(
                        icon = Icons.Rounded.Notifications,
                        title = "Notification access",
                        description = "Placeholder step for reading local UPI and bank payment notifications. No listener service is registered in this shell.",
                        enabled = notificationEnabled,
                        onToggle = { notificationEnabled = it }
                    )
                }
                item {
                    Button(
                        onClick = {
                            onComplete(
                                buildUpdatedConfig(),
                                PermissionPlaceholderState(
                                    consentAccepted = consentAccepted,
                                    accessibilityEnabled = accessibilityEnabled,
                                    notificationAccessEnabled = notificationEnabled
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = KharchaAccent,
                            contentColor = KharchaOnAccent
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Text(
                            text = "Finish setup",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionPlaceholderCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    enabled: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = KharchaCard,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(KharchaCardElevated),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = KharchaAccent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = KharchaTextPrimary
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyLarge,
                color = KharchaTextSecondary
            )
            HorizontalDivider(color = KharchaDivider)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (enabled) "Placeholder enabled" else "Placeholder off",
                    style = MaterialTheme.typography.titleMedium,
                    color = KharchaTextPrimary
                )
                Spacer(modifier = Modifier.width(12.dp))
                Switch(
                    checked = enabled,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = KharchaOnAccent,
                        checkedTrackColor = KharchaAccent,
                        uncheckedThumbColor = KharchaTextSecondary,
                        uncheckedTrackColor = KharchaCardElevated
                    )
                )
            }
        }
    }
}

@Composable
private fun onboardingFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = KharchaTextPrimary,
    unfocusedTextColor = KharchaTextPrimary,
    focusedBorderColor = KharchaAccent,
    unfocusedBorderColor = KharchaDivider,
    focusedLabelColor = KharchaAccent,
    unfocusedLabelColor = KharchaTextSecondary,
    cursorColor = KharchaAccent
)
