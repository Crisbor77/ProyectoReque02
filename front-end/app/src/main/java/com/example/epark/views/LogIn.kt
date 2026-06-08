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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.example.epark.api.RetrofitClient
import com.example.epark.models.ConductorLoginDTO
import android.content.Context
import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun LogInScreen(navController: NavController) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showIdError by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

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
                            // Validación básica antes de intentar conectar
                            if (email.isBlank() || password.isBlank()) {
                                showIdError = true
                                return@Button
                            }

                            scope.launch(Dispatchers.IO) {
                                try {
                                    // Preparamos el objeto para enviar
                                    val request = ConductorLoginDTO(email.trim(), password.trim())

                                    // Intentamos la llamada a la API
                                    val response = RetrofitClient.apiService.login(request)

                                    if (response.isSuccessful) {
                                        val usuario = response.body()
                                        Log.d("API_DEBUG", "Login exitoso. Usuario: $usuario")

                                        val userId = usuario?.id ?: 0
                                        val rol = usuario?.rol ?: "Conductor"
                                        val token = usuario?.token

                                        // Guardar userId y token para toda la sesión
                                        val prefs = context.getSharedPreferences("epark", Context.MODE_PRIVATE)
                                        prefs.edit()
                                            .putInt("userId", userId)
                                            .putString("token", token)
                                            .apply()

                                        // Registrar el token en el cliente HTTP para futuras peticiones
                                        RetrofitClient.setToken(token)

                                        launch(Dispatchers.Main) {
                                            if (rol == "Administrador") {
                                                navController.navigate("main_admin/$userId")
                                            } else {
                                                navController.navigate("main_conductor/$userId")
                                            }
                                        }
                                    } else {
                                        // Si el servidor responde pero hay error (ej. 401 Unauthorized)
                                        val errorBody = response.errorBody()?.string()
                                        Log.e("API_DEBUG", "Error del servidor: Código ${response.code()}, Detalle: $errorBody")

                                        launch(Dispatchers.Main) {
                                            showIdError = true
                                        }
                                    }
                                } catch (e: Exception) {
                                    // Aquí capturamos fallos de red (ej. Connection Refused, Timeout)
                                    Log.e("API_DEBUG", "Fallo de conexión o parseo: ${e.message}", e)

                                    launch(Dispatchers.Main) {
                                        showIdError = true
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Ingresar",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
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