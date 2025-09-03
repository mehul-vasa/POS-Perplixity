package com.pelisoft.notification_listener

import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Response
import com.android.volley.RetryPolicy
import com.android.volley.VolleyError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.pelisoft.R
import com.pelisoft.models.Notification
import com.pelisoft.models.UserNotifications
import com.pelisoft.utils.Constants
import com.pelisoft.utils.Utility
import org.json.JSONException
import org.json.JSONObject

class NotificationDetailActivity : AppCompatActivity() {

    private var notificationList = ArrayList<Notification>()

    private lateinit var adapter : NotificationAdapter
    private lateinit var list : RecyclerView


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notification_detail)

        list = findViewById(R.id.notificationDetail_listView)

        val key = intent.getStringExtra("key") as String

        val params = HashMap<String, String>()
        params.put("requestUserId", Utility.getSharedPreference(this, Constants.userId))
//        params.put("requestDeviceId", Utility.getSharedPreference(this, Constants.userId))
        params.put("requestDeviceId", Utility.getDeviceId(contentResolver))
        fetchNotificationsFromApi(params, key)

        list.layoutManager = LinearLayoutManager(this);
        list.setHasFixedSize(true)
        adapter = NotificationAdapter(this, notificationList)
        list.adapter = adapter

    }


    private fun fetchNotificationsFromApi(params : HashMap<String, String>, key : String) {

        val pd = ProgressDialog(this)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()

        val url: String = Constants.fetchNotificationsUrl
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
                            Log.e("result", result)
                            val json = JSONObject(result)
                            if (json.getString("success") == "1") {

                                val recordsArray = json.getJSONArray("records")

                                for (i in 0 until recordsArray.length()) {
                                    val recordsObject = recordsArray.getJSONObject(i)
                                    val source = recordsObject.getString("key")
                                    val notificationsJson = recordsObject.getJSONArray("value")

                                    if(source.equals(key)) {
                                        for (j in 0 until notificationsJson.length()) {
                                            val model = Notification()
                                            model.title = notificationsJson.getJSONObject(j).getString("title")
                                            model.msg = notificationsJson.getJSONObject(j).getString("msg")
                                            model.source = notificationsJson.getJSONObject(j).getString("source")
                                            model.time = notificationsJson.getJSONObject(j).getString("time")
                                            notificationList.add(model)
                                        }
                                    }

                                }
                                adapter.notifyDataSetChanged()

                            } else {
                                Toast.makeText(
                                    this, json.getString("message"),
                                    Toast.LENGTH_LONG
                                ).show()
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
                    Log.e("fetch notif params", params.toString())
                    return params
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




}