package com.pelisoft.fragments

import android.annotation.SuppressLint
import android.app.Activity
import android.app.Activity.RESULT_OK
import android.app.ProgressDialog
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Response
import com.android.volley.RetryPolicy
import com.android.volley.VolleyError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet
import com.google.android.material.textfield.TextInputEditText
import com.pelisoft.ApprovalsActivity
import com.pelisoft.OrderBookActivity
import com.pelisoft.R
import com.pelisoft.reports.TodaySaleReport
import com.pelisoft.adapters.ApprovalAdapter
import com.pelisoft.adapters.OrdersAdapter
import com.pelisoft.models.Approvals
import com.pelisoft.models.OrdersModel
import com.pelisoft.utils.AxisValueFormatter
import com.pelisoft.utils.Constants
import com.pelisoft.utils.MyMarkerView
import org.json.JSONException
import org.json.JSONObject


class DashboardFragment : androidx.fragment.app.Fragment() {

    private lateinit var monthSaleTV : TextView
    private lateinit var todaySaleTV : TextView
    private lateinit var totalSaleTV : TextView
    private lateinit var todaySaleLay : LinearLayout


    private lateinit var chart : LineChart


    private lateinit var approvalCountTV : TextView
    private lateinit var approvalListView : RecyclerView
    private lateinit var approvalView : CardView
    private lateinit var approvalAdapter: ApprovalAdapter
    private var approvalList = ArrayList<Approvals>();
    private val REQUEST_APPROVAL_REFRESH = 101


