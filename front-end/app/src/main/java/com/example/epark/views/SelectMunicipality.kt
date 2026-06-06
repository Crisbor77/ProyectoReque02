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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.epark.utils.LocationHelper

/**
 * Función para obtener la lista de municipalidades.
 * Simula la consulta al backend devolviendo una lista de listas.
 * Orden: [ID, Nombre, Cantidad de Zonas, Latitud, Longitud]
 */
fun getMunicipalities(): List<List<Any>> {
    // Esta función estará vacía o llamará al backend en el futuro.
    return listOf(
        listOf(1, "San José", 12, 9.9333, -84.0833),
        listOf(2, "Cartago", 8, 9.8644, -83.9194),
        listOf(3, "Heredia", 5, 10.0024, -84.1165),
        listOf(4, "Alajuela", 10, 10.0163, -84.2142),
        listOf(5, "Puntarenas", 3, 9.9763, -84.8389)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectMunicipalityScreen(navController: NavController, userId: Int) {
    val context = LocalContext.current
    val locationHelper = remember { LocationHelper(context) }
    var userLocation by remember { mutableStateOf<Location?>(null) }
    val municipalitiesData = remember { getMunicipalities() }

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
            municipalitiesData.sortedBy { muni ->
                val mLat = muni[3] as Double
                val mLon = muni[4] as Double
                locationHelper.getDistanceInMetres(
                    userLocation!!.latitude, userLocation!!.longitude,
                    mLat, mLon
                )
            }
        } else {
            municipalitiesData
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
                    val id = muni[0] as Int
                    val name = muni[1] as String
                    val zones = muni[2] as Int
                    
                    MunicipalityItem(
                        name = name,
                        zonesAvailable = zones,
                        onClick = {
                            navController.navigate("select_zone/$userId/$id")
                        }
                    )
                }
            }
        }
    }
}
