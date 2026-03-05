package com.student.expensetracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.student.expensetracker.data.model.Expense
import com.student.expensetracker.ui.theme.*
import com.student.expensetracker.viewmodel.ExpenseViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(
    viewModel: ExpenseViewModel,
    onAddExpense: () -> Unit,
    onSeeAllExpenses: () -> Unit
) {
    val expenses by viewModel.allExpenses.collectAsState()
    val categories by viewModel.allCategories.collectAsState()
    val monthlyBudget by viewModel.monthlyBudget.collectAsState()
    val userName by viewModel.userName.collectAsState()
    val currency by viewModel.currency.collectAsState()
    val monthlyTotal by viewModel.getMonthlyTotal().collectAsState(initial = 0.0)
    val categoryTotals by viewModel.getMonthlyCategoryTotals().collectAsState(initial = emptyList())

    val remaining = monthlyBudget - monthlyTotal
    val usedPercentage = if (monthlyBudget > 0) (monthlyTotal / monthlyBudget).coerceIn(0.0, 1.0) else 0.0

    val calendar = Calendar.getInstance()
    val monthFormat = SimpleDateFormat("MMM yyyy", Locale.getDefault())
    val currentMonth = monthFormat.format(calendar.time)

    val greeting = when (calendar.get(Calendar.HOUR_OF_DAY)) {
        in 0..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        else -> "Good evening"
    }

    // Get recent expenses (this month, limited to 5)
    val (monthStart, monthEnd) = viewModel.getMonthStartEnd()
    val monthlyExpenses by viewModel.getExpensesInRange(monthStart, monthEnd).collectAsState(initial = emptyList())
    val recentExpenses = monthlyExpenses.take(5)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Header
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "$greeting 👋",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextGrey
                    )
                    Text(
                        text = userName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextWhite,
                        fontWeight = FontWeight.Bold
                    )
                }
                FloatingActionButton(
                    onClick = onAddExpense,
                    containerColor = Purple60,
                    contentColor = TextWhite,
                    shape = CircleShape,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add Expense")
                }
            }
        }

        // Monthly Budget Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Purple60, Purple80)
                            ),
                            shape = RoundedCornerShape(20.dp)
                        )
                        .padding(24.dp)
                ) {
                    Column {
                        Text(
                            text = "MONTHLY BUDGET",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextWhite.copy(alpha = 0.8f),
                            letterSpacing = 1.5.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "$currency${String.format("%.2f", monthlyBudget)}",
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 36.sp),
                            color = TextWhite,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$currency${String.format("%.2f", monthlyTotal)} spent · $currency${String.format("%.2f", remaining)} remaining",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextWhite.copy(alpha = 0.85f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        // Progress bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(TextWhite.copy(alpha = 0.2f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(usedPercentage.toFloat())
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(
                                        if (usedPercentage > 0.8) ErrorRed
                                        else if (usedPercentage > 0.6) WarningYellow
                                        else TextWhite
                                    )
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${(usedPercentage * 100).toInt()}% used",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextWhite.copy(alpha = 0.7f)
                            )
                            Text(
                                text = currentMonth,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextWhite.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }
        }

        // Category Quick Summary
        item {
            if (categoryTotals.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(categoryTotals) { catTotal ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = DarkSurface)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = getCategoryEmoji(catTotal.category),
                                    fontSize = 24.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "$currency${String.format("%.0f", catTotal.total)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = getCategoryColor(catTotal.category),
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = catTotal.category,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextGrey
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recent Expenses Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Expenses",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextWhite,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onSeeAllExpenses) {
                    Text(
                        text = "See all →",
                        color = Purple80,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        // Recent Expenses List
        if (recentExpenses.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "📝", fontSize = 40.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No expenses yet",
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextGrey
                            )
                            Text(
                                text = "Tap + to add your first expense",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextGrey
                            )
                        }
                    }
                }
            }
        } else {
            items(recentExpenses) { expense ->
                ExpenseListItem(expense = expense, currency = currency)
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun ExpenseListItem(expense: Expense, currency: String) {
    val dateFormat = SimpleDateFormat("MMM d", Locale.getDefault())
    val todayFormat = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
    val expenseDate = Date(expense.date)
    val today = Date()

    val dateText = when {
        todayFormat.format(expenseDate) == todayFormat.format(today) -> "Today"
        todayFormat.format(expenseDate) == todayFormat.format(
            Date(today.time - 86400000)
        ) -> "Yesterday"
        else -> dateFormat.format(expenseDate)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(getCategoryColor(expense.category).copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = getCategoryEmoji(expense.category),
                        fontSize = 20.sp
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = expense.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextWhite,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = expense.category,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextGrey
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "-$currency${String.format("%.2f", expense.amount)}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = ErrorRed,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextGrey
                )
            }
        }
    }
}
