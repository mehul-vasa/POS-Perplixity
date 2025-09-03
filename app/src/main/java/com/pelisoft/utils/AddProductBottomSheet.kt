package com.pelisoft.utils

import android.app.Activity
import android.app.ProgressDialog
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.core.content.ContextCompat.startActivity
import com.android.volley.NetworkResponse
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.Volley
import com.dantsu.escposprinter.barcode.Barcode
import com.github.dhaval2404.imagepicker.ImagePicker
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.textfield.TextInputEditText
import com.pelisoft.BuildConfig
import com.pelisoft.ProductMasterActivity
import com.pelisoft.R
import com.pelisoft.models.Brands
import com.pelisoft.models.Category
import com.pelisoft.models.ProductItem
import com.pelisoft.models.ProductVariant
import com.squareup.picasso.Picasso
import org.json.JSONException
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.HashMap


class AddProductBottomSheet(
    private val context: Context,
    private val filePickerLauncher: ActivityResultLauncher<Intent>,
    private val categoryList: ArrayList<Category>,
    private val brandList: ArrayList<Brands>,
    private val onProductAdded: (ProductItem) -> Unit // Callback when a product is added
) : BottomSheetDialog(context) {

    private lateinit var headerTV: TextView

    private lateinit var nameET: TextInputEditText
    private lateinit var codeET: TextInputEditText
    private lateinit var discountET: TextInputEditText
    private lateinit var discountTypeHelper: AutoCompleteTextView
    private lateinit var discountCategoryCB: CheckBox
    private lateinit var priceET: TextInputEditText
    private lateinit var sizeET: TextInputEditText
    private lateinit var categoryHelper: EditText
    private lateinit var brandHelper: EditText


    private lateinit var variantView : LinearLayout

    private lateinit var productImageIV: ImageView


    private var isFileSelected = false
    private lateinit var bitmap : Bitmap

    // BARCODE SCANNER
    private lateinit var barCodeET : TextInputEditText
    private lateinit var barcodeView : LinearLayout
    // BARCODE SCANNER

    private var selectedCategoryId : String = "";
    private var selectedBrandId : String = "";
    private var selectedProductId : String = "";
    private var selectedVariantId : String = "";
    private var selectedDiscountCategory : String = "variant";

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.bottomsheet_add_product)
//        view.minimumHeight = 500

        //HEADER
        headerTV = findViewById(R.id.bottomSheet_addCustomer_headerTV)!!
        val crossBtn = findViewById<ImageView>(R.id.bottomSheet_addCustomer_crossBtn)!!
        val submitBtn = findViewById<TextView>(R.id.bottomSheet_addCustomer_submitBtn)!!
        //HEADER

        nameET = findViewById(R.id.bottomsheet_addProduct_nameET)!!
        codeET = findViewById(R.id.bottomsheet_addProduct_codeET)!!
        discountET = findViewById(R.id.bottomsheet_addProduct_discountET)!!
        priceET = findViewById(R.id.bottomsheet_addProduct_priceET)!!
        sizeET = findViewById(R.id.bottomsheet_addProduct_qtyET)!!

        variantView = findViewById(R.id.bottomsheet_addProduct_variantView)!!

        val categorySpinner = findViewById<Spinner>(R.id.bottomsheet_addProduct_categorySpinner)!!
        categoryHelper = findViewById(R.id.bottomsheet_addProduct_spinnerET)!!

        val brandSpinner = findViewById<Spinner>(R.id.bottomsheet_addProduct_brandSpinner)!!
        brandHelper = findViewById(R.id.bottomsheet_addProduct_brandSpinnerET)!!

        discountCategoryCB = findViewById(R.id.bottomsheet_addProduct_discountCategoryCB)!!
        discountTypeHelper = findViewById(R.id.bottomsheet_addProduct_discountTypeET)!!

        productImageIV = findViewById(R.id.bottomsheet_addProduct_productImageIV)!!

        barCodeET = findViewById(R.id.bottomsheet_addProduct_barCodeET)!!
        barcodeView = findViewById(R.id.bottomsheet_addProduct_barCodeView)!!
        val scannerBtn = findViewById<ImageView>(R.id.bottomsheet_addProduct_scannerBtn)!!
        val generateBcBtn = findViewById<ImageView>(R.id.bottomsheet_addProduct_generateBtn)!!

        if(BuildConfig.FLAVOR == "local") {
            nameET.setText("Test Product")
            codeET.setText("TP")
            priceET.setText("1250")
            sizeET.setText("100")
            selectedCategoryId = "1"
            selectedBrandId = "1"
            barCodeET.setText("adsad")
        }

        //CATEGORY SPINNER AND HELPER MANAGEMENT
        categoryHelper.setOnFocusChangeListener { view, hasFocus ->
            if (hasFocus) {
                categoryHelper.performClick()
            }
        }

        categoryHelper.setOnClickListener {
            categorySpinner.visibility = View.VISIBLE
            categorySpinner.performClick()
            categoryHelper.visibility = View.GONE
            Utility.hideKeyboard(context, it)
        }

        val categories = categoryList.map { it.name }
        val categoryIds = categoryList.associateBy { it.name }
        val categoriesAdapter = ArrayAdapter(context, R.layout.spinner_item, categories)
        categorySpinner.adapter = categoriesAdapter
        categorySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {

            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position : Int, id: Long) {
                val selectedCategoryName = categories[position]
                selectedCategoryId = categoryIds[selectedCategoryName]?.id.toString()
                Log.e("SELECTED CAT", selectedCategoryId)
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {
            }
        }
        //CATEGORY SPINNER AND HELPER MANAGEMENT

        //BRAND SPINNER AND HELPER MANAGEMENT
        brandHelper.setOnFocusChangeListener { view, hasFocus ->
            if (hasFocus) {
                brandHelper.performClick()
            }
        }

        brandHelper.setOnClickListener {
            brandSpinner.visibility = View.VISIBLE
            brandSpinner.performClick()
            brandHelper.visibility = View.GONE
            Utility.hideKeyboard(context, it)
        }

        val brands = brandList.map { it.name }
        val brandIds = brandList.associateBy { it.name }
        val brandsAdapter = ArrayAdapter(context, R.layout.spinner_item, brands)
        brandSpinner.adapter = brandsAdapter
        brandSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {

            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position : Int, id: Long) {
                val selectedBrandName = brands[position]
                selectedBrandId = brandIds[selectedBrandName]?.id.toString()
                Log.e("SELECTED Brand", selectedBrandId)
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {
            }
        }
        //BRAND SPINNER AND HELPER MANAGEMENT


        //DISCOUNT TYPE SPINNER AND HELPER MANAGEMENT
        var discountAdapter = ArrayAdapter(context, R.layout.spinner_item, context.resources.getStringArray(R.array.discountType))
        discountTypeHelper.setAdapter(discountAdapter)
        //DISCOUNT TYPE SPINNER AND HELPER MANAGEMENT


        scannerBtn.setOnClickListener {
            BarcodeScanHelper.onScanResult = { result ->
                barCodeET.setText(result)
            }
            context.startActivity(Intent(context, BarcodeScanHelper::class.java))
        }

        generateBcBtn.setOnClickListener {

            if(nameET.text.toString().isEmpty()) {
                nameET.error = context.getString(R.string.required)
            } else {

                val selectedDiscountType = if(discountTypeHelper.text.toString() == "%") {
                    "percentage"
                } else {
                    "flat"
                }

                val params = HashMap<String, String>()

                params["name"] = nameET.text.toString()
                params["code"] = codeET.text.toString()
                params["discount"] = discountET.text.toString()
                params["discountType"] = selectedDiscountType
                params["discountCategory"] = selectedDiscountCategory
                params["price"] = priceET.text.toString()
                params["size"] = sizeET.text.toString()
                params["category"] = selectedCategoryId
                params["brand"] = selectedBrandId
                params["source"] = "product"
                generateBarCode(params)
            }

        }


        submitBtn.setOnClickListener() {
            val productName = nameET.text.toString()

            if(productName.isEmpty()) {
                nameET.error = context.getString(R.string.required)
            } else {

                val selectedDiscountType = if(discountTypeHelper.text.toString() == "%") {
                    "percentage"
                } else {
                    "flat"
                }

                val params = HashMap<String, String>()
                params["name"] = productName
                params["code"] = codeET.text.toString()
                params["discount"] = discountET.text.toString()
                params["discountType"] = selectedDiscountType
                params["discountCategory"] = selectedDiscountCategory
                params["price"] = priceET.text.toString()
                params["size"]  = sizeET.text.toString()
                params["category"] = selectedCategoryId
                params["brand"] = selectedBrandId
                params["barcode"] = barCodeET.text.toString()

                if(selectedProductId != "") {
                    params["id"] = selectedProductId
                    editProductApi(params)
                } else if(selectedVariantId != "") {
                    params["id"] = selectedVariantId
                    params["variant_name"] = "Base"
                    editVariantsApi(params)
                } else {
                    addProductApi(params);
                }

            }

        }

        productImageIV.setOnClickListener {
            openFileTypeBottomSheet()
        }

        discountCategoryCB.setOnCheckedChangeListener { buttonView, isChecked ->
            selectedDiscountCategory = if(isChecked) { "product" } else { "variant"}
        }

        crossBtn.setOnClickListener { dismiss() }

    }

    private fun editVariantsApi(params: Map<String, String>) {
        Log.e("EDIT VARIANT PARAMS", params.toString())
        val pd = ProgressDialog(context)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()
        val volleyMultipartRequest: VolleyMultipartRequest = object : VolleyMultipartRequest(
            Request.Method.POST, Constants.editVariantUrl,
            Response.Listener<NetworkResponse> { result ->
                Log.e("Result ", String(result.data)+"..")
                if (result != null) {
                    pd.dismiss()
                    try {
                        val json = JSONObject(String(result.data))

                        if (json.getString("success") == "1") {
                            context.startActivity(Intent(context, ProductMasterActivity::class.java))
                            dismiss()
                        } else {
                            Toast.makeText(context,json.getString("message"),
                                Toast.LENGTH_LONG).show()
                        }

//                        if (json.getString("success") == "1") {
//
//                            val productJson = json.getJSONObject("product")
//
//                            val variantsArray = productJson.getJSONArray("variants")
//                            val variantsList = ArrayList<ProductVariant>()
//                            for (i in 0 until variantsArray.length()) {
//                                val variantJson = variantsArray.getJSONObject(i)
//                                val variant = ProductVariant (
//                                    variantJson.getString("variant_id"),
//                                    variantJson.getString("product_id"),
//                                    variantJson.getString("variant_name"),
//                                    variantJson.getString("variant_size"),
//                                    variantJson.getString("qtyAvailable"),
//                                    variantJson.getString("variant_price"),
//                                    variantJson.getString("variant_barcode"),
//                                    variantJson.getString("variant_discount"),
//                                    variantJson.getString("variant_discount_category"),
//                                    //todo manage discount
//                                    variantJson.getString("variant_status")
//                                )
//                                variantsList.add(variant)
//                            }
//
//                            val product = ProductItem(
//                                productJson.getString("product_id"),
//                                productJson.getString("product_name"),
//                                productJson.getString("product_code"),
//                                Brands(productJson.getString("brand_id"), productJson.getString("brand_name"), ""),
//                                Category(productJson.getString("category_id"), productJson.getString("category_name"), ""),
//                                productJson.getString("product_image"),
//                                variantsList
//                            )
//                            onProductAdded(product)
//                            dismiss()
//
//                        } else {
//                            Toast.makeText(context,json.getString("message"),
//                                Toast.LENGTH_LONG).show()
//                        }
                    } catch (e: JSONException) {
                        e.printStackTrace()
                    }
                } else {
                    pd.dismiss()
                    Toast.makeText(context, R.string.noInternetMsg, Toast.LENGTH_LONG).show()
                }
                pd.dismiss()
            },
            Response.ErrorListener { error ->
                pd.dismiss()
                Toast.makeText(context, error.message, Toast.LENGTH_LONG).show()
                Log.e("GotError", "" + error.message)
            }) {

            override fun getParams(): Map<String, String>? {
                return params
            }

            override fun getByteData(): Map<String, DataPart> {
                val multipartParams = HashMap<String, DataPart>()
                if(isFileSelected) {
                    multipartParams["image"] = DataPart("image", getFileDataFromDrawable(bitmap))
                }
                return multipartParams
            }
        }
        //adding the request to volley
        Volley.newRequestQueue(context).add(volleyMultipartRequest)
    }

    private fun editProductApi(params: Map<String, String>) {
        Log.e("EDIT PRODUCTS PARAMS", params.toString())
        val pd = ProgressDialog(context)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()
        val volleyMultipartRequest: VolleyMultipartRequest = object : VolleyMultipartRequest(
            Request.Method.POST, Constants.editProductUrl,
            Response.Listener<NetworkResponse> { result ->
                Log.e("Result ", String(result.data)+"..")
                if (result != null) {
                    pd.dismiss()
                    try {
                        val json = JSONObject(String(result.data))
                        if (json.getString("success") == "1") {

                            val productJson = json.getJSONObject("product")

                            val variantsArray = productJson.getJSONArray("variants")
                            val variantsList = ArrayList<ProductVariant>()
                            for (i in 0 until variantsArray.length()) {
                                val variantJson = variantsArray.getJSONObject(i)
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
                                    //todo manage discount
                                    variantJson.getString("variant_status")
                                )
                                variantsList.add(variant)
                            }

                            val product = ProductItem(
                                productJson.getString("product_id"),
                                productJson.getString("product_name"),
                                productJson.getString("product_code"),
                                Brands(productJson.getString("brand_id"), productJson.getString("brand_name"), ""),
                                Category(productJson.getString("category_id"), productJson.getString("category_name"), ""),
                                productJson.getString("discount_category"),
                                productJson.getString("product_image"),
                                variantsList
                            )
                            onProductAdded(product)
                            dismiss()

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
                pd.dismiss()
            },
            Response.ErrorListener { error ->
                pd.dismiss()
                Toast.makeText(context, error.message, Toast.LENGTH_LONG).show()
                Log.e("GotError", "" + error.message)
            }) {

            override fun getParams(): Map<String, String>? {
                return params
            }

            override fun getByteData(): Map<String, DataPart> {
                val multipartParams = HashMap<String, DataPart>()
                if(isFileSelected) {
                    multipartParams["image"] = DataPart("image", getFileDataFromDrawable(bitmap))
                }
                return multipartParams
            }
        }
        //adding the request to volley
        Volley.newRequestQueue(context).add(volleyMultipartRequest)
    }

    private fun addProductApi(params: Map<String, String>) {
        Log.e("ADD PRODUCTS PARAMS", params.toString())
        Log.e("ADD PRODUCTS URL", Constants.addProductUrl)
        val pd = ProgressDialog(context)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()
        val volleyMultipartRequest: VolleyMultipartRequest = object : VolleyMultipartRequest(
            Request.Method.POST, Constants.addProductUrl,
            Response.Listener<NetworkResponse> { result ->
                Log.e("Result ", String(result.data))
                if (result != null) {
                    pd.dismiss()
                    try {
                        val json = JSONObject(String(result.data))

                        if (json.getString("success") == "1") {

                            val productJson = json.getJSONObject("product")

                            val variantsArray = productJson.getJSONArray("variants")
                            val variantsList = ArrayList<ProductVariant>()
                            for (i in 0 until variantsArray.length()) {
                                val variantJson = variantsArray.getJSONObject(i)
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
                                    //todo manage discount
                                    variantJson.getString("variant_status")
                                )
                                variantsList.add(variant)
                            }

                            val product = ProductItem(
                                productJson.getString("product_id"),
                                productJson.getString("product_name"),
                                productJson.getString("product_code"),
                                Brands(productJson.getString("brand_id"), productJson.getString("brand_name"), ""),
                                Category(productJson.getString("category_id"), productJson.getString("category_name"), ""),
                                productJson.getString("discount_category"),
                                productJson.getString("product_image"),
                                variantsList
                            )

                            onProductAdded(product)
                            dismiss()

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
                pd.dismiss()
            },
            Response.ErrorListener { error ->
                pd.dismiss()
                Toast.makeText(context, error.message, Toast.LENGTH_LONG).show()
                Log.e("GotError", "" + error.message)
            }) {

            override fun getParams(): Map<String, String>? {
                return params
            }

            override fun getByteData(): Map<String, DataPart> {
                val multipartParams = HashMap<String, DataPart>()
                if(isFileSelected) {
                    multipartParams["image"] = DataPart("image", getFileDataFromDrawable(bitmap))
                }
                return multipartParams
            }
        }
        //adding the request to volley
        Volley.newRequestQueue(context).add(volleyMultipartRequest)
    }

    private fun generateBarCode (params: Map<String, String>) {
        Log.e("generateBarCode PARAMS", params.toString())
        val pd = ProgressDialog(context)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()
        val volleyMultipartRequest: VolleyMultipartRequest = object : VolleyMultipartRequest(
            Request.Method.POST, Constants.generateBarCodeUrl,
            Response.Listener<NetworkResponse> { result ->
                Log.e("Result ", String(result.data)+"..")
                if (result != null) {
                    pd.dismiss()
                    try {
                        val json = JSONObject(String(result.data))
                        if (json.getString("success") == "1") {

                            val productJson = json.getJSONObject("product")
                            barCodeET.setText(productJson.getString("variant_barcode"))
                            selectedVariantId = productJson.getString("variant_id")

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
                pd.dismiss()
            },
            Response.ErrorListener { error ->
                pd.dismiss()
//                Toast.makeText(context, error.data.message, Toast.LENGTH_LONG).show()
                Log.e("GotError", "" + error.message)
            }) {

            override fun getParams(): Map<String, String>? {
                return params
            }

            override fun getByteData(): Map<String, DataPart> {
                val multipartParams = HashMap<String, DataPart>()
                if(isFileSelected) {
                    multipartParams["image"] = DataPart("image", getFileDataFromDrawable(bitmap))
                }
                return multipartParams
            }
        }
        //adding the request to volley
        Volley.newRequestQueue(context).add(volleyMultipartRequest)
    }

    private fun getFileDataFromDrawable(bitmap: Bitmap): ByteArray? {
        val byteArrayOutputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 80, byteArrayOutputStream)
        return byteArrayOutputStream.toByteArray()
    }

    private fun openFileTypeBottomSheet() {
        val view: View = layoutInflater.inflate(R.layout.bottomsheet_file_selection, null)
        view.minimumHeight = 500

        val cameraBtn = view.findViewById<LinearLayout>(R.id.bottomsheet_fileSelection_cameraBtn)
        val explorerBtn = view.findViewById<LinearLayout>(R.id.bottomsheet_fileSelection_fileBtn)

        val dialog = BottomSheetDialog(context)

        cameraBtn.setOnClickListener {
            ImagePicker.with(context as Activity)
                .cameraOnly()
                .cropSquare()	    			//Crop image(Optional), Check Customization for more option
                .compress(1024)			//Final image size will be less than 1 MB(Optional)
                .maxResultSize(1080, 1080)	//Final image resolution will be less than 1080 x 1080(Optional)
                .createIntent {  intent ->
                    filePickerLauncher.launch(intent) }

            dialog.dismiss()
        }

        explorerBtn.setOnClickListener {
            ImagePicker.with(context as Activity)
                .galleryOnly()
                .cropSquare()	    			//Crop image(Optional), Check Customization for more option
                .compress(1024)			//Final image size will be less than 1 MB(Optional)
                .maxResultSize(1080, 1080)	//Final image resolution will be less than 1080 x 1080(Optional)
                .createIntent {  intent ->
                filePickerLauncher.launch(intent) }
            dialog.dismiss()
        }

        dialog.setContentView(view)
        dialog.show()

    }

    fun setBarcode(barcode: String) {
        // Update the EditText with the scanned barcode
        barCodeET.setText(barcode)
    }

    fun setImage(selectedBitmap : Bitmap) {
        bitmap = selectedBitmap
        productImageIV.setImageBitmap(selectedBitmap)
        isFileSelected = true
    }

    fun setData(productItem: ProductItem) {

        //Called while edit product because these elements are for variants and will be
        //edited from variants.

        headerTV.text = context.resources.getString(R.string.editProduct)

        variantView.visibility = View.GONE
        barcodeView.visibility = View.GONE
        discountET.visibility = View.GONE
        discountTypeHelper.visibility = View.GONE
        discountCategoryCB.visibility = View.GONE


        nameET.setText(productItem.productName)
        codeET.setText(productItem.productCode)
        categoryHelper.setText(productItem.category.name)
        selectedCategoryId = productItem.category.id
        brandHelper.setText(productItem.brand.name)
        selectedBrandId = productItem.brand.id
        selectedProductId = productItem.productID


        Picasso.get().load(BuildConfig.API_DOMAIN + productItem.imageUrl).placeholder(R.drawable.placeholder_image).into(productImageIV)

    }



}
