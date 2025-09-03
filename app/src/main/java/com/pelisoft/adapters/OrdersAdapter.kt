package com.pelisoft.adapters

import android.app.Activity
import android.app.DatePickerDialog
import android.app.ProgressDialog
import android.content.DialogInterface
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.widget.AppCompatSpinner
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Response
import com.android.volley.RetryPolicy
import com.android.volley.VolleyError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.pelisoft.OrderBookActivity
import com.pelisoft.R
import com.pelisoft.models.OrdersModel
import com.pelisoft.utils.Constants
import com.pelisoft.utils.Utility
import org.json.JSONException
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.ArrayList


class OrdersAdapter(
    private val context: Activity,
    private val orderList: ArrayList<OrdersModel>,
    private val source : String
) : RecyclerView.Adapter<OrdersAdapter.ViewHolder>() {

    private lateinit var placeOrderBottomDialog : BottomSheetDialog
    private var selectedDeliveryDate : String = ""

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val containerView = LayoutInflater.from(parent.context).inflate(R.layout.adapter_orders, parent, false);
        return ViewHolder(containerView);
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val products = orderList[position];

        holder.orderTitleTV.text = products.orderTitle
        holder.customerNameTV.text = products.customer.customerName
        holder.orderDescTV.text = products.orderDesc
        holder.deliveryDateTV.text = ": " + Utility.changeDateFormat(Constants.serverDateFormat,
            "dd-MMM", products.deliveryDate)
        holder.orderDateTV.text = ": " + Utility.changeDateFormat(Constants.serverDateFormat,
            "dd-MMM", products.orderDate)

        val status = products.orderStatus.toUpperCase(Locale.ROOT)
        if (status.toLowerCase(Locale.ROOT).equals("pending")) {
            holder.orderStatusTV.background = context.resources.getDrawable(R.drawable.border_yellow)
        }

        val deliveryDate = Utility.parseStringToDate(Constants.serverDateFormat, products.deliveryDate)
        if( Date().after(deliveryDate)) {
            holder.orderStatusTV.background = context.resources.getDrawable(R.drawable.border_red)
        }

        holder.orderStatusTV.text = status

        if(source.equals("activity")) {
            holder.itemView.tag = position
            holder.itemView.setOnClickListener(View.OnClickListener {
                openModifyOrderBottomSheet(orderList[it.tag as Int])
            })
        }

    }

    override fun getItemCount(): Int {
        return  orderList.size;
    }

    class ViewHolder(itemView : View) : RecyclerView.ViewHolder(itemView) {

        val orderTitleTV : TextView = itemView.findViewById(R.id.adapterOrder_productNameTV)
        val customerNameTV : TextView = itemView.findViewById(R.id.adapterOrder_customerNameTV)
        val orderDescTV : TextView = itemView.findViewById(R.id.adapterOrder_orderDescTV)
        val orderStatusTV : TextView = itemView.findViewById(R.id.adapterOrder_statusTV)
        val deliveryDateTV : TextView = itemView.findViewById(R.id.adapterOrder_deliveryDateTV)
        val orderDateTV : TextView = itemView.findViewById(R.id.adapterOrder_orderDateTV)

    }

    private fun openModifyOrderBottomSheet(order : OrdersModel) {

        val view: View = context.layoutInflater.inflate(R.layout.bottomsheet_placeorder, null)
        view.minimumHeight = 500
        val crossBtn =view.findViewById<ImageView>(R.id.bottomSheet_crossBtn)
        val submitBtn = view.findViewById<TextView>(R.id.bottomSheet_submitBtn)
        placeOrderBottomDialog = BottomSheetDialog(this.context)

        val addCustomerBtn = view.findViewById<ImageView>(R.id.orderBook_addCustomerBtn);
        addCustomerBtn.visibility = View.GONE

        val nameTV = view.findViewById<AutoCompleteTextView>(R.id.orderBook_customerNameET);
        val orderTitleET = view.findViewById<EditText>(R.id.orderBook_titleET)
        val orderDescET = view.findViewById<EditText>(R.id.orderBook_descET)
        val deliveryDateET = view.findViewById<TextView>(R.id.orderBook_deliveryDateET)
        val orderStatusSpinner = view.findViewById<AppCompatSpinner>(R.id.orderBook_orderStatusSP)
        val deliveryWeightET = view.findViewById<EditText>(R.id.orderBook_orderWeightET)

        val spinnerAdapter = ArrayAdapter(this.context, android.R.layout.simple_spinner_item,
            context.resources.getStringArray(R.array.orderStatus))
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        orderStatusSpinner.setAdapter(spinnerAdapter)

        //LOADING PREVIOUS DATA
        nameTV.isEnabled = false
        orderTitleET.isEnabled = false
        nameTV.setText(order.customer.customerName)
        orderTitleET.setText(order.orderTitle)
        orderDescET.setText(order.orderDesc)
        selectedDeliveryDate = order.deliveryDate
        deliveryDateET.setText(selectedDeliveryDate)
        var status = order.orderStatus
        //LOADING PREVIOUS DATA

        orderStatusSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
            override fun onNothingSelected(parent: AdapterView<*>?) {

            }

            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                status = context.resources.getStringArray(R.array.orderStatus)[position]
                if(position == 2) {
                    deliveryWeightET.visibility = View.VISIBLE
                } else {
                    deliveryWeightET.visibility = View.GONE
                }
            }

        }

        deliveryDateET.setOnClickListener(View.OnClickListener {
            openDatePickerDialog(deliveryDateET)
        })

        submitBtn.setOnClickListener(View.OnClickListener {

            val orderWeight = deliveryWeightET.text.toString()
            val desc = orderDescET.text.toString()

            if (desc.isEmpty()) {
                orderDescET.setError(context.resources.getString(R.string.required))
            } else if(status.equals(context.resources.getStringArray(R.array.orderStatus)[2]) && orderWeight.isEmpty() ) {
                deliveryWeightET.setError(context.resources.getString(R.string.required))
            } else {

                val params = HashMap<String, String>()
                params.put("orderDetails", desc)
                params.put("deliveryDate", selectedDeliveryDate)
                params.put("orderStatus", status)
                params.put("orderId", order.orderId)
                params.put("deliveryWeight", orderWeight)
//                updateOrderApi(params);
                Log.e("params", params.toString())

            }

        })

        placeOrderBottomDialog.setContentView(view)
        placeOrderBottomDialog.show()
        crossBtn.setOnClickListener { placeOrderBottomDialog.dismiss() }

    }

    private fun openDatePickerDialog (textView: TextView) {

        val mcurrentDate = Calendar.getInstance()
        val mDay = mcurrentDate[Calendar.DAY_OF_MONTH]
        val mMonth = mcurrentDate[Calendar.MONTH]
        val mYear = mcurrentDate[Calendar.YEAR]

        var readableDate = ""

        val datePickerDialog =
            DatePickerDialog(this.context,
                DatePickerDialog.OnDateSetListener { datepicker, selectedyear, selectedmonth, selectedday -> //month = month + 1;
                    val newDate = Calendar.getInstance()
                    newDate[selectedyear, selectedmonth] = selectedday
                    val sdf = SimpleDateFormat("yyyy-MM-dd")
                    selectedDeliveryDate = sdf.format(newDate.time)

                    val readableDF = SimpleDateFormat("dd-MM-yy")
                    readableDate = readableDF.format(newDate.time)
                    textView.setText(readableDate)

                }, mYear, mMonth, mDay
            )
        datePickerDialog.show()

    }

