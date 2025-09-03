package com.pelisoft

import android.app.DatePickerDialog
import android.app.ProgressDialog
import android.content.DialogInterface
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.widget.AppCompatSpinner
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Response
import com.android.volley.RetryPolicy
import com.android.volley.VolleyError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.pelisoft.adapters.CustomerAutoCompleteAdapter
import com.pelisoft.adapters.OrdersAdapter
import com.pelisoft.models.Customers
import com.pelisoft.models.OrdersModel
import com.pelisoft.utils.Constants
import com.pelisoft.utils.Utility
import org.json.JSONException
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.ArrayList
import kotlin.collections.HashMap

class OrderBookActivity : BaseActivity() {

    private lateinit var autoCompleteTextView : AutoCompleteTextView
    private var customerList = ArrayList<Customers>();

    private lateinit var autocompleteAdapter: CustomerAutoCompleteAdapter

    private var selectedCustomerId : String = "";

    private lateinit var placeOrderBottomDialog : BottomSheetDialog
    private lateinit var addCustomerBottomDialog : BottomSheetDialog

    private lateinit var selectedDeliveryDate : String

    private lateinit var adapter: OrdersAdapter
    private var recordsList = ArrayList<OrdersModel>();


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setView(R.layout.activity_order_book, resources.getString(R.string.orderBook))

        val addBtn = findViewById<FloatingActionButton>(R.id.orderBook_addBtn);

        addBtn.setOnClickListener(View.OnClickListener {
            openPlaceOrderBottomSheet()
        })

        val listView = findViewById<RecyclerView>(R.id.orderBook_list);

        listView.layoutManager = LinearLayoutManager(this);
        listView.setHasFixedSize(true)
        adapter = OrdersAdapter(this, recordsList, "activity");
        listView.adapter = adapter

//        getOrdersFromApi()

    }

    public fun refresh() {
        recordsList.clear()
//        getOrdersFromApi()
    }

