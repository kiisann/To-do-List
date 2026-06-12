package com.example.to_dolist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.to_dolist.navigation.AppNavigation
import com.example.to_dolist.ui.theme.ToDoListTheme

/**
 * MainActivity — titik masuk utama aplikasi.
 * Hanya bertanggung jawab untuk mengatur tema dan memuat AppNavigation.
 * Seluruh logika UI dan navigasi dikelola oleh layer di bawahnya.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ToDoListTheme {
                AppNavigation()
            }
        }
    }
}