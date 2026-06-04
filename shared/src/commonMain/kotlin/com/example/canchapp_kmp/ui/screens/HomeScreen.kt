package com.example.canchapp_kmp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.canchapp_kmp.data.local.CanchaFavorita
import com.example.canchapp_kmp.data.local.Reserva
import com.example.canchapp_kmp.data.models.ComplexDto
import com.example.canchapp_kmp.data.models.UserDto
import com.example.canchapp_kmp.ui.complex.ComplexViewModel
import com.example.canchapp_kmp.ui.favorites.FavoritesViewModel
import com.example.canchapp_kmp.ui.map.ComplexMapView
import com.example.canchapp_kmp.ui.reservas.ReservasViewModel
import com.example.canchapp_kmp.ui.theme.*
import com.example.canchapp_kmp.util.PlatformContext
import com.example.canchapp_kmp.util.Resource
import com.example.canchapp_kmp.util.getCurrentLocation
import com.example.canchapp_kmp.util.isDesktop
import kotlinx.coroutines.launch

private enum class HomeTab { LIST, MAP }

@Composable
fun HomeScreen(
    user: UserDto,
    platformContext: PlatformContext,
    complexViewModel: ComplexViewModel,
    favoritesViewModel: FavoritesViewModel,
    reservasViewModel: ReservasViewModel,
    onFavoritesClick: () -> Unit,
    onReservasClick: () -> Unit,
    onLogout: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val complexesState by complexViewModel.complexesState.collectAsState()
    val totalFavoritas by favoritesViewModel.totalFavoritas.collectAsState()

    var activeTab     by remember { mutableStateOf(HomeTab.LIST) }
    var searchQuery   by remember { mutableStateOf("") }
    var showDrawer    by remember { mutableStateOf(false) }
    var userLat       by remember { mutableStateOf<Double?>(null) }
    var userLon       by remember { mutableStateOf<Double?>(null) }
    var selectedComplex by remember { mutableStateOf<ComplexDto?>(null) }

    val complexes: List<ComplexDto> = when (val s = complexesState) {
        is Resource.Success -> s.data.data?.items ?: emptyList()
        else -> emptyList()
    }
    val filtered: List<ComplexDto> = if (searchQuery.isBlank()) complexes
                   else complexes.filter { it.name.contains(searchQuery, ignoreCase = true) }

    LaunchedEffect(Unit) {
        scope.launch {
            val loc = getCurrentLocation(platformContext)
            if (loc != null) {
                userLat = loc.latitude
                userLon = loc.longitude
                complexViewModel.updateLocation(loc.latitude, loc.longitude)
            }
        }
    }

    if (showDrawer) {
        DrawerOverlay(
            user = user,
            totalFavoritas = totalFavoritas,
            onFavorites = { showDrawer = false; onFavoritesClick() },
            onReservas  = { showDrawer = false; onReservasClick() },
            onLogout    = { showDrawer = false; onLogout() },
            onClose     = { showDrawer = false }
        )
        return
    }

    Column(modifier = Modifier.fillMaxSize().background(WhiteBg)) {
        HomeTopBar(
            onMenuClick   = { showDrawer = true },
            onSearchChange = { searchQuery = it },
            searchQuery   = searchQuery
        )

        if (!isDesktop) {
            TabRow(
                activeTab = activeTab,
                onTabSelected = { activeTab = it }
            )
        }

        Box(modifier = Modifier.fillMaxSize()) {
            when {
                complexesState is Resource.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = GreenPrimary)
                    }
                }
                !isDesktop && activeTab == HomeTab.MAP -> {
                    ComplexMapView(
                        complexes = filtered,
                        userLat = userLat,
                        userLon = userLon,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                else -> {
                    ComplexList(
                        complexes = filtered,
                        favoritesViewModel = favoritesViewModel,
                        onCardClick = { selectedComplex = it }
                    )
                }
            }

            if (selectedComplex != null) {
                ReservaDialog(
                    complex = selectedComplex!!,
                    reservasViewModel = reservasViewModel,
                    onDismiss = { selectedComplex = null }
                )
            }

            val isError = complexesState is Resource.Error
            if (isError) {
                Snackbar(
                    modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
                    action = {
                        TextButton(onClick = { complexViewModel.loadComplexes() }) {
                            Text("Reintentar", color = GreenAccent)
                        }
                    }
                ) {
                    Text((complexesState as Resource.Error).message)
                }
            }
        }
    }
}

