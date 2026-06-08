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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.epark.api.RetrofitClient
import com.example.epark.models.ZonaDTO
import com.example.epark.utils.LocationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectZoneScreen(
    navController: NavController,
    userId: Int,
    municipalityId: Int
) {
    val context = LocalContext.current
    val locationHelper = remember { LocationHelper(context) }
    val scope = rememberCoroutineScope()

    var userLocation by remember { mutableStateOf<Location?>(null) }
    var zones by remember { mutableStateOf<List<ZonaDTO>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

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

    LaunchedEffect(municipalityId) {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
        scope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitClient.apiService.getZonasPorMunicipalidad(municipalityId)
                if (response.isSuccessful) {
                    // Solo mostrar zonas activas al conductor
                    zones = (response.body() ?: emptyList()).filter { it.activa != false }
                } else {
                    errorMsg = "Error al cargar zonas"
                }
            } catch (e: Exception) {
                errorMsg = "Sin conexión al servidor"
            } finally {
                isLoading = false
            }
        }
    }

    // Ordenar por cercanía si se tiene la ubicación del usuario
    val sortedZones = remember(userLocation, zones) {
        val loc = userLocation
        if (loc != null) {
            zones.sortedBy { zone ->
                val zLat = zone.latitud ?: return@sortedBy Double.MAX_VALUE
                val zLon = zone.longitud ?: return@sortedBy Double.MAX_VALUE
                locationHelper.getDistanceInMetres(loc.latitude, loc.longitude, zLat, zLon).toDouble()
            }
        } else {
            zones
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF8F9FA))
        ) {
            when {
                isLoading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                errorMsg != null -> Text(
                    text = errorMsg ?: "",
                    color = Color.Red,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp)
                )
                sortedZones.isEmpty() -> Text(
                    text = "No hay zonas activas disponibles",
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp)
                )
                else -> LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp)
                ) {
                    items(sortedZones) { zone ->
                        ZoneItem(
                            name = zone.nombre,
                            availableSpaces = zone.espaciosTotales,
                            pricePerHour = (zone.precioPorHora ?: 0.0).toInt(),
                            schedule = zone.horario ?: "Sin horario",
                            onClick = {
                                navController.navigate("parking/$userId/$municipalityId/${zone.id}")
                            }
                        )
                    }
                }
            }
        }
    }
}
