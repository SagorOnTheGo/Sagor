package com.example

import com.example.data.preferences.SupportedCurrencies
import com.example.util.CurrencyFormatter
import org.junit.Assert.assertEquals
import org.junit.Test

class CurrencyFormatterTest {

    @Test
    fun `format BDT uses Taka symbol and South Asian grouping`() {
        assertEquals("৳500", CurrencyFormatter.format(500.0, SupportedCurrencies.BDT))
        assertEquals("৳1,250", CurrencyFormatter.format(1250.0, SupportedCurrencies.BDT))
        assertEquals("৳1,25,000", CurrencyFormatter.format(125000.0, SupportedCurrencies.BDT))
        assertEquals("৳1,250.50", CurrencyFormatter.format(1250.5, SupportedCurrencies.BDT))
    }

    @Test
    fun `format BDT supports income and expense signs`() {
        assertEquals(
            "-৳450",
            CurrencyFormatter.format(450.0, SupportedCurrencies.BDT, showSign = true, isExpense = true)
        )
        assertEquals(
            "+৳15,000",
            CurrencyFormatter.format(15000.0, SupportedCurrencies.BDT, showSign = true, isExpense = false)
        )
    }

    @Test
    fun `formatCompact formats thousands and lakhs for BDT`() {
        assertEquals("৳1.5k", CurrencyFormatter.formatCompact(1500.0, SupportedCurrencies.BDT))
        assertEquals("৳2.5L", CurrencyFormatter.formatCompact(250000.0, SupportedCurrencies.BDT))
    }
}
