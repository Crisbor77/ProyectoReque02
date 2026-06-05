package com.example.epark

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.epark.ui.theme.EParkTheme
import com.example.epark.views.LogInScreen
import com.example.epark.views.MainConductorScreen
import com.example.epark.views.RegistroScreen
import com.example.epark.views.SelectMunicipalityScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EParkTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppNavigation(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "login",
        modifier = modifier
    ) {
        composable("login") {
            LogInScreen(navController = navController)
        }
        composable("registro") {
            RegistroScreen(navController = navController)
        }
        // Ruta con parámetro para pasar el usuario
        composable(
            route = "main_conductor/{userId}",
            arguments = listOf(navArgument("userId") { type = NavType.StringType })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId") ?: ""
            MainConductorScreen(navController = navController, userId = userId)
        }
        
        // Nueva ruta para seleccionar municipalidad
        composable("select_municipality") {
            SelectMunicipalityScreen(navController = navController)
        }

        composable("main_admin") {
            androidx.compose.material3.Text("Pantalla de Admin (Próximamente)")
        }
    }
}
