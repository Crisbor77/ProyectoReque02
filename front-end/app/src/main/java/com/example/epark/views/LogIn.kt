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

/**
 * Función para verificar la existencia del usuario.
 * @return 0 si no existe, 1 si es conductor, 2 si es admin.
 */
fun existUser(email: String, password: String): Int {
    // Lógica de prueba solicitada
    if (email == "hola@123" && password == "1234") {
        return 2 // Admin
    } else if (email.isNotEmpty() && password.isNotEmpty()) {
        return 1 // Conductor
    }
    return 0 // No existe o campos vacíos
}

@Composable
fun LogInScreen(navController: NavController) {
    // Estados para capturar las entradas
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF3B66FF)), // Fondo azul vibrante de la imagen
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            // Encabezado
            Text(
                text = "epark",
                color = Color.White,
                fontSize = 42.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "Sistema de Parqueo Inteligente",
                color = Color.White,
                fontSize = 16.sp,
                modifier = Modifier.padding(bottom = 40.dp)
            )

            // Contenedor blanco (Card)
            Card(
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "Iniciar Sesión",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        modifier = Modifier.padding(bottom = 20.dp)
                    )

                    // Campo Correo
                    Text(text = "Correo electrónico", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.Black)
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        placeholder = { Text("ejemplo@gmail.com", color = Color.LightGray) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = Color(0xFFE0E0E0),
                            focusedBorderColor = Color(0xFF3B66FF)
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Campo Contraseña
                    Text(text = "Contraseña", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.Black)
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        placeholder = { Text("**********", color = Color.LightGray) },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = Color(0xFFE0E0E0),
                            focusedBorderColor = Color(0xFF3B66FF)
                        )
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Botón Ingresar
                    Button(
                        onClick = { 
                            val userType = existUser(email, password)
                            
                            when (userType) {
                                1 -> {
                                    // Navegar a Main Conductor
                                    navController.navigate("main_conductor")
                                }
                                2 -> {
                                    // Navegar a Main Admin
                                    navController.navigate("main_admin")
                                }
                                else -> {
                                    // Aquí podrías mostrar un mensaje de error: "Usuario no existe"
                                    println("Usuario no encontrado o campos vacíos")
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = "Ingresar", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Registro
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(text = "¿No tienes cuenta? ", fontSize = 13.sp, color = Color.Gray)
                        TextButton(onClick = { navController.navigate("registro") }) {
                            Text(
                                text = "Registrate", 
                                fontSize = 13.sp, 
                                color = Color(0xFF1976D2), 
                                fontWeight = FontWeight.Bold
                            )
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
