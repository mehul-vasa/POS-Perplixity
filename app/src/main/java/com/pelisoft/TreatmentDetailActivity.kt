package com.pelisoft

import android.annotation.SuppressLint
import android.app.Activity
import android.app.ProgressDialog
import android.content.DialogInterface
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.RelativeLayout
import android.widget.Spinner
import android.widget.TableLayout
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Response
import com.android.volley.RetryPolicy
import com.android.volley.VolleyError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.github.dhaval2404.imagepicker.ImagePicker
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.pelisoft.adapters.AutoCompleteAdapter
import com.pelisoft.adapters.TreatmentHistoryAdapter
import com.pelisoft.adapters.TreatmentListAdapter
import com.pelisoft.fragments.ImageSliderDialogFragment
import com.pelisoft.models.Brands
import com.pelisoft.models.PatientHistory
import com.pelisoft.models.Patients
import com.pelisoft.models.TreatmentProducts
import com.pelisoft.utils.Constants
import com.pelisoft.utils.Utility
import com.pelisoft.utils.VolleyMultipartRequest
import com.squareup.picasso.Picasso
import org.json.JSONException
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.HashMap
import java.util.Locale

class TreatmentDetailActivity : BaseActivity() {

    private lateinit var adapter : TreatmentHistoryAdapter

    private val patientImages = mutableListOf<Uri>()
    private lateinit var patientImagesAdapter: ImageAdapter
    private val IMAGE_PICKER_REQUEST_CODE = 101

    private lateinit var patient : Patients

    private lateinit var treatmentGivenET : AutoCompleteTextView
    private lateinit var treatmentGivenTable : TableLayout
    private var treatmentProductsList = ArrayList<TreatmentProducts>() //selected products


    private var historyList = ArrayList<PatientHistory>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        patient = intent.getSerializableExtra("patient") as Patients
        setView(R.layout.activity_treatment_detail, patient.name)

        val imageIV : ImageView = findViewById(R.id.treatmentDetail_imageIV)
        val patientNameTV : TextView = findViewById(R.id.treatmentDetail_patientNameTV)
        val patientAgeTV : TextView = findViewById(R.id.treatmentDetail_patientAgeTV)
        val patientGenderIV : ImageView = findViewById(R.id.treatmentDetail_patientGenderIV)
        val treatmentNameTV : TextView = findViewById(R.id.treatmentDetail_treatmentNameTV)
        val treatmentDateTV : TextView = findViewById(R.id.treatmentDetail_treatmentDateTV)
        val patientRemarkTV : TextView = findViewById(R.id.treatmentDetail_patientRemarkTV)

        val historyLV = findViewById<RecyclerView>(R.id.treatmentDetail_recyclerView)

        val addHistoryBtn : FloatingActionButton = findViewById(R.id.treatmentDetail_addBtn)

        Picasso.get().load(patient.images[0]).placeholder(R.drawable.placeholder_user).into(imageIV)
        patientNameTV.text = patient.name
        patientAgeTV.text = "${patient.age} ${resources.getString(R.string.yrs)}"
        if(patient.gender == "male") {
            patientGenderIV.setImageDrawable(resources.getDrawable(R.drawable.ic_male))
        } else {
            patientGenderIV.setImageDrawable(resources.getDrawable(R.drawable.ic_female))
        }
        treatmentNameTV.text = patient.treatmentName
        treatmentDateTV.text = "${resources.getString(R.string.startDate)} : ${patient.startDate}"
        patientRemarkTV.text = patient.notes

        historyLV.layoutManager = LinearLayoutManager(this);
        historyLV.setHasFixedSize(true)
        adapter = TreatmentHistoryAdapter(this, historyList);
        historyLV.adapter = adapter

        addHistoryBtn.setOnClickListener {
            openAddHistoryBottomSheet()
        }

        imageIV.setOnClickListener {
            val dialog = ImageSliderDialogFragment.newInstance(patient.images, 0) // Pass the image list and position
            dialog.show(supportFragmentManager, "ImageSliderDialog")
        }

