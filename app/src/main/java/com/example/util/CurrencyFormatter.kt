package com.example.util

import com.example.data.preferences.CurrencyOption
import com.example.data.preferences.SupportedCurrencies
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

object CurrencyFormatter {
    fun format(
        amount: Double,
        currency: CurrencyOption = SupportedCurrencies.BDT,
        showSign: Boolean = false,
        isExpense: Boolean = false
    ): String {
        val absValue = abs(amount)
        val roundedTwoDecimals = (absValue * 100.0).roundToLong() / 100.0
        val whole = roundedTwoDecimals.toLong()
        val fractional = ((roundedTwoDecimals - whole) * 100.0).roundToLong().toInt()

        val integerFormatted = if (currency.useSouthAsianGrouping) {
            formatSouthAsianInteger(whole)
        } else {
            val symbols = DecimalFormatSymbols(Locale.US)
            DecimalFormat("#,##0", symbols).format(whole)
        }

        val numberPart = if (fractional > 0) {
            "$integerFormatted.${fractional.toString().padStart(2, '0')}"
        } else {
            integerFormatted
        }

        val sign = when {
            amount < 0 || (showSign && isExpense) -> "-"
            showSign && !isExpense && absValue > 0.0 -> "+"
            else -> ""
        }

        return "$sign${currency.symbol}$numberPart"
    }

    fun formatCompact(
        amount: Double,
        currency: CurrencyOption = SupportedCurrencies.BDT
    ): String {
        val absVal = abs(amount)
        val prefix = if (amount < 0) "-${currency.symbol}" else currency.symbol
        return when {
            currency.useSouthAsianGrouping && absVal >= 10_000_000 ->
                "${prefix}${stripTrailingZero(absVal / 10_000_000.0)}Cr"
            currency.useSouthAsianGrouping && absVal >= 100_000 ->
                "${prefix}${stripTrailingZero(absVal / 100_000.0)}L"
            absVal >= 1_000_000 && !currency.useSouthAsianGrouping ->
                "${prefix}${stripTrailingZero(absVal / 1_000_000.0)}M"
            absVal >= 1_000 ->
                "${prefix}${stripTrailingZero(absVal / 1_000.0)}k"
            else -> "${prefix}${absVal.roundToLong()}"
        }
    }

    private fun stripTrailingZero(value: Double): String {
        val tenths = (value * 10.0).roundToLong()
        val whole = tenths / 10
        val rem = tenths % 10
        return if (rem == 0L) "$whole" else "$whole.$rem"
    }

    private fun formatSouthAsianInteger(number: Long): String {
        val digits = number.toString()
        if (digits.length <= 3) return digits
        val lastThree = digits.takeLast(3)
        val remaining = digits.dropLast(3)
        val groupedRemaining = remaining.reversed().chunked(2).joinToString(",").reversed()
        return "$groupedRemaining,$lastThree"
    }
}
