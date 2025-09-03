package com.pelisoft

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.app.ProgressDialog
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Gravity
import android.view.Menu
import android.view.MenuInflater
import android.view.View
import android.widget.ExpandableListView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.view.menu.MenuBuilder
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import com.android.volley.Response
import com.android.volley.RetryPolicy
import com.android.volley.VolleyError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.bottomappbar.BottomAppBar
import com.pelisoft.adapters.CustomExpandableListAdapter
import com.pelisoft.fragments.CustomerListFragment
import com.pelisoft.fragments.DashboardFragment
import com.pelisoft.fragments.PatientsFragment
import com.pelisoft.fragments.ProductListFragment
import com.pelisoft.models.Brands
import com.pelisoft.models.Category
import com.pelisoft.models.Product
import com.pelisoft.models.ProductVariant
import com.pelisoft.models.TreatmentProducts
import com.pelisoft.models.Treatments
import com.pelisoft.reports.EmployeeReportActivity
import com.pelisoft.reports.SaleReport
import com.pelisoft.reports.YearlyReportActivity
import com.pelisoft.utils.Constants
import com.pelisoft.utils.Constants.brandSyncTime
import com.pelisoft.utils.Constants.categorySyncTime
import com.pelisoft.utils.Constants.productSyncTime
import com.pelisoft.utils.Constants.treatmentProductsSyncTime
import com.pelisoft.utils.Constants.treatmentsSyncTime
import com.pelisoft.utils.DatabaseHelper
import com.pelisoft.utils.DrawerArrowDrawable
import com.pelisoft.utils.Utility
import me.ibrahimsn.lib.SmoothBottomBar
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.util.*


class Dashboard : AppCompatActivity() {

    //RUNTIME PERMISSIONS
    private val PERMISSION_CALLBACK_CONSTANT = 100
    //RUNTIME PERMISSIONS

    //DRAWER
    private lateinit var drawerArrowDrawable: DrawerArrowDrawable
    private lateinit var drawerIndicator: ImageView
    private lateinit var drawer: DrawerLayout
    private lateinit var navigationView: ExpandableListView
    var offset = 0f
    var flipped = false
    //DRAWER

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var bottomBar: SmoothBottomBar

    private lateinit var title : TextView
    private lateinit var addBtn : LinearLayout
    private var doubleBackToExitPressedOnce = false


    private var categoryList = ArrayList<Category>();
    private var brandList = ArrayList<Brands>();
    private var treatmentList = ArrayList<Treatments>();
    private var treatmentProductList = ArrayList<TreatmentProducts>();
    private var productList = ArrayList<Product>();


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        drawerIndicator = findViewById(R.id.drawer_indicator)
        drawer = findViewById(R.id.drawer_layout)
        navigationView = findViewById(R.id.nav_view);
        bottomBar = findViewById(R.id.bottomBar);

        title = findViewById(R.id.dashboard_titleTV)

        addBtn = findViewById(R.id.dashboard_addBtn)

        dbHelper = DatabaseHelper(this)

        categoryList = dbHelper.categories
        brandList = dbHelper.brands
        treatmentList = dbHelper.treatments
        treatmentProductList = dbHelper.treatmentProducts
        productList = dbHelper.products


        if(categoryList.isNotEmpty()) {
            getAllCategoriesApi(Utility.getSharedPreference(this, Constants.categorySyncTime))
        } else {
            getAllCategoriesApi("")
        }

        if(brandList.isNotEmpty()) {
            getAllBrandsApi(Utility.getSharedPreference(this, Constants.brandSyncTime))
        } else {
            getAllBrandsApi("")
        }

        if(treatmentList.isNotEmpty()) {
            getAllTreatmentsApi(Utility.getSharedPreference(this, Constants.treatmentsSyncTime))
        } else {
            getAllTreatmentsApi("")
        }

        if(treatmentProductList.isNotEmpty()) {
            getAllTreatmentProductsApi(Utility.getSharedPreference(this, Constants.treatmentProductsSyncTime))
        } else {
            getAllTreatmentProductsApi("")
        }

        if(productList.isNotEmpty()) {
            getProductsApi(Utility.getSharedPreference(this, Constants.productSyncTime))
        } else {
            getProductsApi("")
        }



        Log.e("categories", categoryList.toString())
        Log.e("brands", brandList.toString())


        setUpDrawer()
        loadFragment(DashboardFragment())



