package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.example.model.KotRecord
import com.example.model.PaymentMode
import com.example.model.SettledBill
import com.example.model.TableOrder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ShareFormatter {
    private val dateTimeFmt = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    private val timeFmt = SimpleDateFormat("hh:mm a", Locale.getDefault())

    fun formatKot(kot: KotRecord, waiterName: String): String = buildString {
        appendLine("================================")
        appendLine("           KKS KOT")
        appendLine("================================")
        appendLine("KOT No : #${kot.kotNumber}  [${kot.station}]")
        appendLine("Table  : ${kot.tableId}")
        appendLine("Time   : ${timeFmt.format(Date(kot.timestamp))}")
        appendLine("Staff  : $waiterName")
        appendLine("--------------------------------")
        kot.items.forEach { item ->
            val codeTag = if (item.code.isNotBlank()) " (${item.code.uppercase()})" else ""
            appendLine("${item.qty} x ${item.name}$codeTag")
            if (item.note.isNotBlank()) {
                appendLine("    >> NOTE: ${item.note}")
            }
        }
        appendLine("--------------------------------")
        appendLine("Total Qty : ${kot.items.sumOf { it.qty }}")
        appendLine("App: KKS | Dev: Karan K Singh")
    }

    fun formatFullOrderKot(order: TableOrder): String = buildString {
        appendLine("================================")
        appendLine("          KKS ORDER")
        appendLine("================================")
        appendLine("Table  : ${order.tableId}  |  Guests: ${order.guests}")
        appendLine("Time   : ${timeFmt.format(Date())}")
        appendLine("Staff  : ${order.waiterName}")
        appendLine("--------------------------------")
        order.activeLines.forEach { line ->
            appendLine("${line.qty} x ${line.name} [${line.station.label}]")
            if (line.note.isNotBlank()) appendLine("    >> ${line.note}")
        }
        val voided = order.lines.filter { it.isVoided }
        if (voided.isNotEmpty()) {
            appendLine("---- CANCELLED / CUT ITEMS -----")
            voided.forEach { line ->
                val reason = if (line.voidReason.isNotBlank()) " (${line.voidReason})" else ""
                appendLine("X ${line.qty} x ${line.name}$reason")
            }
        }
        appendLine("--------------------------------")
        appendLine("App: KKS | Dev: Karan K Singh")
    }

    fun formatRunningBill(order: TableOrder, provisionalBillNo: Int): String = buildString {
        appendLine("================================")
        appendLine("              KKS")
        appendLine("        Fast Billing POS")
        appendLine("================================")
        appendLine("Bill   : #$provisionalBillNo (Provisional)")
        appendLine("Table  : ${order.tableId}  |  Guests: ${order.guests}")
        appendLine("Date   : ${dateTimeFmt.format(Date())}")
        appendLine("Staff  : ${order.waiterName}")
        appendLine("--------------------------------")
        appendLine("QTY  ITEM                   AMT")
        appendLine("--------------------------------")
        order.activeLines.forEach { line ->
            val nameTrim = line.name.take(20).padEnd(20)
            val qtyPad = "${line.qty}x".padEnd(4)
            appendLine("$qtyPad $nameTrim ₹${line.lineTotal}")
            if (line.note.isNotBlank()) appendLine("     (${line.note})")
        }
        appendLine("--------------------------------")
        appendLine("Subtotal             : ₹${order.subtotal}")
        if (order.discountAmount > 0) {
            appendLine("Discount             : -₹${order.discountAmount}")
        }
        val cgst = order.gstAmount / 2.0
        appendLine("CGST (2.5%)          : ₹${formatHalf(cgst)}")
        appendLine("SGST (2.5%)          : ₹${formatHalf(order.gstAmount - cgst)}")
        if (order.includeServiceCharge) {
            appendLine("Service Charge (5%)  : ₹${order.serviceChargeAmount}")
        }
        appendLine("================================")
        appendLine("GRAND TOTAL          : ₹${order.grandTotal}")
        appendLine("================================")
        appendLine("5% Govt tax & 5% SC (optional)")
        appendLine("Thank you for dining with us!")
        appendLine("Powered by KKS · Karan K Singh")
    }

    fun formatSettledBill(bill: SettledBill): String = buildString {
        appendLine("================================")
        appendLine("              KKS")
        appendLine("        Fast Billing POS")
        appendLine("================================")
        appendLine("Bill   : #${bill.billNumber}  [PAID - ${bill.paymentMode.label}]")
        appendLine("Table  : ${bill.tableId}  |  Guests: ${bill.guests}")
        appendLine("Date   : ${dateTimeFmt.format(Date(bill.timestamp))}")
        appendLine("Staff  : ${bill.waiterName}")
        appendLine("--------------------------------")
        bill.lines.filter { !it.isVoided }.forEach { line ->
            val nameTrim = line.name.take(20).padEnd(20)
            val qtyPad = "${line.qty}x".padEnd(4)
            appendLine("$qtyPad $nameTrim ₹${line.lineTotal}")
        }
        appendLine("--------------------------------")
        appendLine("Subtotal             : ₹${bill.subtotal}")
        if (bill.discountAmount > 0) {
            appendLine("Discount             : -₹${bill.discountAmount}")
        }
        appendLine("GST (5%)             : ₹${bill.gstAmount}")
        if (bill.includeServiceCharge && bill.serviceChargeAmount > 0) {
            appendLine("Service Charge (5%)  : ₹${bill.serviceChargeAmount}")
        }
        appendLine("================================")
        appendLine("TOTAL PAID           : ₹${bill.grandTotal}")
        appendLine("================================")
        appendLine("Thank you for visiting!")
        appendLine("Powered by KKS · Karan K Singh")
    }

    fun formatDailySalesReport(bills: List<SettledBill>): String = buildString {
        val total = bills.sumOf { it.grandTotal }
        val gst = bills.sumOf { it.gstAmount }
        val sc = bills.sumOf { it.serviceChargeAmount }
        val disc = bills.sumOf { it.discountAmount }
        val upi = bills.filter { it.paymentMode == PaymentMode.UPI }.sumOf { it.grandTotal }
        val cash = bills.filter { it.paymentMode == PaymentMode.CASH }.sumOf { it.grandTotal }
        val card = bills.filter { it.paymentMode == PaymentMode.CARD }.sumOf { it.grandTotal }
        val split = bills.filter { it.paymentMode == PaymentMode.SPLIT }.sumOf { it.grandTotal }

        appendLine("================================")
        appendLine("       KKS DAILY REPORT")
        appendLine("================================")
        appendLine("Generated : ${dateTimeFmt.format(Date())}")
        appendLine("Total Bills : ${bills.size}")
        appendLine("Total Sales : ₹$total")
        appendLine("--------------------------------")
        appendLine("UPI   : ₹$upi")
        appendLine("Cash  : ₹$cash")
        appendLine("Card  : ₹$card")
        if (split > 0) appendLine("Split : ₹$split")
        appendLine("--------------------------------")
        appendLine("Total GST      : ₹$gst")
        appendLine("Service Charge : ₹$sc")
        appendLine("Discounts      : ₹$disc")
        appendLine("================================")
        appendLine("Powered by KKS · Karan K Singh")
    }

    fun shareText(context: Context, title: String, content: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, content)
        }
        context.startActivity(Intent.createChooser(sendIntent, title))
    }

    fun shareToWhatsAppOrDefault(context: Context, title: String, content: String) {
        val waIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, content)
            setPackage("com.whatsapp")
        }
        runCatching {
            context.startActivity(waIntent)
        }.onFailure {
            shareText(context, title, content)
        }
    }

    fun copyToClipboard(context: Context, label: String, content: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText(label, content))
        Toast.makeText(context, "$label copied", Toast.LENGTH_SHORT).show()
    }

    private fun formatHalf(v: Double): String {
        return if (v % 1.0 == 0.0) v.toInt().toString() else String.format(Locale.US, "%.1f", v)
    }
}
