package com.pelisoft.reports

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.app.DatePickerDialog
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
import android.widget.Button
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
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
import com.github.mikephil.charting.animation.Easing
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.PercentFormatter
import com.github.mikephil.charting.highlight.Highlight
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet
import com.github.mikephil.charting.listener.OnChartValueSelectedListener
import com.github.mikephil.charting.utils.ColorTemplate
import com.google.android.material.textfield.TextInputEditText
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
import com.pelisoft.adapters.SaleReportAdapter
import com.pelisoft.models.PrintReport
import com.pelisoft.models.SaleReportRecords
import com.pelisoft.utils.Constants
import com.pelisoft.utils.PrinterManager
import com.pelisoft.utils.Utility
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt


class SaleReport : BaseActivity() {

    private lateinit var filterDateTV : TextView
    private lateinit var amountTV : TextView

    private lateinit var chart : LineChart
    private lateinit var saleDetailChart : PieChart

    private lateinit var adapter: SaleReportAdapter

    private var tableList = ArrayList<SaleReportRecords>();

    private val PERMISSION_REQUEST_CODE = 200
    private val PERMISSION_MANAGE_REQUEST_CODE = 100

    private var reportDuration = ""

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setView(R.layout.activity_sale_report, resources.getString(R.string.saleReport))

        val filterOptions = findViewById<RadioGroup>(R.id.saleReport_filter_rg)
        val weekRB = findViewById<RadioButton>(R.id.saleReport_filter_weekRB)

        filterDateTV = findViewById(R.id.saleReport_dateTV)
        amountTV = findViewById(R.id.saleReport_amountTV)

        chart = findViewById(R.id.saleChart)
        val recyclerView = findViewById<RecyclerView>(R.id.saleReport_detailList)
        val saleDetailSwitch = findViewById<RadioGroup>(R.id.saleReport_detailSwitch)

        val saleDetailTable = findViewById<LinearLayout>(R.id.saleReport_detail_listView)
        saleDetailChart = findViewById(R.id.saleReport_detailChart)


        setLineChart()
        setupPieChart()

        var apiParam = getDate("week")
        weekRB.isChecked = true

        getDashboardDataApi(apiParam)

        recyclerView.layoutManager = LinearLayoutManager(this);
        recyclerView.setHasFixedSize(true)
        adapter = SaleReportAdapter(this, tableList, ArrayList());
        recyclerView.adapter = adapter

        saleDetailSwitch.setOnCheckedChangeListener { group, checkedId ->
            if(checkedId == R.id.saleReport_tableBtn) {
                saleDetailChart.visibility = View.GONE
                saleDetailTable.visibility = View.VISIBLE
            } else {
                saleDetailChart.visibility = View.VISIBLE
                saleDetailTable.visibility = View.GONE
            }
        }

        filterOptions.setOnCheckedChangeListener { group, checkedId ->

            when (checkedId) {
                R.id.saleReport_filter_weekRB -> {
                    apiParam = getDate("week")
                    getDashboardDataApi(apiParam)
                }

                R.id.saleReport_filter_MonthRB -> {
                    apiParam = getDate("month")
                    getDashboardDataApi(apiParam)
                }

                R.id.saleReport_filter_threeMonthRB ->{
                    apiParam = getDate("three-month")
                    getDashboardDataApi(apiParam)
                }

                R.id.saleReport_filter_sixMonthRB -> {
                    apiParam = getDate("six-month")
                    getDashboardDataApi(apiParam)
                }

                R.id.saleReport_filter_customRB -> {
                    openDatePicker()
                }
            }
        }

        pdfBtn.visibility = View.VISIBLE
        pdfBtn.setOnClickListener {
            checkAndRequestPermissions()
        }

