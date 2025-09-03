package com.pelisoft.adapters

import android.app.Activity
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.google.zxing.client.android.BeepManager
import com.pelisoft.BuildConfig
import com.pelisoft.R
import com.pelisoft.models.CartItem
import com.pelisoft.models.Product
import com.squareup.picasso.Picasso


class ListViewBottomSheetAdapter(
    private val context: Activity,
    private val itemList: ArrayList<CartItem>,
) : RecyclerView.Adapter<ListViewBottomSheetAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val containerView = LayoutInflater.from(parent.context).inflate(R.layout.adapter_sale_details, parent, false);
        return ViewHolder(containerView);
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        //todo populate list here

    }

    override fun getItemCount(): Int {
        return  itemList.size;
    }

    class ViewHolder(itemView : View) : RecyclerView.ViewHolder(itemView) {

        var productImageIV : ImageView = itemView.findViewById(R.id.posAdapter_itemIV)
        var productNameTV : TextView = itemView.findViewById(R.id.posAdapter_itemNameTV)
        var container : CardView = itemView.findViewById(R.id.posAdapter_viewContainer)

    }
}