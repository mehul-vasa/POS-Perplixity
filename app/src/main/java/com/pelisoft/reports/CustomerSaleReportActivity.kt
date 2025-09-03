package com.pelisoft.reports

import android.annotation.SuppressLint
import android.app.ProgressDialog
import android.os.Bundle
import android.util.Log
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Response
import com.android.volley.RetryPolicy
import com.android.volley.VolleyError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.pelisoft.BaseActivity
import com.pelisoft.R
import com.pelisoft.adapters.CustomerSaleRecordAdapter
import com.pelisoft.models.CustomerSaleRecords
import com.pelisoft.models.Product
import com.pelisoft.utils.Constants
import org.json.JSONException
import org.json.JSONObject
import java.util.ArrayList
import java.util.HashMap

class CustomerSaleReportActivity : BaseActivity() {

    private lateinit var totalSaleTV : TextView
    private lateinit var todaySaleTV : TextView
    private lateinit var monthSaleTV : TextView


    private var saleRecordList = ArrayList<CustomerSaleRecords>()
    private lateinit var adapter: CustomerSaleRecordAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setView(R.layout.activity_customer_sale_report, intent.getStringExtra("customerName") as String)

        totalSaleTV = findViewById(R.id.customerSaleReport_totalTransTV)
        todaySaleTV = findViewById(R.id.customerSaleReport_todayTransTV)
        monthSaleTV = findViewById(R.id.customerSaleReport_monthTransTV)
        val recyclerView = findViewById<RecyclerView>(R.id.customerSaleReport_saleLV)

        recyclerView.layoutManager = LinearLayoutManager(this);
        recyclerView.setHasFixedSize(true)
        adapter = CustomerSaleRecordAdapter(this, this, saleRecordList);
        recyclerView.adapter = adapter

        getCustomerData()
    }

    private fun getCustomerData() {

        val pd = ProgressDialog(this)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()

        val url: String = Constants.getCustomerSaleReportUrl
        Log.e("URL", url)
        val stringRequest: StringRequest =
            @SuppressLint("SetTextI18n")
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

                                totalSaleTV.text = "${resources.getString(R.string.rupee)} ${json.getString("totalSale")}"
                                todaySaleTV.text = "${resources.getString(R.string.rupee)} ${json.getString("todaySale")}"
                                monthSaleTV.text = "${resources.getString(R.string.rupee)} ${json.getString("monthSale")}"

                                val recordsJson = json.getJSONArray("records")

                                //POPULATE CUSTOMER SALE LIST
                                for (i in 0 until recordsJson.length()) {
                                    val dataJson = recordsJson.getJSONObject(i)

                                    val itemsJson = dataJson.getJSONArray("items")
                                    val products = ArrayList<Product>()

                                    var amount = 0

//                                    for (j in 0 until itemsJson.length()) {
//                                        val items = itemsJson.getJSONObject(j)
//                                        val product = Product(
//                                            items.getString("id"),
//                                            items.getString("name"),
//                                            items.getString("code"),
//                                            items.getString("qty").toInt(),
//                                            items.getString("rate"),
//                                            "",
//                                            ""
//                                        )
//                                        products.add(product)
//                                        amount = (items.getString("rate").toInt() * items.getString("qty").toInt())
//                                    }
                                    //todo variant

                                    val saleRecords = CustomerSaleRecords(
                                        dataJson.getString("date"),
                                        amount.toString(),
                                        products
                                    )
                                    saleRecordList.add(saleRecords)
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
                    val param = HashMap<String, String>()
                    param["customerId"] = intent.getStringExtra("customerId") as String
                    Log.e("customer sale report params", param.toString())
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