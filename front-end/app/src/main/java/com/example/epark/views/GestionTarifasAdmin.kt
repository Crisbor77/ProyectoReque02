package com.example.epark.views

import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.epark.api.RetrofitClient
import com.example.epark.models.HistorialTarifaDTO
import com.example.epark.models.ZonaDTO
import com.example.epark.ui.theme.EParkTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestionTarifasAdminScreen(navController: NavController, userId: Int, municipalityId: Int) {
    val scope = rememberCoroutineScope()

    var zonas by remember { mutableStateOf<List<ZonaDTO>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(municipalityId) {
        scope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitClient.apiService.getZonasPorMunicipalidad(municipalityId)
                launch(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        zonas = (response.body() ?: emptyList()).filter { it.activa != false }
                    } else {
                        errorMsg = "Error al cargar zonas"
                    }
                    isLoading = false
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    errorMsg = "Sin conexión al servidor"
                    isLoading = false
                }
            }
        }
    }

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

            when {
                isLoading -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
                errorMsg != null -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(errorMsg ?: "", color = Color.Red, modifier = Modifier.padding(24.dp))
                }
                zonas.isEmpty() -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No hay zonas activas", modifier = Modifier.padding(24.dp))
                }
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(zonas) { zona ->
                        TarifaManagementItem(
                            userId = userId,
                            zoneId = zona.id,
                            name = zona.nombre,
                            activeSessions = 0,
                            currentRate = (zona.precioPorHora ?: 0.0).toInt(),
                            history = "Sin historial"
                        )
                    }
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
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var newRate by remember { mutableStateOf(currentRate.toString()) }
    var isUpdating by remember { mutableStateOf(false) }
    var historial by remember { mutableStateOf<List<HistorialTarifaDTO>>(emptyList()) }

    fun loadHistorial() {
        scope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitClient.apiService.getHistorialTarifa(zoneId)
                launch(Dispatchers.Main) {
                    if (response.isSuccessful) historial = response.body() ?: emptyList()
                }
            } catch (_: Exception) {}
        }
    }

    LaunchedEffect(zoneId) { loadHistorial() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(text = "-- sesiones activas", color = Color.Gray, fontSize = 14.sp)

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
                        val rateVal = newRate.toDoubleOrNull() ?: 0.0
                        if (rateVal <= 0) return@Button
                        isUpdating = true
                        scope.launch(Dispatchers.IO) {
                            try {
                                val response = RetrofitClient.apiService.actualizarTarifa(zoneId, rateVal)
                                launch(Dispatchers.Main) {
                                    isUpdating = false
                                    if (response.isSuccessful) {
                                        Toast.makeText(context, "Tarifa actualizada", Toast.LENGTH_SHORT).show()
                                        loadHistorial()
                                    } else {
                                        Toast.makeText(context, "Error al actualizar tarifa", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            } catch (e: Exception) {
                                launch(Dispatchers.Main) {
                                    isUpdating = false
                                    Toast.makeText(context, "Sin conexión al servidor", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B66FF)),
                    enabled = !isUpdating
                ) {
                    if (isUpdating) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp))
                    } else {
                        Text("Actualizar", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(text = "Historial de cambios", color = Color.Gray, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(4.dp))

            if (historial.isEmpty()) {
                Text(text = "Sin historial", fontSize = 14.sp, color = Color.LightGray)
            } else {
                historial.forEach { entry ->
                    val fecha = entry.fechaCambio.take(10)
                    val hora  = entry.fechaCambio.substring(11, 16).takeIf { entry.fechaCambio.length >= 16 } ?: ""
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "$fecha $hora",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                        Text(
                            text = "₡${String.format(Locale.getDefault(), "%.0f", entry.tarifaAnterior)} → ₡${String.format(Locale.getDefault(), "%.0f", entry.tarifaNueva)}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF3B66FF)
                        )
                    }
                }
            }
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
