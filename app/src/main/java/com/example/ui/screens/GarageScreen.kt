package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Toll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.engine.drawPlayerVehicleChase
import com.example.model.GameCatalog
import com.example.model.HornType
import com.example.model.UserProfile
import com.example.model.VehicleKind
import com.example.ui.theme.AsphaltCard
import com.example.ui.theme.AsphaltElevated
import com.example.ui.theme.BrassGold
import com.example.ui.theme.HighwayEmerald
import com.example.ui.theme.HighwaySaffron
import com.example.ui.theme.PeacockTeal
import kotlinx.coroutines.delay

@Composable
fun GarageScreen(
    profile: UserProfile,
    onBack: () -> Unit,
    onSelectOrUnlockVehicle: (String) -> Unit,
    onToggleLight: (String) -> Unit,
    onToggleDecor: (String) -> Unit,
    onSelectHorn: (HornType) -> Unit,
    onPreviewHorn: (HornType) -> Unit,
    onUpdateDriverName: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableIntStateOf(0) }
    val activeVehicle = GameCatalog.vehicleById(profile.selectedVehicleId)
    val selectedHorn = HornType.fromRaw(profile.selectedHorn)
    var nameDraft by remember(profile.displayName) { mutableStateOf(profile.displayName) }
    var animTime by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        while (true) {
            animTime += 0.08f
            delay(60L)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("garage_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("DEPOT GARAGE", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                    Text("Buses, Cars, Tractors, Lights & Custom Horns", style = MaterialTheme.typography.labelSmall, color = BrassGold)
                }
                Surface(color = AsphaltCard, shape = RoundedCornerShape(999.dp)) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Toll, contentDescription = null, tint = BrassGold, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("₹${profile.coins}", style = MaterialTheme.typography.labelLarge, color = BrassGold)
                    }
                }
            }

            // Live garage preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                val garageBackdrop = when (activeVehicle.kind) {
                    VehicleKind.BUS -> R.drawable.img_hd_rain_bus
                    VehicleKind.CAR -> R.drawable.img_hd_suv_hero
                    VehicleKind.TRACTOR -> R.drawable.img_hd_tractor_hero
                }
                Image(
                    painter = painterResource(garageBackdrop),
                    contentDescription = "HD Indian highway depot preview",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color(0x330B1018), Color(0xBB0B1018))))
                )
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawPlayerVehicleChase(
                        cx = size.width * 0.5f,
                        baseY = size.height * 0.90f,
                        scale = (size.height / 215f).coerceIn(0.8f, 1.05f),
                        vehicle = activeVehicle,
                        enabledLights = profile.lightsEnabled.toSet(),
                        enabledDecor = profile.decorEnabled.toSet(),
                        lightsMasterOn = true,
                        steering = 0f,
                        braking = false,
                        honking = false,
                        nightFactor = 0.85f,
                        time = animTime
                    )
                }
                Surface(
                    color = Color(0xCC0D141E),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.align(Alignment.TopStart).padding(10.dp)
                ) {
                    Text(
                        text = "${activeVehicle.name} • ${activeVehicle.sideLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        color = BrassGold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            val tabs = listOf("Fleet", "Lights", "Decor", "Horns")
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = HighwaySaffron
            ) {
                tabs.forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(title, fontWeight = FontWeight.SemiBold) }
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        // Driver name edit
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = nameDraft,
                                onValueChange = { nameDraft = it.take(50) },
                                label = { Text("Driver Name") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = { onUpdateDriverName(nameDraft) },
                                colors = ButtonDefaults.buttonColors(containerColor = PeacockTeal, contentColor = Color(0xFF00211F)),
                                modifier = Modifier.height(52.dp)
                            ) { Text("Save") }
                        }
                        GameCatalog.vehicles.forEach { v ->
                            val unlocked = v.id in profile.unlockedVehicleIds
                            val active = v.id == profile.selectedVehicleId
                            Surface(
                                color = if (active) HighwaySaffron.copy(alpha = 0.16f) else AsphaltCard,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        if (active) 2.dp else 1.dp,
                                        if (active) HighwaySaffron else MaterialTheme.colorScheme.outline,
                                        RoundedCornerShape(16.dp)
                                    )
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onSelectOrUnlockVehicle(v.id) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(v.primaryColor)
                                            .border(2.dp, v.accentColor, RoundedCornerShape(10.dp))
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "${v.name} (${when(v.kind) { VehicleKind.BUS -> "Bus"; VehicleKind.CAR -> "Car"; VehicleKind.TRACTOR -> "Tractor" }})",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White
                                        )
                                        Text(
                                            "${v.topSpeedKmh.toInt()} km/h • Cap ${v.capacity} • Side: ${v.sideLabel}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (active) {
                                        Icon(Icons.Filled.Check, contentDescription = "Selected", tint = HighwayEmerald)
                                    } else if (!unlocked) {
                                        Surface(color = BrassGold.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp)) {
                                            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Filled.Lock, contentDescription = null, tint = BrassGold, modifier = Modifier.size(14.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("₹${v.priceCoins}", style = MaterialTheme.typography.labelSmall, color = BrassGold)
                                            }
                                        }
                                    } else {
                                        Text("Use", style = MaterialTheme.typography.labelLarge, color = PeacockTeal)
                                    }
                                }
                            }
                        }
                    }
                    1 -> {
                        GameCatalog.lightAccessories.forEach { acc ->
                            val enabled = acc.id in profile.lightsEnabled
                            Surface(color = AsphaltElevated, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(acc.label, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                        Text(acc.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Switch(
                                        checked = enabled,
                                        onCheckedChange = { onToggleLight(acc.id) }
                                    )
                                }
                            }
                        }
                    }
                    2 -> {
                        GameCatalog.decorAccessories.forEach { acc ->
                            val enabled = acc.id in profile.decorEnabled
                            Surface(color = AsphaltElevated, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(acc.label, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                        Text(acc.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Switch(
                                        checked = enabled,
                                        onCheckedChange = { onToggleDecor(acc.id) }
                                    )
                                }
                            }
                        }
                    }
                    3 -> {
                        HornType.entries.forEach { horn ->
                            val isSelected = horn == selectedHorn
                            Surface(
                                color = if (isSelected) HighwaySaffron.copy(alpha = 0.16f) else AsphaltElevated,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(if (isSelected) 2.dp else 1.dp, if (isSelected) HighwaySaffron else MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        onSelectHorn(horn)
                                        onPreviewHorn(horn)
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(horn.label, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                        Text(horn.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = { onPreviewHorn(horn) }) {
                                        Icon(Icons.Filled.Campaign, contentDescription = "Test horn", tint = HighwaySaffron)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
