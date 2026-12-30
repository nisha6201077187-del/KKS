package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.data.KksStore
import com.example.data.PersistedState
import com.example.model.AppTab
import com.example.model.DietaryType
import com.example.model.DiscountType
import com.example.model.GarrisonMenuCatalog
import com.example.model.KotLineSnapshot
import com.example.model.KotRecord
import com.example.model.MenuItem
import com.example.model.MenuSection
import com.example.model.OrderLineItem
import com.example.model.PaymentMode
import com.example.model.PrepStation
import com.example.model.SettledBill
import com.example.model.TableOrder
import com.example.model.TableZone
import com.example.util.ParsedFastQuery
import com.example.util.SmartQueryParser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale
import java.util.UUID

data class KksUiState(
    val currentTab: AppTab = AppTab.TABLES,
    val selectedTableId: String = "D1",
    val selectedZone: TableZone = TableZone.ALL,
    val showOnlyOccupied: Boolean = false,
    val selectedSection: MenuSection = MenuSection.ALL,
    val selectedCategory: String = "All",
    val searchQuery: String = "",
    val parsedQuery: ParsedFastQuery = ParsedFastQuery(1, ""),
    val activeOrders: Map<String, TableOrder> = emptyMap(),
    val menuItems: List<MenuItem> = GarrisonMenuCatalog.DEFAULT_ITEMS,
    val customItems: List<MenuItem> = emptyList(),
    val priceOverrides: Map<String, Int> = emptyMap(),
    val settledBills: List<SettledBill> = emptyList(),
    val kotCounter: Int = 100,
    val billCounter: Int = 1000,
    val defaultWaiter: String = "Karan",
    val showVoiceDialog: Boolean = false,
    val snackbarMessage: String? = null
) {
    val currentOrder: TableOrder
        get() = activeOrders[selectedTableId] ?: TableOrder(
            tableId = selectedTableId,
            waiterName = defaultWaiter
        )

    val runningTableCount: Int
        get() = activeOrders.values.count { it.hasRunningItems }

    val totalRunningAmount: Int
        get() = activeOrders.values.sumOf { if (it.activeLines.isNotEmpty()) it.grandTotal else 0 }

    val todaySalesTotal: Int
        get() = settledBills.sumOf { it.grandTotal }
}

class KksViewModel(application: Application) : AndroidViewModel(application) {
    private val store = KksStore(application)
    private val _uiState = MutableStateFlow(loadInitialState())
    val uiState: StateFlow<KksUiState> = _uiState.asStateFlow()

    private fun loadInitialState(): KksUiState {
        val loaded = store.load()
        return KksUiState(
            activeOrders = loaded.activeOrders,
            settledBills = loaded.settledBills,
            customItems = loaded.customItems,
            priceOverrides = loaded.priceOverrides,
            menuItems = store.resolveMenu(loaded.customItems, loaded.priceOverrides),
            kotCounter = loaded.kotCounter,
            billCounter = loaded.billCounter,
            defaultWaiter = loaded.defaultWaiter
        )
    }

