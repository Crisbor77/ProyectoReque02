package com.example.epark.views

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.epark.api.RetrofitClient
import com.example.epark.models.SesionDTO
import com.example.epark.models.VehiculoDTO
import com.example.epark.ui.theme.EParkTheme
import com.example.epark.utils.NotificationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParkingScreen(
    navController: NavController,
    userId: Int,
    municipalityId: Int,
    zoneId: Int
) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    var vehicles by remember { mutableStateOf<List<VehiculoDTO>>(emptyList()) }
    var isLoadingVehicles by remember { mutableStateOf(true) }
    var spaceNumber by remember { mutableStateOf("") }
    var selectedVehicle by remember { mutableStateOf<VehiculoDTO?>(null) }
    var selectedDuration by remember { mutableStateOf(2) } // duración en horas, default 2h
    var isStarting by remember { mutableStateOf(false) }

    // Cargar zona y vehículos al iniciar
    var zoneName by remember { mutableStateOf("Zona seleccionada") }
    var price by remember { mutableStateOf(0) }

    // Permiso de notificaciones (Android 13+) para el aviso de vencimiento
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* el usuario decide; si lo niega simplemente no verá el aviso */ }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(zoneId, userId) {
        // Cargar detalles de zona
        scope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitClient.apiService.getZonasPorMunicipalidad(municipalityId)
                if (response.isSuccessful) {
                    val zona = response.body()?.find { it.id == zoneId }
                    if (zona != null) {
                        zoneName = zona.nombre
                        price = (zona.precioPorHora ?: 0.0).toInt()
                    }
                }
            } catch (_: Exception) {}
        }
        // Cargar vehículos del conductor
        scope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitClient.apiService.getVehiculos(userId)
                if (response.isSuccessful) {
                    vehicles = response.body() ?: emptyList()
                } else {
                    scope.launch(Dispatchers.Main) {
                        snackbarHostState.showSnackbar("Error al cargar vehículos")
                    }
                }
            } catch (e: Exception) {
                scope.launch(Dispatchers.Main) {
                    snackbarHostState.showSnackbar("Sin conexión al servidor")
                }
            } finally {
                isLoadingVehicles = false
            }
        }
    }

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

            Text("Número de espacio", fontSize = 14.sp, fontWeight = FontWeight.Medium)
            OutlinedTextField(
                value = spaceNumber,
                onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) spaceNumber = it },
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

            Text("Duración estimada", fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(
                "Te avisaremos 10 minutos antes de que se cumpla",
                fontSize = 11.sp,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1, 2, 3, 4).forEach { hours ->
                    val isSelected = selectedDuration == hours
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedDuration = hours },
                        label = { Text("${hours}h") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF3B66FF),
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("Selecciona tu vehículo", fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(8.dp))

            if (isLoadingVehicles) {
                Box(modifier = Modifier.fillMaxWidth().height(80.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (vehicles.isEmpty()) {
                Text(
                    "No tienes vehículos registrados. Agrega uno en tu perfil.",
                    fontSize = 13.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(vehicles) { vehicle ->
                        val isSelected = selectedVehicle?.numeroPlaca == vehicle.numeroPlaca
                        VehicleSelectionItem(
                            plate = vehicle.numeroPlaca,
                            model = "${vehicle.marca} ${vehicle.modelo}",
                            isSelected = isSelected,
                            onSelect = { selectedVehicle = vehicle }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val vehicle = selectedVehicle ?: return@Button
                    val spaceInt = spaceNumber.toIntOrNull() ?: return@Button
                    isStarting = true
                    scope.launch(Dispatchers.IO) {
                        try {
                            val sesion = SesionDTO(
                                numeroEspacio = spaceInt,
                                numeroPlaca = vehicle.numeroPlaca,
                                usuarioConductorId = userId,
                                zonaId = zoneId
                            )
                            val response = RetrofitClient.apiService.iniciarSesion(sesion)
                            launch(Dispatchers.Main) {
                                if (response.isSuccessful) {
                                    // Confirmación instantánea de que la sesión quedó activa
                                    NotificationHelper.showSessionStartedNotification(
                                        context = context,
                                        spaceNumber = spaceInt.toString(),
                                        zoneName = zoneName
                                    )
                                    // Programar el aviso local 10 min antes del vencimiento elegido
                                    NotificationHelper.scheduleExpiryNotification(
                                        context = context,
                                        userId = userId,
                                        durationHours = selectedDuration,
                                        zoneName = zoneName,
                                        spaceNumber = spaceInt.toString()
                                    )
                                    navController.navigate("active_session/$userId") {
                                        popUpTo("main_conductor/$userId") { inclusive = false }
                                    }
                                } else {
                                    isStarting = false
                                    snackbarHostState.showSnackbar("Error al iniciar sesión de parqueo")
                                }
                            }
                        } catch (e: Exception) {
                            launch(Dispatchers.Main) {
                                isStarting = false
                                snackbarHostState.showSnackbar("Sin conexión al servidor")
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = spaceNumber.length == 4 && selectedVehicle != null && !isStarting,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B66FF)),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isStarting) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("Iniciar Parqueo", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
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
