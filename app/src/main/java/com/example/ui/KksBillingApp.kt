package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Fastfood
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.TableRestaurant
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppTab
import com.example.ui.components.DeveloperFooter
import com.example.ui.components.KksTopHeader
import com.example.ui.components.QuickTablePickerDialog
import com.example.ui.components.ThinGoldDivider
import com.example.ui.components.VoiceSearchDialog
import com.example.ui.screens.BillScreen
import com.example.ui.screens.OrderScreen
import com.example.ui.screens.SalesAndMenuScreen
import com.example.ui.screens.TablesScreen
import com.example.ui.theme.CardElevated
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianBg
import com.example.util.ShareFormatter

@Composable
fun KksBillingApp(vm: KksViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var showTablePicker by remember { mutableStateOf(false) }

    val filteredMenu = remember(
        state.menuItems,
        state.selectedSection,
        state.selectedCategory,
        state.parsedQuery
    ) { vm.getFilteredMenu() }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            vm.clearSnackbar()
        }
    }

    // Back from secondary tabs returns smoothly to Tables floor plan
    if (state.currentTab != AppTab.TABLES) {
        BackHandler {
            vm.selectTab(AppTab.TABLES)
        }
    }

    val currentOrderCount = state.currentOrder.itemCount

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        val isWide = maxWidth >= 720.dp

        Scaffold(
            containerColor = ObsidianBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = CardElevated,
                        contentColor = ChampagneGold
                    )
                }
            },
            bottomBar = {
                if (!isWide) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CharcoalSurface)
                            .navigationBarsPadding()
                    ) {
                        ThinGoldDivider()
                        NavigationBar(
                            containerColor = CharcoalSurface,
                            tonalElevation = 0.dp
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = state.currentTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { vm.selectTab(tab) },
                                    icon = { TabIcon(tab, currentOrderCount) },
                                    label = { Text(tab.label, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = ChampagneGold,
                                        selectedTextColor = ChampagneGold,
                                        indicatorColor = GoldContainer,
                                        unselectedIconColor = MutedSlate,
                                        unselectedTextColor = MutedSlate
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                )
                            }
                        }
                        DeveloperFooter()
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWide) {
                    NavigationRail(
                        containerColor = CharcoalSurface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = state.currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { vm.selectTab(tab) },
                                icon = { TabIcon(tab, currentOrderCount) },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ChampagneGold,
                                    selectedTextColor = ChampagneGold,
                                    indicatorColor = GoldContainer,
                                    unselectedIconColor = MutedSlate,
                                    unselectedTextColor = MutedSlate
                                )
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CharcoalSurface)
                            .statusBarsPadding()
                    ) {
                        KksTopHeader(
                            selectedTableId = state.selectedTableId,
                            runningCount = state.runningTableCount,
                            onTableBadgeClick = { showTablePicker = true }
                        )
                        ThinGoldDivider()
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        when (state.currentTab) {
                            AppTab.TABLES -> TablesScreen(
                                state = state,
                                onSelectTable = { vm.selectTable(it, openOrderTab = true) },
                                onSelectZone = vm::selectZone,
                                onToggleOccupied = vm::toggleOccupiedFilter,
                                onOpenVoice = { vm.setVoiceDialogVisible(true) }
                            )
                            AppTab.ORDER -> OrderScreen(
                                state = state,
                                filteredMenu = filteredMenu,
                                onSearchChange = vm::updateSearchQuery,
                                onOpenVoice = { vm.setVoiceDialogVisible(true) },
                                onSelectSection = vm::selectSection,
                                onSelectCategory = vm::selectCategory,
                                onAddItem = vm::addMenuItem,
                                onDecrementItem = vm::decrementMenuItem,
                                onAddExtraItem = vm::addExtraCustomItem,
                                onUpdatePrice = vm::updateMenuItemPrice,
                                onDeleteCustom = vm::deleteCustomMenuItem,
                                onQuickSendKot = {
                                    val kot = vm.createAndSendKot(null)
                                    if (kot != null) {
                                        ShareFormatter.shareText(
                                            context,
                                            "KOT #${kot.kotNumber} · ${kot.tableId}",
                                            ShareFormatter.formatKot(kot, state.currentOrder.waiterName)
                                        )
                                    }
                                },
                                onOpenBill = { vm.selectTab(AppTab.BILL) }
                            )
                            AppTab.BILL -> BillScreen(
                                state = state,
                                onChangeLineQty = vm::changeLineQty,
                                onRemoveOrVoidLine = vm::removeOrVoidLine,
                                onRestoreVoidedLine = vm::restoreVoidedLine,
                                onUpdateLineNote = vm::updateLineNote,
                                onAddExtraItem = vm::addExtraCustomItem,
                                onUpdateGuests = vm::updateGuests,
                                onUpdateWaiter = vm::updateWaiterName,
                                onToggleServiceCharge = vm::toggleServiceCharge,
                                onUpdateDiscount = vm::updateDiscount,
                                onSendKot = vm::createAndSendKot,
                                onSettleBill = vm::settleCurrentBill,
                                onClearTable = vm::clearActiveTable,
                                onGoToOrder = { vm.selectTab(AppTab.ORDER) }
                            )
                            AppTab.REPORTS -> SalesAndMenuScreen(
                                state = state,
                                onAddCustomDish = vm::addExtraCustomItem,
                                onUpdatePrice = vm::updateMenuItemPrice,
                                onDeleteCustom = vm::deleteCustomMenuItem,
                                onClearSales = vm::clearTodaySales
                            )
                        }
                    }

                    if (isWide) {
                        DeveloperFooter(modifier = Modifier.navigationBarsPadding())
                    }
                }
            }
        }
    }

    if (state.showVoiceDialog) {
        VoiceSearchDialog(
            onResult = vm::applyVoiceResult,
            onDismiss = { vm.setVoiceDialogVisible(false) }
        )
    }

    if (showTablePicker) {
        QuickTablePickerDialog(
            selectedTableId = state.selectedTableId,
            activeOrders = state.activeOrders,
            onPick = { vm.selectTable(it, openOrderTab = state.currentTab == AppTab.TABLES) },
            onDismiss = { showTablePicker = false }
        )
    }
}

@Composable
private fun TabIcon(tab: AppTab, billBadgeCount: Int) {
    val icon = when (tab) {
        AppTab.TABLES -> Icons.Rounded.TableRestaurant
        AppTab.ORDER -> Icons.Rounded.Fastfood
        AppTab.BILL -> Icons.Rounded.ReceiptLong
        AppTab.REPORTS -> Icons.Rounded.BarChart
    }
    if (tab == AppTab.BILL && billBadgeCount > 0) {
        BadgedBox(
            badge = {
                Badge(containerColor = ChampagneGold, contentColor = Color(0xFF1A140A)) {
                    Text("$billBadgeCount")
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = tab.label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = tab.label)
    }
}
