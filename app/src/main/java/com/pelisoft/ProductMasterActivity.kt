package com.pelisoft

import android.app.Activity
import android.app.ProgressDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Response
import com.android.volley.RetryPolicy
import com.android.volley.VolleyError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.github.dhaval2404.imagepicker.ImagePicker
import com.pelisoft.adapters.PosItemAdapter
import com.pelisoft.models.CartItem
import com.pelisoft.models.Product
import com.pelisoft.models.ProductVariant
import com.pelisoft.utils.AddProductBottomSheet
import com.pelisoft.utils.Constants
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException

class ProductMasterActivity : BaseActivity(), PosItemAdapter.RecyclerTouchListener {

    private lateinit var adapter: PosItemAdapter
    private var productList = ArrayList<Product>()

    private lateinit var addProductDialog: AddProductBottomSheet


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setView(R.layout.activity_product_master, resources.getString(R.string.products))

        val itemGrid = findViewById<RecyclerView>(R.id.productMaster_itemGrid)

        adapter = PosItemAdapter(this, productList, this, "master")

        itemGrid.layoutManager = GridLayoutManager(this, 3)
        itemGrid.adapter = adapter

        getProductsApi()

        addBtn.visibility = View.VISIBLE
        addBtn.setOnClickListener {
            addProductDialog = AddProductBottomSheet(this, filePickerLauncher, dbHelper.categories, dbHelper.brands) { productItem ->

                val product = Product(
                    productItem.productID,
                    productItem.productName,
                    productItem.productCode,
                    productItem.imageUrl,
                    "",
                    productItem.productVariants
                )
                productList.add(product)
                Log.e("prod", productList.toString())
                adapter.notifyDataSetChanged()
            }
            addProductDialog.show()
        }


    }


    private val filePickerLauncher: ActivityResultLauncher<Intent> =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            //Image Uri will not be null for RESULT_OK
            val uri: Uri = result.data?.data!!
            // Use Uri object instead of File to avoid storage permissions
            try {
                val bitmap = MediaStore.Images.Media.getBitmap(contentResolver, uri)
                addProductDialog.setImage(bitmap)
                Log.e("File status", "selected")
            } catch (e: IOException) {
                e.printStackTrace()
            }
        } else if (result.resultCode == ImagePicker.RESULT_ERROR) {
            Toast.makeText(this, ImagePicker.getError(result.data), Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Task Cancelled", Toast.LENGTH_SHORT).show()
        }
    }


    private fun getProductsApi() {

        productList.clear()

        val pd = ProgressDialog(this)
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
                    Log.e("Product List Result ", "$result..")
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
                    val param = HashMap<String, String>()
                    param["type"] = "all"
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

    override fun onClickProductItem(item: CartItem) {
        val intent = Intent(this, ProductDetailActivity::class.java)
        intent.putExtra("productId", item.productId)
        intent.putExtra("productName", item.productName)
        startActivity(intent)
    }

}