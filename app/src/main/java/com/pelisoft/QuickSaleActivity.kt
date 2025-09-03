package com.pelisoft

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.pelisoft.fragments.SaleFragment

class QuickSaleActivity : BaseActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setView(R.layout.activity_quick_sale, resources.getString(R.string.quickSale))

        externalBarcodeSwitch.visibility = View.VISIBLE

        loadFragment(SaleFragment())

        val fragment = supportFragmentManager.findFragmentByTag("SALE_FRAGMENT") as SaleFragment
        var useExternalReader = fragment.useExternalReader

        externalBarcodeSwitch.setOnClickListener {
            useExternalReader = !useExternalReader
            if (useExternalReader) {
                //EXTERNAL BARCODE READER ACTIVE
                externalBarcodeSwitch.setImageResource(R.drawable.ic_barcode_scanner_filled)
                fragment.barcodeView.pause()
                fragment.barcodeView.visibility = View.GONE

            } else {
                externalBarcodeSwitch.setImageResource(R.drawable.ic_barcode_scanner)
                fragment.barcodeView.resume()
                fragment.barcodeView.visibility = View.VISIBLE
            }
        }

    }

    private fun loadFragment(fragment: Fragment) {
        getSupportFragmentManager().beginTransaction()
            .replace(R.id.saleActivity_frame, fragment, "SALE_FRAGMENT")
            .commitNow()
    }

}

