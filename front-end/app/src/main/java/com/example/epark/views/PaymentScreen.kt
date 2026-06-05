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
import kotlinx.coroutines.launch

/**
 * Función para obtener los métodos de pago del usuario.
 * Simula la consulta al backend.
 * Orden: [ID, Tipo (Visa/Mastercard), Últimos 4 dígitos, Vencimiento]
 */
fun getPaymentMethods(userId: Int): List<List<Any>> {
    // Simulación de obtención de datos para el usuario específico
    println("Consultando métodos de pago para el usuario: $userId")
    return listOf(
        listOf(1, "Visa", "4532", "12/27"),
        listOf(2, "Mastercard", "8921", "09/26")
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(
    navController: NavController,
    userId: Int,
    amount: String,
    description: String
) {
    val paymentMethods = remember(userId) { getPaymentMethods(userId) }
    var selectedMethodId by remember { mutableStateOf<Int?>(null) }
    
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Realizar Pago",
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
                .padding(24.dp)
        ) {
            // --- RESUMEN DEL CARGO ---
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "Resumen del Cargo",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Espacio", color = Color.Gray, fontSize = 14.sp)
                        Text(description, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                    }
                    
                    HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), color = Color(0xFFEEEEEE))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Total a pagar", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(
                            "₡$amount",
                            color = Color(0xFF3B66FF),
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // --- SELECCIÓN MÉTODO DE PAGO ---
            Text(
                "Método de pago",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(paymentMethods) { method ->
                    val id = method[0] as Int
                    val type = method[1] as String
                    val lastDigits = method[2] as String
                    val expiry = method[3] as String
                    val isSelected = selectedMethodId == id
                    
                    PaymentMethodItem(
                        type = type,
                        lastDigits = lastDigits,
                        expiry = expiry,
                        isSelected = isSelected,
                        onSelect = { selectedMethodId = id }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- BOTÓN CONFIRMAR ---
            Button(
                onClick = {
                    scope.launch {
                        snackbarHostState.showSnackbar("Pago realizado con éxito")
                        kotlinx.coroutines.delay(1500)
                        navController.navigate("main_conductor/$userId") {
                            popUpTo("main_conductor/$userId") { inclusive = true }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                enabled = selectedMethodId != null,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B66FF)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    "Confirmar Pago de ₡$amount",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun PaymentMethodItem(
    type: String,
    lastDigits: String,
    expiry: String,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val borderColor = if (isSelected) Color(0xFF3B66FF) else Color(0xFFE0E0E0)
    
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
                    .size(48.dp)
                    .background(Color(0xFFBBDEFB), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                // Se usa el icono Check ya que Wallet no está en la librería core
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color(0xFF1976D2)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column {
                Text(
                    "$type terminada en $lastDigits",
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp
                )
                Text(
                    "Vence $expiry",
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PaymentScreenPreview() {
    EParkTheme {
        PaymentScreen(
            navController = rememberNavController(),
            userId = 1,
            amount = "1,120",
            description = "#1234 - Zona centro"
        )
    }
}
