package com.example.canchapp_kmp

import androidx.compose.runtime.*
import com.example.canchapp_kmp.data.local.DatabaseDriverFactory
import com.example.canchapp_kmp.data.local.DatabaseProvider
import com.example.canchapp_kmp.data.models.UserDto
import com.example.canchapp_kmp.ui.auth.AuthViewModel
import com.example.canchapp_kmp.ui.complex.ComplexViewModel
import com.example.canchapp_kmp.ui.favorites.FavoritesViewModel
import com.example.canchapp_kmp.ui.reservas.ReservasViewModel
import com.example.canchapp_kmp.ui.screens.*
import com.example.canchapp_kmp.ui.theme.CanchAppTheme
import com.example.canchapp_kmp.util.BackHandler
import com.example.canchapp_kmp.util.PlatformContext

private sealed class AppScreen {
    object Splash : AppScreen()
    object RegisterLanding : AppScreen()
    object Login : AppScreen()
    object RegisterForm : AppScreen()
    data class Home(val user: UserDto) : AppScreen()
    data class Favorites(val user: UserDto) : AppScreen()
    data class Reservas(val user: UserDto) : AppScreen()
}

@Composable
fun App(platformContext: PlatformContext, driverFactory: DatabaseDriverFactory) {
    val db = remember { DatabaseProvider.getInstance(driverFactory) }

    val authViewModel    = remember { AuthViewModel() }
    val complexViewModel = remember { ComplexViewModel() }
    val favoritesViewModel = remember { FavoritesViewModel(db) }
    val reservasViewModel  = remember { ReservasViewModel(db) }

    var screen by remember { mutableStateOf<AppScreen>(AppScreen.Splash) }

    CanchAppTheme {
        when (val s = screen) {
            is AppScreen.Splash -> {
                SplashScreen(onDismiss = { screen = AppScreen.RegisterLanding })
            }
            is AppScreen.RegisterLanding -> {
                BackHandler { screen = AppScreen.Splash }
                RegisterScreen(
                    onRegisterClick = { screen = AppScreen.RegisterForm },
                    onLoginClick    = { screen = AppScreen.Login }
                )
            }
            is AppScreen.Login -> {
                BackHandler { screen = AppScreen.RegisterLanding }
                LoginScreen(
                    onLoginSuccess = { user -> screen = AppScreen.Home(user) },
                    onRegisterClick = { screen = AppScreen.RegisterLanding },
                    authViewModel   = authViewModel
                )
            }
            is AppScreen.RegisterForm -> {
                BackHandler { screen = AppScreen.RegisterLanding }
                RegisterFormScreen(
                    onBack = { screen = AppScreen.RegisterLanding },
                    onRegisterSuccess = { screen = AppScreen.Login },
                    authViewModel = authViewModel
                )
            }
            is AppScreen.Home -> {
                HomeScreen(
                    user               = s.user,
                    platformContext    = platformContext,
                    complexViewModel   = complexViewModel,
                    favoritesViewModel = favoritesViewModel,
                    reservasViewModel  = reservasViewModel,
                    onFavoritesClick   = { screen = AppScreen.Favorites(s.user) },
                    onReservasClick    = { screen = AppScreen.Reservas(s.user) },
                    onLogout           = {
                        authViewModel.logout()
                        screen = AppScreen.Login
                    }
                )
            }
            is AppScreen.Favorites -> {
                BackHandler { screen = AppScreen.Home(s.user) }
                FavoritesScreen(
                    favoritesViewModel = favoritesViewModel,
                    onBack = { screen = AppScreen.Home(s.user) }
                )
            }
            is AppScreen.Reservas -> {
                BackHandler { screen = AppScreen.Home(s.user) }
                MisReservasScreen(
                    reservasViewModel = reservasViewModel,
                    onBack = { screen = AppScreen.Home(s.user) }
                )
            }
        }
    }
}