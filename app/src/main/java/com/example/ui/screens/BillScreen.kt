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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.LocalBar
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DiscountType
import com.example.model.OrderLineItem
import com.example.model.PaymentMode
import com.example.model.PrepStation
import com.example.ui.KksUiState
import com.example.ui.components.ExtraItemDialog
import com.example.ui.components.LineNoteDialog
import com.example.ui.components.QtyStepper
import com.example.ui.components.ThinGoldDivider
import com.example.ui.components.VoidLineDialog
import com.example.ui.theme.BarAmber
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CardElevated
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DangerContainer
import com.example.ui.theme.DangerRed
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WhatsAppGreen
import com.example.util.ShareFormatter

@Composable
fun BillScreen(
    state: KksUiState,
    onChangeLineQty: (String, Int) -> Unit,
    onRemoveOrVoidLine: (String, String) -> Unit,
    onRestoreVoidedLine: (String) -> Unit,
    onUpdateLineNote: (String, String) -> Unit,
    onAddExtraItem: (String, Int, Int, String, PrepStation, Boolean) -> Unit,
    onUpdateGuests: (Int) -> Unit,
    onUpdateWaiter: (String) -> Unit,
    onToggleServiceCharge: (Boolean) -> Unit,
    onUpdateDiscount: (DiscountType, Int) -> Unit,
    onSendKot: (PrepStation?) -> com.example.model.KotRecord?,
    onSettleBill: (PaymentMode) -> com.example.model.SettledBill?,
    onClearTable: () -> Unit,
    onGoToOrder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val order = state.currentOrder
    var noteLine by remember { mutableStateOf<OrderLineItem?>(null) }
    var voidLine by remember { mutableStateOf<OrderLineItem?>(null) }
    var showExtra by remember { mutableStateOf(false) }
    var selectedPayment by remember { mutableStateOf(PaymentMode.UPI) }
    var discountText by remember(order.discountValue, order.tableId) {
        mutableStateOf(if (order.discountValue > 0) order.discountValue.toString() else "")
    }
    var waiterText by remember(order.waiterName, order.tableId) { mutableStateOf(order.waiterName) }

    if (order.lines.isEmpty()) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(ObsidianBg)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.ReceiptLong,
                contentDescription = null,
                tint = ChampagneGold.copy(alpha = 0.6f),
                modifier = Modifier.size(56.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "Table ${order.tableId} is Empty",
                style = MaterialTheme.typography.headlineSmall.copy(color = IvoryText)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Add dishes, drinks, or voice-search items to generate KOT & Bill.",
                style = MaterialTheme.typography.bodyMedium.copy(color = MutedSlate)
            )
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onGoToOrder,
                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, tint = Color(0xFF1A140A))
                Spacer(Modifier.width(6.dp))
                Text("Take Order", color = Color(0xFF1A140A), fontWeight = FontWeight.Bold)
            }
        }
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        // Table & Staff Header Card
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CardElevated,
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "TABLE ${order.tableId}",
                                style = MaterialTheme.typography.titleLarge.copy(color = ChampagneGold)
                            )
                            Text(
                                "${order.itemCount} active · ${order.kotHistory.size} KOT sent",
                                style = MaterialTheme.typography.bodySmall.copy(color = MutedSlate)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = { showExtra = true },
                                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f))
                            ) {
                                Text("+ Extra", color = ChampagneGold)
                            }
                            TextButton(onClick = onClearTable) {
                                Text("Clear", color = DangerRed)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Guests", style = MaterialTheme.typography.labelSmall.copy(color = MutedSlate))
                            Spacer(Modifier.height(4.dp))
                            QtyStepper(
                                qty = order.guests,
                                onDecrement = { onUpdateGuests(-1) },
                                onIncrement = { onUpdateGuests(1) }
                            )
                        }
                        OutlinedTextField(
                            value = waiterText,
                            onValueChange = {
                                waiterText = it
                                onUpdateWaiter(it)
                            },
                            label = { Text("Waiter / Staff") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Order Lines (Active & Voided/Cut Items)
        items(order.lines, key = { it.lineId }) { line ->
            OrderLineCard(
                line = line,
                onDecrement = { onChangeLineQty(line.lineId, -1) },
                onIncrement = { onChangeLineQty(line.lineId, 1) },
                onEditNote = { noteLine = line },
                onCut = { voidLine = line },
                onRestore = { onRestoreVoidedLine(line.lineId) }
            )
        }

        // KOT Send & Share Actions
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CardElevated,
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "KOT · KITCHEN & BAR TICKETS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = ChampagneGold,
                            letterSpacing = 1.sp
                        )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val kot = onSendKot(null)
                                if (kot != null) {
                                    ShareFormatter.shareText(
                                        context,
                                        "KOT #${kot.kotNumber} · ${kot.tableId}",
                                        ShareFormatter.formatKot(kot, order.waiterName)
                                    )
                                }
                            },
                            enabled = order.pendingKotCount > 0,
                            colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("send_and_share_kot")
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, tint = Color(0xFF1A140A), modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (order.pendingKotCount > 0) "Send KOT (${order.pendingKotCount})" else "All Sent",
                                color = Color(0xFF1A140A),
                                maxLines = 1
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                ShareFormatter.shareToWhatsAppOrDefault(
                                    context,
                                    "Full Order · ${order.tableId}",
                                    ShareFormatter.formatFullOrderKot(order)
                                )
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Share All KOT", color = IvoryText, maxLines = 1)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val kot = onSendKot(PrepStation.KITCHEN)
                                if (kot != null) {
                                    ShareFormatter.shareText(
                                        context,
                                        "Kitchen KOT #${kot.kotNumber}",
                                        ShareFormatter.formatKot(kot, order.waiterName)
                                    )
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Restaurant, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Kitchen KOT", color = IvoryText, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                val kot = onSendKot(PrepStation.BAR)
                                if (kot != null) {
                                    ShareFormatter.shareText(
                                        context,
                                        "Bar BOT #${kot.kotNumber}",
                                        ShareFormatter.formatKot(kot, order.waiterName)
                                    )
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.LocalBar, contentDescription = null, tint = BarAmber, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Bar BOT", color = IvoryText, maxLines = 1)
                        }
                    }
                }
            }
        }

        // GST, Optional 5% Service Charge, Discount & Bill Summary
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
                        "BILL SUMMARY · KKS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = ChampagneGold,
                            letterSpacing = 1.sp
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = discountText,
                            onValueChange = { raw ->
                                val digits = raw.filter { it.isDigit() }
                                discountText = digits
                                onUpdateDiscount(order.discountType, digits.toIntOrNull() ?: 0)
                            },
                            label = { Text("Discount") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        DiscountType.entries.forEach { dt ->
                            FilterChip(
                                selected = order.discountType == dt,
                                onClick = {
                                    onUpdateDiscount(dt, discountText.toIntOrNull() ?: 0)
                                },
                                label = { Text(dt.label, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldContainer,
                                    selectedLabelColor = ChampagneGold
                                )
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Service Charge (5% Optional)", style = MaterialTheme.typography.bodyMedium)
                            Text("Toggle on/off per guest preference", style = MaterialTheme.typography.bodySmall.copy(color = MutedSlate))
                        }
                        Switch(
                            checked = order.includeServiceCharge,
                            onCheckedChange = onToggleServiceCharge,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color(0xFF1A140A),
                                checkedTrackColor = ChampagneGold
                            ),
                            modifier = Modifier.testTag("service_charge_toggle")
                        )
                    }

                    ThinGoldDivider()

                    BillLine("Subtotal", "₹${order.subtotal}")
                    if (order.discountAmount > 0) {
                        BillLine("Discount (${order.discountValue}${order.discountType.label})", "-₹${order.discountAmount}", SuccessGreen)
                    }
                    BillLine("GST (5% · 2.5% CGST + 2.5% SGST)", "₹${order.gstAmount}")
                    if (order.includeServiceCharge) {
                        BillLine("Service Charge (5%)", "₹${order.serviceChargeAmount}")
                    }
                    ThinGoldDivider()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "GRAND TOTAL",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = ChampagneGold,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            "₹${order.grandTotal}",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                color = IvoryText,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    // Share & Copy Bill Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                ShareFormatter.shareToWhatsAppOrDefault(
                                    context,
                                    "KKS Bill · ${order.tableId}",
                                    ShareFormatter.formatRunningBill(order, state.billCounter + 1)
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("share_bill_whatsapp")
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, tint = Color(0xFF06210E), modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Share Bill", color = Color(0xFF06210E), fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                ShareFormatter.copyToClipboard(
                                    context,
                                    "Bill",
                                    ShareFormatter.formatRunningBill(order, state.billCounter + 1)
                                )
                            }
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy bill", tint = IvoryText, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Copy", color = IvoryText)
                        }
                    }

                    // Payment Mode & Settle
                    Text(
                        "SETTLE PAYMENT MODE",
                        style = MaterialTheme.typography.labelSmall.copy(color = MutedSlate)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PaymentMode.entries.forEach { mode ->
                            FilterChip(
                                selected = selectedPayment == mode,
                                onClick = { selectedPayment = mode },
                                label = { Text(mode.label, maxLines = 1) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ChampagneGold,
                                    selectedLabelColor = Color(0xFF1A140A)
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Button(
                        onClick = {
                            val settled = onSettleBill(selectedPayment)
                            if (settled != null) {
                                ShareFormatter.shareText(
                                    context,
                                    "Paid Bill #${settled.billNumber}",
                                    ShareFormatter.formatSettledBill(settled)
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("settle_bill_btn")
                    ) {
                        Text(
                            "Settle ₹${order.grandTotal} via ${selectedPayment.label}",
                            color = Color(0xFF1A140A),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }

    noteLine?.let { target ->
        LineNoteDialog(
            line = target,
            onSave = { updated -> onUpdateLineNote(target.lineId, updated) },
            onDismiss = { noteLine = null }
        )
    }

    voidLine?.let { target ->
        VoidLineDialog(
            line = target,
            onConfirm = { reason -> onRemoveOrVoidLine(target.lineId, reason) },
            onDismiss = { voidLine = null }
        )
    }

    if (showExtra) {
        ExtraItemDialog(
            onAdd = onAddExtraItem,
            onDismiss = { showExtra = false }
        )
    }
}

@Composable
private fun OrderLineCard(
    line: OrderLineItem,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onEditNote: () -> Unit,
    onCut: () -> Unit,
    onRestore: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (line.isVoided) DangerContainer else CardElevated,
        border = BorderStroke(1.dp, if (line.isVoided) DangerRed.copy(alpha = 0.45f) else BorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = line.name,
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = if (line.isVoided) MutedSlate else IvoryText,
                                textDecoration = if (line.isVoided) TextDecoration.LineThrough else TextDecoration.None
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "₹${line.unitPrice} × ${line.qty}",
                            style = MaterialTheme.typography.labelSmall.copy(color = MutedSlate)
                        )
                        Text(
                            text = line.station.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (line.station == PrepStation.BAR) BarAmber else SuccessGreen
                            )
                        )
                        if (line.pendingKotQty > 0 && !line.isVoided) {
                            Text(
                                text = "NEW +${line.pendingKotQty}",
                                style = MaterialTheme.typography.labelSmall.copy(color = ChampagneGold)
                            )
                        }
                    }
                    if (line.note.isNotBlank()) {
                        Text(
                            text = "Note: ${line.note}",
                            style = MaterialTheme.typography.bodySmall.copy(color = ChampagneGold)
                        )
                    }
                    if (line.isVoided) {
                        Text(
                            text = "CANCELLED · ${line.voidReason}",
                            style = MaterialTheme.typography.labelSmall.copy(color = DangerRed)
                        )
                    }
                }
                Text(
                    text = if (line.isVoided) "₹0" else "₹${line.lineTotal}",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = if (line.isVoided) MutedSlate else ChampagneGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                )
            }

            Spacer(Modifier.height(8.dp))

            if (line.isVoided) {
                TextButton(onClick = onRestore) {
                    Icon(Icons.Rounded.Restore, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Undo Cancel", color = ChampagneGold)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    QtyStepper(
                        qty = line.qty,
                        onDecrement = onDecrement,
                        onIncrement = onIncrement
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        IconButton(onClick = onEditNote) {
                            Icon(
                                imageVector = Icons.Rounded.EditNote,
                                contentDescription = "Add kitchen or bar note",
                                tint = ChampagneGold
                            )
                        }
                        IconButton(
                            onClick = onCut,
                            modifier = Modifier.testTag("cut_item_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Cut or cancel wrong item",
                                tint = DangerRed
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BillLine(label: String, value: String, valueColor: Color = IvoryText) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium.copy(color = MutedSlate))
        Text(value, style = MaterialTheme.typography.labelMedium.copy(color = valueColor, fontWeight = FontWeight.SemiBold))
    }
}
