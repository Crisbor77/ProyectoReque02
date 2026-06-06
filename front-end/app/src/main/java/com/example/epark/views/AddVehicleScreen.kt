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
import com.example.epark.ui.theme.EParkTheme
import com.example.epark.utils.ValidationHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddVehicleScreen(navController: NavController, userId: Int) {
    val context = LocalContext.current
    var plate by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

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
                    if (ValidationHelper.esPlacaValida(plate) && model.trim().isNotEmpty()) {
                        // Aquí se llamaría al backend vía Retrofit
                        println("Vehículo válido para usuario $userId: $plate, $model")
                        Toast.makeText(context, "Vehículo registrado con éxito", Toast.LENGTH_SHORT).show()
                        navController.popBackStack()
                    } else {
                        showError = true
                        Toast.makeText(context, "Por favor revisa los datos", Toast.LENGTH_SHORT).show()
                    }
                },
                enabled = isPlateValid && model.trim().isNotEmpty(),
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B66FF))
            ) {
                Text("Confirmar y Guardar", fontSize = 18.sp, fontWeight = FontWeight.Bold)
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
