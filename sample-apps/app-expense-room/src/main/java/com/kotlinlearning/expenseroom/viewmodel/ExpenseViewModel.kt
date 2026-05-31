package com.kotlinlearning.expenseroom.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kotlinlearning.expenseroom.data.AppDatabase
import com.kotlinlearning.expenseroom.data.RoomExpenseRepository
import com.kotlinlearning.expenseroom.model.Expense
import com.kotlinlearning.expenseroom.model.ExpenseType
import com.kotlinlearning.expenseroom.util.matchesMonth
import com.kotlinlearning.expenseroom.util.matchesSearch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class ExpenseUiState(
    val expenses: List<Expense> = emptyList(),
    val totalIncome: Long = 0,
    val totalExpense: Long = 0,
    val balance: Long = 0,
    val categoryExpenses: Map<String, Long> = emptyMap(),
    val year: Int = Calendar.getInstance().get(Calendar.YEAR),
    val month: Int = Calendar.getInstance().get(Calendar.MONTH) + 1,
    val searchQuery: String = "",
)

class ExpenseViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = RoomExpenseRepository(
        AppDatabase.getInstance(application).expenseDao(),
    )

    private val searchQuery = MutableStateFlow("")
    private val selectedYear = MutableStateFlow(Calendar.getInstance().get(Calendar.YEAR))
    private val selectedMonth = MutableStateFlow(Calendar.getInstance().get(Calendar.MONTH) + 1)

    val uiState: StateFlow<ExpenseUiState> = combine(
        repository.observeAll(),
        searchQuery,
        selectedYear,
        selectedMonth,
    ) { all, query, year, month ->
        val filtered = all
            .filter { matchesMonth(it, year, month) && matchesSearch(it, query) }
            .sortedByDescending { it.createdAt }

        val income = filtered.filter { it.type == ExpenseType.INCOME }.sumOf { it.amount }
        val expense = filtered.filter { it.type == ExpenseType.EXPENSE }.sumOf { it.amount }
        val categoryMap = filtered
            .filter { it.type == ExpenseType.EXPENSE }
            .groupBy { it.category }
            .mapValues { (_, list) -> list.sumOf { it.amount } }
            .filter { it.value > 0 }

        ExpenseUiState(
            expenses = filtered,
            totalIncome = income,
            totalExpense = expense,
            balance = income - expense,
            categoryExpenses = categoryMap,
            year = year,
            month = month,
            searchQuery = query,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ExpenseUiState())

    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun previousMonth() {
        if (selectedMonth.value == 1) {
            selectedMonth.value = 12
            selectedYear.value -= 1
        } else {
            selectedMonth.value -= 1
        }
    }

    fun nextMonth() {
        if (selectedMonth.value == 12) {
            selectedMonth.value = 1
            selectedYear.value += 1
        } else {
            selectedMonth.value += 1
        }
    }

    fun saveExpense(
        id: Long?,
        title: String,
        amount: Long,
        type: String,
        category: String,
        memo: String,
    ) {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty() || amount <= 0) return

        viewModelScope.launch {
            if (id == null) {
                repository.insert(
                    Expense(
                        title = trimmedTitle,
                        amount = amount,
                        type = type,
                        category = category,
                        memo = memo.trim(),
                    ),
                )
            } else {
                val existing = repository.getById(id) ?: return@launch
                repository.update(
                    existing.copy(
                        title = trimmedTitle,
                        amount = amount,
                        type = type,
                        category = category,
                        memo = memo.trim(),
                    ),
                )
            }
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            repository.delete(expense)
        }
    }

    suspend fun getExpense(id: Long): Expense? = repository.getById(id)
}
