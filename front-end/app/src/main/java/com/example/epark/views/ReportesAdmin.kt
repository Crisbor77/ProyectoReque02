package com.example.epark.views

import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.epark.api.RetrofitClient
import com.example.epark.models.ReporteFiltroDTO
import com.example.epark.models.ReporteResumenDTO
import com.example.epark.models.ReporteZonaDTO
import com.example.epark.ui.theme.EParkTheme
import com.example.epark.utils.PdfHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

fun validateDates(start: String, end: String): Boolean {
    if (start.isEmpty() || end.isEmpty()) return false
    return try {
        val fmt = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        fmt.isLenient = false
        val startParsed = fmt.parse(start)
        val endParsed = fmt.parse(end)
        startParsed != null && endParsed != null && !startParsed.after(endParsed)
    } catch (e: Exception) {
        false
    }
}

private fun convertToIso(ddMmYyyy: String): String? {
    return try {
        val parts = ddMmYyyy.trim().split("/")
        if (parts.size != 3) return null
        "${parts[2]}-${parts[1].padStart(2, '0')}-${parts[0].padStart(2, '0')}T00:00:00"
    } catch (e: Exception) {
        null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportesAdminScreen(navController: NavController, userId: Int, municipalityId: Int) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var startDate by remember { mutableStateOf("01/04/2026") }
    var endDate by remember { mutableStateOf("30/12/2026") }
    var resumen by remember { mutableStateOf<ReporteResumenDTO?>(null) }
    var zonasReporte by remember { mutableStateOf<List<ReporteZonaDTO>>(emptyList()) }
    var showError by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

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
                        DateInputField(
                            label = "Inicio:",
                            value = startDate,
                            onValueChange = { startDate = it },
                            modifier = Modifier.weight(1f)
                        )
                        DateInputField(
                            label = "Final:",
                            value = endDate,
                            onValueChange = { endDate = it },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (showError) {
                        Text(
                            "Formato DD/MM/YYYY. La fecha inicio debe ser anterior a la final.",
                            color = Color.Red,
                            fontSize = 12.sp
                        )
                    }
                    if (errorMsg != null) {
                        Text(errorMsg ?: "", color = Color.Red, fontSize = 12.sp)
                    }

                    Button(
                        onClick = {
                            if (!validateDates(startDate, endDate)) {
                                showError = true
                                return@Button
                            }
                            showError = false
                            errorMsg = null
                            val startIso = convertToIso(startDate) ?: return@Button
                            val endIso = convertToIso(endDate) ?: return@Button
                            isLoading = true
                            scope.launch(Dispatchers.IO) {
                                try {
                                    val filtro = ReporteFiltroDTO(
                                        administradorId = municipalityId,
                                        fechaInicio = startIso,
                                        fechaFin = endIso
                                    )
                                    val resumenDeferred = async { RetrofitClient.apiService.getReporteResumen(filtro) }
                                    val zonasDeferred = async { RetrofitClient.apiService.getReporteZonas(filtro) }

                                    val resumenResp = resumenDeferred.await()
                                    val zonasResp = zonasDeferred.await()

                                    launch(Dispatchers.Main) {
                                        isLoading = false
                                        if (resumenResp.isSuccessful && zonasResp.isSuccessful) {
                                            resumen = resumenResp.body()
                                            zonasReporte = zonasResp.body() ?: emptyList()
                                        } else {
                                            errorMsg = "Error al generar reporte (${resumenResp.code()})"
                                        }
                                    }
                                } catch (e: Exception) {
                                    launch(Dispatchers.Main) {
                                        isLoading = false
                                        errorMsg = "Sin conexión al servidor"
                                    }
                                }
                            }
                        },
                        enabled = !isLoading,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B66FF))
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp))
                        } else {
                            Text("Generar Reporte", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            resumen?.let { data ->
                // --- RESUMEN GENERAL ---
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Resumen General", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                        ReportRow(
                            label = "Total de sesiones",
                            value = data.totalSesiones.toString()
                        )
                        ReportRow(
                            label = "Ingresos totales",
                            value = "₡${String.format(Locale.getDefault(), "%,.0f", data.totalIngresos)}",
                            isCurrency = true
                        )
                        ReportRow(
                            label = "Multas registradas",
                            value = data.totalMultas.toString(),
                            isFines = true
                        )
                    }
                }

                // --- INGRESOS POR ZONA ---
                if (zonasReporte.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text("Ingresos por Zona", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Zona", fontSize = 12.sp, color = Color.Gray)
                                Text("Sesiones / Ingresos", fontSize = 12.sp, color = Color.Gray)
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFFF5F5F5))

                            zonasReporte.forEach { zona ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(zona.nombreZona, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                        Text("${zona.totalSesiones} sesiones", fontSize = 12.sp, color = Color.Gray)
                                    }
                                    Text(
                                        "₡${String.format(Locale.getDefault(), "%,.0f", zona.ingresosPorZona)}",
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
                    onClick = {
                        val capturedResumen = resumen ?: return@Button
                        val pdfLines = buildList {
                            add("Período: $startDate - $endDate")
                            add("")
                            add("RESUMEN GENERAL")
                            add("Total sesiones: ${capturedResumen.totalSesiones}")
                            add("Ingresos totales: ₡${String.format(Locale.getDefault(), "%,.0f", capturedResumen.totalIngresos)}")
                            add("Multas registradas: ${capturedResumen.totalMultas}")
                            if (zonasReporte.isNotEmpty()) {
                                add("")
                                add("INGRESOS POR ZONA")
                                zonasReporte.forEach { zona ->
                                    add("${zona.nombreZona}: ₡${String.format(Locale.getDefault(), "%,.0f", zona.ingresosPorZona)} (${zona.totalSesiones} ses.)")
                                }
                            }
                        }
                        val uri = PdfHelper.generateAndSavePdf(context, "Reporte_E-Park", pdfLines)
                        if (uri != null) {
                            Toast.makeText(context, "PDF guardado en Descargas", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Error al generar PDF", Toast.LENGTH_SHORT).show()
                        }
                    },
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
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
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
