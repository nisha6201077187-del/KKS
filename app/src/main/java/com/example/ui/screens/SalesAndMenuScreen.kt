package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.MenuItem
import com.example.model.PaymentMode
import com.example.model.PrepStation
import com.example.ui.KksUiState
import com.example.ui.components.EditPriceDialog
import com.example.ui.components.ExtraItemDialog
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CardElevated
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DangerRed
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SuccessGreen
import com.example.util.ShareFormatter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SalesAndMenuScreen(
    state: KksUiState,
    onAddCustomDish: (String, Int, Int, String, PrepStation, Boolean) -> Unit,
    onUpdatePrice: (String, Int) -> Unit,
    onDeleteCustom: (String) -> Unit,
    onClearSales: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showMenuTab by remember { mutableStateOf(false) }
    var onlyCroppedFilter by remember { mutableStateOf(true) }
    var editingItem by remember { mutableStateOf<MenuItem?>(null) }
    var showAddDish by remember { mutableStateOf(false) }
    val timeFmt = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }

    val upiTotal = state.settledBills.filter { it.paymentMode == PaymentMode.UPI }.sumOf { it.grandTotal }
    val cashTotal = state.settledBills.filter { it.paymentMode == PaymentMode.CASH }.sumOf { it.grandTotal }
    val cardTotal = state.settledBills.filter { it.paymentMode == PaymentMode.CARD }.sumOf { it.grandTotal }

    val croppedCount = state.menuItems.count { it.isCroppedPrice }

    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = !showMenuTab,
                    onClick = { showMenuTab = false },
                    label = { Text("Sales Report (${state.settledBills.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ChampagneGold,
                        selectedLabelColor = Color(0xFF1A140A)
                    ),
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = showMenuTab,
                    onClick = { showMenuTab = true },
                    label = { Text("Menu Prices ($croppedCount!)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ChampagneGold,
                        selectedLabelColor = Color(0xFF1A140A)
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (!showMenuTab) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CardElevated,
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "DAILY REVENUE SUMMARY",
                            style = MaterialTheme.typography.labelSmall.copy(color = ChampagneGold)
                        )
                        Text(
                            "₹${state.todaySalesTotal}",
                            style = MaterialTheme.typography.displaySmall.copy(color = IvoryText)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MiniStat("UPI", "₹$upiTotal", Modifier.weight(1f))
                            MiniStat("Cash", "₹$cashTotal", Modifier.weight(1f))
                            MiniStat("Card", "₹$cardTotal", Modifier.weight(1f))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    ShareFormatter.shareToWhatsAppOrDefault(
                                        context,
                                        "KKS Daily Sales",
                                        ShareFormatter.formatDailySalesReport(state.settledBills)
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null, tint = Color(0xFF1A140A), modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Share Report", color = Color(0xFF1A140A), fontWeight = FontWeight.Bold)
                            }
                            if (state.settledBills.isNotEmpty()) {
                                OutlinedButton(onClick = onClearSales) {
                                    Icon(Icons.Rounded.DeleteSweep, contentDescription = "Reset day", tint = DangerRed, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Reset", color = DangerRed)
                                }
                            }
                        }
                    }
                }
            }

            if (state.settledBills.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "No settled bills yet today",
                            style = MaterialTheme.typography.bodyMedium.copy(color = MutedSlate)
                        )
                    }
                }
            } else {
                items(state.settledBills, key = { it.billNumber }) { bill ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CardElevated,
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Bill #${bill.billNumber} · ${bill.tableId}",
                                    style = MaterialTheme.typography.titleSmall.copy(color = IvoryText)
                                )
                                Text(
                                    "${timeFmt.format(Date(bill.timestamp))} · ${bill.paymentMode.label} · ${bill.waiterName}",
                                    style = MaterialTheme.typography.bodySmall.copy(color = MutedSlate)
                                )
                            }
                            Text(
                                "₹${bill.grandTotal}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = SuccessGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            IconButton(
                                onClick = {
                                    ShareFormatter.shareText(
                                        context,
                                        "Bill #${bill.billNumber}",
                                        ShareFormatter.formatSettledBill(bill)
                                    )
                                }
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = "Re-share bill", tint = ChampagneGold)
                            }
                        }
                    }
                }
            }
        } else {
            // Menu Manager & Cropped Price Editor
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = GoldContainer,
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Total Menu Items: ${state.menuItems.size} · Check Rates: $croppedCount",
                            style = MaterialTheme.typography.titleSmall.copy(color = ChampagneGold)
                        )
                        Text(
                            "Some menu photo edges were cropped. Tap any item to set its exact ₹ rate — it saves permanently.",
                            style = MaterialTheme.typography.bodySmall.copy(color = IvoryText)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = onlyCroppedFilter,
                                onClick = { onlyCroppedFilter = true },
                                label = { Text("Needs Rate Check ($croppedCount)") }
                            )
                            FilterChip(
                                selected = !onlyCroppedFilter,
                                onClick = { onlyCroppedFilter = false },
                                label = { Text("All Items") }
                            )
                        }
                        Button(
                            onClick = { showAddDish = true },
                            colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = Color(0xFF1A140A))
                            Spacer(Modifier.width(6.dp))
                            Text("Add New Menu Item", color = Color(0xFF1A140A), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            val itemsToShow = state.menuItems.filter { !onlyCroppedFilter || it.isCroppedPrice || it.isCustom }
            items(itemsToShow, key = { "mgr_${it.id}" }) { item ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CardElevated,
                    border = BorderStroke(1.dp, if (item.isCroppedPrice) Color(0xFFFBBF24).copy(alpha = 0.6f) else BorderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { editingItem = item }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                item.name,
                                style = MaterialTheme.typography.titleSmall.copy(color = IvoryText),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${item.category} · Code: ${item.code.uppercase()}",
                                style = MaterialTheme.typography.bodySmall.copy(color = MutedSlate)
                            )
                        }
                        Text(
                            "₹${item.price}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = ChampagneGold,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit price", tint = MutedSlate, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }

    editingItem?.let { item ->
        EditPriceDialog(
            item = item,
            onSave = { newPrice -> onUpdatePrice(item.id, newPrice) },
            onDeleteCustom = if (item.isCustom) ({ onDeleteCustom(item.id) }) else null,
            onDismiss = { editingItem = null }
        )
    }

    if (showAddDish) {
        ExtraItemDialog(
            onAdd = onAddCustomDish,
            onDismiss = { showAddDish = false }
        )
    }
}

@Composable
private fun MiniStat(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = ObsidianBg,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall.copy(color = MutedSlate))
            Spacer(Modifier.height(2.dp))
            Text(value, style = MaterialTheme.typography.labelMedium.copy(color = IvoryText, fontWeight = FontWeight.Bold))
        }
    }
}
