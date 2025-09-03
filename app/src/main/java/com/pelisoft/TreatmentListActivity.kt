package com.pelisoft

import android.app.Activity
import android.app.DatePickerDialog
import android.app.ProgressDialog
import android.content.DialogInterface
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.RelativeLayout
import android.widget.Spinner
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
import com.pelisoft.adapters.TreatmentListAdapter
import com.pelisoft.models.Patients
import com.pelisoft.models.Treatments
import com.pelisoft.utils.Constants
import com.pelisoft.utils.Utility
import com.pelisoft.utils.VolleyMultipartRequest
import org.json.JSONException
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.HashMap

class TreatmentListActivity : BaseActivity() {

    private lateinit var adapter : TreatmentListAdapter
    private var treatmentList = ArrayList<Treatments>()

    private val IMAGE_PICKER_REQUEST_CODE = 101
    private val patientImages = mutableListOf<Uri>()
    private lateinit var patientImagesAdapter: ImageAdapter
    private lateinit var addPatientBottomSheet: BottomSheetDialog

    private var patientList = ArrayList<Patients>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setView(R.layout.activity_treatment_list, resources.getString(R.string.treatmentPlans))

        val listview = findViewById<RecyclerView>(R.id.treatmentPlans_lv)
//        val addBtn = findViewById<FloatingActionButton>(R.id.treatmentPlans_addBtn)

        listview.layoutManager = LinearLayoutManager(this);
        listview.setHasFixedSize(true)
        adapter = TreatmentListAdapter(this, patientList);
        listview.adapter = adapter

        treatmentList = dbHelper.treatments

//        addBtn.setOnClickListener {
//            openAddPatientBottomSheet()
//        }

