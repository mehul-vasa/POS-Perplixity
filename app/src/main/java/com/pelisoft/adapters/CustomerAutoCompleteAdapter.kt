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


class CustomerAutoCompleteAdapter (
    private val mContext: Context,
    @LayoutRes private val layoutResource: Int,
    private val customers: ArrayList<Customers>) :
    ArrayAdapter<Customers>(mContext, layoutResource, customers) {

    var filteredCustomers: List<Customers> = listOf()

    override fun getCount(): Int = filteredCustomers.size

    override fun getItem(position: Int): Customers = filteredCustomers[position]

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {

        val view = convertView ?: LayoutInflater.from(mContext).inflate(layoutResource, parent, false)

        val nameTV = view.findViewById<TextView>(R.id.autoCompleteAdaper_nameTV)
        val contactTV = view.findViewById<TextView>(R.id.autoCompleteAdaper_contactTV)

        nameTV.text = filteredCustomers[position].customerName
        contactTV.text = filteredCustomers[position].customerContact

        return view
    }

    override fun getFilter(): Filter {
        return object : Filter() {
            override fun publishResults(charSequence: CharSequence?, filterResults: FilterResults) {
                @Suppress("UNCHECKED_CAST")
                filteredCustomers = filterResults.values as List<Customers>
                notifyDataSetChanged()
            }

            override fun performFiltering(charSequence: CharSequence?): FilterResults {
                val queryString = charSequence?.toString()?.toLowerCase()

                val filterResults = FilterResults()
                filterResults.values = if (queryString == null || queryString.isEmpty())
                    customers
                else
                    customers.filter {
                        it.customerName.toLowerCase().contains(queryString) || it.customerContact.contains(queryString)
                    }
                return filterResults
            }
        }
    }

}