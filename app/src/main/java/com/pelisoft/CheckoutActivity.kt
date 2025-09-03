package com.pelisoft

import android.annotation.SuppressLint
import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Response
import com.android.volley.RetryPolicy
import com.android.volley.VolleyError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.gson.Gson
import com.pelisoft.adapters.PaymentModeAdapter
import com.pelisoft.models.Customers
import com.pelisoft.models.Receipt
import com.pelisoft.utils.CartManager
import com.pelisoft.utils.Constants
import com.pelisoft.utils.DISCOUNTS
import com.pelisoft.utils.PrinterManager
import com.pelisoft.utils.UpiDialog
import com.pelisoft.utils.Utility
import org.json.JSONException
import org.json.JSONObject
import kotlin.math.roundToInt

class CheckoutActivity : BaseActivity() {

    private val gson = Gson()

    private lateinit var selectedCustomer : Customers

    private val paymentMode = arrayOf("Cash", "Upi")

    @SuppressLint("UseCompatLoadingForDrawables", "SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setView(R.layout.activity_checkout, resources.getString(R.string.checkout))

        val cartItems = CartManager.getCartItems()
        selectedCustomer = intent.getSerializableExtra("customer") as Customers

        //UI ELEMENTS DECLARATION

        val nameTV = findViewById<TextView>(R.id.checkout_nameTV)
        val phoneTV = findViewById<TextView>(R.id.checkout_phoneTV)
        val showCartBtn = findViewById<ImageView>(R.id.checkout_detailsBtn)

        val totalDiscTV = findViewById<TextView>(R.id.checkout_totalDiscTV)

        val changeReturnTV = findViewById<TextView>(R.id.checkout_changeReturnTV)
        val amtReceivedET = findViewById<EditText>(R.id.checkout_amtReceivedET)

        val paymentModeLV = findViewById<RecyclerView>(R.id.checkout_paymentTypeLV)


        Log.e("items", cartItems.toString())
        Log.e("customer", selectedCustomer.toString())


        nameTV.text = selectedCustomer.customerName
        phoneTV.text = selectedCustomer.customerContact


        var totalAmt = 0.0
        var totalDisc = 0.0

        for (item in cartItems) {
            val amt = item.qty * item.rate.toDouble()
            totalAmt += amt

            if(item.isDiscountApplied) {
                var discountAmt = if(item.discountType == DISCOUNTS.FLAT) {
                    item.discount.toDouble()
                } else {
                    val discount = (item.discount.toDouble() / 100) * amt
                    Log.e("discount %", "$discount")
                    discount
                }
                discountAmt *= item.qty
                totalDisc += discountAmt
            }
        }

        totalAmt -= totalDisc

        totalDiscTV.text = "${resources.getString(R.string.totalDisc)} $totalDisc"
        amtReceivedET.setText("${totalAmt.roundToInt()}")

        var textChangeRunnable: Runnable? = null
        val handler = Handler(Looper.getMainLooper())

        amtReceivedET.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {

                textChangeRunnable?.let { handler.removeCallbacks(it) }

                textChangeRunnable = Runnable {
                    val currentText = amtReceivedET.text.toString()
                    val enteredAmount = currentText.toIntOrNull() ?: 0
                    val returnable = enteredAmount - totalAmt
                    changeReturnTV.text = "$returnable"
                }

                handler.postDelayed(textChangeRunnable!!, 200)  // Wait 200ms

            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        val paymentClick = PaymentModeAdapter.RecyclerTouchListener { mode ->

            if(mode == "Cash") {
                performSale();
            } else if (mode == "Upi") {
                showUpiAlertBox(totalAmt.roundToInt())
            }

        }

        val adapter = PaymentModeAdapter(this, paymentMode, paymentClick)
        paymentModeLV.layoutManager = GridLayoutManager(this, 3)
        paymentModeLV.adapter = adapter

//        showCartBtn.setOnClickListener {
//            val cartSheet = CartBottomSheet(this)
//            cartSheet.show(supportFragmentManager, "CartBottomSheet")
//        }

    }

    private fun showUpiAlertBox(amount: Int) {

        UpiDialog.showCustomAlert(
            this,
            amount.toString(),
            onOkClick = {
                performSale()
            },
            onFailClick = {
                Toast.makeText(this, "Payment Failed", Toast.LENGTH_SHORT).show()
            }
        )

    }

    private fun performSale() {

        val params = HashMap<String, String>()
        val items = gson.toJson(CartManager.getCartItems())

        params["items"] = items
        params["userId"] = Utility.getSharedPreference( this, Constants.userId)
        params["customerId"] = selectedCustomer.customerId
        //todo manege role here
        if(Utility.getSharedPreference(this, Constants.userId) != "1") {
            params["date"] = Utility.changeDateFormat("dd-MM-yyyy", "yyyy-MM-dd", dateTV.text.toString())
        }

        Log.e("Sale Params", params.toString())

        saleProductApi(params);

//        val builder = Utility.showAlert(
//            this,
//            resources.getString(R.string.confirmation),
//            "Are you sure you want to sale this product?"
//        )
//
//        builder.setPositiveButton("Yes"){ dialogInterface, which ->
//
//        }
//
//        builder.setNegativeButton("No"){ dialogInterface, which ->
//            dialogInterface.dismiss()
//        }
//
//        val alertDialog: androidx.appcompat.app.AlertDialog = builder.create()
//        alertDialog.setCancelable(false)
//        alertDialog.show()
    }

    private fun saleProductApi(params: HashMap<String, String>) {

        val pd = ProgressDialog(this)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()

        val url: String = Constants.saleUrl
        Log.e("URL", url)
        val stringRequest: StringRequest =
            object : StringRequest(
                Method.POST,
                url,
                Response.Listener { result ->
                    if (result != null) {
                        pd.dismiss()
                        try {
                            Log.e("result", result)
                            val json = JSONObject(result)
                            if (json.getString("success") == "1") {

                                if(BuildConfig.PRINTER_SUPPORT) {
                                    val alert = Utility.showAlert(this,
                                        resources.getString(R.string.success),
                                        json.getString("message"))

                                    alert.setPositiveButton(resources.getString(R.string.printReceipt)){
                                            _, which ->

                                        val receipt = Receipt(json.getString("invoiceId"), selectedCustomer, CartManager.getCartItems())


                                        val isConnected = PrinterManager.connectPrinter(this)
                                        if (isConnected) {
                                            PrinterManager.printReceipt(this, receipt)
                                        } else {
                                            Toast.makeText(this, "Failed to connect to printer", Toast.LENGTH_SHORT).show()
                                        }

                                        Log.e("RECEIPT", receipt.toString())

//                                        saleItemList.clear()

                                    }

                                    alert.setNegativeButton("No"){ dialogInterface, which ->
                                        dialogInterface.dismiss()
                                        CartManager.clearCart()
                                        startActivity(Intent(this, PosActivity::class.java))
                                        finish()
//                                        saleItemList.clear()
                                    }

                                    val alertDialog: androidx.appcompat.app.AlertDialog = alert.create()
                                    alertDialog.setCancelable(false)
                                    alertDialog.show()
                                } else {
                                    Toast.makeText(this,  json.getString("message"), Toast.LENGTH_LONG).show()
                                }

//                                clearFields();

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
                        Toast.makeText(this, R.string.noInternetMsg, Toast.LENGTH_LONG)
                            .show()
                    }
                },
                Response.ErrorListener { volleyError ->
                    pd.dismiss()
                    Toast.makeText(this, R.string.slowInternetMsg, Toast.LENGTH_LONG).show()
                    Log.e("Volley Error", volleyError.toString())
                }) {

                override fun getParams(): Map<String, String?>? {
                    Log.e("sale params", params.toString());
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