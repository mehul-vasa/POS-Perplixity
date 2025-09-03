package com.pelisoft.utils

import android.app.Activity
import android.app.DatePickerDialog
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Environment
import android.provider.Settings
import android.util.Log
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.FileProvider
import com.pelisoft.BuildConfig
import java.io.File
import java.io.FileOutputStream
import java.math.RoundingMode
import java.text.DateFormat
import java.text.DecimalFormat
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*


object Utility {

    public fun setSharedPreference(context : Context, key : String, value : String) {
        val sharedPreferences: SharedPreferences = context.getSharedPreferences(Constants.preferenceKey ,Context.MODE_PRIVATE)
        val editor: SharedPreferences.Editor =  sharedPreferences.edit()
        editor.putString(key, value)
        editor.apply()
        editor.commit()
    }

    public fun getSharedPreference(context : Context, key : String) : String {
        val sharedPreferences: SharedPreferences = context.getSharedPreferences(Constants.preferenceKey ,Context.MODE_PRIVATE)
        val value = sharedPreferences.getString(key, "");
        return value.toString();
    }

    public fun setSharedPreferenceBool(context : Context, key : String, value : Boolean) {
        val sharedPreferences: SharedPreferences = context.getSharedPreferences(Constants.preferenceKey ,Context.MODE_PRIVATE)
        val editor: SharedPreferences.Editor =  sharedPreferences.edit()
        editor.putBoolean(key, value)
        editor.apply()
        editor.commit()
    }

    public fun getSharedPreferenceBool(context : Context, key : String, default : Boolean) : Boolean {
        val sharedPreferences: SharedPreferences = context.getSharedPreferences(Constants.preferenceKey ,Context.MODE_PRIVATE)
        val value = sharedPreferences.getBoolean(key, default);
        return value;
    }

    public fun setLocale(context: Context, localeName: String) {
        val myLocale = Locale(localeName)
        Locale.setDefault(myLocale)
        val res = context.resources
        val dm = res.displayMetrics
        val conf = res.configuration
        conf.locale = myLocale
        res.updateConfiguration(conf, dm)
        Log.e("Utility Status", "Locale updated to {$localeName}")
    }

    public fun showAlert(context : Context, title : String, message : String): AlertDialog.Builder {

        val builder = AlertDialog.Builder(context)
        //set title for alert dialog
        builder.setTitle(title)
        //set message for alert dialog
        builder.setMessage(message)
        // Create the AlertDialog
        val alertDialog: AlertDialog = builder.create()
        // Set other dialog properties
        alertDialog.setCancelable(false)


        return builder

    }

    public fun parseStringToDate(dateFormat : String, date : String) : Date {
        return SimpleDateFormat(dateFormat).parse(date)
    }

    public fun changeDateFormat(orignalFormat : String, newFormat : String, date : String) : String {

        val formattedDate: String
        var targetFormat: DateFormat
        val originalFormat: DateFormat =
            SimpleDateFormat(orignalFormat, Locale.ENGLISH)
        try {
            targetFormat = SimpleDateFormat(newFormat, Locale.ENGLISH)
        } catch (IAE: IllegalArgumentException) {
            targetFormat = SimpleDateFormat(newFormat, Locale.ENGLISH)
        }

        formattedDate = try {
            val newDate = originalFormat.parse(date)
            targetFormat.format(newDate) // 20120821
        } catch (E: ParseException) {
            ""
        }

        return formattedDate!!

    }

    public fun roundOff (value : Double, pattern : String) : String {

        val df = DecimalFormat(pattern)
        df.roundingMode = RoundingMode.CEILING

        return df.format(value)

    }

    fun hideKeyboard(context: Context, view: View) {
        val imm: InputMethodManager =
            context.getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0)
    }

    fun getDeviceId(contentResolver : ContentResolver): String {
        return Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID)
    }

    fun getDate(format: String) : String {
        val calendar = Calendar.getInstance();
        val dateFormat = SimpleDateFormat(format, Locale.ENGLISH);
        return dateFormat.format(calendar.time);

    }

    fun openFile (file: File, context: Context) {
        // Get the content URI for the file using FileProvider
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${BuildConfig.APPLICATION_ID}.fileprovider",  // Replace with your app's package name
            file
        )

        // Create an intent to open the PDF
        val intent = Intent(Intent.ACTION_VIEW)
        intent.setDataAndType(uri, "application/pdf")
        intent.flags = Intent.FLAG_ACTIVITY_NO_HISTORY
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)

        // Check if there's an app that can handle the intent
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            // Show a message if no app is available to open the PDF
            Toast.makeText(context, "No PDF reader found", Toast.LENGTH_SHORT).show()
        }
    }

    fun replacePlaceholder(template: String, placeholder: String, value: String): String {
        return template.replace(placeholder, value)
    }

    fun showDatePickerDialog(
        context: Context,
        preselectedDate: Calendar? = null,
        onDateSelected: (date : String) -> Unit
    ) {
        // Use the preselected date or default to the current date
        val calendar = preselectedDate ?: Calendar.getInstance()

        // Extract year, month, and day
        val day = calendar[Calendar.DAY_OF_MONTH]
        val month = calendar[Calendar.MONTH]
        val year = calendar[Calendar.YEAR]

        // Create and show the DatePickerDialog
        DatePickerDialog(context, { _, selectedYear, selectedMonth, selectedDay ->

            val newDate = Calendar.getInstance()
            newDate[selectedYear, selectedMonth] = selectedDay
            val sdf = SimpleDateFormat("dd-MM-yyyy")
            val dateSelected = sdf.format(newDate.time)
            Log.e("asd", dateSelected)
            // Pass the selected date to the callback
            onDateSelected(dateSelected)
        }, year, month, day).show()

    }

    fun String.titleCase(): String {
        return this.replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
        }
    }



}