package com.pelisoft

import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.app.ProgressDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.print.PrintAttributes
import android.print.PrintManager
import android.provider.MediaStore
import android.util.Log
import android.view.View
import android.webkit.WebView
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.NetworkResponse
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.RetryPolicy
import com.android.volley.VolleyError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.github.dhaval2404.imagepicker.ImagePicker
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.textfield.TextInputEditText
import com.pelisoft.adapters.VariantsAdapter
import com.pelisoft.models.Brands
import com.pelisoft.models.Category
import com.pelisoft.models.ProductItem
import com.pelisoft.models.ProductVariant
import com.pelisoft.utils.AddProductBottomSheet
import com.pelisoft.utils.BarcodeScanHelper
import com.pelisoft.utils.Constants
import com.pelisoft.utils.DISCOUNT_CATEGORY
import com.pelisoft.utils.Utility.titleCase
import com.pelisoft.utils.VolleyMultipartRequest
import com.squareup.picasso.Picasso
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.util.ArrayList


class ProductDetailActivity : BaseActivity(), VariantsAdapter.RecyclerTouchListener {


    private lateinit var productImageIV : ImageView

    private lateinit var productNameTV : TextView

    private lateinit var categoryTV : TextView
    private lateinit var brandTV : TextView
//    private lateinit var discountView : LinearLayout
//    private lateinit var discountTV : TextView
    private lateinit var variantLV : RecyclerView

    private lateinit var addVariantBottomSheet : BottomSheetDialog

    private lateinit var variantAdapter : VariantsAdapter

    private lateinit var productItem : ProductItem


    private lateinit var addProductDialog: AddProductBottomSheet


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setView(R.layout.activity_product_detail, intent.getStringExtra("productName") as String)

        productImageIV = findViewById(R.id.productDetail_imageIV)

        productNameTV = findViewById(R.id.productDetail_productNameTV)

        categoryTV = findViewById(R.id.productDetail_categoryTV)
        brandTV = findViewById(R.id.productDetail_brandTV)
//        discountView = findViewById(R.id.productDetail_discountView)
//        val discountEditBtn = findViewById<ImageView>(R.id.productDetail_discountEditBtn)
//        discountTV = findViewById(R.id.productDetail_discountTV)

        val addVariantBtn = findViewById<ImageView>(R.id.productDetail_addVariantBtn)
        variantLV = findViewById(R.id.productDetail_variantLV)

        getProductDetailApi(intent.getStringExtra("productId") as String )

        editBtn.visibility = View.VISIBLE
        editBtn.setOnClickListener {

            if(productItem.productID != "") {
                addProductDialog = AddProductBottomSheet(this, filePickerLauncher, dbHelper.categories, dbHelper.brands) { product ->
                    productItem = product
                    loadData()
                }
                addProductDialog.show()
                addProductDialog.setData(productItem)
            }
        }

