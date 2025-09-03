package com.pelisoft.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Filter
import android.widget.TextView
import androidx.annotation.LayoutRes
import com.pelisoft.R
import com.pelisoft.models.Product



class ProductAutoCompleteAdapter (
    private val mContext: Context,
    @LayoutRes private val layoutResource: Int,
    private val products: ArrayList<Product>) :
    ArrayAdapter<Product>(mContext, layoutResource, products) {

    var filteredCustomers: List<Product> = listOf()

    override fun getCount(): Int = filteredCustomers.size

    override fun getItem(position: Int): Product = filteredCustomers[position]

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {

        val view = convertView ?: LayoutInflater.from(mContext).inflate(layoutResource, parent, false)

        val nameTV : TextView = view.findViewById(R.id.autoCompleteAdaper_nameTV)

        nameTV.text = filteredCustomers[position].productName + " (" + filteredCustomers[position].productCode + ")"

        return view
    }

    override fun getFilter(): Filter {
        return object : Filter() {
            override fun publishResults(charSequence: CharSequence?, filterResults: FilterResults) {
                @Suppress("UNCHECKED_CAST")
                filteredCustomers = filterResults.values as List<Product>
                notifyDataSetChanged()
            }

            override fun performFiltering(charSequence: CharSequence?): FilterResults {
                val queryString = charSequence?.toString()?.toLowerCase()

                val filterResults = FilterResults()
                filterResults.values = if (queryString == null || queryString.isEmpty())
                    products
                else
                    products.filter {
                        it.productName.toLowerCase().contains(queryString) ||
                                it.productCode.equals(queryString, ignoreCase = true)
                    }
                return filterResults
            }
        }
    }

}