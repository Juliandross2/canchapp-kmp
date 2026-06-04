package com.example.canchapp_kmp.ui.map

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.canchapp_kmp.data.models.ComplexDto

@Composable
expect fun ComplexMapView(
    complexes: List<ComplexDto>,
    userLat: Double?,
    userLon: Double?,
    modifier: Modifier = Modifier
)
