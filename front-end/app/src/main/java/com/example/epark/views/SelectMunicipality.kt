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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.epark.utils.LocationHelper

/**
 * Modelo para municipalidades con coordenadas para permitir ordenamiento.
 */
data class Municipality(val id: Int, val name: String, val zones: Int, val lat: Double, val lon: Double)

fun getMunicipalities(): List<Municipality> {
    return listOf(
        Municipality(1, "San José", 12, 9.9333, -84.0833),
        Municipality(2, "Cartago", 8, 9.8644, -83.9194),
        Municipality(3, "Heredia", 5, 10.0024, -84.1165),
        Municipality(4, "Alajuela", 10, 10.0163, -84.2142),
        Municipality(5, "Puntarenas", 3, 9.9763, -84.8389)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectMunicipalityScreen(navController: NavController, userId: Int) {
    val context = LocalContext.current
    val locationHelper = remember { LocationHelper(context) }
    var userLocation by remember { mutableStateOf<Location?>(null) }
    val municipalities = remember { getMunicipalities() }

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

    // 2. Lógica de ordenamiento por cercanía
    val sortedMunicipalities = remember(userLocation) {
        if (userLocation != null) {
            municipalities.sortedBy { muni ->
                locationHelper.getDistanceInMetres(
                    userLocation!!.latitude, userLocation!!.longitude,
                    muni.lat, muni.lon
                )
            }
        } else {
            municipalities
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Seleccionar municipalidad",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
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
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(sortedMunicipalities) { muni ->
                    MunicipalityItem(
                        name = muni.name,
                        zonesAvailable = muni.zones,
                        onClick = {
                            navController.navigate("select_zone/$userId/${muni.id}")
                        }
                    )
                }
            }
        }
    }
}