// ──────────────────── Top Bar ─────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeTopBar(onMenuClick: () -> Unit, searchQuery: String, onSearchChange: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(NavDark)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onMenuClick) {
                Icon(Icons.Default.Menu, contentDescription = "Menú", tint = Color.White)
            }
            Text(
                text = "CanchApp",
                color = GreenAccent,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                modifier = Modifier.weight(1f).padding(start = 4.dp)
            )
        }
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Buscar canchas...", color = Color.Gray, fontSize = 13.sp) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp).padding(bottom = 8.dp),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GreenAccent,
                unfocusedBorderColor = Color.Gray.copy(alpha = 0.4f),
                focusedContainerColor = Color(0xFF253022),
                unfocusedContainerColor = Color(0xFF253022),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp))
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(Icons.Default.Close, contentDescription = "Limpiar", tint = Color.Gray, modifier = Modifier.size(16.dp))
                    }
                }
            }
        )
    }
}

// ──────────────────── Tab Row ─────────────────────

@Composable
private fun TabRow(activeTab: HomeTab, onTabSelected: (HomeTab) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(NavDark)
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HomeTab.values().forEach { tab ->
            val selected = activeTab == tab
            FilterChip(
                selected = selected,
                onClick = { onTabSelected(tab) },
                label = { Text(if (tab == HomeTab.LIST) "Lista" else "Mapa", fontSize = 13.sp) },
                leadingIcon = {
                    Icon(
                        imageVector = if (tab == HomeTab.LIST) Icons.Default.List else Icons.Default.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = GreenPrimary,
                    selectedLabelColor = Color.White,
                    selectedLeadingIconColor = Color.White,
                    containerColor = Color(0xFF253022),
                    labelColor = Color.LightGray
                )
            )
        }
    }
}

// ──────────────────── Complex list ─────────────────────

@Composable
private fun ComplexList(
    complexes: List<ComplexDto>,
    favoritesViewModel: FavoritesViewModel,
    onCardClick: (ComplexDto) -> Unit
) {
    if (complexes.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🔍", fontSize = 48.sp)
                Spacer(Modifier.height(16.dp))
                Text("Sin resultados", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextDark)
            }
        }
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(complexes, key = { it.complexId }) { complex ->
            ComplexCard(
                complex = complex,
                favoritesViewModel = favoritesViewModel,
                onClick = { onCardClick(complex) }
            )
        }
    }
}

// ──────────────────── Complex card ─────────────────────

