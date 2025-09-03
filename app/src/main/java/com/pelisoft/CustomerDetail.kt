package com.pelisoft

import android.app.ProgressDialog
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Response
import com.android.volley.RetryPolicy
import com.android.volley.VolleyError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.pelisoft.adapters.OrdersAdapter
import com.pelisoft.models.Customers
import com.pelisoft.models.OrdersModel
import com.pelisoft.utils.Constants
import org.json.JSONException
import org.json.JSONObject
import java.util.HashMap

class CustomerDetail : BaseActivity() {

    private lateinit var customerNameTV : TextView
    private lateinit var customerContactTV : TextView
    private lateinit var customerImageIV : ImageView

    private lateinit var orderHolder : CardView
    private lateinit var orderCountTV : TextView
    private lateinit var orderListLV : RecyclerView
    private lateinit var orderViewBtn : TextView
    private var orderList = ArrayList<OrdersModel>();
    private lateinit var orderAdapter: OrdersAdapter

    private lateinit var approvalHolder : CardView
    private lateinit var approvalCountTV : TextView
    private lateinit var approvalListLV : RecyclerView
    private lateinit var approvalViewBtn : TextView

    private lateinit var saleHolder : CardView
    private lateinit var saleCountTV : TextView
    private lateinit var saleListLV : RecyclerView
    private lateinit var saleViewBtn : TextView

    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setView(R.layout.activity_customer_detail, resources.getString(R.string.customer));

        initViews();
        getCustomerDetailFromApi()
        loadAdapters()

    }

    private fun loadAdapters() {

        orderListLV.layoutManager = LinearLayoutManager(this);
        orderListLV.setHasFixedSize(true)
        orderAdapter = OrdersAdapter(this, orderList, "dashboard");
        orderListLV.adapter = orderAdapter

    }


    private fun getCustomerDetailFromApi() {

        val pd = ProgressDialog(this)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()

        val url: String = Constants.getTodaySaleReportUrl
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

                                val customerDetailJson = json.getJSONObject("customerDetails")
                                customerNameTV.text = customerDetailJson.getString("customer_name")
                                customerContactTV.text = customerDetailJson.getString("customer_contact")


                                val orderJson = json.getJSONArray("customerOrders")
                                if(orderJson.length() > 0) {
                                    orderCountTV.text = orderJson.length().toString()
                                    var limit = 0
                                    limit = if(orderJson.length() > 2 ) {
                                        2
                                    } else {
                                        orderJson.length()
                                    }

                                    for (i in 0 until limit) {

                                        val recordJson = orderJson.getJSONObject(i);

                                        val customers = Customers (
                                            "","","")

                                        val records = OrdersModel (
                                            recordJson.getString("order_id"),
                                            recordJson.getString("order_title"),
                                            recordJson.getString("order_details"),
                                            recordJson.getString("delivery_date"),
                                            recordJson.getString("order_date"),
                                            recordJson.getString("order_status"),
                                            customers
                                        )
                                        orderList.add(records)
                                    }

                                } else {
                                    orderHolder.visibility = View.GONE
                                }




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
                    params["customerId"] = intent.getStringExtra("customerId") as String;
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

    private fun initViews() {

        customerNameTV = findViewById(R.id.customerDetail_nameTV)
        customerContactTV = findViewById(R.id.customerDetail_contactTV)
        customerImageIV = findViewById(R.id.customerDetail_image)

        orderHolder = findViewById(R.id.customerDetail_orderView)
        orderCountTV = findViewById(R.id.customerDetail_orderCountTV)
        orderListLV = findViewById(R.id.customerDetail_orderList)
        orderViewBtn = findViewById(R.id.customerDetail_orderViewBtn)

        approvalHolder = findViewById(R.id.customerDetail_approvalView)
        approvalCountTV = findViewById(R.id.customerDetail_approvalCountTV)
        approvalListLV = findViewById(R.id.customerDetail_approvalList)
        approvalViewBtn = findViewById(R.id.customerDetail_approvalViewBtn)

        saleHolder = findViewById(R.id.customerDetail_saleView)
        saleCountTV = findViewById(R.id.customerDetail_saleCountTV)
        saleListLV = findViewById(R.id.customerDetail_saleList)
        saleViewBtn = findViewById(R.id.customerDetail_saleViewBtn)

    }

}