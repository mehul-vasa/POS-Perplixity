package com.pelisoft

import android.app.ProgressDialog
import android.content.DialogInterface
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Response
import com.android.volley.RetryPolicy
import com.android.volley.VolleyError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.pelisoft.adapters.MasterAdapter
import com.pelisoft.models.Brands
import com.pelisoft.models.Category
import com.pelisoft.models.Master
import com.pelisoft.models.TreatmentProducts
import com.pelisoft.models.Treatments
import com.pelisoft.utils.Constants
import com.pelisoft.utils.DatabaseHelper
import com.pelisoft.utils.Utility
import org.json.JSONException
import org.json.JSONObject
import java.util.HashMap

class MasterDetailActivity : BaseActivity() {

    private var masterList = ArrayList<Master>();

    private lateinit var adapter: MasterAdapter
    private lateinit var bottomSheet : BottomSheetDialog

    private lateinit var mDbHelper : DatabaseHelper
    private lateinit var recyclerView : RecyclerView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val source = intent.getStringExtra("source")
        setView(R.layout.activity_master_detail, source!!.toUpperCase())

        recyclerView = findViewById(R.id.masterDetail_listview)

        mDbHelper = DatabaseHelper(this)

        loadList(source, mDbHelper)



        addBtn.visibility = View.VISIBLE

