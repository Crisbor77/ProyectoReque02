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

fun validateNewZone(name: String, spaces: String): Boolean {
    val spacesInt = spaces.toIntOrNull() ?: 0
    return name.trim().isNotEmpty() && spacesInt >= 5
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddZoneScreen(navController: NavController, userId: Int, municipalityId: Int) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var zoneName by remember { mutableStateOf("") }
    var spacesCount by remember { mutableStateOf("") }
    var ratePerHour by remember { mutableStateOf("") }
    var startTime by remember { mutableStateOf("07:00 AM") }
    var endTime by remember { mutableStateOf("07:00 PM") }
    var showError by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Agregar Zona", color = Color.White, fontWeight = FontWeight.Bold) },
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
                    AdminZoneInput(label = "Nombre de la zona", value = zoneName, onValueChange = { zoneName = it }, placeholder = "Centro")
                    AdminZoneInput(
                        label = "Cantidad de espacios",
                        value = spacesCount,
                        onValueChange = { if (it.all { c -> c.isDigit() }) spacesCount = it },
                        placeholder = "25"
                    )
                    AdminZoneInput(
                        label = "Tarifa/hora",
                        value = ratePerHour,
                        onValueChange = { if (it.all { c -> c.isDigit() }) ratePerHour = it },
                        placeholder = "600"
                    )

                    Text("Horario - inicio/final", fontSize = 14.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                    AdminTimeRow(label = "Inicio", time = startTime)
                    AdminTimeRow(label = "Final", time = endTime)
                }
            }

            if (showError) {
                Text(
                    "Datos inválidos: Nombre mín. 1 letra, Espacios mín. 5",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    if (!validateNewZone(zoneName, spacesCount)) {
                        showError = true
                        return@Button
                    }
                    isSaving = true
                    val zona = ZonaDTO(
                        id = 0,
                        nombre = zoneName.trim(),
                        espaciosTotales = spacesCount.toInt(),
                        precioPorHora = ratePerHour.toDoubleOrNull() ?: 0.0,
                        horario = "$startTime - $endTime",
                        idMunicipalidad = municipalityId,
                        activa = true
                    )
                    scope.launch(Dispatchers.IO) {
                        try {
                            val response = RetrofitClient.apiService.registrarZona(zona)
                            launch(Dispatchers.Main) {
                                isSaving = false
                                if (response.isSuccessful) {
                                    Toast.makeText(context, "Zona registrada correctamente", Toast.LENGTH_SHORT).show()
                                    navController.popBackStack()
                                } else {
                                    Toast.makeText(context, "Error al registrar zona", Toast.LENGTH_SHORT).show()
                                }
                            }
                        } catch (e: Exception) {
                            launch(Dispatchers.Main) {
                                isSaving = false
                                Toast.makeText(context, "Sin conexión al servidor", Toast.LENGTH_SHORT).show()
                            }
                        }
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
                    Text("Agregar Zona", fontSize = 18.sp, fontWeight = FontWeight.Bold)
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

@Composable
fun AdminZoneInput(label: String, value: String, onValueChange: (String) -> Unit, placeholder: String) {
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
fun AdminTimeRow(label: String, time: String) {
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
fun AddZonePreview() {
    EParkTheme {
        AddZoneScreen(navController = rememberNavController(), userId = 1, municipalityId = 1)
    }
}
