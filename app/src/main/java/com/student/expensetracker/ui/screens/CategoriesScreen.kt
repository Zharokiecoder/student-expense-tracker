package com.student.expensetracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.student.expensetracker.ui.theme.*
import com.student.expensetracker.viewmodel.ExpenseViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreen(viewModel: ExpenseViewModel) {
    val categories by viewModel.allCategories.collectAsState()
    val monthlyBudget by viewModel.monthlyBudget.collectAsState()
    val currency by viewModel.currency.collectAsState()
    val categoryTotals by viewModel.getMonthlyCategoryTotals().collectAsState(initial = emptyList())
    val monthlyTotal by viewModel.getMonthlyTotal().collectAsState(initial = 0.0)

    var showAddDialog by remember { mutableStateOf(false) }

    val calendar = Calendar.getInstance()
    val monthFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Header
        Text(
            text = monthFormat.format(calendar.time),
            style = MaterialTheme.typography.bodyMedium,
            color = TextGrey
        )
        Text(
            text = "By Category",
            style = MaterialTheme.typography.headlineMedium,
            color = TextWhite,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Category Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(categories) { category ->
                val total = categoryTotals.find { it.category == category.name }?.total ?: 0.0
                val percentage = if (monthlyBudget > 0) (total / monthlyBudget * 100) else 0.0
                val progressFraction = if (monthlyBudget > 0) (total / monthlyBudget).coerceIn(0.0, 1.0).toFloat() else 0f
                val catColor = getCategoryColor(category.name)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = category.emoji,
                            fontSize = 32.sp
                        )
                        Column {
                            Text(
                                text = category.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${String.format("%.1f", percentage)}% of budget",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextGrey
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$currency${String.format("%.2f", total)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = catColor,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            // Progress bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(catColor.copy(alpha = 0.2f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(progressFraction)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(catColor)
                                )
                            }
                        }
                    }
                }
            }

            // New Category Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clickable { showAddDialog = true },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = DarkSurface.copy(alpha = 0.5f)
                    )
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Filled.Add,
                                contentDescription = "Add Category",
                                tint = TextGrey,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "New Category",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextGrey
                            )
                        }
                    }
                }
            }
        }
    }

    // Add Category Dialog
    if (showAddDialog) {
        AddCategoryDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { name, emoji, color ->
                viewModel.addCategory(name, emoji, color)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun AddCategoryDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var emoji by remember { mutableStateOf("📦") }

    val colorOptions = listOf(
        "#FF9800", "#4CAF50", "#2196F3", "#F44336",
        "#00BCD4", "#9C27B0", "#FF5722", "#607D8B"
    )
    var selectedColor by remember { mutableStateOf(colorOptions[0]) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        titleContentColor = TextWhite,
        textContentColor = TextGrey,
        title = {
            Text(
                text = "New Category",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Category Name", color = TextGrey) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Purple60,
                        unfocusedBorderColor = DarkSurfaceVariant,
                        cursorColor = Purple80,
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite
                    ),
                    singleLine = true
                )
                OutlinedTextField(
                    value = emoji,
                    onValueChange = { emoji = it },
                    label = { Text("Emoji", color = TextGrey) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Purple60,
                        unfocusedBorderColor = DarkSurfaceVariant,
                        cursorColor = Purple80,
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite
                    ),
                    singleLine = true
                )
                Text(
                    text = "Color",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextGrey
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    colorOptions.forEach { color ->
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(android.graphics.Color.parseColor(color)))
                                .clickable { selectedColor = color }
                                .then(
                                    if (selectedColor == color) {
                                        Modifier
                                            .padding(2.dp)
                                    } else Modifier
                                )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onAdd(name, emoji, selectedColor)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Purple60)
            ) {
                Text("Add", color = TextWhite)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextGrey)
            }
        }
    )
}
