package com.example.epark.views

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.epark.ui.theme.EParkTheme

/**
 * Función para obtener la lista de zonas para una municipalidad específica.
 * Por ahora devuelve datos de prueba.
 */
fun getZonesByMunicipality(municipalityId: Int): List<List<Any>> {
    // Simulación de datos: ID, Nombre, Espacios Disponibles, Precio, Horario
    return listOf(
        listOf(1, "Zona centro", 5, 800, "7:00 - 18:00"),
        listOf(2, "Zona Norte", 0, 1000, "8:00 - 20:00"),
        listOf(3, "Zona Sur", 12, 600, "6:00 - 22:00")
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectZoneScreen(
    navController: NavController,
    userId: Int,
    municipalityId: Int,
    municipalityName: String
) {
    val zones = remember(municipalityId) { getZonesByMunicipality(municipalityId) }

    // Lógica para pedir permiso de GPS
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            println("Permiso de GPS concedido")
        } else {
            println("Permiso de GPS denegado")
        }
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "Zonas cercanas",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                        Text(
                            "Municipalidad $municipalityName",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 12.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Atrás",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFF3B66FF)
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF8F9FA))
                .padding(horizontal = 24.dp)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(zones) { zone ->
                    val id = zone[0] as Int
                    val name = zone[1] as String
                    val spaces = zone[2] as Int
                    val price = zone[3] as Int
                    val schedule = zone[4] as String

                    ZoneItem(
                        name = name,
                        availableSpaces = spaces,
                        pricePerHour = price,
                        schedule = schedule,
                        onClick = {
                            // En el futuro navegará a la pantalla de parqueo
                            println("Usuario $userId selecciona zona $id en muni $municipalityId ($municipalityName)")
                        }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SelectZonePreview() {
    EParkTheme {
        SelectZoneScreen(
            navController = rememberNavController(),
            userId = 1,
            municipalityId = 1,
            municipalityName = "San José"
        )
    }
}
