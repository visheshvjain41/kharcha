package com.kharcha.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import com.kharcha.app.R
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.kharcha.app.ui.demo.wholeRupeesToPaise
import com.kharcha.app.ui.demo.BudgetConfig
import com.kharcha.app.ui.demo.PermissionPlaceholderState
import com.kharcha.app.ui.theme.KharchaAccent
import com.kharcha.app.ui.theme.KharchaBackground
import com.kharcha.app.ui.theme.KharchaCard
import com.kharcha.app.ui.theme.KharchaCardElevated
import com.kharcha.app.ui.theme.KharchaDanger
import com.kharcha.app.ui.theme.KharchaDivider
import com.kharcha.app.ui.theme.KharchaOnAccent
import com.kharcha.app.ui.theme.KharchaTextPrimary
import com.kharcha.app.ui.theme.KharchaTextSecondary

@Composable
fun SettingsScreen(
    budgetConfig: BudgetConfig,
    permissions: PermissionPlaceholderState,
    onSaveBudget: (BudgetConfig) -> Unit,
    onUpdatePermissions: (PermissionPlaceholderState) -> Unit,
    onOpenOnboarding: () -> Unit,
    onDeleteAllData: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var monthlyText by remember(budgetConfig.monthlyBudget) {
        mutableStateOf((budgetConfig.monthlyBudget / 100).toString())
    }
    var dailyText by remember(budgetConfig.dailyLimit) {
        mutableStateOf((budgetConfig.dailyLimit / 100).toString())
    }
    var cycleDayText by remember(budgetConfig.cycleStartDay) {
        mutableStateOf(budgetConfig.cycleStartDay.toString())
    }
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = KharchaCard,
            title = {
                Text(
                    text = "Delete all data?",
                    color = KharchaTextPrimary
                )
            },
            text = {
                Text(
                    text = "This removes all saved expenses and resets local settings on this phone.",
                    color = KharchaTextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteAllData()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = KharchaDanger,
                        contentColor = KharchaTextPrimary
                    )
                ) {
                    Text("Delete all")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel", color = KharchaTextSecondary)
                }
            }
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
                    text = "Settings",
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Edit budget",
                        style = MaterialTheme.typography.titleMedium,
                        color = KharchaTextPrimary
                    )
                    OutlinedTextField(
                        value = monthlyText,
                        onValueChange = { input -> monthlyText = input.filter { it.isDigit() } },
                        label = { Text("Monthly budget (₹)") },
                        prefix = { Text("₹ ") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = settingsFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = dailyText,
                        onValueChange = { input -> dailyText = input.filter { it.isDigit() } },
                        label = { Text("Daily spend limit (₹)") },
                        prefix = { Text("₹ ") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = settingsFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = cycleDayText,
                        onValueChange = { input -> cycleDayText = input.filter { it.isDigit() } },
                        label = { Text("Cycle start day (1-28)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = settingsFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            val monthly = (wholeRupeesToPaise(monthlyText) ?: budgetConfig.monthlyBudget).coerceAtLeast(50000)
                            val daily = (wholeRupeesToPaise(dailyText) ?: budgetConfig.dailyLimit).coerceAtLeast(5000)
                            val cycle = (cycleDayText.toIntOrNull() ?: budgetConfig.cycleStartDay).coerceIn(1, 28)
                            onSaveBudget(
                                budgetConfig.copy(
                                    monthlyBudget = monthly,
                                    dailyLimit = daily,
                                    cycleStartDay = cycle
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = KharchaAccent,
                            contentColor = KharchaOnAccent
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            text = "Save budget",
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
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Permissions",
                        style = MaterialTheme.typography.titleMedium,
                        color = KharchaTextPrimary
                    )
                    PermissionToggleRow(
                        title = "Accessibility access",
                        subtitle = "Demo switch. On your phone:\n" + stringResource(R.string.reader_setup_steps),
                        checked = permissions.accessibilityEnabled,
                        onCheckedChange = {
                            onUpdatePermissions(permissions.copy(accessibilityEnabled = it))
                        }
                    )
                    HorizontalDivider(color = KharchaDivider)
                    PermissionToggleRow(
                        title = "Notification access",
                        subtitle = "Placeholder toggle (no listener active)",
                        checked = permissions.notificationAccessEnabled,
                        onCheckedChange = {
                            onUpdatePermissions(permissions.copy(notificationAccessEnabled = it))
                        }
                    )
                    HorizontalDivider(color = KharchaDivider)
                    OutlinedButton(
                        onClick = onOpenOnboarding,
                        border = BorderStroke(1.dp, KharchaDivider),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = KharchaCardElevated,
                            contentColor = KharchaTextPrimary
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Open onboarding setup")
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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Data on this phone",
                        style = MaterialTheme.typography.titleMedium,
                        color = KharchaTextPrimary
                    )
                    Text(
                        text = "Nothing is uploaded. Delete everything stored locally at any time.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = KharchaTextSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = { showDeleteDialog = true },
                        border = BorderStroke(1.dp, KharchaDanger.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = KharchaDanger
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Delete all data",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionToggleRow(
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
private fun settingsFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = KharchaTextPrimary,
    unfocusedTextColor = KharchaTextPrimary,
    focusedBorderColor = KharchaAccent,
    unfocusedBorderColor = KharchaDivider,
    focusedLabelColor = KharchaAccent,
    unfocusedLabelColor = KharchaTextSecondary,
    cursorColor = KharchaAccent
)