//    private fun getOrdersFromApi() {
//
//        val pd = ProgressDialog(this)
//        pd.setMessage("Loading")
//        pd.setCancelable(false)
//        pd.show()
//
//        val url: String = Constants.getOrdersListUrl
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
//                            val json = JSONObject(result)
//                            if (json.getString("success") == "1") {
//
//                                val recordsJson = json.getJSONArray("orders")
//
//                                for (i in 0 until recordsJson.length()) {
//
//                                    val json = recordsJson.getJSONObject(i);
//                                    val customerJson = json.getJSONObject("customer")
//
//                                    val customers = Customers (
//                                        customerJson.getString("customer_id"),
//                                        customerJson.getString("customer_name"),
//                                        customerJson.getString("customer_contact")
//                                    )
//
//                                    val records = OrdersModel (
//                                        json.getString("order_id"),
//                                        json.getString("order_title"),
//                                        json.getString("order_details"),
//                                        json.getString("delivery_date"),
//                                        json.getString("order_date"),
//                                        json.getString("order_status"),
//                                        customers
//                                    )
//                                    recordsList.add(records)
//                                }
//                                adapter.notifyDataSetChanged()
//                            } else {
//                                Toast.makeText(this,json.getString("message"),
//                                    Toast.LENGTH_LONG).show()
//                            }
//                        } catch (e: JSONException) {
//                            e.printStackTrace()
//                        }
//                    } else {
//                        pd.dismiss()
//                        Toast.makeText(this, R.string.noInternetMsg, Toast.LENGTH_LONG).show()
//                    }
//                },
//                Response.ErrorListener { volleyError ->
//                    pd.dismiss()
//                    Toast.makeText(this, R.string.slowInternetMsg, Toast.LENGTH_LONG).show()
//                    Log.e("Volley Error", volleyError.toString())
//                }) {
//
//                override fun getParams(): Map<String, String?>? {
//                    val params = java.util.HashMap<String, String>()
//                    return params
//                }
//
//            }
//
//        //Creating a Request Queue
//        val requestQueue = Volley.newRequestQueue(this)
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
//
//    }

    private fun openPlaceOrderBottomSheet() {

        getCustomersApi()

        val view: View = layoutInflater.inflate(R.layout.bottomsheet_placeorder, null)
        view.minimumHeight = 500
        val crossBtn =view.findViewById<ImageView>(R.id.bottomSheet_crossBtn)
        val submitBtn = view.findViewById<TextView>(R.id.bottomSheet_submitBtn)
        placeOrderBottomDialog = BottomSheetDialog(this)

        val addCustomerBtn = view.findViewById<ImageView>(R.id.orderBook_addCustomerBtn);
        autoCompleteTextView = view.findViewById<AutoCompleteTextView>(R.id.orderBook_customerNameET)

        val orderTitleET = view.findViewById<EditText>(R.id.orderBook_titleET)
        val orderDescET = view.findViewById<EditText>(R.id.orderBook_descET)
        val deliveryDateET = view.findViewById<TextView>(R.id.orderBook_deliveryDateET)
        val orderStatusSpinner = view.findViewById<AppCompatSpinner>(R.id.orderBook_orderStatusSP)
        val deliveryWeightET = view.findViewById<EditText>(R.id.orderBook_orderWeightET)

        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item,
            resources.getStringArray(R.array.orderStatus))
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        orderStatusSpinner.setAdapter(spinnerAdapter)

        var status = resources.getStringArray(R.array.orderStatus)[0];

        orderStatusSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
            override fun onNothingSelected(parent: AdapterView<*>?) {

            }

            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                status = resources.getStringArray(R.array.orderStatus)[position]
                if(position == 2) {
                    deliveryWeightET.visibility = View.VISIBLE
                } else {
                    deliveryWeightET.visibility = View.GONE
                }
            }

        }

        deliveryDateET.setOnClickListener(View.OnClickListener {
            openDatePickerDialog(deliveryDateET)
        })

        submitBtn.setOnClickListener(View.OnClickListener {

            val title = orderTitleET.text.toString()
            val desc = orderDescET.text.toString()
             // orderStatusET.text.toString()

            if(title.isEmpty()) {
                orderTitleET.setError(getString(R.string.required))
            } else if (desc.isEmpty()) {
                orderDescET.setError(getString(R.string.required))
            } else {

                val params = HashMap<String, String>()
                params.put("customerId", selectedCustomerId)
                params.put("orderTitle", title)
                params.put("orderDetails", desc)
                params.put("deliveryDate", selectedDeliveryDate)
                params.put("orderStatus", status)
//                placeOrderApi(params);
                Log.e("params", params.toString())

            }

        })

        addCustomerBtn.setOnClickListener(View.OnClickListener {

            openAddCustomerBottomSheet()
        })

        autoCompleteTextView.setOnItemClickListener { adapterView, view, i, l ->
            val customer = adapterView.getItemAtPosition(i) as Customers
            autoCompleteTextView.setText(customer.customerName + " (" + customer.customerContact + ")" )
            selectedCustomerId = customer.customerId
        }

        autocompleteAdapter = CustomerAutoCompleteAdapter(this,  R.layout.adapter_auto_complete, customerList)
        autoCompleteTextView.threshold = 1
        autoCompleteTextView.setAdapter(autocompleteAdapter)

        placeOrderBottomDialog.setContentView(view)
        placeOrderBottomDialog.show()
        crossBtn.setOnClickListener { placeOrderBottomDialog.dismiss() }

    }

    private fun openDatePickerDialog (textView: TextView) {

        val mcurrentDate = Calendar.getInstance()
        val mDay = mcurrentDate[Calendar.DAY_OF_MONTH]
        val mMonth = mcurrentDate[Calendar.MONTH]
        val mYear = mcurrentDate[Calendar.YEAR]

        var readableDate = ""

        val datePickerDialog =
            DatePickerDialog(this,
                DatePickerDialog.OnDateSetListener { datepicker, selectedyear, selectedmonth, selectedday -> //month = month + 1;
                    val newDate = Calendar.getInstance()
                    newDate[selectedyear, selectedmonth] = selectedday
                    val sdf = SimpleDateFormat("yyyy-MM-dd")
                    selectedDeliveryDate = sdf.format(newDate.time)

                    val readableDF = SimpleDateFormat("dd-MM-yy")
                    readableDate = readableDF.format(newDate.time)
                    textView.setText(readableDate)

                }, mYear, mMonth, mDay
            )
        datePickerDialog.show()

    }

    private fun openAddCustomerBottomSheet() {

        val view: View = layoutInflater.inflate(R.layout.bottomsheet_add_customer, null)
        view.minimumHeight = 500
        val crossBtn =view.findViewById<ImageView>(R.id.bottomSheet_addCustomer_crossBtn)
        val submitBtn = view.findViewById<TextView>(R.id.bottomSheet_addCustomer_submitBtn)
        addCustomerBottomDialog = BottomSheetDialog(this)

        val nameET = view.findViewById<TextView>(R.id.bottomsheet_addCustomer_nameET)
        val contactET = view.findViewById<TextView>(R.id.bottomsheet_addCustomer_contactET)
        val addressET = view.findViewById<TextView>(R.id.bottomsheet_addCustomer_addressET)
        val panET = view.findViewById<TextView>(R.id.bottomsheet_addCustomer_panET)


        submitBtn.setOnClickListener() {
            val customerName = nameET.text.toString()
            val customerContact = contactET.text.toString()
            val customerAddress = addressET.text.toString()
            val customerPan = panET.text.toString()

            if(customerName.isEmpty()) {
                nameET.error = getString(R.string.required)
            } else if (customerContact.isEmpty()) {
                contactET.error = getString(R.string.required)
            } else if (customerContact.length != 10) {
                contactET.error = getString(R.string.invalidInput)
            } else {
                val params = HashMap<String, String>()
                params.put("name", customerName)
                params.put("contact", customerContact)
                params.put("address", customerAddress)
                params.put("pan", customerPan)
                addCustomerApi(params);
            }

        }

        addCustomerBottomDialog.setContentView(view)
        addCustomerBottomDialog.show()
        crossBtn.setOnClickListener { addCustomerBottomDialog.dismiss() }

    }

    private fun getCustomersApi() {

        customerList.clear()

        val pd = ProgressDialog(this)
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
                            Log.e("result", result)
                            val json = JSONObject(result)
                            if (json.getString("success") == "1") {

                                val customersJson = json.getJSONArray("records")

                                for (i in 0 until customersJson.length()) {

                                    val json = customersJson.getJSONObject(i);

                                    var records = Customers (
                                        json.getString("customer_id"),
                                        json.getString("customer_name"),
                                        json.getString("customer_contact")
                                    )
                                    customerList.add(records)
                                }
                                autocompleteAdapter.notifyDataSetChanged()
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
                    return HashMap<String, String>()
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

    private fun addCustomerApi(params: HashMap<String, String>) {

        val pd = ProgressDialog(this)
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

                                selectedCustomerId = json.getString("customerId")
                                autoCompleteTextView.setText(params.get("name") + " (" + params.get("contact") + ")" )
                                addCustomerBottomDialog.dismiss()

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

//    private fun placeOrderApi(params: HashMap<String, String>) {
//
//        val pd = ProgressDialog(this)
//        pd.setMessage("Loading")
//        pd.setCancelable(false)
//        pd.show()
//
//        val url: String = Constants.placeOrderUrl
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
//                                val builder = Utility.showAlert(this, getString(R.string.success), json.getString("message"))
//                                builder.setPositiveButton(
//                                    R.string.ok,
//                                    DialogInterface.OnClickListener { dialog, which ->
//                                        dialog.dismiss()
//                                        placeOrderBottomDialog.dismiss()
//                                        adapter.notifyDataSetChanged()
//                                    })
//
//                                val alert = builder.create()
//                                alert.show()
//
//                            } else {
//                                Toast.makeText(this,json.getString("message"),
//                                    Toast.LENGTH_LONG).show()
//                            }
//                        } catch (e: JSONException) {
//                            e.printStackTrace()
//                        }
//                    } else {
//                        pd.dismiss()
//                        Toast.makeText(this, R.string.noInternetMsg, Toast.LENGTH_LONG).show()
//                    }
//                },
//                Response.ErrorListener { volleyError ->
//                    pd.dismiss()
//                    Toast.makeText(this, R.string.slowInternetMsg, Toast.LENGTH_LONG).show()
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
//        val requestQueue = Volley.newRequestQueue(this)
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