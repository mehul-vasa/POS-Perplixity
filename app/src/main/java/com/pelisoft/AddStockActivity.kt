package com.pelisoft

import android.app.Activity
import android.app.ProgressDialog
import android.content.DialogInterface
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.View
import android.widget.*
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import com.android.volley.Response
import com.android.volley.RetryPolicy
import com.android.volley.VolleyError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.github.dhaval2404.imagepicker.ImagePicker
import com.pelisoft.adapters.ProductAutoCompleteAdapter
import com.pelisoft.models.Product
import com.pelisoft.models.ProductVariant
import com.pelisoft.utils.AddProductBottomSheet
import com.pelisoft.utils.Constants
import com.pelisoft.utils.Utility
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.util.*


class AddStockActivity : BaseActivity() {



    private lateinit var autoCompleteTextView : AutoCompleteTextView
    private lateinit var variantSpinner : Spinner
    private lateinit var variantSpinnerET : EditText

    private lateinit var quantityET : EditText

    private var productList = ArrayList<Product>();

    private lateinit var adapter: ProductAutoCompleteAdapter

    private var selectedProduct: Product? = null
    private var selectedVariant: ProductVariant? = null


    private lateinit var addProductDialog: AddProductBottomSheet

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setView(R.layout.activity_add_stock,
            resources.getString(R.string.addStock))

        autoCompleteTextView = findViewById(R.id.addStock_productET)
        val addProductBtn : ImageView = findViewById(R.id.addStock_addProductBtn)
        addProductBtn.visibility = View.GONE

        variantSpinner = findViewById(R.id.addStock_variantSP)
        variantSpinnerET = findViewById(R.id.addStock_variantET)

        quantityET = findViewById(R.id.addStock_quantityET)

        val addBtn : Button = findViewById(R.id.addStock_addStockBtn)



        addProductBtn.setOnClickListener {
            openAddProductBottomSheet()
        }

        getProductsApi()

        adapter = ProductAutoCompleteAdapter(this,  R.layout.adapter_product_autocomplete, productList)

        autoCompleteTextView.threshold = 1
        autoCompleteTextView.setAdapter(adapter)

        autoCompleteTextView.setOnItemClickListener { adapterView, view, position, l ->
//            val products = adapterView.getItemAtPosition(i) as Product
//            autoCompleteTextView.setText(products.productName + " (" + products.productCode + ")" )
//            populateVariants(products.variants)

//            val selectedProductName = productList[position]
            selectedProduct = adapterView.getItemAtPosition(position) as Product

            // Populate spinner with variants of selected product
            selectedProduct?.let {
                val variantNames = it.variants.map { variant -> variant.variantName }
                populateVariants(variantNames)
            }

            autoCompleteTextView.setText(selectedProduct!!.productName + " (" + selectedProduct!!.productCode + ")" )

        }

        variantSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                selectedProduct?.let {
                    selectedVariant = it.variants[position] // Get selected variant
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        addBtn.setOnClickListener {

            selectedVariant?.let {
                if (quantityET.text.toString().isEmpty()) {
                    quantityET.error = resources.getString(R.string.mandatoryField)
                } else {
                    val params = HashMap<String, String>()
                    params["productId"] = it.variantId
                    params["quantity"] = quantityET.text.toString()
                    params["userId"] = Utility.getSharedPreference(this, Constants.userId);
                    addToStockApi(params)
                }
            } ?: run {
                autoCompleteTextView.error = resources.getString(R.string.mandatoryField)
            }

        }

    }

    private fun populateVariants(variants: List<String>) {

        variantSpinnerET.visibility = View.GONE
        variantSpinner.visibility = View.VISIBLE

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            variants
        )

        variantSpinner.adapter = adapter

    }


    private fun addToStockApi(params: HashMap<String, String>) {
        val pd = ProgressDialog(this)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()

        val url: String = Constants.addStockUrl
        Log.e("URL", url)
        val stringRequest: StringRequest =
            @RequiresApi(Build.VERSION_CODES.O)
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

                                val alert = Utility.showAlert(this, resources.getString(R.string.successful),
                                            json.getString("message"))
                                alert.setPositiveButton(resources.getString(R.string.ok),
                                    DialogInterface.OnClickListener { dialogInterface, i ->
                                        dialogInterface.dismiss()
                                        clearInputField()
                                    })
                                alert.show()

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
                    Log.e("add stock params", params.toString())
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

    @RequiresApi(Build.VERSION_CODES.O)
    private fun clearInputField() {
        quantityET.setText("")
        quantityET.requestFocus()
    }

    private fun getProductsApi() {

        val pd = ProgressDialog(this)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()

        val url: String = Constants.getProductListUrl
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

                                val productsArray = json.getJSONArray("products")

                                for (i in 0 until productsArray.length()) {
                                    val productJson = productsArray.getJSONObject(i);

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

                                    val products = Product(
                                        productJson.getString("productId"),
                                        productJson.getString("productName"),
                                        productJson.getString("productCode"),
                                        productJson.getString("productImage"),
                                        "",
                                        variantsList
                                    )
                                    productList.add(products)
                                }
                                adapter.notifyDataSetChanged()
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
                    val params = HashMap<String, String>()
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

    private fun openAddProductBottomSheet() {

        //todo

//        addProductDialog = AddProductBottomSheet(this, filePickerLauncher, dbHelper.categories, dbHelper.brands) { product ->
//            selectedProductId = product.productID
//            autoCompleteTextView.setText(product.productName)
//        }
//        addProductDialog.show()

    }

    private val filePickerLauncher: ActivityResultLauncher<Intent> =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()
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

    //BOTTOM SHEET TO UPLOAD IMAGE


}