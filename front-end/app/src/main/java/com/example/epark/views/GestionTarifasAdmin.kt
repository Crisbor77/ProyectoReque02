package com.example.epark.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.epark.ui.theme.EParkTheme

/**
 * Función para obtener las tarifas de las zonas.
 * Simula la consulta al backend.
 * Orden: [ID, Nombre, Sesiones Activas, Tarifa Actual, Historial de cambios]
 */
fun getTarifasZonas(municipalityId: Int): List<List<Any>> {
    println("Obteniendo tarifas para muni: $municipalityId")
    return listOf(
        listOf(1, "Zona centro", 12, 800, "15/04/2026: ₡700 → ₡800"),
        listOf(2, "Zona Norte", 5, 600, "15/04/2026: ₡650 → ₡600")
    )
}

/**
 * Función para actualizar la tarifa en el backend.
 */
fun updateTarifaBackend(userId: Int, zoneId: Int, newRate: Int) {
    // Esta función se conectará con el backend en el futuro.
    println("Admin $userId actualizando zona $zoneId a tarifa ₡$newRate")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestionTarifasAdminScreen(navController: NavController, userId: Int, municipalityId: Int) {
    val zonesData = remember(municipalityId) { getTarifasZonas(municipalityId) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Gestion de tarifas", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás", tint = Color.White)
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
            // --- BANNER INFORMATIVO ---
            Surface(
                color = Color(0xFFE3F2FD),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = Color(0xFF42A5F5),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Los cambios de tarifa solo aplican a nuevas sesiones de parqueo. Las sesiones activas mantienen la tarifa con la que iniciaron.",
                        fontSize = 12.sp,
                        color = Color(0xFF1976D2),
                        lineHeight = 16.sp
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(zonesData) { zone ->
                    TarifaManagementItem(
                        userId = userId,
                        zoneId = zone[0] as Int,
                        name = zone[1] as String,
                        activeSessions = zone[2] as Int,
                        currentRate = zone[3] as Int,
                        history = zone[4] as String
                    )
                }
            }
        }
    }
}

@Composable
fun TarifaManagementItem(
    userId: Int,
    zoneId: Int,
    name: String,
    activeSessions: Int,
    currentRate: Int,
    history: String
) {
    var newRate by remember { mutableStateOf(currentRate.toString()) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(text = "$activeSessions sesiones activas", color = Color.Gray, fontSize = 14.sp)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(text = "Tarifa actual / hora", color = Color.Gray, fontSize = 14.sp)
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = newRate,
                    onValueChange = { if (it.all { char -> char.isDigit() }) newRate = it },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = Color(0xFFE0E0E0)
                    )
                )
                
                Button(
                    onClick = { 
                        val rateInt = newRate.toIntOrNull() ?: 0
                        if (rateInt > 0) {
                            updateTarifaBackend(userId, zoneId, rateInt)
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B66FF))
                ) {
                    Text("Actualizar", fontWeight = FontWeight.Bold)
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(text = "Historial cambios", color = Color.Gray, fontSize = 14.sp)
            Text(text = history, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GestionTarifasAdminPreview() {
    EParkTheme {
        GestionTarifasAdminScreen(rememberNavController(), userId = 1, municipalityId = 1)
    }
}
