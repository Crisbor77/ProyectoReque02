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
import java.util.Locale

/**
 * Función para obtener las multas del usuario.
 * Simula la consulta al backend devolviendo una lista de listas.
 * Orden: [ID, Espacio, Zona, Municipalidad, Fecha, Hora, Monto]
 */
fun getFinesData(userId: Int): List<List<Any>> {
    // Simulación de datos
    return listOf(
        listOf(1, "#1234", "Zona centro", "San José", "2026-04-25", "14:30", "5000"),
        listOf(2, "#5678", "Zona centro", "San José", "2026-04-20", "10:35", "5000")
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinesScreen(navController: NavController, userId: Int) {
    val fines = remember(userId) { getFinesData(userId) }
    
    val totalPending = fines.sumOf { (it[6] as String).toInt() }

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
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                items(fines) { fine ->
                    val id = fine[0] as Int
                    val space = fine[1] as String
                    val zone = fine[2] as String
                    val municipality = fine[3] as String
                    val date = fine[4] as String
                    val time = fine[5] as String
                    val amount = fine[6] as String
                    
                    FineItem(
                        id = id,
                        space = space,
                        zone = zone,
                        municipality = municipality,
                        date = date,
                        time = time,
                        amount = amount,
                        onPayClick = {
                            val description = URLEncoder.encode("Infracción $id en $space - $zone ($municipality)", StandardCharsets.UTF_8.toString())
                            navController.navigate("payment/$userId/$amount/$description")
                        }
                    )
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
                            "₡${String.format(Locale.getDefault(), "%,d", totalPending)}",
                            color = Color(0xFFFF2E2E),
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp
                        )
                    }
                    Button(
                        onClick = {
                            val amountStr = totalPending.toString()
                            val description = URLEncoder.encode("Pago total de multas", StandardCharsets.UTF_8.toString())
                            navController.navigate("payment/$userId/$amountStr/$description")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF2E2E)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Pagar todo", fontWeight = FontWeight.Bold)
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
