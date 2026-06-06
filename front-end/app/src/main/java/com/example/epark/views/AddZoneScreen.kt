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
 * Función para validar que los datos de la nueva zona sean válidos.
 * Requisitos: Nombre no vacío, espacios >= 5.
 */
fun validateNewZone(name: String, spaces: String): Boolean {
    val spacesInt = spaces.toIntOrNull() ?: 0
    return name.trim().isNotEmpty() && spacesInt >= 5
}

/**
 * Función para insertar la nueva zona en la base de datos.
 * (Esta función será implementada con el backend).
 */
fun guardarDatos(name: String, spaces: Int, rate: Int, startTime: String, endTime: String) {
    // Aquí iría la llamada a la API en el futuro
    println("Backend: Guardando nueva zona $name")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddZoneScreen(navController: NavController, userId: Int, municipalityId: Int) {
    var zoneName by remember { mutableStateOf("") }
    var spacesCount by remember { mutableStateOf("") }
    var ratePerHour by remember { mutableStateOf("") }
    var startTime by remember { mutableStateOf("07:00 AM") }
    var endTime by remember { mutableStateOf("07:00 PM") }
    
    var showError by remember { mutableStateOf(false) }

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
                    AdminZoneInput(label = "Cantidad de espacios", value = spacesCount, onValueChange = { if (it.all { c -> c.isDigit() }) spacesCount = it }, placeholder = "25")
                    AdminZoneInput(label = "Tarifa/hora", value = ratePerHour, onValueChange = { if (it.all { c -> c.isDigit() }) ratePerHour = it }, placeholder = "600")
                    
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
                    if (validateNewZone(zoneName, spacesCount)) {
                        guardarDatos(zoneName, spacesCount.toInt(), ratePerHour.toIntOrNull() ?: 0, startTime, endTime)
                        navController.popBackStack()
                    } else {
                        showError = true
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B66FF))
            ) {
                Text("Agregar Zona", fontSize = 18.sp, fontWeight = FontWeight.Bold)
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
