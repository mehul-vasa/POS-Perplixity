package com.pelisoft.models

import com.google.android.material.color.utilities.Variant
import java.io.Serializable


data class Product(val productId : String, val productName : String, val productCode : String,
                   val image : String, val status : String, val variants : ArrayList<ProductVariant> );

data class ProductVariant (val variantId : String, val productId : String, val variantName : String,
                           var size : String, val qtyAvailable : String, val price : String,
                           val barcode : String, val discount : String, var discountType : String,
                           val status : String) {
    init {
        discountType = if (discountType == "percentage") "%" else "\u20B9"
    }
}

data class CartItem(val variantId : String, val productId: String, val productName : String,
                    val imageUrl : String, var discount: String, var discountType: String,
                    var isDiscountApplied : Boolean = true, var qty: Int, val rate: String)

data class SaleRecords (val stockId : String, val productName : String, val quantitySold : String, val productPrice : String, val details : ArrayList<SaleRecordDetail>)
data class SaleRecordDetail (val trxId : String, val saleId : String, val customerName : String,
                             var unitsSold : String, var soldOn : String)

data class Customers (val customerId : String, val customerName : String, val customerContact : String) : Serializable

data class Approvals (val saleId : String, val productCode : String, val stockId : String,
                      val stockWeight : String, val customer : Customers)

data class OrdersModel (val orderId : String, val orderTitle : String, val orderDesc : String,
                        val deliveryDate : String, val orderDate : String, val orderStatus : String,
                        val customer : Customers )

data class UserNotifications (val source : String, val notifications : ArrayList<Notification>)

data class Brands(val id: String, val name: String, val status : String)
data class Treatments(val id: String, val name: String, val status : String)
data class TreatmentProducts(val id: String, val name: String, val status : String)
data class Category(val id: String, val name: String, val status : String)
data class Master(val id: String, val name: String)
data class CustomerSaleRecords(val date: String, val amount : String, val items: ArrayList<Product>)

data class SaleReportRecords (val productId: String, val productName : String, val quantitySold : String,
                              val amount : String, val percentage : Int)
data class YearlySaleReportRecords (val month : String, val qty : String, val amount : String, val details : ArrayList<SaleReportRecords>)
data class EmployeeSaleReportRecords (val employeeName : String, val qty : String, val amount : String, val percentage : Int, val details : ArrayList<SaleReportRecords>)

data class YearlySaleRecords (val month : String, val currentYear : YearlySaleReportRecords, val previousYear : YearlySaleReportRecords)

data class ProductItem (val productID : String, val productName : String, val productCode : String,
                        val brand : Brands, val category: Category, val discountCategory: String, val imageUrl : String,
                        val productVariants : ArrayList<ProductVariant> )

data class YearSaleData (val productId : String, var productName : String? = null, var currentYearQty : String? = null, var currentYearAmt : String? = null,
                         var previousYearQty : String? = null, var previousYearAmt : String? = null);


data class Patients (val id : String, val name : String, val treatmentName : String, val contact : String, val age : String, val gender : String,
                     val notes : String, val images : ArrayList<String>, val startDate : String) : Serializable

data class PatientHistory (val id : String, val patient : Patients, val remark : String, val treatmentGiven : String, val patientRemark : String, val date : String,
                     val followupDate : String, val images : ArrayList<String>)

data class Receipt (val invoiceID : String, val customer : Customers, val items : ArrayList<CartItem>)
data class PrintReport<T> (val reportType : String, val reportDuration : String, val items : ArrayList<T>)