        bottomBar.onItemSelected = {

            when (it) {

                0 -> {
                    title.text = getText(R.string.dashboard)
                    loadFragment(DashboardFragment())
                    addBtn.visibility = View.GONE
                }

                1 -> {
                    title.text = getText(R.string.stock)
                    loadFragment(ProductListFragment())
                    addBtn.visibility = View.GONE
                }

                2 -> {

                    if(BuildConfig.FLAVOR == "rushabhsales") {
                        title.text = getText(R.string.treatments)
                        loadFragment(PatientsFragment())
                        addBtn.visibility = View.VISIBLE
                    } else {
                        title.text = getText(R.string.customer)
                        loadFragment(CustomerListFragment())
                    }
                }

                3 -> {
//                    title.text = getText(R.string.sale)
//                    loadFragment(PosSaleFragment())
                    startActivity(Intent(this, PosActivity::class.java))
                    addBtn.visibility = View.GONE
                }
            }
        }

        fetchNotifications()

        //Setup runtime permissions
        setupPermission()

        addBtn.setOnClickListener { startActivity(Intent(this, TreatmentAddPatients::class.java)) }
    }



    private fun setupPermission() {

        val permissionsToRequest = Constants.permissionsRequired.filter {
            ContextCompat.checkSelfPermission(this@Dashboard, it) != PackageManager.PERMISSION_GRANTED
        }

        if (permissionsToRequest.isNotEmpty()) {
            ActivityCompat.requestPermissions(
                this@Dashboard,
                permissionsToRequest.toTypedArray(),
                PERMISSION_CALLBACK_CONSTANT
            )
        }

//        for (permissions in Constants.permissionsRequired) {
//
//            Log.e("MEHUL", permissions)
//
//            val permission = ContextCompat.checkSelfPermission(this, permissions)
//
//            if (permission != PackageManager.PERMISSION_GRANTED) {
//
//                if (ActivityCompat.shouldShowRequestPermissionRationale(this, permissions)) {
//                    val builder = Utility.showAlert(this, "Permission required", "Storage permission is required.")
//                    builder.setPositiveButton("OK") { _, _ ->
//                        makeRequest()
//                    }
//                    val dialog = builder.create()
//                    dialog.show()
//                } else {
//                    makeRequest()
//                }
//
//            } else {
//                Utility.setSharedPreferenceBool(this, Constants.permissionStatus, true)
//
//            }
//        }
    }

    private fun makeRequest() {
        ActivityCompat.requestPermissions(
            this,
            Constants.permissionsRequired,
            PERMISSION_CALLBACK_CONSTANT
        )
    }


    @SuppressLint("MissingSuperCall")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        when (requestCode) {
            PERMISSION_CALLBACK_CONSTANT -> {
                if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                    Utility.setSharedPreferenceBool(this, Constants.permissionStatus, true)
                } else {
                    Log.e("PERMISSION STATUS", "Denied")
                }
            }
        }
    }





    private fun loadFragment(fragment: Fragment) {
        getSupportFragmentManager().beginTransaction()
            .replace(R.id.studentDashboard_frame, fragment)
            .commit()
    }

    @SuppressLint("WrongConstant", "RestrictedApi")
    private fun setUpDrawer() {

        val listMenuHeaders = ArrayList<String>()
        val listMenuHeaderIcons = ArrayList<Drawable>()
        val listSubMenus = HashMap<String, List<String>> ()

        // Inflate the menu programmatically
        val menu: Menu = MenuBuilder(this)
        val inflater = MenuInflater(this)
        inflater.inflate(R.menu.base_activity_drawer, menu)

        // Loop through each item in the menu

        // Loop through each item in the menu
        for (i in 0 until menu.size()) {
            val item = menu.getItem(i)

            // Add the title of the main menu item to the headers list
            listMenuHeaders.add(item.title.toString())
            listMenuHeaderIcons.add(item.icon!!)

            // Check if this item has a submenu
            if (item.hasSubMenu()) {
                val subMenu = item.subMenu
                val subMenuItems: MutableList<String> = ArrayList()
                for (j in 0 until subMenu!!.size()) {
                    val subMenuItem = subMenu!!.getItem(j)
                    subMenuItems.add(subMenuItem.title.toString())
                }

                // Add submenu items to the HashMap
                listSubMenus[item.title.toString()] = subMenuItems
            } else {
                // If no submenu, add an empty list
                listSubMenus[item.title.toString()] = ArrayList<String>()
            }
        }

        val expandableListAdapter = CustomExpandableListAdapter(this, listMenuHeaders, listSubMenus, listMenuHeaderIcons)
        navigationView.setAdapter(expandableListAdapter)

        navigationView.setOnChildClickListener { _, _, groupPosition, childPosition, _ ->
            val group = expandableListAdapter.getGroup(groupPosition)
            if(group == resources.getString(R.string.report)) {
                when (childPosition) {
                    0 -> {
                        startActivity(Intent(this, SaleReport::class.java))
                        drawer.closeDrawer(Gravity.START)
                    }
                    1 -> {
                        startActivity(Intent(this, YearlyReportActivity::class.java))
                        drawer.closeDrawer(Gravity.START)
                    }
                    2 -> {
                        startActivity(Intent(this, EmployeeReportActivity::class.java))
                        drawer.closeDrawer(Gravity.START)
                    }
                }
            }
            true
        }

        navigationView.setOnGroupClickListener { parent, v, groupPosition, id ->
            // Check if this group has any children
            if (expandableListAdapter.getChildrenCount(groupPosition) == 0) {
                when (groupPosition) {
                    0 -> {
                        startActivity(Intent(this, Dashboard::class.java))
                        drawer.closeDrawer(Gravity.START)
                    }
                    1 -> {
                        startActivity(Intent(this, AddStockActivity::class.java))
                        drawer.closeDrawer(Gravity.START)
                    }
//                    2 -> {
//                        startActivity(Intent(this, ViewNotifications::class.java))
//                        drawer.closeDrawer(Gravity.START)
//                    }
                    2 -> {
                        startActivity(Intent(this, PrinterSettingsActivity::class.java))
                        drawer.closeDrawer(Gravity.START)
                    }
//                    R.id.nav_report -> {
//                        startActivity(Intent(this, SaleReport::class.java))
//                        drawer.closeDrawer(Gravity.START)
//                    }
                    3 -> {
                        startActivity(Intent(this, QuickSaleActivity::class.java))
                        drawer.closeDrawer(Gravity.START)
                    }
                    4 -> {
                        startActivity(Intent(this, SendMessageActivity::class.java))
                        drawer.closeDrawer(Gravity.START)
                    }
//                    5 -> {
//                        startActivity(Intent(this, TreatmentListActivity::class.java))
//                        drawer.closeDrawer(Gravity.START)
//                    }
                    6 -> {
                        startActivity(Intent(this, MastersActivity::class.java))
                        drawer.closeDrawer(Gravity.START)
                    }
                    7 -> {
                        val builder =
                            AlertDialog.Builder(this)
                        builder.setCancelable(false)
                        builder.setMessage(R.string.logoutMsg)
                        builder.setTitle("")
                        builder.setPositiveButton(
                            R.string.yes,
                            DialogInterface.OnClickListener { dialog, which -> logoutApi() })
                        builder.setNegativeButton(
                            R.string.no,
                            DialogInterface.OnClickListener { dialog, which -> dialog.dismiss() })
                        val alert = builder.create()
                        alert.show()
                    }
                }
                return@setOnGroupClickListener true // Returning true prevents the default behavior
            }
            false // Returning false allows the ExpandableListView to handle the expand/collapse
        }


        //todo manage in expandable listview
//        //HEADER
//        val headerLayout: View = navigationView.getHeaderView(0)
//        classTV = headerLayout.findViewById<TextView>(R.id.drawer_userClass)
//        nameTV = headerLayout.findViewById<TextView>(R.id.drawer_userName)
//        profileImageIV = headerLayout.findViewById<ImageView>(R.id.drawer_logo)
//        drawerHead = headerLayout.findViewById<RelativeLayout>(R.id.drawer_head)
//        switchChildBtn = headerLayout.findViewById<LinearLayout>(R.id.drawer_switchChildBtn)
//        childDetailsTV = headerLayout.findViewById<TextView>(R.id.drawer_studentDetailsTV)
//        //HEADER

        val resources = resources
        drawerArrowDrawable =
            DrawerArrowDrawable(resources)
        drawerArrowDrawable.setStrokeColor(resources.getColor(R.color.drawerColour))
        drawerIndicator.setImageDrawable(drawerArrowDrawable)
        drawer.setDrawerListener(object : DrawerLayout.SimpleDrawerListener() {
            override fun onDrawerSlide(
                drawerView: View,
                slideOffset: Float
            ) {
                offset = slideOffset
                // Sometimes slideOffset ends up so close to but not quite 1 or 0.
                if (slideOffset >= .995) {
                    flipped = true
                    drawerArrowDrawable.setFlip(flipped)
                } else if (slideOffset <= .005) {
                    flipped = false
                    drawerArrowDrawable.setFlip(flipped)
                }
                drawerArrowDrawable.setParameter(offset)
            }
        })
        drawerIndicator.setOnClickListener(View.OnClickListener {
            if (drawer.isDrawerVisible(Gravity.START)) {
                drawer.closeDrawer(Gravity.START)
            } else {
                drawer.openDrawer(Gravity.START)
//              drawer.closeDrawer(drawerRight);
            }
        })

        //get menu here and remove settings option if user id is of prithvi.
        //todo manage in case of expandable listview
//        val navMenu : Menu = navigationView.menu
//
//        navMenu.findItem(R.id.nav_settings).isVisible =
//            Utility.getSharedPreference(this, Constants.userId) == "2"


    }

    private fun logoutApi () {

        //TODO impliment logout api here.
        Utility.setSharedPreferenceBool(this, Constants.isUserLoggedIn, false);
        startActivity(Intent(this, LoginActivity::class.java))
        finish()

    }

    override fun onResume() {
        super.onResume()
        if(Utility.getSharedPreferenceBool(this, Constants.showLockScreen, true)) {
            //startActivity(Intent(this, LockScreen::class.java))
        }
    }

