package com.kotlinlearning.expense.data

import com.kotlinlearning.expense.model.Expense
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.util.concurrent.atomic.AtomicLong

class InMemoryExpenseRepository {
    private val nextId = AtomicLong(1)
    private val items = MutableStateFlow<List<Expense>>(emptyList())

    fun observeAll(): Flow<List<Expense>> = items

    suspend fun getById(id: Long): Expense? = items.value.find { it.id == id }

    suspend fun insert(expense: Expense): Long {
        val id = nextId.getAndIncrement()
        val saved = expense.copy(id = id)
        items.update { it + saved }
        return id
    }

    suspend fun update(expense: Expense) {
        items.update { list ->
            list.map { if (it.id == expense.id) expense else it }
        }
    }

    suspend fun delete(expense: Expense) {
        items.update { list -> list.filter { it.id != expense.id } }
    }

    fun observeById(id: Long): Flow<Expense?> =
        items.map { list -> list.find { it.id == id } }
}