//    private fun updateOrderApi(params: HashMap<String, String>) {
//
//        val pd = ProgressDialog(this.context)
//        pd.setMessage("Loading")
//        pd.setCancelable(false)
//        pd.show()
//
//        val url: String = Constants.updateOrderUrl
//        Log.e("URL", url)
//        val stringRequest: StringRequest =
//            object : StringRequest(
//                Method.POST,
//                url,
//                Response.Listener { result ->
//                    Log.e("Result ", "$result..")
//                    if (result != null) {
//                        pd.dismiss()
//                        try {
//                            Log.e("result", result)
//                            val json = JSONObject(result)
//                            if (json.getString("success") == "1") {
//
//                                val builder = Utility.showAlert(this.context, context.resources.getString(R.string.success), json.getString("message"))
//                                builder.setPositiveButton(
//                                    R.string.ok,
//                                    DialogInterface.OnClickListener { dialog, which ->
//                                        dialog.dismiss()
//                                        placeOrderBottomDialog.dismiss()
//                                        notifyDataSetChanged()
//                                        if(source.equals("activity")) {
//                                            (context as OrderBookActivity).refresh()
//                                        }
//                                    })
//
//                                val alert = builder.create()
//                                alert.show()
//
//                            } else {
//                                Toast.makeText(this.context,json.getString("message"),
//                                    Toast.LENGTH_LONG).show()
//                            }
//                        } catch (e: JSONException) {
//                            e.printStackTrace()
//                        }
//                    } else {
//                        pd.dismiss()
//                        Toast.makeText(this.context, R.string.noInternetMsg, Toast.LENGTH_LONG).show()
//                    }
//                },
//                Response.ErrorListener { volleyError ->
//                    pd.dismiss()
//                    Toast.makeText(this.context, R.string.slowInternetMsg, Toast.LENGTH_LONG).show()
//                    Log.e("Volley Error", volleyError.toString())
//                }) {
//
//                override fun getParams(): Map<String, String?>? {
//                    return params
//                }
//
//            }
//
//        //Creating a Request Queue
//        val requestQueue = Volley.newRequestQueue(this.context)
//        //Adding request to the queue
//        stringRequest.retryPolicy = object : RetryPolicy {
//            override fun getCurrentTimeout(): Int {
//                return Constants.apiTimeOut
//            }
//
//            override fun getCurrentRetryCount(): Int {
//                return 0
//            }
//
//            @Throws(VolleyError::class)
//            override fun retry(error: VolleyError) {
//            }
//        }
//        requestQueue.add(stringRequest)
//    }

}