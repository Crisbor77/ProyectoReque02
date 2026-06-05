package com.example.epark.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController

// Modelo de datos
data class Municipality(val name: String, val zones: Int)

/**
 * Función para obtener la lista de municipalidades existentes y sus zonas.
 * Esta función está lista para conectarse con un ViewModel o repositorio.
 */
fun getMunicipalities(): List<Municipality> {
    return listOf(
        Municipality("San José", 12),
        Municipality("Cartago", 8),
        Municipality("Heredia", 5),
        Municipality("Alajuela", 10),
        Municipality("Puntarenas", 3)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectMunicipalityScreen(navController: NavController) {
    val municipalities = getMunicipalities()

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

            
            // Lista utilizando el componente MunicipalityItem reutilizable
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(municipalities) { muni ->
                    MunicipalityItem(
                        name = muni.name,
                        zonesAvailable = muni.zones,
                        onClick = { 
                            // Aquí irá la navegación a la selección de zonas
                            println("Seleccionada: ${muni.name}")
                        }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SelectMunicipalityPreview() {
    // El preview ahora funcionará correctamente con un NavController simulado
    SelectMunicipalityScreen(navController = rememberNavController())
}
