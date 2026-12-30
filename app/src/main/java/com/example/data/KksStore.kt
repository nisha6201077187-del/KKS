package com.example.data

import android.content.Context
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
import org.json.JSONArray
import org.json.JSONObject

data class PersistedState(
    val activeOrders: Map<String, TableOrder>,
    val settledBills: List<SettledBill>,
    val customItems: List<MenuItem>,
    val priceOverrides: Map<String, Int>,
    val kotCounter: Int,
    val billCounter: Int,
    val defaultWaiter: String
)

class KksStore(context: Context) {
    private val prefs = context.getSharedPreferences("kks_garrison_store", Context.MODE_PRIVATE)

    fun load(): PersistedState {
        return PersistedState(
            activeOrders = loadActiveOrders(),
            settledBills = loadSettledBills(),
            customItems = loadCustomItems(),
            priceOverrides = loadPriceOverrides(),
            kotCounter = prefs.getInt(KEY_KOT_COUNTER, 100),
            billCounter = prefs.getInt(KEY_BILL_COUNTER, 1000),
            defaultWaiter = prefs.getString(KEY_DEFAULT_WAITER, "Karan") ?: "Karan"
        )
    }

    fun saveAll(state: PersistedState) {
        prefs.edit()
            .putString(KEY_ACTIVE_ORDERS, encodeActiveOrders(state.activeOrders))
            .putString(KEY_SETTLED_BILLS, encodeSettledBills(state.settledBills))
            .putString(KEY_CUSTOM_ITEMS, encodeCustomItems(state.customItems))
            .putString(KEY_PRICE_OVERRIDES, encodePriceOverrides(state.priceOverrides))
            .putInt(KEY_KOT_COUNTER, state.kotCounter)
            .putInt(KEY_BILL_COUNTER, state.billCounter)
            .putString(KEY_DEFAULT_WAITER, state.defaultWaiter)
            .apply()
    }

    fun resolveMenu(customItems: List<MenuItem>, priceOverrides: Map<String, Int>): List<MenuItem> {
        val defaults = GarrisonMenuCatalog.DEFAULT_ITEMS.map { item ->
            val overridePrice = priceOverrides[item.id]
            if (overridePrice != null) item.copy(price = overridePrice, isCroppedPrice = false) else item
        }
        return defaults + customItems
    }

    private fun encodeActiveOrders(map: Map<String, TableOrder>): String {
        val root = JSONObject()
        map.forEach { (tableId, order) ->
            if (order.lines.isEmpty() && order.kotHistory.isEmpty()) return@forEach
            val obj = JSONObject().apply {
                put("tableId", order.tableId)
                put("guests", order.guests)
                put("waiterName", order.waiterName)
                put("includeServiceCharge", order.includeServiceCharge)
                put("discountType", order.discountType.name)
                put("discountValue", order.discountValue)
                put("openedAt", order.openedAt)
                put("lines", encodeLines(order.lines))
                put("kots", encodeKots(order.kotHistory))
            }
            root.put(tableId, obj)
        }
        return root.toString()
    }

