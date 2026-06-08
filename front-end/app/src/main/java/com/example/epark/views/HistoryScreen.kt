package com.example.epark.views

import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.epark.api.RetrofitClient
import com.example.epark.models.SesionHistorialDTO
import com.example.epark.ui.theme.EParkTheme
import com.example.epark.utils.PdfHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(navController: NavController, userId: Int) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var history by remember { mutableStateOf<List<SesionHistorialDTO>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(userId) {
        scope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitClient.apiService.getHistorialSesiones(userId)
                launch(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        history = response.body() ?: emptyList()
                    } else {
                        errorMsg = "Error al cargar el historial"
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

    val totalSessions = history.size
    val totalPaid = history.sumOf { it.total }
    val totalTime = "${totalSessions * 2}h"

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Historial",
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
                .background(Color(0xFFF8F9FA))
        ) {
            // --- RESUMEN SUPERIOR ---
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SummaryColumn(label = "Sesiones", value = totalSessions.toString())
                    SummaryColumn(
                        label = "Total Pagado",
                        value = "₡${String.format(Locale.getDefault(), "%,.0f", totalPaid)}",
                        highlight = true
                    )
                    SummaryColumn(label = "Total Tiempo", value = totalTime)
                }
            }

            when {
                isLoading -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator() }

                errorMsg != null -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) { Text(errorMsg ?: "", color = Color.Red, modifier = Modifier.padding(24.dp)) }

                history.isEmpty() -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) { Text("No tienes sesiones anteriores", color = Color.Gray) }

                else -> LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(history) { session ->
                        HistoryItem(
                            zone = session.zona,
                            municipality = session.municipalidad ?: "",
                            space = session.espacio ?: "",
                            date = session.fecha,
                            time = session.tiempo,
                            amount = String.format("%.0f", session.total),
                            onDownloadPdf = {
                                val datosPdf = listOf(
                                    "Zona: ${session.zona}",
                                    "Municipalidad: ${session.municipalidad ?: ""}",
                                    "Espacio: ${session.espacio ?: ""}",
                                    "Placa: ${session.placa}",
                                    "Fecha: ${session.fecha}",
                                    "Tiempo: ${session.tiempo}",
                                    "Monto: ₡${String.format("%.0f", session.total)}"
                                )
                                val uri = PdfHelper.generateAndSavePdf(
                                    context,
                                    "Recibo_Parqueo_${session.id}",
                                    datosPdf
                                )
                                if (uri != null) {
                                    Toast.makeText(context, "PDF generado en Descargas", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "Error al generar PDF", Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryColumn(label: String, value: String, highlight: Boolean = false) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontWeight = FontWeight.Bold,
            fontSize = if (highlight) 22.sp else 20.sp,
            color = if (highlight) Color(0xFF3B66FF) else Color.Black
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = Color.Gray
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HistoryScreenPreview() {
    EParkTheme {
        HistoryScreen(navController = rememberNavController(), userId = 1)
    }
}
