package com.example.myweather

import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun MainScreen(viewModel: WeatherViewModel) {
    val navController = rememberNavController()
    val context = LocalContext.current

    val hasPermission = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    val startDestination = if (hasPermission) "location" else "permission"

    NavHost(navController = navController, startDestination = startDestination) {
        composable("permission") {
            PermissionScreen {
                // Once granted, navigate to location screen
                navController.navigate("location") {
                    popUpTo("permission") { inclusive = true }
                }
            }
        }
        composable("location") {
            LocationScreen(
                navController = navController, context = context,
                viewModel = viewModel
            )
        }
        composable("city") {
            CityWeather(viewModel)
        }
    }
}