        addVariantBtn.setOnClickListener {
            openAddVariantBottomSheet()
        }



    }



    private fun openAddVariantBottomSheet() {

        val view: View = layoutInflater.inflate(R.layout.bottomsheet_add_variant, null)
        view.minimumHeight = 500
        val crossBtn =view.findViewById<ImageView>(R.id.bottomSheet_addVariant_crossBtn)
        val submitBtn = view.findViewById<TextView>(R.id.bottomSheet_addVariant_submitBtn)
        addVariantBottomSheet = BottomSheetDialog(this)

        val nameET = view.findViewById<TextInputEditText>(R.id.bottomsheet_addVariant_nameET)
        val priceET = view.findViewById<TextInputEditText>(R.id.bottomsheet_addVariant_priceET)
        val sizeET = view.findViewById<TextInputEditText>(R.id.bottomsheet_addVariant_sizeET)
        val discountValueET = view.findViewById<TextInputEditText>(R.id.bottomsheet_addVariant_discountET)
        val discountTypeET = view.findViewById<AutoCompleteTextView>(R.id.bottomsheet_addVariant_discountTypeET)
        val discountView = view.findViewById<LinearLayout>(R.id.bottomsheet_addVariant_discountView)
        val barcodeET = view.findViewById<EditText>(R.id.bottomsheet_addVariant_barCodeET)
        val scannerBtn = view.findViewById<ImageView>(R.id.bottomsheet_addVariant_scannerBtn)
        val generateBarcodeBtn = view.findViewById<ImageView>(R.id.bottomsheet_addVariant_generateBtn)

        if(productItem.discountCategory == DISCOUNT_CATEGORY.VARIANT) {
            discountView.visibility = View.VISIBLE
        }

        //DISCOUNT TYPE SPINNER AND HELPER MANAGEMENT
        var discountAdapter = ArrayAdapter(this, R.layout.spinner_item, resources.getStringArray(R.array.discountType))
        discountTypeET.setAdapter(discountAdapter)
        //DISCOUNT TYPE SPINNER AND HELPER MANAGEMENT


        scannerBtn.setOnClickListener {
            BarcodeScanHelper.onScanResult = { result ->
                barcodeET.setText(result) // Set scanned result
            }
            startActivity(Intent(this, BarcodeScanHelper::class.java))
        }

        submitBtn.setOnClickListener() {
            val params = java.util.HashMap<String, String>()

            if(productItem.discountCategory == DISCOUNT_CATEGORY.VARIANT) {

                val selectedDiscountType = if(discountTypeET.text.toString() == "%") {
                    "percentage"
                } else {
                    "flat"
                }

                params["discount"] = discountValueET.text.toString()
                params["discountType"] = selectedDiscountType
            } else {

                val selectedDiscountType = if(productItem.productVariants[0].discountType == "%") {
                    "percentage"
                } else {
                    "flat"
                }

                params["discount"] = productItem.productVariants[0].discount
                params["discountType"] = selectedDiscountType
            }

            params["productId"] = intent.getStringExtra("productId") as String
            params["variant_name"] = nameET.text.toString()
            params["price"] = priceET.text.toString()
            params["size"]  = sizeET.text.toString()
            params["barcode"] = barcodeET.text.toString()
            addVariantsApi(params)
        }

        generateBarcodeBtn.setOnClickListener {
            val params = java.util.HashMap<String, String>()
            params["productId"] = intent.getStringExtra("productId") as String
            params["variant_name"] = nameET.text.toString()
            params["price"] = priceET.text.toString()
            params["size"]  = sizeET.text.toString()
            params["source"] = "new-variant"
            generateBarCode(params, barcodeET)
        }

        addVariantBottomSheet.setContentView(view)
        addVariantBottomSheet.show()
        crossBtn.setOnClickListener { addVariantBottomSheet.dismiss() }

    }

    private fun generateBarCode(params: Map<String, String>, barcodeET: EditText) {

        val pd = ProgressDialog(this)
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
                                Toast.makeText(this,json.getString("message"),
                                    Toast.LENGTH_LONG).show()
                            }
                        } catch (e: JSONException) {
                            e.printStackTrace()
                        }
                    } else {
                        pd.dismiss()
                        Toast.makeText(this, R.string.noInternetMsg, Toast.LENGTH_LONG).show()
                    }
                },
                Response.ErrorListener { volleyError ->
                    pd.dismiss()
                    Toast.makeText(this, R.string.slowInternetMsg, Toast.LENGTH_LONG).show()
                    Log.e("Volley Error", volleyError.toString())
                }) {

                override fun getParams(): Map<String, String?>? {
                    Log.e("generateBarCode PARAMS", params.toString())
                    return params
                }

            }

        //Creating a Request Queue
        val requestQueue = Volley.newRequestQueue(this)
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

    private fun addVariantsApi(params: Map<String, String>) {
        Log.e("Add VARIANT PARAMS", params.toString())
        val pd = ProgressDialog(this)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()
        val volleyMultipartRequest: VolleyMultipartRequest = object : VolleyMultipartRequest(
            Request.Method.POST, Constants.addVariantUrl,
            Response.Listener<NetworkResponse> { result ->
                Log.e("Result ", String(result.data)+"..")
                if (result != null) {
                    pd.dismiss()
                    try {
                        val json = JSONObject(String(result.data))
                        if (json.getString("success") == "1") {

                            val variantJson = json.getJSONObject("variants")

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
                            productItem.productVariants.add(variant)
                            loadData()
                            addVariantBottomSheet.dismiss()

                        } else {
                            Toast.makeText(this,json.getString("message"),
                                Toast.LENGTH_LONG).show()
                        }
                    } catch (e: JSONException) {
                        e.printStackTrace()
                    }
                } else {
                    pd.dismiss()
                    Toast.makeText(this, R.string.noInternetMsg, Toast.LENGTH_LONG).show()
                }
                pd.dismiss()
            },
            Response.ErrorListener { error ->
                pd.dismiss()
                Toast.makeText(this, error.message, Toast.LENGTH_LONG).show()
                Log.e("GotError", "" + error.message)
            }) {

            override fun getParams(): Map<String, String>? {
                return params
            }
        }
        //adding the request to volley
        Volley.newRequestQueue(this).add(volleyMultipartRequest)
    }

    private fun loadData() {

        val discountTypeTV = findViewById<TextView>(R.id.productDetail_discountTypeTV)

        val imgUrl = BuildConfig.API_DOMAIN + productItem.imageUrl
        Picasso.get().load(imgUrl).placeholder(R.drawable.placeholder_image).into(productImageIV)
        Log.e("asd", productItem.imageUrl)

        productNameTV.text = productItem.productName

        categoryTV.text = "${resources.getString(R.string.category)} : ${productItem.category.name}"
        brandTV.text = "${resources.getString(R.string.brand)} : ${productItem.brand.name}"
        discountTypeTV.text = "${resources.getString(R.string.discType)} : ${productItem.discountCategory.titleCase()}"

        variantAdapter = VariantsAdapter(this, productItem, this)

        variantLV.layoutManager = LinearLayoutManager(this);
        variantLV.setHasFixedSize(true)
        variantLV.adapter = variantAdapter

    }