        getAllPatients()

    }

    private fun getAllPatients() {

        patientList.clear()

        val url: String = Constants.getAllPatientsUrl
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
                                    val patient = Patients(
                                        item.getString("patient_id"),
                                        item.getString("patient_name"),
                                        item.getString("treatment_name"),
                                        item.getString("patient_contact"),
                                        item.getString("patient_age"),
                                        item.getString("patient_gender"),
                                        item.getString("patient_notes"),
                                        imageList,
                                        item.getString("start_date"),
                                    )
                                    patientList.add(patient)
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
                    return HashMap()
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




    //ADD PATIENT CODE STARTS
    private fun openAddPatientBottomSheet() {

        val view: View = layoutInflater.inflate(R.layout.bottomsheet_add_patient, null)
        view.minimumHeight = 500
        val crossBtn =view.findViewById<ImageView>(R.id.bottomSheet_addPatient_crossBtn)
        val submitBtn = view.findViewById<TextView>(R.id.bottomSheet_addPatient_submitBtn)
        addPatientBottomSheet = BottomSheetDialog(this)

        val nameET = view.findViewById<EditText>(R.id.bottomSheet_addPatient_nameET)
        val contactET = view.findViewById<EditText>(R.id.bottomSheet_addPatient_contactET)
        val ageET = view.findViewById<EditText>(R.id.bottomSheet_addPatient_ageET)
        val genderRG = view.findViewById<RadioGroup>(R.id.bottomSheet_addPatient_genderRG)
        val maleRB = view.findViewById<RadioButton>(R.id.bottomSheet_addPatient_genderRG_maleRB)
        val locationET = view.findViewById<EditText>(R.id.bottomSheet_addPatient_locationET)
        val treatmentDurationET = view.findViewById<EditText>(R.id.bottomSheet_addPatient_durationET)

        val treatmentSpinner = view.findViewById<Spinner>(R.id.bottomSheet_addPatient_categorySpinner)
        val treatmentSpinnerHelper = view.findViewById<EditText>(R.id.bottomSheet_addPatient_spinnerET)

        val startDateET = view.findViewById<EditText>(R.id.bottomSheet_addPatient_dateET)
        val followupDateET = view.findViewById<EditText>(R.id.bottomSheet_addPatient_followupDateET)

        val healthConditionET = view.findViewById<EditText>(R.id.bottomSheet_addPatient_healthRemarkET)
        val treatmentGivenET = view.findViewById<EditText>(R.id.bottomSheet_addPatient_treatmentGivenET)
        val remarkET = view.findViewById<EditText>(R.id.bottomSheet_addPatient_remarkET)
        val patientRemarkET = view.findViewById<EditText>(R.id.bottomSheet_addPatient_patientRemarkET)

        val imageLV = view.findViewById<RecyclerView>(R.id.bottomSheet_addPatient_imgLV)
        val addImgBtn = view.findViewById<RelativeLayout>(R.id.bottomSheet_addPatient_addImgBtn)


        patientImagesAdapter = ImageAdapter(patientImages)
        imageLV.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        imageLV.adapter = patientImagesAdapter

        addImgBtn.setOnClickListener {
            openFileTypeBottomSheet()
        }

        treatmentSpinnerHelper.setOnFocusChangeListener { view, hasFocus ->
            if (hasFocus) {
                treatmentSpinnerHelper.performClick()
            }
        }

        startDateET.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                Utility.showDatePickerDialog(this) { date ->
                    startDateET.setText(date)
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

        treatmentSpinnerHelper.setOnClickListener {
            treatmentSpinner.visibility = View.VISIBLE
            treatmentSpinner.performClick()
            treatmentSpinnerHelper.visibility = View.GONE
            Utility.hideKeyboard(this, it)
        }

        var selectedTreatmentId = "0"
        var patientGender = ""


        val treatments = treatmentList.map { it.name }
        val treatmentId = treatmentList.associateBy { it.name }
        val adapter = ArrayAdapter(this, R.layout.spinner_item, treatments)
        treatmentSpinner.adapter = adapter
        treatmentSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {

            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position : Int, id: Long) {
                val selectedCategoryName = treatments[position]
                selectedTreatmentId = treatmentId[selectedCategoryName]?.id.toString()
                Log.e("SELECTED CAT", selectedTreatmentId)
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {
            }
        }

        if(BuildConfig.FLAVOR == "local") {
            nameET.setText("Test")
            contactET.setText("1234")
            ageET.setText("12")
            maleRB.isChecked = true
            patientGender = "male"
            locationET.setText("Jbp")
            treatmentDurationET.setText("6 Months")
            healthConditionET.setText("this is a health condition ")
            treatmentGivenET.setText("this is treatment given ")
            remarkET.setText("this is a test remark")
            patientRemarkET.setText("this is a test patient remark")
        }

        submitBtn.setOnClickListener() {

            val patientName = nameET.text.toString()
            val patientContact = contactET.text.toString()
            val patientAge = ageET.text.toString()

            if(patientName.isEmpty()) {
                nameET.error = getString(R.string.required)
            } else if (patientContact.isEmpty()) {
                contactET.error = getString(R.string.required)
            } else {
                val params = HashMap<String, String>()
                params["name"] = patientName
                params["patientContact"] = patientContact
                params["patientAge"] = patientAge
                params["patientGender"] = patientGender
                params["patientLocation"] = locationET.text.toString()
                params["treatmentDuration"] = treatmentDurationET.text.toString()
                params["treatment"] = selectedTreatmentId
                params["date"] = startDateET.text.toString()
                params["imageSize"] = "${patientImages.size}"
                params["healthConditions"] = healthConditionET.text.toString()

                //PARAMS FOR TREATMENT HISTORY HERE
                params["followupDate"] = followupDateET.text.toString()
                params["treatmentGiven"] = treatmentGivenET.text.toString()
                params["remark"] = remarkET.text.toString()
                params["patientRemark"] = patientRemarkET.text.toString()

                Log.e("Add patients params", params.toString())
                addPatientApi(params)

            }

        }

        ageET.setOnEditorActionListener { tv, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_NEXT) {
                Utility.hideKeyboard(this, tv)
                true
            } else {
                false
            }
        }

        genderRG.setOnCheckedChangeListener { group, checkedId ->
            if(checkedId == maleRB.id) {
                patientGender = "male"
            } else {
                patientGender = "female"
            }
        }

        addPatientBottomSheet.setContentView(view)
        addPatientBottomSheet.show()
        crossBtn.setOnClickListener { addPatientBottomSheet.dismiss() }

    }

    private fun addPatientApi(param: HashMap<String, String>) {

        Log.e("Data", param.toString())

        val pd = ProgressDialog(this)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()

        val url: String = Constants.addPatientUrl
        Log.e("URL", url)

        val multipartRequest = object : VolleyMultipartRequest(
            Method.POST,
            url,
            Response.Listener { response ->
                val resultResponse = String(response.data)
                Log.e("add patient response", resultResponse)
                try {
                    val json = JSONObject(resultResponse)

                    if(json.getString("success") == "1") {

                        val item = json.getJSONObject("patient")

                        val imageList = ArrayList<String>()
                        val imgJson = item.getJSONArray("patient_images")
                        for (i in 0 until imgJson.length()) {
                            imageList.add("${item.getString("image_path")}/${imgJson.getString(i)}")
                        }

                        val patient = Patients(
                            item.getString("patient_id"),
                            item.getString("patient_name"),
                            item.getString("treatment_name"),
                            item.getString("patient_contact"),
                            item.getString("patient_age"),
                            item.getString("patient_gender"),
                            item.getString("patient_notes"),
                            imageList,
                            item.getString("start_date"),
                        )
                        patientList.add(patient)
                        adapter.notifyDataSetChanged()
                    }

                    val alert = Utility.showAlert(this, resources.getString(R.string.success),
                        json.getString("message"))
                    alert.setPositiveButton(resources.getString(R.string.ok),
                        DialogInterface.OnClickListener { dialogInterface, i ->
                            dialogInterface.dismiss()
//                            finish()
                        })
                    alert.show()
                    addPatientBottomSheet.dismiss()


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

//                patientImages.forEachIndexed { index, uri ->
//                    data["file_$index"] = DataPart(uri.path, getByteArrayFromUri(uri) )
//                }

                patientImages.forEachIndexed { index, uri ->
                    val correctedFilePath = getRealPathFromUri(uri) // Convert Uri to file path
                    val byteArray = getByteArrayFromFile(correctedFilePath)
                    data["file_$index"] = DataPart(correctedFilePath.substringAfterLast('/'), byteArray)
                }

                return data
            }
        }

        Volley.newRequestQueue(this).add(multipartRequest)
    }

    private fun getByteArrayFromFile(filePath: String): ByteArray {
        val file = File(filePath)
        return file.readBytes()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK && requestCode == IMAGE_PICKER_REQUEST_CODE ) {

            val uri: Uri? = data?.data
            if (uri != null) {
//                patientImages.add(uri)
//                patientImagesAdapter.notifyDataSetChanged()
//                //todo save image to local storage here.

                try {
                    val correctedImageUri = correctImageOrientation(uri)
                    patientImages.add(correctedImageUri)
                    patientImagesAdapter.notifyDataSetChanged()
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this, "Error processing image", Toast.LENGTH_SHORT).show()
                }

            }

        } else if (resultCode == ImagePicker.RESULT_ERROR) {
            Toast.makeText(this, ImagePicker.getError(data), Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Task Cancelled", Toast.LENGTH_SHORT).show()
        }
    }

    private fun correctImageOrientation(uri: Uri): Uri {
        val filePath = getRealPathFromUri(uri) // Convert Uri to file path
        val bitmap = handleImageOrientation(filePath) // Correct orientation
        val correctedFile = saveBitmapToFile(bitmap) // Save corrected bitmap
        return Uri.fromFile(correctedFile) // Return Uri of corrected file
    }

    private fun handleImageOrientation(filePath: String): Bitmap {
        val exif = ExifInterface(filePath)
        val orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_UNDEFINED)
        val bitmap = BitmapFactory.decodeFile(filePath)
        return when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> rotateImage(bitmap, 90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> rotateImage(bitmap, 180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> rotateImage(bitmap, 270f)
            else -> bitmap
        }
    }

    private fun rotateImage(source: Bitmap, angle: Float): Bitmap {
        val matrix = Matrix()
        matrix.postRotate(angle)
        return Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
    }

    private fun saveBitmapToFile(bitmap: Bitmap): File {
        val file = File(cacheDir, "corrected_${System.currentTimeMillis()}.jpg")
        val out = FileOutputStream(file)
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, out)
        out.flush()
        out.close()
        return file
    }

    private fun getRealPathFromUri(uri: Uri): String {
        val cursor = contentResolver.query(uri, null, null, null, null)
        return if (cursor == null) {
            uri.path ?: ""
        } else {
            cursor.moveToFirst()
            val idx = cursor.getColumnIndex(MediaStore.Images.ImageColumns.DATA)
            val path = cursor.getString(idx)
            cursor.close()
            path
        }
    }

    private fun openFileTypeBottomSheet() {
        val view: View = layoutInflater.inflate(R.layout.bottomsheet_file_selection, null)
        view.minimumHeight = 500

        val cameraBtn = view.findViewById<LinearLayout>(R.id.bottomsheet_fileSelection_cameraBtn)
        val explorerBtn = view.findViewById<LinearLayout>(R.id.bottomsheet_fileSelection_fileBtn)

        val dialog = BottomSheetDialog(this)

        cameraBtn.setOnClickListener {
            ImagePicker.with(this)
                .cameraOnly() 			//Crop image(Optional), Check Customization for more option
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

    //ADD PATIENT CODE ENDS

//    private fun getByteArrayFromUri(uri: Uri): ByteArray {
//        val inputStream = this.contentResolver.openInputStream(uri)
//        val bitmap = MediaStore.Images.Media.getBitmap(this.contentResolver, uri)
//        val baos = ByteArrayOutputStream()
//        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos)
//        return baos.toByteArray()
//    }
}

