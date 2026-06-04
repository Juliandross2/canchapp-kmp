package com.example.canchapp_kmp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.canchapp_kmp.data.local.Reserva
import com.example.canchapp_kmp.ui.reservas.ReservasViewModel
import com.example.canchapp_kmp.ui.theme.*

@Composable
fun MisReservasScreen(
    reservasViewModel: ReservasViewModel,
    onBack: () -> Unit
) {
    val reservas by reservasViewModel.reservas.collectAsState()

    Column(modifier = Modifier.fillMaxSize().background(WhiteBg)) {
        ReservasHeader(count = reservas.size, onBack = onBack)

        if (reservas.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("📅", fontSize = 48.sp)
                    Text("No tienes reservas aún", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDark)
                    Text("Reserva una cancha desde la pantalla principal", fontSize = 14.sp, color = SubtitleGray)
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(reservas, key = { it.id }) { reserva ->
                    ReservaCard(
                        reserva = reserva,
                        onDelete = { reservasViewModel.remove(reserva.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ReservasHeader(count: Int, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(NavDark)
            .windowInsetsPadding(WindowInsets.statusBars)
            .height(64.dp)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(onClick = onBack) {
            Text("←  Volver", color = GreenAccent, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.weight(1f))
        Text("Mis Reservas", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(Modifier.weight(1f))
        if (count > 0) {
            Box(
                modifier = Modifier.size(28.dp).background(GreenAccent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(count.toString(), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ReservaCard(reserva: Reserva, onDelete: () -> Unit) {
    var showConfirm by remember { mutableStateOf(false) }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            title = { Text("Eliminar reserva") },
            text = { Text("¿Seguro que deseas eliminar la reserva de ${reserva.complexName}?") },
            confirmButton = {
                TextButton(onClick = { onDelete(); showConfirm = false }) {
                    Text("Eliminar", color = ErrorRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirm = false }) { Text("Cancelar") }
            }
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(52.dp).background(GreenPrimary.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("📅", fontSize = 24.sp)
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = reserva.complexName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = TextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${reserva.city}  •  ${reserva.address}",
                    fontSize = 12.sp, color = SubtitleGray,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${reserva.fecha}  ${reserva.hora}  •  ${reserva.duracionHoras}h",
                    fontSize = 13.sp, color = TextDark, fontWeight = FontWeight.Medium
                )
                if (reserva.precioTotal > 0.0) {
                    Text(
                        "S/ %.0f".format(reserva.precioTotal),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = GreenPrimary
                    )
                }
            }
            IconButton(onClick = { showConfirm = true }) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar reserva", tint = Color(0xFFE53935))
            }
        }
    }
}
