package com.example.data.local

object DefaultCategories {
    val initialCategories: List<CategoryEntity> = listOf(
        // Expense categories
        CategoryEntity(
            name = "Food & Dining",
            type = TransactionType.EXPENSE,
            iconKey = "restaurant",
            colorHex = 0xFFE66A2C,
            isDefault = true,
            sortOrder = 1
        ),
        CategoryEntity(
            name = "Groceries",
            type = TransactionType.EXPENSE,
            iconKey = "shopping_basket",
            colorHex = 0xFF16A34A,
            isDefault = true,
            sortOrder = 2
        ),
        CategoryEntity(
            name = "Transport",
            type = TransactionType.EXPENSE,
            iconKey = "directions_bus",
            colorHex = 0xFF0284C7,
            isDefault = true,
            sortOrder = 3
        ),
        CategoryEntity(
            name = "Rent & Bills",
            type = TransactionType.EXPENSE,
            iconKey = "home",
            colorHex = 0xFF7C3AED,
            isDefault = true,
            sortOrder = 4
        ),
        CategoryEntity(
            name = "Mobile & Net",
            type = TransactionType.EXPENSE,
            iconKey = "wifi",
            colorHex = 0xFF0D9488,
            isDefault = true,
            sortOrder = 5
        ),
        CategoryEntity(
            name = "Shopping",
            type = TransactionType.EXPENSE,
            iconKey = "shopping_bag",
            colorHex = 0xFFDB2777,
            isDefault = true,
            sortOrder = 6
        ),
        CategoryEntity(
            name = "Health",
            type = TransactionType.EXPENSE,
            iconKey = "medical",
            colorHex = 0xFFDC2626,
            isDefault = true,
            sortOrder = 7
        ),
        CategoryEntity(
            name = "Education",
            type = TransactionType.EXPENSE,
            iconKey = "school",
            colorHex = 0xFF2563EB,
            isDefault = true,
            sortOrder = 8
        ),
        CategoryEntity(
            name = "Entertainment",
            type = TransactionType.EXPENSE,
            iconKey = "movie",
            colorHex = 0xFFD97706,
            isDefault = true,
            sortOrder = 9
        ),
        CategoryEntity(
            name = "Family & Gifts",
            type = TransactionType.EXPENSE,
            iconKey = "favorite",
            colorHex = 0xFFE11D48,
            isDefault = true,
            sortOrder = 10
        ),
        CategoryEntity(
            name = "Other Expense",
            type = TransactionType.EXPENSE,
            iconKey = "category",
            colorHex = 0xFF64748B,
            isDefault = true,
            sortOrder = 11
        ),

        // Income categories
        CategoryEntity(
            name = "Salary",
            type = TransactionType.INCOME,
            iconKey = "work",
            colorHex = 0xFF059669,
            isDefault = true,
            sortOrder = 1
        ),
        CategoryEntity(
            name = "Freelance",
            type = TransactionType.INCOME,
            iconKey = "laptop",
            colorHex = 0xFF0284C7,
            isDefault = true,
            sortOrder = 2
        ),
        CategoryEntity(
            name = "Business",
            type = TransactionType.INCOME,
            iconKey = "store",
            colorHex = 0xFF7C3AED,
            isDefault = true,
            sortOrder = 3
        ),
        CategoryEntity(
            name = "Allowance",
            type = TransactionType.INCOME,
            iconKey = "wallet",
            colorHex = 0xFFD97706,
            isDefault = true,
            sortOrder = 4
        ),
        CategoryEntity(
            name = "Bonus & Gift",
            type = TransactionType.INCOME,
            iconKey = "card_giftcard",
            colorHex = 0xFFDB2777,
            isDefault = true,
            sortOrder = 5
        ),
        CategoryEntity(
            name = "Other Income",
            type = TransactionType.INCOME,
            iconKey = "trending_up",
            colorHex = 0xFF0D9488,
            isDefault = true,
            sortOrder = 6
        )
    )
}
