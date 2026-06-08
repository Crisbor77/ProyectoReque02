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
import com.example.epark.models.VehiculoDTO
import com.example.epark.ui.theme.EParkTheme
import com.example.epark.utils.ValidationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddVehicleScreen(navController: NavController, userId: Int) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var plate by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    val isPlateValid = ValidationHelper.esPlacaValida(plate)

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Agregar Vehículo", color = Color.White, fontWeight = FontWeight.Bold) },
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
            Text("Detalles del Vehículo", fontSize = 18.sp, fontWeight = FontWeight.Bold)

            OutlinedTextField(
                value = plate,
                onValueChange = {
                    plate = it.uppercase()
                    showError = false
                },
                label = { Text("Número de placa") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                isError = (showError && plate.isEmpty()) || (plate.isNotEmpty() && !isPlateValid),
                singleLine = true,
                supportingText = {
                    if (plate.isNotEmpty() && !isPlateValid) {
                        Text("Formato de placa inválido (4-7 caracteres alfanuméricos)")
                    }
                }
            )

            OutlinedTextField(
                value = model,
                onValueChange = {
                    model = it
                    showError = false
                },
                label = { Text("Modelo/Marca") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                isError = showError && model.trim().isEmpty(),
                singleLine = true
            )

            if (showError && (plate.isEmpty() || model.isEmpty())) {
                Text(
                    text = "Por favor completa todos los campos correctamente",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    if (!ValidationHelper.esPlacaValida(plate) || model.trim().isEmpty()) {
                        showError = true
                        return@Button
                    }
                    isSaving = true
                    val vehiculo = VehiculoDTO(
                        numeroPlaca = plate.trim(),
                        marca = model.trim(),
                        modelo = model.trim(),
                        idUsuario = userId
                    )
                    scope.launch(Dispatchers.IO) {
                        try {
                            val response = RetrofitClient.apiService.registrarVehiculo(vehiculo)
                            launch(Dispatchers.Main) {
                                isSaving = false
                                if (response.isSuccessful) {
                                    Toast.makeText(context, "Vehículo registrado con éxito", Toast.LENGTH_SHORT).show()
                                    navController.popBackStack()
                                } else {
                                    Toast.makeText(context, "Error al registrar vehículo", Toast.LENGTH_SHORT).show()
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
                enabled = isPlateValid && model.trim().isNotEmpty() && !isSaving,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B66FF))
            ) {
                if (isSaving) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("Confirmar y Guardar", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AddVehicleScreenPreview() {
    EParkTheme {
        AddVehicleScreen(navController = rememberNavController(), userId = 1)
    }
}
