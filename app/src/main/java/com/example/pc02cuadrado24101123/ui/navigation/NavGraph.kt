package com.example.pc02cuadrado24101123.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.pc02cuadrado24101123.repository.ConversionRepository
import com.example.pc02cuadrado24101123.ui.screens.ConverterScreen
import com.example.pc02cuadrado24101123.ui.screens.LoginScreen
import com.google.firebase.auth.FirebaseAuth

import com.example.pc02cuadrado24101123.ui.screens.HistoryScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val repository = ConversionRepository()
    val auth = FirebaseAuth.getInstance()
    
    // Si ya está logueado, empezamos en el conversor
    val startDestination = if (auth.currentUser != null) "converter" else "login"

    NavHost(navController = navController, startDestination = startDestination) {
        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("converter") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }
        composable("converter") {
            ConverterScreen(
                repository = repository,
                onLogout = {
                    repository.logout()
                    navController.navigate("login") {
                        popUpTo("converter") { inclusive = true }
                    }
                },
                onNavigateToHistory = {
                    navController.navigate("history")
                }
            )
        }
        composable("history") {
            HistoryScreen(
                repository = repository,
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
