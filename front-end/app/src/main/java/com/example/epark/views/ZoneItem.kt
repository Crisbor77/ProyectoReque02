package com.example.epark.views

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ZoneItem(
    name: String,
    availableSpaces: Int,
    pricePerHour: Int,
    schedule: String,
    onClick: () -> Unit
) {
    val isFull = availableSpaces <= 0
    val statusText = if (isFull) "Lleno" else "$availableSpaces disponibles"
    val statusColor = if (isFull) Color(0xFFFFCDD2) else Color(0xFFC8E6C9)
    val statusTextColor = if (isFull) Color(0xFFD32F2F) else Color(0xFF388E3C)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.LightGray, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = name, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Surface(color = statusColor, shape = RoundedCornerShape(12.dp)) {
                    Text(
                        text = statusText,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        fontSize = 12.sp,
                        color = statusTextColor,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Tarifa por hora", fontSize = 12.sp, color = Color.Gray)
                    Text("₡ $pricePerHour", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Horario", fontSize = 12.sp, color = Color.Gray)
                    Text(schedule, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                enabled = !isFull,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF3B66FF),
                    disabledContainerColor = Color.LightGray
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Seleccionar zona", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}
