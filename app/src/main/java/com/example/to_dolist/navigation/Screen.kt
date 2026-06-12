package com.example.to_dolist.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home_screen")
    object AddTask : Screen("add_screen")
}
