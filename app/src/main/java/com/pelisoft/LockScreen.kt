package com.pelisoft

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.pelisoft.utils.Constants
import com.pelisoft.utils.Utility


class LockScreen : AppCompatActivity(), View.OnClickListener {

    var pinAttempt = 0;
    var correctPin = "1234";
    var pinEntered = "";

    val TAG = "PinLockView"

    private lateinit var submitBtn : Button

    val indicators = arrayOf( R.id.dot_1, R.id.dot_2, R.id.dot_3, R.id.dot_4 )


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lock_screen)


        submitBtn = findViewById<Button>(R.id.btn_submit)
        val clearBtn = findViewById<ImageView>(R.id.btn_clear)


        val zero = findViewById<Button>(R.id.btn0)
        val one = findViewById<Button>(R.id.btn1)
        val two = findViewById<Button>(R.id.btn2)
        val three = findViewById<Button>(R.id.btn3)
        val four = findViewById<Button>(R.id.btn4)
        val five = findViewById<Button>(R.id.btn5)
        val six = findViewById<Button>(R.id.btn6)
        val seven = findViewById<Button>(R.id.btn7)
        val eight = findViewById<Button>(R.id.btn8)
        val nine = findViewById<Button>(R.id.btn9)

        submitBtn.setOnClickListener(View.OnClickListener {
            val len = pinEntered.length
            Log.e("asd", ".$len.")
            pinAttempt++
            if (pinAttempt <= 3) {
                if (pinEntered == correctPin) {
                    Utility.setSharedPreferenceBool(this, Constants.showLockScreen, false);
                    finish()
                } else {
                    Toast.makeText(this, "invalid pin", Toast.LENGTH_LONG).show()
                    pinEntered = ""
                    setStatus()

                }
            } else {
                Toast.makeText(this, "max attempt reached", Toast.LENGTH_LONG).show()
            }
            pinEntered = ""
        })

        clearBtn.setOnClickListener(View.OnClickListener {
            if (pinEntered.length != 0) {
                clear(pinEntered)
                setStatus()
            }
        })

        zero.setOnClickListener(this);
        one.setOnClickListener(this);
        two.setOnClickListener(this);
        three.setOnClickListener(this);
        four.setOnClickListener(this);
        five.setOnClickListener(this);
        six.setOnClickListener(this);
        seven.setOnClickListener(this);
        eight.setOnClickListener(this);
        nine.setOnClickListener(this);

    }

    override fun onBackPressed() {
        super.onBackPressed()
        finishAffinity()
    }

    override fun onClick(btn: View) {

        if(pinEntered.length <= 3) {
            pinEntered += btn.tag.toString()
        }

        if (pinEntered.length == 4) {
            submitBtn.performClick()
        }

        setStatus()

    }

    fun clear (strin: String) {
        var str = strin
        if (str != null && str.length > 0) {
            str = str.substring(0, str.length - 1)
        }
        pinEntered = str
    }

    fun setStatus() {

        val enteredPinCount = pinEntered.length

        for(i in 0..3) {
            if(i<enteredPinCount) {
                val currentDot = findViewById<ImageView>(indicators[i])
                currentDot.setImageResource(R.drawable.dot_filled);
            } else {
                val currentDot = findViewById<ImageView>(indicators[i])
                currentDot.setImageResource(R.drawable.dot_empty);
            }
        }

    }

}