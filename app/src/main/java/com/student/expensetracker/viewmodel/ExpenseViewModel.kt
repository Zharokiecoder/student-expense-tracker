package com.student.expensetracker.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.student.expensetracker.data.local.AppDatabase
import com.student.expensetracker.data.local.CategoryTotal
import com.student.expensetracker.data.model.Category
import com.student.expensetracker.data.model.Expense
import com.student.expensetracker.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*

class ExpenseViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ExpenseRepository
    private val prefs = application.getSharedPreferences("expense_prefs", Context.MODE_PRIVATE)

    val allExpenses: StateFlow<List<Expense>>
    val allCategories: StateFlow<List<Category>>

    private val _monthlyBudget = MutableStateFlow(prefs.getFloat("monthly_budget", 500f).toDouble())
    val monthlyBudget: StateFlow<Double> = _monthlyBudget.asStateFlow()

    private val _userName = MutableStateFlow(prefs.getString("user_name", "Student") ?: "Student")
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _currency = MutableStateFlow(prefs.getString("currency", "$") ?: "$")
    val currency: StateFlow<String> = _currency.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = ExpenseRepository(database.expenseDao(), database.categoryDao())

        allExpenses = repository.allExpenses
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        allCategories = repository.allCategories
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    // --- Expense operations ---

    fun addExpense(amount: Double, description: String, category: String, date: Long, note: String = "") {
        viewModelScope.launch {
            repository.insertExpense(
                Expense(
                    amount = amount,
                    description = description,
                    category = category,
                    date = date,
                    note = note
                )
            )
        }
    }

    fun updateExpense(expense: Expense) {
        viewModelScope.launch {
            repository.updateExpense(expense)
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            repository.deleteExpense(expense)
        }
    }

    fun deleteAllExpenses() {
        viewModelScope.launch {
            repository.deleteAllExpenses()
        }
    }

    // --- Category operations ---

    fun addCategory(name: String, emoji: String, colorHex: String) {
        viewModelScope.launch {
            repository.insertCategory(
                Category(name = name, emoji = emoji, colorHex = colorHex)
            )
        }
    }

    fun deleteCategory(category: Category) {
        viewModelScope.launch {
            repository.deleteCategory(category)
        }
    }

    // --- Settings ---

    fun updateUserName(name: String) {
        _userName.value = name
        prefs.edit().putString("user_name", name).apply()
    }

    fun updateMonthlyBudget(budget: Double) {
        _monthlyBudget.value = budget
        prefs.edit().putFloat("monthly_budget", budget.toFloat()).apply()
    }

    fun updateCurrency(currency: String) {
        _currency.value = currency
        prefs.edit().putString("currency", currency).apply()
    }

    // --- Computed data ---

    fun getMonthStartEnd(calendar: Calendar = Calendar.getInstance()): Pair<Long, Long> {
        val start = calendar.clone() as Calendar
        start.set(Calendar.DAY_OF_MONTH, 1)
        start.set(Calendar.HOUR_OF_DAY, 0)
        start.set(Calendar.MINUTE, 0)
        start.set(Calendar.SECOND, 0)
        start.set(Calendar.MILLISECOND, 0)

        val end = calendar.clone() as Calendar
        end.set(Calendar.DAY_OF_MONTH, end.getActualMaximum(Calendar.DAY_OF_MONTH))
        end.set(Calendar.HOUR_OF_DAY, 23)
        end.set(Calendar.MINUTE, 59)
        end.set(Calendar.SECOND, 59)
        end.set(Calendar.MILLISECOND, 999)

        return Pair(start.timeInMillis, end.timeInMillis)
    }

    fun getWeekStartEnd(calendar: Calendar = Calendar.getInstance()): Pair<Long, Long> {
        val start = calendar.clone() as Calendar
        start.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        start.set(Calendar.HOUR_OF_DAY, 0)
        start.set(Calendar.MINUTE, 0)
        start.set(Calendar.SECOND, 0)
        start.set(Calendar.MILLISECOND, 0)

        val end = start.clone() as Calendar
        end.add(Calendar.DAY_OF_WEEK, 6)
        end.set(Calendar.HOUR_OF_DAY, 23)
        end.set(Calendar.MINUTE, 59)
        end.set(Calendar.SECOND, 59)
        end.set(Calendar.MILLISECOND, 999)

        return Pair(start.timeInMillis, end.timeInMillis)
    }

    fun getYearStartEnd(calendar: Calendar = Calendar.getInstance()): Pair<Long, Long> {
        val start = calendar.clone() as Calendar
        start.set(Calendar.MONTH, Calendar.JANUARY)
        start.set(Calendar.DAY_OF_MONTH, 1)
        start.set(Calendar.HOUR_OF_DAY, 0)
        start.set(Calendar.MINUTE, 0)
        start.set(Calendar.SECOND, 0)
        start.set(Calendar.MILLISECOND, 0)

        val end = calendar.clone() as Calendar
        end.set(Calendar.MONTH, Calendar.DECEMBER)
        end.set(Calendar.DAY_OF_MONTH, 31)
        end.set(Calendar.HOUR_OF_DAY, 23)
        end.set(Calendar.MINUTE, 59)
        end.set(Calendar.SECOND, 59)
        end.set(Calendar.MILLISECOND, 999)

        return Pair(start.timeInMillis, end.timeInMillis)
    }

    fun getMonthlyExpenses(): Flow<List<Expense>> {
        val (start, end) = getMonthStartEnd()
        return repository.getExpensesByDateRange(start, end)
    }

    fun getMonthlyTotal(): Flow<Double> {
        val (start, end) = getMonthStartEnd()
        return repository.getTotalByDateRange(start, end)
    }

    fun getMonthlyCategoryTotals(): Flow<List<CategoryTotal>> {
        val (start, end) = getMonthStartEnd()
        return repository.getTotalsByCategory(start, end)
    }

    fun getCategoryTotals(startDate: Long, endDate: Long): Flow<List<CategoryTotal>> {
        return repository.getTotalsByCategory(startDate, endDate)
    }

    fun getExpensesInRange(startDate: Long, endDate: Long): Flow<List<Expense>> {
        return repository.getExpensesByDateRange(startDate, endDate)
    }

    fun getTotalInRange(startDate: Long, endDate: Long): Flow<Double> {
        return repository.getTotalByDateRange(startDate, endDate)
    }
}