    private lateinit var orderCountTV : TextView
    private lateinit var orderListView : RecyclerView
    private lateinit var orderView : CardView
    private lateinit var orderAdapter: OrdersAdapter
    private var orderList = ArrayList<OrdersModel>();
    private val REQUEST_ORDER_REFRESH = 101






    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        getDashboardDataApi()
//        getApprovalDataApi()
//        getOrdersFromApi()
    }

    override fun onResume() {
        super.onResume()
        getDashboardDataApi()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view: View = inflater.inflate(R.layout.fragment_dashboard, container, false)

        monthSaleTV = view.findViewById<TextInputEditText>(R.id.dashboardFragment_monthSaleTV)
        todaySaleTV = view.findViewById<TextInputEditText>(R.id.dashboardFragment_todayTransTV)
        totalSaleTV = view.findViewById<TextInputEditText>(R.id.dashboardFragment_totalSaleTV)

        todaySaleLay = view.findViewById<LinearLayout>(R.id.dashboardFragment_todaySaleLay)

//        graphView = view.findViewById<ValueLineChart>(R.id.dashboardFragment_totalSaleGraph)
        chart = view.findViewById<LineChart>(R.id.chart1)

        approvalCountTV = view.findViewById<TextView>(R.id.dashboardFragment_approvalCountTV)
        approvalListView = view.findViewById<RecyclerView>(R.id.dashboardFragment_approvalList)
        approvalView = view.findViewById<CardView>(R.id.dashboardFragment_approvalView)
        val approvalViewAllBtn = view.findViewById<TextView>(R.id.dashboardFragment_approvalViewBtn);

        orderCountTV = view.findViewById<TextView>(R.id.dashboardFragment_orderCountTV)
        orderListView = view.findViewById<RecyclerView>(R.id.dashboardFragment_orderList)
        orderView = view.findViewById<CardView>(R.id.dashboardFragment_orderView)
        val orderViewAllBtn = view.findViewById<TextView>(R.id.dashboardFragment_orderViewBtn);

        todaySaleLay.setOnClickListener() {
            startActivity(Intent(this.context, TodaySaleReport::class.java))
        }

        approvalListView.layoutManager = LinearLayoutManager(this.context);
        approvalListView.setHasFixedSize(true)
        approvalAdapter = ApprovalAdapter(this, null, approvalList, "fragment");
        approvalListView.adapter = approvalAdapter

        approvalViewAllBtn.setOnClickListener(View.OnClickListener {

            val asd = Intent(this.context, ApprovalsActivity::class.java)
            startActivityForResult(asd, REQUEST_APPROVAL_REFRESH)

        })

        orderListView.layoutManager = LinearLayoutManager(this.context);
        orderListView.setHasFixedSize(true)
        orderAdapter = OrdersAdapter(this.activity as Activity, orderList, "dashboard");
        orderListView.adapter = orderAdapter

        orderViewAllBtn.setOnClickListener(View.OnClickListener {

            val asd = Intent(this.context, OrderBookActivity::class.java)
            startActivityForResult(asd, REQUEST_ORDER_REFRESH)

        })


        //CONFIGURE LINE CHART
        setLineChart();

        return view
    }

    //MPANdroid
    private fun setLineChart() {

        chart.setBackgroundColor(Color.WHITE)
        chart.description.isEnabled = false
        chart.setTouchEnabled(true)
        chart.setDrawGridBackground(false)
        chart.getXAxis().setDrawGridLines(false);
        chart.getAxisLeft().setDrawGridLines(false);
        chart.getAxisRight().setDrawGridLines(false);
        val mv = MyMarkerView(
            this.context,
            R.layout.custom_marker_view
        )
        mv.setChartView(chart)
        chart.marker = mv
        chart.isDragEnabled = true
        chart.setScaleEnabled(true)
        chart.setPinchZoom(true)
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if(resultCode == RESULT_OK) {

            if(requestCode == REQUEST_APPROVAL_REFRESH) {
                refreshApi("approval");
            }
        }
    }

    private fun populateChart(data : JSONObject) {

        val xValue = ArrayList<String>()

        val saleEntry = ArrayList<Entry>()
        val saleRecords = data.getJSONArray("sale")

        for (i in 0 until saleRecords.length()) {
            val record : JSONObject = saleRecords.getJSONObject(i);
            xValue.add(record.getString("month"))
            saleEntry.add(Entry(record.getString("monthIndex").toFloat(), record.getString("value").toFloat()))
        }

        val purchaseEntry = ArrayList<Entry>()
        val purchaseRecords = data.getJSONArray("purchase")

        for (i in 0 until purchaseRecords.length()) {
            val record : JSONObject = purchaseRecords.getJSONObject(i);
            xValue.add(record.getString("month"))
            purchaseEntry.add(Entry(record.getString("monthIndex").toFloat(), record.getString("value").toFloat()))
        }

        val xAxis: XAxis = chart.getXAxis()
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM)
        xAxis.setDrawGridLines(false)
        xAxis.valueFormatter = AxisValueFormatter(xValue);

        val saleLineDataSet = LineDataSet(saleEntry, "Sale");
        saleLineDataSet.setColor(resources.getColor(R.color.colorAccent))
        saleLineDataSet.lineWidth = 3.0f
        saleLineDataSet.valueFormatter = AxisValueFormatter(xValue)

        val purchaseLineDataSet = LineDataSet(purchaseEntry, "Purchase");
        purchaseLineDataSet.setColor(resources.getColor(R.color.colorPrimaryDark))
        purchaseLineDataSet.lineWidth = 3.0f
        purchaseLineDataSet.valueFormatter = AxisValueFormatter(xValue)

        val dataSets = java.util.ArrayList<ILineDataSet>()
        dataSets.add(saleLineDataSet) // add the data sets
        dataSets.add(purchaseLineDataSet) // add the data sets

        val dataS = LineData(dataSets)

        chart.data = dataS
        chart.animateXY(2000, 2000)

    }

    private fun refreshApi(whichApi : String) {

        if(whichApi.equals("approval")) {
            approvalList.clear()
//            getApprovalDataApi()
        } else {
            orderList.clear()
//            getOrdersFromApi()
        }

    }

    private fun getDashboardDataApi() {

        val pd = ProgressDialog(this.context)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()

        val url: String = Constants.getDashboardDataUrl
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

                                monthSaleTV.text = "${resources.getString(R.string.rupee)} ${json.getString("monthSale")}"
                                todaySaleTV.text = "${resources.getString(R.string.rupee)} ${json.getString("daySale")}"
                                totalSaleTV.text = "${resources.getString(R.string.rupee)} ${json.getString("totalSale")}"

                                populateChart(json.getJSONObject("graphData"))

                            } else {
                                Toast.makeText(this.context,json.getString("message"),
                                    Toast.LENGTH_LONG).show()
                            }
                        } catch (e: JSONException) {
                            e.printStackTrace()
                        }
                    } else {
                        pd.dismiss()
                        Toast.makeText(this.context, R.string.noInternetMsg, Toast.LENGTH_LONG).show()
                    }
                },
                Response.ErrorListener { volleyError ->
                    pd.dismiss()
                    Toast.makeText(this.context, R.string.slowInternetMsg, Toast.LENGTH_LONG).show()
                    Log.e("Volley Error", volleyError.toString())
                }) {

                override fun getParams(): Map<String, String?>? {
                    val params = HashMap<String, String>()
                    return params
                }

            }

        //Creating a Request Queue
        val requestQueue = Volley.newRequestQueue(this.context)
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