@Composable
private fun ComplexCard(
    complex: ComplexDto,
    favoritesViewModel: FavoritesViewModel,
    onClick: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var isFavorite by remember { mutableStateOf(false) }

    LaunchedEffect(complex.complexId) {
        isFavorite = favoritesViewModel.isFavorita(complex.complexId)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(56.dp).background(GreenPrimary.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("⚽", fontSize = 26.sp)
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = complex.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = TextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${complex.city}  •  ${complex.address}",
                    fontSize = 12.sp,
                    color = SubtitleGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (complex.minPrice > 0.0) {
                        Text(
                            text = "S/ %.0f".format(complex.minPrice),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = GreenPrimary
                        )
                    }
                    if (complex.fieldsCount > 0) {
                        Text("${complex.fieldsCount} canchas", fontSize = 12.sp, color = SubtitleGray)
                    }
                    complex.distanceKm?.let { dist ->
                        Text("%.1f km".format(dist), fontSize = 12.sp, color = SubtitleGray)
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = {
                        scope.launch {
                            if (isFavorite) {
                                favoritesViewModel.removeFavorita(complex.complexId)
                                isFavorite = false
                            } else {
                                favoritesViewModel.addFavorita(
                                    CanchaFavorita(
                                        complexId  = complex.complexId,
                                        name       = complex.name,
                                        address    = complex.address,
                                        city       = complex.city,
                                        minPrice   = complex.minPrice,
                                        fieldsCount = complex.fieldsCount.toLong(),
                                        distanceKm = complex.distanceKm,
                                        timestamp  = System.currentTimeMillis()
                                    )
                                )
                                isFavorite = true
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorito",
                        tint = if (isFavorite) Color(0xFFE53935) else SubtitleGray
                    )
                }
                Button(
                    onClick = onClick,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                    modifier = Modifier.height(30.dp)
                ) {
                    Text("Reservar", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

// ──────────────────── Reserva Dialog ─────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReservaDialog(
    complex: ComplexDto,
    reservasViewModel: ReservasViewModel,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var fecha   by remember { mutableStateOf("") }
    var hora    by remember { mutableStateOf("") }
    var duracion by remember { mutableStateOf("1") }
    var success  by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Reservar en ${complex.name}",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (success) {
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF2E7D32))) {
                        Text("¡Reserva guardada correctamente!", color = Color.White, modifier = Modifier.padding(12.dp))
                    }
                } else {
                    OutlinedTextField(
                        value = fecha,
                        onValueChange = { fecha = it },
                        label = { Text("Fecha (DD/MM/YYYY)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = hora,
                        onValueChange = { hora = it },
                        label = { Text("Hora (HH:MM)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = duracion,
                        onValueChange = { duracion = it.filter { c -> c.isDigit() } },
                        label = { Text("Duración (horas)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                    val hours = duracion.toLongOrNull() ?: 1L
                    val price = complex.minPrice * hours
                    if (price > 0.0) {
                        Text("Total estimado: S/ %.0f".format(price), fontWeight = FontWeight.Bold, color = GreenPrimary, fontSize = 15.sp)
                    }
                }
            }
        },
        confirmButton = {
            if (!success) {
                Button(
                    onClick = {
                        scope.launch {
                            reservasViewModel.add(
                                Reserva(
                                    id           = 0L,
                                    complexId    = complex.complexId,
                                    complexName  = complex.name,
                                    address      = complex.address,
                                    city         = complex.city,
                                    fecha        = fecha,
                                    hora         = hora,
                                    duracionHoras = duracion.toLongOrNull() ?: 1L,
                                    precioTotal  = complex.minPrice * (duracion.toLongOrNull() ?: 1L),
                                    timestamp    = System.currentTimeMillis()
                                )
                            )
                            success = true
                            kotlinx.coroutines.delay(1500)
                            onDismiss()
                        }
                    },
                    enabled = fecha.isNotBlank() && hora.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Confirmar reserva")
                }
            } else {
                TextButton(onClick = onDismiss) { Text("Cerrar") }
            }
        },
        dismissButton = {
            if (!success) {
                TextButton(onClick = onDismiss) { Text("Cancelar") }
            }
        },
        shape = RoundedCornerShape(16.dp)
    )
}

// ──────────────────── Drawer Overlay ─────────────────────

@Composable
private fun DrawerOverlay(
    user: UserDto,
    totalFavoritas: Long,
    onFavorites: () -> Unit,
    onReservas: () -> Unit,
    onLogout: () -> Unit,
    onClose: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .clickable { onClose() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(0.75f)
                .background(DrawerBg)
                .clickable(enabled = false) {}
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(CardDarkGreen, NavDark)))
                    .padding(24.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier.size(56.dp).background(GreenPrimary.copy(alpha = 0.25f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
                    }
                    Text(
                        text = "${user.firstName} ${user.lastName}".trim().ifEmpty { user.username },
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 16.sp
                    )
                    Text(user.email, fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
                }
            }

            Spacer(Modifier.height(16.dp))

            DrawerItem(
                icon = Icons.Default.Favorite,
                label = "Mis Favoritos",
                badge = if (totalFavoritas > 0) totalFavoritas.toString() else null,
                onClick = onFavorites
            )
            DrawerItem(
                icon = Icons.Default.DateRange,
                label = "Mis Reservas",
                onClick = onReservas
            )

            Spacer(Modifier.weight(1f))

            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

            DrawerItem(
                icon  = Icons.Default.Logout,
                label = "Cerrar sesión",
                tint  = ErrorRed,
                onClick = onLogout
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun DrawerItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    badge: String? = null,
    tint: Color = TextDark,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
        Text(label, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = tint, modifier = Modifier.weight(1f))
        if (badge != null) {
            Box(
                modifier = Modifier.size(22.dp).clip(CircleShape).background(GreenPrimary),
                contentAlignment = Alignment.Center
            ) {
                Text(badge, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
