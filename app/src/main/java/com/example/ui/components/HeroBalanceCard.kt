package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.preferences.CurrencyOption
import com.example.ui.theme.LocalLedgerColors
import com.example.util.CurrencyFormatter

@Composable
fun HeroBalanceCard(
    netBalance: Double,
    totalIncome: Double,
    totalExpense: Double,
    monthlyBudget: Double?,
    currency: CurrencyOption,
    onEditBudgetClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ledgerColors = LocalLedgerColors.current
    val gradient = Brush.linearGradient(
        colors = listOf(ledgerColors.heroStart, ledgerColors.heroEnd)
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("hero_balance_card"),
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 6.dp
    ) {
        Box(
            modifier = Modifier
                .background(gradient)
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.label_net_balance),
                            style = MaterialTheme.typography.labelLarge,
                            color = ledgerColors.onHero.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = CurrencyFormatter.format(netBalance, currency),
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            color = ledgerColors.onHero,
                            modifier = Modifier.testTag("net_balance_text")
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "${currency.code} ${currency.symbol}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = ledgerColors.onHero,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HeroSummaryPill(
                        label = stringResource(R.string.label_income),
                        amount = CurrencyFormatter.format(totalIncome, currency),
                        icon = Icons.Rounded.ArrowDownward,
                        iconTint = Color(0xFF6EE7B7),
                        textColor = ledgerColors.onHero,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("monthly_income_pill")
                    )

                    HeroSummaryPill(
                        label = stringResource(R.string.label_expense),
                        amount = CurrencyFormatter.format(totalExpense, currency),
                        icon = Icons.Rounded.ArrowUpward,
                        iconTint = Color(0xFFFCA5A5),
                        textColor = ledgerColors.onHero,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("monthly_expense_pill")
                    )
                }

                // Monthly Budget Strip
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Black.copy(alpha = 0.16f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onEditBudgetClick)
                        .testTag("budget_strip_button")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = null,
                                    tint = ledgerColors.onHero.copy(alpha = 0.85f),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = stringResource(R.string.label_monthly_budget),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ledgerColors.onHero.copy(alpha = 0.85f)
                                )
                            }

                            Text(
                                text = if (monthlyBudget != null) {
                                    "${CurrencyFormatter.format(totalExpense, currency)} / ${CurrencyFormatter.format(monthlyBudget, currency)}"
                                } else {
                                    "Tap to set limit"
                                },
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFeatureSettings = "tnum"
                                ),
                                fontWeight = FontWeight.SemiBold,
                                color = ledgerColors.onHero
                            )
                        }

                        if (monthlyBudget != null && monthlyBudget > 0.0) {
                            val rawRatio = (totalExpense / monthlyBudget).toFloat().coerceIn(0f, 1f)
                            val animatedProgress by animateFloatAsState(
                                targetValue = rawRatio,
                                animationSpec = tween(durationMillis = 500),
                                label = "budget_progress"
                            )
                            val isOverBudget = totalExpense > monthlyBudget
                            val barColor = when {
                                isOverBudget -> Color(0xFFFCA5A5)
                                rawRatio > 0.8f -> Color(0xFFFCD34D)
                                else -> Color(0xFF6EE7B7)
                            }
                            LinearProgressIndicator(
                                progress = { animatedProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = barColor,
                                trackColor = Color.White.copy(alpha = 0.18f),
                                strokeCap = StrokeCap.Round
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroSummaryPill(
    label: String,
    amount: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.12f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = textColor.copy(alpha = 0.78f)
                )
                Text(
                    text = amount,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    fontWeight = FontWeight.Bold,
                    color = textColor,
                    maxLines = 1
                )
            }
        }
    }
}
