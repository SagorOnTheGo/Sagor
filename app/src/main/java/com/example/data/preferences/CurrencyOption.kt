package com.example.data.preferences

data class CurrencyOption(
    val code: String,
    val symbol: String,
    val displayName: String,
    val useSouthAsianGrouping: Boolean
)

object SupportedCurrencies {
    val BDT = CurrencyOption(
        code = "BDT",
        symbol = "৳",
        displayName = "Bangladeshi Taka",
        useSouthAsianGrouping = true
    )

    val all: List<CurrencyOption> = listOf(
        BDT,
        CurrencyOption("USD", "$", "US Dollar", useSouthAsianGrouping = false),
        CurrencyOption("EUR", "€", "Euro", useSouthAsianGrouping = false),
        CurrencyOption("GBP", "£", "British Pound", useSouthAsianGrouping = false),
        CurrencyOption("INR", "₹", "Indian Rupee", useSouthAsianGrouping = true)
    )

    fun fromCode(code: String?): CurrencyOption =
        all.find { it.code.equals(code, ignoreCase = true) } ?: BDT
}
