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
import com.pelisoft.models.Customers
import com.pelisoft.models.Product
import com.pelisoft.models.TreatmentProducts


class AutoCompleteAdapter<T:Any> (
    private val mContext: Context,
    @LayoutRes private val layoutResource: Int,
    private val items: ArrayList<T>
    ) :
    ArrayAdapter<T>(mContext, layoutResource, items) {

    var filteredItems: ArrayList<T> = ArrayList(items)

    override fun getCount(): Int = filteredItems.size

    override fun getItem(position: Int): T = filteredItems[position]

//    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
//
//        val view = convertView ?: LayoutInflater.from(mContext).inflate(layoutResource, parent, false)
//
//        view.autoCompleteAdaper_nameTV.text = filteredItems[position].name
//
//        return view
//    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(layoutResource, parent, false)
        val textView = view.findViewById<TextView>(R.id.autoCompleteAdaper_nameTV)

        when (val item = getItem(position)) {

            is TreatmentProducts -> {
                textView.text = item.name
            }

            is Customers -> {
                textView.text = "${item.customerName} (${item.customerContact})"
            }

            else -> {
                textView.text = item.toString()
            }
        }

        return view
    }

    override fun getFilter(): Filter {
        return object : Filter() {

            override fun performFiltering(constraint: CharSequence?): FilterResults {
                val results = FilterResults()
                val suggestions = ArrayList<T>()

                if (constraint.isNullOrEmpty()) {
                    suggestions.addAll(items)
                } else {
                    val filterPattern = constraint.toString().lowercase().trim()
                    for (item in items) {
                        if (item.toString().lowercase().contains(filterPattern)) {
                            suggestions.add(item)
                        }
                    }
                }

                results.values = suggestions
                results.count = suggestions.size
                return results
            }

            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                filteredItems.clear()
                if (results?.values is List<*>) {
                    filteredItems.addAll(results.values as List<T>)
                }
                notifyDataSetChanged()
            }

//            override fun publishResults(charSequence: CharSequence?, filterResults: FilterResults) {
//                @Suppress("UNCHECKED_CAST")
//                filteredCustomers = filterResults.values as List<TreatmentProducts>
//                notifyDataSetChanged()
//            }
//
//            override fun performFiltering(charSequence: CharSequence?): FilterResults {
//                val queryString = charSequence?.toString()?.toLowerCase()
//
//                val filterResults = FilterResults()
//                filterResults.values = if (queryString == null || queryString.isEmpty())
//                    products
//                else
//                    products.filter {
//                        it.name.toLowerCase().contains(queryString) ||
//                                it.name.equals(queryString, ignoreCase = true)
//                    }
//                return filterResults
//            }
        }



    }

}