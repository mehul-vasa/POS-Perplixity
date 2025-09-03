package com.pelisoft.adapters

import android.app.Activity
import android.app.ProgressDialog
import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Response
import com.android.volley.RetryPolicy
import com.android.volley.VolleyError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.textfield.TextInputEditText
import com.pelisoft.ProductDetailActivity
import com.pelisoft.R
import com.pelisoft.models.ProductItem
import com.pelisoft.models.ProductVariant
import com.pelisoft.utils.BarcodeScanHelper
import com.pelisoft.utils.Constants
import com.pelisoft.utils.DISCOUNT_CATEGORY

import org.json.JSONException
import org.json.JSONObject
import java.util.HashMap


class VariantsAdapter(
    private val context: Activity,
    var items: ProductItem,
    private val listener: RecyclerTouchListener
) : RecyclerView.Adapter<VariantsAdapter.ViewHolder>() {

    private lateinit var editVariantBottomSheet : BottomSheetDialog
    private lateinit var updateDiscountCB : CheckBox

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val containerView = LayoutInflater.from(parent.context).inflate(R.layout.adapter_variants, parent, false);
        return ViewHolder(containerView);
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val variant = items.productVariants[position];

        holder.nameTV.text = variant.variantName
        holder.sizeTV.text = variant.size
        holder.priceTV.text = variant.price
        holder.discountTV.text = "${variant.discount} ${variant.discountType}"



        holder.barcodeBtn.tag = position
        holder.barcodeBtn.setOnClickListener {
            val item = items.productVariants[it.tag.toString().toInt()]

            val barcodeUrl =
                "https://barcode.tec-it.com/barcode.ashx?code=EAN13&data=${item.barcode}"
            var htmlCode = "<div style='text-align: center;'>"
            htmlCode += "<img src='$barcodeUrl'/>"
            htmlCode += "</div>"

            Log.d("HTML CODE", htmlCode)

            showWebViewDialog(context, htmlCode, "${items.productName}  - ${item.variantName}" )

        }

        holder.editBtn.tag = position
        holder.editBtn.setOnClickListener {
            val item = items.productVariants[it.tag.toString().toInt()]
            openEditVariantBottomSheet(item, items.discountCategory)
        }

    }

    private fun openEditVariantBottomSheet(item: ProductVariant, discountCategory: String) {

        val view: View = context.layoutInflater.inflate(R.layout.bottomsheet_add_variant, null)
        view.minimumHeight = 500
        val crossBtn =view.findViewById<ImageView>(R.id.bottomSheet_addVariant_crossBtn)
        val submitBtn = view.findViewById<TextView>(R.id.bottomSheet_addVariant_submitBtn)
        val headerTV = view.findViewById<TextView>(R.id.bottomSheet_addVariant_headerTV)
        editVariantBottomSheet = BottomSheetDialog(context)

        val nameET = view.findViewById<TextInputEditText>(R.id.bottomsheet_addVariant_nameET)
        val priceET = view.findViewById<TextInputEditText>(R.id.bottomsheet_addVariant_priceET)
        val sizeET = view.findViewById<TextInputEditText>(R.id.bottomsheet_addVariant_sizeET)
        val discountView = view.findViewById<LinearLayout>(R.id.bottomsheet_addVariant_discountView)
        val discountValueET = view.findViewById<TextInputEditText>(R.id.bottomsheet_addVariant_discountET)
        val discountTypeET = view.findViewById<AutoCompleteTextView>(R.id.bottomsheet_addVariant_discountTypeET)
        updateDiscountCB = view.findViewById(R.id.bottomsheet_addVariant_updateAllCB)
        val barcodeET = view.findViewById<TextInputEditText>(R.id.bottomsheet_addVariant_barCodeET)
        val scanBtn = view.findViewById<ImageView>(R.id.bottomsheet_addVariant_scannerBtn)
        val generateBarcodeBtn = view.findViewById<ImageView>(R.id.bottomsheet_addVariant_generateBtn)

        headerTV.text = context.resources.getString(R.string.editVariant)
        discountView.visibility = View.VISIBLE

        nameET.setText(item.variantName)
        priceET.setText(item.price)
        sizeET.setText(item.size)
        discountValueET.setText(item.discount)
        discountTypeET.setText(item.discountType)
        barcodeET.setText(item.barcode)

        if(item.variantName.toLowerCase() == "base" && discountCategory == DISCOUNT_CATEGORY.PRODUCT) {
            updateDiscountCB.visibility = View.VISIBLE
        }

        if(item.variantName.toLowerCase() == "base") {
            nameET.isEnabled = false
        }

        //DISCOUNT TYPE SPINNER AND HELPER MANAGEMENT
        var discountAdapter = ArrayAdapter(context, R.layout.spinner_item, context.resources.getStringArray(R.array.discountType))
        discountTypeET.setAdapter(discountAdapter)
        //DISCOUNT TYPE SPINNER AND HELPER MANAGEMENT

        scanBtn.setOnClickListener {
            BarcodeScanHelper.onScanResult = { result ->
                barcodeET.setText(result)
            }
            it.context.startActivity(Intent(it.context, BarcodeScanHelper::class.java))
        }

        submitBtn.setOnClickListener() {

            val params = HashMap<String, String>()

            val selectedDiscountType = if(discountTypeET.text.toString() == "%") {
                "percentage"
            } else {
                "flat"
            }

            params["id"] = item.variantId
            params["productId"] = item.productId
            params["variant_name"] = nameET.text.toString()
            params["price"] = priceET.text.toString()
            params["size"]  = sizeET.text.toString()
            params["discount"]  = discountValueET.text.toString()
            params["discountType"]  = selectedDiscountType
            params["updateAll"]  = updateDiscountCB.isChecked.toString()
            params["barcode"] = barcodeET.text.toString()
            editVariantsApi(params)

        }

        generateBarcodeBtn.setOnClickListener {
            val params = HashMap<String, String>()
            params["variantId"] = item.variantId
            params["productId"] = item.productId
            params["source"] = "variant"
            generateBarCode(params, barcodeET)
        }



        editVariantBottomSheet.setContentView(view)
        editVariantBottomSheet.show()
        crossBtn.setOnClickListener { editVariantBottomSheet.dismiss() }

    }

    private fun generateBarCode(params: Map<String, String>, barcodeET: EditText) {

        val pd = ProgressDialog(context)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()

        val url: String = Constants.generateBarCodeUrl
        Log.e("URL", url)
        val stringRequest: StringRequest =
            object : StringRequest(
                Method.POST,
                url,
                Response.Listener { result ->
                    Log.e("Result ", "$result..")
                    if (result != null) {
                        pd.dismiss()
                        try {
                            val json = JSONObject(result)
                            if (json.getString("success") == "1") {

                                val productJson = json.getJSONObject("product")
                                barcodeET.setText(productJson.getString("variant_barcode"))


                            } else {
                                Toast.makeText(context,json.getString("message"),
                                    Toast.LENGTH_LONG).show()
                            }
                        } catch (e: JSONException) {
                            e.printStackTrace()
                        }
                    } else {
                        pd.dismiss()
                        Toast.makeText(context, R.string.noInternetMsg, Toast.LENGTH_LONG).show()
                    }
                },
                Response.ErrorListener { volleyError ->
                    pd.dismiss()
                    Toast.makeText(context, R.string.slowInternetMsg, Toast.LENGTH_LONG).show()
                    Log.e("Volley Error", volleyError.toString())
                }) {

                override fun getParams(): Map<String, String?>? {
                    Log.e("generateBarCode PARAMS", params.toString())
                    return params
                }

            }

        //Creating a Request Queue
        val requestQueue = Volley.newRequestQueue(context)
        //Adding request to the queue
        stringRequest.retryPolicy = object : RetryPolicy {
            override fun getCurrentTimeout(): Int {
                return Constants.apiTimeOut
            }

            override fun getCurrentRetryCount(): Int {
                return 0
            }

            @Throws(VolleyError::class)
            override fun retry(error: VolleyError) {
            }
        }
        requestQueue.add(stringRequest)
    }

    private fun editVariantsApi(params: Map<String, String>) {

        val pd = ProgressDialog(context)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()

        val url: String = Constants.editVariantUrl
        Log.e("URL", url)
        val stringRequest: StringRequest =
            object : StringRequest(
                Method.POST,
                url,
                Response.Listener { result ->
                    Log.e("Result ", "$result..")
                    if (result != null) {
                        pd.dismiss()
                        try {
                            val json = JSONObject(result)
                            if (json.getString("success") == "1") {

                                if(updateDiscountCB.isChecked) {
                                    val intent = Intent(context, ProductDetailActivity::class.java)
                                    intent.putExtra("productId", items.productID)
                                    intent.putExtra("productName", items.productName)
                                    context.startActivity(intent)
                                    context.finish()
                                } else {
                                    val variantJson = json.getJSONObject("variant")

                                    val variant = ProductVariant (
                                        variantJson.getString("variant_id"),
                                        variantJson.getString("product_id"),
                                        variantJson.getString("variant_name"),
                                        variantJson.getString("variant_size"),
                                        variantJson.getString("qtyAvailable"),
                                        variantJson.getString("variant_price"),
                                        variantJson.getString("variant_barcode"),
                                        variantJson.getString("variant_discount"),
                                        variantJson.getString("variant_discount_category"),
                                        variantJson.getString("variant_status")
                                    )
                                    listener.updateVariant(variant)
                                    editVariantBottomSheet.dismiss()
                                }

                            } else {
                                Toast.makeText(context,json.getString("message"),
                                    Toast.LENGTH_LONG).show()
                            }
                        } catch (e: JSONException) {
                            e.printStackTrace()
                        }
                    } else {
                        pd.dismiss()
                        Toast.makeText(context, R.string.noInternetMsg, Toast.LENGTH_LONG).show()
                    }
                },
                Response.ErrorListener { volleyError ->
                    pd.dismiss()
                    Toast.makeText(context, R.string.slowInternetMsg, Toast.LENGTH_LONG).show()
                    Log.e("Volley Error", volleyError.toString())
                }) {

                override fun getParams(): Map<String, String?>? {
                    Log.e("EDIT VARIANT PARAMS", params.toString())
                    return params
                }

            }

        //Creating a Request Queue
        val requestQueue = Volley.newRequestQueue(context)
        //Adding request to the queue
        stringRequest.retryPolicy = object : RetryPolicy {
            override fun getCurrentTimeout(): Int {
                return Constants.apiTimeOut
            }

            override fun getCurrentRetryCount(): Int {
                return 0
            }

            @Throws(VolleyError::class)
            override fun retry(error: VolleyError) {
            }
        }
        requestQueue.add(stringRequest)
    }

    override fun getItemCount(): Int {
        return  items.productVariants.size;
    }

    class ViewHolder(itemView : View) : RecyclerView.ViewHolder(itemView) {

        val nameTV : TextView = itemView.findViewById(R.id.adapter_variant_nameTV)
        val sizeTV : TextView = itemView.findViewById(R.id.adapter_variant_sizeTV)
        val priceTV : TextView = itemView.findViewById(R.id.adapter_variant_priceTV)
        val discountTV : TextView = itemView.findViewById(R.id.adapter_variant_discountTV)
        val barcodeBtn : ImageView = itemView.findViewById(R.id.adapter_variant_barcodeBtn)
        val editBtn : ImageView = itemView.findViewById(R.id.adapter_variant_editBtn)

    }

    private fun showWebViewDialog(context: Context, htmlCode: String, name : String) {
        // Create a container layout for WebView
        val container = FrameLayout(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setPadding(50, 20, 50, 20) // Add padding for better UI
        }

        // Create WebView
        val webView = WebView(context).apply {
            settings.javaScriptEnabled = true
            webViewClient = WebViewClient()
            loadData(htmlCode, "text/html", "utf-8")
        }

        container.addView(webView)

        // Build AlertDialog
        AlertDialog.Builder(context)
            .setTitle("Barcode")
            .setView(container) // Use FrameLayout as the view
            .setPositiveButton("Download PDF") { dialog, _ ->
                listener.downloadBarcode(webView, name)
            }
            .show()
    }

    interface RecyclerTouchListener {
        fun downloadBarcode(webView: WebView, jobName : String)

        fun updateVariant(variant : ProductVariant)
    }


}