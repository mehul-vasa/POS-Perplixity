package com.pelisoft.utils


import android.app.Activity
import android.app.Dialog
import android.app.ProgressDialog
import android.content.Context
import android.content.DialogInterface
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout

import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Response
import com.android.volley.RetryPolicy
import com.android.volley.VolleyError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.pelisoft.R
import com.pelisoft.adapters.CustomerListAdapter
import com.pelisoft.models.Customers
import org.json.JSONException
import org.json.JSONObject


class CustomerBottomSheet(
    private val context: Context,
    private val listener : CustomerListAdapter.RecyclerTouchListener
)  {

    private val customerList = ArrayList<Customers>()
    private lateinit var adapter: CustomerListAdapter
    private lateinit var bottomSheetDialog : BottomSheetDialog
    private lateinit var addCustomerDialog : Dialog


    fun show() {
        bottomSheetDialog = BottomSheetDialog(context)
        val view: View = LayoutInflater.from(context).inflate(R.layout.bottom_sheet_customer, null)

        val searchView = view.findViewById<androidx.appcompat.widget.SearchView>(R.id.bottomSheet_customer_searchView)
        val addCustomerBtn = view.findViewById<LinearLayout>(R.id.bottomSheet_customer_addCustomerBtn)

        val customerLV = view.findViewById<RecyclerView>(R.id.bottomSheet_customer_customerLV)

        customerLV.layoutManager = LinearLayoutManager(this.context);
        customerLV.setHasFixedSize(true)
        adapter = CustomerListAdapter(context, customerList, listener);
        customerLV.adapter = adapter

        bottomSheetDialog.setContentView(view)
        bottomSheetDialog.setOnShowListener { dialog: DialogInterface ->
            val d = dialog as BottomSheetDialog
            val bottomSheet =
                d.findViewById<FrameLayout>(com.google.android.material.R.id.design_bottom_sheet)
            val behavior = BottomSheetBehavior.from(
                bottomSheet!!
            )

            bottomSheet!!.layoutParams.height = getHalfScreenHeight()
            bottomSheet!!.requestLayout()

            behavior.state = BottomSheetBehavior.STATE_EXPANDED

            behavior.addBottomSheetCallback(object : BottomSheetBehavior.BottomSheetCallback() {
                override fun onStateChanged(bottomSheet: View, newState: Int) {
                    if (newState == BottomSheetBehavior.STATE_EXPANDED) {
                        bottomSheet.layoutParams.height = ViewGroup.LayoutParams.MATCH_PARENT
                    }
                }

                override fun onSlide(bottomSheet: View, slideOffset: Float) {}
            })

        }
        bottomSheetDialog.show()

        addCustomerBtn.setOnClickListener {

            val builder = AlertDialog.Builder(context)

            val customLayout: View = (context as Activity).layoutInflater.inflate(R.layout.dialog_add_customer, null)
            builder.setView(customLayout)

            val nameET = customLayout.findViewById<EditText>(R.id.dialog_addCustomer_nameET)
            val phoneET = customLayout.findViewById<EditText>(R.id.dialog_addCustomer_phoneET)
            val closeBtn = customLayout.findViewById<ImageView>(R.id.dialog_addCustomer_closeBtn)
            val submitBtn = customLayout.findViewById<Button>(R.id.dialog_addCustomer_submitBtn)

            submitBtn.setOnClickListener {

                val name  = nameET.text.toString()
                val phone = phoneET.text.toString()

                if(name == "") {
                    nameET.error = context.resources.getString(R.string.required)
                } else if (phone == "") {
                    phoneET.error = context.resources.getString(R.string.required)
                } else {
                    val param = HashMap<String, String>()
                    param["name"]  = name
                    param["phone"] = phone
                    addCustomerApi(param)
                }

            }

            addCustomerDialog = builder.create()
            closeBtn.setOnClickListener { addCustomerDialog.dismiss() }
            addCustomerDialog.show()
        }

        getCustomersApi()

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
//                if (customerList.contains(query)) {
//                    listAdapter.filter.filter(query)
//                } else {
//                    Toast.makeText(this@MainActivity, "No Language found..", Toast.LENGTH_LONG)
//                        .show()
//                }
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                adapter.filter.filter(newText)
                return false
            }
        })

    }

    fun dismiss() {
        bottomSheetDialog.dismiss()
    }

    private fun getHalfScreenHeight(): Int {
        return (context.resources.displayMetrics.heightPixels * 0.5).toInt()
    }

    private fun getCustomersApi() {

        val pd = ProgressDialog(context)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()

        val url: String = Constants.getCustomersUrl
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

                                val recordsJson = json.getJSONArray("records")

                                for (i in 0 until recordsJson.length()) {
                                    val itemJson = recordsJson.getJSONObject(i);
                                    val customer = Customers(
                                        itemJson.getString("customer_id"),
                                        itemJson.getString("customer_name"),
                                        itemJson.getString("customer_contact")
                                    )
                                    customerList.add(customer)
                                }
                                adapter.notifyDataSetChanged()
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
                    val params = HashMap<String, String>()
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

    private fun addCustomerApi(param: HashMap<String, String>) {

        val pd = ProgressDialog(context)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()

        val url: String = Constants.addCustomerUrl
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

                                val id = json.getString("customerId")

                                val customer = Customers(id,
                                                        param["name"] as String,
                                                        param["phone"] as String
                                    )

                                customerList.add(customer)
                                adapter.notifyDataSetChanged()
                                addCustomerDialog.dismiss()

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
                    return param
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


}