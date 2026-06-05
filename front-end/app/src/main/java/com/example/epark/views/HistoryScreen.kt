package com.example.epark.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import java.util.Locale

/**
 * Función para obtener el historial de parqueos del usuario.
 * Simula la consulta al backend.
 * Orden: [ID, Zona, Municipalidad, Espacio, Fecha, Hora, Monto]
 */
fun getHistoryData(userId: Int): List<List<Any>> {
    // Simulación de datos
    println("Obteniendo historial para el usuario: $userId")
    return listOf(
        listOf(1, "Zona centro", "Cartago", "#1234", "2026-04-25", "14:30", "1600"),
        listOf(2, "Zona centro", "San Jose", "#4321", "2026-04-20", "14:30", "2000"),
        listOf(3, "Zona Norte", "Cartago", "#0005", "2026-04-10", "11:20", "1400")
    )
}

/**
 * Simula la generación y descarga de un PDF.
 */
fun generatePdfReceipt(sessionId: Int) {
    println("Generando comprobante para la sesión: $sessionId")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(navController: NavController, userId: Int) {
    val history = remember(userId) { getHistoryData(userId) }
    
    val totalSessions = history.size
    val totalPaid = history.sumOf { (it[6] as String).toInt() }
    val totalTime = "${totalSessions * 2}h" // Simulación de tiempo total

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
                    VerticalDivider(modifier = Modifier.height(40.dp), color = Color(0xFFEEEEEE))
                    SummaryColumn(label = "Total Pagado", value = "₡${String.format(Locale.getDefault(), "%,d", totalPaid)}", highlight = true)
                    VerticalDivider(modifier = Modifier.height(40.dp), color = Color(0xFFEEEEEE))
                    SummaryColumn(label = "Total Tiempo", value = totalTime)
                }
            }

            // --- LISTA DE HISTORIAL ---
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(history) { session ->
                    val id = session[0] as Int
                    val zone = session[1] as String
                    val municipality = session[2] as String
                    val space = session[3] as String
                    val date = session[4] as String
                    val time = session[5] as String
                    val amount = session[6] as String
                    
                    HistoryItem(
                        zone = zone,
                        municipality = municipality,
                        space = space,
                        date = date,
                        time = time,
                        amount = amount,
                        onDownloadPdf = { generatePdfReceipt(id) }
                    )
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
