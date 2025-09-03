package com.pelisoft.utils

import android.util.Log
import com.pelisoft.models.CartItem

object CartManager {
    private val cartItems = ArrayList<CartItem>()
    private val cartListeners = mutableListOf<CartUpdateListener>()

    fun addItem(item: CartItem) {
        Log.e("ASD", "4")
        val existingItem = cartItems.find { it.variantId == item.variantId }
        if (existingItem != null) {
            existingItem.qty += 1
        } else {
            cartItems.add(item)
        }
        notifyListeners()
    }

    fun updateItemQuantity(itemId: Int, newQuantity: Int) {
        cartItems.find { it.variantId.toInt() == itemId }?.qty = newQuantity
        notifyListeners()
    }

    // Update discount in the cart
    fun updateDiscount(variantId: String, newDiscount: String, newDiscountType : String, isApplied: Boolean) {
        cartItems.find { it.variantId == variantId }?.apply {
            discount = newDiscount
            discountType = newDiscountType
            isDiscountApplied = isApplied
        }
    }

    fun removeItem(itemId: Int) {
        cartItems.removeAll { it.variantId.toInt() == itemId }
        notifyListeners()
    }

    fun getCartItems(): ArrayList<CartItem> = cartItems

    fun getTotalQuantity(): Int {
        return cartItems.sumOf { it.qty }
    }

    fun getTotalPrice(): Double {
        return cartItems.sumOf { it.rate.toDouble() * it.qty }
    }

    private fun notifyListeners() {
        cartListeners.forEach { it.onCartUpdated(cartItems, getTotalQuantity(), getTotalPrice()) }
    }

    fun addCartListener(listener: CartUpdateListener) {
        cartListeners.add(listener)
    }

    fun removeCartListener(listener: CartUpdateListener) {
        cartListeners.remove(listener)
    }

    fun clearCart() {
        cartItems.clear()
        cartListeners.forEach { it.onCartUpdated(cartItems, getTotalQuantity(), getTotalPrice()) }
        Log.d("CART STATUS", "CART CLEARED")
    }
}

interface CartUpdateListener {
    fun onCartUpdated(updatedCart: List<CartItem>, totalQty: Int, totalPrice: Double)
}