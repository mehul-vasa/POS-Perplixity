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
import com.pelisoft.models.EmployeeSaleReportRecords
import com.pelisoft.models.SaleRecordDetail
import com.pelisoft.models.SaleRecords
import com.pelisoft.models.SaleReportRecords
import com.pelisoft.models.YearSaleData
import com.pelisoft.utils.Constants

import org.json.JSONException
import org.json.JSONObject
import kotlin.collections.ArrayList


class SaleReportAdapter(
    private val context: Activity,
    private val salesList: ArrayList<SaleReportRecords>,
    private val employeeSaleList: ArrayList<EmployeeSaleReportRecords>
) : RecyclerView.Adapter<SaleReportAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val containerView = LayoutInflater.from(parent.context).inflate(R.layout.adapter_sale_report, parent, false);
        return ViewHolder(containerView);
    }



    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        if(salesList.isEmpty()) {

            val records = employeeSaleList[position]

            holder.productSerialNoTV.text = "${position+1}"
            holder.productNameTV.text = records.employeeName
            holder.productQtyTV.text = "${context.resources.getString(R.string.rupee)} ${records.amount} / ${records.qty}"

        } else {

            val records = salesList[position];

            holder.productSerialNoTV.text = "${position+1}"
            holder.productNameTV.text = records.productName
            holder.productQtyTV.text = "${records.quantitySold}  (${records.percentage}%)"

        }



        holder.viewContainerLL.tag = position
        holder.viewContainerLL.setOnClickListener {
            val item = employeeSaleList[it.tag.toString().toInt()]

            Log.e("DATA", item.toString())

            val productList = item.details
            openDetailBottomSheet(item.employeeName, productList)
        }

    }

    override fun getItemCount(): Int {

        return if(salesList.isEmpty()) {
            employeeSaleList.size;
        } else {
            salesList.size;
        }

    }

    private fun openDetailBottomSheet(monthName: String, detailData: ArrayList<SaleReportRecords>) {

        val view: View = context.layoutInflater.inflate(R.layout.bottomsheet_listview, null)
        view.minimumHeight = 500
        val crossBtn =view.findViewById<ImageView>(R.id.bottomSheet_addMaster_crossBtn)
        val submitBtn = view.findViewById<TextView>(R.id.bottomSheet_addMaster_submitBtn)
        val headerTV = view.findViewById<TextView>(R.id.bottomSheet_addMaster_headerTV)
        val bottomSheet = BottomSheetDialog(context)

        headerTV.text = monthName
        val listview = view.findViewById<RecyclerView>(R.id.bottomSheet_listview_lv)
        submitBtn.visibility = View.GONE

        listview.layoutManager = LinearLayoutManager(context);
        listview.setHasFixedSize(true)

        val adapter = SaleReportAdapter(context, detailData, ArrayList());
        listview.adapter = adapter

        bottomSheet.setContentView(view)
        bottomSheet.show()
        crossBtn.setOnClickListener { bottomSheet.dismiss() }

    }

    class ViewHolder(itemView : View) : RecyclerView.ViewHolder(itemView) {

        var productSerialNoTV : TextView = itemView.findViewById(R.id.saleAdapter_serialNoTV)
        var productNameTV : TextView = itemView.findViewById(R.id.saleAdapter_productNameTV)
        var productQtyTV : TextView = itemView.findViewById(R.id.saleAdapter_productQtyTV)
        var viewContainerLL : LinearLayout = itemView.findViewById(R.id.saleAdapter_headerView)


    }

}