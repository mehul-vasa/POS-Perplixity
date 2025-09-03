package com.pelisoft.adapters

import android.app.Activity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.pelisoft.R
import com.pelisoft.models.YearSaleData
import com.pelisoft.models.YearlySaleRecords

import kotlin.collections.ArrayList


class YearlySaleReportAdapter(
    private val context: Activity,
    private val salesList: ArrayList<YearlySaleRecords>
) : RecyclerView.Adapter<YearlySaleReportAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val containerView = LayoutInflater.from(parent.context).inflate(R.layout.adapter_yearly_sale_report, parent, false);
        return ViewHolder(containerView);
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val cyRecords = salesList[position].currentYear;
        val pyRecords = salesList[position].previousYear;

        holder.productNameTV.text = cyRecords.month
        holder.cyProductQtyTV.text = "${cyRecords.qty} / ${context.resources.getString(R.string.rupee)} ${cyRecords.amount}"
        holder.pyProductQtyTV.text = "${pyRecords.qty} / ${context.resources.getString(R.string.rupee)} ${pyRecords.amount}"



        holder.viewContainer.tag = position
        holder.viewContainer.setOnClickListener {

            val productMap = HashMap<String, YearSaleData>()
            val currentYearList = salesList[it.tag as Int].currentYear.details
            val previousYearList = salesList[it.tag as Int].previousYear.details

            for (detail in currentYearList) {
                val sale = productMap.getOrPut(detail.productId) { YearSaleData(detail.productId) }
                sale.productName = detail.productName
                sale.currentYearQty = detail.quantitySold
                sale.currentYearAmt = detail.amount
            }

            for (detail in previousYearList) {
                val sale = productMap.getOrPut(detail.productId) { YearSaleData(detail.productId) }
                sale.productName = detail.productName
                sale.previousYearQty = detail.quantitySold
                sale.previousYearAmt = detail.amount
            }

            val arrayList = ArrayList<YearSaleData>()


            for ((productId, sale) in productMap) {
                val qtyCy = sale.currentYearQty?.toString() ?: "0"
                val amtCy = sale.currentYearAmt?.toString() ?: "0"
                val qtyPy = sale.previousYearQty?.toString() ?: "0"
                val amtPy = sale.previousYearAmt?.toString() ?: "0"

                val yearSale = YearSaleData(productId, sale.productName, qtyCy, amtCy, qtyPy, amtPy)
                arrayList.add(yearSale)
            }

            openDetailBottomSheet(salesList[it.tag as Int].currentYear.month, arrayList)
        }

    }

    private fun openDetailBottomSheet(monthName: String, detailData: ArrayList<YearSaleData>) {

        val view: View = context.layoutInflater.inflate(R.layout.bottomsheet_listview, null)
        view.minimumHeight = 500
        val crossBtn =view.findViewById<ImageView>(R.id.bottomSheet_addMaster_crossBtn)
        val submitBtn = view.findViewById<TextView>(R.id.bottomSheet_addMaster_submitBtn)
        val headerTV = view.findViewById<TextView>(R.id.bottomSheet_addMaster_headerTV)
        val bottomSheet = BottomSheetDialog(context)

        headerTV.text = monthName
        val listview = view.findViewById<RecyclerView>(R.id.bottomSheet_listview_lv)
        submitBtn.visibility = View.GONE

        listview.layoutManager = LinearLayoutManager(context);
        listview.setHasFixedSize(true)
        val adapter = YearlySaleDetailAdapter(context, detailData);
        listview.adapter = adapter

        bottomSheet.setContentView(view)
        bottomSheet.show()
        crossBtn.setOnClickListener { bottomSheet.dismiss() }

    }

    override fun getItemCount(): Int {
        return  salesList.size;
    }

    class ViewHolder(itemView : View) : RecyclerView.ViewHolder(itemView) {

        var productNameTV : TextView = itemView.findViewById(R.id.saleAdapter_productNameTV)
        var cyProductQtyTV : TextView = itemView.findViewById(R.id.saleAdapter_cyProductQtyTV)
        var pyProductQtyTV : TextView = itemView.findViewById(R.id.saleAdapter_pyProductQtyTV)
        var viewContainer : LinearLayout = itemView.findViewById(R.id.saleAdapter_headerView)

    }

}