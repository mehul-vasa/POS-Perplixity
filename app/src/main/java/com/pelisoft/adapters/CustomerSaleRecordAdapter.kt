package com.pelisoft.adapters

import android.app.Activity
import android.content.Context
import android.opengl.Visibility
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import com.pelisoft.R
import com.pelisoft.models.CartItem
import com.pelisoft.models.CustomerSaleRecords
import com.pelisoft.models.Customers

import kotlin.collections.ArrayList


class CustomerSaleRecordAdapter(
    private val context: Context,
    private val activity: Activity,
    private val list: ArrayList<CustomerSaleRecords>
) : RecyclerView.Adapter<CustomerSaleRecordAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val containerView = LayoutInflater.from(parent.context).inflate(R.layout.adapter_customer_sale_report, parent, false);
        return ViewHolder(containerView);
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val record = list[position];

        holder.dateTV.text = record.date
        holder.amountTV.text = "${context.resources.getString(R.string.rupee)} ${record.amount}"

        for (saleItem in record.items) {

            val view: View = activity.layoutInflater.inflate(R.layout.adapter_customer_sale_report_item_row, null, false)

            val nameTV = view.findViewById<TextView>(R.id.customerSaleReportAdapter_itemTable_itemNameTV)
            val qtyTV = view.findViewById<TextView>(R.id.customerSaleReportAdapter_itemTable_itemQtyTV)

            nameTV.text = saleItem.productName
//            qtyTV.text = saleItem.qty.toString()
            //todo variant

            holder.itemsTable.addView(view);

            holder.viewContainer.setOnClickListener {
                if( holder.itemsTable.visibility != View.VISIBLE) {
                    holder.itemsTable.visibility = View.VISIBLE
                } else {
                    holder.itemsTable.visibility = View.GONE
                }
            }

//            totalSaleQty += saleItem.qty
//            totalSaleAmt += (saleItem.qty * saleItem.rate.toInt())

        }

    }

    override fun getItemCount(): Int {
        return  list.size;
    }

    class ViewHolder(itemView : View) : RecyclerView.ViewHolder(itemView) {

        val dateTV : TextView = itemView.findViewById(R.id.customerSaleReportAdapter_dateTV);
        val amountTV : TextView = itemView.findViewById(R.id.customerSaleReportAdapter_amtTV);
        val itemsTable : TableLayout = itemView.findViewById(R.id.customerSaleReportAdapter_itemLV);
        val viewContainer : LinearLayout = itemView.findViewById(R.id.customerSaleReportAdapter_viewContainer);

    }



}