package com.example.canchapp_kmp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.canchapp_kmp.data.local.CanchaFavorita
import com.example.canchapp_kmp.ui.favorites.FavoritesViewModel
import com.example.canchapp_kmp.ui.theme.*

@Composable
fun FavoritesScreen(
    favoritesViewModel: FavoritesViewModel,
    onBack: () -> Unit
) {
    val favoritas by favoritesViewModel.favoritas.collectAsState()

    Column(modifier = Modifier.fillMaxSize().background(WhiteBg)) {
        FavHeader(count = favoritas.size, onBack = onBack)

        if (favoritas.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("🏟️", fontSize = 48.sp)
                    Text("No tienes favoritos aún", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDark)
                    Text("Agrega canchas desde la pantalla principal", fontSize = 14.sp, color = SubtitleGray)
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(favoritas, key = { it.complexId }) { cancha ->
                    FavoritaCard(
                        cancha = cancha,
                        onRemove = { favoritesViewModel.removeFavorita(cancha.complexId) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FavHeader(count: Int, onBack: () -> Unit) {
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
        Text(
            "Mis Favoritos",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
        Spacer(Modifier.weight(1f))
        if (count > 0) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(GreenAccent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(count.toString(), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun FavoritaCard(cancha: CanchaFavorita, onRemove: () -> Unit) {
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
                Text("⚽", fontSize = 24.sp)
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = cancha.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = TextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text("${cancha.city}  •  ${cancha.address}", fontSize = 12.sp, color = SubtitleGray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (cancha.minPrice > 0.0) {
                        Text("S/ %.0f".format(cancha.minPrice), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = GreenPrimary)
                    }
                    if (cancha.fieldsCount > 0L) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFC107), modifier = Modifier.size(14.dp))
                            Text(" ${cancha.fieldsCount} canchas", fontSize = 12.sp, color = SubtitleGray)
                        }
                    }
                }
            }
            IconButton(onClick = onRemove) {
                Icon(Icons.Default.Favorite, contentDescription = "Eliminar de favoritos", tint = Color(0xFFE53935))
            }
        }
    }
}
