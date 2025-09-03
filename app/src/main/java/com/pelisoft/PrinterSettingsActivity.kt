package com.pelisoft


import android.app.PendingIntent
import android.app.ProgressDialog
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.BitmapFactory
import android.hardware.usb.UsbConstants
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.os.Bundle
import android.util.DisplayMetrics
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.AdapterView.OnItemClickListener
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.AppCompatButton
import androidx.appcompat.widget.AppCompatSpinner
import com.dantsu.escposprinter.EscPosPrinter
import com.dantsu.escposprinter.connection.bluetooth.BluetoothConnection
import com.dantsu.escposprinter.connection.bluetooth.BluetoothPrintersConnections
import com.dantsu.escposprinter.connection.usb.UsbConnection
import com.dantsu.escposprinter.exceptions.EscPosConnectionException
import com.dantsu.escposprinter.textparser.PrinterTextParserImg
import com.pelisoft.models.CartItem
import com.pelisoft.utils.Constants
import com.pelisoft.utils.PrinterManager
import com.pelisoft.utils.UnicodeFormatter
import com.pelisoft.utils.Utility
import okhttp3.internal.Util
import java.io.IOException
import java.io.OutputStream
import java.nio.ByteBuffer
import java.util.UUID

class PrinterSettingsActivity : BaseActivity() {

    private lateinit var spinnerPrinterType: AppCompatSpinner
    private lateinit var listViewPrinters: ListView
    private val ACTION_USB_PERMISSION = "com.pelisoft.USB_PERMISSION"
    private lateinit var usbManager: UsbManager




    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setView(R.layout.activity_printer_settings, resources.getString(R.string.printerSettings))

        spinnerPrinterType = findViewById(R.id.printerSettings_typeSpinner)
        listViewPrinters = findViewById(R.id.devicesListView)

        usbManager = getSystemService(Context.USB_SERVICE) as UsbManager

        val printerTypes = arrayOf("Bluetooth", "USB")
        spinnerPrinterType.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, printerTypes)

        spinnerPrinterType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                when (printerTypes[position]) {
                    "Bluetooth" -> listBluetoothPrinters()
                    "USB" -> listUsbPrinters()
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

//        registerReceiver(usbPermissionReceiver, IntentFilter(ACTION_USB_PERMISSION), RECEIVER_NOT_EXPORTED)

//        registerReceiver(usbPermissionReceiver, IntentFilter(ACTION_USB_PERMISSION), Context.RECEIVER_EXPORTED)

        registerReceiver(usbPermissionReceiver, IntentFilter(ACTION_USB_PERMISSION), RECEIVER_EXPORTED)



    }

