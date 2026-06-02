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
import com.example.epark.views.RegistroScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EParkTheme {
                // El Scaffold permite que el contenido se ajuste correctamente a los bordes de la pantalla
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // Llamamos a la función que gestiona la navegación
                    AppNavigation(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    // 1. Creamos el controlador de navegación (NavController)
    val navController = rememberNavController()

    // 2. Definimos el NavHost, indicando que "login" es el destino inicial
    NavHost(
        navController = navController,
        startDestination = "login",
        modifier = modifier
    ) {
        // 3. Declaramos la ruta para la pantalla de Login
        composable("login") {
            LogInScreen(navController = navController)
        }

        // 4. Declaramos la ruta para la pantalla de Registro
        composable("registro") {
            RegistroScreen(navController = navController)
        }
    }
}
