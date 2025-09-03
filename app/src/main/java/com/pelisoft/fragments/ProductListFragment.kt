package com.pelisoft.fragments

import android.app.ProgressDialog
import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Response
import com.android.volley.RetryPolicy
import com.android.volley.VolleyError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.pelisoft.R
import com.pelisoft.adapters.ProductListAdapter
import com.pelisoft.models.Product
import com.pelisoft.models.ProductVariant
import com.pelisoft.utils.Constants
import com.pelisoft.utils.Utility
import org.json.JSONException
import org.json.JSONObject
import java.util.HashMap

class ProductListFragment : Fragment() {


    private var productList = ArrayList<Product>();
    private lateinit var adapter: ProductListAdapter

    private var totalQty : Int = 0;

    private lateinit var totalQtyTV : TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        getProductsApi()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view: View = inflater.inflate(R.layout.fragment_productlist, container, false)

        val recyclerView = view.findViewById<RecyclerView>(R.id.productListFragment_listview)
        totalQtyTV = view.findViewById<TextView>(R.id.productListFragment_totalQtyTV)


        recyclerView.layoutManager = LinearLayoutManager(this.context);
        recyclerView.setHasFixedSize(true)
        adapter = ProductListAdapter(context as Context, productList);
        recyclerView.adapter = adapter
        return view
    }

    private fun getProductsApi() {

        val pd = ProgressDialog(this.context)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()

        val url: String = Constants.getProductListUrl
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

                                val productsArray = json.getJSONArray("products")

                                for (i in 0 until productsArray.length()) {
                                    val productJson = productsArray.getJSONObject(i);

                                    val variantsArray = productJson.getJSONArray("variants")
                                    val variantsList = ArrayList<ProductVariant>()
                                    for (i in 0 until variantsArray.length()) {
                                        val variantJson = variantsArray.getJSONObject(i)
                                        val variant = ProductVariant (
                                            variantJson.getString("variant_id"),
                                            variantJson.getString("product_id"),
                                            variantJson.getString("variant_name"),
                                            variantJson.getString("variant_size"),
                                            variantJson.getString("qtyAvailable"),
                                            variantJson.getString("variant_price"),
                                            variantJson.getString("variant_barcode"),
                                            variantJson.getString("variant_discount"),
                                            variantJson.getString("variant_discount_category"),
                                            //todo manage discount
                                            variantJson.getString("variant_status"),
                                        )
                                        variantsList.add(variant)
                                    }

                                    val products = Product(
                                        productJson.getString("productId"),
                                        productJson.getString("productName"),
                                        productJson.getString("productCode"),
                                        productJson.getString("productImage"),
                                        "",
                                        variantsList
                                    )
                                    productList.add(products)
                                }

                                totalQtyTV.text = totalQty.toString()
                                adapter.notifyDataSetChanged()
                            } else {
                                Toast.makeText(this.context,json.getString("message"),
                                    Toast.LENGTH_LONG).show()
                            }
                        } catch (e: JSONException) {
                            e.printStackTrace()
                        }
                    } else {
                        pd.dismiss()
                        Toast.makeText(this.context, R.string.noInternetMsg, Toast.LENGTH_LONG).show()
                    }
                },
                Response.ErrorListener { volleyError ->
                    pd.dismiss()
                    Toast.makeText(this.context, R.string.slowInternetMsg, Toast.LENGTH_LONG).show()
                    Log.e("Volley Error", volleyError.toString())
                }) {

                override fun getParams(): Map<String, String?>? {
                    val params = HashMap<String, String>()
                    return params
                }

            }

        //Creating a Request Queue
        val requestQueue = Volley.newRequestQueue(this.context)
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