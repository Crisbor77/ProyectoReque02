package com.example.epark.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.epark.api.RetrofitClient
import com.example.epark.models.ZonaDTO
import com.example.epark.ui.theme.EParkTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZonasParqueoAdminScreen(navController: NavController, userId: Int, municipalityId: Int) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var zonas by remember { mutableStateOf<List<ZonaDTO>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var zonaParaCambiarEstado by remember { mutableStateOf<ZonaDTO?>(null) }
    var showConfirmDialog by remember { mutableStateOf(false) }

    fun loadZonas() {
        isLoading = true
        scope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitClient.apiService.getZonasPorMunicipalidad(municipalityId)
                launch(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        zonas = response.body() ?: emptyList()
                    } else {
                        errorMsg = "Error al cargar zonas"
                    }
                    isLoading = false
                }
            } catch (e: Exception) {
                launch(Dispatchers.Main) {
                    errorMsg = "Sin conexión al servidor"
                    isLoading = false
                }
            }
        }
    }

    LaunchedEffect(municipalityId) { loadZonas() }

    if (showConfirmDialog) {
        val zona = zonaParaCambiarEstado
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text("Confirmar acción") },
            text = {
                val accion = if (zona?.activa == true) "desactivar" else "activar"
                Text("¿Estás seguro de que deseas $accion esta zona?")
            },
            confirmButton = {
                TextButton(onClick = {
                    showConfirmDialog = false
                    val z = zona ?: return@TextButton
                    scope.launch(Dispatchers.IO) {
                        try {
                            val response = if (z.activa == true) {
                                RetrofitClient.apiService.desactivarZona(z.id)
                            } else {
                                RetrofitClient.apiService.activarZona(z.id)
                            }
                            launch(Dispatchers.Main) {
                                if (response.isSuccessful) {
                                    // Update local state immediately for instant feedback
                                    zonas = zonas.map { if (it.id == z.id) it.copy(activa = !(z.activa ?: true)) else it }
                                } else {
                                    snackbarHostState.showSnackbar("Error al cambiar el estado")
                                }
                            }
                        } catch (e: Exception) {
                            launch(Dispatchers.Main) {
                                snackbarHostState.showSnackbar("Sin conexión al servidor")
                            }
                        }
                    }
                    zonaParaCambiarEstado = null
                }) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) { Text("Cancelar") }
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Gestión de zonas", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás", tint = Color.White)
                    }
                },
                actions = {
                    Button(
                        onClick = { navController.navigate("add_zone_admin/$userId/$municipalityId") },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text("+ Nueva Zona", color = Color(0xFF3B66FF), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color(0xFF3B66FF))
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF8F9FA))
        ) {
            when {
                isLoading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                errorMsg != null -> Text(
                    errorMsg ?: "",
                    color = Color.Red,
                    modifier = Modifier.align(Alignment.Center).padding(24.dp)
                )
                zonas.isEmpty() -> Text(
                    "No hay zonas registradas",
                    modifier = Modifier.align(Alignment.Center).padding(24.dp)
                )
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(zonas) { zona ->
                        ZoneAdminItem(
                            name = zona.nombre,
                            isActive = zona.activa ?: true,
                            spaces = zona.espaciosTotales,
                            price = (zona.precioPorHora ?: 0.0).toInt(),
                            schedule = zona.horario ?: "Sin horario",
                            onEdit = {
                                navController.navigate("edit_zone_admin/$userId/${zona.id}")
                            },
                            onToggleStatus = {
                                zonaParaCambiarEstado = zona
                                showConfirmDialog = true
                            }
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ZonasParqueoAdminPreview() {
    EParkTheme {
        ZonasParqueoAdminScreen(navController = rememberNavController(), userId = 1, municipalityId = 1)
    }
}
