package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionType
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MonthSelectorBar
import com.example.ui.components.TransactionRow
import com.example.ui.viewmodel.ExpenseTrackerUiState
import com.example.util.CurrencyFormatter

@Composable
fun TransactionsScreen(
    uiState: ExpenseTrackerUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onResetToCurrentMonth: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onTypeFilterChange: (TransactionType?) -> Unit,
    onCategoryFilterChange: (Long?) -> Unit,
    onAddTransactionClick: () -> Unit,
    onEditTransactionClick: (TransactionEntity) -> Unit,
    onDeleteTransactionClick: (TransactionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val filter = uiState.historyFilter
    val currency = uiState.settings.currency
    val filterCategories = remember(uiState.categories, filter.typeFilter) {
        when (filter.typeFilter) {
            null -> uiState.categories
            else -> uiState.categories.filter { it.type == filter.typeFilter }
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .testTag("transactions_list"),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Transaction History",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            item {
                MonthSelectorBar(
                    selectedMonth = uiState.selectedMonth,
                    onPreviousMonth = onPreviousMonth,
                    onNextMonth = onNextMonth,
                    onResetToCurrentMonth = onResetToCurrentMonth
                )
            }

            item {
                OutlinedTextField(
                    value = filter.query,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Search note, category, or bKash/Cash") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search"
                        )
                    },
                    trailingIcon = {
                        if (filter.query.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchQueryChange("") },
                                modifier = Modifier.testTag("clear_search_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("history_search_input")
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = filter.typeFilter == null,
                            onClick = { onTypeFilterChange(null) },
                            label = { Text("All") },
                            modifier = Modifier.testTag("filter_type_all")
                        )
                        FilterChip(
                            selected = filter.typeFilter == TransactionType.EXPENSE,
                            onClick = { onTypeFilterChange(TransactionType.EXPENSE) },
                            label = { Text("Expense") },
                            modifier = Modifier.testTag("filter_type_expense")
                        )
                        FilterChip(
                            selected = filter.typeFilter == TransactionType.INCOME,
                            onClick = { onTypeFilterChange(TransactionType.INCOME) },
                            label = { Text("Income") },
                            modifier = Modifier.testTag("filter_type_income")
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = filter.categoryIdFilter == null,
                            onClick = { onCategoryFilterChange(null) },
                            label = { Text("All Categories") }
                        )
                        filterCategories.forEach { cat ->
                            FilterChip(
                                selected = filter.categoryIdFilter == cat.id,
                                onClick = {
                                    onCategoryFilterChange(
                                        if (filter.categoryIdFilter == cat.id) null else cat.id
                                    )
                                },
                                label = { Text(cat.name) }
                            )
                        }
                    }
                }
            }

            if (uiState.filteredHistoryGroups.isEmpty()) {
                item {
                    val hasActiveFilters = filter.query.isNotBlank() ||
                        filter.typeFilter != null ||
                        filter.categoryIdFilter != null
                    EmptyStateCard(
                        title = if (hasActiveFilters) "No matching entries" else "No entries this month",
                        subtitle = if (hasActiveFilters) {
                            "Try clearing your search or category filter."
                        } else {
                            "Tap + to add your daily income or expense in Taka."
                        },
                        actionLabel = if (hasActiveFilters) null else "Add Transaction",
                        onActionClick = if (hasActiveFilters) null else onAddTransactionClick
                    )
                }
            } else {
                uiState.filteredHistoryGroups.forEach { group ->
                    item(key = "hist_header_${group.dayStartMillis}") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = group.dayLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = CurrencyFormatter.format(
                                    amount = group.netAmount,
                                    currency = currency,
                                    showSign = true,
                                    isExpense = group.netAmount < 0
                                ),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFeatureSettings = "tnum"
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    items(
                        items = group.items,
                        key = { "hist_${it.transaction.id}" }
                    ) { txItem ->
                        TransactionRow(
                            item = txItem,
                            currency = currency,
                            onClick = { onEditTransactionClick(txItem.transaction) },
                            onDeleteClick = { onDeleteTransactionClick(txItem.transaction) }
                        )
                    }
                }
            }
        }
    }
}
