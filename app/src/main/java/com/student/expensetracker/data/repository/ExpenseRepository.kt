package com.student.expensetracker.data.repository

import com.student.expensetracker.data.local.CategoryTotal
import com.student.expensetracker.data.local.ExpenseDao
import com.student.expensetracker.data.local.CategoryDao
import com.student.expensetracker.data.model.Category
import com.student.expensetracker.data.model.Expense
import kotlinx.coroutines.flow.Flow

class ExpenseRepository(
    private val expenseDao: ExpenseDao,
    private val categoryDao: CategoryDao
) {
    // Expense operations
    val allExpenses: Flow<List<Expense>> = expenseDao.getAllExpenses()

    suspend fun insertExpense(expense: Expense): Long = expenseDao.insertExpense(expense)

    suspend fun updateExpense(expense: Expense) = expenseDao.updateExpense(expense)

    suspend fun deleteExpense(expense: Expense) = expenseDao.deleteExpense(expense)

    suspend fun getExpenseById(id: Long): Expense? = expenseDao.getExpenseById(id)

    fun getExpensesByCategory(category: String): Flow<List<Expense>> =
        expenseDao.getExpensesByCategory(category)

    fun getExpensesByDateRange(startDate: Long, endDate: Long): Flow<List<Expense>> =
        expenseDao.getExpensesByDateRange(startDate, endDate)

    fun getTotalByDateRange(startDate: Long, endDate: Long): Flow<Double> =
        expenseDao.getTotalByDateRange(startDate, endDate)

    fun getTotalsByCategory(startDate: Long, endDate: Long): Flow<List<CategoryTotal>> =
        expenseDao.getTotalsByCategory(startDate, endDate)

    suspend fun deleteAllExpenses() = expenseDao.deleteAllExpenses()

    // Category operations
    val allCategories: Flow<List<Category>> = categoryDao.getAllCategories()

    suspend fun insertCategory(category: Category): Long = categoryDao.insertCategory(category)

    suspend fun updateCategory(category: Category) = categoryDao.updateCategory(category)

    suspend fun deleteCategory(category: Category) = categoryDao.deleteCategory(category)

    suspend fun getCategoryByName(name: String): Category? = categoryDao.getCategoryByName(name)

    suspend fun getCategoryCount(): Int = categoryDao.getCategoryCount()
}
