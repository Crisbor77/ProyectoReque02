package com.example.epark.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Info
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
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/**
 * Función para obtener los datos de la sesión activa del usuario.
 * Simula la consulta al backend devolviendo una lista de valores.
 * Orden: [Tiempo, Costo Actual, Tarifa, Espacio, Zona, Municipalidad, Vehículo, Hora Inicio]
 */
fun getActiveSessionInfo(userId: Int): List<String> {
    return listOf(
        "01:24:12", // Tiempo
        "1120",     // Costo Actual (Solo número para facilitar paso de parámetros)
        "800",      // Tarifa/hora
        "#1234",    // Espacio
        "Zona centro", // Zona
        "San Jose",    // Municipalidad
        "ABC-123",     // Vehículo
        "09:30 AM"     // Hora de inicio
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveSessionScreen(navController: NavController, userId: Int) {
    val sessionInfo = remember(userId) { getActiveSessionInfo(userId) }

    Scaffold(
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
        Column(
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
                        text = sessionInfo[0], // Tiempo
                        color = Color.White,
                        fontSize = 64.sp,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Tarjeta de Costos dentro del header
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
                                Text("₡${sessionInfo[1]}", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Tarifa/hora", color = Color.White.copy(alpha = 0.9f), fontSize = 14.sp)
                                Text("₡${sessionInfo[2]}", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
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
                // Card de Detalles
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
                        
                        SessionDetailItem("Espacio", sessionInfo[3])
                        SessionDetailItem("Zona", sessionInfo[4])
                        SessionDetailItem("Municipalidad", sessionInfo[5])
                        SessionDetailItem("Vehículo", sessionInfo[6])
                        SessionDetailItem("Hora de inicio", sessionInfo[7])
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Alerta Amarilla/Verde clara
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

                // Botón Finalizar y navegar a Pago
                Button(
                    onClick = { 
                        val amount = sessionInfo[1]
                        val description = URLEncoder.encode("Espacio ${sessionInfo[3]} - ${sessionInfo[4]} (${sessionInfo[5]})", StandardCharsets.UTF_8.toString())
                        navController.navigate("payment/$userId/$amount/$description")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                    shape = RoundedCornerShape(16.dp)
                ) {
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
