package com.example.canchapp_kmp.ui.map

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.canchapp_kmp.data.models.ComplexDto

@Composable
actual fun ComplexMapView(
    complexes: List<ComplexDto>,
    userLat: Double?,
    userLon: Double?,
    modifier: Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Mapa no disponible en escritorio",
            color = Color(0xFF6B6B6B)
        )
    }
}
