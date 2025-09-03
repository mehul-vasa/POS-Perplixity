package com.pelisoft.adapters

import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.pelisoft.BuildConfig
import com.pelisoft.R
import com.pelisoft.models.CartItem
import com.pelisoft.utils.CartManager
import com.pelisoft.utils.Utility
import com.squareup.picasso.Picasso
import okhttp3.internal.Util

class CartAdapter(private val context: Context) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    private val cartItems = mutableListOf<CartItem>()

    fun submitList(newCartItems: List<CartItem>) {
        cartItems.clear()
        cartItems.addAll(newCartItems)
        Handler(Looper.getMainLooper()).post {
            notifyDataSetChanged()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.adapter_cart, parent, false)
        return CartViewHolder(view)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {

        val product = cartItems[position]


        Picasso.get().load(BuildConfig.API_DOMAIN + product.imageUrl)
            .placeholder(R.drawable.placeholder_image).into(holder.imageIV)
        holder.productNameTV.text = product.productName
        holder.qtyTV.setText(product.qty.toString())
        val itemTotal = product.qty.toDouble() * product.rate.toDouble()
        holder.totalAmtTV.text = "${context.resources.getString(R.string.rupee)} $itemTotal"

        holder.addQtyBtn.tag = position
        holder.addQtyBtn.setOnClickListener {
            val item = cartItems[it.tag.toString().toInt()]
            CartManager.updateItemQuantity(item.variantId.toInt(), item.qty + 1)
        }

        holder.lessQtyBtn.tag = position
        holder.lessQtyBtn.setOnClickListener {
            val item = cartItems[it.tag.toString().toInt()]
            if (item.qty > 1) {
                CartManager.updateItemQuantity(item.variantId.toInt(), item.qty - 1)
            } else {
                CartManager.removeItem(item.variantId.toInt())
            }
        }

        // Update CartManager when user types manually
        val watcher = object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val inputQty = s.toString().toIntOrNull()
                if (inputQty != null && inputQty > 0 && inputQty != product.qty) {
                    product.qty = inputQty
                    CartManager.updateItemQuantity(product.variantId.toInt(), inputQty)
                }
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        }

        //CLOSING KEYBOARD ON CLICK OF ENTER BTN
        holder.qtyTV.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                val inputQty = holder.qtyTV.text.toString().toIntOrNull()
                if (inputQty != null && inputQty > 0) {
                    product.qty = inputQty
                    CartManager.updateItemQuantity(product.variantId.toInt(), inputQty)

                    Utility.hideKeyboard(context, holder.qtyTV)
                }
                true
            } else {
                false
            }
        }

        holder.qtyTV.addTextChangedListener(watcher)
        holder.qtyTextWatcher = watcher

        holder.deleteBtn.tag = position
        holder.deleteBtn.setOnClickListener {
            val item = cartItems[it.tag.toString().toInt()]
            CartManager.removeItem(item.variantId.toInt())
        }

        //DISCOUNT MANAGEMENT
        holder.discountCB.isChecked = product.isDiscountApplied
        holder.discountValueET.setText(product.discount)
        holder.discountType.text = product.discountType

        // Handle checkbox toggle
        holder.discountCB.tag = position
        holder.discountCB.setOnCheckedChangeListener { it, isChecked ->
            val item = cartItems[it.tag.toString().toInt()]
            CartManager.updateDiscount(item.variantId, item.discount, item.discountType, isChecked)
            //holder.txtTotalPrice.text = calculateDiscountedPrice(cartItem)
        }

        holder.discountValueET.tag = product
        // Handle discount modification correctly
        holder.discountValueET.removeTextChangedListener(holder.textWatcher) // Remove previous listener
        holder.textWatcher = object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val discount = s.toString()
                val currentCartItem = holder.discountValueET.tag as? CartItem
                if (currentCartItem != null) {
                    currentCartItem.discount = discount
                    CartManager.updateDiscount(currentCartItem.variantId, discount, currentCartItem.discountType, currentCartItem.isDiscountApplied)
                    Log.e("New discount", discount)
//                    holder.txtTotalPrice.text = calculateDiscountedPrice(currentCartItem)
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                Log.e("asd", "changing ${s}")}
        }
        holder.discountValueET.addTextChangedListener(holder.textWatcher)

        //todo manage discount type onclick listner.
        holder.discountType.tag = product
        holder.discountType.setOnClickListener {
            //todo show alert with list of available discount types.
            val types = context.resources.getStringArray(R.array.discountType)
            AlertDialog.Builder(context)
                .setTitle("Select Discount Type")
                .setItems(types) { _, which ->

//                    val newDiscountType = if(types[which] == "%") {
//                        "percentage"
//                    } else {
//                        "flat"
//                    }

                    if(types[which] != "%") {
                        (it as TextView).text = context.resources.getString(R.string.rupee)
                    } else {
                        (it as TextView).text = "%"
                    }

                    val newDiscountType = (it as TextView).text.toString()

                    val currentCartItem = cartItems[holder.adapterPosition]
                    if (currentCartItem.discountType != newDiscountType) {
                        currentCartItem.discountType = newDiscountType
                        CartManager.updateDiscount(currentCartItem.variantId, currentCartItem.discount, newDiscountType, currentCartItem.isDiscountApplied)
                    }

                    Log.e("asd", newDiscountType)

                }
                .setNegativeButton("Cancel", null)
                .show()
        }




    }

    override fun getItemCount(): Int = cartItems.size

    class CartViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imageIV : ImageView = view.findViewById(R.id.adapterCart_productImageIV)
        val productNameTV : TextView = view.findViewById(R.id.adapterCart_productNameTV)
        val qtyTV: EditText = view.findViewById(R.id.adapterCart_qtyTV)
        val addQtyBtn: ImageView = view.findViewById(R.id.adapterCart_qtyAddBtn)
        val lessQtyBtn: ImageView = view.findViewById(R.id.adapterCart_qtyLessBtn)
        val deleteBtn: ImageView = view.findViewById(R.id.adapterCart_deleteBtn)
        val totalAmtTV: TextView = view.findViewById(R.id.adapterCart_totalAmtTV)
        val discountCB: CheckBox = view.findViewById(R.id.adapterCart_discountCB)
        val discountValueET: EditText = view.findViewById(R.id.adapterCart_discountET)
        val discountType: TextView = view.findViewById(R.id.adapterCart_discountTypeET)

        var textWatcher: TextWatcher? = null
        var qtyTextWatcher: TextWatcher? = null
    }
}