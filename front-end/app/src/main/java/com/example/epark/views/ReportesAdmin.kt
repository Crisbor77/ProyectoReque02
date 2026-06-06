package com.example.epark.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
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
import java.util.Locale

/**
 * Función para obtener los datos del reporte entre dos fechas.
 * Simula la consulta al backend.
 */
fun getReporteData(municipalityId: Int, startDate: String, endDate: String): Map<String, Any> {
    println("Consultando reporte para muni $municipalityId entre $startDate y $endDate")
    return mapOf(
        "totalSessions" to 1245,
        "totalIncome" to 1120000,
        "totalFines" to 34,
        "zonesIncome" to listOf(
            listOf("Zona centro", 345200),
            listOf("Zona norte", 234100),
            listOf("Zona sur", 408300)
        )
    )
}

/**
 * Valida que la fecha de inicio sea menor a la final.
 * Simulación simplificada comparando strings format YYYY-MM-DD o similar.
 */
fun validateDates(start: String, end: String): Boolean {
    // En una implementación real se usarían objetos Date o LocalDate
    return start.isNotEmpty() && end.isNotEmpty() && start <= end
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportesAdminScreen(navController: NavController, userId: Int, municipalityId: Int) {
    var startDate by remember { mutableStateOf("01/04/2026") }
    var endDate by remember { mutableStateOf("30/12/2026") }
    var reportData by remember { mutableStateOf<Map<String, Any>?>(null) }
    var showError by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Reportes", color = Color.White, fontWeight = FontWeight.Bold) },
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
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // --- SELECCIÓN DE FECHAS ---
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("Fecha inicio - Fecha final", fontSize = 14.sp, color = Color.Gray)
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        DateInputField(label = "Inicio:", value = startDate, onValueChange = { startDate = it }, modifier = Modifier.weight(1f))
                        DateInputField(label = "Final:", value = endDate, onValueChange = { endDate = it }, modifier = Modifier.weight(1f))
                    }

                    if (showError) {
                        Text("La fecha de inicio debe ser anterior a la final", color = Color.Red, fontSize = 12.sp)
                    }

                    Button(
                        onClick = {
                            if (validateDates(startDate, endDate)) {
                                reportData = getReporteData(municipalityId, startDate, endDate)
                                showError = false
                            } else {
                                showError = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B66FF))
                    ) {
                        Text("Generar Reporte", fontWeight = FontWeight.Bold)
                    }
                }
            }

            reportData?.let { data ->
                // --- RESUMEN GENERAL ---
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Resumen General", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        
                        ReportRow(label = "Total de sesiones", value = data["totalSessions"].toString())
                        ReportRow(label = "Ingresos totales", value = "₡${String.format(Locale.getDefault(), "%,d", data["totalIncome"])}", isCurrency = true)
                        ReportRow(label = "Multas registradas", value = data["totalFines"].toString(), isFines = true)
                    }
                }

                // --- INGRESOS POR ZONA ---
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Ingresos por Zona", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Zona", fontSize = 12.sp, color = Color.Gray)
                            Text("Ingresos", fontSize = 12.sp, color = Color.Gray)
                        }
                        
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFFF5F5F5))

                        val zonesIncome = data["zonesIncome"] as? List<*>
                        zonesIncome?.forEach { item ->
                            val zone = item as? List<*>
                            if (zone != null && zone.size >= 2) {
                                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(zone[0].toString(), fontSize = 14.sp)
                                    Text(
                                        "₡${String.format(Locale.getDefault(), "%,d", zone[1])}",
                                        color = Color(0xFF4CAF50),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // --- BOTÓN PDF ---
                Button(
                    onClick = { /* Generar PDF */ },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF8F9FA))
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.List,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Descargar reporte PDF", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun DateInputField(label: String, value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            shape = RoundedCornerShape(8.dp),
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
            colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = Color(0xFFE0E0E0))
        )
    }
}

@Composable
fun ReportRow(label: String, value: String, isCurrency: Boolean = false, isFines: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Color.Gray, fontSize = 14.sp)
        Text(
            text = value,
            fontWeight = FontWeight.Bold,
            fontSize = if (isCurrency) 18.sp else 16.sp,
            color = if (isCurrency) Color(0xFF4CAF50) else if (isFines) Color.Red else Color.Black
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ReportesAdminPreview() {
    EParkTheme {
        ReportesAdminScreen(rememberNavController(), userId = 1, municipalityId = 1)
    }
}
