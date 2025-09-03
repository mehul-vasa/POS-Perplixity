package com.pelisoft

import android.app.ProgressDialog
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Response
import com.android.volley.RetryPolicy
import com.android.volley.VolleyError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.pelisoft.adapters.ApprovalAdapter
import com.pelisoft.models.Approvals
import com.pelisoft.models.Customers
import com.pelisoft.utils.Constants
import org.json.JSONException
import org.json.JSONObject

class ApprovalsActivity : BaseActivity() {

    private lateinit var approvalAdapter: ApprovalAdapter
    private var approvalList = ArrayList<Approvals>();

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setView(R.layout.activity_approvals, resources.getString(R.string.approval))

//        getApprovalDataApi()

        val listView = findViewById<RecyclerView>(R.id.approval_listview);

        listView.layoutManager = LinearLayoutManager(this);
        listView.setHasFixedSize(true)
        approvalAdapter = ApprovalAdapter(null, this, approvalList, "activity");
        listView.adapter = approvalAdapter

        backBtn.setOnClickListener(View.OnClickListener {
            finish()
        })

    }

    public fun setResult() {
        setResult(RESULT_OK);
    }

//    private fun getApprovalDataApi() {
//
//        val pd = ProgressDialog(this)
//        pd.setMessage("Loading")
//        pd.setCancelable(false)
//        pd.show()
//
//        val url: String = Constants.getApprovalsUrl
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
//                                val recordsArray = json.getJSONArray("records")
//
//                                for (i in 0 until recordsArray.length()) {
//
//                                    val recordJson = recordsArray.getJSONObject(i);
//
//                                    val customer = Customers(recordJson.getString("customer_id"),
//                                        recordJson.getString("customer_name"),
//                                        recordJson.getString("customer_contact")
//                                    )
//
//                                    var records = Approvals(recordJson.getString("sale_id"),
//                                        recordJson.getString("product_code"),
//                                        recordJson.getString("stockId"),
//                                        recordJson.getString("productWeight"),
//                                        customer
//                                    )
//                                    approvalList.add(records)
//                                }
//                                approvalAdapter.notifyDataSetChanged()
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
//                    override fun getParams(): Map<String, String?>? {
//                        val params = HashMap<String, String>()
//                        return params
//                    }
//
//                }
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