//    override fun onPause() {
//        super.onPause()
//        Utility.setSharedPreferenceBool(this, Constants.showLockScreen, true)
//    }

    override fun onStop() {
        super.onStop()
        Utility.setSharedPreferenceBool(this, Constants.showLockScreen, true)
    }

    override fun onBackPressed() {
        if (doubleBackToExitPressedOnce) {
            super.onBackPressed()
            return
        }

        this.doubleBackToExitPressedOnce = true
        Toast.makeText(this, resources.getString(R.string.doubleBackToExit), Toast.LENGTH_SHORT).show()

        Handler(Looper.getMainLooper()).postDelayed(Runnable {
            doubleBackToExitPressedOnce = false
        }, 2000)
    }


    //SETUP LOCAL DATA BASE
    private fun getAllBrandsApi(time: String) {

        brandList.clear()

        val url: String = Constants.getAllBrandsUrl
        Log.e("URL", url)
        val stringRequest: StringRequest =
            object : StringRequest(
                Method.POST,
                url,
                Response.Listener { result ->
                    Log.e("Result ", "$result..")
                    if (result != null) {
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
                                Utility.setSharedPreference(this, brandSyncTime, Utility.getDate(Constants.dateTimeFormat))
                            }

                        } catch (e: JSONException) {
                            e.printStackTrace()
                        }
                    } else {
                        Toast.makeText(this, R.string.noInternetMsg, Toast.LENGTH_LONG).show()
                    }
                },
                Response.ErrorListener { volleyError ->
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

        val url: String = Constants.getCategoriesListUrl
        Log.e("URL", url)
        val stringRequest: StringRequest =
            object : StringRequest(
                Method.POST,
                url,
                Response.Listener { result ->
                    Log.e("Result ", "$result..")
                    if (result != null) {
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
                                Utility.setSharedPreference(this, categorySyncTime, Utility.getDate(Constants.dateTimeFormat))
                            }

                        } catch (e: JSONException) {
                            e.printStackTrace()
                        }
                    } else {
                        Toast.makeText(this, R.string.noInternetMsg, Toast.LENGTH_LONG).show()
                    }
                },
                Response.ErrorListener { volleyError ->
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
    private fun getAllTreatmentsApi(time: String) {

        val url: String = Constants.getAllTreatmentsUrl
        Log.e("URL", url)
        val stringRequest: StringRequest =
            object : StringRequest(
                Method.POST,
                url,
                Response.Listener { result ->
                    Log.e("Result ", "$result..")
                    if (result != null) {
                        try {
                            val json = JSONObject(result)
                            if (json.getString("success") == "1") {
                                val itemJson = json.getJSONArray("treatments")
                                for (i in 0 until itemJson.length()) {
                                    val item = itemJson.getJSONObject(i);
                                    dbHelper.saveTreatments(
                                        Treatments(
                                            item.getString("treatment_id"),
                                            item.getString("treatment_name"),
                                            item.getString("treatment_status")
                                        )
                                    )
                                }
                                Utility.setSharedPreference(this, treatmentsSyncTime, Utility.getDate(Constants.dateTimeFormat))
                            }

                        } catch (e: JSONException) {
                            e.printStackTrace()
                        }
                    } else {
                        Toast.makeText(this, R.string.noInternetMsg, Toast.LENGTH_LONG).show()
                    }
                },
                Response.ErrorListener { volleyError ->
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
    private fun getAllTreatmentProductsApi(time: String) {

        val url: String = Constants.getAllTreatmentProductsUrl
        Log.e("URL", url)
        val stringRequest: StringRequest =
            object : StringRequest(
                Method.POST,
                url,
                Response.Listener { result ->
                    Log.e("Treatment Product Result ", "$result..")
                    if (result != null) {
                        try {
                            val json = JSONObject(result)
                            if (json.getString("success") == "1") {
                                val itemJson = json.getJSONArray("treatmentProducts")
                                for (i in 0 until itemJson.length()) {
                                    val item = itemJson.getJSONObject(i);
                                    dbHelper.saveTreatmentProducts(
                                        TreatmentProducts(
                                            item.getString("product_id"),
                                            item.getString("product_name"),
                                            item.getString("product_status")
                                        )
                                    )
                                }

                                Utility.setSharedPreference(this, treatmentProductsSyncTime, Utility.getDate(Constants.dateTimeFormat))
                            }

                        } catch (e: JSONException) {
                            e.printStackTrace()
                        }
                    } else {
                        Toast.makeText(this, R.string.noInternetMsg, Toast.LENGTH_LONG).show()
                    }
                },
                Response.ErrorListener { volleyError ->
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

    private fun getProductsApi(time: String) {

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

                                val productJson = json.getJSONArray("products")
                                for (i in 0 until productJson.length()) {
                                    val item = productJson.getJSONObject(i);

                                    val variantsArray = item.getJSONArray("variants")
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

                                    dbHelper.saveProducts(
                                        Product(
                                            item.getString("productId"),
                                            item.getString("productName"),
                                            item.getString("productCode"),
                                            item.getString("productImage"),
                                            item.getString("productStatus"),
                                            variantsList
                                        )
                                    )
                                }

                                Utility.setSharedPreference(this, productSyncTime, Utility.getDate(Constants.dateTimeFormat))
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
                    param["type"] = "all"
                    param["last_sync_on"] = time
                    Log.e("Products param", param.toString())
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

    private fun fetchNotifications() {


        val notifications = dbHelper.getAllNotifications()

        val notificationJson = JSONArray()

        for (notification in notifications) {
            val json = JSONObject()
            json.put("title", notification.title)
            json.put("source", notification.source)
            json.put("msg", notification.msg)
            json.put("time", notification.time)
            notificationJson.put(json)
        }

        val uploadParams = HashMap<String, String>()
        uploadParams["userId"] = Utility.getSharedPreference(this, Constants.userId)
        uploadParams["notificationsArray"] = notificationJson.toString() //URLEncoder.encode(notificationJson.toString())
        uploadNotifications(uploadParams)

    }
    private fun uploadNotifications(uploadParams: HashMap<String, String>) {

        val url: String = Constants.uploadNotificationsUrl
        Log.e("URL", url)
        val stringRequest: StringRequest =
            object : StringRequest(
                Method.POST,
                url,
                Response.Listener { result ->
                    Log.e("Result ", "$result..")
                    if (result != null) {
                        try {
                            val json = JSONObject(result)
                            if (json.getString("success") == "1") {
                                dbHelper.clearNotifications();
                            }
                        } catch (e: JSONException) {
                            e.printStackTrace()
                        }
                    } else {
                        Toast.makeText(this, R.string.noInternetMsg, Toast.LENGTH_LONG).show()
                    }
                },
                Response.ErrorListener { volleyError ->
                    Toast.makeText(this, R.string.slowInternetMsg, Toast.LENGTH_LONG).show()
                    Log.e("Volley Error", volleyError.toString())
                }) {

                override fun getParams(): Map<String, String?>? {
                    return uploadParams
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


}

