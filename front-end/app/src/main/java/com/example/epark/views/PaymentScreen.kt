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
import com.example.epark.api.RetrofitClient
import com.example.epark.models.PagoDTO
import com.example.epark.models.TarjetaDTO
import com.example.epark.ui.theme.EParkTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(
    navController: NavController,
    userId: Int,
    amount: String,
    description: String,
    referenceType: String = "Sesion",
    referenceId: Int = 0
) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var cards by remember { mutableStateOf<List<TarjetaDTO>>(emptyList()) }
    var isLoadingCards by remember { mutableStateOf(true) }
    var selectedCard by remember { mutableStateOf<TarjetaDTO?>(null) }
    var isPaying by remember { mutableStateOf(false) }

    LaunchedEffect(userId) {
        scope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitClient.apiService.getTarjetasUsuario(userId)
                launch(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        cards = response.body() ?: emptyList()
                    } else {
                        snackbarHostState.showSnackbar("Error al cargar métodos de pago")
                    }
                    isLoadingCards = false
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    snackbarHostState.showSnackbar("Sin conexión al servidor")
                    isLoadingCards = false
                }
            }
        }
    }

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
                        Text("Detalle", color = Color.Gray, fontSize = 14.sp)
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

            Text(
                "Método de pago",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            when {
                isLoadingCards -> Box(
                    modifier = Modifier.fillMaxWidth().height(80.dp),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator() }

                cards.isEmpty() -> Text(
                    "No tienes tarjetas registradas. Agrega una en tu perfil.",
                    fontSize = 13.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                else -> LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(cards) { card ->
                        CardSelectionItem(
                            card = card,
                            isSelected = selectedCard?.id == card.id,
                            onSelect = { selectedCard = card }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val card = selectedCard ?: return@Button
                    val monto = amount.toDoubleOrNull() ?: return@Button
                    isPaying = true
                    scope.launch(Dispatchers.IO) {
                        try {
                            val pago = PagoDTO(
                                usuarioConductorId = userId,
                                tipoReferencia = referenceType,
                                referenciaId = referenceId,
                                monto = monto,
                                metodoPago = "Credito"
                            )
                            val response = RetrofitClient.apiService.realizarPago(pago)
                            launch(Dispatchers.Main) {
                                isPaying = false
                                if (response.isSuccessful) {
                                    navController.navigate("main_conductor/$userId") {
                                        popUpTo("main_conductor/$userId") { inclusive = true }
                                    }
                                } else {
                                    snackbarHostState.showSnackbar("Error al procesar el pago")
                                }
                            }
                        } catch (e: Exception) {
                            launch(Dispatchers.Main) {
                                isPaying = false
                                snackbarHostState.showSnackbar("Sin conexión al servidor")
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                enabled = selectedCard != null && !isPaying && cards.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B66FF)),
                shape = RoundedCornerShape(16.dp)
            ) {
                if (isPaying) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(28.dp))
                } else {
                    Text(
                        "Confirmar Pago de ₡$amount",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun CardSelectionItem(card: TarjetaDTO, isSelected: Boolean, onSelect: () -> Unit) {
    val borderColor = if (isSelected) Color(0xFF3B66FF) else Color(0xFFE0E0E0)
    val lastDigits = card.numero.takeLast(4)
    val cardType = when {
        card.numero.startsWith("4") -> "Visa"
        card.numero.startsWith("5") -> "Mastercard"
        else -> "Tarjeta"
    }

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
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color(0xFF1976D2)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    "$cardType terminada en $lastDigits",
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp
                )
                Text(
                    "Vence ${card.fechaExpiracion}",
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
            amount = "1120",
            description = "Espacio #1234",
            referenceType = "Sesion",
            referenceId = 1
        )
    }
}
