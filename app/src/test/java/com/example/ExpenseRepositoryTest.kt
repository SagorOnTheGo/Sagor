package com.example

import com.example.data.local.CategoryDao
import com.example.data.local.CategoryEntity
import com.example.data.local.TransactionDao
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionType
import com.example.data.local.TransactionWithCategory
import com.example.data.repository.ExpenseRepository
import com.example.util.YearMonthKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpenseRepositoryTest {

    private class FakeCategoryDao : CategoryDao {
        private val items = MutableStateFlow<List<CategoryEntity>>(emptyList())
        private var nextId = 1L

        override fun getAllCategories(): Flow<List<CategoryEntity>> = items

        override suspend fun getCategoryCount(): Int = items.value.size

        override suspend fun insertCategory(category: CategoryEntity): Long {
            val id = if (category.id == 0L) nextId++ else category.id
            val stored = category.copy(id = id)
            items.value = items.value.filterNot { it.id == id } + stored
            return id
        }

        override suspend fun insertCategories(categories: List<CategoryEntity>) {
            categories.forEach { insertCategory(it) }
        }

        override suspend fun deleteCustomCategory(categoryId: Long) {
            items.value = items.value.filterNot { it.id == categoryId && !it.isDefault }
        }

        fun currentList(): List<CategoryEntity> = items.value
    }

    private class FakeTransactionDao(
        private val categoryDao: FakeCategoryDao
    ) : TransactionDao {
        private val items = MutableStateFlow<List<TransactionEntity>>(emptyList())
        private var nextId = 1L

        override fun getAllTransactionsWithCategory(): Flow<List<TransactionWithCategory>> =
            items.map { list ->
                val cats = categoryDao.currentList().associateBy { it.id }
                list.map { tx -> TransactionWithCategory(tx, cats[tx.categoryId]) }
            }

        override fun getTransactionsInRange(
            startMillis: Long,
            endMillis: Long
        ): Flow<List<TransactionWithCategory>> =
            getAllTransactionsWithCategory().map { list ->
                list.filter {
                    it.transaction.dateMillis in startMillis until endMillis
                }
            }

        override suspend fun insertTransaction(transaction: TransactionEntity): Long {
            val id = if (transaction.id == 0L) nextId++ else transaction.id
            val stored = transaction.copy(id = id)
            items.value = items.value.filterNot { it.id == id } + stored
            return id
        }

        override suspend fun updateTransaction(transaction: TransactionEntity) {
            items.value = items.value.map { if (it.id == transaction.id) transaction else it }
        }

        override suspend fun deleteTransactionById(id: Long) {
            items.value = items.value.filterNot { it.id == id }
        }

        override suspend fun deleteAllTransactions() {
            items.value = emptyList()
        }
    }

    @Test
    fun `default categories seed once and monthly transactions filter accurately`() = runTest {
        val catDao = FakeCategoryDao()
        val txDao = FakeTransactionDao(catDao)
        val repository = ExpenseRepository(catDao, txDao)

        repository.ensureDefaultCategories()
        val categories = repository.categories.first()
        assertTrue(categories.any { it.name == "Food & Dining" && it.type == TransactionType.EXPENSE })
        assertTrue(categories.any { it.name == "Salary" && it.type == TransactionType.INCOME })

        val foodCat = categories.first { it.name == "Food & Dining" }
        val salaryCat = categories.first { it.name == "Salary" }

        val currentMonth = YearMonthKey.current()
        val inMonthDate = currentMonth.startMillis() + 3_600_000L
        val prevMonthDate = currentMonth.previous().startMillis() + 3_600_000L

        repository.addTransaction(
            TransactionEntity(
                title = "Kacchi Lunch",
                amount = 450.0,
                type = TransactionType.EXPENSE,
                categoryId = foodCat.id,
                dateMillis = inMonthDate,
                paymentMethod = "BKASH"
            )
        )
        repository.addTransaction(
            TransactionEntity(
                title = "Monthly Salary",
                amount = 45000.0,
                type = TransactionType.INCOME,
                categoryId = salaryCat.id,
                dateMillis = inMonthDate,
                paymentMethod = "BANK"
            )
        )
        repository.addTransaction(
            TransactionEntity(
                title = "Last Month Groceries",
                amount = 1200.0,
                type = TransactionType.EXPENSE,
                categoryId = foodCat.id,
                dateMillis = prevMonthDate,
                paymentMethod = "CASH"
            )
        )

        val monthItems = repository
            .transactionsInRange(currentMonth.startMillis(), currentMonth.endMillis())
            .first()
        assertEquals(2, monthItems.size)

        val totalExpense = monthItems
            .filter { it.transaction.type == TransactionType.EXPENSE }
            .sumOf { it.transaction.amount }
        val totalIncome = monthItems
            .filter { it.transaction.type == TransactionType.INCOME }
            .sumOf { it.transaction.amount }

        assertEquals(450.0, totalExpense, 0.001)
        assertEquals(45000.0, totalIncome, 0.001)
    }
}