        getPatientHistory(patient.id)

    }

    private fun getPatientHistory(time: String) {

        historyList.clear()

        val url: String = Constants.getPatientHistoryUrl
        Log.e("URL", url)
        val stringRequest: StringRequest =
            object : StringRequest(
                Method.POST,
                url,
                Response.Listener { result ->
                    Log.e("Result ", "$result..")
                    if (result != null) {
                        try {
                            val json = JSONObject(result)
                            if (json.getString("success") == "1") {

                                val itemJson = json.getJSONArray("records")

                                for (i in 0 until itemJson.length()) {
                                    val item = itemJson.getJSONObject(i);
                                    val imageList = ArrayList<String>()
                                    val imgJson = item.getJSONArray("patient_images")
                                    for (i in 0 until imgJson.length()) {
                                        imageList.add("${item.getString("image_path")}/${imgJson.getString(i)}")
                                    }
                                    val patient = PatientHistory(
                                        item.getString("history_id"),
                                        patient,
                                        item.getString("remark"),
                                        item.getString("treatment_given"),
                                        item.getString("patient_remark"),
                                        item.getString("history_date"),
                                        item.getString("followup_date"),
                                        imageList
                                    )
                                    historyList.add(patient)
                                }
                                adapter.notifyDataSetChanged()
                            }

                        } catch (e: JSONException) {
                            e.printStackTrace()
                        }
                    } else {
                        Toast.makeText(this, R.string.noInternetMsg, Toast.LENGTH_LONG).show()
                    }
                },
                Response.ErrorListener { volleyError ->
                    Toast.makeText(this, R.string.slowInternetMsg, Toast.LENGTH_LONG).show()
                    Log.e("Volley Error", volleyError.toString())
                }) {

                override fun getParams(): Map<String, String?>? {
                    val param = HashMap<String, String>()
                    param["patientId"] = time
                    Log.e("Brand Params ", param.toString())
                    return param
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

    //ADD HISTORY STARTS
    @SuppressLint("SimpleDateFormat")
    private fun openAddHistoryBottomSheet() {

        val view: View = layoutInflater.inflate(R.layout.bottomsheet_add_patient_history, null)
        view.minimumHeight = 500
        val crossBtn =view.findViewById<ImageView>(R.id.bottomSheet_addPatient_crossBtn)
        val submitBtn = view.findViewById<TextView>(R.id.bottomSheet_addPatient_submitBtn)
        val bottomSheet = BottomSheetDialog(this)

        val dateET = view.findViewById<EditText>(R.id.bottomSheet_addPatientHistory_dateET)
        val followupDateET = view.findViewById<EditText>(R.id.bottomSheet_addPatientHistory_followupDateET)
        treatmentGivenET = view.findViewById(R.id.bottomSheet_addPatientHistory_treatmentGivenET)
        treatmentGivenTable = view.findViewById(R.id.bottomSheet_addPatientHistory_treatmentGivenTL)
        val treatmentGivenAddBtn = view.findViewById<ImageView>(R.id.bottomSheet_addPatientHistory_addTreatmentGivenBtn)
        val patientRemarkET = view.findViewById<EditText>(R.id.bottomSheet_addPatientHistory_patientRemarkET)
        val remarkET = view.findViewById<EditText>(R.id.bottomSheet_addPatientHistory_remarkET)

        val imageLV = view.findViewById<RecyclerView>(R.id.bottomSheet_addPatient_imgLV)
        val addImgBtn = view.findViewById<RelativeLayout>(R.id.bottomSheet_addPatient_addImgBtn)


        patientImagesAdapter = ImageAdapter(patientImages)
        imageLV.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        imageLV.adapter = patientImagesAdapter

        addImgBtn.setOnClickListener {
            openFileTypeBottomSheet()
        }


        //SETUP TREATMENT GIVEN AUTOCOMPLETE TEXTVIEW
        val treatmentProductList = dbHelper.treatmentProducts
        val products = dbHelper.products

        products.forEach { product ->
            treatmentProductList.add(TreatmentProducts(
                product.productId,
                product.productName,
                product.status
            ))
        }

        val treatmentAdapter = AutoCompleteAdapter(this,  R.layout.adapter_product_autocomplete, treatmentProductList)
        treatmentGivenET.threshold = 1
        treatmentGivenET.setAdapter(treatmentAdapter)
        treatmentGivenET.setOnItemClickListener { adapterView, _, position, _ ->
            val products = adapterView.getItemAtPosition(position) as TreatmentProducts
            populateTableRow(products)
            treatmentGivenET.text.clear()

            treatmentGivenTable.visibility = View.VISIBLE
        }

        treatmentGivenAddBtn.setOnClickListener {
            addTreatmentProductApi(treatmentGivenET.text.toString())
        }
        //SETUP TREATMENT GIVEN AUTOCOMPLETE TEXTVIEW ENDS


        //SETTING TODAY'S DATE AS DEFAULT DATE.
        val currentDate = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Calendar.getInstance().time)
        dateET.setText(currentDate)
        //SETTING TODAY'S DATE AS DEFAULT DATE ENDS.


        dateET.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                Utility.showDatePickerDialog(this) { date ->
                    dateET.setText(date)
                }
            }
        }

        followupDateET.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                Utility.showDatePickerDialog(this) { date ->
                    followupDateET.setText(date)
                }
            }
        }

        submitBtn.setOnClickListener() {

            val date = dateET.text.toString()
            val followupDate = followupDateET.text.toString()
            val treatmentGiven = treatmentProductsList.joinToString(", ") { it.name }

            if(date.isEmpty()) {
                dateET.error = getString(R.string.required)
            } else if (followupDate.isEmpty()) {
                followupDateET.error = getString(R.string.required)
            } else if (treatmentGiven.isEmpty()) {
                treatmentGivenET.error = getString(R.string.required)
            } else {
                val params = HashMap<String, String>()
                params["patientId"] = patient.id
                params["date"] = date
                params["followupDate"] = followupDate
                params["treatmentGiven"] = treatmentGiven
                params["patientRemark"] = patientRemarkET.text.toString()
                params["remark"] = remarkET.text.toString()
                params["imageSize"] = "${patientImages.size}"
                Log.e("Add patients history params", params.toString())
                addPatientHistoryApi(params)
            }

        }

        bottomSheet.setContentView(view)
        bottomSheet.show()
        crossBtn.setOnClickListener { bottomSheet.dismiss() }

    }

    private fun populateTableRow(product: TreatmentProducts) {

        val view: View = layoutInflater.inflate(R.layout.item_treatment_product, null, false)

        val nameTV = view.findViewById<TextView>(R.id.treatmentTable_productNameTV)
        val delBtn = view.findViewById<ImageView>(R.id.treatmentTable_deleteBtn)

        nameTV.text = product.name

        delBtn.setOnClickListener {
            treatmentGivenTable.removeView(view)
            treatmentProductsList.remove(product)
        }
        treatmentProductsList.add(product)
        treatmentGivenTable.addView(view)

    }

    private fun addTreatmentProductApi(name: String) {

        val pd = ProgressDialog(this)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()

        val url: String = Constants.addTreatmentProductUrl
        Log.e("URL", url)
        val stringRequest: StringRequest =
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
                                val itemJson = json.getJSONObject("treatmentProducts")

                                val product = TreatmentProducts(
                                    itemJson.getString("product_id"),
                                    itemJson.getString("product_name"),
                                    itemJson.getString("product_status")
                                )

                                dbHelper.saveTreatmentProducts(product)
                                populateTableRow(product)
                                treatmentGivenET.text.clear()

                                Utility.setSharedPreference(this,
                                    Constants.treatmentProductsSyncTime, Utility.getDate(Constants.dateTimeFormat))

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
                    val param = HashMap<String, String>()
                    param["name"] = name
                    return param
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

    private fun addPatientHistoryApi(param: HashMap<String, String>) {

        Log.e("Data", param.toString())

        val pd = ProgressDialog(this)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()

        val url: String = Constants.addPatientHistoryUrl
        Log.e("URL", url)

        val multipartRequest = object : VolleyMultipartRequest(
            Method.POST,
            url,
            Response.Listener { response ->
                val resultResponse = String(response.data)
                Log.e("add patient response", resultResponse)
                try {
                    val json = JSONObject(resultResponse)

                    val alert = Utility.showAlert(this, resources.getString(R.string.success),
                        json.getString("message"))
                    alert.setPositiveButton(resources.getString(R.string.ok),
                        DialogInterface.OnClickListener { dialogInterface, i ->
                            dialogInterface.dismiss()
                            finish()
                            //todo return patient here and add to list.
                        })
                    alert.show()



                } catch (e: JSONException) {
                    e.printStackTrace()
                }
                pd.dismiss()
                Log.e("resultResponse", resultResponse)
            },
            Response.ErrorListener { error ->
                Log.e("response error", error.toString())
                pd.dismiss()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                return param
            }

            override fun getByteData(): MutableMap<String, DataPart> {
                val data = HashMap<String, DataPart>()

                patientImages.forEachIndexed { index, uri ->
                    data["file_$index"] = DataPart(uri.path, getByteArrayFromUri(uri) )
                }

                return data
            }
        }

        Volley.newRequestQueue(this).add(multipartRequest)
    }

    private fun getByteArrayFromUri(uri: Uri): ByteArray {
        val inputStream = this.contentResolver.openInputStream(uri)
        val bitmap = MediaStore.Images.Media.getBitmap(this.contentResolver, uri)
        val baos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos)
        return baos.toByteArray()
    }

    private fun openFileTypeBottomSheet() {
        val view: View = layoutInflater.inflate(R.layout.bottomsheet_file_selection, null)
        view.minimumHeight = 500

        val cameraBtn = view.findViewById<LinearLayout>(R.id.bottomsheet_fileSelection_cameraBtn)
        val explorerBtn = view.findViewById<LinearLayout>(R.id.bottomsheet_fileSelection_fileBtn)

        val dialog = BottomSheetDialog(this)

        cameraBtn.setOnClickListener {
            ImagePicker.with(this)
                .cameraOnly()
                .start(IMAGE_PICKER_REQUEST_CODE)
            dialog.dismiss()
        }

        explorerBtn.setOnClickListener {
            ImagePicker.with(this)
                .galleryOnly()
                .start(IMAGE_PICKER_REQUEST_CODE)
            dialog.dismiss()
        }

        dialog.setContentView(view)
        dialog.show()

    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK && requestCode == IMAGE_PICKER_REQUEST_CODE ) {

            val uri: Uri? = data?.data
            if (uri != null) {
                patientImages.add(uri)
                patientImagesAdapter.notifyDataSetChanged()
            }

        } else if (resultCode == ImagePicker.RESULT_ERROR) {
            Toast.makeText(this, ImagePicker.getError(data), Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Task Cancelled", Toast.LENGTH_SHORT).show()
        }
    }

    //ADD HISTORY STARTS
}