    private fun persist(state: KksUiState) {
        store.saveAll(
            PersistedState(
                activeOrders = state.activeOrders,
                settledBills = state.settledBills,
                customItems = state.customItems,
                priceOverrides = state.priceOverrides,
                kotCounter = state.kotCounter,
                billCounter = state.billCounter,
                defaultWaiter = state.defaultWaiter
            )
        )
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun selectTable(tableId: String, openOrderTab: Boolean = true) {
        _uiState.update {
            it.copy(
                selectedTableId = tableId,
                currentTab = if (openOrderTab) AppTab.ORDER else it.currentTab
            )
        }
    }

    fun selectZone(zone: TableZone) {
        _uiState.update { it.copy(selectedZone = zone) }
    }

    fun toggleOccupiedFilter() {
        _uiState.update { it.copy(showOnlyOccupied = !it.showOnlyOccupied) }
    }

    fun selectSection(section: MenuSection) {
        _uiState.update { it.copy(selectedSection = section, selectedCategory = "All") }
    }

    fun selectCategory(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun updateSearchQuery(query: String) {
        val parsed = SmartQueryParser.parse(query)
        if (parsed.targetTableId != null) {
            _uiState.update {
                it.copy(
                    selectedTableId = parsed.targetTableId,
                    searchQuery = "",
                    parsedQuery = ParsedFastQuery(1, ""),
                    snackbarMessage = "Switched to Table ${parsed.targetTableId}"
                )
            }
            return
        }
        _uiState.update {
            it.copy(searchQuery = query, parsedQuery = parsed)
        }
    }

    fun applyVoiceResult(spokenRaw: String) {
        val cleaned = SmartQueryParser.cleanVoiceText(spokenRaw)
        val parsed = SmartQueryParser.parse(cleaned)
        if (parsed.targetTableId != null) {
            _uiState.update {
                it.copy(
                    selectedTableId = parsed.targetTableId,
                    searchQuery = "",
                    parsedQuery = ParsedFastQuery(1, ""),
                    showVoiceDialog = false,
                    currentTab = AppTab.ORDER,
                    snackbarMessage = "Opened Table ${parsed.targetTableId}"
                )
            }
            return
        }
        _uiState.update {
            it.copy(
                searchQuery = cleaned,
                parsedQuery = parsed,
                selectedSection = MenuSection.ALL,
                selectedCategory = "All",
                showVoiceDialog = false,
                currentTab = AppTab.ORDER
            )
        }
    }

    fun setVoiceDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showVoiceDialog = visible) }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(snackbarMessage = msg) }
    }

    fun getFilteredMenu(): List<MenuItem> {
        val state = _uiState.value
        val term = state.parsedQuery.term
        return state.menuItems.filter { item ->
            val sectionOk = state.selectedSection == MenuSection.ALL || item.section == state.selectedSection
            val categoryOk = state.selectedCategory == "All" || item.category == state.selectedCategory
            val queryOk = if (term.isBlank()) {
                true
            } else {
                val lowerName = item.name.lowercase(Locale.US)
                val lowerCode = item.code.lowercase(Locale.US)
                val lowerCat = item.category.lowercase(Locale.US)
                lowerCode == term ||
                    lowerCode.startsWith(term) ||
                    lowerName.contains(term) ||
                    lowerCat.contains(term) ||
                    term.split(" ").all { tok -> tok.isBlank() || lowerName.contains(tok) || lowerCode.contains(tok) }
            }
            sectionOk && categoryOk && queryOk
        }.sortedWith(
            compareByDescending<MenuItem> { term.isNotBlank() && it.code.equals(term, ignoreCase = true) }
                .thenByDescending { term.isNotBlank() && it.code.startsWith(term, ignoreCase = true) }
                .thenByDescending { term.isNotBlank() && it.name.startsWith(term, ignoreCase = true) }
                .thenBy { it.category }
                .thenBy { it.name }
        )
    }

    fun addMenuItem(item: MenuItem, qty: Int = 1, clearSearchAfter: Boolean = false) {
        val safeQty = qty.coerceAtLeast(1)
        _uiState.update { state ->
            val order = state.currentOrder
            val existingIdx = order.lines.indexOfFirst {
                !it.isVoided && !it.isCustom && it.menuItemId == item.id && it.note.isBlank()
            }
            val updatedLines = order.lines.toMutableList()
            if (existingIdx >= 0) {
                val cur = updatedLines[existingIdx]
                updatedLines[existingIdx] = cur.copy(qty = cur.qty + safeQty)
            } else {
                updatedLines.add(
                    OrderLineItem(
                        menuItemId = item.id,
                        name = item.name,
                        code = item.code,
                        unitPrice = item.price,
                        qty = safeQty,
                        sentQty = 0,
                        station = item.station
                    )
                )
            }
            val updatedOrder = order.copy(lines = updatedLines)
            val newMap = state.activeOrders.toMutableMap().apply { put(state.selectedTableId, updatedOrder) }
            state.copy(
                activeOrders = newMap,
                searchQuery = if (clearSearchAfter) "" else state.searchQuery,
                parsedQuery = if (clearSearchAfter) ParsedFastQuery(1, "") else state.parsedQuery,
                snackbarMessage = "+$safeQty ${item.name} → ${state.selectedTableId}"
            ).also(::persist)
        }
    }

    fun addExtraCustomItem(
        name: String,
        price: Int,
        qty: Int,
        note: String,
        station: PrepStation,
        saveToMenu: Boolean
    ) {
        val trimmed = name.trim()
        if (trimmed.isEmpty() || price < 0) return
        val safeQty = qty.coerceAtLeast(1)
        val itemId = "custom_${UUID.randomUUID().toString().take(8)}"
        val autoCode = trimmed.split(" ")
            .filter { it.isNotBlank() }
            .take(3)
            .joinToString("") { it.first().lowercaseChar().toString() }
            .ifBlank { "ext" }

        _uiState.update { state ->
            val customMenuEntry = if (saveToMenu) {
                MenuItem(
                    id = itemId,
                    name = trimmed,
                    code = autoCode,
                    category = "Custom Items",
                    section = if (station == PrepStation.BAR) MenuSection.BAR else MenuSection.FOOD,
                    price = price,
                    dietary = if (station == PrepStation.BAR) DietaryType.BAR else DietaryType.VEG,
                    station = station,
                    isCustom = true
                )
            } else null

            val newCustomList = if (customMenuEntry != null) state.customItems + customMenuEntry else state.customItems
            val order = state.currentOrder
            val newLine = OrderLineItem(
                menuItemId = itemId,
                name = trimmed,
                code = autoCode,
                unitPrice = price,
                qty = safeQty,
                note = note.trim(),
                station = station,
                isCustom = true
            )
            val newMap = state.activeOrders.toMutableMap().apply {
                put(state.selectedTableId, order.copy(lines = order.lines + newLine))
            }
            state.copy(
                activeOrders = newMap,
                customItems = newCustomList,
                menuItems = store.resolveMenu(newCustomList, state.priceOverrides),
                snackbarMessage = "Added extra: $safeQty× $trimmed (₹${price * safeQty})"
            ).also(::persist)
        }
    }

    fun decrementMenuItem(itemId: String) {
        _uiState.update { state ->
            val order = state.currentOrder
            val idx = order.lines.indexOfLast { !it.isVoided && it.menuItemId == itemId }
            if (idx < 0) return@update state
            val line = order.lines[idx]
            val updatedLines = order.lines.toMutableList()
            if (line.qty <= 1 && line.sentQty == 0) {
                updatedLines.removeAt(idx)
            } else if (line.qty > 1) {
                updatedLines[idx] = line.copy(qty = line.qty - 1)
            } else {
                updatedLines[idx] = line.copy(isVoided = true, voidReason = "Removed")
            }
            val newMap = state.activeOrders.toMutableMap()
            val updatedOrder = order.copy(lines = updatedLines)
            if (updatedOrder.lines.isEmpty() && updatedOrder.kotHistory.isEmpty()) {
                newMap.remove(state.selectedTableId)
            } else {
                newMap[state.selectedTableId] = updatedOrder
            }
            state.copy(activeOrders = newMap).also(::persist)
        }
    }

    fun changeLineQty(lineId: String, delta: Int) {
        _uiState.update { state ->
            val order = state.currentOrder
            val updatedLines = order.lines.mapNotNull { line ->
                if (line.lineId != lineId) return@mapNotNull line
                val newQty = line.qty + delta
                when {
                    newQty <= 0 && line.sentQty == 0 -> null
                    newQty <= 0 -> line.copy(isVoided = true, voidReason = "Cut")
                    else -> line.copy(qty = newQty)
                }
            }
            val newMap = state.activeOrders.toMutableMap()
            val updatedOrder = order.copy(lines = updatedLines)
            if (updatedOrder.lines.isEmpty() && updatedOrder.kotHistory.isEmpty()) {
                newMap.remove(state.selectedTableId)
            } else {
                newMap[state.selectedTableId] = updatedOrder
            }
            state.copy(activeOrders = newMap).also(::persist)
        }
    }

    fun removeOrVoidLine(lineId: String, reason: String) {
        _uiState.update { state ->
            val order = state.currentOrder
            val updatedLines = order.lines.mapNotNull { line ->
                if (line.lineId != lineId) return@mapNotNull line
                if (line.sentQty == 0) {
                    null // Not sent to kitchen yet — cut cleanly!
                } else {
                    line.copy(isVoided = true, voidReason = reason.ifBlank { "Wrong item" })
                }
            }
            val newMap = state.activeOrders.toMutableMap()
            val updatedOrder = order.copy(lines = updatedLines)
            if (updatedOrder.lines.isEmpty() && updatedOrder.kotHistory.isEmpty()) {
                newMap.remove(state.selectedTableId)
            } else {
                newMap[state.selectedTableId] = updatedOrder
            }
            state.copy(
                activeOrders = newMap,
                snackbarMessage = "Item cut from ${state.selectedTableId}"
            ).also(::persist)
        }
    }

    fun restoreVoidedLine(lineId: String) {
        _uiState.update { state ->
            val order = state.currentOrder
            val updatedLines = order.lines.map { line ->
                if (line.lineId == lineId) line.copy(isVoided = false, voidReason = "") else line
            }
            val newMap = state.activeOrders.toMutableMap().apply {
                put(state.selectedTableId, order.copy(lines = updatedLines))
            }
            state.copy(activeOrders = newMap).also(::persist)
        }
    }

    fun updateLineNote(lineId: String, note: String) {
        _uiState.update { state ->
            val order = state.currentOrder
            val updatedLines = order.lines.map { line ->
                if (line.lineId == lineId) line.copy(note = note.trim()) else line
            }
            val newMap = state.activeOrders.toMutableMap().apply {
                put(state.selectedTableId, order.copy(lines = updatedLines))
            }
            state.copy(activeOrders = newMap).also(::persist)
        }
    }

    fun updateGuests(delta: Int) {
        _uiState.update { state ->
            val order = state.currentOrder
            val updatedOrder = order.copy(guests = (order.guests + delta).coerceIn(1, 40))
            val newMap = state.activeOrders.toMutableMap().apply { put(state.selectedTableId, updatedOrder) }
            state.copy(activeOrders = newMap).also(::persist)
        }
    }

    fun updateWaiterName(name: String) {
        val clean = name.trim().ifBlank { "Karan" }
        _uiState.update { state ->
            val order = state.currentOrder.copy(waiterName = clean)
            val newMap = state.activeOrders.toMutableMap().apply { put(state.selectedTableId, order) }
            state.copy(activeOrders = newMap, defaultWaiter = clean).also(::persist)
        }
    }

    fun toggleServiceCharge(enabled: Boolean) {
        _uiState.update { state ->
            val order = state.currentOrder.copy(includeServiceCharge = enabled)
            val newMap = state.activeOrders.toMutableMap().apply { put(state.selectedTableId, order) }
            state.copy(activeOrders = newMap).also(::persist)
        }
    }

    fun updateDiscount(type: DiscountType, value: Int) {
        _uiState.update { state ->
            val clamped = if (type == DiscountType.PERCENT) value.coerceIn(0, 100) else value.coerceAtLeast(0)
            val order = state.currentOrder.copy(discountType = type, discountValue = clamped)
            val newMap = state.activeOrders.toMutableMap().apply { put(state.selectedTableId, order) }
            state.copy(activeOrders = newMap).also(::persist)
        }
    }

    fun clearActiveTable() {
        _uiState.update { state ->
            val newMap = state.activeOrders.toMutableMap().apply { remove(state.selectedTableId) }
            state.copy(
                activeOrders = newMap,
                snackbarMessage = "Table ${state.selectedTableId} cleared"
            ).also(::persist)
        }
    }

    fun createAndSendKot(stationFilter: PrepStation? = null): KotRecord? {
        val state = _uiState.value
        val order = state.currentOrder
        val pendingLines = order.activeLines.filter {
            it.pendingKotQty > 0 && (stationFilter == null || it.station == stationFilter)
        }
        if (pendingLines.isEmpty()) {
            showMessage(
                if (stationFilter != null) "No new ${stationFilter.label} items to send"
                else "No new items pending KOT"
            )
            return null
        }

        val kotNo = state.kotCounter + 1
        val stationLabel = stationFilter?.label ?: when {
            pendingLines.all { it.station == PrepStation.BAR } -> "BAR BOT"
            pendingLines.all { it.station == PrepStation.KITCHEN } -> "KITCHEN"
            else -> "KITCHEN + BAR"
        }
        val snapshots = pendingLines.map { line ->
            KotLineSnapshot(
                name = line.name,
                code = line.code,
                qty = line.pendingKotQty,
                note = line.note,
                station = line.station
            )
        }
        val kot = KotRecord(
            kotNumber = kotNo,
            tableId = order.tableId,
            timestamp = System.currentTimeMillis(),
            station = stationLabel,
            items = snapshots
        )

        val pendingIds = pendingLines.map { it.lineId }.toSet()
        val updatedLines = order.lines.map { line ->
            if (line.lineId in pendingIds) line.copy(sentQty = line.qty) else line
        }
        val updatedOrder = order.copy(
            lines = updatedLines,
            kotHistory = listOf(kot) + order.kotHistory
        )

        _uiState.update { s ->
            val newMap = s.activeOrders.toMutableMap().apply { put(s.selectedTableId, updatedOrder) }
            s.copy(
                activeOrders = newMap,
                kotCounter = kotNo,
                snackbarMessage = "KOT #$kotNo sent for ${order.tableId}!"
            ).also(::persist)
        }
        return kot
    }

    fun settleCurrentBill(paymentMode: PaymentMode): SettledBill? {
        val state = _uiState.value
        val order = state.currentOrder
        if (order.activeLines.isEmpty()) {
            showMessage("Add items before settling bill")
            return null
        }
        val billNo = state.billCounter + 1
        val bill = SettledBill(
            billNumber = billNo,
            tableId = order.tableId,
            timestamp = System.currentTimeMillis(),
            waiterName = order.waiterName,
            guests = order.guests,
            paymentMode = paymentMode,
            lines = order.lines,
            subtotal = order.subtotal,
            discountAmount = order.discountAmount,
            gstAmount = order.gstAmount,
            serviceChargeAmount = order.serviceChargeAmount,
            includeServiceCharge = order.includeServiceCharge,
            grandTotal = order.grandTotal
        )
        _uiState.update { s ->
            val newMap = s.activeOrders.toMutableMap().apply { remove(s.selectedTableId) }
            s.copy(
                activeOrders = newMap,
                settledBills = listOf(bill) + s.settledBills,
                billCounter = billNo,
                currentTab = AppTab.TABLES,
                snackbarMessage = "Bill #$billNo settled (${paymentMode.label}) ₹${bill.grandTotal}"
            ).also(::persist)
        }
        return bill
    }

    fun updateMenuItemPrice(itemId: String, newPrice: Int) {
        if (newPrice < 0) return
        _uiState.update { state ->
            val isCustom = state.customItems.any { it.id == itemId }
            val newCustom = if (isCustom) {
                state.customItems.map { if (it.id == itemId) it.copy(price = newPrice) else it }
            } else state.customItems
            val newOverrides = if (!isCustom) {
                state.priceOverrides.toMutableMap().apply { put(itemId, newPrice) }
            } else state.priceOverrides
            state.copy(
                customItems = newCustom,
                priceOverrides = newOverrides,
                menuItems = store.resolveMenu(newCustom, newOverrides),
                snackbarMessage = "Price updated to ₹$newPrice"
            ).also(::persist)
        }
    }

    fun deleteCustomMenuItem(itemId: String) {
        _uiState.update { state ->
            val newCustom = state.customItems.filterNot { it.id == itemId }
            state.copy(
                customItems = newCustom,
                menuItems = store.resolveMenu(newCustom, state.priceOverrides),
                snackbarMessage = "Custom item deleted"
            ).also(::persist)
        }
    }

    fun clearTodaySales() {
        _uiState.update { state ->
            state.copy(
                settledBills = emptyList(),
                snackbarMessage = "Daily sales cleared"
            ).also(::persist)
        }
    }
}
