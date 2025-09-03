package com.pelisoft.utils

import android.bluetooth.BluetoothAdapter
import android.content.Context
import android.graphics.BitmapFactory
import android.util.Log
import android.widget.Toast
import com.dantsu.escposprinter.EscPosPrinter
import com.dantsu.escposprinter.connection.bluetooth.BluetoothConnection
import com.dantsu.escposprinter.connection.bluetooth.BluetoothPrintersConnections
import com.dantsu.escposprinter.textparser.PrinterTextParserImg
import com.pelisoft.R
import com.pelisoft.models.CartItem
import com.pelisoft.models.PrintReport
import com.pelisoft.models.Receipt
import com.pelisoft.models.SaleReportRecords
import com.pelisoft.models.YearlySaleRecords
import okhttp3.internal.Util
import java.io.IOException

object PrinterManager {

    private val btAdapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()
    private var btConnection: BluetoothConnection? = null
    private var printer: EscPosPrinter? = null

    fun connectPrinter(context: Context): Boolean {
        try {
            val address = Utility.getSharedPreference(context, Constants.printerAddress)
            if (address.isNullOrEmpty()) {
                Log.e("PrinterManager", "No saved printer found")
                return false
            }

            val printerDevice = btAdapter?.bondedDevices?.find { it.address == address }
            if (printerDevice != null) {
                btConnection = BluetoothConnection(printerDevice)
                btConnection?.connect()
                printer = EscPosPrinter(btConnection, 203, 58f, 32)
                return true
            } else {
                Log.e("PrinterManager", "Saved printer not found in bonded devices")
            }
        } catch (e: IOException) {
            Log.e("PrinterManager", "Failed to connect to printer", e)
        }
        return false
    }

    fun disconnectPrinter() {
        try {
            btConnection?.disconnect()
            printer = null
        } catch (e: IOException) {
            Log.e("PrinterManager", "Error closing connection", e)
        }
    }


//    fun connectPrinter(device: BluetoothDevice, context: Context): Boolean {
//        return try {
//            btSocket = device.createRfcommSocketToServiceRecord(applicationUUID)
//            btSocket?.connect()
//            btDevice = BluetoothConnection(device)
//            printer = EscPosPrinter(btDevice, 203, 48f, 32)
//            true
//        } catch (e: Exception) {
//            e.printStackTrace()
//            false
//        }
//    }
//
//    fun disconnectPrinter() {
//        try {
//            btSocket?.close()
//            Log.d("PrinterManager", "Printer socket closed")
//        } catch (e: IOException) {
//            Log.e("PrinterManager", "Error closing socket", e)
//        }
//    }

    fun printReceipt(mContext: Context, data: Receipt) {

        try {

            if (printer == null) {
                throw IllegalStateException("Printer not connected")
            }

            // Initialize Bluetooth Connection
            val printer = EscPosPrinter(BluetoothPrintersConnections.selectFirstPaired(), 203, 48f, 32)

            // Load Logo
            val logo = BitmapFactory.decodeResource(mContext.resources, R.drawable.logo)
            val logoData = PrinterTextParserImg.bitmapToHexadecimalString(printer, logo)

            // Header with Logo
            val receipt = StringBuilder()
            receipt.append("[C]<img>").append(logoData).append("</img>\n")
            receipt.append("[C]${mContext.resources.getString(R.string.address)}\n")
            receipt.append("[C]${mContext.resources.getString(R.string.label_line_two)}\n")
            receipt.append("[C]${mContext.resources.getString(R.string.label_line_three)}\n")
            receipt.append("[C]================================\n")
            receipt.append("[L]Customer Name : ${data.customer.customerName}\n")
            receipt.append("[L]Invoice No.: ${data.invoiceID} [R]Date: ${Utility.getDate("d-MM-yy")}\n")
            receipt.append("[C]================================\n")

            // Define Product List

            // Calculate Total Amount
            var totalAmount = 0
            var totalDiscount = 0.0


            // Print Header
//            receipt.append("[L]Product[C]Qty[R]Price\n")
//            receipt.append("[L]--------------------------------\n")

            // Print Products
            for (product in data.items) {

                val amt = product.rate.toInt() * product.qty

                if(product.isDiscountApplied) {
                    totalDiscount += if(product.discountType == DISCOUNTS.FLAT) {
                        product.discount.toDouble()
                    } else {
                        val discount = (product.discount.toDouble() / 100) * amt.toDouble()
                        Log.e("discount %", "$discount")
                        discount
                    }
                }


                receipt.append(
                    formatProductLine(
                        product.productName,
                        product.qty.toString(),
                        amt.toString()
                    )
                )

                totalAmount += amt
            }

            val totalDiscountStr = Utility.roundOff(totalDiscount, "#")
            val totalAmtStr = Utility.roundOff((totalAmount - totalDiscount), "#")

            // Print Total "₹" +

            receipt.append("[L]--------------------------------\n")
            receipt.append("[L]Gross Total[R]").append(totalAmount).append("\n")
            receipt.append("[L]Discount[R]").append("-").append(totalDiscountStr).append("\n")
            receipt.append("[L]--------------------------------\n")
            receipt.append("[L]Total[R]").append(totalAmtStr).append("\n")

            //Print Footer
            receipt.append("[L]********************************\n")
            receipt.append("[C]*Thank You*\n")
            receipt.append("[C]*Follow us on Instagram*\n\n")

            // Print QR Code
            receipt.append("[C]<qrcode size='20'>https://yourwebsite.com</qrcode>\n")

            // Send to Printer
            printer.printFormattedText(receipt.toString())

            Log.e("Print Job", receipt.toString())

        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }

    }

