package com.pelisoft.utils

import android.util.Log
import com.github.mikephil.charting.components.AxisBase
import com.github.mikephil.charting.formatter.ValueFormatter

//class AxisValueFormatter : ValueFormatter() {
//
////    override fun getAxisLabel(value: Float, axis: AxisBase?): String {
////        val ret = Constants.months.getOrNull(value.toInt()) ?: value.toString()
////        return ret.substring(0,3)
////    }
//
//}

class AxisValueFormatter(private val xValue: ArrayList<String>) : ValueFormatter() {
    override fun getFormattedValue(value: Float, axis: AxisBase?): String {
        return xValue[value.toInt()]
    }

    override fun getAxisLabel(value: Float, axis: AxisBase?): String {
        return xValue.getOrNull(Math.round(value)) ?: value.toString()
    }

}