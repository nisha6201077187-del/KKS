package com.example.model

import java.util.UUID
import kotlin.math.roundToInt

enum class TableZone(val label: String, val shortLabel: String) {
    ALL("All Tables", "ALL"),
    D("Dining (D)", "D"),
    DJ("DJ Zone", "DJ"),
    PDR("Private Dining", "PDR"),
    C("Zone C", "C"),
    CT("Cocktail (CT)", "CT"),
    BC("Bar Counter (BC)", "BC"),
    E("Exterior (E)", "E")
}

data class DiningTable(
    val id: String,
    val label: String,
    val zone: TableZone
)

object TableDirectory {
    val ALL_TABLES: List<DiningTable> = buildList {
        (1..6).forEach { add(DiningTable("D$it", "D$it", TableZone.D)) }
        (1..5).forEach { add(DiningTable("DJ$it", "DJ$it", TableZone.DJ)) }
        (1..4).forEach { add(DiningTable("PDR$it", "PDR$it", TableZone.PDR)) }
        (1..5).forEach { add(DiningTable("C$it", "C$it", TableZone.C)) }
        (1..5).forEach { add(DiningTable("CT$it", "CT$it", TableZone.CT)) }
        (1..5).forEach { add(DiningTable("BC$it", "BC$it", TableZone.BC)) }
        (1..4).forEach { add(DiningTable("E$it", "E$it", TableZone.E)) }
    }
}

enum class MenuSection(val label: String) {
    ALL("All"),
    FOOD("Food"),
    BAR("Bar"),
    MOCKTAILS("Mocktails"),
    BEVERAGES("Drinks"),
    DESSERTS("Desserts")
}

enum class DietaryType {
    VEG,
    NON_VEG,
    DRINK,
    BAR
}

enum class PrepStation(val label: String) {
    KITCHEN("KITCHEN"),
    BAR("BAR")
}

data class MenuItem(
    val id: String,
    val name: String,
    val code: String,
    val category: String,
    val section: MenuSection,
    val price: Int,
    val dietary: DietaryType,
    val station: PrepStation = if (section == MenuSection.BAR || section == MenuSection.MOCKTAILS || section == MenuSection.BEVERAGES) PrepStation.BAR else PrepStation.KITCHEN,
    val description: String = "",
    val isCroppedPrice: Boolean = false,
    val isCustom: Boolean = false
)

enum class DiscountType(val label: String) {
    PERCENT("%"),
    FLAT("₹")
}

enum class PaymentMode(val label: String) {
    UPI("UPI"),
    CASH("Cash"),
    CARD("Card"),
    SPLIT("Split")
}

data class OrderLineItem(
    val lineId: String = UUID.randomUUID().toString(),
    val menuItemId: String,
    val name: String,
    val code: String,
    val unitPrice: Int,
    val qty: Int,
    val sentQty: Int = 0,
    val note: String = "",
    val station: PrepStation = PrepStation.KITCHEN,
    val isCustom: Boolean = false,
    val isVoided: Boolean = false,
    val voidReason: String = ""
) {
    val activeQty: Int get() = if (isVoided) 0 else qty
    val pendingKotQty: Int get() = if (isVoided) 0 else (qty - sentQty).coerceAtLeast(0)
    val lineTotal: Int get() = activeQty * unitPrice
}

data class KotRecord(
    val kotNumber: Int,
    val tableId: String,
    val timestamp: Long,
    val station: String,
    val items: List<KotLineSnapshot>
)

data class KotLineSnapshot(
    val name: String,
    val code: String,
    val qty: Int,
    val note: String,
    val station: PrepStation
)

data class TableOrder(
    val tableId: String,
    val guests: Int = 2,
    val waiterName: String = "Karan",
    val lines: List<OrderLineItem> = emptyList(),
    val kotHistory: List<KotRecord> = emptyList(),
    val includeServiceCharge: Boolean = false,
    val discountType: DiscountType = DiscountType.PERCENT,
    val discountValue: Int = 0,
    val openedAt: Long = System.currentTimeMillis()
) {
    val activeLines: List<OrderLineItem> get() = lines.filter { !it.isVoided && it.qty > 0 }
    val itemCount: Int get() = activeLines.sumOf { it.qty }
    val pendingKotCount: Int get() = activeLines.sumOf { it.pendingKotQty }
    val subtotal: Int get() = activeLines.sumOf { it.lineTotal }

    val discountAmount: Int
        get() = when (discountType) {
            DiscountType.PERCENT -> ((subtotal * discountValue.coerceIn(0, 100)) / 100.0).roundToInt()
            DiscountType.FLAT -> discountValue.coerceIn(0, subtotal)
        }

    val taxableAmount: Int get() = (subtotal - discountAmount).coerceAtLeast(0)
    val gstAmount: Int get() = (taxableAmount * 0.05).roundToInt()
    val serviceChargeAmount: Int get() = if (includeServiceCharge) (taxableAmount * 0.05).roundToInt() else 0
    val grandTotal: Int get() = taxableAmount + gstAmount + serviceChargeAmount
    val hasRunningItems: Boolean get() = activeLines.isNotEmpty() || kotHistory.isNotEmpty()
}

data class SettledBill(
    val billNumber: Int,
    val tableId: String,
    val timestamp: Long,
    val waiterName: String,
    val guests: Int,
    val paymentMode: PaymentMode,
    val lines: List<OrderLineItem>,
    val subtotal: Int,
    val discountAmount: Int,
    val gstAmount: Int,
    val serviceChargeAmount: Int,
    val includeServiceCharge: Boolean,
    val grandTotal: Int
)

object QuickNotes {
    val KITCHEN_NOTES = listOf(
        "Less Spicy", "Spicy", "Jain", "No Onion", "Extra Butter", "Crispy", "Well Done", "Medium", "Rare", "Parcel"
    )
    val BAR_NOTES = listOf(
        "No Ice", "Less Ice", "Extra Ice", "With Soda", "With Tonic", "With Coke", "With Water", "Neat", "On Rocks", "Salt Rim"
    )
}

enum class AppTab(val label: String) {
    TABLES("Tables"),
    ORDER("Order"),
    BILL("Bill"),
    REPORTS("Sales")
}
