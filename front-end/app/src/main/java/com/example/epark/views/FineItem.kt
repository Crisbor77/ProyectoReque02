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
import java.util.Locale

@Composable
fun FineItem(
    id: Int,
    space: String,
    zone: String,
    municipality: String,
    date: String,
    time: String,
    amount: String,
    onPayClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFEEEEEE), RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Infracción #$id", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text("Espacio $space - $zone", color = Color.Gray, fontSize = 14.sp)
            Text("Municipalidad $municipality", color = Color.Gray, fontSize = 14.sp)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Fecha", color = Color.Gray, fontSize = 12.sp)
                    Text(date, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Hora", color = Color.Gray, fontSize = 12.sp)
                    Text(time, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
            
            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), color = Color(0xFFF5F5F5))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Monto a Pagar", color = Color.Gray, fontSize = 12.sp)
                    Text(
                        "₡${String.format(Locale.getDefault(), "%,d", amount.toInt())}",
                        color = Color(0xFFFF2E2E),
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                }
                Button(
                    onClick = onPayClick,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF2E2E)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Pagar multa", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
