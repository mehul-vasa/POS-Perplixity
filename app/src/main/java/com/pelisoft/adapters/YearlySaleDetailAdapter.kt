package com.pelisoft.adapters

import android.app.Activity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.recyclerview.widget.RecyclerView
import com.pelisoft.R
import com.pelisoft.models.YearSaleData

import kotlin.collections.ArrayList


class YearlySaleDetailAdapter(
    private val context: Activity,
    private val salesList: ArrayList<YearSaleData>,
) : RecyclerView.Adapter<YearlySaleDetailAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val containerView = LayoutInflater.from(parent.context).inflate(R.layout.adapter_yearly_sale_report, parent, false);
        return ViewHolder(containerView);
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val records = salesList[position]

//        if(records.currentYearQty != "NA")

        holder.productNameTV.text = records.productName
        holder.cyProductQtyTV.text = "${records.currentYearQty} / ${context.resources.getString(R.string.rupee)} ${records.currentYearQty!!.toInt()*records.currentYearAmt!!.toInt()}"
        holder.pyProductQtyTV.text = "${records.previousYearQty} / ${context.resources.getString(R.string.rupee)} ${records.previousYearQty!!.toInt()*records.previousYearAmt!!.toInt()}"

    }

    override fun getItemCount(): Int {
        return  salesList.size;
    }

    class ViewHolder(itemView : View) : RecyclerView.ViewHolder(itemView) {

        var productNameTV : TextView = itemView.findViewById(R.id.saleAdapter_productNameTV)
        var cyProductQtyTV : TextView = itemView.findViewById(R.id.saleAdapter_cyProductQtyTV)
        var pyProductQtyTV : TextView = itemView.findViewById(R.id.saleAdapter_pyProductQtyTV)
        var viewContainer : LinearLayout = itemView.findViewById(R.id.saleAdapter_headerView)

    }

}