        addBtn.setOnClickListener{
            openAddMasterBottomSheet(source)
        }

    }

    private fun loadList(source: String, mDbHelper: DatabaseHelper) {

        masterList.clear()

        when (source) {
            "category" -> {
                for (item in mDbHelper.categories) {
                    masterList.add(Master(item.id, item.name))
                }
            }
            "brand" -> {
                for (item in mDbHelper.brands) {
                    masterList.add(Master(item.id, item.name))
                }
            }
            "treatments" -> {
                for (item in mDbHelper.treatments) {
                    masterList.add(Master(item.id, item.name))
                }
            }
            "treatmentProducts" -> {
                for (item in mDbHelper.treatmentProducts) {
                    masterList.add(Master(item.id, item.name))
                }
            }
        }

        recyclerView.layoutManager = LinearLayoutManager(this);
        recyclerView.setHasFixedSize(true)
        adapter = MasterAdapter(this, masterList, source, clickListener);
        recyclerView.adapter = adapter

    }


    private val clickListener = object : MasterAdapter.RecyclerTouchListener {

        override fun deleteMaster(source: String, id: String) {
            val builder = Utility.showAlert(this@MasterDetailActivity,
                        resources.getString(R.string.confirmation),
                        "Are you sure you want to delete this product?")

            builder.setPositiveButton(resources.getString(R.string.yes), DialogInterface.OnClickListener { dialog, which ->
                val params = HashMap<String, String>()
                params["id"] = id
                params["source"] = source
                deleteMasterApi(params)
            })

            builder.setNegativeButton(resources.getString(R.string.no), DialogInterface.OnClickListener { dialog, which ->
                dialog.dismiss()
            })

            val alertDialog = builder.create()
            alertDialog.show()

        }

        override fun editMaster(source: String, item: Master) {
            openEditMasterBottomSheet(source, item)
        }
    }

    private fun openEditMasterBottomSheet(source:String, item: Master) {

        val view: View = layoutInflater.inflate(R.layout.bottomsheet_add_master, null)
        view.minimumHeight = 500
        val crossBtn =view.findViewById<ImageView>(R.id.bottomSheet_addMaster_crossBtn)
        val submitBtn = view.findViewById<TextView>(R.id.bottomSheet_addMaster_submitBtn)
        val headerTV = view.findViewById<TextView>(R.id.bottomSheet_addMaster_headerTV)
        bottomSheet = BottomSheetDialog(this)

        headerTV.text = resources.getString(R.string.editMaster)

        val nameET = view.findViewById<EditText>(R.id.bottomSheet_addMaster_nameET)
        val hintTV = view.findViewById<TextView>(R.id.bottomSheet_addMaster_nameHintTV)

        nameET.setText(item.name)
        hintTV.text = resources.getString(R.string.enterNewName)


        submitBtn.setOnClickListener() {

            val masterName = nameET.text.toString()

            if(masterName.isEmpty()) {
                nameET.error = getString(R.string.required)
            } else {
                val params = HashMap<String, String>()
                params["name"] = masterName
                params["created_on"] = Utility.getDate(Constants.dateTimeFormat)
                when (source) {
                    "brand" -> {
                        addBrandApi(params);
                    }
                    "category" -> {
                        addCategoryApi(params);
                    }
                    "treatments" -> {
                        addTreatmentApi(params);
                    }
                    "treatmentProducts" -> {
                        addTreatmentProductApi(params);
                    }
                }

            }

        }

        bottomSheet.setContentView(view)
        bottomSheet.show()
        crossBtn.setOnClickListener { bottomSheet.dismiss() }

    }

    private fun openAddMasterBottomSheet(source:String) {

        val view: View = layoutInflater.inflate(R.layout.bottomsheet_add_master, null)
        view.minimumHeight = 500
        val crossBtn =view.findViewById<ImageView>(R.id.bottomSheet_addMaster_crossBtn)
        val submitBtn = view.findViewById<TextView>(R.id.bottomSheet_addMaster_submitBtn)
        val headerTV = view.findViewById<TextView>(R.id.bottomSheet_addMaster_headerTV)
        bottomSheet = BottomSheetDialog(this)

        val nameET = view.findViewById<EditText>(R.id.bottomSheet_addMaster_nameET)
        val hintTV = view.findViewById<TextView>(R.id.bottomSheet_addMaster_nameHintTV)

        when (source) {
            "brand" -> {
                headerTV.text = resources.getString(R.string.addBrand)
                hintTV.text = resources.getString(R.string.enterBrandName)
            }
            "category" -> {
                headerTV.text = resources.getString(R.string.addCategory)
                hintTV.text = resources.getString(R.string.enterCategoryName)
            }
            "treatments" -> {
                headerTV.text = resources.getString(R.string.addTreatment)
                hintTV.text = resources.getString(R.string.enterTreatmentName)
            }
            "treatmentProducts" -> {
                headerTV.text = resources.getString(R.string.addTreatmentProduct)
                hintTV.text = resources.getString(R.string.enterProductName)
            }
        }


        submitBtn.setOnClickListener() {

            val masterName = nameET.text.toString()

            if(masterName.isEmpty()) {
                nameET.error = getString(R.string.required)
            } else {
                val params = HashMap<String, String>()
                params["name"] = masterName
                params["created_on"] = Utility.getDate(Constants.dateTimeFormat)
                when (source) {
                    "brand" -> {
                        addBrandApi(params);
                    }
                    "category" -> {
                        addCategoryApi(params);
                    }
                    "treatments" -> {
                        addTreatmentApi(params);
                    }
                    "treatmentProducts" -> {
                        addTreatmentProductApi(params);
                    }
                }

            }

        }

        bottomSheet.setContentView(view)
        bottomSheet.show()
        crossBtn.setOnClickListener { bottomSheet.dismiss() }

    }

    private fun addBrandApi(param: HashMap<String, String>) {

        val pd = ProgressDialog(this)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()

        val url: String = Constants.addBrandsUrl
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
                                Toast.makeText(this,json.getString("message"),
                                    Toast.LENGTH_LONG).show()

                                val brandJson = json.getJSONObject("brand")
                                val brand = Brands(brandJson.getString("id"), brandJson.getString("name"), "active")
                                val master = Master(brandJson.getString("id"), brandJson.getString("name"))

                                dbHelper.saveBrand(brand)
                                masterList.add(master)
                                adapter.notifyDataSetChanged()
                                bottomSheet.dismiss()

                                Utility.setSharedPreference(this, Constants.brandSyncTime, param["created_on"] as String )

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

    private fun addCategoryApi(param: HashMap<String, String>) {

        val pd = ProgressDialog(this)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()

        val url: String = Constants.addCategoryUrl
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
                                Toast.makeText(this,json.getString("message"),
                                    Toast.LENGTH_LONG).show()
                                val categoryJson = json.getJSONObject("category")
                                val category = Category(categoryJson.getString("categoryId"), categoryJson.getString("categoryName"), "active")
                                val master = Master(categoryJson.getString("categoryId"), categoryJson.getString("categoryName"))

                                dbHelper.saveCategories(category)
                                masterList.add(master)
                                adapter.notifyDataSetChanged()
                                bottomSheet.dismiss()

                                Utility.setSharedPreference(this, Constants.categorySyncTime, param["created_on"] as String )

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

    private fun deleteMasterApi(param: HashMap<String, String>) {

        val pd = ProgressDialog(this)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()

        val url: String = Constants.deleteMasterUrl
        Log.e("URL", url)
        val stringRequest: StringRequest =
            object : StringRequest(
                Method.POST,
                url,
                Response.Listener { result ->
                    Log.e("Delete Master Result ", "$result..")
                    if (result != null) {
                        pd.dismiss()
                        try {
                            val json = JSONObject(result)
                            if (json.getString("success") == "1") {

                                mDbHelper.deleteMaster(param["id"], param["source"])
                                loadList(param["source"]!!, mDbHelper)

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

    private fun addTreatmentProductApi(param: HashMap<String, String>) {

        val pd = ProgressDialog(this)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()

        val url: String = Constants.addTreatmentProductUrl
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
                                val itemJson = json.getJSONObject("treatmentProducts")

                                val product = TreatmentProducts(
                                    itemJson.getString("product_id"),
                                    itemJson.getString("product_name"),
                                    itemJson.getString("product_status")
                                )

                                val master = Master(itemJson.getString("product_id"), itemJson.getString("product_name"))

                                dbHelper.saveTreatmentProducts(product)
                                masterList.add(master)
                                adapter.notifyDataSetChanged()
                                bottomSheet.dismiss()

                                Utility.setSharedPreference(this,
                                    Constants.treatmentProductsSyncTime, Utility.getDate(Constants.dateTimeFormat))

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

    private fun addTreatmentApi(param: HashMap<String, String>) {

        val pd = ProgressDialog(this)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()

        val url: String = Constants.addTreatmentsUrl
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
                                Toast.makeText(this,json.getString("message"),
                                    Toast.LENGTH_LONG).show()
                                val categoryJson = json.getJSONObject("treatment")
                                val category = Treatments(categoryJson.getString("treatmentId"), categoryJson.getString("treatmentName"), "active")
                                val master = Master(categoryJson.getString("treatmentId"), categoryJson.getString("treatmentName"))

                                dbHelper.saveTreatments(category)
                                masterList.add(master)
                                adapter.notifyDataSetChanged()
                                bottomSheet.dismiss()

                                Utility.setSharedPreference(this, Constants.treatmentsSyncTime, param["created_on"] as String )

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