    private fun loadActiveOrders(): Map<String, TableOrder> {
        val raw = prefs.getString(KEY_ACTIVE_ORDERS, null) ?: return emptyMap()
        return runCatching {
            val root = JSONObject(raw)
            val result = mutableMapOf<String, TableOrder>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val obj = root.getJSONObject(key)
                result[key] = TableOrder(
                    tableId = obj.getString("tableId"),
                    guests = obj.optInt("guests", 2),
                    waiterName = obj.optString("waiterName", "Karan"),
                    includeServiceCharge = obj.optBoolean("includeServiceCharge", false),
                    discountType = runCatching { DiscountType.valueOf(obj.optString("discountType", "PERCENT")) }.getOrDefault(DiscountType.PERCENT),
                    discountValue = obj.optInt("discountValue", 0),
                    openedAt = obj.optLong("openedAt", System.currentTimeMillis()),
                    lines = decodeLines(obj.optJSONArray("lines")),
                    kotHistory = decodeKots(obj.optJSONArray("kots"))
                )
            }
            result
        }.getOrDefault(emptyMap())
    }

    private fun encodeLines(lines: List<OrderLineItem>): JSONArray {
        return JSONArray().apply {
            lines.forEach { line ->
                put(JSONObject().apply {
                    put("lineId", line.lineId)
                    put("menuItemId", line.menuItemId)
                    put("name", line.name)
                    put("code", line.code)
                    put("unitPrice", line.unitPrice)
                    put("qty", line.qty)
                    put("sentQty", line.sentQty)
                    put("note", line.note)
                    put("station", line.station.name)
                    put("isCustom", line.isCustom)
                    put("isVoided", line.isVoided)
                    put("voidReason", line.voidReason)
                })
            }
        }
    }

    private fun decodeLines(arr: JSONArray?): List<OrderLineItem> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    OrderLineItem(
                        lineId = o.getString("lineId"),
                        menuItemId = o.getString("menuItemId"),
                        name = o.getString("name"),
                        code = o.optString("code", ""),
                        unitPrice = o.getInt("unitPrice"),
                        qty = o.getInt("qty"),
                        sentQty = o.optInt("sentQty", 0),
                        note = o.optString("note", ""),
                        station = runCatching { PrepStation.valueOf(o.optString("station", "KITCHEN")) }.getOrDefault(PrepStation.KITCHEN),
                        isCustom = o.optBoolean("isCustom", false),
                        isVoided = o.optBoolean("isVoided", false),
                        voidReason = o.optString("voidReason", "")
                    )
                )
            }
        }
    }

    private fun encodeKots(kots: List<KotRecord>): JSONArray {
        return JSONArray().apply {
            kots.forEach { k ->
                val items = JSONArray().apply {
                    k.items.forEach { s ->
                        put(JSONObject().apply {
                            put("name", s.name)
                            put("code", s.code)
                            put("qty", s.qty)
                            put("note", s.note)
                            put("station", s.station.name)
                        })
                    }
                }
                put(JSONObject().apply {
                    put("kotNumber", k.kotNumber)
                    put("tableId", k.tableId)
                    put("timestamp", k.timestamp)
                    put("station", k.station)
                    put("items", items)
                })
            }
        }
    }

    private fun decodeKots(arr: JSONArray?): List<KotRecord> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val itemsArr = o.optJSONArray("items")
                val snaps = buildList {
                    if (itemsArr != null) {
                        for (j in 0 until itemsArr.length()) {
                            val s = itemsArr.getJSONObject(j)
                            add(
                                KotLineSnapshot(
                                    name = s.getString("name"),
                                    code = s.optString("code", ""),
                                    qty = s.getInt("qty"),
                                    note = s.optString("note", ""),
                                    station = runCatching { PrepStation.valueOf(s.optString("station", "KITCHEN")) }.getOrDefault(PrepStation.KITCHEN)
                                )
                            )
                        }
                    }
                }
                add(
                    KotRecord(
                        kotNumber = o.getInt("kotNumber"),
                        tableId = o.getString("tableId"),
                        timestamp = o.getLong("timestamp"),
                        station = o.optString("station", "ALL"),
                        items = snaps
                    )
                )
            }
        }
    }

    private fun encodeSettledBills(bills: List<SettledBill>): String {
        val arr = JSONArray()
        bills.take(200).forEach { b ->
            arr.put(JSONObject().apply {
                put("billNumber", b.billNumber)
                put("tableId", b.tableId)
                put("timestamp", b.timestamp)
                put("waiterName", b.waiterName)
                put("guests", b.guests)
                put("paymentMode", b.paymentMode.name)
                put("lines", encodeLines(b.lines))
                put("subtotal", b.subtotal)
                put("discountAmount", b.discountAmount)
                put("gstAmount", b.gstAmount)
                put("serviceChargeAmount", b.serviceChargeAmount)
                put("includeServiceCharge", b.includeServiceCharge)
                put("grandTotal", b.grandTotal)
            })
        }
        return arr.toString()
    }

    private fun loadSettledBills(): List<SettledBill> {
        val raw = prefs.getString(KEY_SETTLED_BILLS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        SettledBill(
                            billNumber = o.getInt("billNumber"),
                            tableId = o.getString("tableId"),
                            timestamp = o.getLong("timestamp"),
                            waiterName = o.optString("waiterName", "Karan"),
                            guests = o.optInt("guests", 2),
                            paymentMode = runCatching { PaymentMode.valueOf(o.optString("paymentMode", "UPI")) }.getOrDefault(PaymentMode.UPI),
                            lines = decodeLines(o.optJSONArray("lines")),
                            subtotal = o.getInt("subtotal"),
                            discountAmount = o.optInt("discountAmount", 0),
                            gstAmount = o.optInt("gstAmount", 0),
                            serviceChargeAmount = o.optInt("serviceChargeAmount", 0),
                            includeServiceCharge = o.optBoolean("includeServiceCharge", false),
                            grandTotal = o.getInt("grandTotal")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeCustomItems(items: List<MenuItem>): String {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(JSONObject().apply {
                put("id", item.id)
                put("name", item.name)
                put("code", item.code)
                put("category", item.category)
                put("section", item.section.name)
                put("price", item.price)
                put("dietary", item.dietary.name)
                put("station", item.station.name)
                put("description", item.description)
            })
        }
        return arr.toString()
    }

    private fun loadCustomItems(): List<MenuItem> {
        val raw = prefs.getString(KEY_CUSTOM_ITEMS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        MenuItem(
                            id = o.getString("id"),
                            name = o.getString("name"),
                            code = o.optString("code", "ext"),
                            category = o.optString("category", "Custom Items"),
                            section = runCatching { MenuSection.valueOf(o.optString("section", "FOOD")) }.getOrDefault(MenuSection.FOOD),
                            price = o.getInt("price"),
                            dietary = runCatching { DietaryType.valueOf(o.optString("dietary", "VEG")) }.getOrDefault(DietaryType.VEG),
                            station = runCatching { PrepStation.valueOf(o.optString("station", "KITCHEN")) }.getOrDefault(PrepStation.KITCHEN),
                            description = o.optString("description", ""),
                            isCustom = true
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodePriceOverrides(map: Map<String, Int>): String {
        val obj = JSONObject()
        map.forEach { (id, price) -> obj.put(id, price) }
        return obj.toString()
    }

    private fun loadPriceOverrides(): Map<String, Int> {
        val raw = prefs.getString(KEY_PRICE_OVERRIDES, null) ?: return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            val result = mutableMapOf<String, Int>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                result[key] = obj.getInt(key)
            }
            result
        }.getOrDefault(emptyMap())
    }

    companion object {
        private const val KEY_ACTIVE_ORDERS = "active_orders"
        private const val KEY_SETTLED_BILLS = "settled_bills"
        private const val KEY_CUSTOM_ITEMS = "custom_items"
        private const val KEY_PRICE_OVERRIDES = "price_overrides"
        private const val KEY_KOT_COUNTER = "kot_counter"
        private const val KEY_BILL_COUNTER = "bill_counter"
        private const val KEY_DEFAULT_WAITER = "default_waiter"
    }
}
