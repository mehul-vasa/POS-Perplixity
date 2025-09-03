package com.pelisoft.reports

import android.annotation.SuppressLint
import android.app.ProgressDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.app.ActivityCompat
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
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.element.Table
import com.itextpdf.layout.property.TextAlignment
import com.itextpdf.layout.property.UnitValue
import com.pelisoft.BaseActivity
import com.pelisoft.BuildConfig
import com.pelisoft.R
import com.pelisoft.adapters.YearlySaleReportAdapter
import com.pelisoft.models.SaleReportRecords
import com.pelisoft.models.YearlySaleRecords
import com.pelisoft.models.YearlySaleReportRecords
import com.pelisoft.utils.AxisValueFormatter
import com.pelisoft.utils.Constants
import com.pelisoft.utils.Utility
import org.json.JSONException
import org.json.JSONObject
import java.io.File
import java.time.LocalDate
import kotlin.math.roundToInt

class YearlyReportActivity : BaseActivity() {


    private lateinit var chart : LineChart

    private lateinit var adapter: YearlySaleReportAdapter

    val yearlySaleList = ArrayList<YearlySaleRecords>()

    private val PERMISSION_REQUEST_CODE = 200
    private val PERMISSION_MANAGE_REQUEST_CODE = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setView(R.layout.activity_yearly_report, resources.getString(R.string.yearlySaleReport))

        chart = findViewById(R.id.saleChart)
        val recyclerView = findViewById<RecyclerView>(R.id.saleReport_detailList)

        setLineChart()

        val apiParam = HashMap<String, String>()

        apiParam["asd"] = "";

        getDashboardDataApi(apiParam)

        recyclerView.layoutManager = LinearLayoutManager(this);
        recyclerView.setHasFixedSize(true)
        adapter = YearlySaleReportAdapter(this, yearlySaleList);
        recyclerView.adapter = adapter


        pdfBtn.visibility = View.VISIBLE
        pdfBtn.setOnClickListener {

            checkAndRequestPermissions()

        }

    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun generatePdf(data: List<YearlySaleRecords>) {

        val pd = ProgressDialog(this)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()

        val path = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), resources.getString(
            R.string.app_name
        ))
        val fileName = LocalDate.now().toString() + "-YearlySalesReport.pdf"
        val file = File(path, fileName)
        if (!path.exists()) {
            path.mkdirs()  // Create the directory
        }
        val pdfWriter = PdfWriter(file)
        val pdfDocument = PdfDocument(pdfWriter)
        val document = Document(pdfDocument)

        // Define font
