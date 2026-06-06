package com.example.epark.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
 * Simulación de obtención de zonas para el administrador.
 */
fun fetchZonasAdmin(municipalityId: Int): List<List<Any>> {
    return listOf(
        listOf(1, "Zona centro", true, 25, 800, "7:00 - 18:00"),
        listOf(2, "Zona norte", true, 30, 600, "6:00 - 18:00"),
        listOf(3, "Zona este", true, 20, 1000, "8:00 - 18:00")
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZonasParqueoAdminScreen(navController: NavController, userId: Int, municipalityId: Int) {
    val zonasOriginales = remember(municipalityId) { fetchZonasAdmin(municipalityId) }
    val zonas = remember { mutableStateListOf(*zonasOriginales.toTypedArray()) }
    
    var showConfirmDialog by remember { mutableStateOf(false) }
    var zonaParaCambiarEstado by remember { mutableStateOf<Int?>(null) }

    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text("Confirmar acción") },
            text = { Text("¿Estás seguro de que deseas cambiar el estado de esta zona?") },
            confirmButton = {
                TextButton(onClick = {
                    zonaParaCambiarEstado?.let { id ->
                        val index = zonas.indexOfFirst { it[0] == id }
                        if (index != -1) {
                            val zona = zonas[index].toMutableList()
                            zona[2] = !(zona[2] as Boolean)
                            zonas[index] = zona
                        }
                    }
                    showConfirmDialog = false
                }) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Gestión de zonas", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás", tint = Color.White)
                    }
                },
                actions = {
                    Button(
                        onClick = { navController.navigate("add_zone_admin/$userId/$municipalityId") },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text("+ Nueva Zona", color = Color(0xFF3B66FF), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color(0xFF3B66FF))
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF8F9FA))
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(zonas) { zona ->
                    ZoneAdminItem(
                        name = zona[1] as String,
                        isActive = zona[2] as Boolean,
                        spaces = zona[3] as Int,
                        price = zona[4] as Int,
                        schedule = zona[5] as String,
                        onEdit = { 
                            navController.navigate("edit_zone_admin/$userId/${zona[0]}")
                        },
                        onToggleStatus = {
                            zonaParaCambiarEstado = zona[0] as Int
                            showConfirmDialog = true
                        }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ZonasParqueoAdminPreview() {
    EParkTheme {
        ZonasParqueoAdminScreen(navController = rememberNavController(), userId = 1, municipalityId = 1)
    }
}
