package com.pelisoft.utils

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import androidx.fragment.app.Fragment
import com.journeyapps.barcodescanner.BarcodeCallback
import com.journeyapps.barcodescanner.BarcodeResult
import com.journeyapps.barcodescanner.DecoratedBarcodeView
import com.journeyapps.barcodescanner.DefaultDecoderFactory
import com.journeyapps.barcodescanner.camera.CameraSettings
import com.pelisoft.R

class BarcodeScanHelper : AppCompatActivity() {

    private lateinit var barcodeView: DecoratedBarcodeView
    private var flashOn = false

    companion object {
        var onScanResult: ((String) -> Unit)? = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_barcode_scan_helper)

        barcodeView = findViewById(R.id.barcode_scanner)
        barcodeView.barcodeView.decoderFactory = DefaultDecoderFactory()
        barcodeView.initializeFromIntent(intent)
        barcodeView.decodeContinuous(callback)
        barcodeView.cameraSettings.isAutoFocusEnabled = true
        barcodeView.cameraSettings.focusMode = CameraSettings.FocusMode.CONTINUOUS

        findViewById<ImageView>(R.id.btn_cancel).setOnClickListener {
            finish()
        }

        val flashBtn = findViewById<ImageView>(R.id.btn_torch)
        flashBtn.setOnClickListener {
            if (flashOn) {
                barcodeView.setTorchOff()
                flashOn = false
                flashBtn.setImageResource(R.drawable.ic_flash_off)
            } else {
                barcodeView.setTorchOn()
                flashOn = true
                flashBtn.setImageResource(R.drawable.ic_flash_on)
            }
        }
    }

    private val callback = object : BarcodeCallback {
        override fun barcodeResult(result: BarcodeResult?) {
            result?.let {
                onScanResult?.invoke(it.text) // 🔥 Invoke lambda function
                finish() // Close scanner after scan
            }
        }
    }

    override fun onResume() {
        super.onResume()
        barcodeView.resume()
    }

    override fun onPause() {
        super.onPause()
        barcodeView.pause()
    }
}



















//class BarcodeScanHelper : AppCompatActivity() {
//
//    private lateinit var barcodeView: DecoratedBarcodeView
//    private var flashOn = false
//    private var barcodeScanListener: BarcodeScanListener? = null
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_barcode_scan_helper)
//
//        barcodeView = findViewById(R.id.barcode_scanner)
//
//        // Enable all barcode formats
//        barcodeView.barcodeView.decoderFactory = DefaultDecoderFactory()
//        barcodeView.initializeFromIntent(intent)
//        barcodeView.decodeContinuous(callback)
//        barcodeView.cameraSettings.isAutoFocusEnabled = true
//        barcodeView.cameraSettings.focusMode = CameraSettings.FocusMode.CONTINUOUS
//
//        // Handle back button
//        findViewById<ImageView>(R.id.btn_cancel).setOnClickListener {
//            finish()
//        }
//
//        // Handle torch button
//        val flashBtn = findViewById<ImageView>(R.id.btn_torch)
//
//        flashBtn.setOnClickListener {
//            if(flashOn) {
//                barcodeView.setTorchOff()
//                flashOn = false
//                flashBtn.setImageDrawable(resources.getDrawable(R.drawable.ic_flash_off))
//            } else {
//                barcodeView.setTorchOn()
//                flashOn = true
//                flashBtn.setImageDrawable(resources.getDrawable(R.drawable.ic_flash_on))
//            }
//        }
//
//    }
//
//    private val callback = object : BarcodeCallback {
//        override fun barcodeResult(result: BarcodeResult?) {
//            result?.let {
//                barcodeScanListener?.onScanSuccess(it.text)
//                finish() // Close scanner after scan
//            }
//        }
//    }
//
//    fun setBarcodeScanListener(listener: BarcodeScanListener) {
//        this.barcodeScanListener = listener
//    }
//
//    override fun onResume() {
//        super.onResume()
//        barcodeView.resume()
//    }
//
//    override fun onPause() {
//        super.onPause()
//        barcodeView.pause()
//    }
//
//    interface BarcodeScanListener {
//        fun onScanSuccess(result: String)
//    }
//
//}