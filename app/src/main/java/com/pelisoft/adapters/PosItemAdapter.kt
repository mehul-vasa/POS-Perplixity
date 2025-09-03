package com.pelisoft.adapters

import android.app.Activity
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.google.zxing.client.android.BeepManager
import com.pelisoft.BuildConfig
import com.pelisoft.R
import com.pelisoft.models.CartItem
import com.pelisoft.models.Product
import com.pelisoft.utils.CartManager
import com.squareup.picasso.Picasso



class PosItemAdapter(
    private val context: Activity,
    private val productsList: ArrayList<Product>,
    private val listener: RecyclerTouchListener,
    private val source: String
) : RecyclerView.Adapter<PosItemAdapter.ViewHolder>(), Filterable {

    val beepManager = BeepManager(context)
    private var filteredList = productsList

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val containerView = LayoutInflater.from(parent.context).inflate(R.layout.adapter_pos_item, parent, false);
        return ViewHolder(containerView);
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val item = filteredList[position];
        val imgUrl = BuildConfig.API_DOMAIN + item.image
        Picasso.get().load(imgUrl).into(holder.productImageIV)
        holder.productNameTV.text = item.productName

        holder.container.setTag(position)
        holder.container.setOnClickListener{

            val selectedItem = filteredList[it.tag.toString().toInt()]


            if(source != "master") {

                val cartItem = CartItem(selectedItem.variants[0].variantId,
                                    selectedItem.variants[0].productId,
                                    selectedItem.productName,
                                    selectedItem.image,
                                    selectedItem.variants[0].discount,
                                    selectedItem.variants[0].discountType,
                     true,
                                1,
                                    selectedItem.variants[0].price)

                if(selectedItem.variants.size == 1) {
//                    listener.onClickProductItem(cartItem)
                    CartManager.addItem(cartItem)
                    beepManager.playBeepSoundAndVibrate()
                } else {
                    showVariantSelectionDialog(selectedItem)
                }

            } else {
                val cartItem = CartItem(
                                    selectedItem.variants[0].variantId,
                                    selectedItem.productId,
                                    selectedItem.productName,
                                    selectedItem.image,
                                    selectedItem.variants[0].discount,
                                    selectedItem.variants[0].discountType,
                    true,
                                1,
                                    selectedItem.variants[0].price)
                listener.onClickProductItem(cartItem)
            }

        }

    }

    private fun showVariantSelectionDialog(product: Product) {

        val variantNames = product.variants.map { it -> it.variantName }.toTypedArray()

        AlertDialog.Builder(context)
            .setTitle("Select Variant")
            .setItems(variantNames) { _, which ->

                val productName = if(which == 0) {
                    product.productName
                } else {
                    "${product.productName} (${product.variants[which].variantName})"
                }

                val cartItem = CartItem(
                                product.variants[which].variantId,
                                product.variants[which].productId,
                                productName,
                                product.image,
                                product.variants[which].discount,
                                product.variants[which].discountType,
                 true,
                            1,
                                product.variants[which].price
                )


//                listener.onClickProductItem(cartItem)
                CartManager.addItem(cartItem)
                Log.e("ASD", "3")
                if(source != "master") {
                    beepManager.playBeepSoundAndVibrate()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun getItemCount(): Int {
        return  filteredList.size;
    }

    class ViewHolder(itemView : View) : RecyclerView.ViewHolder(itemView) {

        var productImageIV : ImageView = itemView.findViewById(R.id.posAdapter_itemIV)
        var productNameTV : TextView = itemView.findViewById(R.id.posAdapter_itemNameTV)
        var container : CardView = itemView.findViewById(R.id.posAdapter_viewContainer)

    }

    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(constraint: CharSequence?): FilterResults {
                val query = constraint?.toString()?.lowercase() ?: ""

                filteredList = if (query.isEmpty()) {
                    productsList
                } else {
                    val tempList = ArrayList<Product>()
                    for (item in productsList) {
                        if (item.productName.lowercase().contains(query)) {
                            tempList.add(item)
                        }
                    }
                    tempList
                }

                val results = FilterResults()
                results.values = filteredList
                return results
            }

            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                filteredList = results?.values as ArrayList<Product>
                notifyDataSetChanged()
            }
        }
    }

    interface RecyclerTouchListener {
        fun onClickProductItem(item : CartItem)
    }

}