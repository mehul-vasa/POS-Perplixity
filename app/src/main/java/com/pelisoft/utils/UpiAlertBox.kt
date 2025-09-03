package com.pelisoft.utils

import android.annotation.SuppressLint
import android.content.Context
import android.net.Uri
import android.util.Log
import android.view.LayoutInflater
import android.webkit.WebView
import android.widget.Button
import androidx.appcompat.app.AlertDialog
import com.pelisoft.R
import androidx.core.net.toUri
import com.pelisoft.BuildConfig

object UpiDialog {

    @SuppressLint("SetJavaScriptEnabled")
    fun showCustomAlert(
        context: Context,
        amount: String,
        onOkClick: (() -> Unit)? = null,
        onFailClick: (() -> Unit)? = null
    ) {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.alert_upi, null)
        val alertDialog = AlertDialog.Builder(context)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        val webview = dialogView.findViewById<WebView>(R.id.upiAlert_webview)
        val okButton = dialogView.findViewById<Button>(R.id.upiAlert_successBtn)
        val failButton = dialogView.findViewById<Button>(R.id.upiAlert_failBtn)

        val upiUri = ("upi://pay?" +
                "pa=${Constants.UPI_ID}&" +
                "pn=${BuildConfig.FLAVOR}&" +
                "am=${amount}&" +
                "cu=INR&" +
                "tn=Payment%20for%20Order")

        Log.e("upi url", upiUri)

        val encodedData = Uri.encode(upiUri)

        val qrUrl = "https://barcode.tec-it.com/barcode.ashx?code=qrcode&dpi=300&siz=500x500&data=$encodedData"

        val html = """
        <html><body style="margin:0; padding:0; text-align:center;">
            <img src="$qrUrl" width="250px"/>
        </body></html>
    """.trimIndent()


        webview.settings.javaScriptEnabled = true
//        webview.loadUrl(qrUrl)
        webview.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)


        okButton.setOnClickListener {
            onOkClick?.invoke()
            alertDialog.dismiss()
        }

        failButton.setOnClickListener {
            onFailClick?.invoke()
            alertDialog.dismiss()
        }

        alertDialog.show()
    }
}
