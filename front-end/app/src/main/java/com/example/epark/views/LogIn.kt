package com.example.epark.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController

data class AuthResponse(val type: Int, val id: String)

fun existUser(email: String, password: String): AuthResponse {
    return if (email == "hola@123" && password == "1234") {
        AuthResponse(2, "ADMIN_001")
    } else if (email.isNotEmpty() && password.isNotEmpty()) {
        AuthResponse(1, "USER_789")
    } else {
        AuthResponse(0, "")
    }
}

@Composable
fun LogInScreen(navController: NavController) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showIdError by remember { mutableStateOf(false) }

    // --- OVERLAY DE ERROR ---
    if (showIdError) {
        AlertDialog(
            onDismissRequest = { showIdError = false },
            confirmButton = {
                TextButton(onClick = { showIdError = false }) {
                    Text("Reintentar", fontWeight = FontWeight.Bold)
                }
            },
            title = { Text("Error de Acceso") },
            text = { Text("El correo o la contraseña son incorrectos. Por favor, verifique sus datos.") }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF3B66FF)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
        ) {
            Text(text = "epark", color = Color.White, fontSize = 42.sp, fontWeight = FontWeight.ExtraBold)
            Text(text = "Sistema de Parqueo Inteligente", color = Color.White, fontSize = 16.sp, modifier = Modifier.padding(bottom = 40.dp))

            Card(
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(28.dp), horizontalAlignment = Alignment.Start) {
                    Text(text = "Iniciar Sesión", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color.Black, modifier = Modifier.padding(bottom = 20.dp))

                    Text(text = "Correo electrónico", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.Black)
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        placeholder = { Text("ejemplo@gmail.com", color = Color.LightGray) },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(text = "Contraseña", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.Black)
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        placeholder = { Text("**********", color = Color.LightGray) },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = { 
                            val auth = existUser(email, password)
                            when (auth.type) {
                                1 -> navController.navigate("main_conductor/${auth.id}")
                                2 -> navController.navigate("main_admin")
                                else -> showIdError = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = "Ingresar", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        Text(text = "¿No tienes cuenta? ", fontSize = 13.sp, color = Color.Gray)
                        TextButton(onClick = { navController.navigate("registro") }) {
                            Text(text = "Registrate", fontSize = 13.sp, color = Color(0xFF1976D2), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LogInScreenPreview() {
    LogInScreen(navController = rememberNavController())
}