        printBtn.visibility = View.VISIBLE
        printBtn.setOnClickListener {
            if (PrinterManager.connectPrinter(this)) {

                val report = PrintReport("Sale Report",
                                        reportDuration,
                                        tableList
                    )


                PrinterManager.printReport(this, report)
            } else {
                Toast.makeText(this, "Failed to connect to printer", Toast.LENGTH_SHORT).show()
            }
        }

    }


    @RequiresApi(Build.VERSION_CODES.O)
    fun generatePdf(data: List<SaleReportRecords>) {

        val pd = ProgressDialog(this)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()

        val path = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), resources.getString(
            R.string.app_name
        ))
        val fileName = LocalDate.now().toString() + "-SalesReport.pdf"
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
            Paragraph("Sales Report")
            .setTextAlignment(TextAlignment.CENTER)
            .setFontSize(24f)
        )

        document.add(
            Paragraph(reportDuration)
                .setTextAlignment(TextAlignment.CENTER)
                .setFontSize(18f)
        )

        // Create table with columns
        val table = Table(floatArrayOf(1f, 5f, 2f, 2f))
        table.setWidth(UnitValue.createPercentValue(100f))

        table.addHeaderCell("S. No.")
        table.addHeaderCell("Product Name")
        table.addHeaderCell("Amount")
        table.addHeaderCell("Quantity")

        // Add data to table
        var serialNo = 1
        for (product in data) {
            table.addCell(serialNo.toString())
            table.addCell(product.productName)
            table.addCell(product.amount)
            table.addCell(product.quantitySold + " (" + product.percentage + "%)")
            serialNo++
        }

        document.add(table)

        // Close document
        document.close()
        pd.dismiss()
        Utility.openFile(file, this)

    }

    private fun openDatePicker() {

        val builder = AlertDialog.Builder(this, R.style.CustomAlertDialog).create()
        val view = layoutInflater.inflate(R.layout.alert_date_picker,null)

        var startDate = ""
        var endDate = ""

        val startDateTV = view.findViewById<TextInputEditText>(R.id.datePickerAlert_startDateTV)
        val endDateTV = view.findViewById<TextInputEditText>(R.id.datePickerAlert_endDateTV)


        startDateTV.setOnFocusChangeListener { v, hasFocus ->
            if (hasFocus) {
                startDateTV.clearFocus()
                showDatePicker { year, month, day ->
                    val selectedDate = Calendar.getInstance().apply {
                        set(year, month, day)
                    }.time
                    startDate = formatDate(selectedDate)
                    startDateTV.setText(startDate)
                }

            }
        }

        endDateTV.setOnFocusChangeListener { v, hasFocus ->
            if (hasFocus) {
                endDateTV.clearFocus()
                showDatePicker { year, month, day ->
                    val selectedDate = Calendar.getInstance().apply {
                        set(year, month, day)
                    }.time
                    endDate = formatDate(selectedDate)
                    endDateTV.setText(endDate)
                }

            }
        }

        val  button = view.findViewById<Button>(R.id.datePickerAlert_submitBtn)
        builder.setView(view)
        button.setOnClickListener {

            filterDateTV.text = Utility.changeDateFormat("yyyy-MM-dd", "dd MMM", startDate) + " - " + Utility.changeDateFormat("yyyy-MM-dd", "dd MMM", endDate)

            val apiParam = HashMap<String, String>()
            apiParam["startDate"] = startDate
            apiParam["endDate"] = endDate

            getDashboardDataApi(apiParam)

            builder.dismiss()
            startDateTV.setText("")
            endDateTV.setText("")
            startDate = ""
            endDate = ""

        }
        builder.setCanceledOnTouchOutside(false)
        builder.show()


    }

    private fun formatDate(date: Date): String {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return format.format(date)
    }

    private fun showDatePicker(onDateSet: (year: Int, month: Int, day: Int) -> Unit) {

        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                onDateSet(selectedYear, selectedMonth, selectedDay)
            },
            year, month, day
        )
        val datePicker = datePickerDialog.datePicker
        datePicker.maxDate = calendar.timeInMillis
        datePickerDialog.show()
    }

    @SuppressLint("SetTextI18n")
    @RequiresApi(Build.VERSION_CODES.O)
    private fun getDate(s: String): java.util.HashMap<String, String> {

        val currentDate = LocalDate.now()
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        var startDate = "";
        val endDate = currentDate.format(formatter)

        when (s) {

            "week" -> startDate = currentDate.minus(1, ChronoUnit.WEEKS).format(formatter)

            "month" -> startDate = currentDate.minus(1, ChronoUnit.MONTHS).format(formatter)

            "three-month" -> startDate = currentDate.minus(3, ChronoUnit.MONTHS).format(formatter)

            "six-month" -> startDate = currentDate.minus(6, ChronoUnit.MONTHS).format(formatter)

        }
        val param = HashMap<String, String>()
        param["startDate"] = startDate
        param["endDate"] = endDate

        filterDateTV.text = Utility.changeDateFormat("yyyy-MM-dd", "dd MMM", startDate) + " - " + Utility.changeDateFormat("yyyy-MM-dd", "dd MMM", endDate)

        return param

    }

    private fun setupPieChart() {

        saleDetailChart.setUsePercentValues(true)
        saleDetailChart.setExtraOffsets(5f, 10f, 5f, 5f)

        saleDetailChart.dragDecelerationFrictionCoef = 0.95f

        saleDetailChart.rotationAngle = 0F
        saleDetailChart.isRotationEnabled = true
        saleDetailChart.isHighlightPerTapEnabled = true
        saleDetailChart.animateY(1400, Easing.EaseInOutQuad)
        saleDetailChart.setDrawEntryLabels(false)


//        saleDetailChart.isDrawHoleEnabled = true;
//        saleDetailChart.holeRadius = 40f; // Set the size of the hole
//        saleDetailChart.transparentCircleRadius = 45f;
//        saleDetailChart.centerText = "Sales"; // Set center text
//        saleDetailChart.setCenterTextSize(22f); // Set center text size

        saleDetailChart.setEntryLabelTextSize(12f); // Set entry label size
        saleDetailChart.setEntryLabelColor(Color.BLACK); // Set entry label color
        saleDetailChart.legend.isEnabled = true; // Enable legend
        saleDetailChart.legend.textColor = Color.BLACK; // Set legend text color
        saleDetailChart.legend.textSize = 14f; // Set legend text size
        saleDetailChart.legend.isWordWrapEnabled = true; // Enable word wrap for legend


        saleDetailChart.setOnChartValueSelectedListener(object : OnChartValueSelectedListener {
            override fun onValueSelected(e: Entry?, h: Highlight?) {
                e?.let {
                    // Show the entry label in a Toast message
                    val entry = e as PieEntry
                    Toast.makeText(this@SaleReport, "${entry.label}: ${entry.value.toInt()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onNothingSelected() {
                // Do something when nothing is selected, if needed
            }
        })

    }

    private fun populatePieChart(tableJson: JSONArray) {
        val pieEntries = ArrayList<PieEntry>()
        val label = "Product"


        for (i in 0 until tableJson.length()) {
            val tableItem = tableJson.getJSONObject(i)
            pieEntries.add(PieEntry(tableItem.getString("total_qty_sold").toFloat(), tableItem.getString("product_name")))
        }

        val pieDataSet = PieDataSet(pieEntries, label)
        pieDataSet.valueTextSize = 12f
        pieDataSet.colors = ColorTemplate.MATERIAL_COLORS.toList()
        pieDataSet.sliceSpace = 3f; // Set space between slices
        pieDataSet.selectionShift = 5f; // Shift highlighted slices outward
        pieDataSet.valueFormatter = PercentFormatter(saleDetailChart)

        val pieData = PieData(pieDataSet)
        pieData.setDrawValues(false)

        saleDetailChart.data = pieData
        saleDetailChart.invalidate()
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

    private fun populateChart(data: JSONArray) {

        val xValue = ArrayList<String>()

        val saleEntry = ArrayList<Entry>()

        for (i in 0 until data.length()) {
            val record : JSONObject = data.getJSONObject(i);
            Log.e(record.getString("name"), record.getString("index"))
            xValue.add(record.getString("name"))
            saleEntry.add(Entry(record.getString("index").toFloat(), record.getString("value").toFloat()))
        }

        val xAxis: XAxis = chart.xAxis
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.setDrawGridLines(false)
//        xAxis.labelRotationAngle = 45f
        xAxis.valueFormatter = IndexAxisValueFormatter(xValue);

        val saleLineDataSet = LineDataSet(saleEntry, "Sale");
        saleLineDataSet.mode = LineDataSet.Mode.CUBIC_BEZIER
        saleLineDataSet.cubicIntensity = 0.2f;
        saleLineDataSet.color = resources.getColor(R.color.colorAccent)
        saleLineDataSet.lineWidth = 3.0f
        saleLineDataSet.valueFormatter = IndexAxisValueFormatter(xValue)

        val dataSets = java.util.ArrayList<ILineDataSet>()
        dataSets.add(saleLineDataSet) // add the data sets

        val dataS = LineData(dataSets)

        chart.data = dataS
        chart.animateXY(2000, 2000)

    }

    private fun getDashboardDataApi(apiParam: HashMap<String, String>) {

        reportDuration = "${Utility.changeDateFormat(Constants.serverDateFormat, Constants.normalDateFormat, apiParam["startDate"].toString())} TO " +
                "${Utility.changeDateFormat(Constants.serverDateFormat, Constants.normalDateFormat, apiParam["endDate"].toString())} "

        val pd = ProgressDialog(this)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()

        val url: String = Constants.getSaleReportUrl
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
                            tableList.clear()
                            val json = JSONObject(result)
                            if (json.getString("success") == "1") {

                                populateChart(json.getJSONArray("graphData"))

                                val tableJson = json.getJSONArray("tableData")

                                val totalUnits = json.getString("totalUnit").toInt()

                                for (i in 0 until tableJson.length()) {

                                    val itemJson = tableJson.getJSONObject(i)


                                    val percentage = ((itemJson.getString("total_qty_sold")
                                        .toDouble() / totalUnits.toDouble()) * 100).roundToInt()

                                    val records = SaleReportRecords (
                                        "",
                                        itemJson.getString("product_name"),
                                        itemJson.getString("total_qty_sold"),
                                        itemJson.getString("amount"),
                                        percentage
                                    )
//                                    totalQty += itemJson.getString("total_qty_sold").toInt()
//                                    totalAmt += (itemJson.getString("total_qty_sold").toInt() * itemJson.getString("product_rate").toInt())
                                    tableList.add(records)
                                }
                                amountTV.text = resources.getString(R.string.rupee) + json.getString("totalAmt") + " / " + totalUnits + "Units"
                                populatePieChart(tableJson)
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
                generatePdf(tableList)
            }
        } else {
            // For devices running Android 10 or below
            Log.e("asd", "Android 10 or below")

            ActivityCompat.requestPermissions(this, Constants.permissionsRequired, PERMISSION_REQUEST_CODE)
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                // All permissions granted
                Log.e("asd", "granted")
                generatePdf(tableList)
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