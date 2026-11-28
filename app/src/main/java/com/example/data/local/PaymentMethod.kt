package com.example.data.local

enum class PaymentMethod(val label: String) {
    CASH("Cash"),
    BKASH("bKash"),
    NAGAD("Nagad"),
    CARD("Card"),
    BANK("Bank");

    companion object {
        fun fromLabel(value: String): PaymentMethod =
            entries.find { it.name.equals(value, ignoreCase = true) || it.label.equals(value, ignoreCase = true) }
                ?: CASH
    }
}
