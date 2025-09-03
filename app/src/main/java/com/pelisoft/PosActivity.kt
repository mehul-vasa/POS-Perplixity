package com.pelisoft

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.ProgressDialog
import android.content.DialogInterface
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.RelativeLayout

import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Response
import com.android.volley.RetryPolicy
import com.android.volley.VolleyError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.gson.Gson
import com.pelisoft.adapters.CustomerListAdapter
import com.pelisoft.adapters.PosItemAdapter
import com.pelisoft.fragments.CartBottomSheet
import com.pelisoft.models.Brands
import com.pelisoft.models.CartItem
import com.pelisoft.models.Category
import com.pelisoft.models.Customers
import com.pelisoft.models.Product
import com.pelisoft.models.ProductVariant
import com.pelisoft.models.Receipt
import com.pelisoft.utils.CartManager
import com.pelisoft.utils.CartUpdateListener
import com.pelisoft.utils.Constants
import com.pelisoft.utils.Constants.normalDateFormat
import com.pelisoft.utils.CustomerBottomSheet
import com.pelisoft.utils.PrinterManager
import com.pelisoft.utils.Roles
import com.pelisoft.utils.Utility
import com.pelisoft.utils.Utility.getDate
import org.json.JSONException
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import kotlin.collections.HashMap


