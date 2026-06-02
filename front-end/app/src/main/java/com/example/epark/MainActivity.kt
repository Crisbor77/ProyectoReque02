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
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.epark.ui.theme.EParkTheme
import com.example.epark.views.LogInScreen
import com.example.epark.views.MainConductorScreen
import com.example.epark.views.RegistroScreen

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
        composable("main_conductor") {
            MainConductorScreen(navController = navController)
        }
        // La pantalla de admin se agregará próximamente
        composable("main_admin") {
            // Placeholder simple por ahora
            androidx.compose.material3.Text("Pantalla de Admin (Próximamente)")
        }
    }
}
