package com.example.epark.views

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.epark.api.RetrofitClient
import com.example.epark.models.MultaDTO
import com.example.epark.ui.theme.EParkTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinesScreen(navController: NavController, userId: Int) {
    val scope = rememberCoroutineScope()

    var fines by remember { mutableStateOf<List<MultaDTO>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(userId) {
        scope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitClient.apiService.getMultas(userId)
                launch(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        fines = response.body() ?: emptyList()
                    } else {
                        errorMsg = "Error al cargar multas"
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

    val totalPending = fines.sumOf { it.monto }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Mis multas",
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
                    containerColor = Color(0xFFFF2E2E)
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
            when {
                isLoading -> Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator() }

                errorMsg != null -> Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) { Text(errorMsg ?: "", color = Color.Red) }

                fines.isEmpty() -> Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) { Text("No tienes multas pendientes", color = Color.Gray) }

                else -> LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    items(fines) { fine ->
                        val fechaHora = fine.fechaHora ?: ""
                        val date = if (fechaHora.length >= 10) fechaHora.substring(0, 10) else fechaHora
                        val time = if (fechaHora.length >= 16) fechaHora.substring(11, 16) else ""
                        val montoStr = String.format("%.0f", fine.monto)

                        FineItem(
                            id = fine.multaId ?: 0,
                            space = "#${fine.numeroEspacio ?: "-"}",
                            zone = "Placa: ${fine.numeroPlaca ?: "-"}",
                            municipality = fine.estado ?: "Pendiente",
                            date = date,
                            time = time,
                            amount = montoStr,
                            onPayClick = {
                                val multaId = fine.multaId ?: return@FineItem
                                val description = URLEncoder.encode(
                                    "Multa #$multaId - Espacio #${fine.numeroEspacio}",
                                    StandardCharsets.UTF_8.toString()
                                )
                                navController.navigate("payment/$userId/$montoStr/$description/Multa/$multaId")
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Footer con Total Pendiente
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFEEEEEE), RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Total pendiente", color = Color.Gray, fontSize = 14.sp)
                        Text(
                            "₡${String.format(Locale.getDefault(), "%,.0f", totalPending)}",
                            color = Color(0xFFFF2E2E),
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FinesScreenPreview() {
    EParkTheme {
        FinesScreen(navController = rememberNavController(), userId = 1)
    }
}