//    private val barcodeLauncher: ActivityResultLauncher<ScanOptions> = registerForActivityResult(
//        ScanContract()
//    ) { result ->
//        if (result.contents == null) {
//            val originalIntent = result.originalIntent
//            if (originalIntent == null) {
//                Toast.makeText(this, "Cancelled", Toast.LENGTH_LONG).show()
//            } else if (originalIntent.hasExtra(Intents.Scan.MISSING_CAMERA_PERMISSION)) {
//                Toast.makeText(this,"Cancelled due to missing camera permission",Toast.LENGTH_LONG).show()
//            }
//        } else {
//            addProductDialog.setBarcode(result.contents)
//        }
//    }

//    private val myBarcodeLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
//        if (result.resultCode == Activity.RESULT_OK) {
//            val scannedData = result.data?.getStringExtra("SCAN_RESULT")
//            variantBarcodeET.setText(scannedData!!)
//        }
//    }

    private val filePickerLauncher: ActivityResultLauncher<Intent> =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK && result.data != null) {
                //Image Uri will not be null for RESULT_OK
                val uri: Uri = result.data?.data!!
                // Use Uri object instead of File to avoid storage permissions
                try {
                    val bitmap = MediaStore.Images.Media.getBitmap(contentResolver, uri)
                    addProductDialog.setImage(bitmap)
                    Log.e("File status", "selected")
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            } else if (result.resultCode == ImagePicker.RESULT_ERROR) {
                Toast.makeText(this, ImagePicker.getError(result.data), Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Task Cancelled", Toast.LENGTH_SHORT).show()
            }
        }


    private fun getProductDetailApi(productId: String) {

        val pd = ProgressDialog(this)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()

        val url: String = Constants.getProductDetailUrl
        Log.e("URL", url)
        val stringRequest: StringRequest =
            @SuppressLint("SetTextI18n")
            object : StringRequest(
                Method.POST,
                url,
                Response.Listener { result ->
                    Log.e("Product List Result ", "$result..")
                    if (result != null) {
                        pd.dismiss()
                        try {
                            val json = JSONObject(result)
                            if (json.getString("success") == "1") {

                                val productJson = json.getJSONObject("product_detail")

                                val variantsArray = productJson.getJSONArray("variants")
                                val variantsList = ArrayList<ProductVariant>()
                                for (i in 0 until variantsArray.length()) {
                                    val variantJson = variantsArray.getJSONObject(i)
                                    val variant = ProductVariant (
                                        variantJson.getString("variant_id"),
                                        variantJson.getString("product_id"),
                                        variantJson.getString("variant_name"),
                                        variantJson.getString("variant_size"),
                                        "",
                                        variantJson.getString("variant_price"),
                                        variantJson.getString("variant_barcode"),
                                        variantJson.getString("variant_discount"),
                                        variantJson.getString("variant_discount_category"),
                                        variantJson.getString("variant_status")
                                    )
                                    variantsList.add(variant)
                                }

                                val editedProduct = ProductItem(
                                    productJson.getString("product_id"),
                                    productJson.getString("product_name"),
                                    productJson.getString("product_code"),
                                    Brands(productJson.getString("brand_id"), productJson.getString("brand_name"), ""),
                                    Category(productJson.getString("category_id"), productJson.getString("category_name"), ""),
                                    productJson.getString("discount_category"),
                                    productJson.getString("product_image"),
                                    variantsList
                                )

                                productItem = editedProduct

                                loadData()

                            } else {
                                Toast.makeText(
                                    this, json.getString("message"),
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        } catch (e: JSONException) {
                            e.printStackTrace()
                        }
                    } else {
                        pd.dismiss()
                        Toast.makeText(this, R.string.noInternetMsg, Toast.LENGTH_LONG).show()
                    }
                },
                Response.ErrorListener { volleyError ->
                    pd.dismiss()
                    Toast.makeText(this, R.string.slowInternetMsg, Toast.LENGTH_LONG).show()
                    Log.e("Volley Error", volleyError.toString())
                }) {

                override fun getParams(): Map<String, String?>? {
                    val param = HashMap<String, String>()
                    param["productId"] = productId
                    Log.d("product detail params", param.toString())
                    return param
                }

            }

        //Creating a Request Queue
        val requestQueue = Volley.newRequestQueue(this)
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

    private fun createWebViewPdf(webView: WebView, jobName : String) {
        val printManager = getSystemService(Context.PRINT_SERVICE) as PrintManager

        // Create a print adapter from the WebView's content
        val printAdapter = webView.createPrintDocumentAdapter(jobName)

        // Specify print attributes like orientation and paper size
        val printAttributes = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
            .setResolution(PrintAttributes.Resolution("default", "default", 600, 600))
            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
            .build()

        // Create the print job
        val printJob = printManager.print(jobName, printAdapter, printAttributes)

        // Monitor the print job state (optional)
        monitorPrintJobStatus(printJob)
    }

    // Monitor Print Job Status
    private fun monitorPrintJobStatus(printJob: android.print.PrintJob) {
        Thread {
            while (!printJob.isCompleted && !printJob.isCancelled) {
                Thread.sleep(1000) // Check every second
            }
            runOnUiThread {
                if (printJob.isCompleted) {
                    // Show a message when the print job is complete
                    showToast("PDF Generated Successfully")
                } else if (printJob.isCancelled) {
                    showToast("PDF Generation Cancelled")
                }
            }
        }.start()
    }

    // Helper function to show toast
    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    override fun downloadBarcode(webView: WebView, jobName: String) {
        createWebViewPdf(webView, jobName)
    }

    override fun updateVariant(variant: ProductVariant) {
        val pos = productItem.productVariants.indexOfFirst { it.variantId == variant.variantId }
        productItem.productVariants[pos] = variant
        variantAdapter.notifyDataSetChanged()
    }

}