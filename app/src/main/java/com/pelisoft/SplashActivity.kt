package com.pelisoft

import android.annotation.SuppressLint
import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.WindowManager
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Response
import com.android.volley.RetryPolicy
import com.android.volley.VolleyError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.pelisoft.models.Brands
import com.pelisoft.models.Category
import com.pelisoft.utils.Constants
import com.pelisoft.utils.DatabaseHelper
import com.pelisoft.utils.Roles
import com.pelisoft.utils.Utility
import org.json.JSONException
import org.json.JSONObject

class SplashActivity : AppCompatActivity() {

    val splashTimeout : Long = 1000;

    //LOCAL DB VARIABLES
    private var categoryList = java.util.ArrayList<Category>();
    private var brandList = java.util.ArrayList<Brands>();

    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val w = window
        w.setFlags(
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
        )

        setContentView(R.layout.activity_splash)

        val versionTV = findViewById<TextView>(R.id.splash_versionCodeTV)

        versionTV.text = "Version " + BuildConfig.VERSION_NAME

        Handler(Looper.getMainLooper()).postDelayed({

            Utility.setSharedPreferenceBool(this, Constants.showLockScreen, true);

            if(Utility.getSharedPreferenceBool(this, Constants.isUserLoggedIn, false)) {

                if(Utility.getSharedPreference(this, Constants.role) == Roles.SALE_PERSON) {
                    startActivity(Intent(this, PosActivity::class.java))
                    finish()
                } else {
                    startActivity(Intent(this, Dashboard::class.java))
                    finish()
                }

            } else {
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            }

        }, splashTimeout)

    }


}