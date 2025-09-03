package com.pelisoft.adapters

import android.app.Activity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.recyclerview.widget.RecyclerView
import com.pelisoft.R
import com.pelisoft.models.CartItem


import kotlin.collections.ArrayList


class StockListAdapter (
    private val context: Activity,
    var stockList: ArrayList<CartItem>
) : RecyclerView.Adapter<StockListAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val containerView = LayoutInflater.from(parent.context).inflate(R.layout.adapter_stock, parent, false);
        return ViewHolder(containerView);
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val products = stockList[position];

//        holder.productCodeTV.text = products.productCode + " " + products.stockId
//        holder.weightTV.text = products.productWeight + context.getString(R.string.gms)
//        holder.productRemark.text = products.remark

    }

    override fun getItemCount(): Int {
        return  stockList.size;
    }

    class ViewHolder(itemView : View) : RecyclerView.ViewHolder(itemView) {

        val productCodeTV : TextView = itemView.findViewById(R.id.stockAdapter_codeTV)
        val weightTV : TextView = itemView.findViewById(R.id.stockAdapter_weightTV)
        val productRemark : TextView = itemView.findViewById(R.id.stockAdapter_remarkTV)

    }

}