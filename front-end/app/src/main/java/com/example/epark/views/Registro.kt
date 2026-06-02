package com.example.epark.views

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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController

// --- FUNCIONES DE LÓGICA ---

/**
 * Valida los datos del formulario de registro.
 * - Nombre y apellidos: mínimo 1 carácter.
 * - Cédula: exactamente 9 caracteres.
 * - Email: debe contener '@' con texto antes y después.
 * - Contraseña: Al menos una mayúscula, una minúscula, un número y un carácter especial.
 */
fun validateData(name: String, ln1: String, ln2: String, id: String, email: String, pass: String): Boolean {
    val isNameValid = name.trim().isNotEmpty() && ln1.trim().isNotEmpty() && ln2.trim().isNotEmpty()
    val isIdValid = id.trim().length == 9

    val isEmailValid = email.contains("@") &&
                       email.substringBefore("@").isNotEmpty() &&
                       email.substringAfter("@").isNotEmpty()

    val hasUpper = pass.any { it.isUpperCase() }
    val hasLower = pass.any { it.isLowerCase() }
    val hasDigit = pass.any { it.isDigit() }
    val hasSpecial = pass.any { !it.isLetterOrDigit() }
    val isPassValid = hasUpper && hasLower && hasDigit && hasSpecial

    return isNameValid && isIdValid && isEmailValid && isPassValid
}

fun sendVerificationEmail(name: String, ln1: String, ln2: String, id: String, email: String, pass: String) {
    // TODO Crear la funcion para enviar el correo de verificacion, en este agregar los datos para que el usuario los observe y pueda conocer si estan correctos o no
}

fun saveUserData(name: String, ln1: String, ln2: String, id: String, email: String, pass: String) {
    // TODO guardar los datos del usuario en la base de datos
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

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Cabecera Azul con Flecha de retroceso
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .background(Color(0xFF3B66FF)),
            contentAlignment = Alignment.BottomStart
        ) {
            Row(
                modifier = Modifier
                    .padding(start = 8.dp, bottom = 16.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Regresar",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Text(
                    text = "Crear cuenta",
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }

        // Formulario
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.Start
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // Campo Nombre
            RegisterField(label = "Nombre", value = name, onValueChange = { name = it }, placeholder = "Jaime")

            // Primer Apellido
            RegisterField(label = "1° apellido", value = lastName1, onValueChange = { lastName1 = it }, placeholder = "Solano")

            // Segundo Apellido
            RegisterField(label = "2° apellido", value = lastName2, onValueChange = { lastName2 = it }, placeholder = "Soto")

            // Número de cédula
            RegisterField(
                label = "Número de cédula",
                value = idNumber,
                onValueChange = { idNumber = it },
                placeholder = "1-234-567",
                helperText = "Debe incluir los 0s para completar 9 dígitos"
            )

            // Correo Electrónico
            RegisterField(label = "Correo electrónico", value = email, onValueChange = { email = it }, placeholder = "ejemplo@gmail.com")

            // Contraseña
            RegisterField(
                label = "Contraseña",
                value = password,
                onValueChange = { password = it },
                placeholder = "**********",
                isPassword = true,
                helperText = "Debe incluir mayúscula, minúscula, número y símbolo especial"
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Botón Registrarse
            Button(
                onClick = {
                    if (validateData(name, lastName1, lastName2, idNumber, email, password)) {
                        saveUserData(name, lastName1, lastName2, idNumber, email, password)
                        sendVerificationEmail(name, lastName1, lastName2, idNumber, email, password)
                        println("Registro exitoso: Validado y procesado.")
                    } else {
                        println("Error de validación: Verifique los campos.")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(text = "Registrarse", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }

            Text(
                text = "Se enviará un correo de verificación a tu dirección de email",
                fontSize = 12.sp,
                color = Color.Gray,
                modifier = Modifier
                    .padding(top = 12.dp)
                    .align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Enlace para volver al Login
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "¿Ya tienes cuenta? ", fontSize = 14.sp, color = Color.Gray)
                TextButton(onClick = { navController.navigate("login") }) {
                    Text(
                        text = "Inicia Sesión",
                        fontSize = 14.sp,
                        color = Color(0xFF1976D2),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun RegisterField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isPassword: Boolean = false,
    helperText: String? = null
) {
    Column(modifier = Modifier.padding(vertical = 10.dp)) {
        Text(
            text = label,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = Color.LightGray) },
            visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = Color(0xFFE0E0E0),
                focusedBorderColor = Color(0xFF3B66FF)
            ),
            singleLine = true
        )
        if (helperText != null) {
            Text(
                text = helperText,
                fontSize = 11.sp,
                color = Color.Gray,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RegistroScreenPreview() {
    RegistroScreen(navController = rememberNavController())
}
