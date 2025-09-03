package com.pelisoft

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pelisoft.utils.DatabaseHelper

open class

BaseActivity : AppCompatActivity() {

//    protected var frame : FrameLayout? = null
    lateinit var frame : FrameLayout
    lateinit var titleTV : TextView
    lateinit var dateLay : LinearLayout
    lateinit var dateTV : TextView
    lateinit var nextDateBtn : ImageView
    lateinit var previousDateBtn : ImageView


    lateinit var backBtn : ImageView
    lateinit var logoutBtn : ImageView
    lateinit var settingsBtn : ImageView

    lateinit var currentFilterTV : TextView
    lateinit var addBtn : ImageView
    lateinit var pdfBtn : ImageView
    lateinit var printBtn : ImageView
    lateinit var editBtn : ImageView
    lateinit var syncBtn : LinearLayout

    lateinit var dbHelper : DatabaseHelper

    //SALE
    lateinit var menuBtn : LinearLayout
    lateinit var searchBtn : ImageView
    lateinit var calendarBtn : ImageView
    lateinit var quickSaleBtn : ImageView
    lateinit var externalBarcodeSwitch : ImageView
    //SALE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_base)

        frame = findViewById(R.id.baseActivity_frame)
        titleTV = findViewById(R.id.baseActivity_titleTV)

        dateLay = findViewById(R.id.baseActivity_dateLay)
        dateTV = findViewById(R.id.baseActivity_dateTV)
        nextDateBtn = findViewById(R.id.baseActivity_nextDateBtn)
        previousDateBtn = findViewById(R.id.baseActivity_previousDateBtn)


        backBtn = findViewById(R.id.baseActivity_backBtn)
        logoutBtn = findViewById(R.id.baseActivity_logoutBtn)
        settingsBtn = findViewById(R.id.baseActivity_settingsBtn)
        currentFilterTV = findViewById(R.id.baseActivity_filterNameTV)
        addBtn = findViewById(R.id.baseActivity_addBtn)
        pdfBtn = findViewById(R.id.baseActivity_pdfBtn)
        printBtn = findViewById(R.id.baseActivity_printBtn)
        editBtn = findViewById(R.id.baseActivity_editBtn)
        syncBtn = findViewById(R.id.baseActivity_syncBtn)

        menuBtn = findViewById(R.id.baseActivity_menuBtn)
        searchBtn = findViewById(R.id.baseActivity_searchBtn)
        calendarBtn = findViewById(R.id.baseActivity_calenderBtn)
        quickSaleBtn = findViewById(R.id.baseActivity_quickSaleBtn)

        externalBarcodeSwitch = findViewById(R.id.baseActivity_barcodeBtn)

        dbHelper = DatabaseHelper(this)

        backBtn.setOnClickListener(View.OnClickListener {
            finish()
        })

    }

    fun setView(layout : Int, title : String) {

        val inflater = this.getSystemService(LAYOUT_INFLATER_SERVICE) as LayoutInflater
        val contentView: View =  inflater.inflate(layout, null, false)
        frame.addView(contentView, 0)
        titleTV.text = title
    }
}