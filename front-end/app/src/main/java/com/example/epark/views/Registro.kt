package com.example.epark.views

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.epark.api.RetrofitClient
import com.example.epark.models.ConductorDTO
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// --- FUNCIONES DE LÓGICA ---
fun validateData(name: String, ln1: String, ln2: String, id: String, email: String, pass: String): Boolean {
    val isNameValid = name.trim().isNotEmpty() && ln1.trim().isNotEmpty() && ln2.trim().isNotEmpty()
    val isIdValid = id.trim().length == 9
    val isEmailValid = email.contains("@") && email.substringBefore("@").isNotEmpty() && email.substringAfter("@").isNotEmpty()

    val hasUpper = pass.any { it.isUpperCase() }
    val hasLower = pass.any { it.isLowerCase() }
    val hasDigit = pass.any { it.isDigit() }
    val hasSpecial = pass.any { !it.isLetterOrDigit() }
    val isPassValid = hasUpper && hasLower && hasDigit && hasSpecial && pass.length >= 8

    return isNameValid && isIdValid && isEmailValid && isPassValid
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroScreen(navController: NavController) {
    var name by remember { mutableStateOf("") }
    var lastName1 by remember { mutableStateOf("") }
    var lastName2 by remember { mutableStateOf("") }
    var idNumber by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    var showSuccessDialog by remember { mutableStateOf(false) }
    var showErrorDialog by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope() // ESENCIAL PARA LA API
    val scrollState = rememberScrollState()

    // --- OVERLAY DE ÉXITO ---
    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { },
            confirmButton = {
                TextButton(onClick = {
                    showSuccessDialog = false
                    navController.navigate("login") { popUpTo("registro") { inclusive = true } }
                }) { Text("Aceptar", fontWeight = FontWeight.Bold) }
            },
            title = { Text("Registro Exitoso") },
            text = { Text("Cuenta creada correctamente.") }
        )
    }

    // --- OVERLAY DE ERROR ---
    if (showErrorDialog) {
        AlertDialog(
            onDismissRequest = { showErrorDialog = false },
            confirmButton = {
                TextButton(onClick = { showErrorDialog = false }) { Text("Reintentar") }
            },
            title = { Text("Error de Registro") },
            text = { Text("No se pudo completar el registro. Verifica los datos o el correo.") }
        )
    }

    Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
        Box(modifier = Modifier.fillMaxWidth().height(110.dp).background(Color(0xFF3B66FF)), contentAlignment = Alignment.BottomStart) {
            Row(modifier = Modifier.padding(start = 8.dp, bottom = 16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, "Regresar", tint = Color.White, modifier = Modifier.size(32.dp))
                }
                Text("Crear cuenta", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
            }
        }

        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp).verticalScroll(scrollState)) {
            Spacer(modifier = Modifier.height(24.dp))
            RegisterField("Nombre", name, { name = it }, "Jaime")
            RegisterField("1° apellido", lastName1, { lastName1 = it }, "Solano")
            RegisterField("2° apellido", lastName2, { lastName2 = it }, "Soto")
            RegisterField("Número de cédula", idNumber, { idNumber = it }, "123456789", helperText = "Debe incluir los 0 para 9 dígitos")
            RegisterField("Correo electrónico", email, { email = it }, "ejemplo@gmail.com")
            RegisterField("Contraseña", password, { password = it }, "**********", isPassword = true, helperText = "Mín 8 caracteres, mayúscula, número y símbolo")

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    if (validateData(name, lastName1, lastName2, idNumber, email, password)) {
                        scope.launch(Dispatchers.IO) {
                            try {
                                // CORRECCIÓN: Uso de parámetros nombrados para evitar el error de tipos
                                val nuevoConductor = ConductorDTO(
                                    nombre = name,
                                    apellido1 = lastName1,
                                    apellido2 = lastName2,
                                    cedula = idNumber,
                                    correo = email,
                                    contrasena = password
                                )
                                val response = RetrofitClient.apiService.registrar(nuevoConductor)

                                if (response.isSuccessful) {
                                    launch(Dispatchers.Main) { showSuccessDialog = true }
                                } else {
                                    val errorMsg = response.errorBody()?.string()
                                    Log.e("REGISTRO_DEBUG", "Error servidor: ${response.code()}, $errorMsg")
                                    launch(Dispatchers.Main) { showErrorDialog = true }
                                }
                            } catch (e: Exception) {
                                Log.e("REGISTRO_DEBUG", "Error conexión: ${e.message}")
                                launch(Dispatchers.Main) { showErrorDialog = true }
                            }
                        }
                    } else {
                        showErrorDialog = true
                    }
                },
                modifier = Modifier.fillMaxWidth().height(60.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Registrarse", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun RegisterField(label: String, value: String, onValueChange: (String) -> Unit, placeholder: String, isPassword: Boolean = false, helperText: String? = null) {
    Column(modifier = Modifier.padding(vertical = 10.dp)) {
        Text(text = label, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black, modifier = Modifier.padding(bottom = 4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = Color.LightGray) },
            visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = Color(0xFFE0E0E0), focusedBorderColor = Color(0xFF3B66FF)),
            singleLine = true
        )
        if (helperText != null) {
            Text(text = helperText, fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(start = 4.dp, top = 4.dp))
        }
    }
}