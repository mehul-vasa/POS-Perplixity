package com.pelisoft.fragments

import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Response
import com.android.volley.RetryPolicy
import com.android.volley.VolleyError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.pelisoft.reports.CustomerSaleReportActivity
import com.pelisoft.R
import com.pelisoft.adapters.CustomerListAdapter
import com.pelisoft.models.Customers
import com.pelisoft.utils.Constants
import org.json.JSONException
import org.json.JSONObject
import java.util.HashMap

class CustomerListFragment : Fragment(), CustomerListAdapter.RecyclerTouchListener {

    private var customerList = ArrayList<Customers>()
    private lateinit var adapter: CustomerListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        getCustomerList()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view: View = inflater.inflate(R.layout.fragment_customerlist, container, false)

        val recyclerView = view.findViewById<RecyclerView>(R.id.productListFragment_listview)

        recyclerView.layoutManager = LinearLayoutManager(this.context);
        recyclerView.setHasFixedSize(true)
        adapter = CustomerListAdapter(this.requireContext(), customerList, this);
        recyclerView.adapter = adapter
        return view
    }

    private fun getCustomerList() {

        val pd = ProgressDialog(this.context)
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
                                    val json = recordsJson.getJSONObject(i);
                                    val customer = Customers(
                                        json.getString("customer_id"),
                                        json.getString("customer_name"),
                                        json.getString("customer_contact")
                                    )
                                    customerList.add(customer)
                                }
                                adapter.notifyDataSetChanged()
                            } else {
                                Toast.makeText(this.context,json.getString("message"),
                                    Toast.LENGTH_LONG).show()
                            }
                        } catch (e: JSONException) {
                            e.printStackTrace()
                        }
                    } else {
                        pd.dismiss()
                        Toast.makeText(this.context, R.string.noInternetMsg, Toast.LENGTH_LONG).show()
                    }
                },
                Response.ErrorListener { volleyError ->
                    pd.dismiss()
                    Toast.makeText(this.context, R.string.slowInternetMsg, Toast.LENGTH_LONG).show()
                    Log.e("Volley Error", volleyError.toString())
                }) {

                override fun getParams(): Map<String, String?>? {
                    val params = HashMap<String, String>()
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

    override fun onClickCustomerItem(item: Customers) {
        Log.e("CLICKED", item.customerName);
        val intent = Intent(context, CustomerSaleReportActivity::class.java)
        intent.putExtra("customerId", item.customerId)
        intent.putExtra("customerName", item.customerName)
        activity?.startActivity(intent)
    }

}