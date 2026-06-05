package com.example.epark.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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

/**
 * Función para obtener la lista de municipalidades existentes y sus zonas.
 * Devuelve una lista de Triples (ID, Nombre, Cantidad de Zonas) como datos de prueba.
 */
fun getMunicipalities(): List<Triple<Int, String, Int>> {
    return listOf(
        Triple(1, "San José", 12),
        Triple(2, "Cartago", 8),
        Triple(3, "Heredia", 5),
        Triple(4, "Alajuela", 10),
        Triple(5, "Puntarenas", 3)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectMunicipalityScreen(navController: NavController, userId: Int) {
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

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(municipalities) { (id, name, zones) ->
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

@Preview(showBackground = true)
@Composable
fun SelectMunicipalityPreview() {
    SelectMunicipalityScreen(navController = rememberNavController(), userId = 1)
}
