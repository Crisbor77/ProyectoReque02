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
import com.example.epark.ui.theme.EParkTheme

/**
 * Función para validar los datos del perfil (Reutilizada de Registro).
 */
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

/**
 * Simulación de obtención de datos del perfil.
 */
fun getUserProfileData(userId: Int): List<String> {
    println("Cargando perfil para el usuario: $userId")
    return listOf("Jaime", "Solano", "Soto", "123456789", "ejemplo@gmail.com", "********")
}

/**
 * Función para obtener los vehículos del usuario.
 */
fun getUserVehicles(userId: Int): List<List<Any>> {
    return listOf(
        listOf(1, "ABC-123", "Toyota Corolla")
    )
}

/**
 * Función para obtener los métodos de pago del usuario.
 */
fun getUserPaymentMethods(userId: Int): List<List<Any>> {
    return listOf(
        listOf(1, "Visa", "4532", "12/27")
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController, userId: Int) {
    val initialData = remember(userId) { getUserProfileData(userId) }
    
    var name by remember { mutableStateOf(initialData[0]) }
    var lastName1 by remember { mutableStateOf(initialData[1]) }
    var lastName2 by remember { mutableStateOf(initialData[2]) }
    var idNumber by remember { mutableStateOf(initialData[3]) }
    var email by remember { mutableStateOf(initialData[4]) }
    var password by remember { mutableStateOf(initialData[5]) }

    val vehicles = remember { mutableStateListOf(*getUserVehicles(userId).toTypedArray()) }
    val paymentMethods = remember { mutableStateListOf(*getUserPaymentMethods(userId).toTypedArray()) }

    var showDeleteDialog by remember { mutableStateOf(false) }
    var itemToDelete by remember { mutableStateOf<Pair<String, Int>?>(null) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Confirmar eliminación") },
            text = { Text("¿Estás seguro de que deseas eliminar este ${if (itemToDelete?.first == "vehicle") "vehículo" else "método de pago"}?") },
            confirmButton = {
                TextButton(onClick = {
                    itemToDelete?.let { (type, id) ->
                        if (type == "vehicle") {
                            vehicles.removeAll { it[0] == id }
                        } else {
                            paymentMethods.removeAll { it[0] == id }
                        }
                    }
                    showDeleteDialog = false
                }) {
                    Text("Eliminar", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF8F9FA))
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // --- INFORMACIÓN PERSONAL ---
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
                        if (validateProfileData(name, lastName1, lastName2, idNumber, email, password)) {
                            println("Datos actualizados correctamente")
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(40.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B66FF))
                ) {
                    Text("Guardar cambios", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }

            // --- MIS VEHÍCULOS ---
            ProfileCard(
                title = "Mis Vehículos",
                onAddClick = { navController.navigate("add_vehicle/$userId") }
            ) {
                vehicles.forEach { vehicle ->
                    VehicleItem(
                        plate = vehicle[1].toString(),
                        model = vehicle[2].toString(),
                        onDelete = {
                            itemToDelete = "vehicle" to (vehicle[0] as Int)
                            showDeleteDialog = true
                        }
                    )
                }
            }

            // --- MÉTODOS DE PAGO ---
            ProfileCard(
                title = "Metodos de Pago",
                onAddClick = { navController.navigate("add_payment_method/$userId") }
            ) {
                paymentMethods.forEach { method ->
                    PaymentMethodItem(
                        type = method[1].toString(),
                        lastDigits = method[2].toString(),
                        expiry = method[3].toString(),
                        onDelete = {
                            itemToDelete = "payment" to (method[0] as Int)
                            showDeleteDialog = true
                        }
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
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
