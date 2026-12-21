package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.DoorSliding
import androidx.compose.material.icons.filled.Highlight
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.HornAndEngineAudio
import com.example.audio.LocalMusicPlayer
import com.example.engine.GearMode
import com.example.engine.HighwayCanvasRenderer
import com.example.engine.RoadSimulationEngine
import com.example.engine.TurnSignal
import com.example.model.CameraMode
import com.example.model.ConvoyPosition
import com.example.model.GameCatalog
import com.example.model.HornType
import com.example.model.SteeringStyle
import com.example.model.TimeMode
import com.example.model.UserProfile
import com.example.model.WeatherMode
import com.example.ui.theme.BrassGold
import com.example.ui.theme.HighwayEmerald
import com.example.ui.theme.HighwaySaffron
import com.example.ui.theme.PeacockTeal
import com.example.ui.theme.SindoorRed
import kotlinx.coroutines.isActive

@Composable
fun DriveScreen(
    profile: UserProfile,
    routeCode: String,
    initialWeather: WeatherMode,
    initialTime: TimeMode,
    cameraMode: CameraMode,
    steeringStyle: SteeringStyle,
    isMultiplayer: Boolean,
    convoyCode: String?,
    remotePositions: List<ConvoyPosition>,
    audio: HornAndEngineAudio,
    musicPlayer: LocalMusicPlayer,
    onToggleCamera: () -> Unit,
    onToggleSteeringStyle: () -> Unit,
    onOpenMusicSheet: () -> Unit,
    onSyncPosition: (distanceMeters: Double, lanePos: Double, speedKmh: Double, honking: Boolean, lightsOn: Boolean) -> Unit,
    onFinishTrip: (coinsEarned: Int, distanceMeters: Float, passengersServed: Int) -> Unit
) {
    val route = remember(routeCode) { GameCatalog.routeByCode(routeCode) }
    val vehicle = remember(profile.selectedVehicleId) { GameCatalog.vehicleById(profile.selectedVehicleId) }
    val hornType = remember(profile.selectedHorn) { HornType.fromRaw(profile.selectedHorn) }
    val musicState by musicPlayer.state.collectAsState()
    val haptics = LocalHapticFeedback.current

    val engine = remember(routeCode, vehicle.id) {
        RoadSimulationEngine(route, vehicle, initialWeather, initialTime).apply {
            onBumpSound = {
                audio.playBump()
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            }
            onCoinSound = { audio.playBoardingCoin() }
            onDoorSound = { audio.playDoorChime() }
            onBrakeHiss = { audio.playAirBrakeHiss() }
        }
    }

    // Keep live remote convoy drivers updated inside simulation engine
    LaunchedEffect(remotePositions) {
        engine.remotePlayers = remotePositions
    }

    var frameTick by remember { mutableLongStateOf(0L) }
    var hud by remember { mutableStateOf(engine.snapshot()) }
    var showPauseMenu by remember { mutableStateOf(false) }
    var gasPressed by remember { mutableStateOf(false) }
    var brakePressed by remember { mutableStateOf(false) }
    var leftPressed by remember { mutableStateOf(false) }
    var rightPressed by remember { mutableStateOf(false) }
    var wheelSteer by remember { mutableStateOf(0f) }

    BackHandler { showPauseMenu = true }

    DisposableEffect(audio) {
        audio.startEngineLoop()
        onDispose {
            audio.stopEngineLoop()
        }
    }

    LaunchedEffect(showPauseMenu) {
        if (showPauseMenu) audio.stopEngineLoop() else audio.startEngineLoop()
    }

    // 60 FPS game loop
    LaunchedEffect(engine, showPauseMenu) {
        var lastNanos = 0L
        var syncAccum = 0f
        while (isActive) {
            withFrameNanos { nanos ->
                if (lastNanos == 0L) lastNanos = nanos
                val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = nanos
                if (!showPauseMenu) {
                    engine.throttleInput = if (gasPressed) 1f else 0f
                    engine.brakeInput = if (brakePressed) 1f else 0f
                    engine.steeringInput = when (steeringStyle) {
                        SteeringStyle.WHEEL -> wheelSteer
                        SteeringStyle.BUTTONS -> (if (rightPressed) 1f else 0f) - (if (leftPressed) 1f else 0f)
                    }
                    engine.update(dt)
                    syncAccum += dt
                    if (isMultiplayer && syncAccum >= 0.45f) {
                        syncAccum = 0f
                        onSyncPosition(
                            engine.playerZ.toDouble(),
                            engine.playerLane.toDouble(),
                            (engine.speedMps * 3.6f).coerceAtLeast(0f).toDouble(),
                            engine.honkTimer > 0f,
                            engine.lightsMasterOn
                        )
                    }
                }
                hud = engine.snapshot()
                audio.updateEngineRpm(hud.rpmFraction)
                frameTick++
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        // 3D Pseudo-3D Indian Highway World
        HighwayCanvasRenderer(
            engine = engine,
            frameTick = frameTick,
            cameraMode = cameraMode,
            enabledLights = profile.lightsEnabled.toSet(),
            enabledDecor = profile.decorEnabled.toSet(),
            modifier = Modifier.fillMaxSize()
        )

        // Top HUD bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.displayCutout)
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        color = Color(0xCC111822),
                        shape = CircleShape,
                        modifier = Modifier.clickable { showPauseMenu = true }.testTag("drive_pause_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Pause",
                            tint = Color.White,
                            modifier = Modifier.padding(12.dp).size(22.dp)
                        )
                    }
                    Surface(color = Color(0xCC111822), shape = RoundedCornerShape(14.dp)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Image(
                                painter = painterResource(
                                    if (profile.driverAvatar == "girl") R.drawable.img_driver_girl else R.drawable.img_driver_boy
                                ),
                                contentDescription = "Driver portrait",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(30.dp).clip(CircleShape)
                            )
                            Column {
                                Text(
                                    "${route.code} • ${hud.nextStopName.take(14)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
                                )
                                Text(
                                    "${hud.nextStopDistance}m • ₹${hud.coinsEarned} • ${hud.passengersOnBoard}/${vehicle.capacity} pax" +
                                        (if (convoyCode != null) " • #$convoyCode" else ""),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrassGold
                                )
                            }
                        }
                    }
                }

                // Speed + Weather/Time pills
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(color = Color(0xCC111822), shape = RoundedCornerShape(14.dp)) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("${hud.speedKmh}", style = MaterialTheme.typography.headlineMedium, color = HighwaySaffron)
                            Text("KM/H", style = MaterialTheme.typography.labelSmall, color = Color.LightGray)
                        }
                    }
                    Surface(
                        color = Color(0xCC111822),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.clickable { engine.cycleWeatherMode() }.testTag("drive_weather_button")
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.Cloud, contentDescription = "Cycle weather", tint = PeacockTeal, modifier = Modifier.size(16.dp))
                            Text(hud.activeWeather.label, style = MaterialTheme.typography.labelSmall, color = Color.White)
                        }
                    }
                    Surface(
                        color = Color(0xCC111822),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.clickable { engine.cycleTimeMode() }.testTag("drive_time_button")
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.WbSunny, contentDescription = "Cycle time", tint = BrassGold, modifier = Modifier.size(16.dp))
                            Text(hud.timeLabel, style = MaterialTheme.typography.labelSmall, color = Color.White)
                        }
                    }
                }
            }

            // Route progress strip
            LinearProgressIndicator(
                progress = { (hud.distanceMeters / hud.routeLengthMeters.coerceAtLeast(1f)).coerceIn(0f, 1f) },
                color = HighwaySaffron,
                trackColor = Color(0x66000000),
                modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(999.dp))
            )

            // Mini music bar & action toggles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color(0xBB111822),
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.clickable { onOpenMusicSheet() }.testTag("drive_music_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.MusicNote, contentDescription = null, tint = PeacockTeal, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            musicState.currentTrack?.title?.take(14) ?: "Music",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                        IconButton(onClick = { musicPlayer.togglePlayPause() }) {
                            Icon(
                                if (musicState.playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = "Play or pause",
                                tint = HighwaySaffron,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(onClick = { musicPlayer.nextTrack() }) {
                            Icon(Icons.Filled.SkipNext, contentDescription = "Next song", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                // Utility switches (indicators, high-beam, camera, lights, wipers, doors)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    MiniToggleButton(
                        icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        label = "Left indicator",
                        active = hud.leftIndicatorOn,
                        testTag = "turn_left_button"
                    ) { engine.toggleTurnSignal(TurnSignal.LEFT) }
                    MiniToggleButton(
                        icon = Icons.Filled.Warning,
                        label = "Hazard blinkers",
                        active = hud.turnSignal == TurnSignal.HAZARD && (hud.leftIndicatorOn || hud.rightIndicatorOn),
                        testTag = "hazard_button"
                    ) { engine.toggleTurnSignal(TurnSignal.HAZARD) }
                    MiniToggleButton(
                        icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        label = "Right indicator",
                        active = hud.rightIndicatorOn,
                        testTag = "turn_right_button"
                    ) { engine.toggleTurnSignal(TurnSignal.RIGHT) }
                    MiniToggleButton(
                        icon = Icons.Filled.Highlight,
                        label = "High beam",
                        active = hud.highBeam,
                        testTag = "high_beam_button"
                    ) { engine.toggleHighBeam() }
                    MiniToggleButton(Icons.Filled.Videocam, cameraMode.label, active = cameraMode == CameraMode.COCKPIT, testTag = "camera_toggle_button", onClick = onToggleCamera)
                    MiniToggleButton(Icons.Filled.Lightbulb, "Lights", active = engine.lightsMasterOn, testTag = "lights_toggle_button") { engine.lightsMasterOn = !engine.lightsMasterOn }
                    MiniToggleButton(Icons.Filled.Air, "Wipers", active = engine.wipersActive, testTag = "wipers_toggle_button") { engine.wipersActive = !engine.wipersActive }
                    MiniToggleButton(Icons.Filled.DoorSliding, "Doors", active = engine.doorsOpen, testTag = "doors_toggle_button") { engine.toggleDoors() }
                }
            }

            if (hud.atBusStop && !hud.routeCompleted) {
                Surface(
                    color = HighwayEmerald.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            if (hud.doorsOpen) "Boarding passengers at ${hud.nextStopName}..."
                            else "BUS STOP! Stop & open Doors to board passengers",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF002116)
                        )
                        if (hud.doorsOpen) {
                            LinearProgressIndicator(
                                progress = { hud.boardingProgress },
                                color = Color.White,
                                trackColor = Color(0x44000000),
                                modifier = Modifier.width(180.dp).padding(top = 4.dp)
                            )
                        }
                    }
                }
            } else if (hud.toastText.isNotEmpty()) {
                Surface(
                    color = Color(0xCC111822),
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(hud.toastText, color = BrassGold, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp))
                }
            }
        }

        // Bottom driving controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .windowInsetsPadding(WindowInsets.displayCutout)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            // Left: Steering wheel slider OR L/R buttons
            Column(verticalArrangement = Arrangement.spacedBy(6.dp), horizontalAlignment = Alignment.Start) {
                Surface(
                    color = Color(0xBB111822),
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.clickable(onClick = onToggleSteeringStyle)
                ) {
                    Text(
                        "Steer: ${steeringStyle.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = PeacockTeal,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                if (steeringStyle == SteeringStyle.BUTTONS) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        HoldControlButton(
                            icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            label = "LEFT",
                            color = Color(0xCC1E293B),
                            onPressChanged = { leftPressed = it }
                        )
                        HoldControlButton(
                            icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            label = "RIGHT",
                            color = Color(0xCC1E293B),
                            onPressChanged = { rightPressed = it }
                        )
                    }
                } else {
                    Surface(color = Color(0xBB111822), shape = RoundedCornerShape(18.dp), modifier = Modifier.width(190.dp)) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                            Slider(
                                value = wheelSteer,
                                onValueChange = { wheelSteer = it },
                                onValueChangeFinished = { wheelSteer = 0f },
                                valueRange = -1f..1f,
                                colors = SliderDefaults.colors(
                                    thumbColor = HighwaySaffron,
                                    activeTrackColor = PeacockTeal,
                                    inactiveTrackColor = Color(0x55FFFFFF)
                                ),
                                modifier = Modifier.testTag("steering_slider")
                            )
                        }
                    }
                }
            }

            // Center: Gear & Horn
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Bottom) {
                Surface(
                    color = Color(0xCC141E2B),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .clickable {
                            val list = GearMode.entries
                            engine.gear = list[(list.indexOf(engine.gear) + 1) % list.size]
                        }
                        .testTag("gear_toggle_button")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("GEAR", style = MaterialTheme.typography.labelSmall, color = Color.LightGray)
                        Text(hud.gear.label, style = MaterialTheme.typography.headlineMedium, color = HighwayEmerald)
                    }
                }
                Surface(
                    color = BrassGold,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .clickable {
                            engine.triggerHorn()
                            audio.playHorn(hornType)
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        .testTag("horn_button")
                ) {
                    Column(
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Filled.Campaign, contentDescription = "Blow horn", tint = Color(0xFF1F1100), modifier = Modifier.size(26.dp))
                        Text("HORN", style = MaterialTheme.typography.labelSmall, color = Color(0xFF1F1100), fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Right: Brake & Accelerator pedals
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Bottom) {
                PedalButton(
                    label = "BRAKE",
                    color = SindoorRed,
                    pressed = brakePressed,
                    testTag = "brake_pedal",
                    onPressChanged = { brakePressed = it }
                )
                PedalButton(
                    label = "GAS",
                    color = HighwayEmerald,
                    pressed = gasPressed,
                    testTag = "gas_pedal",
                    onPressChanged = { gasPressed = it }
                )
            }
        }

        // Route completion or pause dialog
        if (showPauseMenu || hud.routeCompleted) {
            AlertDialog(
                onDismissRequest = { if (!hud.routeCompleted) showPauseMenu = false },
                containerColor = Color(0xFF182230),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.DirectionsBus, contentDescription = null, tint = HighwaySaffron)
                        Text(
                            if (hud.routeCompleted) "Trip Complete!" else "Journey Paused",
                            color = Color.White
                        )
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("${route.stateName}: ${route.routeTitle}", color = BrassGold)
                        Text("Distance: ${(hud.distanceMeters / 1000f).format1()} / ${(hud.routeLengthMeters / 1000f).format1()} km", color = Color.White)
                        Text("Passengers served: ${hud.passengersServed}", color = Color.White)
                        Text("Earned: ₹${hud.coinsEarned}", color = HighwayEmerald, fontWeight = FontWeight.Bold)
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { onFinishTrip(hud.coinsEarned, hud.distanceMeters, hud.passengersServed) },
                        colors = ButtonDefaults.buttonColors(containerColor = HighwaySaffron, contentColor = Color(0xFF1F1100)),
                        modifier = Modifier.testTag("finish_trip_button")
                    ) {
                        Text("Save & Exit")
                    }
                },
                dismissButton = {
                    if (!hud.routeCompleted) {
                        Button(
                            onClick = { showPauseMenu = false },
                            colors = ButtonDefaults.buttonColors(containerColor = PeacockTeal, contentColor = Color(0xFF00211F))
                        ) {
                            Text("Resume")
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun MiniToggleButton(
    icon: ImageVector,
    label: String,
    active: Boolean,
    testTag: String = "",
    onClick: () -> Unit
) {
    Surface(
        color = if (active) HighwaySaffron else Color(0xBB111822),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .clickable(onClick = onClick)
            .let { if (testTag.isNotEmpty()) it.testTag(testTag) else it }
    ) {
        Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
            Icon(
                icon,
                contentDescription = label,
                tint = if (active) Color(0xFF1F1100) else Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun HoldControlButton(
    icon: ImageVector,
    label: String,
    color: Color,
    onPressChanged: (Boolean) -> Unit
) {
    Surface(
        color = color,
        shape = CircleShape,
        modifier = Modifier
            .size(64.dp)
            .border(2.dp, PeacockTeal.copy(alpha = 0.7f), CircleShape)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    onPressChanged(true)
                    waitForUpOrCancellation()
                    onPressChanged(false)
                }
            }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(34.dp))
        }
    }
}

@Composable
private fun PedalButton(
    label: String,
    color: Color,
    pressed: Boolean,
    testTag: String,
    onPressChanged: (Boolean) -> Unit
) {
    Surface(
        color = if (pressed) color else color.copy(alpha = 0.76f),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .width(66.dp)
            .height(if (label == "GAS") 94.dp else 78.dp)
            .border(2.dp, Color.White.copy(alpha = if (pressed) 0.9f else 0.3f), RoundedCornerShape(16.dp))
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    onPressChanged(true)
                    waitForUpOrCancellation()
                    onPressChanged(false)
                }
            }
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

private fun Float.format1(): String = "%.1f".format(this)
