package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.GameCatalog
import com.example.model.IndianRegion
import com.example.model.StateRouteSpec
import com.example.model.TimeMode
import com.example.model.WeatherMode
import com.example.ui.theme.AsphaltCard
import com.example.ui.theme.AsphaltElevated
import com.example.ui.theme.BrassGold
import com.example.ui.theme.HighwaySaffron
import com.example.ui.theme.PeacockTeal

@Composable
fun RouteSelectorScreen(
    initialRouteCode: String,
    initialWeather: WeatherMode,
    initialTime: TimeMode,
    onBack: () -> Unit,
    onStartRoute: (String, WeatherMode, TimeMode) -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedRegion by remember { mutableStateOf(IndianRegion.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCode by remember { mutableStateOf(initialRouteCode) }
    var weatherMode by remember { mutableStateOf(initialWeather) }
    var timeMode by remember { mutableStateOf(initialTime) }

    val filteredRoutes = remember(selectedRegion, searchQuery) {
        GameCatalog.routes.filter { route ->
            val matchRegion = selectedRegion == IndianRegion.ALL || route.region == selectedRegion
            val q = searchQuery.trim().lowercase()
            val matchText = q.isEmpty() ||
                route.stateName.lowercase().contains(q) ||
                route.routeTitle.lowercase().contains(q) ||
                route.code.lowercase().contains(q)
            matchRegion && matchText
        }
    }
    val selectedRoute = GameCatalog.routeByCode(selectedCode)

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
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("routes_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("ALL-INDIA ROUTE MAP", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                    Text("28 States & 8 Union Territories (${GameCatalog.routes.size} routes)", style = MaterialTheme.typography.labelSmall, color = PeacockTeal)
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search state, city or ghat route") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("route_search_input")
            )

            LazyRow(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(IndianRegion.entries) { region ->
                    FilterChip(
                        selected = selectedRegion == region,
                        onClick = { selectedRegion = region },
                        label = { Text(region.label) }
                    )
                }
            }

            // Weather & Time Controls
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = AsphaltElevated,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            val list = WeatherMode.entries
                            weatherMode = list[(list.indexOf(weatherMode) + 1) % list.size]
                        }
                        .testTag("route_weather_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Cloud, contentDescription = null, tint = PeacockTeal, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Weather", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(weatherMode.label, style = MaterialTheme.typography.labelLarge, color = Color.White)
                        }
                    }
                }
                Surface(
                    color = AsphaltElevated,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            val list = TimeMode.entries
                            timeMode = list[(list.indexOf(timeMode) + 1) % list.size]
                        }
                        .testTag("route_time_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.WbSunny, contentDescription = null, tint = BrassGold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Time Cycle", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(timeMode.label, style = MaterialTheme.typography.labelLarge, color = Color.White)
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredRoutes, key = { it.code }) { route ->
                    RouteCard(
                        route = route,
                        selected = route.code == selectedCode,
                        onClick = { selectedCode = route.code }
                    )
                }
            }

            Surface(color = AsphaltElevated, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${selectedRoute.code} • ${selectedRoute.stateName}", style = MaterialTheme.typography.titleMedium, color = Color.White)
                            Text("Stops: ${selectedRoute.stops.joinToString(" → ")}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        }
                    }
                    Button(
                        onClick = { onStartRoute(selectedRoute.code, weatherMode, timeMode) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HighwaySaffron,
                            contentColor = Color(0xFF1F1100)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("launch_selected_route_button")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("START JOURNEY", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun RouteCard(
    route: StateRouteSpec,
    selected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (selected) HighwaySaffron else MaterialTheme.colorScheme.outline
    Surface(
        color = if (selected) HighwaySaffron.copy(alpha = 0.14f) else AsphaltCard,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(if (selected) 2.dp else 1.dp, borderColor, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = route.hillColor,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(48.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(route.code, style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(route.stateName, style = MaterialTheme.typography.titleMedium, color = Color.White)
                Text(route.routeTitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${(route.distanceMeters / 1000f)} km", style = MaterialTheme.typography.labelSmall, color = PeacockTeal)
                    Text("${route.stops.size} stops", style = MaterialTheme.typography.labelSmall, color = BrassGold)
                    if (route.allowSnow) {
                        Text("Snow Zone", style = MaterialTheme.typography.labelSmall, color = Color(0xFFA5F3FC))
                    }
                }
            }
            Icon(Icons.Filled.Route, contentDescription = null, tint = if (selected) HighwaySaffron else MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
