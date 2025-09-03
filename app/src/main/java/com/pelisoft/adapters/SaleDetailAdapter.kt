package com.pelisoft.adapters

import android.app.DatePickerDialog
import android.app.ProgressDialog
import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Response
import com.android.volley.RetryPolicy
import com.android.volley.VolleyError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.pelisoft.Dashboard
import com.pelisoft.R
import com.pelisoft.models.SaleRecordDetail
import com.pelisoft.utils.Constants
import com.pelisoft.utils.Utility

import org.json.JSONException
import org.json.JSONObject
import org.w3c.dom.Text
import java.text.SimpleDateFormat
import java.util.Calendar
import kotlin.collections.ArrayList


class SaleDetailAdapter(
    private val context: Context,
    private val list: ArrayList<SaleRecordDetail>
) : RecyclerView.Adapter<SaleDetailAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val containerView = LayoutInflater.from(parent.context).inflate(R.layout.adapter_sale_details, parent, false);
        return ViewHolder(containerView);
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val item = list[position];

        holder.customerNameTV.text = item.customerName
        holder.datePurchasedTV.text = Utility.changeDateFormat(Constants.serverDateFormat, Constants.normalDateFormat, item.soldOn)


        //UNITS MANAGEMENT
        holder.unitSoldTV.text = item.unitsSold
        var unitsSold = item.unitsSold.toInt()

        holder.addQtyBtn.tag = position
        holder.addQtyBtn.setOnClickListener {
            unitsSold++
            holder.unitSoldTV.text = unitsSold.toString()
            list[it.tag.toString().toInt()].unitsSold = unitsSold.toString()
        }

        holder.lessQtyBtn.tag = position
        holder.lessQtyBtn.setOnClickListener {
            if (unitsSold > 1) {
                unitsSold--
            }
            holder.unitSoldTV.text = unitsSold.toString()
            list[it.tag.toString().toInt()].unitsSold = unitsSold.toString()
        }

        holder.deleteBtn.tag = position
        holder.deleteBtn.setOnClickListener() {
            val selectedItem = list[it.tag as Int]
            deleteSaleEntryApi(selectedItem.saleId, selectedItem.trxId, position)
        }

        holder.datePurchasedTV.tag = position
        holder.datePurchasedTV.setOnClickListener() {
            openDatePickerDialog(it.tag as Int, it as TextView)

        }

    }

    override fun getItemCount(): Int {
        return  list.size;
    }

    private fun openDatePickerDialog(position: Int, view: TextView) {

        val mcurrentDate = Calendar.getInstance()
        val mDay = mcurrentDate[Calendar.DAY_OF_MONTH]
        val mMonth = mcurrentDate[Calendar.MONTH]
        val mYear = mcurrentDate[Calendar.YEAR]
        val datePickerDialog = DatePickerDialog(context,
            { datepicker, selectedyear, selectedmonth, selectedday -> //month = month + 1;
                val newDate = Calendar.getInstance()
                newDate[selectedyear, selectedmonth] = selectedday
                val sdf = SimpleDateFormat("dd-MM-yyyy")
                val dateSelected = sdf.format(newDate.time)
                view.text = dateSelected
                list[position].soldOn = Utility.changeDateFormat("dd-MM-yyyy", "yyyy-MM-dd", dateSelected)
            }, mYear, mMonth, mDay
        )
        datePickerDialog.show()
    }

    class ViewHolder(itemView : View) : RecyclerView.ViewHolder(itemView) {

        val customerNameTV : TextView = itemView.findViewById(R.id.adapter_saleDetail_customerNameTV)
        val unitSoldTV : TextView = itemView.findViewById(R.id.adapter_saleDetail_unitSoldTV)
        val deleteBtn : ImageView = itemView.findViewById(R.id.adapter_saleDetail_deleteBtn)
        val addQtyBtn : TextView = itemView.findViewById(R.id.adapter_saleDetail_addBtn)
        val lessQtyBtn : TextView = itemView.findViewById(R.id.adapter_saleDetail_lessBtn)
        val datePurchasedTV : TextView = itemView.findViewById(R.id.adapter_saleDetail_datePurchasedTV)

    }

    fun getUpdatedList() : ArrayList<SaleRecordDetail> {
        return list
    }

    private fun deleteSaleEntryApi(saleId: String, trxId : String, position: Int ) {

        val pd = ProgressDialog(this.context)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()

        val url: String = Constants.deleteSaleRecordUrl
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
                                Toast.makeText(this.context,json.getString("message"),Toast.LENGTH_LONG).show()
                                context.startActivity(Intent(context, Dashboard::class.java))
                            } else {
                                Toast.makeText(this.context,json.getString("message"),Toast.LENGTH_LONG).show()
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
                    params["saleId"] = saleId
                    params["trxId"] = trxId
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

}