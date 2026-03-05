package com.student.expensetracker.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.student.expensetracker.data.local.CategoryTotal
import com.student.expensetracker.data.model.Expense
import com.student.expensetracker.ui.theme.*
import com.student.expensetracker.viewmodel.ExpenseViewModel
import java.util.*

@Composable
fun ReportsScreen(viewModel: ExpenseViewModel) {
    val currency by viewModel.currency.collectAsState()
    var selectedTab by remember { mutableStateOf(1) } // 0=Week, 1=Month, 2=Year
    val tabs = listOf("Week", "Month", "Year")

    // Compute date range based on selected tab
    val (startDate, endDate) = remember(selectedTab) {
        when (selectedTab) {
            0 -> viewModel.getWeekStartEnd()
            1 -> viewModel.getMonthStartEnd()
            2 -> viewModel.getYearStartEnd()
            else -> viewModel.getMonthStartEnd()
        }
    }

    val categoryTotals by viewModel.getCategoryTotals(startDate, endDate).collectAsState(initial = emptyList())
    val totalSpent by viewModel.getTotalInRange(startDate, endDate).collectAsState(initial = 0.0)
    val expenses by viewModel.getExpensesInRange(startDate, endDate).collectAsState(initial = emptyList())

    // Compute daily spending for the current week
    val weekRange = viewModel.getWeekStartEnd()
    val weekExpenses by viewModel.getExpensesInRange(weekRange.first, weekRange.second).collectAsState(initial = emptyList())
    val dailySpending = computeDailySpending(weekExpenses)

    val weekTotal by viewModel.getTotalInRange(weekRange.first, weekRange.second).collectAsState(initial = 0.0)
    val dailyAvg = if (dailySpending.values.any { it > 0 }) {
        val daysWithSpending = dailySpending.values.count { it > 0 }.coerceAtLeast(1)
        weekTotal / 7.0
    } else 0.0

    val highestDay = dailySpending.maxByOrNull { it.value }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Header
        Text(
            text = "Spending Overview",
            style = MaterialTheme.typography.bodyMedium,
            color = TextGrey
        )
        Text(
            text = "Reports",
            style = MaterialTheme.typography.headlineMedium,
            color = TextWhite,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Tab Selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(DarkSurface)
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            tabs.forEachIndexed { index, tab ->
                val isSelected = selectedTab == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) Purple60 else Color.Transparent)
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isSelected) TextWhite else TextGrey,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp)
                            .then(
                                Modifier.clickableNoRipple { selectedTab = index }
                            ),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Donut Chart
        if (categoryTotals.isNotEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Chart
                    Box(
                        modifier = Modifier.size(160.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        DonutChart(
                            categoryTotals = categoryTotals,
                            totalSpent = totalSpent
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$currency${totalSpent.toInt()}",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "spent",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextGrey
                            )
                        }
                    }

                    // Legend
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        categoryTotals.forEach { catTotal ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(getCategoryColor(catTotal.category))
                                )
                                Text(
                                    text = catTotal.category,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextGrey,
                                    modifier = Modifier.width(70.dp)
                                )
                                Text(
                                    text = "$currency${catTotal.total.toInt()}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextWhite,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        } else {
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
                    Text(
                        text = "No spending data yet",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextGrey
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Daily Spending
        Text(
            text = "Daily Spending",
            style = MaterialTheme.typography.titleMedium,
            color = TextWhite,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))

        val dayNames = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        val maxDaily = dailySpending.values.maxOrNull()?.coerceAtLeast(1.0) ?: 1.0

        dayNames.forEach { day ->
            val amount = dailySpending[day] ?: 0.0
            val fraction = (amount / maxDaily).toFloat().coerceIn(0f, 1f)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = day,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextGrey,
                    modifier = Modifier.width(36.dp)
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(12.dp)
                        .padding(horizontal = 8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(DarkSurface)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fraction)
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                when {
                                    fraction > 0.7f -> CategoryFood
                                    fraction > 0.4f -> Purple60
                                    else -> CategoryTransport
                                }
                            )
                    )
                }
                Text(
                    text = "$currency${amount.toInt()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextGrey,
                    modifier = Modifier.width(40.dp),
                    textAlign = TextAlign.End
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Summary Stats
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                value = "$currency${weekTotal.toInt()}",
                label = "This Week",
                color = CategorySchool,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                value = "$currency${String.format("%.2f", dailyAvg)}",
                label = "Daily Avg",
                color = CategoryFood,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                value = highestDay?.key ?: "—",
                label = "Highest Day",
                color = ErrorRed,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun DonutChart(
    categoryTotals: List<CategoryTotal>,
    totalSpent: Double
) {
    Canvas(modifier = Modifier.size(160.dp)) {
        val strokeWidth = 28.dp.toPx()
        val radius = (size.minDimension - strokeWidth) / 2
        val center = Offset(size.width / 2, size.height / 2)

        var startAngle = -90f

        if (totalSpent > 0) {
            categoryTotals.forEach { catTotal ->
                val sweepAngle = (catTotal.total / totalSpent * 360).toFloat()
                val color = getCategoryColor(catTotal.category)

                drawArc(
                    color = color,
                    startAngle = startAngle,
                    sweepAngle = sweepAngle - 2f, // gap between segments
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = Size(radius * 2, radius * 2)
                )
                startAngle += sweepAngle
            }
        } else {
            drawArc(
                color = DarkSurfaceVariant,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2)
            )
        }
    }
}

@Composable
fun StatCard(
    value: String,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = color,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = TextGrey
            )
        }
    }
}

fun computeDailySpending(expenses: List<Expense>): Map<String, Double> {
    val dayNames = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val dailyMap = dayNames.associateWith { 0.0 }.toMutableMap()

    expenses.forEach { expense ->
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = expense.date
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        val dayName = when (dayOfWeek) {
            Calendar.MONDAY -> "Mon"
            Calendar.TUESDAY -> "Tue"
            Calendar.WEDNESDAY -> "Wed"
            Calendar.THURSDAY -> "Thu"
            Calendar.FRIDAY -> "Fri"
            Calendar.SATURDAY -> "Sat"
            Calendar.SUNDAY -> "Sun"
            else -> "Mon"
        }
        dailyMap[dayName] = (dailyMap[dayName] ?: 0.0) + expense.amount
    }

    return dailyMap
}

// Extension to make clickable without ripple
@Composable
fun Modifier.clickableNoRipple(onClick: () -> Unit): Modifier {
    return this.then(
        Modifier.clickable(
            indication = null,
            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
            onClick = onClick
        )
    )
}
