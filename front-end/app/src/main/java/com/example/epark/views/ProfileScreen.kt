package com.example.epark.views

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.epark.api.RetrofitClient
import com.example.epark.models.ConductorDTO
import com.example.epark.models.TarjetaDTO
import com.example.epark.models.VehiculoDTO
import com.example.epark.ui.theme.EParkTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

fun validateProfileData(name: String, ln1: String, ln2: String, id: String, email: String, pass: String): Boolean {
    val isNameValid = name.trim().isNotEmpty() && ln1.trim().isNotEmpty() && ln2.trim().isNotEmpty()
    val isIdValid = id.trim().length == 9
    val isEmailValid = email.contains("@") && email.substringBefore("@").isNotEmpty() && email.substringAfter("@").isNotEmpty()

    if (pass == "********") return isNameValid && isIdValid && isEmailValid

    val hasUpper = pass.any { it.isUpperCase() }
    val hasLower = pass.any { it.isLowerCase() }
    val hasDigit = pass.any { it.isDigit() }
    val hasSpecial = pass.any { !it.isLetterOrDigit() }
    val isPassValid = hasUpper && hasLower && hasDigit && hasSpecial && pass.length >= 8

    return isNameValid && isIdValid && isEmailValid && isPassValid
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController, userId: Int) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var name by remember { mutableStateOf("") }
    var lastName1 by remember { mutableStateOf("") }
    var lastName2 by remember { mutableStateOf("") }
    var idNumber by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("********") }
    var isLoadingProfile by remember { mutableStateOf(true) }

    val vehicles = remember { mutableStateListOf<VehiculoDTO>() }
    val paymentMethods = remember { mutableStateListOf<TarjetaDTO>() }

    var vehicleToDelete by remember { mutableStateOf<VehiculoDTO?>(null) }
    var cardToDelete by remember { mutableStateOf<TarjetaDTO?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    // Load profile, vehicles and cards
    LaunchedEffect(userId) {
        scope.launch(Dispatchers.IO) {
            try {
                val perfilResp = RetrofitClient.apiService.getPerfil(userId)
                launch(Dispatchers.Main) {
                    perfilResp.body()?.let { perfil ->
                        name = perfil.nombre
                        lastName1 = perfil.apellido1
                        lastName2 = perfil.apellido2
                        idNumber = perfil.cedula
                        email = perfil.correo
                    }
                    isLoadingProfile = false
                }
            } catch (_: Exception) {
                launch(Dispatchers.Main) { isLoadingProfile = false }
            }
        }
        scope.launch(Dispatchers.IO) {
            try {
                val vehiculosResp = RetrofitClient.apiService.getVehiculos(userId)
                if (vehiculosResp.isSuccessful) {
                    launch(Dispatchers.Main) {
                        vehicles.clear()
                        vehicles.addAll(vehiculosResp.body() ?: emptyList())
                    }
                }
            } catch (_: Exception) {}
        }
        scope.launch(Dispatchers.IO) {
            try {
                val tarjetasResp = RetrofitClient.apiService.getTarjetasUsuario(userId)
                if (tarjetasResp.isSuccessful) {
                    launch(Dispatchers.Main) {
                        paymentMethods.clear()
                        paymentMethods.addAll(tarjetasResp.body() ?: emptyList())
                    }
                }
            } catch (_: Exception) {}
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Confirmar eliminación") },
            text = {
                Text("¿Estás seguro de que deseas eliminar este ${if (vehicleToDelete != null) "vehículo" else "método de pago"}?")
            },
            confirmButton = {
                TextButton(onClick = {
                    vehicleToDelete?.let { v ->
                        scope.launch(Dispatchers.IO) {
                            try {
                                RetrofitClient.apiService.eliminarVehiculo(v.numeroPlaca)
                                launch(Dispatchers.Main) { vehicles.remove(v) }
                            } catch (_: Exception) {}
                        }
                        vehicleToDelete = null
                    }
                    cardToDelete?.let { c ->
                        val cardId = c.id ?: run { cardToDelete = null; return@TextButton }
                        scope.launch(Dispatchers.IO) {
                            try {
                                RetrofitClient.apiService.eliminarTarjeta(cardId)
                                launch(Dispatchers.Main) { paymentMethods.remove(c) }
                            } catch (_: Exception) {}
                        }
                        cardToDelete = null
                    }
                    showDeleteDialog = false
                }) {
                    Text("Eliminar", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancelar") }
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Mi perfil", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color(0xFF3B66FF))
            )
        }
    ) { innerPadding ->
        if (isLoadingProfile) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(Color(0xFFF8F9FA))
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProfileCard(title = "Información Personal") {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(modifier = Modifier.weight(1f)) {
                            ProfileTextField(label = "Nombre", value = name, onValueChange = { name = it })
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            ProfileTextField(label = "1° Apellido", value = lastName1, onValueChange = { lastName1 = it })
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(modifier = Modifier.weight(1f)) {
                            ProfileTextField(label = "2° Apellido", value = lastName2, onValueChange = { lastName2 = it })
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            ProfileTextField(label = "Cédula", value = idNumber, onValueChange = { idNumber = it })
                        }
                    }
                    ProfileTextField(label = "Correo electrónico", value = email, onValueChange = { email = it })
                    ProfileTextField(label = "Contraseña", value = password, onValueChange = { password = it }, isPassword = true)

                    Spacer(modifier = Modifier.height(6.dp))

                    Button(
                        onClick = {
                            if (!validateProfileData(name, lastName1, lastName2, idNumber, email, password)) {
                                scope.launch { snackbarHostState.showSnackbar("Verifica los datos ingresados") }
                                return@Button
                            }
                            isSaving = true
                            val dto = ConductorDTO(
                                id = userId,
                                nombre = name.trim(),
                                apellido1 = lastName1.trim(),
                                apellido2 = lastName2.trim(),
                                cedula = idNumber.trim(),
                                correo = email.trim(),
                                contrasena = if (password == "********") null else password
                            )
                            scope.launch(Dispatchers.IO) {
                                try {
                                    val response = RetrofitClient.apiService.updatePerfil(userId, dto)
                                    launch(Dispatchers.Main) {
                                        isSaving = false
                                        if (response.isSuccessful) {
                                            snackbarHostState.showSnackbar("Perfil actualizado correctamente")
                                        } else {
                                            snackbarHostState.showSnackbar("Error al guardar cambios")
                                        }
                                    }
                                } catch (e: Exception) {
                                    launch(Dispatchers.Main) {
                                        isSaving = false
                                        snackbarHostState.showSnackbar("Sin conexión al servidor")
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(40.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B66FF)),
                        enabled = !isSaving
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                        } else {
                            Text("Guardar cambios", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }

                ProfileCard(
                    title = "Mis Vehículos",
                    onAddClick = { navController.navigate("add_vehicle/$userId") }
                ) {
                    vehicles.forEach { vehicle ->
                        VehicleItem(
                            plate = vehicle.numeroPlaca,
                            model = "${vehicle.marca} ${vehicle.modelo}",
                            onDelete = {
                                vehicleToDelete = vehicle
                                cardToDelete = null
                                showDeleteDialog = true
                            }
                        )
                    }
                    if (vehicles.isEmpty()) {
                        Text("Sin vehículos registrados", fontSize = 13.sp, color = Color.Gray, modifier = Modifier.padding(vertical = 4.dp))
                    }
                }

                ProfileCard(
                    title = "Métodos de Pago",
                    onAddClick = { navController.navigate("add_payment_method/$userId") }
                ) {
                    paymentMethods.forEach { card ->
                        PaymentMethodItem(
                            type = when {
                                card.numero.startsWith("4") -> "Visa"
                                card.numero.startsWith("5") -> "Mastercard"
                                else -> "Tarjeta"
                            },
                            lastDigits = card.numero.takeLast(4),
                            expiry = card.fechaExpiracion,
                            onDelete = {
                                cardToDelete = card
                                vehicleToDelete = null
                                showDeleteDialog = true
                            }
                        )
                    }
                    if (paymentMethods.isEmpty()) {
                        Text("Sin métodos de pago registrados", fontSize = 13.sp, color = Color.Gray, modifier = Modifier.padding(vertical = 4.dp))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun ProfileCard(
    title: String,
    onAddClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFFE0E0E0))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                if (onAddClick != null) {
                    Text(
                        "+ Agregar",
                        color = Color(0xFF3B66FF),
                        fontSize = 13.sp,
                        modifier = Modifier.clickable { onAddClick() }
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            content()
        }
    }
}

@Composable
fun ProfileTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    isPassword: Boolean = false
) {
    Column(modifier = Modifier.padding(vertical = 2.dp)) {
        Text(label, fontSize = 11.sp, color = Color.Gray)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(8.dp),
            singleLine = true,
            visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = Color(0xFFE0E0E0),
                focusedBorderColor = Color(0xFF3B66FF)
            ),
            textStyle = LocalTextStyle.current.copy(fontSize = 13.sp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    EParkTheme {
        ProfileScreen(navController = rememberNavController(), userId = 1)
    }
}
