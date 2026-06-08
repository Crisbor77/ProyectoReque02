package com.example.epark.views

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.epark.api.RetrofitClient
import com.example.epark.models.SesionDTO
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun MainConductorScreen(navController: NavController, userId: Int) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // --- CABECERA AZUL ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF3B66FF))
                .padding(top = 40.dp, bottom = 32.dp, start = 24.dp, end = 24.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(onClick = { 
                        navController.navigate("login") {
                            popUpTo("login") { inclusive = true }
                        }
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Cerrar Sesión",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
                
                Text(
                    text = "¿donde deseas parquear hoy?",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Botón + Parquear - Ahora navega a la selección de municipalidad pasando el userId
                Button(
                    onClick = { navController.navigate("select_municipality/$userId") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Text(
                        text = "+ Parquear", 
                        color = Color(0xFF3B66FF), 
                        fontSize = 20.sp, 
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // --- CUERPO ---
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            ActiveSessionCard(navController, userId)

            Spacer(modifier = Modifier.height(32.dp))

            // Grid de Multas e Historial
            Row(modifier = Modifier.fillMaxWidth()) {
                MenuCard(
                    title = "Multas",
                    subtitle = "", 
                    icon = Icons.Default.Warning,
                    iconColor = Color(0xFFFF5252),
                    modifier = Modifier.weight(1f),
                    onClick = { navController.navigate("fines/$userId") }
                )
                Spacer(modifier = Modifier.width(16.dp))
                MenuCard(
                    title = "Historial",
                    subtitle = "Ver sesiones",
                    icon = Icons.AutoMirrored.Filled.List, 
                    iconColor = Color(0xFF42A5F5),
                    modifier = Modifier.weight(1f),
                    onClick = { navController.navigate("history/$userId") }
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            Text(
                text = "Mi cuenta",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(16.dp))
            ProfileItem(onClick = { navController.navigate("profile/$userId") })
        }
    }
}

@Composable
fun ActiveSessionCard(navController: NavController, userId: Int) {
    val scope = rememberCoroutineScope()
    var session by remember { mutableStateOf<SesionDTO?>(null) }
    var loaded by remember { mutableStateOf(false) }

    LaunchedEffect(userId) {
        scope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitClient.apiService.getSesionActiva(userId)
                launch(Dispatchers.Main) {
                    session = if (response.isSuccessful) response.body() else null
                    loaded = true
                }
            } catch (_: Exception) {
                launch(Dispatchers.Main) { loaded = true }
            }
        }
    }

    val active = session
    val borderColor = if (active != null) Color(0xFF4CAF50) else Color(0xFFE0E0E0)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            if (active != null) {
                Text(text = "Sesión Activa", color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Espacio #${active.numeroEspacio}",
                        color = Color(0xFF4CAF50),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Button(
                        onClick = { navController.navigate("active_session/$userId") },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Ver detalles", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                Text(
                    text = "Zona #${active.zonaId} · ${active.numeroPlaca}",
                    color = Color(0xFF4CAF50).copy(alpha = 0.7f),
                    modifier = Modifier.padding(top = 8.dp),
                    fontSize = 14.sp
                )
            } else {
                Text(text = "Sesión Activa", color = Color.Gray, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(
                    text = if (!loaded) "Cargando..." else "No tienes una sesión activa",
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 8.dp),
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun MenuCard(
    title: String, 
    subtitle: String, 
    icon: ImageVector, 
    iconColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = modifier
            .height(130.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.Center) {
            Box(
                modifier = Modifier.size(45.dp).background(iconColor.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = title, fontWeight = FontWeight.Bold, color = Color.Black, fontSize = 16.sp)
            if (subtitle.isNotEmpty()) {
                Text(text = subtitle, fontSize = 12.sp, color = Color.Gray)
            }
        }
    }
}

@Composable
fun ProfileItem(onClick: () -> Unit = {}) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(50.dp).background(Color.LightGray.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(28.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Mi perfil", fontWeight = FontWeight.Bold, color = Color.Black, fontSize = 16.sp)
                Text(text = "Datos y vehículos", fontSize = 13.sp, color = Color.Gray)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color.Gray)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainConductorPreview() {
    MainConductorScreen(navController = rememberNavController(), userId = 1)
}
