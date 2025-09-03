package com.pelisoft

import android.app.Activity
import android.app.ProgressDialog
import android.content.ContentResolver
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
import android.widget.AutoCompleteTextView
import android.widget.Button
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
import com.itextpdf.layout.element.Table
import com.pelisoft.adapters.AutoCompleteAdapter
import com.pelisoft.fragments.OnPatientAddedListener
import com.pelisoft.models.Category
import com.pelisoft.models.Master
import com.pelisoft.models.Patients
import com.pelisoft.models.TreatmentProducts
import com.pelisoft.models.Treatments
import com.pelisoft.utils.Constants
import com.pelisoft.utils.Utility
import com.pelisoft.utils.VolleyMultipartRequest
import org.json.JSONException
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

class TreatmentAddPatients : BaseActivity() {

    private var treatmentList = ArrayList<Treatments>()
    private var treatmentProductsList = ArrayList<TreatmentProducts>() //selected products
    private lateinit var treatmentGivenTable: TableLayout
    private lateinit var productsGivenET: AutoCompleteTextView

    private val IMAGE_PICKER_REQUEST_CODE = 101
    private val IMAGE_CAPTURE_REQUEST_CODE = 102
    private val patientImages = mutableListOf<Uri>()
    private lateinit var patientImagesAdapter: ImageAdapter


    private var itemAddedListener: OnPatientAddedListener? = null



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setView(R.layout.activity_treatment_add_patients, resources.getString(R.string.addPatient))

        val nameET = findViewById<EditText>(R.id.bottomSheet_addPatient_nameET)
        val contactET = findViewById<EditText>(R.id.bottomSheet_addPatient_contactET)
        val ageET = findViewById<EditText>(R.id.bottomSheet_addPatient_ageET)
        val genderRG = findViewById<RadioGroup>(R.id.bottomSheet_addPatient_genderRG)
        val maleRB = findViewById<RadioButton>(R.id.bottomSheet_addPatient_genderRG_maleRB)
        val locationET = findViewById<EditText>(R.id.bottomSheet_addPatient_locationET)
        val treatmentDurationET = findViewById<EditText>(R.id.bottomSheet_addPatient_durationET)

        val treatmentSpinner = findViewById<Spinner>(R.id.bottomSheet_addPatient_categorySpinner)
        val treatmentSpinnerHelper = findViewById<EditText>(R.id.bottomSheet_addPatient_spinnerET)

        val startDateET = findViewById<EditText>(R.id.bottomSheet_addPatient_dateET)
        val followupDateET = findViewById<EditText>(R.id.bottomSheet_addPatient_followupDateET)

        val healthConditionET = findViewById<EditText>(R.id.bottomSheet_addPatient_healthRemarkET)
        productsGivenET = findViewById(R.id.bottomSheet_addPatient_productsGivenET)
        treatmentGivenTable = findViewById(R.id.bottomSheet_addPatient_treatmentGivenTL)
        val productsGivenAddBtn = findViewById<ImageView>(R.id.bottomSheet_addPatient_addProductsGivenBtn)
        val remarkET = findViewById<EditText>(R.id.bottomSheet_addPatient_remarkET)
        val patientRemarkET = findViewById<EditText>(R.id.bottomSheet_addPatient_patientRemarkET)

        val imageLV = findViewById<RecyclerView>(R.id.bottomSheet_addPatient_imgLV)
        val addImgBtn = findViewById<RelativeLayout>(R.id.bottomSheet_addPatient_addImgBtn)

        val submitBtn = findViewById<Button>(R.id.bottomSheet_addPatient_submitBtn)

        treatmentList = dbHelper.treatments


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

        Log.e("treatmentProducts", products.toString())


        val treatmentAdapter = AutoCompleteAdapter(this,  R.layout.adapter_product_autocomplete, treatmentProductList)
        productsGivenET.threshold = 1
        productsGivenET.setAdapter(treatmentAdapter)
        productsGivenET.setOnItemClickListener { adapterView, _, position, _ ->
            val products = adapterView.getItemAtPosition(position) as TreatmentProducts
            populateTableRow(products)
            productsGivenET.text.clear()

            treatmentGivenTable.visibility = View.VISIBLE
        }

