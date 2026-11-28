package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.TransactionType
import com.example.ui.components.CategoryDonutChart
import com.example.ui.components.DailyCashflowChart
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MonthSelectorBar
import com.example.ui.components.MonthlyTrendChart
import com.example.ui.viewmodel.ExpenseTrackerUiState
import com.example.util.CategoryIcons
import com.example.util.CurrencyFormatter
import kotlin.math.roundToInt

@Composable
fun AnalyticsScreen(
    uiState: ExpenseTrackerUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onResetToCurrentMonth: () -> Unit,
    onAddTransactionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var selectedCategoryId by remember(activeType, uiState.selectedMonth) {
        mutableStateOf<Long?>(null)
    }

    val currency = uiState.settings.currency
    val breakdown = if (activeType == TransactionType.EXPENSE) {
        uiState.expenseBreakdown
    } else {
        uiState.incomeBreakdown
    }
    val totalForType = if (activeType == TransactionType.EXPENSE) {
        uiState.totalExpense
    } else {
        uiState.totalIncome
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .testTag("analytics_list"),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Monthly Analytics",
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
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    TransactionType.entries.forEachIndexed { idx, type ->
                        SegmentedButton(
                            selected = activeType == type,
                            onClick = { activeType = type },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = idx,
                                count = TransactionType.entries.size
                            ),
                            modifier = Modifier.testTag("analytics_type_${type.name.lowercase()}")
                        ) {
                            Text(if (type == TransactionType.EXPENSE) "Expenses" else "Income")
                        }
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (activeType == TransactionType.EXPENSE) {
                                    "Spending by Category"
                                } else {
                                    "Income by Source"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = CurrencyFormatter.format(totalForType, currency),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFeatureSettings = "tnum"
                                ),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        if (breakdown.isEmpty()) {
                            EmptyStateCard(
                                title = if (activeType == TransactionType.EXPENSE) {
                                    "No expenses in ${uiState.selectedMonth.formatShortMonth()}"
                                } else {
                                    "No income in ${uiState.selectedMonth.formatShortMonth()}"
                                },
                                subtitle = "Add transactions to visualize your category breakdown.",
                                actionLabel = "Add Transaction",
                                onActionClick = onAddTransactionClick
                            )
                        } else {
                            CategoryDonutChart(
                                items = breakdown,
                                totalAmount = totalForType,
                                currency = currency,
                                selectedCategoryId = selectedCategoryId,
                                onSelectCategory = { selectedCategoryId = it },
                                centerTitle = if (activeType == TransactionType.EXPENSE) "Total Spent" else "Total Earned"
                            )

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                breakdown.forEach { cat ->
                                    val catColor = Color(cat.colorHex)
                                    val isSelected = selectedCategoryId == cat.categoryId
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isSelected) catColor.copy(alpha = 0.10f)
                                        else MaterialTheme.colorScheme.surfaceContainerLow,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable {
                                                selectedCategoryId =
                                                    if (isSelected) null else cat.categoryId
                                            }
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(32.dp)
                                                            .clip(CircleShape)
                                                            .background(catColor.copy(alpha = 0.16f)),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = CategoryIcons.resolve(cat.iconKey),
                                                            contentDescription = null,
                                                            tint = catColor,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                    Column {
                                                        Text(
                                                            text = cat.name,
                                                            style = MaterialTheme.typography.titleSmall,
                                                            color = MaterialTheme.colorScheme.onSurface
                                                        )
                                                        Text(
                                                            text = "${cat.transactionCount} ${if (cat.transactionCount == 1) "entry" else "entries"}",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }

                                                Column(horizontalAlignment = Alignment.End) {
                                                    Text(
                                                        text = CurrencyFormatter.format(cat.totalAmount, currency),
                                                        style = MaterialTheme.typography.titleSmall.copy(
                                                            fontFeatureSettings = "tnum"
                                                        ),
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = "${(cat.percentage * 100f).roundToInt()}%",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = catColor,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                }
                                            }

                                            LinearProgressIndicator(
                                                progress = { cat.percentage },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(5.dp)
                                                    .clip(RoundedCornerShape(50)),
                                                color = catColor,
                                                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                strokeCap = StrokeCap.Round
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Daily Cashflow (${uiState.selectedMonth.formatShortMonth()})",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        DailyCashflowChart(
                            points = uiState.dailyCashflow,
                            currency = currency
                        )
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "6-Month Trend",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        MonthlyTrendChart(
                            points = uiState.sixMonthTrend,
                            currency = currency
                        )
                    }
                }
            }
        }
    }
}
