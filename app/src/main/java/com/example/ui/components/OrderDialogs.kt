package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.MenuItem
import com.example.model.OrderLineItem
import com.example.model.PrepStation
import com.example.model.QuickNotes
import com.example.model.TableDirectory
import com.example.model.TableOrder
import com.example.ui.theme.CardElevated
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DangerRed
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RunningTableBg

@Composable
fun ExtraItemDialog(
    onAdd: (name: String, price: Int, qty: Int, note: String, station: PrepStation, saveToMenu: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    var qty by remember { mutableIntStateOf(1) }
    var note by remember { mutableStateOf("") }
    var station by remember { mutableStateOf(PrepStation.KITCHEN) }
    var saveToMenu by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardElevated,
        title = {
            Text(
                "Add Extra / Custom Item",
                style = MaterialTheme.typography.titleLarge.copy(color = ChampagneGold)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Item Name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("extra_item_name")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Price (₹)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("extra_item_price")
                    )
                    QtyStepper(
                        qty = qty,
                        onDecrement = { if (qty > 1) qty-- },
                        onIncrement = { qty++ }
                    )
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Kitchen/Bar Note (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrepStation.entries.forEach { st ->
                        FilterChip(
                            selected = station == st,
                            onClick = { station = st },
                            label = { Text(st.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldContainer,
                                selectedLabelColor = ChampagneGold
                            )
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { saveToMenu = !saveToMenu }
                ) {
                    Checkbox(checked = saveToMenu, onCheckedChange = { saveToMenu = it })
                    Text("Save permanently in menu", style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            val price = priceText.toIntOrNull() ?: -1
            Button(
                onClick = { onAdd(name, price, qty, note, station, saveToMenu); onDismiss() },
                enabled = name.isNotBlank() && price >= 0,
                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold),
                modifier = Modifier.testTag("extra_item_confirm")
            ) {
                Text("Add Item", color = Color(0xFF1A140A))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = MutedSlate) }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LineNoteDialog(
    line: OrderLineItem,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var note by remember { mutableStateOf(line.note) }
    val presets = if (line.station == PrepStation.BAR) QuickNotes.BAR_NOTES else QuickNotes.KITCHEN_NOTES

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardElevated,
        title = { Text("Note · ${line.name}", style = MaterialTheme.typography.titleMedium.copy(color = ChampagneGold)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Cooking / serving note") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presets.forEach { preset ->
                        FilterChip(
                            selected = note.contains(preset, ignoreCase = true),
                            onClick = {
                                note = if (note.isBlank()) preset
                                else if (note.contains(preset, ignoreCase = true)) {
                                    note.replace(preset, "", ignoreCase = true)
                                        .replace(Regex("\\s*,\\s*,"), ",")
                                        .trim(' ', ',')
                                } else "$note, $preset"
                            },
                            label = { Text(preset, style = MaterialTheme.typography.bodySmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldContainer,
                                selectedLabelColor = ChampagneGold
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(note); onDismiss() },
                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold)
            ) {
                Text("Save Note", color = Color(0xFF1A140A))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = MutedSlate) }
        }
    )
}

@Composable
fun VoidLineDialog(
    line: OrderLineItem,
    onConfirm: (reason: String) -> Unit,
    onDismiss: () -> Unit
) {
    var reason by remember { mutableStateOf("Wrong item") }
    val reasons = listOf("Wrong item", "Guest cancelled", "Out of stock", "Duplicate KOT")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardElevated,
        title = {
            Text(
                if (line.sentQty == 0) "Cut Item?" else "Cancel Sent KOT Item?",
                style = MaterialTheme.typography.titleMedium.copy(color = DangerRed)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "${line.qty}× ${line.name} (₹${line.lineTotal})",
                    style = MaterialTheme.typography.bodyLarge.copy(color = IvoryText, fontWeight = FontWeight.SemiBold)
                )
                if (line.sentQty > 0) {
                    Text(
                        "Already sent to ${line.station.label} KOT — it will be marked CANCELLED in bill/KOT.",
                        style = MaterialTheme.typography.bodySmall.copy(color = MutedSlate)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        reasons.forEach { r ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (reason == r) GoldContainer else Color.Transparent,
                                border = BorderStroke(1.dp, if (reason == r) ChampagneGold else MutedSlate.copy(alpha = 0.3f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { reason = r }
                            ) {
                                Text(
                                    r,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = if (reason == r) ChampagneGold else IvoryText
                                    ),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(reason); onDismiss() },
                colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                modifier = Modifier.testTag("confirm_cut_item")
            ) {
                Text("Cut / Cancel", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Keep", color = MutedSlate) }
        }
    )
}

@Composable
fun EditPriceDialog(
    item: MenuItem,
    onSave: (Int) -> Unit,
    onDeleteCustom: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    var priceText by remember { mutableStateOf(item.price.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardElevated,
        title = { Text("Edit Price", style = MaterialTheme.typography.titleMedium.copy(color = ChampagneGold)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(item.name, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold))
                if (item.isCroppedPrice) {
                    Text(
                        "This item's price was cut off in the photo — enter the exact menu rate.",
                        style = MaterialTheme.typography.bodySmall.copy(color = ChampagneGold)
                    )
                }
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Rate (₹)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            val newPrice = priceText.toIntOrNull()
            Button(
                onClick = { if (newPrice != null) onSave(newPrice); onDismiss() },
                enabled = newPrice != null && newPrice >= 0,
                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold)
            ) {
                Text("Save ₹", color = Color(0xFF1A140A))
            }
        },
        dismissButton = {
            Row {
                if (onDeleteCustom != null) {
                    TextButton(onClick = { onDeleteCustom(); onDismiss() }) {
                        Text("Delete", color = DangerRed)
                    }
                    Spacer(Modifier.width(4.dp))
                }
                TextButton(onClick = onDismiss) { Text("Cancel", color = MutedSlate) }
            }
        }
    )
}

@Composable
fun QuickTablePickerDialog(
    selectedTableId: String,
    activeOrders: Map<String, TableOrder>,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardElevated,
        title = {
            Text(
                "Switch Table (34 Tables)",
                style = MaterialTheme.typography.titleMedium.copy(color = ChampagneGold)
            )
        },
        text = {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
            ) {
                items(TableDirectory.ALL_TABLES, key = { it.id }) { table ->
                    val order = activeOrders[table.id]
                    val running = order?.hasRunningItems == true
                    val selected = table.id == selectedTableId
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = when {
                            selected -> ChampagneGold
                            running -> RunningTableBg
                            else -> Color(0xFF232730)
                        },
                        border = BorderStroke(
                            1.dp,
                            when {
                                selected -> ChampagneGold
                                running -> ChampagneGold.copy(alpha = 0.6f)
                                else -> Color.Transparent
                            }
                        ),
                        modifier = Modifier
                            .height(50.dp)
                            .clickable { onPick(table.id); onDismiss() }
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                table.label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (selected) Color(0xFF1A140A) else IvoryText,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            if (running && order != null) {
                                Text(
                                    "₹${order.grandTotal}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (selected) Color(0xFF1A140A) else ChampagneGold
                                    )
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            OutlinedButton(onClick = onDismiss) { Text("Close", color = ChampagneGold) }
        }
    )
}
