package com.pelisoft.fragments

import android.annotation.SuppressLint
import android.app.ProgressDialog
import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Response
import com.android.volley.RetryPolicy
import com.android.volley.VolleyError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.textfield.TextInputEditText
import com.google.gson.Gson
import com.google.zxing.BarcodeFormat
import com.google.zxing.ResultPoint
import com.google.zxing.client.android.BeepManager
import com.journeyapps.barcodescanner.BarcodeCallback
import com.journeyapps.barcodescanner.BarcodeResult
import com.journeyapps.barcodescanner.DecoratedBarcodeView
import com.journeyapps.barcodescanner.DefaultDecoderFactory
import com.journeyapps.barcodescanner.camera.CameraSettings
import com.pelisoft.BuildConfig
import com.pelisoft.R
import com.pelisoft.adapters.AutoCompleteAdapter
import com.pelisoft.adapters.CartAdapter
import com.pelisoft.adapters.CustomerListAdapter
import com.pelisoft.adapters.ProductAutoCompleteAdapter
import com.pelisoft.models.CartItem
import com.pelisoft.models.Customers
import com.pelisoft.models.Product
import com.pelisoft.models.ProductVariant
import com.pelisoft.models.Receipt
import com.pelisoft.utils.CartManager
import com.pelisoft.utils.CartUpdateListener
import com.pelisoft.utils.Constants
import com.pelisoft.utils.CustomerBottomSheet
import com.pelisoft.utils.DISCOUNTS
import com.pelisoft.utils.PrinterManager
import com.pelisoft.utils.Utility
import org.json.JSONException
import org.json.JSONObject


class SaleFragment : Fragment() {

    private lateinit var productNameET : AutoCompleteTextView
    private lateinit var productQtyET : TextInputEditText
    private lateinit var totalQtyTV : TextView
    private lateinit var totalAmtTV : TextView

    private lateinit var addBtn : ImageView

    private var productList = ArrayList<Product>();

    private lateinit var adapter: ProductAutoCompleteAdapter
    private lateinit var selectedProduct : Product
    private val gson = Gson()


    //BARCODE SCANNER
    public lateinit var barcodeView : DecoratedBarcodeView
    private lateinit var beepManager : BeepManager
    private var lastBarcodeScanned : String = ""
    private var isBarcodeScanned = false
    private var flashOn = false
    //BARCODE SCANNER

    //CUSTOMER
    private lateinit var customerLay : LinearLayout
    private lateinit var customerNameTV : TextView
    private lateinit var customerPhoneTV : TextView
    private lateinit var customerBottomSheet: CustomerBottomSheet
    private lateinit var selectedCustomer: Customers
    //CUSTOMER

    private lateinit var cartAdapter: CartAdapter

    public var useExternalReader = false


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view: View = inflater.inflate(R.layout.fragment_sale, container, false)

        productNameET = view.findViewById(R.id.sale_productET)
        productQtyET = view.findViewById(R.id.sale_productQtyET)
        val cartList = view.findViewById<RecyclerView>(R.id.sale_cartItemLV)
        addBtn = view.findViewById(R.id.sale_addItemBtn)

        customerLay = view.findViewById(R.id.sale_customerLay)
        customerNameTV = view.findViewById(R.id.sale_customerNameTV)
        customerPhoneTV = view.findViewById(R.id.sale_customerPhoneTV)

        val saleBtn = view.findViewById<RelativeLayout>(R.id.sale_saleBtn)
        totalQtyTV = view.findViewById(R.id.sale_totalQtyTV)
        totalAmtTV = view.findViewById(R.id.sale_totalAmtTV)
        val flashBtn = view.findViewById<ImageView>(R.id.barcode_scanner_flashBtn)


        val approvalCB = view.findViewById<CheckBox>(R.id.sale_approvalCB)
        val deleteCB = view.findViewById<CheckBox>(R.id.sale_deleteCB)

        getProductsApi()

        customerLay.setOnClickListener {
            customerBottomSheet = CustomerBottomSheet (context as Context, customerClickListener)
            customerBottomSheet.show()
        }

        adapter = ProductAutoCompleteAdapter(
            context as Context,
            R.layout.adapter_product_autocomplete,
            productList
        )

        productNameET.threshold = 1
        productNameET.setAdapter(adapter)

        productNameET.setOnItemClickListener { adapterView, view, i, l ->
            val product = adapterView.getItemAtPosition(i) as Product

            productNameET.setText("${product.productName}")

            if(product.variants.size == 1) {
                selectedProduct = product
            } else {
                showVariantSelectionDialog(product)
            }

        }

