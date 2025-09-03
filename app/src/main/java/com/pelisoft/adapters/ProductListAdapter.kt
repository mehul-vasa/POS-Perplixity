package com.pelisoft.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.pelisoft.R
import com.pelisoft.models.Product
import kotlin.collections.ArrayList


class ProductListAdapter(
    private val context: Context,
    private val productList: ArrayList<Product>
) : RecyclerView.Adapter<ProductListAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val containerView = LayoutInflater.from(parent.context).inflate(R.layout.adapter_product_head, parent, false);
        return ViewHolder(containerView);
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val products = productList[position];

        holder.productNameTV.text = products.productName
        holder.totalQtyTV.text = "${products.variants.sumOf { it.qtyAvailable.toInt() }}"

        holder.container.tag = position
        holder.container.setOnClickListener() {

            val product = productList[it.tag.toString().toInt()]

            if(product.variants.size > 1) {
                val dialog = AlertDialog.Builder(context)
                dialog.setTitle("Variants for ${product.productName}")

                val variantNames = product.variants.map { "${it.variantName} - (${it.qtyAvailable})" }.toTypedArray()

                dialog.setItems(variantNames) { dialog, _ ->
                    dialog.dismiss()
                }

                dialog.setNegativeButton("Cancel", null)
                dialog.show()
            }

        }

    }

    override fun getItemCount(): Int {
        return  productList.size;
    }

    class ViewHolder(itemView : View) : RecyclerView.ViewHolder(itemView) {

        val productNameTV : TextView = itemView.findViewById(R.id.productHeadAdapter_nameTV)
        val totalQtyTV : TextView = itemView.findViewById(R.id.productHeadAdapter_totalQtyTV)

        val container : LinearLayout = itemView.findViewById(R.id.productHeadAdapter)

    }

}