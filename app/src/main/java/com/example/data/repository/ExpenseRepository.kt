package com.example.data.repository

import com.example.data.local.CategoryDao
import com.example.data.local.CategoryEntity
import com.example.data.local.DefaultCategories
import com.example.data.local.TransactionDao
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionWithCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class ExpenseRepository(
    private val categoryDao: CategoryDao,
    private val transactionDao: TransactionDao
) {
    private val seedMutex = Mutex()
    @Volatile
    private var seeded = false

    val categories: Flow<List<CategoryEntity>> = categoryDao.getAllCategories()

    val allTransactions: Flow<List<TransactionWithCategory>> =
        transactionDao.getAllTransactionsWithCategory()

    fun transactionsInRange(startMillis: Long, endMillis: Long): Flow<List<TransactionWithCategory>> =
        transactionDao.getTransactionsInRange(startMillis, endMillis)

    suspend fun ensureDefaultCategories() {
        if (seeded) return
        seedMutex.withLock {
            if (!seeded) {
                if (categoryDao.getCategoryCount() == 0) {
                    categoryDao.insertCategories(DefaultCategories.initialCategories)
                }
                seeded = true
            }
        }
    }

    suspend fun addTransaction(transaction: TransactionEntity): Long {
        ensureDefaultCategories()
        return transactionDao.insertTransaction(transaction)
    }

    suspend fun updateTransaction(transaction: TransactionEntity) {
        transactionDao.updateTransaction(transaction)
    }

    suspend fun deleteTransaction(id: Long) {
        transactionDao.deleteTransactionById(id)
    }

    suspend fun clearAllTransactions() {
        transactionDao.deleteAllTransactions()
    }

    suspend fun addCustomCategory(category: CategoryEntity): Long {
        ensureDefaultCategories()
        return categoryDao.insertCategory(category.copy(isDefault = false))
    }

    suspend fun deleteCustomCategory(categoryId: Long) {
        categoryDao.deleteCustomCategory(categoryId)
    }
}
