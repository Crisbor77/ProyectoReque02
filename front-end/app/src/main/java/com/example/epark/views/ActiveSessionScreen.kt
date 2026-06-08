package com.example.epark.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Info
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
import com.example.epark.models.SesionDTO
import com.example.epark.ui.theme.EParkTheme
import com.example.epark.utils.NotificationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveSessionScreen(navController: NavController, userId: Int) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    var session by remember { mutableStateOf<SesionDTO?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var elapsedSeconds by remember { mutableStateOf(0L) }
    var isFinalizing by remember { mutableStateOf(false) }

    // Calculates elapsed seconds from horaInicio ISO string to now
    fun calcElapsedSeconds(horaInicio: String?): Long {
        if (horaInicio == null) return 0L
        return try {
            val formats = listOf(
                "yyyy-MM-dd'T'HH:mm:ss.SSSSSSS",
                "yyyy-MM-dd'T'HH:mm:ss.SSS",
                "yyyy-MM-dd'T'HH:mm:ss"
            )
            var parsedTime = 0L
            for (fmt in formats) {
                try {
                    val sdf = SimpleDateFormat(fmt, Locale.getDefault())
                    parsedTime = (System.currentTimeMillis() - (sdf.parse(horaInicio)?.time ?: 0L)) / 1000L
                    break
                } catch (_: Exception) {}
            }
            parsedTime.coerceAtLeast(0L)
        } catch (_: Exception) { 0L }
    }

    fun formatElapsed(seconds: Long): String {
        val h = seconds / 3600
        val m = (seconds % 3600) / 60
        val s = seconds % 60
        return String.format("%02d:%02d:%02d", h, m, s)
    }

    // Load session and start timer
    LaunchedEffect(userId) {
        scope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitClient.apiService.getSesionActiva(userId)
                launch(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        session = response.body()
                        elapsedSeconds = calcElapsedSeconds(session?.horaInicio)
                        isLoading = false
                    } else if (response.code() == 404) {
                        errorMsg = "No hay sesión activa en este momento"
                        isLoading = false
                    } else {
                        errorMsg = "Error al cargar la sesión"
                        isLoading = false
                    }
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    errorMsg = "Sin conexión al servidor"
                    isLoading = false
                }
            }
        }
    }

    // Refresh cost from server every 30 seconds; update timer every second
    LaunchedEffect(session) {
        if (session == null) return@LaunchedEffect
        var tick = 0
        while (true) {
            delay(1000L)
            elapsedSeconds++
            tick++
            if (tick >= 30) {
                tick = 0
                try {
                    val response = RetrofitClient.apiService.getSesionActiva(userId)
                    if (response.isSuccessful) {
                        session = response.body()
                    }
                } catch (_: Exception) {}
            }
        }
    }

    val currentSession = session
    val costoActual = currentSession?.costoActual ?: 0.0
    val tarifa = currentSession?.tarifaAplicada ?: 0.0

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Sesión Activa",
                        color = Color.White,
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp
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
                    containerColor = Color(0xFF4CAF50)
                )
            )
        }
    ) { innerPadding ->
        when {
            isLoading -> Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }

            errorMsg != null -> Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(errorMsg ?: "", color = Color.Red, modifier = Modifier.padding(24.dp))
            }

            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(Color.White)
            ) {
                // --- HEADER VERDE ---
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF4CAF50))
                        .padding(bottom = 32.dp, start = 24.dp, end = 24.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = formatElapsed(elapsedSeconds),
                            color = Color.White,
                            fontSize = 64.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Surface(
                            color = Color.White.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 20.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Costo Actual", color = Color.White.copy(alpha = 0.9f), fontSize = 14.sp)
                                    Text(
                                        "₡${String.format("%.0f", costoActual)}",
                                        color = Color.White,
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Tarifa/hora", color = Color.White.copy(alpha = 0.9f), fontSize = 14.sp)
                                    Text(
                                        "₡${String.format("%.0f", tarifa)}",
                                        color = Color.White,
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // --- CUERPO BLANCO ---
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                "Detalles de la sesión",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                            SessionDetailItem("Espacio", "#${currentSession?.numeroEspacio ?: "-"}")
                            SessionDetailItem("Zona", "Zona #${currentSession?.zonaId ?: "-"}")
                            SessionDetailItem("Vehículo", currentSession?.numeroPlaca ?: "-")
                            SessionDetailItem(
                                "Hora de inicio",
                                currentSession?.horaInicio?.take(16)?.replace("T", " ") ?: "-"
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Surface(
                        color = Color(0xFFF1F8E9),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = Color(0xFF689F38),
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                "Recuerda finalizar tu sesión cuando salgas del espacio para evitar cargos adicionales",
                                fontSize = 12.sp,
                                color = Color(0xFF689F38),
                                lineHeight = 18.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    Button(
                        onClick = {
                            val sesionId = currentSession?.sesionId ?: return@Button
                            isFinalizing = true
                            scope.launch(Dispatchers.IO) {
                                try {
                                    val finalizeResponse = RetrofitClient.apiService.finalizarSesion(sesionId)
                                    launch(Dispatchers.Main) {
                                        isFinalizing = false
                                        if (finalizeResponse.isSuccessful) {
                                            // Cancelar el aviso de vencimiento: la sesión ya terminó
                                            NotificationHelper.cancelExpiryNotification(context, userId)
                                            val amount = String.format("%.0f", costoActual)
                                            val description = URLEncoder.encode(
                                                "Espacio #${currentSession.numeroEspacio} - Zona #${currentSession.zonaId}",
                                                StandardCharsets.UTF_8.toString()
                                            )
                                            navController.navigate("payment/$userId/$amount/$description/Sesion/$sesionId")
                                        } else {
                                            snackbarHostState.showSnackbar("Error al finalizar sesión")
                                        }
                                    }
                                } catch (e: Exception) {
                                    launch(Dispatchers.Main) {
                                        isFinalizing = false
                                        snackbarHostState.showSnackbar("Sin conexión al servidor")
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp),
                        enabled = !isFinalizing && currentSession?.sesionId != null,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        if (isFinalizing) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(28.dp))
                        } else {
                            Text(
                                "Finalizar y Pagar",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SessionDetailItem(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = Color.Gray, fontSize = 14.sp)
        Text(value, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

@Preview(showBackground = true)
@Composable
fun ActiveSessionPreview() {
    EParkTheme {
        ActiveSessionScreen(navController = rememberNavController(), userId = 1)
    }
}
