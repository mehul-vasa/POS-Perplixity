package com.pelisoft.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.recyclerview.widget.RecyclerView
import com.pelisoft.R


class PaymentModeAdapter(
    private val context: Context,
    private val itemList: Array<String>,
    private val listener: RecyclerTouchListener,

    ) : RecyclerView.Adapter<PaymentModeAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val containerView = LayoutInflater.from(parent.context).inflate(R.layout.adapter_payment_mode, parent, false);
        return ViewHolder(containerView);
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val item = itemList[position];

        holder.masterNameTV.text = item

        holder.masterNameTV.tag = position
        holder.masterNameTV.setOnClickListener {
            listener.onItemClick(itemList[it.tag.toString().toInt()])
        }

    }

    override fun getItemCount(): Int {
        return  itemList.size;
    }

    class ViewHolder(itemView : View) : RecyclerView.ViewHolder(itemView) {

        val masterNameTV : TextView = itemView.findViewById(R.id.masterDetailAdapter_nameTV)


    }

    fun interface  RecyclerTouchListener {
        fun onItemClick(mode : String)
    }

}