        productsGivenAddBtn.setOnClickListener {
            addTreatmentProductApi(productsGivenET.text.toString())
        }
        //SETUP TREATMENT GIVEN AUTOCOMPLETE TEXTVIEW

        if(BuildConfig.FLAVOR == "local") {
            nameET.setText("Test")
            contactET.setText("1234")
            ageET.setText("12")
            maleRB.isChecked = true
            patientGender = "male"
            locationET.setText("Jbp")
            treatmentDurationET.setText("6 Months")
            healthConditionET.setText("this is a health condition ")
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
                params["treatmentGiven"] = treatmentProductsList.joinToString(", ") { it.name }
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
            patientGender = if(checkedId == maleRB.id) {
                "male"
            } else {
                "female"
            }
        }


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
                                productsGivenET.text.clear()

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

    //ADD PATIENT CODE STARTS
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

                        itemAddedListener?.onItemAdded(patient)


                        val asd = Intent(this, TreatmentDetailActivity::class.java)
                        asd.putExtra("patient", patient)
                        startActivity(asd)
                        finish()

                    } else {

                        val alert = Utility.showAlert(this, resources.getString(R.string.successful),
                            json.getString("message"))
                        alert.setPositiveButton(resources.getString(R.string.ok),
                            DialogInterface.OnClickListener { dialogInterface, i ->
                                dialogInterface.dismiss()
//                            finish()

                            })
                        alert.show()

                    }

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

                    if(isFileUri(uri, contentResolver)) {
                        val correctedFilePath = getRealPathFromUri(uri) // Convert Uri to file path
                        val byteArray = getByteArrayFromFile(correctedFilePath)
                        data["file_$index"] = DataPart(correctedFilePath.substringAfterLast('/'), byteArray)
                    } else {
                        data["file_$index"] = DataPart(uri.path, getByteArrayFromUri(uri) )
                    }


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

    private fun getByteArrayFromUri(uri: Uri): ByteArray {
        val inputStream = this.contentResolver.openInputStream(uri)
        val bitmap = MediaStore.Images.Media.getBitmap(this.contentResolver, uri)
        val baos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos)
        return baos.toByteArray()
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK && requestCode == IMAGE_CAPTURE_REQUEST_CODE ) {

            val uri: Uri? = data?.data
            if (uri != null) {
                //todo save image to local storage here.
                try {
                    val correctedImageUri = correctImageOrientation(uri)
                    patientImages.add(correctedImageUri)
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this, "Error processing image", Toast.LENGTH_SHORT).show()
                }
            }

        } else if (resultCode == Activity.RESULT_OK && requestCode == IMAGE_PICKER_REQUEST_CODE ) {

            val uri: Uri? = data?.data
            if (uri != null) {
                //todo save image to local storage here.
                patientImages.add(uri)
            }

        } else if (resultCode == ImagePicker.RESULT_ERROR) {
            Toast.makeText(this, ImagePicker.getError(data), Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Task Cancelled", Toast.LENGTH_SHORT).show()
        }
        Log.e("URI", patientImages.toString())
        patientImagesAdapter.notifyDataSetChanged()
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
                .start(IMAGE_CAPTURE_REQUEST_CODE)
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

    fun isFileUri(uri: Uri, contentResolver: ContentResolver): Boolean {
        return ContentResolver.SCHEME_FILE == uri.scheme
    }

    fun setOnItemAddedListener(listener: OnPatientAddedListener) {
        itemAddedListener = listener
    }


    //ADD PATIENT CODE ENDS

}

class ImageAdapter(private val images: MutableList<Uri>) :
    RecyclerView.Adapter<ImageAdapter.ImageViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImageViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_image, parent, false)
        return ImageViewHolder(view)
    }

    override fun onBindViewHolder(holder: ImageViewHolder, position: Int) {
        holder.bind(images[position])
    }

    override fun getItemCount(): Int = images.size

    class ImageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val imageView: ImageView = itemView.findViewById(R.id.imageAdapter_imageview)

        fun bind(uri: Uri) {
            imageView.setImageURI(uri)
        }
    }
}