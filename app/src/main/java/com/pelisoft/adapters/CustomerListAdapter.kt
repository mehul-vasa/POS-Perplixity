package com.pelisoft.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import com.pelisoft.R
import com.pelisoft.models.CartItem
import com.pelisoft.models.Customers
import java.util.Locale
import kotlin.collections.ArrayList


class CustomerListAdapter(
    private val context: Context,
    private val list: ArrayList<Customers>,
    private val listener: RecyclerTouchListener
) : RecyclerView.Adapter<CustomerListAdapter.ViewHolder>(), Filterable {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val containerView = LayoutInflater.from(parent.context).inflate(R.layout.adapter_customer, parent, false);
        return ViewHolder(containerView);
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val record = list[position];

        holder.nameTV.text = record.customerName
        holder.phoneTV.text = record.customerContact

        holder.container.tag = position
        holder.container.setOnClickListener() {
            listener.onClickCustomerItem(list[it.tag.toString().toInt()])
        }

    }

    override fun getItemCount(): Int {
        return  list.size;
    }

    class ViewHolder(itemView : View) : RecyclerView.ViewHolder(itemView) {

        val nameTV : TextView = itemView.findViewById(R.id.customerAdapter_nameTV);
        val phoneTV : TextView = itemView.findViewById(R.id.customerAdapter_phoneTV);
        val container : LinearLayout = itemView.findViewById(R.id.customerAdapter);

    }

    interface RecyclerTouchListener {
        fun onClickCustomerItem(item : Customers)
    }

    override fun getFilter(): Filter {
        return customerFilter
    }

    private val customerFilter = object : Filter() {
        override fun performFiltering(constraint: CharSequence?): FilterResults {

            val filteredList = ArrayList<Customers>()

            if (constraint.isNullOrEmpty()) {
                filteredList.addAll(list)
            } else {
                val filterPattern = constraint.toString().toLowerCase().trim()
                for (item in list) {
                    if (item.customerName.toLowerCase(Locale.ROOT).contains(filterPattern) ||
                        item.customerContact.toLowerCase(Locale.ROOT).contains(filterPattern)) {
                        filteredList.add(item)
                    }
                }
            }

            val results = FilterResults()
            results.values = filteredList
            return results
        }

        @Suppress("UNCHECKED_CAST")
        override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
            list.clear()
            if (results?.values != null) {
                list.addAll(results.values as ArrayList<Customers>)
            }
            notifyDataSetChanged()
        }
    }

}