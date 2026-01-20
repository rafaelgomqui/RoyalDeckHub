package com.royaldeckhub.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector
import com.royaldeckhub.app.R

sealed class Screen(val route: String, val titleResId: Int, val icon: ImageVector? = null) {
    object Home : Screen("home", R.string.home, Icons.Default.Home)
    
    object Detail : Screen("detail/{elementName}", R.string.card_details) {
        fun createRoute(elementName: String) = "detail/$elementName"
    }
    
    object Favorites : Screen("favorites", R.string.favorites, Icons.Default.Favorite)
    
    object FavDetail : Screen("fav_detail/{elementName}", R.string.fav_details) {
        fun createRoute(elementName: String) = "fav_detail/$elementName"
    }
    
    object Profile : Screen("profile", R.string.profile, Icons.Default.Person)
    
    object About : Screen("about", R.string.about, Icons.Default.Info)
}