class PosActivity : BaseActivity(), PosItemAdapter.RecyclerTouchListener, CustomerListAdapter.RecyclerTouchListener,
    CartUpdateListener {

    private var productList = ArrayList<Product>()
    private var brandList = ArrayList<Brands>()
    private var categoryList = ArrayList<Category>()

    private lateinit var selectedCustomer : Customers

//    private var totalAmt = 0
    private lateinit var searchView : SearchView

    private lateinit var adapter: PosItemAdapter

    private var saleItemList = ArrayList<CartItem>()

    lateinit var saleBtn : RelativeLayout
    private lateinit var totalAmtTV : TextView
    private lateinit var totalQtyTV : TextView

    private lateinit var customerNameTV : TextView
    private lateinit var customerPhoneTV : TextView

    private lateinit var customerBottomSheet: CustomerBottomSheet

    private val gson = Gson()

    private val getProductParams = HashMap<String, String>()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setView(R.layout.activity_pos, resources.getString(R.string.sale))

        searchView = findViewById(R.id.pos_searchView)

        val itemGrid = findViewById<RecyclerView>(R.id.pos_itemGrid)

        saleBtn = findViewById(R.id.pos_saleBtn)
        totalAmtTV = findViewById(R.id.pos_totalAmtTV)
        totalQtyTV = findViewById(R.id.pos_totalQtyTV)

        customerNameTV = findViewById(R.id.pos_customerNameTV)
        customerPhoneTV = findViewById(R.id.pos_customerPhoneTV)
        val customerLay = findViewById<LinearLayout>(R.id.pos_customerLay)

        val cartBtn = findViewById<RelativeLayout>(R.id.pos_cartBtn)

        cartBtn.setOnClickListener {
            val cartSheet = CartBottomSheet(this)
            cartSheet.show(supportFragmentManager, "CartBottomSheet")
        }

        CartManager.addCartListener(this)
        adapter = PosItemAdapter(this, productList, this, "pos")
        itemGrid.layoutManager = GridLayoutManager(this, 3)
        itemGrid.adapter = adapter

        getProductsApi(getProductParams)
        brandList = dbHelper.brands
        categoryList = dbHelper.categories


        customerLay.setOnClickListener {
            customerBottomSheet = CustomerBottomSheet (this, this)
            customerBottomSheet.show()
        }

        saleBtn.setOnClickListener {

            if(CartManager.getCartItems().isEmpty()) {
                Toast.makeText(this, resources.getString(R.string.pleaseSelectProducts), Toast.LENGTH_LONG).show()
            } else {
                performSaleAction();
            }

        }

        menuBtn.visibility = View.VISIBLE
        menuBtn.setOnClickListener { showPopup(it) }

        if(Utility.getSharedPreference(this, Constants.role) != Roles.SALE_PERSON) {
            dateTV.text = getDate(normalDateFormat);
            calendarBtn.visibility = View.VISIBLE
            calendarBtn.setOnClickListener {
                openDatePickerDialog()
            }
        }

        quickSaleBtn.visibility = View.VISIBLE
        quickSaleBtn.setOnClickListener {
            startActivity(Intent(this, QuickSaleActivity::class.java))
        }


        if(Utility.getSharedPreference(this, Constants.role) == Roles.SALE_PERSON) {
            backBtn.visibility = View.GONE
            logoutBtn.visibility = View.VISIBLE
        }

        searchBtn.visibility = View.VISIBLE
        searchBtn.setOnClickListener {
            searchView.visibility = View.VISIBLE
        }

        logoutBtn.setOnClickListener {

            val popup = PopupMenu(this, it)
            val inflater: MenuInflater = popup.menuInflater
            inflater.inflate(R.menu.employee_navigation_menu, popup.menu)

            popup.setOnMenuItemClickListener { item ->
                when(item.itemId) {
                    R.id.employeeNavigation_logout ->
                        logout()

                    R.id.employeeNavigation_sync ->
                        syncData()
                }
                true
            }



            popup.show()
        }

        selectedCustomer = Customers("0", "Walkin Customer", "")

        if(BuildConfig.PRINTER_SUPPORT) {
            //CHECK PRINTER STATUS
            val isConnected = PrinterManager.connectPrinter(this)
            if (!isConnected) {
                val builder = Utility.showAlert(this,
                    resources.getString(R.string.error),
                    resources.getString(R.string.printerNotConnectedMsg))

                builder.setPositiveButton(resources.getString(R.string.connect), DialogInterface.OnClickListener { _, _ ->
                    startActivity(Intent(this, PrinterSettingsActivity::class.java))
                })

                val alertDialog = builder.create()
                alertDialog.show()
            }
        }

        backBtn.setOnClickListener {
            startActivity(Intent(this, Dashboard::class.java))
            finish()
        }

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener{
            override fun onQueryTextSubmit(query: String?): Boolean {
                adapter.filter.filter(query)
                searchView.visibility = View.GONE
                return false
            }
            override fun onQueryTextChange(newText: String?): Boolean {
//                if (newText.isNullOrEmpty() ) {
//                    searchView.visibility = View.GONE
//                    adapter.filter.filter("")
//                } else {
                    adapter.filter.filter(newText)
//                }

                return true
            }
        })

        val closeButton = searchView.findViewById<ImageView>(R.id.search_close_btn)
        closeButton.setOnClickListener {
            searchView.setQuery("", false)
            searchView.visibility = View.GONE
            searchView.clearFocus()
            adapter.filter.filter("")
        }

    }

    private fun syncData() {
        getAllCategoriesApi("")
        getAllBrandsApi("")
    }

    private fun openDatePickerDialog() {

        val mcurrentDate = Calendar.getInstance()
        val mDay = mcurrentDate[Calendar.DAY_OF_MONTH]
        val mMonth = mcurrentDate[Calendar.MONTH]
        val mYear = mcurrentDate[Calendar.YEAR]
        val datePickerDialog = DatePickerDialog(this,
            { datepicker, selectedyear, selectedmonth, selectedday -> //month = month + 1;
                val newDate = Calendar.getInstance()
                newDate[selectedyear, selectedmonth] = selectedday
                val sdf = SimpleDateFormat("dd-MM-yyyy")
                val dateSelected = sdf.format(newDate.time)
                dateTV.setText(dateSelected)
//                recordDate = Utility.changeDateFormat("dd-MM-yyyy", "yyyy-MM-dd", dateTV.text.toString())
                Log.e("dob", dateSelected)
            }, mYear, mMonth, mDay
        )
        datePickerDialog.show()
    }


    private fun performSaleAction() {

        val intent = Intent(this, CheckoutActivity::class.java)
        intent.putExtra("customer", selectedCustomer)
        startActivity(intent)


//        val builder = Utility.showAlert(
//            this,
//            resources.getString(R.string.confirmation),
//            "Are you sure you want to sale this product?"
//        )
//
//        builder.setPositiveButton("Yes"){ dialogInterface, which ->
//            val params = HashMap<String, String>()
//
//            params["items"] = items
//            params["userId"] = Utility.getSharedPreference( this, Constants.userId)
//            params["customerId"] = selectedCustomer.customerId
//            //todo manege role here
//            if(Utility.getSharedPreference(this, Constants.userId) != "1") {
//                params["date"] = Utility.changeDateFormat("dd-MM-yyyy", "yyyy-MM-dd", dateTV.text.toString())
//            }
//
//            Log.e("Sale Params", params.toString())
//
//            saleProductApi(params);
//        }
//
//        builder.setNegativeButton("No"){ dialogInterface, which ->
//            dialogInterface.dismiss()
//        }
//
//        val alertDialog: androidx.appcompat.app.AlertDialog = builder.create()
//        alertDialog.setCancelable(false)
//        alertDialog.show()

    }

    private fun saleProductApi(params: HashMap<String, String>) {

        val pd = ProgressDialog(this)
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
                    if (result != null) {
                        pd.dismiss()
                        try {
                            Log.e("result", result)
                            val json = JSONObject(result)
                            if (json.getString("success") == "1") {

                                if(BuildConfig.PRINTER_SUPPORT) {
                                    val alert = Utility.showAlert(this,
                                        resources.getString(R.string.success),
                                        json.getString("message"))

                                    alert.setPositiveButton(resources.getString(R.string.printReceipt)){
                                            _, which ->

                                        val receipt = Receipt(json.getString("invoiceId"), selectedCustomer, CartManager.getCartItems())


                                        val isConnected = PrinterManager.connectPrinter(this)
                                        if (isConnected) {
                                            PrinterManager.printReceipt(this, receipt)
                                        } else {
                                            Toast.makeText(this, "Failed to connect to printer", Toast.LENGTH_SHORT).show()
                                        }

                                        Log.e("RECEIPT", receipt.toString())

                                        saleItemList.clear()

                                    }

                                    alert.setNegativeButton("No"){ dialogInterface, which ->
                                        dialogInterface.dismiss()
                                        saleItemList.clear()
                                    }

                                    val alertDialog: androidx.appcompat.app.AlertDialog = alert.create()
                                    alertDialog.setCancelable(false)
                                    alertDialog.show()
                                } else {
                                    Toast.makeText(this,  json.getString("message"), Toast.LENGTH_LONG).show()
                                }

                                clearFields();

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
                        Toast.makeText(this, R.string.noInternetMsg, Toast.LENGTH_LONG)
                            .show()
                    }
                },
                Response.ErrorListener { volleyError ->
                    pd.dismiss()
                    Toast.makeText(this, R.string.slowInternetMsg, Toast.LENGTH_LONG).show()
                    Log.e("Volley Error", volleyError.toString())
                }) {

                override fun getParams(): Map<String, String?>? {
                    Log.e("sale params", params.toString());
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

    private fun clearFields() {


        customerNameTV.text = resources.getString(R.string.walk_in)
        customerPhoneTV.visibility = View.GONE
        totalQtyTV.text = ""
        totalAmtTV.text = ""
//
//        totalQty = 0
//        totalAmt = 0

    }

    private fun getProductsApi(param: HashMap<String, String>) {

        productList.clear()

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

    override fun onClickCustomerItem(item: Customers) {
        selectedCustomer = item
        customerNameTV.text = item.customerName
        customerPhoneTV.text = item.customerContact
        customerBottomSheet.dismiss()
    }

    override fun onCartUpdated(updatedCart: List<CartItem>, totalQty: Int, totalAmt: Double) {

        totalAmtTV.text = "$totalAmt ${resources.getString(R.string.rupee)}"
        totalQtyTV.text = "$totalQty Items"
        searchView.visibility = View.GONE

    }

    override fun onClickProductItem(item: CartItem) {

    }

    //-------------CODE FOR NON ADMIN USER----------------------
    private fun getAllBrandsApi(time: String) {

        brandList.clear()

        val pd = ProgressDialog(this)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()

        val url: String = Constants.getAllBrandsUrl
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

                                val itemJson = json.getJSONArray("brands")

                                for (i in 0 until itemJson.length()) {
                                    val item = itemJson.getJSONObject(i);
                                    dbHelper.saveBrand(
                                        Brands(
                                            item.getString("brand_id"),
                                            item.getString("brand_name"),
                                            item.getString("brand_status")
                                        )
                                    )
                                }

                                brandList = dbHelper.brands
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
                    val param = HashMap<String, String>()
                    param["last_sync_on"] = time
                    Log.e("Brand Params ", param.toString())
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

    private fun getAllCategoriesApi(time: String) {

        val pd = ProgressDialog(this)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()

        val url: String = Constants.getCategoriesListUrl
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
                                val itemJson = json.getJSONArray("category")
                                for (i in 0 until itemJson.length()) {
                                    val item = itemJson.getJSONObject(i);
                                    dbHelper.saveCategories(
                                        Category(
                                            item.getString("category_id"),
                                            item.getString("category_name"),
                                            item.getString("category_status")
                                        )
                                    )
                                }

                                categoryList = dbHelper.categories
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
                    val param = HashMap<String, String>()
                    param["last_sync_on"] = time
                    Log.d("get cat param", param.toString())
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

    private fun logout() {
        val builder =
            AlertDialog.Builder(this)
        builder.setCancelable(false)
        builder.setMessage(R.string.logoutMsg)
        builder.setTitle("")
        builder.setPositiveButton(
            R.string.yes,
            DialogInterface.OnClickListener { dialog, which ->
                Utility.setSharedPreferenceBool(this, Constants.isUserLoggedIn, false);
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            })
        builder.setNegativeButton(
            R.string.no,
            DialogInterface.OnClickListener { dialog, which -> dialog.dismiss() })
        val alert = builder.create()
        alert.show()
    }

    private fun showPopup(v : View){

        val popup = PopupMenu(this, v)
        val inflater: MenuInflater = popup.menuInflater
        inflater.inflate(R.menu.filter_options, popup.menu)

        // Add items dynamically to "Brands" submenu
        val brandsSubMenu = popup.menu.findItem(R.id.filterOptions_brands).subMenu
        brandList.forEachIndexed { index, brand ->
            brandsSubMenu?.add(1, index, 0, brand.name)
        }

        // Add items dynamically to "Categories" submenu
        val categoriesSubMenu = popup.menu.findItem(R.id.filterOptions_categories).subMenu
        categoryList.forEachIndexed { index, category ->
            categoriesSubMenu?.add(2, index, 0, category.name)
        }

        popup.setOnMenuItemClickListener { menuItem ->
            handleMenuItemClick(menuItem)
            true
        }
        popup.show()
    }

    private fun handleMenuItemClick(menuItem: MenuItem) {

        when (menuItem.groupId) {
            1 -> {
                // Handle Brands submenu item click
                val selectedBrand = brandList[menuItem.itemId]
                getProductParams["type"] = "brand"
                getProductParams["id"] = selectedBrand.id
                currentFilterTV.text = selectedBrand.name
            }
            2 -> {
                // Handle Categories submenu item click
                val selectedCategory = categoryList[menuItem.itemId]
                getProductParams["type"] = "category"
                getProductParams["id"] = selectedCategory.id
                currentFilterTV.text = selectedCategory.name
            }
            else -> {
                when (menuItem.itemId) {
                    R.id.filterOptions_all -> {
                        getProductParams["type"] = "all"
                        currentFilterTV.text = resources.getString(R.string.allProducts)
                    }
                    R.id.filterOptions_favourite -> {
                        getProductParams["type"] = "favourites"
                        currentFilterTV.text = resources.getString(R.string.favourite)
                    }
                }
            }
        }

        getProductsApi(getProductParams)

    }

    override fun onDestroy() {
        CartManager.clearCart()
        super.onDestroy()
    }

}