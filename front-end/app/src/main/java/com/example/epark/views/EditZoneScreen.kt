package com.example.epark.views

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.epark.api.RetrofitClient
import com.example.epark.models.ZonaDTO
import com.example.epark.ui.theme.EParkTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

fun validateEditZoneData(name: String, spaces: String, rate: String): Boolean {
    val spacesInt = spaces.toIntOrNull() ?: 0
    val rateInt = rate.toIntOrNull() ?: 0
    return name.trim().isNotEmpty() && spacesInt >= 5 && rateInt > 0
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditZoneScreen(navController: NavController, userId: Int, zoneId: Int) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var zoneName by remember { mutableStateOf("") }
    var spacesCount by remember { mutableStateOf("") }
    var ratePerHour by remember { mutableStateOf("") }
    var startTime by remember { mutableStateOf("07:00 AM") }
    var endTime by remember { mutableStateOf("07:00 PM") }
    var currentLatitud by remember { mutableStateOf<Double?>(null) }
    var currentLongitud by remember { mutableStateOf<Double?>(null) }

    var isLoading by remember { mutableStateOf(true) }
    var showError by remember { mutableStateOf(false) }
    var showConfirmDialog by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    LaunchedEffect(zoneId) {
        scope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitClient.apiService.getZonasPorMunicipalidad(userId)
                launch(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        val zona = response.body()?.find { it.id == zoneId }
                        if (zona != null) {
                            zoneName = zona.nombre
                            spacesCount = zona.espaciosTotales.toString()
                            ratePerHour = (zona.precioPorHora ?: 0.0).toInt().toString()
                            currentLatitud = zona.latitud
                            currentLongitud = zona.longitud
                            val horarioParts = zona.horario?.split(" - ")
                            if (horarioParts != null && horarioParts.size == 2) {
                                startTime = horarioParts[0].trim()
                                endTime = horarioParts[1].trim()
                            }
                        }
                    }
                    isLoading = false
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    isLoading = false
                    Toast.makeText(context, "Sin conexión al servidor", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text("Confirmar actualización") },
            text = { Text("¿Estás seguro de que deseas guardar los cambios realizados en esta zona?") },
            confirmButton = {
                TextButton(onClick = {
                    showConfirmDialog = false
                    isSaving = true
                    val zona = ZonaDTO(
                        id = zoneId,
                        nombre = zoneName.trim(),
                        espaciosTotales = spacesCount.toInt(),
                        precioPorHora = ratePerHour.toDoubleOrNull() ?: 0.0,
                        horario = "$startTime - $endTime",
                        latitud = currentLatitud,
                        longitud = currentLongitud,
                        idMunicipalidad = userId
                    )
                    scope.launch(Dispatchers.IO) {
                        try {
                            val response = RetrofitClient.apiService.editarZona(zoneId, zona)
                            launch(Dispatchers.Main) {
                                isSaving = false
                                if (response.isSuccessful) {
                                    Toast.makeText(context, "Zona actualizada correctamente", Toast.LENGTH_SHORT).show()
                                    navController.popBackStack()
                                } else {
                                    Toast.makeText(context, "Error al actualizar zona", Toast.LENGTH_SHORT).show()
                                }
                            }
                        } catch (e: Exception) {
                            launch(Dispatchers.Main) {
                                isSaving = false
                                Toast.makeText(context, "Sin conexión al servidor", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }) {
                    Text("Actualizar", fontWeight = FontWeight.Bold)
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
                title = { Text("Editar Zona", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color(0xFF3B66FF))
            )
        }
    ) { innerPadding ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(Color.White)
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFEEEEEE)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        EditZoneInputField(label = "Nombre de la zona", value = zoneName, onValueChange = { zoneName = it }, placeholder = "Centro")
                        EditZoneInputField(
                            label = "Cantidad de espacios",
                            value = spacesCount,
                            onValueChange = { if (it.all { c -> c.isDigit() }) spacesCount = it },
                            placeholder = "25"
                        )
                        EditZoneInputField(
                            label = "Tarifa/hora",
                            value = ratePerHour,
                            onValueChange = { if (it.all { c -> c.isDigit() }) ratePerHour = it },
                            placeholder = "600"
                        )

                        Text("Horario - inicio/final", fontSize = 14.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                        EditScheduleRow(label = "Inicio", time = startTime)
                        EditScheduleRow(label = "Final", time = endTime)
                    }
                }

                if (showError) {
                    Text(
                        "Verifica los datos: Nombre (mín 1), Espacios (mín 5), Tarifa (> 0)",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = {
                        if (validateEditZoneData(zoneName, spacesCount, ratePerHour)) {
                            showConfirmDialog = true
                        } else {
                            showError = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B66FF)),
                    enabled = !isSaving
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text("Actualizar zona", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Button(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF8F9FA))
                ) {
                    Text("Cancelar", color = Color.Black, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun EditZoneInputField(label: String, value: String, onValueChange: (String) -> Unit, placeholder: String) {
    Column {
        Text(label, fontSize = 14.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = Color.LightGray) },
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = Color(0xFFE0E0E0),
                focusedBorderColor = Color(0xFF3B66FF)
            )
        )
    }
}

@Composable
fun EditScheduleRow(label: String, time: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, modifier = Modifier.padding(start = 24.dp))
        Surface(color = Color(0xFFE3F2FD), shape = RoundedCornerShape(8.dp)) {
            Text(
                text = time,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                color = Color(0xFF1976D2),
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EditZonePreview() {
    EParkTheme {
        EditZoneScreen(navController = rememberNavController(), userId = 1, zoneId = 1)
    }
}
