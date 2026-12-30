package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.DiningTable
import com.example.model.TableDirectory
import com.example.model.TableOrder
import com.example.model.TableZone
import com.example.ui.KksUiState
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CardElevated
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RunningTableBg
import com.example.ui.theme.SuccessGreen

@Composable
fun TablesScreen(
    state: KksUiState,
    onSelectTable: (String) -> Unit,
    onSelectZone: (TableZone) -> Unit,
    onToggleOccupied: () -> Unit,
    onOpenVoice: () -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredTables = TableDirectory.ALL_TABLES.filter { table ->
        val zoneMatch = state.selectedZone == TableZone.ALL || table.zone == state.selectedZone
        val occupied = state.activeOrders[table.id]?.hasRunningItems == true
        val statusMatch = !state.showOnlyOccupied || occupied
        zoneMatch && statusMatch
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 104.dp),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        // Hero Banner with Garrison Lounge ambiance + KPIs
        item(span = { GridItemSpan(maxLineSpan) }) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CardElevated,
                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.height(132.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.garrison_lounge_banner_1798632183900),
                        contentDescription = "KKS ambiance",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xBB0E0F12),
                                        Color(0xEE0E0F12)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "FLOOR PLAN · 34 TABLES",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = ChampagneGold,
                                        letterSpacing = 1.4.sp
                                    )
                                )
                                Text(
                                    text = "Tap table for instant KOT",
                                    style = MaterialTheme.typography.titleMedium.copy(color = IvoryText)
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = ChampagneGold,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clickable(onClick = onOpenVoice)
                                    .testTag("tables_voice_btn")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Mic,
                                        contentDescription = "Voice search dish or jump to table",
                                        tint = Color(0xFF1A140A),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            KpiPill(
                                label = "Running",
                                value = "${state.runningTableCount}/34",
                                accent = ChampagneGold,
                                modifier = Modifier.weight(1f)
                            )
                            KpiPill(
                                label = "Live ₹",
                                value = "₹${state.totalRunningAmount}",
                                accent = IvoryText,
                                modifier = Modifier.weight(1f)
                            )
                            KpiPill(
                                label = "Sales",
                                value = "₹${state.todaySalesTotal}",
                                accent = SuccessGreen,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Zone Filter Chips
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(TableZone.entries) { zone ->
                        val selected = state.selectedZone == zone
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectZone(zone) },
                            label = {
                                Text(
                                    text = zone.shortLabel,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = CardElevated,
                                labelColor = MutedSlate,
                                selectedContainerColor = ChampagneGold,
                                selectedLabelColor = Color(0xFF1A140A)
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = BorderSubtle,
                                selectedBorderColor = ChampagneGold
                            ),
                            modifier = Modifier.testTag("zone_${zone.shortLabel}")
                        )
                    }
                    item {
                        FilterChip(
                            selected = state.showOnlyOccupied,
                            onClick = onToggleOccupied,
                            label = { Text("Active Only") },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = CardElevated,
                                labelColor = MutedSlate,
                                selectedContainerColor = GoldContainer,
                                selectedLabelColor = ChampagneGold
                            ),
                            modifier = Modifier.testTag("filter_active_tables")
                        )
                    }
                }
            }
        }

        // Table Grid Cards
        items(filteredTables, key = { it.id }) { table ->
            val order = state.activeOrders[table.id]
            TableTileCard(
                table = table,
                order = order,
                isSelected = table.id == state.selectedTableId,
                onClick = { onSelectTable(table.id) }
            )
        }

        if (filteredTables.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ReceiptLong,
                        contentDescription = null,
                        tint = MutedSlate,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "No running tables in this zone",
                        style = MaterialTheme.typography.bodyMedium.copy(color = MutedSlate)
                    )
                }
            }
        }
    }
}

@Composable
private fun KpiPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xAA1D2027),
        border = BorderStroke(1.dp, BorderSubtle.copy(alpha = 0.7f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(color = MutedSlate),
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = accent,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TableTileCard(
    table: DiningTable,
    order: TableOrder?,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val isRunning = order?.hasRunningItems == true
    val bgColor = when {
        isRunning -> RunningTableBg
        else -> CardElevated
    }
    val borderColor = when {
        isRunning -> ChampagneGold
        isSelected -> ChampagneGold.copy(alpha = 0.55f)
        else -> BorderSubtle
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(if (isRunning) 1.5.dp else 1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .height(94.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("table_card_${table.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = table.label,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = if (isRunning) ChampagneGold else IvoryText,
                        fontWeight = FontWeight.Bold
                    )
                )
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (isRunning) ChampagneGold else MutedSlate.copy(alpha = 0.35f))
                )
            }

            if (isRunning && order != null) {
                Column {
                    Text(
                        text = "₹${order.grandTotal}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = IvoryText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        ),
                        maxLines = 1
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Group,
                            contentDescription = null,
                            tint = MutedSlate,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = "${order.guests} · ${order.itemCount} item${if (order.itemCount == 1) "" else "s"}",
                            style = MaterialTheme.typography.bodySmall.copy(color = MutedSlate),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            } else {
                Text(
                    text = "Available",
                    style = MaterialTheme.typography.bodySmall.copy(color = MutedSlate.copy(alpha = 0.7f))
                )
            }
        }
    }
}
