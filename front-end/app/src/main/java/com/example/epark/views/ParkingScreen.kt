package com.example.epark.views

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.epark.ui.theme.EParkTheme
import kotlinx.coroutines.launch

/**
 * Funciones de simulación para obtener datos.
 */
fun getMunicipalityName(id: Int): String = "San José"

fun getZoneDetails(id: Int): Pair<String, Int> = "Zona Centro" to 800

fun getUserVehiclesMock(userId: Int): List<List<Any>> {
    // Simulación: [[id, placa, modelo]]
    return listOf(
        listOf(1, "ABC-123", "Toyota Corolla"),
        listOf(2, "XYZ-789", "Honda Civic")
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParkingScreen(
    navController: NavController,
    userId: Int,
    municipalityId: Int,
    zoneId: Int
) {
    val municipalityName = remember { getMunicipalityName(municipalityId) }
    val (zoneName, price) = remember { getZoneDetails(zoneId) }
    val vehicles = remember { getUserVehiclesMock(userId) }

    var spaceNumber by remember { mutableStateOf("") }
    var selectedVehicleId by remember { mutableStateOf<Int?>(null) }
    
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Iniciar parqueo",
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
                .background(Color.White)
                .padding(24.dp)
        ) {
            // Tarjeta de Zona Seleccionada
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Zona seleccionada", fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(zoneName, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Tarifa: ₡$price/hora", fontSize = 14.sp, color = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Alerta Informativa
            Surface(
                color = Color(0xFFE3F2FD),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = Color(0xFF1976D2),
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "Ingresa el número de 4 dígitos que aparece en el espacio donde estacionaste tu vehículo",
                        fontSize = 11.sp,
                        color = Color(0xFF1976D2),
                        lineHeight = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Entrada de Número de Espacio
            Text("Número de espacio", fontSize = 14.sp, fontWeight = FontWeight.Medium)
            OutlinedTextField(
                value = spaceNumber,
                onValueChange = { if (it.length <= 4) spaceNumber = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                placeholder = { Text("0000", color = Color.LightGray, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
                textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center, fontSize = 32.sp, fontWeight = FontWeight.Bold),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = Color(0xFFE0E0E0),
                    focusedBorderColor = Color(0xFF3B66FF)
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Selección de Vehículo
            Text("Selecciona tu vehículo", fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(8.dp))
            
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(vehicles) { vehicle ->
                    val id = vehicle[0] as Int
                    val plate = vehicle[1] as String
                    val model = vehicle[2] as String
                    val isSelected = selectedVehicleId == id
                    
                    VehicleSelectionItem(
                        plate = plate,
                        model = model,
                        isSelected = isSelected,
                        onSelect = { selectedVehicleId = id }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Botón Iniciar Parqueo
            Button(
                onClick = {
                    scope.launch {
                        snackbarHostState.showSnackbar("Parqueo iniciado correctamente")
                        // Simulación de delay antes de navegar
                        kotlinx.coroutines.delay(1500)
                        navController.navigate("main_conductor/$userId") {
                            popUpTo("main_conductor/$userId") { inclusive = true }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = spaceNumber.length == 4 && selectedVehicleId != null,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B66FF)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Iniciar Parqueo", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun VehicleSelectionItem(plate: String, model: String, isSelected: Boolean, onSelect: () -> Unit) {
    val borderColor = if (isSelected) Color(0xFF3B66FF) else Color(0xFFE0E0E0)
    val checkColor = if (isSelected) Color(0xFF3B66FF) else Color(0xFFE0E0E0)
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(2.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable { onSelect() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(if (isSelected) checkColor else Color.Transparent, CircleShape)
                    .border(2.dp, checkColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(plate, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(model, fontSize = 12.sp, color = Color.Gray)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ParkingScreenPreview() {
    EParkTheme {
        ParkingScreen(
            navController = rememberNavController(),
            userId = 1,
            municipalityId = 1,
            zoneId = 1
        )
    }
}
