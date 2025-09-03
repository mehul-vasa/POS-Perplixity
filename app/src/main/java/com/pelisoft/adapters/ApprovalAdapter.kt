package com.pelisoft.adapters

import android.app.Activity
import android.app.ProgressDialog
import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Response
import com.android.volley.RetryPolicy
import com.android.volley.VolleyError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.pelisoft.ApprovalsActivity
import com.pelisoft.R
import com.pelisoft.fragments.DashboardFragment
import com.pelisoft.models.Approvals
import com.pelisoft.utils.Constants
import com.pelisoft.utils.Utility
import org.json.JSONException
import org.json.JSONObject
import kotlin.collections.ArrayList


class ApprovalAdapter(
    private val fragment: Fragment?,
    private val activity: Activity?,
    private val itemList: ArrayList<Approvals>,
    private val source: String
) : RecyclerView.Adapter<ApprovalAdapter.ViewHolder>() {

    private lateinit var context : Context

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val containerView = LayoutInflater.from(parent.context).inflate(R.layout.adapter_approval, parent, false);
        context = parent.context
        return ViewHolder(containerView);
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val records = itemList[position];

        holder.customerNameTV.setText(records.customer.customerName)
        holder.productTV.setText( records.productCode + records.stockId + " - " + records.stockWeight )

//        holder.saleBtn.setTag(position)
//        holder.saleBtn.setOnClickListener() {
//            changeApprovalStatus("sold", itemList[it.tag as Int].stockId, itemList[it.tag as Int].saleId, itemList[it.tag as Int].stockWeight, it.tag as Int )
//        }
//
//        holder.returnBtn.setTag(position)
//        holder.returnBtn.setOnClickListener() {
//            changeApprovalStatus("return", itemList[it.tag as Int].stockId, itemList[it.tag as Int].saleId, itemList[it.tag as Int].stockWeight, it.tag as Int )
//        }

    }

    override fun getItemCount(): Int {
        return  itemList.size;
    }

    class ViewHolder(itemView : View) : RecyclerView.ViewHolder(itemView) {

        val customerNameTV : TextView = itemView.findViewById(R.id.approvalAdapter_customerNameTV);
        val productTV : TextView = itemView.findViewById(R.id.approvalAdapter_weightTV);

        val saleBtn : TextView = itemView.findViewById(R.id.approvalAdapter_saleBtn);
        val returnBtn : TextView = itemView.findViewById(R.id.approvalAdapter_returnBtn);

    }

//    private fun changeApprovalStatus(status: String, stockId: String, saleId: String, weight: String, position: Int) {
//
//        val pd = ProgressDialog(context)
//        pd.setMessage("Loading")
//        pd.setCancelable(false)
//        pd.show()
//
//        val url: String = Constants.changeApprovalStatusUrl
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
//                                itemList.removeAt(position)
//                                notifyDataSetChanged()
//
//                                if (source.equals("fragment")) {
//                                    (fragment as DashboardFragment).refreshApi("approval")
//                                } else {
//                                    (activity as ApprovalsActivity).setResult()
//                                }
//
//                            } else {
//                                Toast.makeText(context,json.getString("message"),
//                                    Toast.LENGTH_LONG).show()
//                            }
//                        } catch (e: JSONException) {
//                            e.printStackTrace()
//                        }
//                    } else {
//                        pd.dismiss()
//                        Toast.makeText(context, R.string.noInternetMsg, Toast.LENGTH_LONG).show()
//                    }
//                },
//                Response.ErrorListener { volleyError ->
//                    pd.dismiss()
//                    Toast.makeText(context, R.string.slowInternetMsg, Toast.LENGTH_LONG).show()
//                    Log.e("Volley Error", volleyError.toString())
//                }) {
//
//                override fun getParams(): Map<String, String?>? {
//                    val params = HashMap<String, String>()
//                    params.put("userId", Utility.getSharedPreference(context as Context, Constants.userId));
//                    params.put("status", status);
//                    params.put("saleId", saleId);
//                    params.put("stockId", stockId);
//                    params.put("weight", weight);
//                    return params
//                }
//
//            }
//
//        //Creating a Request Queue
//        val requestQueue = Volley.newRequestQueue(context)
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