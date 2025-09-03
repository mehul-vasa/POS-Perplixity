package com.pelisoft.reports

import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.app.ProgressDialog
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Response
import com.android.volley.RetryPolicy
import com.android.volley.VolleyError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.pelisoft.BaseActivity
import com.pelisoft.R
import com.pelisoft.adapters.DaySaleReportAdapter
import com.pelisoft.models.SaleRecordDetail
import com.pelisoft.models.SaleRecords
import com.pelisoft.utils.Constants
import com.pelisoft.utils.Utility
import com.pelisoft.utils.Utility.getDate
import org.json.JSONException
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.ArrayList

class TodaySaleReport : BaseActivity() {

    private lateinit var adapter: DaySaleReportAdapter

    private var recordsList = ArrayList<SaleRecords>();
    private var recordDate = "";

    private var totalQty : Int = 0
    private var totalAmt : Int = 0


    private lateinit var totalQtyTV: TextView
    private lateinit var totalAmtTV: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setView(R.layout.activity_today_sale_report, resources.getString(R.string.sale))
        titleTV.visibility = View.GONE


        dateLay.visibility = View.VISIBLE
        nextDateBtn.visibility = View.VISIBLE
        previousDateBtn.visibility = View.VISIBLE
        dateTV.text = getDate(Constants.normalDateFormat);
        recordDate = Utility.changeDateFormat("dd-MM-yyyy", "yyyy-MM-dd", dateTV.text.toString())

        dateTV.setOnClickListener {
            openDatePickerDialog()
        }

        nextDateBtn.setOnClickListener(View.OnClickListener {

            dateTV.text = calculateDate(1, Utility.parseStringToDate("yyyy-MM-dd", recordDate))
            recordDate = Utility.changeDateFormat("dd-MM-yyyy", "yyyy-MM-dd", dateTV.text.toString())
            getStockFromApi(recordDate)
        })

        previousDateBtn.setOnClickListener(View.OnClickListener {

            dateTV.text = calculateDate(-1, Utility.parseStringToDate("yyyy-MM-dd", recordDate))
            recordDate = Utility.changeDateFormat("dd-MM-yyyy", "yyyy-MM-dd", dateTV.text.toString())
            getStockFromApi(recordDate)
        })

        val recyclerView = findViewById<RecyclerView>(R.id.saleReport_listview)
        totalQtyTV = findViewById<TextView>(R.id.saleReport_totalQty)
        totalAmtTV = findViewById<TextView>(R.id.saleReport_totalAmtTV)

        recyclerView.layoutManager = LinearLayoutManager(this);
        recyclerView.setHasFixedSize(true)
        adapter = DaySaleReportAdapter(this, recordsList);
        recyclerView.adapter = adapter

        getStockFromApi(recordDate)

    }

    private fun openDatePickerDialog() {

        val mcurrentDate = Calendar.getInstance()
        val mDay = mcurrentDate[Calendar.DAY_OF_MONTH]
        val mMonth = mcurrentDate[Calendar.MONTH]
        val mYear = mcurrentDate[Calendar.YEAR]
        val datePickerDialog = DatePickerDialog(this,
            { datepicker, selectedyear, selectedmonth, selectedday -> //month = month + 1;
                val newDate = Calendar.getInstance()
                newDate[selectedyear, selectedmonth] = selectedday
                val sdf = SimpleDateFormat("dd-MM-yyyy")
                val dateSelected = sdf.format(newDate.time)
                dateTV.setText(dateSelected)
                recordDate = Utility.changeDateFormat("dd-MM-yyyy", "yyyy-MM-dd", dateTV.text.toString())
                getStockFromApi(recordDate)

                Log.e("dob", dateSelected)

            //dobET.setText(dob)
            }, mYear, mMonth, mDay
        )
        datePickerDialog.show()
    }



    private fun calculateDate(offset : Int, date : Date) : String {

        val calendar = Calendar.getInstance();
        calendar.time = date
        calendar.add(Calendar.DAY_OF_MONTH, offset)
        val dateFormat = SimpleDateFormat("dd-MM-yyyy");
        return dateFormat.format(calendar.getTime());

    }

    private fun getStockFromApi(date : String) {

        recordsList.clear()
        totalQty = 0
        totalAmt = 0

        val pd = ProgressDialog(this)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()

        val url: String = Constants.getTodaySaleReportUrl
        Log.e("URL", url)
        val stringRequest: StringRequest =
            @SuppressLint("SetTextI18n")
            object : StringRequest(
                Method.POST,
                url,
                Response.Listener { result ->
                    Log.e("Result ", "$result..")
                    if (result != null) {
                        pd.dismiss()
                        try {
                            val json = JSONObject(result)
                            if (json.getString("success") == "1") {

                                val recordsJson = json.getJSONArray("records")

                                for (i in 0 until recordsJson.length()) {

                                    val itemJson = recordsJson.getJSONObject(i);
                                    val saleDetailList = ArrayList<SaleRecordDetail>()

                                    for (j in 0 until itemJson.getJSONArray("records").length()) {

                                        val detailJson = itemJson.getJSONArray("records").getJSONObject(j)

                                        val saleDetails = SaleRecordDetail(
                                            detailJson.getString("transaction_id"),
                                            detailJson.getString("sale_id"),
                                            detailJson.getString("customer_name"),
                                            detailJson.getString("qty_sold"),
                                            date
                                        )
                                        saleDetailList.add(saleDetails)
                                    }

                                    val records = SaleRecords (
                                        itemJson.getString("product_id"),
                                        itemJson.getString("product_name"),
                                        itemJson.getString("total_qty_sold"),
                                        itemJson.getString("product_rate"),
                                        saleDetailList
                                    )

                                    totalQty += itemJson.getString("total_qty_sold").toInt()
                                    totalAmt += (itemJson.getString("total_qty_sold").toInt() * itemJson.getString("product_rate").toInt())

                                    recordsList.add(records)
                                }



                            } else {
                                Toast.makeText(this,json.getString("message"),
                                    Toast.LENGTH_LONG).show()
                            }
                            adapter.notifyDataSetChanged()
                            totalQtyTV.text = "$totalQty Units"
                            totalAmtTV.text = "Rs. $totalAmt"


                        } catch (e: JSONException) {
                            e.printStackTrace()
                        }
                    } else {
                        pd.dismiss()
                        Toast.makeText(this, R.string.noInternetMsg, Toast.LENGTH_LONG).show()
                    }
                },
                Response.ErrorListener { volleyError ->
                    pd.dismiss()
                    Toast.makeText(this, R.string.slowInternetMsg, Toast.LENGTH_LONG).show()
                    Log.e("Volley Error", volleyError.toString())
                }) {

                override fun getParams(): Map<String, String?>? {
                    val params = HashMap<String, String>()
                    params.put("date", date);
                    Log.e("SALE REP. PARAMS", params.toString())
                    return params
                }

            }

        //Creating a Request Queue
        val requestQueue = Volley.newRequestQueue(this)
        //Adding request to the queue
        stringRequest.retryPolicy = object : RetryPolicy {
            override fun getCurrentTimeout(): Int {
                return Constants.apiTimeOut
            }

            override fun getCurrentRetryCount(): Int {
                return 0
            }

            @Throws(VolleyError::class)
            override fun retry(error: VolleyError) {
            }
        }
        requestQueue.add(stringRequest)

    }


}