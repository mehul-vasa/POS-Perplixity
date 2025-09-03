package com.pelisoft.fragments

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.android.volley.Response
import com.android.volley.RetryPolicy
import com.android.volley.VolleyError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.pelisoft.R
import com.pelisoft.adapters.TreatmentListAdapter
import com.pelisoft.models.Patients
import com.pelisoft.utils.Constants
import org.json.JSONException
import org.json.JSONObject
import java.util.HashMap

class PatientsFragment : Fragment() {

    private var patientList = ArrayList<Patients>()
    private lateinit var adapter: TreatmentListAdapter


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        getAllPatients()
    }


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view: View = inflater.inflate(R.layout.activity_treatment_list, container, false)

        val listview = view.findViewById<RecyclerView>(R.id.treatmentPlans_lv)
        val searchView = view.findViewById<SearchView>(R.id.treatmentPlans_search)
        val refreshView = view.findViewById<SwipeRefreshLayout>(R.id.treatmentPlans_refresh)

        listview.layoutManager = LinearLayoutManager(context);
        listview.setHasFixedSize(true)
        adapter = TreatmentListAdapter(context as Context, patientList);
        listview.adapter = adapter

        refreshView.setOnRefreshListener {
            getAllPatients()
            refreshView.isRefreshing = false
        }

        searchView.setOnClickListener {
            searchView.isIconified = false // Ensure the search view expands
            searchView.requestFocus() // Request focus to the SearchView
            val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showSoftInput(searchView.findFocus(), InputMethodManager.SHOW_IMPLICIT)
        }

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                query?.let { adapter.filter(it) }
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                newText?.let { adapter.filter(it) }
                return true
            }
        })

        return view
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
                                        imageList.add(
                                            "${item.getString("image_path")}/${
                                                imgJson.getString(
                                                    i
                                                )
                                            }"
                                        )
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
                        Toast.makeText(context, R.string.noInternetMsg, Toast.LENGTH_LONG).show()
                    }
                },
                Response.ErrorListener { volleyError ->
                    Toast.makeText(context, R.string.slowInternetMsg, Toast.LENGTH_LONG).show()
                    Log.e("Volley Error", volleyError.toString())
                }) {

                override fun getParams(): Map<String, String?>? {
                    return HashMap()
                }

            }

        //Creating a Request Queue
        val requestQueue = Volley.newRequestQueue(context)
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

interface OnPatientAddedListener {
    fun onItemAdded(newItem: Patients) // Replace Any with the actual type of your item
}