        productNameET.setOnEditorActionListener { _, actionId, event ->
            if (actionId == EditorInfo.IME_ACTION_DONE || (event != null && event.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN)) {
                if(useExternalReader) {
                    val scannedBarcode = productNameET.text.toString().trim()
                    searchItemFromBarcode(scannedBarcode)
                    productNameET.setText("")
                }
                true
            } else {
                false
            }
        }

        addBtn.setOnClickListener {
            if(productQtyET.text.toString().isNotBlank()) {
                val purchasedQty = productQtyET.text.toString().toInt()
                val cartItem = CartItem(selectedProduct.variants[0].variantId,
                    selectedProduct.variants[0].productId,
                    selectedProduct.productName,
                    selectedProduct.image,
                    selectedProduct.variants[0].discount,
                    selectedProduct.variants[0].discountType,
                    true,
                    purchasedQty,
                    selectedProduct.variants[0].price)

                CartManager.addItem(cartItem)
                beepManager.playBeepSoundAndVibrate()

                clearFields("")
            } else {
                Toast.makeText(context, "Please enter qty", Toast.LENGTH_LONG).show()
            }
        }

        saleBtn.setOnClickListener() {

            val itemsJson = gson.toJson(CartManager.getCartItems())
            Log.e("asd", itemsJson.toString())
            if(itemsJson.equals("[]")) {
                Toast.makeText(context, resources.getString(R.string.pleaseSelectProducts), Toast.LENGTH_LONG).show()
            } else {
                if(approvalCB.isChecked && deleteCB.isChecked) {
//                    sale_checkboxErrorView.setError("Select any one")
                } else if(approvalCB.isChecked) {
                    val params = HashMap<String, String>()

//                    params["stockId"] = productIdET.text.toString()
//                    params["userId"] =
//                        Utility.getSharedPreference(this.context as Context, Constants.userId )
//                    params["customerId"] = selectedCustomerId
//
//                    saleApprovalApi(params);

                } else if (deleteCB.isChecked) {
//                    performDeleteAction(itemsJson.toString())
                } else {
                    performSaleAction(itemsJson.toString());
                }
            }

        }

        //TODO manage approvals here
        approvalCB.visibility = View.GONE;
//        approvalCB.setOnCheckedChangeListener(CompoundButton.OnCheckedChangeListener { button, b ->
//
//            if(b) {
//
//            } else {
//                customerDetailsLay.visibility = View.VISIBLE
//                customerList.clear()
//            }
//        })


        //BARCODE SCANNER MANAGEMENT
        barcodeView = view.findViewById(R.id.barcode_scanner)
        val formats: Collection<BarcodeFormat> = listOf(BarcodeFormat.CODE_128, BarcodeFormat.CODE_128)
        barcodeView.setStatusText("")
        barcodeView.barcodeView.decoderFactory = DefaultDecoderFactory(formats)
        barcodeView.initializeFromIntent(requireActivity().intent)
        barcodeView.decodeContinuous(callback)
        beepManager = BeepManager(activity)
        barcodeView.barcodeView.cameraSettings.isAutoFocusEnabled = true;
        barcodeView.barcodeView.cameraSettings.focusMode = CameraSettings.FocusMode.CONTINUOUS;
        barcodeView.resume()
        //BARCODE SCANNER MANAGEMENT

        flashBtn.setOnClickListener {
            if(flashOn) {
                barcodeView.setTorchOff()
                flashOn = false
                flashBtn.setImageDrawable(resources.getDrawable(R.drawable.ic_flash_off))
            } else {
                barcodeView.setTorchOn()
                flashOn = true
                flashBtn.setImageDrawable(resources.getDrawable(R.drawable.ic_flash_on))
            }
        }

        //CART LIST MANAGEMENT
        cartAdapter = CartAdapter(this.context as Context)
        cartList.layoutManager = LinearLayoutManager(requireContext())
        cartList.adapter = cartAdapter
        cartAdapter.submitList(CartManager.getCartItems())
        CartManager.addCartListener(addCartListener)
        //CART LIST MANAGEMENT

        selectedCustomer = Customers("0", "Walkin Customer", "")

