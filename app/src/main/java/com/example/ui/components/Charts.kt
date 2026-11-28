package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.preferences.CurrencyOption
import com.example.ui.theme.LocalLedgerColors
import com.example.ui.viewmodel.CategoryBreakdownItem
import com.example.ui.viewmodel.DailyCashflowPoint
import com.example.ui.viewmodel.MonthlyTrendPoint
import com.example.util.CurrencyFormatter
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun CategoryDonutChart(
    items: List<CategoryBreakdownItem>,
    totalAmount: Double,
    currency: CurrencyOption,
    selectedCategoryId: Long?,
    onSelectCategory: (Long?) -> Unit,
    centerTitle: String,
    modifier: Modifier = Modifier
) {
    val sweepProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 650),
        label = "donut_sweep"
    )

    val selectedItem = items.find { it.categoryId == selectedCategoryId }
    val surfaceColor = MaterialTheme.colorScheme.surface
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh

    val sliceAngles = rememberSliceAngles(items)

    Box(
        modifier = modifier
            .size(220.dp)
            .testTag("category_donut_chart"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .size(210.dp)
                .pointerInput(items, selectedCategoryId) {
                    detectTapGestures { offset ->
                        if (items.isEmpty()) return@detectTapGestures
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val dx = offset.x - cx
                        val dy = offset.y - cy
                        val dist = hypot(dx, dy)
                        val radius = minOf(size.width, size.height) / 2f
                        if (dist < radius * 0.42f || dist > radius) {
                            onSelectCategory(null)
                            return@detectTapGestures
                        }
                        var angle = (atan2(dy.toDouble(), dx.toDouble()) * 180.0 / PI).toFloat() + 90f
                        if (angle < 0f) angle += 360f
                        val hit = sliceAngles.find { angle >= it.start && angle <= it.end }
                        if (hit != null) {
                            onSelectCategory(
                                if (selectedCategoryId == hit.categoryId) null else hit.categoryId
                            )
                        }
                    }
                }
        ) {
            val strokePx = 28.dp.toPx()
            val inset = strokePx / 2f + 4.dp.toPx()
            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
            val topLeft = Offset(inset, inset)

            if (items.isEmpty() || totalAmount <= 0.0) {
                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx)
                )
            } else {
                val gap = if (items.size > 1) 2.5f else 0f
                sliceAngles.forEach { slice ->
                    val isSelected = selectedCategoryId == slice.categoryId
                    val strokeWidth = if (isSelected) strokePx + 6.dp.toPx() else strokePx
                    val sweep = ((slice.end - slice.start) - gap).coerceAtLeast(1f) * sweepProgress
                    drawArc(
                        color = slice.color,
                        startAngle = slice.start - 90f + (gap / 2f),
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                    )
                }
                // Inner crisp ring edge
                drawCircle(
                    color = surfaceColor.copy(alpha = 0.08f),
                    radius = (arcSize.width / 2f) - strokePx / 2f
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 36.dp)
        ) {
            Text(
                text = selectedItem?.name ?: centerTitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = CurrencyFormatter.formatCompact(
                    selectedItem?.totalAmount ?: totalAmount,
                    currency
                ),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFeatureSettings = "tnum"
                ),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            if (selectedItem != null) {
                Text(
                    text = "${(selectedItem.percentage * 100f).roundToInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(selectedItem.colorHex),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

private data class SliceSpan(
    val categoryId: Long,
    val start: Float,
    val end: Float,
    val color: Color
)

@Composable
private fun rememberSliceAngles(items: List<CategoryBreakdownItem>): List<SliceSpan> {
    if (items.isEmpty()) return emptyList()
    var cursor = 0f
    return items.map { item ->
        val sweep = (item.percentage * 360f).coerceAtLeast(0f)
        val span = SliceSpan(
            categoryId = item.categoryId,
            start = cursor,
            end = cursor + sweep,
            color = Color(item.colorHex)
        )
        cursor += sweep
        span
    }
}

@Composable
fun DailyCashflowChart(
    points: List<DailyCashflowPoint>,
    currency: CurrencyOption,
    modifier: Modifier = Modifier
) {
    val ledgerColors = LocalLedgerColors.current
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val maxAmount = points.maxOfOrNull { maxOf(it.expense, it.income) }?.coerceAtLeast(1.0) ?: 1.0

    val animProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 550),
        label = "daily_bars"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Peak: ${CurrencyFormatter.formatCompact(maxAmount, currency)}",
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ChartLegendDot(color = ledgerColors.expense, label = "Expense")
                ChartLegendDot(color = ledgerColors.income, label = "Income")
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
                .testTag("daily_cashflow_chart")
        ) {
            if (points.isEmpty()) return@Canvas
            val chartHeight = size.height - 6.dp.toPx()
            val slotWidth = size.width / points.size.toFloat()
            val barWidth = (slotWidth * 0.34f).coerceIn(2.dp.toPx(), 7.dp.toPx())

            // Subtle horizontal gridlines
            listOf(0.25f, 0.5f, 0.75f, 1f).forEach { ratio ->
                val y = chartHeight * (1f - ratio)
                drawLine(
                    color = gridColor.copy(alpha = 0.6f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            // Baseline
            drawLine(
                color = gridColor,
                start = Offset(0f, chartHeight),
                end = Offset(size.width, chartHeight),
                strokeWidth = 1.dp.toPx()
            )

            points.forEachIndexed { index, pt ->
                val centerX = index * slotWidth + slotWidth / 2f
                if (pt.income > 0.0) {
                    val h = ((pt.income / maxAmount).toFloat() * chartHeight * animProgress)
                        .coerceAtLeast(3.dp.toPx())
                    drawRoundRect(
                        color = ledgerColors.income,
                        topLeft = Offset(centerX - barWidth - 1.dp.toPx(), chartHeight - h),
                        size = Size(barWidth, h),
                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                    )
                }
                if (pt.expense > 0.0) {
                    val h = ((pt.expense / maxAmount).toFloat() * chartHeight * animProgress)
                        .coerceAtLeast(3.dp.toPx())
                    drawRoundRect(
                        color = ledgerColors.expense,
                        topLeft = Offset(centerX + 1.dp.toPx(), chartHeight - h),
                        size = Size(barWidth, h),
                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val lastDay = points.lastOrNull()?.dayOfMonth ?: 30
            listOf(1, 8, 15, 22, lastDay).distinct().forEach { day ->
                Text(
                    text = "$day",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun MonthlyTrendChart(
    points: List<MonthlyTrendPoint>,
    currency: CurrencyOption,
    modifier: Modifier = Modifier
) {
    val ledgerColors = LocalLedgerColors.current
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val maxAmount = points.maxOfOrNull { maxOf(it.expense, it.income) }?.coerceAtLeast(1.0) ?: 1.0

    val animProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 600),
        label = "monthly_trend_bars"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Scale up to ${CurrencyFormatter.formatCompact(maxAmount, currency)}",
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ChartLegendDot(color = ledgerColors.income, label = "Income")
                ChartLegendDot(color = ledgerColors.expense, label = "Expense")
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .testTag("monthly_trend_chart")
        ) {
            if (points.isEmpty()) return@Canvas
            val chartHeight = size.height - 4.dp.toPx()
            val slotWidth = size.width / points.size.toFloat()
            val barWidth = (slotWidth * 0.28f).coerceIn(6.dp.toPx(), 16.dp.toPx())

            listOf(0.33f, 0.66f, 1f).forEach { ratio ->
                val y = chartHeight * (1f - ratio)
                drawLine(
                    color = gridColor.copy(alpha = 0.6f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            drawLine(
                color = gridColor,
                start = Offset(0f, chartHeight),
                end = Offset(size.width, chartHeight),
                strokeWidth = 1.dp.toPx()
            )

            points.forEachIndexed { idx, pt ->
                val centerX = idx * slotWidth + slotWidth / 2f
                val gap = 3.dp.toPx()

                if (pt.income > 0.0) {
                    val h = ((pt.income / maxAmount).toFloat() * chartHeight * animProgress)
                        .coerceAtLeast(4.dp.toPx())
                    drawRoundRect(
                        color = ledgerColors.income,
                        topLeft = Offset(centerX - barWidth - gap / 2f, chartHeight - h),
                        size = Size(barWidth, h),
                        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                    )
                }

                if (pt.expense > 0.0) {
                    val h = ((pt.expense / maxAmount).toFloat() * chartHeight * animProgress)
                        .coerceAtLeast(4.dp.toPx())
                    drawRoundRect(
                        color = ledgerColors.expense,
                        topLeft = Offset(centerX + gap / 2f, chartHeight - h),
                        size = Size(barWidth, h),
                        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            points.forEach { pt ->
                Text(
                    text = pt.month.formatShortMonth(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ChartLegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Canvas(modifier = Modifier.size(8.dp)) {
            drawCircle(color = color)
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
