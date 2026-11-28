package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.CategoryEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionType
import com.example.data.local.TransactionWithCategory
import com.example.data.preferences.CurrencyOption
import com.example.data.preferences.SettingsRepository
import com.example.data.preferences.SupportedCurrencies
import com.example.data.preferences.ThemeMode
import com.example.data.preferences.UserSettings
import com.example.data.repository.ExpenseRepository
import com.example.util.DateUtils
import com.example.util.YearMonthKey
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CategoryBreakdownItem(
    val categoryId: Long,
    val name: String,
    val iconKey: String,
    val colorHex: Long,
    val totalAmount: Double,
    val transactionCount: Int,
    val percentage: Float
)

data class DailyCashflowPoint(
    val dayOfMonth: Int,
    val expense: Double,
    val income: Double
)

data class MonthlyTrendPoint(
    val month: YearMonthKey,
    val expense: Double,
    val income: Double
)

data class DayTransactionGroup(
    val dayStartMillis: Long,
    val dayLabel: String,
    val netAmount: Double,
    val items: List<TransactionWithCategory>
)

data class HistoryFilterState(
    val query: String = "",
    val typeFilter: TransactionType? = null,
    val categoryIdFilter: Long? = null
)

data class ExpenseTrackerUiState(
    val selectedMonth: YearMonthKey = YearMonthKey.current(),
    val settings: UserSettings = UserSettings(),
    val categories: List<CategoryEntity> = emptyList(),
    val monthTransactions: List<TransactionWithCategory> = emptyList(),
    val groupedMonthTransactions: List<DayTransactionGroup> = emptyList(),
    val filteredHistoryGroups: List<DayTransactionGroup> = emptyList(),
    val historyFilter: HistoryFilterState = HistoryFilterState(),
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val netBalance: Double = 0.0,
    val todayExpense: Double = 0.0,
    val dailyAverageExpense: Double = 0.0,
    val expenseBreakdown: List<CategoryBreakdownItem> = emptyList(),
    val incomeBreakdown: List<CategoryBreakdownItem> = emptyList(),
    val dailyCashflow: List<DailyCashflowPoint> = emptyList(),
    val sixMonthTrend: List<MonthlyTrendPoint> = emptyList(),
    val isLoading: Boolean = true
)

