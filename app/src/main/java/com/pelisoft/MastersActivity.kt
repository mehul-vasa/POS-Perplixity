package com.pelisoft

import android.app.ProgressDialog
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.cardview.widget.CardView
import com.android.volley.Response
import com.android.volley.RetryPolicy
import com.android.volley.VolleyError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.pelisoft.models.Brands
import com.pelisoft.models.Category
import com.pelisoft.models.Product
import com.pelisoft.models.ProductVariant
import com.pelisoft.models.TreatmentProducts
import com.pelisoft.models.Treatments
import com.pelisoft.utils.Constants
import com.pelisoft.utils.DatabaseHelper
import com.pelisoft.utils.Utility
import org.json.JSONException
import org.json.JSONObject
import java.util.ArrayList
import java.util.HashMap

class MastersActivity : BaseActivity() {

//    private var categoryList = ArrayList<Category>();
//    private var brandList = ArrayList<Brands>();
//    private var treatmentList = ArrayList<Treatments>();
//    private var treatmentProductList = ArrayList<TreatmentProducts>();
//    private var productList = ArrayList<Product>();

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setView(R.layout.activity_masters, resources.getString(R.string.master))

        val categoriesView = findViewById<CardView>(R.id.master_categoryLay)
        val brandsView = findViewById<CardView>(R.id.master_brandsLay)
        val productsView = findViewById<CardView>(R.id.master_productsLay)
        val treatmentView = findViewById<CardView>(R.id.master_treatmentLay)
        val treatmentProductsView = findViewById<CardView>(R.id.master_treatmentProductsLay)

        syncBtn.visibility = View.VISIBLE
        syncBtn.setOnClickListener {
            getDataAndSyncDB()
        }

        categoriesView.setOnClickListener{
            val intent = Intent(this, MasterDetailActivity::class.java)
            intent.putExtra("source", "category")
            startActivity(intent)
        }

        brandsView.setOnClickListener{
            val intent = Intent(this, MasterDetailActivity::class.java)
            intent.putExtra("source", "brand")
            startActivity(intent)
        }

        productsView.setOnClickListener{
            val intent = Intent(this, ProductMasterActivity::class.java)
            startActivity(intent)
        }

        treatmentView.setOnClickListener{
            val intent = Intent(this, MasterDetailActivity::class.java)
            intent.putExtra("source", "treatments")
            startActivity(intent)
        }

        treatmentProductsView.setOnClickListener{
            val intent = Intent(this, MasterDetailActivity::class.java)
            intent.putExtra("source", "treatmentProducts")
            startActivity(intent)
        }

    }

    private fun getDataAndSyncDB() {
        DatabaseHelper(this).clearDatabase()
        getAllCategoriesApi("")
        getAllBrandsApi("")
        getAllTreatmentsApi("")
        getAllTreatmentProductsApi("")
        getProductsApi("")
    }

    private fun getAllBrandsApi(time: String) {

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
                                Utility.setSharedPreference(this,
                                    Constants.brandSyncTime, Utility.getDate(Constants.dateTimeFormat))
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
                                Utility.setSharedPreference(this,
                                    Constants.categorySyncTime, Utility.getDate(Constants.dateTimeFormat))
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
                                Utility.setSharedPreference(this,
                                    Constants.treatmentsSyncTime, Utility.getDate(Constants.dateTimeFormat))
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

                                Utility.setSharedPreference(this,
                                    Constants.treatmentProductsSyncTime, Utility.getDate(Constants.dateTimeFormat))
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

                                Utility.setSharedPreference(this,
                                    Constants.productSyncTime, Utility.getDate(Constants.dateTimeFormat))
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
}