package com.example.canchapp_kmp.util

import androidx.compose.runtime.Composable

/**
 * Wraps BackHandler for Android; no-op on Desktop.
 */
@Composable
expect fun BackHandler(enabled: Boolean = true, onBack: () -> Unit)
