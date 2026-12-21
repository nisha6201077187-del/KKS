package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ConvoyRoom
import com.example.model.GameCatalog
import com.example.model.TimeMode
import com.example.model.UiState
import com.example.model.WeatherMode
import com.example.ui.theme.AsphaltCard
import com.example.ui.theme.AsphaltElevated
import com.example.ui.theme.BrassGold
import com.example.ui.theme.HighwayEmerald
import com.example.ui.theme.HighwaySaffron
import com.example.ui.theme.PeacockTeal

@Composable
fun MultiplayerScreen(
    convoysState: UiState<List<ConvoyRoom>>,
    selectedRouteCode: String,
    weatherMode: WeatherMode,
    timeMode: TimeMode,
    onBack: () -> Unit,
    onCreateConvoy: (String, WeatherMode, TimeMode) -> Unit,
    onJoinConvoy: (ConvoyRoom) -> Unit,
    onJoinByCode: (List<ConvoyRoom>, String) -> Unit
) {
    BackHandler(onBack = onBack)

    var roomCodeInput by remember { mutableStateOf("") }
    val selectedRoute = GameCatalog.routeByCode(selectedRouteCode)
    val openRooms = (convoysState as? UiState.Success)?.data ?: emptyList()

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
                .widthIn(max = 660.dp)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("multiplayer_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("LIVE CONVOY LOBBY", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                    Text("Drive together across Indian states in real time", style = MaterialTheme.typography.labelSmall, color = HighwayEmerald)
                }
            }

            // Host Convoy Card
            Surface(color = AsphaltElevated, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Host a New Convoy",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Text(
                        "${selectedRoute.code} • ${selectedRoute.stateName} (${selectedRoute.routeTitle}) • ${weatherMode.label} / ${timeMode.label}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = { onCreateConvoy(selectedRouteCode, weatherMode, timeMode) },
                        colors = ButtonDefaults.buttonColors(containerColor = HighwaySaffron, contentColor = Color(0xFF1F1100)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("create_convoy_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("CREATE & START CONVOY", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Join by Code
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = roomCodeInput,
                    onValueChange = { roomCodeInput = it.uppercase().take(8) },
                    placeholder = { Text("Enter room code") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).testTag("convoy_code_input")
                )
                Button(
                    onClick = { onJoinByCode(openRooms, roomCodeInput) },
                    colors = ButtonDefaults.buttonColors(containerColor = PeacockTeal, contentColor = Color(0xFF00211F)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(54.dp).testTag("join_by_code_button")
                ) {
                    Text("Join", fontWeight = FontWeight.Bold)
                }
            }

            Text("Open Convoys (${openRooms.size})", style = MaterialTheme.typography.titleMedium, color = Color.White)

            when (convoysState) {
                is UiState.Loading -> {
                    Column(modifier = Modifier.fillMaxWidth().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = HighwaySaffron)
                    }
                }
                is UiState.Error -> {
                    Surface(color = MaterialTheme.colorScheme.error.copy(alpha = 0.16f), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(convoysState.message, color = Color(0xFFFFB4AB), modifier = Modifier.padding(14.dp))
                    }
                }
                is UiState.Success -> {
                    if (convoysState.data.isEmpty()) {
                        Surface(color = AsphaltCard, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Filled.Groups, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(36.dp))
                                Spacer(Modifier.height(8.dp))
                                Text("No open convoys right now.", style = MaterialTheme.typography.titleMedium, color = Color.White)
                                Text("Tap Create & Start Convoy to invite friends.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(convoysState.data, key = { it.id }) { room ->
                                val r = GameCatalog.routeByCode(room.routeCode)
                                Surface(color = AsphaltCard, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Surface(color = HighwayEmerald.copy(alpha = 0.2f), shape = RoundedCornerShape(10.dp)) {
                                            Text(
                                                room.roomCode,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = HighwayEmerald,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${r.stateName} • ${r.routeTitle}", style = MaterialTheme.typography.titleMedium, color = Color.White, maxLines = 1)
                                            Text("Host: ${room.hostName} • ${room.memberUids.size}/${room.maxPlayers} drivers", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Button(
                                            onClick = { onJoinConvoy(room) },
                                            colors = ButtonDefaults.buttonColors(containerColor = HighwaySaffron, contentColor = Color(0xFF1F1100)),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Icon(Icons.Filled.PlayArrow, contentDescription = "Join", modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(2.dp))
                                            Text("Join")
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
}