class ExpenseTrackerViewModel(
    private val repository: ExpenseRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val selectedMonth = MutableStateFlow(YearMonthKey.current())
    private val historyFilter = MutableStateFlow(HistoryFilterState())

    @OptIn(ExperimentalCoroutinesApi::class)
    private val monthTransactionsFlow = selectedMonth.flatMapLatest { month ->
        repository.transactionsInRange(month.startMillis(), month.endMillis())
    }

    val uiState: StateFlow<ExpenseTrackerUiState> = combine(
        selectedMonth,
        settingsRepository.settings,
        repository.categories,
        monthTransactionsFlow,
        repository.allTransactions,
        historyFilter
    ) { values ->
        val month = values[0] as YearMonthKey
        val settings = values[1] as UserSettings
        @Suppress("UNCHECKED_CAST")
        val categories = values[2] as List<CategoryEntity>
        @Suppress("UNCHECKED_CAST")
        val monthItems = values[3] as List<TransactionWithCategory>
        @Suppress("UNCHECKED_CAST")
        val allItems = values[4] as List<TransactionWithCategory>
        val filter = values[5] as HistoryFilterState

        buildUiState(
            month = month,
            settings = settings,
            categories = categories,
            monthItems = monthItems,
            allItems = allItems,
            filter = filter
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ExpenseTrackerUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureDefaultCategories()
        }
    }

    fun selectPreviousMonth() {
        selectedMonth.update { it.previous() }
    }

    fun selectNextMonth() {
        selectedMonth.update { it.next() }
    }

    fun selectCurrentMonth() {
        selectedMonth.value = YearMonthKey.current()
    }

    fun setSearchQuery(query: String) {
        historyFilter.update { it.copy(query = query) }
    }

    fun setTypeFilter(type: TransactionType?) {
        historyFilter.update { it.copy(typeFilter = type, categoryIdFilter = null) }
    }

    fun setCategoryFilter(categoryId: Long?) {
        historyFilter.update { it.copy(categoryIdFilter = categoryId) }
    }

    fun saveTransaction(
        existingId: Long? = null,
        existingCreatedAt: Long? = null,
        title: String,
        amount: Double,
        type: TransactionType,
        categoryId: Long?,
        dateMillis: Long,
        paymentMethod: String
    ) {
        if (amount <= 0.0) return
        viewModelScope.launch {
            val cleanTitle = title.trim().ifEmpty {
                if (type == TransactionType.EXPENSE) "Daily Expense" else "Income"
            }
            if (existingId != null && existingId > 0L) {
                repository.updateTransaction(
                    TransactionEntity(
                        id = existingId,
                        title = cleanTitle,
                        amount = amount,
                        type = type,
                        categoryId = categoryId,
                        dateMillis = dateMillis,
                        paymentMethod = paymentMethod,
                        createdAtMillis = existingCreatedAt ?: System.currentTimeMillis()
                    )
                )
            } else {
                repository.addTransaction(
                    TransactionEntity(
                        title = cleanTitle,
                        amount = amount,
                        type = type,
                        categoryId = categoryId,
                        dateMillis = dateMillis,
                        paymentMethod = paymentMethod,
                        createdAtMillis = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            repository.deleteTransaction(id)
        }
    }

    fun restoreTransaction(entity: TransactionEntity) {
        viewModelScope.launch {
            repository.addTransaction(entity.copy(id = 0))
        }
    }

    fun addCustomCategory(
        name: String,
        type: TransactionType,
        iconKey: String,
        colorHex: Long
    ) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            repository.addCustomCategory(
                CategoryEntity(
                    name = trimmed,
                    type = type,
                    iconKey = iconKey,
                    colorHex = colorHex,
                    isDefault = false,
                    sortOrder = 99
                )
            )
        }
    }

    fun deleteCustomCategory(categoryId: Long) {
        viewModelScope.launch {
            repository.deleteCustomCategory(categoryId)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode)
        }
    }

    fun cycleQuickDarkMode(currentlyDark: Boolean) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(if (currentlyDark) ThemeMode.LIGHT else ThemeMode.DARK)
        }
    }

    fun setCurrency(currency: CurrencyOption) {
        viewModelScope.launch {
            settingsRepository.setCurrencyCode(currency.code)
        }
    }

    fun setMonthlyBudget(amount: Double?) {
        viewModelScope.launch {
            settingsRepository.setMonthlyBudget(amount)
        }
    }

    fun clearAllTransactions() {
        viewModelScope.launch {
            repository.clearAllTransactions()
        }
    }

    private fun buildUiState(
        month: YearMonthKey,
        settings: UserSettings,
        categories: List<CategoryEntity>,
        monthItems: List<TransactionWithCategory>,
        allItems: List<TransactionWithCategory>,
        filter: HistoryFilterState
    ): ExpenseTrackerUiState {
        var totalIncome = 0.0
        var totalExpense = 0.0
        var todayExpense = 0.0
        val todayStart = DateUtils.startOfDayMillis(System.currentTimeMillis())

        monthItems.forEach { item ->
            val tx = item.transaction
            if (tx.type == TransactionType.INCOME) {
                totalIncome += tx.amount
            } else {
                totalExpense += tx.amount
                if (DateUtils.startOfDayMillis(tx.dateMillis) == todayStart) {
                    todayExpense += tx.amount
                }
            }
        }

        val netBalance = totalIncome - totalExpense
        val elapsedDays = DateUtils.elapsedDaysInMonth(month)
        val dailyAvg = if (totalExpense > 0.0) totalExpense / elapsedDays else 0.0

        val groupedMonth = groupByDay(monthItems)

        val filteredList = monthItems.filter { item ->
            val tx = item.transaction
            val matchesQuery = filter.query.isBlank() ||
                tx.title.contains(filter.query, ignoreCase = true) ||
                (item.category?.name?.contains(filter.query, ignoreCase = true) == true) ||
                tx.paymentMethod.contains(filter.query, ignoreCase = true)
            val matchesType = filter.typeFilter == null || tx.type == filter.typeFilter
            val matchesCategory = filter.categoryIdFilter == null || tx.categoryId == filter.categoryIdFilter
            matchesQuery && matchesType && matchesCategory
        }
        val groupedFiltered = groupByDay(filteredList)

        val expenseBreakdown = computeBreakdown(monthItems, TransactionType.EXPENSE, totalExpense)
        val incomeBreakdown = computeBreakdown(monthItems, TransactionType.INCOME, totalIncome)
        val dailyCashflow = computeDailyCashflow(month, monthItems)
        val sixMonthTrend = computeSixMonthTrend(month, allItems)

        return ExpenseTrackerUiState(
            selectedMonth = month,
            settings = settings,
            categories = categories,
            monthTransactions = monthItems,
            groupedMonthTransactions = groupedMonth,
            filteredHistoryGroups = groupedFiltered,
            historyFilter = filter,
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            netBalance = netBalance,
            todayExpense = todayExpense,
            dailyAverageExpense = dailyAvg,
            expenseBreakdown = expenseBreakdown,
            incomeBreakdown = incomeBreakdown,
            dailyCashflow = dailyCashflow,
            sixMonthTrend = sixMonthTrend,
            isLoading = false
        )
    }

    private fun groupByDay(items: List<TransactionWithCategory>): List<DayTransactionGroup> {
        return items
            .groupBy { DateUtils.startOfDayMillis(it.transaction.dateMillis) }
            .toSortedMap(compareByDescending { it })
            .map { (dayStart, dayItems) ->
                val dayNet = dayItems.sumOf {
                    if (it.transaction.type == TransactionType.INCOME) it.transaction.amount
                    else -it.transaction.amount
                }
                DayTransactionGroup(
                    dayStartMillis = dayStart,
                    dayLabel = DateUtils.formatDayHeader(dayStart),
                    netAmount = dayNet,
                    items = dayItems
                )
            }
    }

    private fun computeBreakdown(
        items: List<TransactionWithCategory>,
        type: TransactionType,
        totalForType: Double
    ): List<CategoryBreakdownItem> {
        if (totalForType <= 0.0) return emptyList()
        return items
            .filter { it.transaction.type == type }
            .groupBy { it.category }
            .map { (cat, txList) ->
                val sum = txList.sumOf { it.transaction.amount }
                CategoryBreakdownItem(
                    categoryId = cat?.id ?: -1L,
                    name = cat?.name ?: "Uncategorized",
                    iconKey = cat?.iconKey ?: "category",
                    colorHex = cat?.colorHex ?: 0xFF64748B,
                    totalAmount = sum,
                    transactionCount = txList.size,
                    percentage = (sum / totalForType).toFloat().coerceIn(0f, 1f)
                )
            }
            .sortedByDescending { it.totalAmount }
    }

    private fun computeDailyCashflow(
        month: YearMonthKey,
        items: List<TransactionWithCategory>
    ): List<DailyCashflowPoint> {
        val days = month.daysInMonth()
        val expenseByDay = DoubleArray(days + 1)
        val incomeByDay = DoubleArray(days + 1)

        items.forEach { item ->
            val day = DateUtils.dayOfMonth(item.transaction.dateMillis).coerceIn(1, days)
            if (item.transaction.type == TransactionType.EXPENSE) {
                expenseByDay[day] += item.transaction.amount
            } else {
                incomeByDay[day] += item.transaction.amount
            }
        }

        return (1..days).map { day ->
            DailyCashflowPoint(
                dayOfMonth = day,
                expense = expenseByDay[day],
                income = incomeByDay[day]
            )
        }
    }

    private fun computeSixMonthTrend(
        anchorMonth: YearMonthKey,
        allItems: List<TransactionWithCategory>
    ): List<MonthlyTrendPoint> {
        val months = mutableListOf<YearMonthKey>()
        var cursor = anchorMonth
        repeat(6) {
            months.add(0, cursor)
            cursor = cursor.previous()
        }
        val groupedByMonth = allItems.groupBy { YearMonthKey.fromMillis(it.transaction.dateMillis) }
        return months.map { m ->
            val list = groupedByMonth[m].orEmpty()
            var exp = 0.0
            var inc = 0.0
            list.forEach { item ->
                if (item.transaction.type == TransactionType.EXPENSE) exp += item.transaction.amount
                else inc += item.transaction.amount
            }
            MonthlyTrendPoint(month = m, expense = exp, income = inc)
        }
    }

    class Factory(
        private val repository: ExpenseRepository,
        private val settingsRepository: SettingsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ExpenseTrackerViewModel(repository, settingsRepository) as T
        }
    }
}
