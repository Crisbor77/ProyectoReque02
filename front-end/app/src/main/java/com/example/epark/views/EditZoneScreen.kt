package com.example.epark.views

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.epark.ui.theme.EParkTheme

/**
 * Función para validar los datos de edición de la zona.
 */
fun validateEditZoneData(name: String, spaces: String, rate: String): Boolean {
    val spacesInt = spaces.toIntOrNull() ?: 0
    val rateInt = rate.toIntOrNull() ?: 0
    return name.trim().isNotEmpty() && spacesInt >= 5 && rateInt > 0
}

/**
 * Función para actualizar la zona en la base de datos (Backend).
 */
fun updateZoneInDb(zoneId: Int, name: String, spaces: Int, rate: Int, startTime: String, endTime: String) {
    // Esta función se conectará con el backend en el futuro.
    println("Backend: Actualizando zona $zoneId -> $name")
}

/**
 * Simulación de obtención de datos de una zona específica para editar.
 */
fun getZoneDetailsToEdit(zoneId: Int): List<String> {
    return listOf("Centro", "25", "600", "07:00 AM", "07:00 PM")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditZoneScreen(navController: NavController, userId: Int, zoneId: Int) {
    val initialData = remember(zoneId) { getZoneDetailsToEdit(zoneId) }
    
    var zoneName by remember { mutableStateOf(initialData[0]) }
    var spacesCount by remember { mutableStateOf(initialData[1]) }
    var ratePerHour by remember { mutableStateOf(initialData[2]) }
    var startTime by remember { mutableStateOf(initialData[3]) }
    var endTime by remember { mutableStateOf(initialData[4]) }
    
    var showError by remember { mutableStateOf(false) }
    var showConfirmDialog by remember { mutableStateOf(false) }

    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text("Confirmar actualización") },
            text = { Text("¿Estás seguro de que deseas guardar los cambios realizados en esta zona?") },
            confirmButton = {
                TextButton(onClick = {
                    updateZoneInDb(zoneId, zoneName, spacesCount.toInt(), ratePerHour.toIntOrNull() ?: 0, startTime, endTime)
                    showConfirmDialog = false
                    navController.popBackStack()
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
                    EditZoneInputField(label = "Cantidad de espacios", value = spacesCount, onValueChange = { if (it.all { c -> c.isDigit() }) spacesCount = it }, placeholder = "25")
                    EditZoneInputField(label = "Tarifa/hora", value = ratePerHour, onValueChange = { if (it.all { c -> c.isDigit() }) ratePerHour = it }, placeholder = "600")
                    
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
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B66FF))
            ) {
                Text("Actualizar zona", fontSize = 18.sp, fontWeight = FontWeight.Bold)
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
