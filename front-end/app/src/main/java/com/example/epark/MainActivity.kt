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
import com.example.epark.utils.NotificationHelper
import com.example.epark.views.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Crear el canal de notificaciones de vencimiento de parqueo
        NotificationHelper.createChannel(this)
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
            arguments = listOf(navArgument("userId") { type = NavType.IntType })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getInt("userId") ?: -1
            MainConductorScreen(navController = navController, userId = userId)
        }
        
        // Nueva ruta para seleccionar municipalidad
        composable(
            route = "select_municipality/{userId}",
            arguments = listOf(navArgument("userId") { type = NavType.IntType })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getInt("userId") ?: -1
            SelectMunicipalityScreen(navController = navController, userId = userId)
        }

        // Nueva ruta para seleccionar zona
        composable(
            route = "select_zone/{userId}/{municipalityId}",
            arguments = listOf(
                navArgument("userId") { type = NavType.IntType },
                navArgument("municipalityId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getInt("userId") ?: -1
            val municipalityId = backStackEntry.arguments?.getInt("municipalityId") ?: -1
            SelectZoneScreen(
                navController = navController, 
                userId = userId, 
                municipalityId = municipalityId
            )
        }

        // Nueva ruta para iniciar parqueo
        composable(
            route = "parking/{userId}/{municipalityId}/{zoneId}",
            arguments = listOf(
                navArgument("userId") { type = NavType.IntType },
                navArgument("municipalityId") { type = NavType.IntType },
                navArgument("zoneId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getInt("userId") ?: -1
            val municipalityId = backStackEntry.arguments?.getInt("municipalityId") ?: -1
            val zoneId = backStackEntry.arguments?.getInt("zoneId") ?: -1
            ParkingScreen(
                navController = navController,
                userId = userId,
                municipalityId = municipalityId,
                zoneId = zoneId
            )
        }

        // Nueva ruta para ver sesión activa
        composable(
            route = "active_session/{userId}",
            arguments = listOf(navArgument("userId") { type = NavType.IntType })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getInt("userId") ?: -1
            ActiveSessionScreen(navController = navController, userId = userId)
        }

        // Nueva ruta para realizar pago (Genérica para sesiones y multas)
        composable(
            route = "payment/{userId}/{amount}/{description}/{referenceType}/{referenceId}",
            arguments = listOf(
                navArgument("userId") { type = NavType.IntType },
                navArgument("amount") { type = NavType.StringType },
                navArgument("description") { type = NavType.StringType },
                navArgument("referenceType") { type = NavType.StringType },
                navArgument("referenceId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getInt("userId") ?: -1
            val amount = backStackEntry.arguments?.getString("amount") ?: "0"
            val description = backStackEntry.arguments?.getString("description") ?: ""
            val referenceType = backStackEntry.arguments?.getString("referenceType") ?: "Sesion"
            val referenceId = backStackEntry.arguments?.getInt("referenceId") ?: 0
            PaymentScreen(
                navController = navController,
                userId = userId,
                amount = amount,
                description = description,
                referenceType = referenceType,
                referenceId = referenceId
            )
        }

        // Nueva ruta para ver multas
        composable(
            route = "fines/{userId}",
            arguments = listOf(navArgument("userId") { type = NavType.IntType })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getInt("userId") ?: -1
            FinesScreen(navController = navController, userId = userId)
        }

        // Nueva ruta para ver historial
        composable(
            route = "history/{userId}",
            arguments = listOf(navArgument("userId") { type = NavType.IntType })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getInt("userId") ?: -1
            HistoryScreen(navController = navController, userId = userId)
        }

        // Nueva ruta para ver perfil
        composable(
            route = "profile/{userId}",
            arguments = listOf(navArgument("userId") { type = NavType.IntType })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getInt("userId") ?: -1
            ProfileScreen(navController = navController, userId = userId)
        }

        // Ruta para agregar vehículo
        composable(
            route = "add_vehicle/{userId}",
            arguments = listOf(navArgument("userId") { type = NavType.IntType })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getInt("userId") ?: -1
            AddVehicleScreen(navController = navController, userId = userId)
        }

        // Ruta para agregar método de pago
        composable(
            route = "add_payment_method/{userId}",
            arguments = listOf(navArgument("userId") { type = NavType.IntType })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getInt("userId") ?: -1
            AddPaymentMethodScreen(navController = navController, userId = userId)
        }

        // Panel administrativo
        composable(
            route = "main_admin/{userId}",
            arguments = listOf(navArgument("userId") { type = NavType.IntType })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getInt("userId") ?: -1
            MainAdminScreen(navController = navController, userId = userId)
        }

        // Gestión de zonas (Admin)
        composable(
            route = "zonas_admin/{userId}/{municipalityId}",
            arguments = listOf(
                navArgument("userId") { type = NavType.IntType },
                navArgument("municipalityId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getInt("userId") ?: -1
            val municipalityId = backStackEntry.arguments?.getInt("municipalityId") ?: -1
            ZonasParqueoAdminScreen(navController = navController, userId = userId, municipalityId = municipalityId)
        }

        // Agregar zona (Admin)
        composable(
            route = "add_zone_admin/{userId}/{municipalityId}",
            arguments = listOf(
                navArgument("userId") { type = NavType.IntType },
                navArgument("municipalityId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getInt("userId") ?: -1
            val municipalityId = backStackEntry.arguments?.getInt("municipalityId") ?: -1
            AddZoneScreen(navController = navController, userId = userId, municipalityId = municipalityId)
        }

        // Editar zona (Admin)
        composable(
            route = "edit_zone_admin/{userId}/{zoneId}",
            arguments = listOf(
                navArgument("userId") { type = NavType.IntType },
                navArgument("zoneId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getInt("userId") ?: -1
            val zoneId = backStackEntry.arguments?.getInt("zoneId") ?: -1
            EditZoneScreen(navController = navController, userId = userId, zoneId = zoneId)
        }

        // Gestión de Tarifas (Admin)
        composable(
            route = "gestion_tarifas/{userId}/{municipalityId}",
            arguments = listOf(
                navArgument("userId") { type = NavType.IntType },
                navArgument("municipalityId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getInt("userId") ?: -1
            val municipalityId = backStackEntry.arguments?.getInt("municipalityId") ?: -1
            GestionTarifasAdminScreen(navController = navController, userId = userId, municipalityId = municipalityId)
        }

        // Reportes (Admin)
        composable(
            route = "reportes_admin/{userId}/{municipalityId}",
            arguments = listOf(
                navArgument("userId") { type = NavType.IntType },
                navArgument("municipalityId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getInt("userId") ?: -1
            val municipalityId = backStackEntry.arguments?.getInt("municipalityId") ?: -1
            ReportesAdminScreen(navController = navController, userId = userId, municipalityId = municipalityId)
        }
    }
}
