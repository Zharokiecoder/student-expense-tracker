package com.student.expensetracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.student.expensetracker.ui.theme.*
import com.student.expensetracker.viewmodel.ExpenseViewModel

@Composable
fun SettingsScreen(viewModel: ExpenseViewModel) {
    val userName by viewModel.userName.collectAsState()
    val monthlyBudget by viewModel.monthlyBudget.collectAsState()
    val currency by viewModel.currency.collectAsState()

    var editingName by remember { mutableStateOf(false) }
    var nameInput by remember { mutableStateOf(userName) }

    var editingBudget by remember { mutableStateOf(false) }
    var budgetInput by remember { mutableStateOf(monthlyBudget.toString()) }

    var showCurrencyDialog by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineMedium,
            color = TextWhite,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Profile Section
        Text(
            text = "PROFILE",
            style = MaterialTheme.typography.labelSmall,
            color = TextGrey,
            letterSpacing = 1.5.sp
        )
        Spacer(modifier = Modifier.height(12.dp))

        // User Name
        SettingsCard(
            icon = Icons.Filled.Person,
            title = "Display Name",
            subtitle = userName,
            onClick = {
                nameInput = userName
                editingName = true
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Budget Section
        Text(
            text = "BUDGET",
            style = MaterialTheme.typography.labelSmall,
            color = TextGrey,
            letterSpacing = 1.5.sp
        )
        Spacer(modifier = Modifier.height(12.dp))

        SettingsCard(
            icon = Icons.Filled.AccountBalanceWallet,
            title = "Monthly Budget",
            subtitle = "$currency${String.format("%.2f", monthlyBudget)}",
            onClick = {
                budgetInput = monthlyBudget.toInt().toString()
                editingBudget = true
            }
        )
        Spacer(modifier = Modifier.height(8.dp))
        SettingsCard(
            icon = Icons.Filled.CurrencyExchange,
            title = "Currency",
            subtitle = currency,
            onClick = { showCurrencyDialog = true }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Data Section
        Text(
            text = "DATA",
            style = MaterialTheme.typography.labelSmall,
            color = TextGrey,
            letterSpacing = 1.5.sp
        )
        Spacer(modifier = Modifier.height(12.dp))

        SettingsCard(
            icon = Icons.Filled.DeleteForever,
            title = "Clear All Data",
            subtitle = "Delete all expenses",
            onClick = { showClearDialog = true },
            isDestructive = true
        )

        Spacer(modifier = Modifier.height(40.dp))

        // App Info
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "📱", fontSize = 32.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Student Expense Tracker",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextWhite,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Version 1.0",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextGrey
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    // Edit Name Dialog
    if (editingName) {
        AlertDialog(
            onDismissRequest = { editingName = false },
            containerColor = DarkSurface,
            title = {
                Text("Display Name", color = TextWhite, fontWeight = FontWeight.Bold)
            },
            text = {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Purple60,
                        unfocusedBorderColor = DarkSurfaceVariant,
                        cursorColor = Purple80,
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite
                    ),
                    singleLine = true,
                    placeholder = { Text("Enter your name", color = TextGrey) }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (nameInput.isNotBlank()) {
                            viewModel.updateUserName(nameInput)
                            editingName = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Purple60)
                ) {
                    Text("Save", color = TextWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingName = false }) {
                    Text("Cancel", color = TextGrey)
                }
            }
        )
    }

    // Edit Budget Dialog
    if (editingBudget) {
        AlertDialog(
            onDismissRequest = { editingBudget = false },
            containerColor = DarkSurface,
            title = {
                Text("Monthly Budget", color = TextWhite, fontWeight = FontWeight.Bold)
            },
            text = {
                OutlinedTextField(
                    value = budgetInput,
                    onValueChange = { newValue ->
                        if (newValue.isEmpty() || newValue.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                            budgetInput = newValue
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Purple60,
                        unfocusedBorderColor = DarkSurfaceVariant,
                        cursorColor = Purple80,
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    placeholder = { Text("Enter budget", color = TextGrey) }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val budget = budgetInput.toDoubleOrNull()
                        if (budget != null && budget > 0) {
                            viewModel.updateMonthlyBudget(budget)
                            editingBudget = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Purple60)
                ) {
                    Text("Save", color = TextWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingBudget = false }) {
                    Text("Cancel", color = TextGrey)
                }
            }
        )
    }

    // Currency Dialog
    if (showCurrencyDialog) {
        val currencies = listOf("$", "€", "£", "¥", "₹", "₦", "₵")
        AlertDialog(
            onDismissRequest = { showCurrencyDialog = false },
            containerColor = DarkSurface,
            title = {
                Text("Select Currency", color = TextWhite, fontWeight = FontWeight.Bold)
            },
            text = {
                Column {
                    currencies.forEach { cur ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.updateCurrency(cur)
                                    showCurrencyDialog = false
                                }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = cur,
                                style = MaterialTheme.typography.titleLarge,
                                color = if (cur == currency) Purple80 else TextWhite
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            if (cur == currency) {
                                Icon(
                                    Icons.Filled.Check,
                                    contentDescription = "Selected",
                                    tint = Purple80
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }

    // Clear Data Dialog
    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = DarkSurface,
            title = {
                Text("Clear All Data?", color = TextWhite, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    "This will permanently delete all your expenses. This action cannot be undone.",
                    color = TextGrey
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteAllExpenses()
                        showClearDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
                ) {
                    Text("Delete All", color = TextWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel", color = TextGrey)
                }
            }
        )
    }
}

@Composable
fun SettingsCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    isDestructive: Boolean = false
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isDestructive) ErrorRed.copy(alpha = 0.15f)
                        else Purple60.copy(alpha = 0.15f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = title,
                    tint = if (isDestructive) ErrorRed else Purple80,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (isDestructive) ErrorRed else TextWhite,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextGrey
                )
            }
            Icon(
                Icons.Filled.ChevronRight,
                contentDescription = "Edit",
                tint = TextGrey,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
