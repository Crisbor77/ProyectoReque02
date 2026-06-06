package com.example.epark.views

import android.Manifest
import android.location.Location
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.epark.ui.theme.EParkTheme
import com.example.epark.utils.LocationHelper

/**
 * Modelo para representación visual de Zonas con soporte de ubicación.
 */
data class ZoneDisplay(
    val id: Int,
    val name: String,
    val spaces: Int,
    val price: Int,
    val schedule: String,
    val lat: Double,
    val lon: Double
)

/**
 * Función para obtener la lista de zonas. Se agregaron coordenadas ficticias para el ordenamiento.
 */
fun getZonesByMunicipality(municipalityId: Int): List<ZoneDisplay> {
    return listOf(
        ZoneDisplay(1, "Zona centro", 5, 800, "7:00 - 18:00", 9.9347, -84.0797),
        ZoneDisplay(2, "Zona Norte", 0, 1000, "8:00 - 20:00", 9.9410, -84.0850),
        ZoneDisplay(3, "Zona Sur", 12, 600, "6:00 - 22:00", 9.9280, -84.0750)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectZoneScreen(
    navController: NavController,
    userId: Int,
    municipalityId: Int
) {
    val context = LocalContext.current
    val locationHelper = remember { LocationHelper(context) }
    var userLocation by remember { mutableStateOf<Location?>(null) }
    val baseZones = remember(municipalityId) { getZonesByMunicipality(municipalityId) }

    // 1. Solicitud de permisos en tiempo de ejecución
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions.entries.all { it.value }
        if (granted) {
            locationHelper.getLastKnownLocation { location ->
                userLocation = location
            }
        }
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    // 2. Lógica de ordenamiento reactivo
    val sortedZones = remember(userLocation, baseZones) {
        if (userLocation != null) {
            baseZones.sortedBy { zone ->
                locationHelper.getDistanceInMetres(
                    userLocation!!.latitude, userLocation!!.longitude,
                    zone.lat, zone.lon
                )
            }
        } else {
            baseZones
        }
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
                items(sortedZones) { zone ->
                    ZoneItem(
                        name = zone.name,
                        availableSpaces = zone.spaces,
                        pricePerHour = zone.price,
                        schedule = zone.schedule,
                        onClick = {
                            navController.navigate("parking/$userId/$municipalityId/${zone.id}")
                        }
                    )
                }
            }
        }
    }
}