//        val font: PdfFont = PdfFontFactory.createFont(PdfFontConstants.HELVETICA_BOLD, PdfEncodings.IDENTITY_H)
//        document.setFont(font)

        // Add title
        document.add(
            Paragraph("Yearly Sales Report")
                .setTextAlignment(TextAlignment.CENTER)
                .setFontSize(24f))

        // Create table with columns
        val table = Table(floatArrayOf(1f, 5f, 2f, 2f))
        table.setWidth(UnitValue.createPercentValue(100f))

        table.addHeaderCell("S. No.")
        table.addHeaderCell("Month")
        table.addHeaderCell("Current Year")
        table.addHeaderCell("Previous Year")

        // Add data to table
        var serialNo = 1
        for (product in data) {
            table.addCell(serialNo.toString())
            table.addCell(product.month)
            table.addCell(product.currentYear.qty + " / " + product.currentYear.amount)
            table.addCell(product.previousYear.qty + " / " + product.previousYear.amount)
            serialNo++
        }

        document.add(table)
        // Close document
        pd.dismiss()
        document.close()
        Utility.openFile(file, this)
    }


    private fun setLineChart() {

        chart.setBackgroundColor(Color.WHITE)
        chart.description.isEnabled = true
        chart.setTouchEnabled(true)
        chart.setDrawGridBackground(false)
        chart.xAxis.setDrawGridLines(false);
        chart.axisLeft.setDrawGridLines(false);
        chart.axisRight.setDrawGridLines(false);
//        val mv = MyMarkerView(
//            this,
//            R.layout.custom_marker_view
//        )
//        mv.chartView = chart
//        chart.marker = mv
        chart.isDragEnabled = true
        chart.setScaleEnabled(true)
        chart.setPinchZoom(true)

        chart.axisLeft.isEnabled = false
        chart.axisRight.isEnabled = false

    }

    private fun populateChart(data: ArrayList<YearlySaleRecords>) {

        val xValue = ArrayList<String>()

        val currentEntry = ArrayList<Entry>()
        val previousEntry = ArrayList<Entry>()

        for (i in 0 until data.size) {
            val record = data[i]
            xValue.add(record.month.substring(0, 3))
            currentEntry.add(Entry(i.toFloat(), record.currentYear.qty.toFloat()))
            previousEntry.add(Entry(i.toFloat(), record.previousYear.qty.toFloat()))
        }

        val xAxis: XAxis = chart.getXAxis()
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM)
        xAxis.setDrawGridLines(false)
        xAxis.valueFormatter = AxisValueFormatter(xValue);

        val saleLineDataSet = LineDataSet(currentEntry, "Current Year");
        saleLineDataSet.setColor(resources.getColor(R.color.graph1))
        saleLineDataSet.lineWidth = 3.0f
        saleLineDataSet.valueFormatter = AxisValueFormatter(xValue)

        val purchaseLineDataSet = LineDataSet(previousEntry, "Previous Year");
        purchaseLineDataSet.setColor(resources.getColor(R.color.graph2))
        purchaseLineDataSet.lineWidth = 3.0f
        purchaseLineDataSet.valueFormatter = AxisValueFormatter(xValue)

        val dataSets = java.util.ArrayList<ILineDataSet>()
        dataSets.add(saleLineDataSet) // add the data sets
        dataSets.add(purchaseLineDataSet) // add the data sets

        val dataS = LineData(dataSets)

        chart.data = dataS
        chart.animateXY(2000, 2000)

    }

    private fun getDashboardDataApi(apiParam: HashMap<String, String>) {

        val pd = ProgressDialog(this)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()

        val url: String = Constants.getYearlySaleReportUrl
        Log.e("URL", url)
        val stringRequest: StringRequest =
            @SuppressLint("SetTextI18n")
            @RequiresApi(Build.VERSION_CODES.N)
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

//

                                val currentYear = HashMap<String, YearlySaleReportRecords>();
                                val previousYear = HashMap<String, YearlySaleReportRecords>();

                                val currentYearJson = json.getJSONObject("tableData").getJSONArray("currentYear")

                                for (i in 0 until currentYearJson.length()) {

                                    val item = currentYearJson.getJSONObject(i)

                                    val details = item.getJSONArray("details")

                                    val detailsList = ArrayList<SaleReportRecords>()

                                    for (j in 0 until details.length()) {

                                        val detailItem = details.getJSONObject(j)

                                        val percentage = ((detailItem.getString("total_qty_sold")
                                            .toDouble() / item.getString("totalSaleQty").toDouble()) * 100).roundToInt()

                                        val cartItem = SaleReportRecords(
                                            detailItem.getString("product_id"),
                                            detailItem.getString("product_name"),
                                            detailItem.getString("total_qty_sold"),
                                            detailItem.getString("sale_price"),
                                            percentage
                                        )
                                        detailsList.add(cartItem)
                                    }

                                    val records = YearlySaleReportRecords (
                                        item.getString("month"),
                                        item.getString("totalSaleQty"),
                                        item.getString("totalSaleAmt"),
                                        detailsList
                                    )
                                    currentYear[item.getString("month")] = records

                                }

                                val previousYearJson = json.getJSONObject("tableData").getJSONArray("previousYear")

                                for (i in 0 until previousYearJson.length()) {

                                    val item = previousYearJson.getJSONObject(i)

                                    val details = item.getJSONArray("details")

                                    val detailsList = ArrayList<SaleReportRecords>()

                                    for (j in 0 until details.length()) {

                                        val detailItem = details.getJSONObject(j)

                                        val percentage = ((detailItem.getString("total_qty_sold")
                                            .toDouble() / item.getString("totalSaleQty").toDouble()) * 100).roundToInt()

                                        val cartItem = SaleReportRecords(
                                            detailItem.getString("product_id"),
                                            detailItem.getString("product_name"),
                                            detailItem.getString("total_qty_sold"),
                                            detailItem.getString("sale_price"),
                                            percentage
                                        )
                                        detailsList.add(cartItem)
                                    }

                                    val records = YearlySaleReportRecords (
                                        item.getString("month"),
                                        item.getString("totalSaleQty"),
                                        item.getString("totalSaleAmt"),
                                        detailsList
                                    )

                                    previousYear[item.getString("month")] = records

                                }

                                for (month in Constants.months) {
                                    val currentData: YearlySaleReportRecords =
                                        currentYear.getOrDefault(month, YearlySaleReportRecords(month, "0", "0", ArrayList<SaleReportRecords>()))

                                    val previousData: YearlySaleReportRecords =
                                        previousYear.getOrDefault(month, YearlySaleReportRecords(month, "0", "0", ArrayList<SaleReportRecords>()))

                                    val yearlySale = YearlySaleRecords(month, currentData, previousData)

                                    yearlySaleList.add(yearlySale)
                                }

                                populateChart(yearlySaleList)

//                                populatePieChart(tableJson)
                                adapter.notifyDataSetChanged()
                            } else {
                                Toast.makeText(this,json.getString("message"),
                                    Toast.LENGTH_LONG).show()
                            }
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
                    Log.e("sale report param", apiParam.toString())
                    return apiParam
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

    private fun requestManageExternalStorage() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!Environment.isExternalStorageManager()) {
                val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                intent.addCategory("android.intent.category.DEFAULT")
                intent.data = Uri.parse("package:${BuildConfig.APPLICATION_ID}")
                startActivityForResult(intent, PERMISSION_MANAGE_REQUEST_CODE)
            }
        }
    }


    private fun checkAndRequestPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!hasManageExternalStoragePermission()) {
                requestManageExternalStorage()
            } else {
                // Permissions already granted
                Log.e("asd", "already granted")
                generatePdf(yearlySaleList)
            }
        } else {
            // For devices running Android 10 or below
            Log.e("asd", "Android 10 or below")

            ActivityCompat.requestPermissions(this, Constants.permissionsRequired, PERMISSION_REQUEST_CODE)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                // All permissions granted
                Log.e("asd", "granted")
                generatePdf(yearlySaleList)
            } else {
                // Permissions denied
                Toast.makeText(this, "Permission Denied", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun hasManageExternalStoragePermission(): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && Environment.isExternalStorageManager()
    }


}