package com.pelisoft

import android.annotation.SuppressLint
import android.app.ProgressDialog
import android.content.Intent
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import com.android.volley.Response
import com.android.volley.RetryPolicy
import com.android.volley.VolleyError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.pelisoft.utils.Constants
import com.pelisoft.utils.Roles
import com.pelisoft.utils.Utility
import org.json.JSONException
import org.json.JSONObject
import java.util.HashMap

class LoginActivity : AppCompatActivity() {
    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            val w = window
            w.setFlags(
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
            )
        }
        setContentView(R.layout.activity_login)

        val contactET = findViewById<EditText>(R.id.login_contactET)
        val passwordET = findViewById<EditText>(R.id.login_passwordET)
        val loginBtn = findViewById<Button>(R.id.loginBtn)


        loginBtn.setOnClickListener() {
            if(contactET.text.toString().equals("")) {
                contactET.error = "Please enter your registered contact number"
            } else if (passwordET.text.toString().equals("")) {
                passwordET.error = "Please enter your registered contact number"
            } else {
                loginApi(contactET.text.toString(), passwordET.text.toString())
            }
        }

        if(BuildConfig.FLAVOR == "demo") {
            contactET.setText("7974470504")
            passwordET.setText("mehul")
        }

    }

    private fun loginApi(contact: String, password: String) {

        val pd = ProgressDialog(this)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()

        val url: String = Constants.loginUrl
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

                                val data = json.getJSONObject("data");

                                val userId = data.optString("userId")

                                Utility.setSharedPreferenceBool(this, Constants.isUserLoggedIn, true);
                                Utility.setSharedPreference(this, Constants.userId, userId)
                                Utility.setSharedPreference(this, Constants.organizationId, data.optString("organizationId"))
                                Utility.setSharedPreference(this, Constants.organizationName, data.optString("organization_name"))
                                Utility.setSharedPreference(this, Constants.organizationLogo, data.optString("organization_logo"))
                                Utility.setSharedPreference(this, Constants.role, data.optString("role"))

                                if(data.optString("role") == Roles.SALE_PERSON) {
                                    startActivity(Intent(this, PosActivity::class.java))
                                    finish()
                                } else {
                                    startActivity(Intent(this, Dashboard::class.java))
                                    finish()
                                }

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
                    val params = HashMap<String, String>()
                    params.put("userContact", contact)
                    params.put("password", password)
                    params.put("deviceId", Utility.getDeviceId(contentResolver))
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