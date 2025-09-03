package com.pelisoft.fragments

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.pelisoft.PosActivity
import com.pelisoft.R
import com.pelisoft.adapters.CartAdapter
import com.pelisoft.models.CartItem
import com.pelisoft.utils.CartManager
import com.pelisoft.utils.CartUpdateListener


class CartBottomSheet(private val mActivity: Activity) : BottomSheetDialogFragment(), CartUpdateListener {

    private lateinit var cartAdapter: CartAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.bottomsheet_cart, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val closeBtn = view.findViewById<ImageView>(R.id.bottomSheet_cart_closeBtn)
        val saleBtn = view.findViewById<TextView>(R.id.bottomSheet_cart_saleBtn)
        val recyclerView = view.findViewById<RecyclerView>(R.id.bottomSheet_cartLV)


        cartAdapter = CartAdapter(this.context as Context)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = cartAdapter
        cartAdapter.submitList(CartManager.getCartItems())
        CartManager.addCartListener(this)

        if(mActivity !is PosActivity) {
            saleBtn.visibility = View.GONE
        }


        saleBtn.setOnClickListener {
            (mActivity as? PosActivity)?.saleBtn?.performClick()
            dismiss()
        }

        closeBtn.setOnClickListener {
            dismiss()
        }

        // Set up BottomSheetBehavior to enable peek state
        val bottomSheet = view.parent as View
        val behavior = BottomSheetBehavior.from(bottomSheet)

        behavior.peekHeight = 700 // Adjust the height you want for the peek

    }

    override fun onDestroyView() {
        super.onDestroyView()
        CartManager.removeCartListener(this)
    }

    override fun onCartUpdated(updatedCart: List<CartItem>, totalQty: Int, totalPrice: Double) {
        cartAdapter.submitList(updatedCart)
    }

}

