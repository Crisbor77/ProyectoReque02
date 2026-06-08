package com.example.epark.views

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Settings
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
import com.example.epark.ui.theme.EParkTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAdminScreen(navController: NavController, userId: Int) {
    val scope = rememberCoroutineScope()

    // userId == municipalityId for admins in this system
    val municipalityId = userId

    var adminName by remember { mutableStateOf("Municipalidad") }
    var zonasActivas by remember { mutableStateOf("--") }
    var espaciosTotales by remember { mutableStateOf("--") }

    LaunchedEffect(userId) {
        // Load admin name from profile
        scope.launch(Dispatchers.IO) {
            try {
                val perfilResp = RetrofitClient.apiService.getPerfil(userId)
                if (perfilResp.isSuccessful) {
                    val perfil = perfilResp.body()
                    if (perfil != null) {
                        launch(Dispatchers.Main) {
                            adminName = "${perfil.nombre} ${perfil.apellido1}"
                        }
                    }
                }
            } catch (_: Exception) {}
        }
        // Load zone stats from zones list
        scope.launch(Dispatchers.IO) {
            try {
                val zonasResp = RetrofitClient.apiService.getZonasPorMunicipalidad(userId)
                if (zonasResp.isSuccessful) {
                    val zonas = zonasResp.body() ?: emptyList()
                    val activas = zonas.count { it.activa == true }
                    val espacios = zonas.filter { it.activa == true }.sumOf { it.espaciosTotales }
                    launch(Dispatchers.Main) {
                        zonasActivas = activas.toString()
                        espaciosTotales = espacios.toString()
                    }
                }
            } catch (_: Exception) {}
        }
    }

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
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Panel Administrativo",
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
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
                    text = adminName,
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AdminStatCard(label = "Zonas Activas", value = zonasActivas, modifier = Modifier.weight(1f))
                    AdminStatCard(label = "Espacios", value = espaciosTotales, modifier = Modifier.weight(1f))
                    AdminStatCard(label = "En uso", value = "--", modifier = Modifier.weight(1f))
                }
            }
        }

        // --- CUERPO DE GESTIÓN ---
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            Text(
                text = "Gestión",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(16.dp))

            AdminManagementCard(
                title = "Zonas de parqueo",
                subtitle = "Gestionar zonas y espacios",
                icon = Icons.Default.Place,
                iconColor = Color(0xFF42A5F5),
                onClick = {
                    navController.navigate("zonas_admin/$userId/$municipalityId")
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            AdminManagementCard(
                title = "Gestión de Tarifas",
                subtitle = "Actualizar precios por zonas",
                icon = Icons.Default.Settings,
                iconColor = Color(0xFF66BB6A),
                onClick = {
                    navController.navigate("gestion_tarifas/$userId/$municipalityId")
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            AdminManagementCard(
                title = "Reportes",
                subtitle = "Consultar estadísticas",
                icon = Icons.AutoMirrored.Filled.List,
                iconColor = Color(0xFFAB47BC),
                onClick = {
                    navController.navigate("reportes_admin/$userId/$municipalityId")
                }
            )
        }
    }
}

@Composable
fun AdminStatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.height(100.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = value,
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun AdminManagementCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, Color(0xFFF5F5F5))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(iconColor.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.Black
                )
                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = Color.LightGray
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainAdminPreview() {
    EParkTheme {
        MainAdminScreen(navController = rememberNavController(), userId = 1)
    }
}
