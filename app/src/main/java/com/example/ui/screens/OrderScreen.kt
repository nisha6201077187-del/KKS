package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GarrisonMenuCatalog
import com.example.model.MenuItem
import com.example.model.MenuSection
import com.example.model.PrepStation
import com.example.ui.KksUiState
import com.example.ui.components.DietaryDot
import com.example.ui.components.EditPriceDialog
import com.example.ui.components.ExtraItemDialog
import com.example.ui.components.QtyStepper
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CardElevated
import com.example.ui.theme.CardHighest
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SuccessGreen

@Composable
fun OrderScreen(
    state: KksUiState,
    filteredMenu: List<MenuItem>,
    onSearchChange: (String) -> Unit,
    onOpenVoice: () -> Unit,
    onSelectSection: (MenuSection) -> Unit,
    onSelectCategory: (String) -> Unit,
    onAddItem: (MenuItem, Int, Boolean) -> Unit,
    onDecrementItem: (String) -> Unit,
    onAddExtraItem: (String, Int, Int, String, PrepStation, Boolean) -> Unit,
    onUpdatePrice: (String, Int) -> Unit,
    onDeleteCustom: (String) -> Unit,
    onQuickSendKot: () -> Unit,
    onOpenBill: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showExtraDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<MenuItem?>(null) }

    val order = state.currentOrder
    val qtyByMenuId = remember(order.lines) {
        order.activeLines.groupBy { it.menuItemId }.mapValues { (_, list) -> list.sumOf { it.qty } }
    }
    val categories = remember(state.menuItems, state.selectedSection) {
        listOf("All") + state.menuItems
            .filter { state.selectedSection == MenuSection.ALL || it.section == state.selectedSection }
            .map { it.category }
            .distinct()
    }
    val favoriteItems = remember(state.menuItems) {
        val byId = state.menuItems.associateBy { it.id }
        GarrisonMenuCatalog.QUICK_FAVORITE_IDS.mapNotNull { byId[it] }
    }
    val topMatch = if (state.parsedQuery.term.isNotBlank()) filteredMenu.firstOrNull() else null

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Search + Fast Shortcut Code + Google-style Voice Search Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CharcoalSurface)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text(
                            "Search dish, code (2 nb, pm, kf6) or speak…",
                            style = MaterialTheme.typography.bodyMedium.copy(color = MutedSlate),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = ChampagneGold
                        )
                    },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (state.searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { onSearchChange("") },
                                    modifier = Modifier.testTag("clear_search_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear search",
                                        tint = MutedSlate
                                    )
                                }
                            }
                            IconButton(
                                onClick = onOpenVoice,
                                modifier = Modifier
                                    .padding(end = 4.dp)
                                    .clip(CircleShape)
                                    .background(GoldContainer)
                                    .testTag("voice_search_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Mic,
                                    contentDescription = "Google-style voice search",
                                    tint = ChampagneGold
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (topMatch != null) {
                                onAddItem(topMatch, state.parsedQuery.qty, true)
                            }
                        }
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChampagneGold,
                        unfocusedBorderColor = BorderSubtle,
                        focusedContainerColor = CardElevated,
                        unfocusedContainerColor = CardElevated,
                        focusedTextColor = IvoryText,
                        unfocusedTextColor = IvoryText,
                        cursorColor = ChampagneGold
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("menu_search_input")
                )

                // Live Fast-Type / Voice Qty Match Bar
                if (topMatch != null) {
                    val qty = state.parsedQuery.qty
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF153022),
                        border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onAddItem(topMatch, qty, true) }
                            .testTag("fast_match_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FlashOn,
                                    contentDescription = null,
                                    tint = SuccessGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Tap to Add: ${qty}× ${topMatch.name}",
                                    style = MaterialTheme.typography.labelLarge.copy(color = SuccessGreen),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "₹${topMatch.price * qty}",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = IvoryText,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }

                // Section Tabs + Extra Item Shortcut
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = GoldContainer,
                            border = BorderStroke(1.dp, ChampagneGold),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { showExtraDialog = true }
                                .testTag("extra_item_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    "Extra",
                                    style = MaterialTheme.typography.labelLarge.copy(color = ChampagneGold)
                                )
                            }
                        }
                    }
                    items(MenuSection.entries) { section ->
                        val selected = state.selectedSection == section
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectSection(section) },
                            label = { Text(section.label) },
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
                            )
                        )
                    }
                }

                // Category Chips (when browsing without typing)
                if (state.searchQuery.isBlank() && categories.size > 2) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(categories) { cat ->
                            val selected = state.selectedCategory == cat
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (selected) CardHighest else Color.Transparent,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) ChampagneGold.copy(alpha = 0.65f) else BorderSubtle
                                ),
                                modifier = Modifier
                                    .clickable { onSelectCategory(cat) }
                            ) {
                                Text(
                                    text = cat,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = if (selected) ChampagneGold else MutedSlate,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                    ),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Menu List
            LazyColumn(
                contentPadding = PaddingValues(
                    start = 12.dp,
                    end = 12.dp,
                    top = 8.dp,
                    bottom = if (order.activeLines.isNotEmpty()) 94.dp else 20.dp
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                // Quick-add favorites strip on initial browse
                if (state.searchQuery.isBlank() && state.selectedSection == MenuSection.ALL && state.selectedCategory == "All") {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "FAST SHORTCUTS · 1-TAP ADD",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = ChampagneGold,
                                    letterSpacing = 1.sp
                                )
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(favoriteItems, key = { "fav_${it.id}" }) { fav ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = CardElevated,
                                        border = BorderStroke(1.dp, BorderSubtle),
                                        modifier = Modifier
                                            .clickable { onAddItem(fav, 1, false) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = fav.code.uppercase(),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = ChampagneGold,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = fav.name.substringBefore(" (").take(14),
                                                style = MaterialTheme.typography.bodySmall.copy(color = IvoryText),
                                                maxLines = 1
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = "+₹${fav.price}",
                                                style = MaterialTheme.typography.labelSmall.copy(color = SuccessGreen)
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                        }
                    }
                }

                items(filteredMenu, key = { it.id }) { item ->
                    val qtyInOrder = qtyByMenuId[item.id] ?: 0
                    MenuItemRow(
                        item = item,
                        qtyInOrder = qtyInOrder,
                        onAdd = { onAddItem(item, 1, false) },
                        onDecrement = { onDecrementItem(item.id) },
                        onEditPrice = { editingItem = item }
                    )
                }

                if (filteredMenu.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 36.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                "No dish found for “${state.searchQuery}”",
                                style = MaterialTheme.typography.bodyMedium.copy(color = MutedSlate)
                            )
                            Button(
                                onClick = { showExtraDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, tint = Color(0xFF1A140A))
                                Spacer(Modifier.width(6.dp))
                                Text("Add as Extra Item", color = Color(0xFF1A140A))
                            }
                        }
                    }
                }
            }
        }

        // Sticky Bottom Cart Strip
        if (order.activeLines.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CardHighest,
                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.7f)),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${order.tableId} · ${order.itemCount} item${if (order.itemCount == 1) "" else "s"}",
                            style = MaterialTheme.typography.labelSmall.copy(color = ChampagneGold)
                        )
                        Text(
                            text = "₹${order.grandTotal} incl. GST",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = IvoryText,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (order.pendingKotCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = GoldContainer,
                                border = BorderStroke(1.dp, ChampagneGold),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable(onClick = onQuickSendKot)
                                    .testTag("sticky_send_kot")
                            ) {
                                Text(
                                    text = "KOT (${order.pendingKotCount})",
                                    style = MaterialTheme.typography.labelLarge.copy(color = ChampagneGold),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }
                        Button(
                            onClick = onOpenBill,
                            colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("sticky_open_bill")
                        ) {
                            Text("Bill", color = Color(0xFF1A140A), fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = Color(0xFF1A140A),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showExtraDialog) {
        ExtraItemDialog(
            onAdd = onAddExtraItem,
            onDismiss = { showExtraDialog = false }
        )
    }

    editingItem?.let { target ->
        EditPriceDialog(
            item = target,
            onSave = { newPrice -> onUpdatePrice(target.id, newPrice) },
            onDeleteCustom = if (target.isCustom) ({ onDeleteCustom(target.id) }) else null,
            onDismiss = { editingItem = null }
        )
    }
}

@Composable
private fun MenuItemRow(
    item: MenuItem,
    qtyInOrder: Int,
    onAdd: () -> Unit,
    onDecrement: () -> Unit,
    onEditPrice: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CardElevated,
        border = BorderStroke(
            1.dp,
            if (qtyInOrder > 0) ChampagneGold.copy(alpha = 0.55f) else BorderSubtle
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onAdd)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DietaryDot(item.dietary)
                    Surface(
                        shape = RoundedCornerShape(5.dp),
                        color = GoldContainer
                    ) {
                        Text(
                            text = item.code.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = ChampagneGold,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                    if (item.isCroppedPrice) {
                        Surface(
                            shape = RoundedCornerShape(5.dp),
                            color = Color(0xFF3E2610)
                        ) {
                            Text(
                                text = "CHECK ₹",
                                style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFFFBBF24)),
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                    if (item.isCustom) {
                        Surface(
                            shape = RoundedCornerShape(5.dp),
                            color = Color(0xFF153022)
                        ) {
                            Text(
                                text = "EXTRA",
                                style = MaterialTheme.typography.labelSmall.copy(color = SuccessGreen),
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = IvoryText,
                        fontSize = 14.sp
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Text(
                        text = "₹${item.price}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = ChampagneGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    )
                    Text(
                        text = item.category,
                        style = MaterialTheme.typography.bodySmall.copy(color = MutedSlate),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(
                onClick = onEditPrice,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "Edit item price",
                    tint = MutedSlate,
                    modifier = Modifier.size(16.dp)
                )
            }

            if (qtyInOrder > 0) {
                QtyStepper(
                    qty = qtyInOrder,
                    onDecrement = onDecrement,
                    onIncrement = onAdd
                )
            } else {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = GoldContainer,
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onAdd)
                ) {
                    Text(
                        text = "ADD",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = ChampagneGold,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}
