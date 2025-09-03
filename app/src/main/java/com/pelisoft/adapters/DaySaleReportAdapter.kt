package com.pelisoft.adapters

import android.app.Activity
import android.app.ProgressDialog
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Response
import com.android.volley.RetryPolicy
import com.android.volley.VolleyError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.gson.Gson
import com.pelisoft.Dashboard
import com.pelisoft.R
import com.pelisoft.models.SaleRecordDetail
import com.pelisoft.models.SaleRecords
import com.pelisoft.utils.Constants

import org.json.JSONException
import org.json.JSONObject
import kotlin.collections.ArrayList


class DaySaleReportAdapter(
    private val context: Activity,
    private val salesList: ArrayList<SaleRecords>
) : RecyclerView.Adapter<DaySaleReportAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val containerView = LayoutInflater.from(parent.context).inflate(R.layout.adapter_day_sale_report, parent, false);
        return ViewHolder(containerView);
    }



    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val records = salesList[position];

        holder.productSerialNoTV.text = "${position+1}"
        holder.productNameTV.text = records.productName
        holder.productQtyTV.text = records.quantitySold
        holder.amountTV.text = (records.quantitySold.toInt() * records.productPrice.toInt()).toString()

        holder.menuBtn.tag = position
        holder.menuBtn.setOnClickListener(View.OnClickListener {

            val items = salesList[it.tag as Int].details

            val popupMenu: PopupMenu = PopupMenu(context,it)
            popupMenu.menuInflater.inflate(R.menu.stock_menu,popupMenu.menu)
            popupMenu.setOnMenuItemClickListener(PopupMenu.OnMenuItemClickListener { item ->
                when(item.itemId) {
                    R.id.stockMenu_addBackToStock ->
                        openSaleDetailsBottomSheet(items)
                }
                true
            })
            popupMenu.show()

        })

//        holder.headerView.setOnClickListener(View.OnClickListener {
//
//            if(holder.detailsView.visibility == View.GONE) {
//                holder.detailsView.visibility = View.VISIBLE
//            } else {
//                holder.detailsView.visibility = View.GONE
//            }
//
//        })



    }

    private fun openSaleDetailsBottomSheet(list: ArrayList<SaleRecordDetail>) {

        val view: View = context.layoutInflater.inflate(R.layout.bottomsheet_sale_details, null)
        view.minimumHeight = 500
        val crossBtn =view.findViewById<ImageView>(R.id.bottomSheet_saleDetails_crossBtn)
        val submitBtn =view.findViewById<TextView>(R.id.bottomSheet_saleDetails_submitBtn)

        val addProductBottomSheet = BottomSheetDialog(context)

        val listView = view.findViewById<RecyclerView>(R.id.bottomSheet_saleDetails_detailsLV)

        listView.layoutManager = LinearLayoutManager(this.context);
        listView.setHasFixedSize(true)
        val adapter = SaleDetailAdapter(context, list);
        listView.adapter = adapter

        addProductBottomSheet.setContentView(view)
        addProductBottomSheet.show()
        crossBtn.setOnClickListener { addProductBottomSheet.dismiss() }

        submitBtn.setOnClickListener {
            val newList = adapter.getUpdatedList()
            val newData = Gson().toJson(newList)
            updateSaleRecordsApi(newData)
        }

    }

    override fun getItemCount(): Int {
        return  salesList.size;
    }

    class ViewHolder(itemView : View) : RecyclerView.ViewHolder(itemView) {

        var productSerialNoTV : TextView = itemView.findViewById(R.id.saleAdapter_serialNoTV);
        var productNameTV : TextView = itemView.findViewById(R.id.saleAdapter_productNameTV);
        var productQtyTV : TextView = itemView.findViewById(R.id.saleAdapter_productQtyTV);
        var amountTV : TextView = itemView.findViewById(R.id.saleAdapter_amountTV);
        val menuBtn : ImageView = itemView.findViewById(R.id.saleAdapter_menuBtn);

        val headerView : LinearLayout = itemView.findViewById(R.id.saleAdapter_headerView);
        val detailsView : TextView = itemView.findViewById(R.id.saleAdapter_detailsView);

    }

    private fun updateSaleRecordsApi(newData: String) {

        val pd = ProgressDialog(this.context)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()

        val url: String = Constants.updateSaleRecordUrl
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
                    params["data"] = newData
                    Log.e("update sale rec api param", params.toString())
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