//    private fun listBluetoothPrinters() {
//        val bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
//        val pairedDevices: Set<BluetoothDevice>? = bluetoothAdapter?.bondedDevices
//
//        val printerNames = pairedDevices?.map { it.name + "\n" + it.address } ?: emptyList()
//        listViewPrinters.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, printerNames)
//
//        listViewPrinters.setOnItemClickListener { _, _, position, _ ->
//            val selected = printerNames[position].split("\n")
//            val name = selected[0]
//            val address = selected[1]
//
//            savePrinterPrefs("Bluetooth", name, address)
//
//            val connection = BluetoothConnection(address)
//            try {
//                connection.connect()
//                val printer = EscPosPrinter(connection, 203, 48f, 32)
//                printer.printFormattedText("[C]<b>Printer Connected!</b>\n")
//                Toast.makeText(this, "Bluetooth printer connected", Toast.LENGTH_SHORT).show()
//            } catch (e: EscPosConnectionException) {
//                e.printStackTrace()
//                Toast.makeText(this, "Failed to connect: ${e.message}", Toast.LENGTH_SHORT).show()
//            }
//        }
//    }

    private fun listBluetoothPrinters() {
        val bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()

        if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled) {
            Toast.makeText(this, "Bluetooth is disabled or not available", Toast.LENGTH_SHORT).show()
            return
        }

        val pairedDevices: Set<BluetoothDevice> = bluetoothAdapter.bondedDevices

        if (pairedDevices.isEmpty()) {
            Toast.makeText(this, "No paired Bluetooth printers found", Toast.LENGTH_SHORT).show()
            return
        }

        val deviceList = pairedDevices.toList()
        val deviceNames = deviceList.map { "${it.name} (${it.address})" }

        listViewPrinters.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, deviceNames)

        listViewPrinters.setOnItemClickListener { _, _, position, _ ->
            val selectedDevice = deviceList[position]
            val deviceName = selectedDevice.name
            val deviceAddress = selectedDevice.address

            // Save to shared preferences
            savePrinterPrefs("Bluetooth", deviceName, deviceAddress)

            // Try connecting
            connectBluetoothPrinter(deviceAddress)
        }
    }

    private fun connectBluetoothPrinter(address: String) {
        try {
            val bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()

            if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled) {
                Toast.makeText(this, "Bluetooth is not enabled", Toast.LENGTH_SHORT).show()
                return
            }

            val device = bluetoothAdapter.getRemoteDevice(address)
            val connection = BluetoothConnection(device)

            val printer = EscPosPrinter(connection, 203, 48f, 32)
            printer.printFormattedText("[C]<b>Bluetooth Printer Connected!</b>\n")
            Toast.makeText(this, "Bluetooth printer connected", Toast.LENGTH_SHORT).show()

        } catch (e: EscPosConnectionException) {
            e.printStackTrace()
            Toast.makeText(this, "Bluetooth connection failed: ${e.message}", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Unexpected error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun listUsbPrinters() {
        val usbDevices = usbManager.deviceList.values.toList()
        val printerDevices = usbDevices.filter {
            // Optional: Filter only known printer vendor/product IDs if needed
            true
        }

        val deviceDescriptions = printerDevices.map {
            "VendorID: ${it.vendorId}, ProductID: ${it.productId}"
        }

        listViewPrinters.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, deviceDescriptions)

        listViewPrinters.setOnItemClickListener { _, _, position, _ ->
            val device = printerDevices[position]
            savePrinterPrefs("USB", "${device.vendorId}:${device.productId}", "")
            requestUsbPermission(device)
        }
    }

    private fun requestUsbPermission(device: UsbDevice) {
//        val permissionIntent = PendingIntent.getBroadcast(
//            this, 0, Intent(ACTION_USB_PERMISSION), PendingIntent.FLAG_IMMUTABLE
//        )

        val permissionIntent = PendingIntent.getBroadcast(
            this,
            0,
            Intent(ACTION_USB_PERMISSION).setPackage(packageName),
            PendingIntent.FLAG_MUTABLE
        )

        usbManager.requestPermission(device, permissionIntent)
    }

    private val usbPermissionReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == ACTION_USB_PERMISSION) {
                synchronized(this) {
                    val device = intent.getParcelableExtra<UsbDevice>(UsbManager.EXTRA_DEVICE)
                    if (intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false) && device != null) {
                        connectUsbPrinter(device)
                    } else {
                        Toast.makeText(this@PrinterSettingsActivity, "USB permission denied", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun connectUsbPrinter(device: UsbDevice) {
//        val connection = UsbConnection(usbManager, device)
//        val targetPrinter = connection.device

//        val targetPrinter = usbPrinters.find {
//            it.device?.vendorId == device.vendorId && it.device?.productId == device.productId
//        }

//        if (targetPrinter == null) {
//            Toast.makeText(this, "USB printer not found", Toast.LENGTH_SHORT).show()
//            return
//        }

//        try {
//            val printer = EscPosPrinter(targetPrinter, 203, 48f, 32)
//            printer.printFormattedText("[C]<b>USB Printer Connected!</b>\n")
//            Toast.makeText(this, "USB printer connected", Toast.LENGTH_SHORT).show()
//        } catch (e: EscPosConnectionException) {
//            e.printStackTrace()
//            Toast.makeText(this, "Connection failed: ${e.message}", Toast.LENGTH_SHORT).show()
//        }

        val connection = UsbConnection(usbManager, device)

        try {
            val printer = EscPosPrinter(connection, 203, 48f, 32)
            printer.printFormattedText("[C]<b>USB Printer Connected!</b>\n")
            Toast.makeText(this, "USB printer connected", Toast.LENGTH_SHORT).show()
        } catch (e: EscPosConnectionException) {
            e.printStackTrace()
            Toast.makeText(this, "Connection failed: ${e.message}", Toast.LENGTH_SHORT).show()
        }

    }

    private fun savePrinterPrefs(type: String, name: String, address: String) {

        Utility.setSharedPreference(this, Constants.printerAddress, address)
        Utility.setSharedPreference(this, Constants.printerName, name)
        Utility.setSharedPreference(this, Constants.printerType, type)


    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(usbPermissionReceiver)
    }



    fun printTestPage4() {

        try {
            // Initialize Bluetooth Connection
            val printer = EscPosPrinter(BluetoothPrintersConnections.selectFirstPaired(), 203, 48f, 32)

            // Load Logo
            val logo = BitmapFactory.decodeResource(resources, R.drawable.logo)
            val logoData = PrinterTextParserImg.bitmapToHexadecimalString(printer, logo)

            // Header with Logo
            val receipt = StringBuilder()
            receipt.append("[C]<img>").append(logoData).append("</img>\n")
            receipt.append("[C]================================\n")

            // Print QR Code
            receipt.append("[C]<qrcode size='20'>https://yourwebsite.com</qrcode>\n")

            // Send to Printer
            printer.printFormattedText(receipt.toString())

            Log.e("Print Job", receipt.toString())

        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }

    }




}