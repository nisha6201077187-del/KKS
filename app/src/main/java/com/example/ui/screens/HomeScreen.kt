package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Toll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.engine.drawPlayerVehicleChase
import com.example.model.GameCatalog
import com.example.model.UserProfile
import com.example.model.VehicleKind
import com.example.ui.theme.AsphaltCard
import com.example.ui.theme.AsphaltElevated
import com.example.ui.theme.BrassGold
import com.example.ui.theme.HighwayEmerald
import com.example.ui.theme.HighwaySaffron
import com.example.ui.theme.PeacockTeal

@Composable
fun HomeScreen(
    profile: UserProfile,
    selectedRouteCode: String,
    musicTrackTitle: String?,
    onPlaySingle: () -> Unit,
    onOpenRoutes: () -> Unit,
    onOpenGarage: () -> Unit,
    onOpenMultiplayer: () -> Unit,
    onOpenMusic: () -> Unit,
    onSelectDriverAvatar: (String) -> Unit,
    onSignOut: () -> Unit
) {
    val vehicle = GameCatalog.vehicleById(profile.selectedVehicleId)
    val route = GameCatalog.routeByCode(selectedRouteCode)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top bar with branding, coins, sign-out
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "KKS • BHARAT YATRA",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Creator Karan K Singh",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrassGold
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        color = AsphaltCard,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Toll, contentDescription = "Coins", tint = BrassGold, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "₹${profile.coins}",
                                style = MaterialTheme.typography.labelLarge,
                                color = BrassGold
                            )
                        }
                    }
                    IconButton(
                        onClick = onSignOut,
                        modifier = Modifier.testTag("sign_out_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Sign out",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Hero Vehicle Showcase Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
            ) {
                val heroRes = when (vehicle.kind) {
                    VehicleKind.BUS -> R.drawable.img_hd_rain_bus
                    VehicleKind.CAR -> R.drawable.img_hd_suv_hero
                    VehicleKind.TRACTOR -> R.drawable.img_hd_tractor_hero
                }
                Image(
                    painter = painterResource(heroRes),
                    contentDescription = "HD Indian highway showcase",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0x330B1018), Color(0xBB0B1018), Color(0xEE0B1018))
                            )
                        )
                )
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 24.dp)
                ) {
                    drawPlayerVehicleChase(
                        cx = size.width * 0.72f,
                        baseY = size.height * 0.90f,
                        scale = (size.height / 245f).coerceIn(0.62f, 0.95f),
                        vehicle = vehicle,
                        enabledLights = profile.lightsEnabled.toSet(),
                        enabledDecor = profile.decorEnabled.toSet(),
                        lightsMasterOn = true,
                        steering = 0f,
                        braking = false,
                        honking = false,
                        nightFactor = 0.7f,
                        time = 1.2f
                    )
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                        .fillMaxWidth(0.56f)
                ) {
                    Surface(
                        color = HighwaySaffron,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${route.code} • ${route.stateName}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF1F1100),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = vehicle.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Text(
                        text = route.routeTitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFDDE5EE)
                    )
                }
            }

            // Primary Play CTA
            Button(
                onClick = onPlaySingle,
                colors = ButtonDefaults.buttonColors(
                    containerColor = HighwaySaffron,
                    contentColor = Color(0xFF1F1100)
                ),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .testTag("play_single_button")
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(26.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "DRIVE ${route.stateName.uppercase()}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            // Quick Mode Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MenuTile(
                    title = "India Map",
                    subtitle = "36 states & UTs",
                    icon = Icons.Filled.Map,
                    accent = PeacockTeal,
                    testTag = "open_routes_button",
                    modifier = Modifier.weight(1f),
                    onClick = onOpenRoutes
                )
                MenuTile(
                    title = "Garage",
                    subtitle = "Lights, horns & decor",
                    icon = Icons.Filled.Build,
                    accent = BrassGold,
                    testTag = "open_garage_button",
                    modifier = Modifier.weight(1f),
                    onClick = onOpenGarage
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MenuTile(
                    title = "Multiplayer",
                    subtitle = "Live convoy rooms",
                    icon = Icons.Filled.Groups,
                    accent = HighwayEmerald,
                    testTag = "open_multiplayer_button",
                    modifier = Modifier.weight(1f),
                    onClick = onOpenMultiplayer
                )
                MenuTile(
                    title = "Music Player",
                    subtitle = musicTrackTitle ?: "Add from storage",
                    icon = Icons.Filled.MusicNote,
                    accent = HighwaySaffron,
                    testTag = "open_music_button",
                    modifier = Modifier.weight(1f),
                    onClick = onOpenMusic
                )
            }

            // Boy / Girl Driver Selector Card
            Surface(
                color = AsphaltElevated,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Select Driver",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = profile.displayName,
                            style = MaterialTheme.typography.labelLarge,
                            color = HighwaySaffron
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DriverAvatarCard(
                            label = "Boy Driver",
                            drawableRes = R.drawable.img_driver_boy,
                            selected = profile.driverAvatar != "girl",
                            testTag = "select_driver_boy",
                            modifier = Modifier.weight(1f),
                            onClick = { onSelectDriverAvatar("boy") }
                        )
                        DriverAvatarCard(
                            label = "Girl Driver",
                            drawableRes = R.drawable.img_driver_girl,
                            selected = profile.driverAvatar == "girl",
                            testTag = "select_driver_girl",
                            modifier = Modifier.weight(1f),
                            onClick = { onSelectDriverAvatar("girl") }
                        )
                    }
                }
            }

            // Career Stats Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatChip("Distance", "${profile.totalKm} km", Icons.Filled.Route, Modifier.weight(1f))
                StatChip("Passengers", "${profile.passengersServed}", Icons.Filled.DirectionsBus, Modifier.weight(1f))
                StatChip("Fleet", "${profile.unlockedVehicleIds.size}/${GameCatalog.vehicles.size}", Icons.Filled.Build, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MenuTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = AsphaltElevated,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
            .height(96.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(26.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
        }
    }
}

@Composable
private fun DriverAvatarCard(
    label: String,
    drawableRes: Int,
    selected: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val borderColor = if (selected) HighwaySaffron else MaterialTheme.colorScheme.outline
    Surface(
        color = if (selected) HighwaySaffron.copy(alpha = 0.14f) else AsphaltCard,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .border(if (selected) 2.dp else 1.dp, borderColor, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Image(
                painter = painterResource(drawableRes),
                contentDescription = label,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(48.dp).clip(CircleShape)
            )
            Column {
                Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    if (selected) "Active" else "Tap to pick",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) HighwaySaffron else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun StatChip(label: String, value: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Surface(color = AsphaltCard, shape = RoundedCornerShape(14.dp), modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, tint = PeacockTeal, modifier = Modifier.size(18.dp))
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
