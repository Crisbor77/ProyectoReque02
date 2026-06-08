package com.example.epark.views

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.example.epark.models.TarjetaDTO
import com.example.epark.ui.theme.EParkTheme
import com.example.epark.utils.ValidationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPaymentMethodScreen(navController: NavController, userId: Int) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var cardNumber by remember { mutableStateOf("") }
    var expiryDate by remember { mutableStateOf("") }
    var cvv by remember { mutableStateOf("") }
    var cardHolder by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Agregar Método de Pago", color = Color.White, fontWeight = FontWeight.Bold) },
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
                .background(Color.White)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Detalles de la Tarjeta", fontSize = 18.sp, fontWeight = FontWeight.Bold)

            OutlinedTextField(
                value = cardHolder,
                onValueChange = {
                    cardHolder = it
                    showError = false
                },
                label = { Text("Nombre del titular") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                isError = showError && cardHolder.trim().isEmpty(),
                singleLine = true
            )

            OutlinedTextField(
                value = cardNumber,
                onValueChange = {
                    if (it.length <= 8 && it.all { char -> char.isDigit() }) cardNumber = it
                    showError = false
                },
                label = { Text("Número de tarjeta (8 dígitos)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                isError = showError && !ValidationHelper.esTarjetaValida(cardNumber),
                singleLine = true
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = expiryDate,
                    onValueChange = {
                        if (it.length <= 5) expiryDate = it
                        showError = false
                    },
                    label = { Text("MM/YY") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    isError = showError && !ValidationHelper.esFechaValida(expiryDate),
                    singleLine = true
                )
                OutlinedTextField(
                    value = cvv,
                    onValueChange = {
                        if (it.length <= 4 && it.all { char -> char.isDigit() }) cvv = it
                        showError = false
                    },
                    label = { Text("CVC") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    isError = showError && !ValidationHelper.esCvcValido(cvv),
                    singleLine = true
                )
            }

            if (showError) {
                Text(
                    text = "Por favor verifica los datos de la tarjeta",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    val isValid = ValidationHelper.esTarjetaValida(cardNumber) &&
                            ValidationHelper.esFechaValida(expiryDate) &&
                            ValidationHelper.esCvcValido(cvv) &&
                            cardHolder.trim().isNotEmpty()
                    if (!isValid) {
                        showError = true
                        return@Button
                    }
                    isSaving = true
                    val tarjeta = TarjetaDTO(
                        numero = cardNumber,
                        fechaExpiracion = expiryDate,
                        cvv = cvv,
                        idUsuario = userId
                    )
                    scope.launch(Dispatchers.IO) {
                        try {
                            val response = RetrofitClient.apiService.registrarTarjeta(tarjeta)
                            launch(Dispatchers.Main) {
                                isSaving = false
                                if (response.isSuccessful) {
                                    Toast.makeText(context, "Tarjeta vinculada con éxito", Toast.LENGTH_SHORT).show()
                                    navController.popBackStack()
                                } else {
                                    Toast.makeText(context, "Error al vincular tarjeta", Toast.LENGTH_SHORT).show()
                                }
                            }
                        } catch (e: Exception) {
                            launch(Dispatchers.Main) {
                                isSaving = false
                                Toast.makeText(context, "Sin conexión al servidor", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                },
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B66FF))
            ) {
                if (isSaving) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("Vincular Tarjeta", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AddPaymentMethodScreenPreview() {
    EParkTheme {
        AddPaymentMethodScreen(navController = rememberNavController(), userId = 1)
    }
}
