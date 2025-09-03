package com.pelisoft

import android.app.ProgressDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.Toast
import com.android.volley.Response
import com.android.volley.RetryPolicy
import com.android.volley.VolleyError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.pelisoft.adapters.CustomerAutoCompleteAdapter
import com.pelisoft.models.Customers
import com.pelisoft.utils.Constants
import org.json.JSONException
import org.json.JSONObject


class SendMessageActivity : BaseActivity() {

    private lateinit var adapter: CustomerAutoCompleteAdapter
    private var customerList = ArrayList<Customers>();

    var contactNumber = "";


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setView(R.layout.activity_send_message, resources.getString(R.string.sendMessage))

        val autoCompleteTextView = findViewById<AutoCompleteTextView>(R.id.sendMessage_customerNameET)
        val sendBtn = findViewById<Button>(R.id.sendMessage_sendBtn)

        sendBtn.setOnClickListener(View.OnClickListener {

            if (contactNumber.isEmpty()) {

                if (autoCompleteTextView.text.toString().isEmpty()) {
                    autoCompleteTextView.setError(resources.getString(R.string.required))
                } else {
                    contactNumber = autoCompleteTextView.text.toString()
                }
            }

            val url = "https://api.whatsapp.com/send?phone=+91$contactNumber"

            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(browserIntent)

        })


        getCustomersApi()

        adapter = CustomerAutoCompleteAdapter(this, R.layout.adapter_auto_complete, customerList)

        autoCompleteTextView.threshold = 1
        autoCompleteTextView.setAdapter(adapter)

        autoCompleteTextView.setOnItemClickListener { adapterView, view, i, l ->
            val customer = adapterView.getItemAtPosition(i) as Customers
            autoCompleteTextView.setText(customer.customerName + " (" + customer.customerContact + ")")
            contactNumber = customer.customerContact
        }

    }

    private fun getCustomersApi() {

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

                                    var records = Customers(
                                        json.getString("customer_id"),
                                        json.getString("customer_name"),
                                        json.getString("customer_contact")
                                    )
                                    customerList.add(records)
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
}