    fun <T> printReport(mContext: Context, data: PrintReport<T>) {

        try {

            if (printer == null) {
                throw IllegalStateException("Printer not connected")
            }

            // Initialize Bluetooth Connection
            val printer = EscPosPrinter(BluetoothPrintersConnections.selectFirstPaired(), 203, 48f, 32)



            // Header with Logo
            val receipt = StringBuilder()
            receipt.append("[C]<b>${mContext.resources.getString(R.string.app_name)}</b>\n")
            receipt.append("[C]${data.reportType}\n")
            receipt.append("[C]${data.reportDuration}\n")
            receipt.append("[C]================================\n")

            // Define Product List

            // Calculate Total Amount
            var totalAmount = 0
            var totalQty = 0

            when (data.items.firstOrNull()) {

                is SaleReportRecords -> {

                    // Print Header
                    receipt.append("[L]Product[R]Qty[R]Price\n")
                    receipt.append("[L]--------------------------------\n")

                    // Print Products
                    data.items.forEach { product ->

                        product as SaleReportRecords

                        receipt.append(
                            formatProductLine(
                                product.productName,
                                product.quantitySold,
                                product.amount
                            )
                        )

                        totalAmount += product.amount.toInt()
                        totalQty += product.quantitySold.toInt()
                    }

                    // Print Total "₹" +

                    receipt.append("[L]--------------------------------\n")
                    receipt.append("[L]Total[R]").append(totalQty).append("[R]").append(totalAmount).append("\n")

                }

//                is YearlySaleRecords -> {
//
//                    // Print Header
//                    receipt.append("[L]Product[R]Qty[R]Price\n")
//                    receipt.append("[L]--------------------------------\n")
//
//                    // Print Products
//                    data.items.forEach { product ->
//
//                        product as SaleReportRecords
//
//                        receipt.append(
//                            formatProductLine(
//                                product.productName,
//                                product.quantitySold,
//                                product.amount
//                            )
//                        )
//
//                        totalAmount += product.amount.toInt()
//                        totalQty += product.quantitySold.toInt()
//                    }
//
//                    // Print Total "₹" +
//
//                    receipt.append("[L]--------------------------------\n")
//                    receipt.append("[L]Total[R]").append(totalQty).append("[R]").append(totalAmount).append("\n")
//
//                }

                else -> "Unknown list type"
            }





            // Send to Printer
            printer.printFormattedText(receipt.toString())

            Log.e("Print Job", receipt.toString())

        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }

    }

    private fun formatProductLine(
        name: String,
        qty: String,
        price: String,
    ): String? {

        val nameWidth = 16 // Adjust as per your printer width

        val formattedText = java.lang.StringBuilder()

        // Break product name into multiple lines if needed
        val nameLines: List<String> = splitByLength(name, nameWidth)

        // First line with quantity and price
        formattedText.append("[L]").append(nameLines[0]) // First part of product name
            .append("[R]").append(qty) // Quantity
            .append("[R]").append(price).append("\n") // Price

        // Additional lines for long product names
        for (i in 1 until nameLines.size) {
            formattedText.append("[L]").append(nameLines[i]).append("\n")
        }
        return formattedText.toString()
    }

    // Helper Function to Split Long Product Names
    private fun splitByLength(text: String, length: Int): List<String> {
        var text = text
        val lines: MutableList<String> = ArrayList()
        while (text.length > length) {
            lines.add(text.substring(0, length))
            text = text.substring(length)
        }
        lines.add(text) // Add remaining part
        return lines
    }

}