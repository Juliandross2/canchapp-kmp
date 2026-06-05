package com.example.canchapp_kmp

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.example.canchapp_kmp.data.local.DatabaseDriverFactory
import com.example.canchapp_kmp.util.PlatformContext

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "CanchApp",
    ) {
        App(
            platformContext = PlatformContext.Default,
            driverFactory   = DatabaseDriverFactory()
        )
    }
}