        return view
    }

    private val addCartListener = object : CartUpdateListener {
        override fun onCartUpdated(updatedCart: List<CartItem>, totalQty: Int, totalPrice: Double) {
            if (isAdded && context != null) {
                cartAdapter.submitList(updatedCart)
                totalAmtTV.text = "$totalPrice ${resources.getString(R.string.rupee)}"
                totalQtyTV.text = "$totalQty Items"
            }
        }

    }

    private val customerClickListener = object : CustomerListAdapter.RecyclerTouchListener {
        override fun onClickCustomerItem(item: Customers) {
            selectedCustomer = item
            customerNameTV.text = item.customerName
            customerPhoneTV.text = item.customerContact
            customerBottomSheet.dismiss()
        }

    }

    private val callback: BarcodeCallback = object : BarcodeCallback {
        override fun barcodeResult(result: BarcodeResult) {
            beepManager.playBeepSoundAndVibrate()
            barcodeView.pause()
            isBarcodeScanned = true
            searchItemFromBarcode(result.text)
        }

        override fun possibleResultPoints(resultPoints: List<ResultPoint>) {}
    }


    private fun searchItemFromBarcode(barcode : String) {

        val pd = ProgressDialog(this.context)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()

        val url: String = Constants.searchItemFromBarcodeUrl
        Log.e("URL", url)
        val stringRequest: StringRequest =
            object : StringRequest(
                Method.POST,
                url,
                Response.Listener { result ->
                    Log.e("Search Result ", "$result..")
                    if (result != null) {
                        pd.dismiss()
                        try {
                            val json = JSONObject(result)
                            if (json.getString("success") == "1") {



                                val productDetail = json.getJSONObject("product_detail")

                                val discountType = if(productDetail.getString("variant_discount_category") == "percentage") "%" else "\u20B9"

                                val item = CartItem(productDetail.getString("variant_id"),
                                                    productDetail.getString("product_id"),
                                                    productDetail.getString("product_name"),
                                                    productDetail.getString("product_image"),
                                                    productDetail.getString("variant_discount"),
                                                    discountType,
                                     true,
                                                1,
                                                    productDetail.getString("variant_price"),
                                    )

                                CartManager.addItem(item)
                                barcodeView.resume()

                            } else {
                                Toast.makeText(
                                    this.context, json.getString("message"),
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        } catch (e: JSONException) {
                            e.printStackTrace()
                        }
                    } else {
                        pd.dismiss()
                        Toast.makeText(this.context, R.string.noInternetMsg, Toast.LENGTH_LONG)
                            .show()
                    }
                },
                Response.ErrorListener { volleyError ->
                    pd.dismiss()
                    Toast.makeText(this.context, R.string.slowInternetMsg, Toast.LENGTH_LONG).show()
                    Log.e("Volley Error", volleyError.toString())
                }) {

                override fun getParams(): Map<String, String?>? {
                    val param = HashMap<String, String>()
                    param["barcode"] = barcode
                    Log.e("search params", param.toString());
                    return param
                }

            }

        //Creating a Request Queue
        val requestQueue = Volley.newRequestQueue(this.context)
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

        barcodeView.resume()

    }



    private fun getProductsApi() {

        productList.clear()

        val pd = ProgressDialog(context)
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
                    Log.e("Product List Result ", "$result..")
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
                                            variantJson.getString("variant_status"),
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
                                Toast.makeText(
                                    context, json.getString("message"),
                                    Toast.LENGTH_LONG
                                ).show()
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
                    val params = java.util.HashMap<String, String>()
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



    private fun saleProductApi(params: HashMap<String, String>) {

        val purchasedItems = CartManager.getCartItems().map { it.copy() }.toCollection(ArrayList())

        val pd = ProgressDialog(this.context)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()

        val url: String = Constants.saleUrl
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
                            Log.e("result", result)
                            val json = JSONObject(result)
                            if (json.getString("success") == "1") {
                                if(BuildConfig.PRINTER_SUPPORT) {

                                    val alert = Utility.showAlert(context as Context,
                                        resources.getString(R.string.success),
                                        json.getString("message"))

                                    alert.setPositiveButton(resources.getString(R.string.printReceipt)){
                                            dialogInterface, which ->
                                        val receipt = Receipt(json.getString("invoiceId"), selectedCustomer, purchasedItems)
                                        val isConnected = PrinterManager.connectPrinter(context as Context)
                                        if (isConnected) {
                                            PrinterManager.printReceipt(context as Context, receipt)
                                        } else {
                                            Toast.makeText(context, "Failed to connect to printer", Toast.LENGTH_SHORT).show()
                                        }
                                        //todo refresh fragment
//                                        val fragment = parentFragmentManager.findFragmentById(R.id.saleActivity_frame)
//                                        fragment?.let {
//                                            parentFragmentManager.beginTransaction()
//                                                .detach(it)
//                                                .attach(it)
//                                                .commit()
//                                        }


                                    }

                                    alert.setNegativeButton("No"){ dialogInterface, which ->
                                        dialogInterface.dismiss()
                                    }

                                    val alertDialog: AlertDialog = alert.create()
                                    alertDialog.setCancelable(false)
                                    alertDialog.show()
                                } else {
                                    Toast.makeText(context as Context, json.getString("message"), Toast.LENGTH_LONG).show()
                                }

//                                sale_itemTable.removeAllViews()
                                clearFields("all");
                                getProductsApi()
                            } else {
                                Toast.makeText(
                                    this.context, json.getString("message"),
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        } catch (e: JSONException) {
                            e.printStackTrace()
                        }
                    } else {
                        pd.dismiss()
                        Toast.makeText(this.context, R.string.noInternetMsg, Toast.LENGTH_LONG)
                            .show()
                    }
                },
                Response.ErrorListener { volleyError ->
                    pd.dismiss()
                    Toast.makeText(this.context, R.string.slowInternetMsg, Toast.LENGTH_LONG).show()
                    Log.e("Volley Error", volleyError.toString())
                }) {

                override fun getParams(): Map<String, String?>? {
                    Log.e("sale params", params.toString());
                    return params
                }

            }

        //Creating a Request Queue
        val requestQueue = Volley.newRequestQueue(this.context)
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



    private fun performSaleAction(items : String) {

        Log.e("SALE ITEM LIST", CartManager.getCartItems().toString())

        val builder = Utility.showAlert(
            context as Context,
            "Confirmation",
            "Are you sure you want to sale this product?"
        )

        builder.setPositiveButton("Yes"){ dialogInterface, which ->
            val params = HashMap<String, String>()

            params["items"] = items
            params["customerId"] = selectedCustomer.customerId
            params["userId"] = Utility.getSharedPreference(this.context as Context, Constants.userId)

            saleProductApi(params);
        }

        builder.setNegativeButton("No"){ dialogInterface, which ->
            dialogInterface.dismiss()
        }

        val alertDialog: androidx.appcompat.app.AlertDialog = builder.create()
        alertDialog.setCancelable(false)
        alertDialog.show()

    }

    private fun clearFields(field : String = "some") {

        if (field == "all") {
            totalQtyTV.text = ""
            totalAmtTV.text = ""
            customerNameTV.text = resources.getString(R.string.walk_in)
            customerPhoneTV.text = ""
            selectedCustomer = Customers("0", "Walkin Customer", "")
            CartManager.clearCart()
        }

        productNameET.setText("")
        productQtyET.setText("")
//        sale_approvalCB.isChecked = false
//        sale_deleteCB.isChecked = false

    }

    override fun onPause() {
        barcodeView.pause()
        super.onPause()
    }

    override fun onDestroy() {
        barcodeView.pause()
        CartManager.clearCart()
        super.onDestroy()
    }

    override fun onResume() {
        barcodeView.resume()
        super.onResume()
    }



    private fun showVariantSelectionDialog(product: Product) {

        val variantNames = product.variants.map { it -> it.variantName }.toTypedArray()

        AlertDialog.Builder(context as Context)
            .setTitle("Select Variant")
            .setItems(variantNames) { _, which ->

                val productName = if(which == 0) {
                    product.productName
                } else {
                    "${product.productName} (${product.variants[which].variantName})"
                }

                val product = Product (
                    product.productId,
                    productName,
                    product.productCode,
                    product.image,
                    product.status,
                    arrayListOf(product.variants[which])
                )
                selectedProduct = product
                productNameET.setText(productName)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

//    private fun saleApprovalApi(params: HashMap<String, String>) {
//
//        val pd = ProgressDialog(this.context)
//        pd.setMessage("Loading")
//        pd.setCancelable(false)
//        pd.show()
//
//        val url: String = Constants.saleApprovalUrl
//        Log.e("URL", url)
//        val stringRequest: StringRequest =
//            object : StringRequest(
//                Method.POST,
//                url,
//                Response.Listener { result ->
//                    Log.e("Result ", "$result..")
//                    if (result != null) {
//                        pd.dismiss()
//                        try {
//                            Log.e("result", result)
//                            val json = JSONObject(result)
//                            if (json.getString("success") == "1") {
//
//                                Toast.makeText(
//                                    this.context, json.getString("message"),
//                                    Toast.LENGTH_LONG
//                                ).show()
//
//                                clearFields();
//
//                            } else {
//                                Toast.makeText(
//                                    this.context, json.getString("message"),
//                                    Toast.LENGTH_LONG
//                                ).show()
//                            }
//                        } catch (e: JSONException) {
//                            e.printStackTrace()
//                        }
//                    } else {
//                        pd.dismiss()
//                        Toast.makeText(this.context, R.string.noInternetMsg, Toast.LENGTH_LONG)
//                            .show()
//                    }
//                },
//                Response.ErrorListener { volleyError ->
//                    pd.dismiss()
//                    Toast.makeText(this.context, R.string.slowInternetMsg, Toast.LENGTH_LONG).show()
//                    Log.e("Volley Error", volleyError.toString())
//                }) {
//
//                override fun getParams(): Map<String, String?>? {
//                    return params
//                }
//
//            }
//
//        //Creating a Request Queue
//        val requestQueue = Volley.newRequestQueue(this.context)
//        //Adding request to the queue
//        stringRequest.retryPolicy = object : RetryPolicy {
//            override fun getCurrentTimeout(): Int {
//                return Constants.apiTimeOut
//            }
//
//            override fun getCurrentRetryCount(): Int {
//                return 0
//            }
//
//            @Throws(VolleyError::class)
//            override fun retry(error: VolleyError) {
//            }
//        }
//        requestQueue.add(stringRequest)
//    }

//    private fun performDeleteAction(items : String) {
//
//        val builder = Utility.showAlert(
//            context as Context,
//            "Confirmation",
//            "Are you sure you want to delete this product?"
//        )
//
//        builder.setPositiveButton("Yes"){ dialogInterface, which ->
//            val params = HashMap<String, String>()
//
//            //TODO add params here..
//            params.put("items", items)
//            params.put(
//                "userId", Utility.getSharedPreference(
//                    this.context as Context,
//                    Constants.userId
//                )
//            )
//
//            deleteProductApi(params);
//        }
//
//        builder.setNegativeButton("No"){ dialogInterface, which ->
//            dialogInterface.dismiss()
//        }
//
//        val alertDialog: androidx.appcompat.app.AlertDialog = builder.create()
//        alertDialog.setCancelable(false)
//        alertDialog.show()
//
//    }

//    private fun deleteProductApi(params: HashMap<String, String>) {
//
//        val pd = ProgressDialog(this.context)
//        pd.setMessage("Loading")
//        pd.setCancelable(false)
//        pd.show()
//
//        val url: String = Constants.deleteProductUrl
//        Log.e("URL", url)
//        val stringRequest: StringRequest =
//            object : StringRequest(
//                Method.POST,
//                url,
//                Response.Listener { result ->
//                    Log.e("Result ", "$result..")
//                    if (result != null) {
//                        pd.dismiss()
//                        try {
//                            Log.e("result", result)
//                            val json = JSONObject(result)
//                            if (json.getString("success") == "1") {
//
//                                Toast.makeText(
//                                    this.context, json.getString("message"),
//                                    Toast.LENGTH_LONG
//                                ).show()
////                                sale_itemTable.removeAllViews()
//                                clearFields("all");
//                                getProductsApi()
//                            } else {
//                                Toast.makeText(
//                                    this.context, json.getString("message"),
//                                    Toast.LENGTH_LONG
//                                ).show()
//                            }
//                        } catch (e: JSONException) {
//                            e.printStackTrace()
//                        }
//                    } else {
//                        pd.dismiss()
//                        Toast.makeText(this.context, R.string.noInternetMsg, Toast.LENGTH_LONG)
//                            .show()
//                    }
//                },
//                Response.ErrorListener { volleyError ->
//                    pd.dismiss()
//                    Toast.makeText(this.context, R.string.slowInternetMsg, Toast.LENGTH_LONG).show()
//                    Log.e("Volley Error", volleyError.toString())
//                }) {
//
//                override fun getParams(): Map<String, String?>? {
//                    return params
//                }
//
//            }
//
//        //Creating a Request Queue
//        val requestQueue = Volley.newRequestQueue(this.context)
//        //Adding request to the queue
//        stringRequest.retryPolicy = object : RetryPolicy {
//            override fun getCurrentTimeout(): Int {
//                return Constants.apiTimeOut
//            }
//
//            override fun getCurrentRetryCount(): Int {
//                return 0
//            }
//
//            @Throws(VolleyError::class)
//            override fun retry(error: VolleyError) {
//            }
//        }
//        requestQueue.add(stringRequest)
//    }


}