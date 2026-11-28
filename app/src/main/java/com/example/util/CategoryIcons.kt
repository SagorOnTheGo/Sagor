package com.example.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.vector.ImageVector

object CategoryIcons {
    data class IconChoice(val key: String, val label: String, val icon: ImageVector)

    val allChoices: List<IconChoice> = listOf(
        IconChoice("restaurant", "Dining", Icons.Rounded.Restaurant),
        IconChoice("shopping_basket", "Groceries", Icons.Rounded.ShoppingBasket),
        IconChoice("directions_bus", "Transport", Icons.Rounded.DirectionsBus),
        IconChoice("home", "Home", Icons.Rounded.Home),
        IconChoice("wifi", "Internet", Icons.Rounded.Wifi),
        IconChoice("shopping_bag", "Shopping", Icons.Rounded.ShoppingBag),
        IconChoice("medical", "Health", Icons.Rounded.LocalHospital),
        IconChoice("school", "Education", Icons.Rounded.School),
        IconChoice("movie", "Fun", Icons.Rounded.Movie),
        IconChoice("cafe", "Coffee", Icons.Rounded.LocalCafe),
        IconChoice("favorite", "Family", Icons.Rounded.Favorite),
        IconChoice("work", "Salary", Icons.Rounded.Work),
        IconChoice("laptop", "Freelance", Icons.Rounded.LaptopMac),
        IconChoice("store", "Business", Icons.Rounded.Storefront),
        IconChoice("wallet", "Wallet", Icons.Rounded.AccountBalanceWallet),
        IconChoice("card_giftcard", "Gift", Icons.Rounded.CardGiftcard),
        IconChoice("trending_up", "Profit", Icons.Rounded.TrendingUp),
        IconChoice("category", "Other", Icons.Rounded.Category)
    )

    val swatchColors: List<Long> = listOf(
        0xFF0D6E52,
        0xFFE66A2C,
        0xFF0284C7,
        0xFF7C3AED,
        0xFFDB2777,
        0xFFDC2626,
        0xFFD97706,
        0xFF16A34A,
        0xFF0D9488,
        0xFF2563EB,
        0xFF64748B
    )

    fun resolve(key: String?): ImageVector =
        allChoices.find { it.key == key }?.icon ?: Icons.Rounded.Category
}