//    private fun getApprovalDataApi() {
//
//        val pd = ProgressDialog(this.context)
//        pd.setMessage("Loading")
//        pd.setCancelable(false)
//        pd.show()
//
//        val url: String = Constants.getApprovalsUrl
//        Log.e("URL", url)
//        val stringRequest: StringRequest =
//            object : StringRequest(
//                Method.POST,
//                url,
//                Response.Listener { result ->
//                    Log.e("Result ", "$result..")
//                    if (result != null) {
//                        pd.dismiss()
//                        try {
//                            val json = JSONObject(result)
//                            if (json.getString("success") == "1") {
//
//                                val recordsArray = json.getJSONArray("records")
//                                approvalCountTV.text = json.getString("count");
//
//                                var limit = 0
//
//                                if(recordsArray.length() > 2 ) {
//                                    limit = 2
//                                } else {
//                                    limit = recordsArray.length()
//                                }
//
//                                for (i in 0 until limit) {
//
//                                    val recordJson = recordsArray.getJSONObject(i);
//
//                                    val customer = Customers(recordJson.getString("customer_id"),
//                                        recordJson.getString("customer_name"),
//                                        recordJson.getString("customer_contact")
//                                    )
//
//                                    var records = Approvals(recordJson.getString("sale_id"),
//                                        recordJson.getString("product_code"),
//                                        recordJson.getString("stockId"),
//                                        recordJson.getString("productWeight"),
//                                        customer
//                                    )
//                                    approvalList.add(records)
//                                }
//                                approvalAdapter.notifyDataSetChanged()
//
//                            } else {
//                                approvalView.visibility = View.GONE
//                            }
//                        } catch (e: JSONException) {
//                            e.printStackTrace()
//                        }
//                    } else {
//                        pd.dismiss()
//                        Toast.makeText(this.context, R.string.noInternetMsg, Toast.LENGTH_LONG).show()
//                    }
//                },
//                Response.ErrorListener { volleyError ->
//                    pd.dismiss()
//                    Toast.makeText(this.context, R.string.slowInternetMsg, Toast.LENGTH_LONG).show()
//                    Log.e("Volley Error", volleyError.toString())
//                }) {
//
//                override fun getParams(): Map<String, String?>? {
//                    val params = HashMap<String, String>()
//                    return params
//                }
//
//            }
//
//        //Creating a Request Queue
//        val requestQueue = Volley.newRequestQueue(this.context)
//        //Adding request to the queue
//        stringRequest.retryPolicy = object : RetryPolicy {
//            override fun getCurrentTimeout(): Int {
//                return Constants.apiTimeOut
//            }
//
//            override fun getCurrentRetryCount(): Int {
//                return 0
//            }
//
//            @Throws(VolleyError::class)
//            override fun retry(error: VolleyError) {
//            }
//        }
//        requestQueue.add(stringRequest)
//    }
//
//    private fun getOrdersFromApi() {
//
//        val pd = ProgressDialog(this.context)
//        pd.setMessage("Loading")
//        pd.setCancelable(false)
//        pd.show()
//
//        val url: String = Constants.getOrdersListUrl
//        Log.e("URL", url)
//        val stringRequest: StringRequest =
//            object : StringRequest(
//                Method.POST,
//                url,
//                Response.Listener { result ->
//                    Log.e("Result ", "$result..")
//                    if (result != null) {
//                        pd.dismiss()
//                        try {
//                            val json = JSONObject(result)
//
//                            if (json.getString("success") == "1") {
//
//                                val recordsJson = json.getJSONArray("orders")
//
//                                orderCountTV.text = json.getString("count");
//
//                                var limit = 0
//
//                                if(recordsJson.length() > 2 ) {
//                                    limit = 1
//                                } else {
//                                    limit = recordsJson.length()
//                                }
//
//                                for (i in 0 until limit ) {
//
//                                    val json = recordsJson.getJSONObject(i);
//                                    val customerJson = json.getJSONObject("customer")
//
//                                    val customers = Customers (
//                                        customerJson.getString("customer_id"),
//                                        customerJson.getString("customer_name"),
//                                        customerJson.getString("customer_contact")
//                                    )
//
//                                    val records = OrdersModel (
//                                        json.getString("order_id"),
//                                        json.getString("order_title"),
//                                        json.getString("order_details"),
//                                        json.getString("delivery_date"),
//                                        json.getString("order_date"),
//                                        json.getString("order_status"),
//                                        customers
//                                    )
//                                    orderList.add(records)
//                                }
//                                orderAdapter.notifyDataSetChanged()
//                            } else {
//                                orderView.visibility = View.GONE
//                            }
//                        } catch (e: JSONException) {
//                            e.printStackTrace()
//                        }
//                    } else {
//                        pd.dismiss()
//                        Toast.makeText(this.context, R.string.noInternetMsg, Toast.LENGTH_LONG).show()
//                    }
//                },
//                Response.ErrorListener { volleyError ->
//                    pd.dismiss()
//                    Toast.makeText(this.context, R.string.slowInternetMsg, Toast.LENGTH_LONG).show()
//                    Log.e("Volley Error", volleyError.toString())
//                }) {
//
//                override fun getParams(): Map<String, String?>? {
//                    val params = java.util.HashMap<String, String>()
//                    params["type"] = "'pending','processing'"
//                    return params
//                }
//
//            }
//
//        //Creating a Request Queue
//        val requestQueue = Volley.newRequestQueue(this.context)
//        //Adding request to the queue
//        stringRequest.retryPolicy = object : RetryPolicy {
//            override fun getCurrentTimeout(): Int {
//                return Constants.apiTimeOut
//            }
//
//            override fun getCurrentRetryCount(): Int {
//                return 0
//            }
//
//            @Throws(VolleyError::class)
//            override fun retry(error: VolleyError) {
//            }
//        }
//        requestQueue.add(stringRequest)
//
//    }

}