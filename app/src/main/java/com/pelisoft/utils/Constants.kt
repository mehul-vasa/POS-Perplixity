  package com.pelisoft.utils

import android.Manifest
import com.pelisoft.BuildConfig
import java.util.Arrays

object Constants {

    //CONFIG
    const val apiTimeOut = 5000;
    const val preferenceKey = "DNV"

    val permissionsRequired = arrayOf (
        Manifest.permission.READ_EXTERNAL_STORAGE,
        Manifest.permission.WRITE_EXTERNAL_STORAGE,
        Manifest.permission.ACCESS_COARSE_LOCATION,
        Manifest.permission.CAMERA,
        Manifest.permission.BLUETOOTH_SCAN,
        Manifest.permission.BLUETOOTH_CONNECT,
        Manifest.permission.BLUETOOTH_ADMIN,
        Manifest.permission.MANAGE_EXTERNAL_STORAGE
    )


    const val decimalPattern = "#.###";
    const val serverDateFormat = "yyyy-MM-dd";
    const val normalDateFormat = "dd-MM-yyyy";
    const val dateTimeFormat = "yyyy-MM-dd HH:mm:ss";

    const val UPI_ID = "mehulvasa213.mv-1@okicici";


    //SHARED PREFERENCE KEYS
    const val isUserLoggedIn = "isUserLoggedIn";
    const val isNotificationOn = "isNotificationOn";
    const val role = "role";
    const val userId = "userId";
    const val organizationId = "organizationId";
    const val organizationName = "organizationName";
    const val organizationLogo = "organizationLogo";
    const val appLanguage = "appLanguage";
    const val showLockScreen = "showLockScreen";
    const val permissionStatus = "permissionStatus"

    const val brandSyncTime = "brandSyncTime"
    const val categorySyncTime = "categorySyncTime"
    const val treatmentsSyncTime = "treatmentsSyncTime"
    const val treatmentProductsSyncTime = "treatmentProductSyncTime"
    const val productSyncTime = "productSyncTime"

    const val printerName = "printerName"
    const val printerAddress = "printerAddress"
    const val printerType = "printerType"
    //SHARED PREFERENCE KEYS

    private const val domain = BuildConfig.API_DOMAIN

    private const val apiUrl = domain + "app/"

    const val loginUrl = apiUrl + "login_api.php";
    const val saleUrl = apiUrl + "saleProduct_api.php";
    const val getProductListUrl = apiUrl + "getProductList_api.php";
    const val getDashboardDataUrl = apiUrl + "dashboard_api.php";
    const val deleteProductUrl = apiUrl + "deleteProduct_api.php";
    const val deleteMasterUrl = apiUrl + "deleteMaster_api.php";
    const val getCustomersUrl = apiUrl + "getCustomers_api.php";
    const val addCustomerUrl = apiUrl + "addCustomer_api.php";
    const val deleteSaleRecordUrl = apiUrl + "deleteSaleRecord_api.php";
    //    const val getApprovalsUrl = apiUrl + "getApprovals_api.php";
    //    const val changeApprovalStatusUrl = apiUrl + "changeApprovalStatus_api.php";
    //    const val placeOrderUrl = apiUrl + "place_order_api.php";
    //    const val getOrdersListUrl = apiUrl + "getOrders_api.php";

    const val uploadNotificationsUrl = apiUrl + "uploadNotifications_api.php";
    const val fetchNotificationsUrl = apiUrl + "fetchNotifications_api.php";
    const val addStockUrl = apiUrl + "addStock_api.php";
    const val addProductUrl = apiUrl + "addProduct_api.php";
    const val searchItemFromBarcodeUrl = apiUrl + "searchItemFromBarcode_api.php";

    const val getCategoriesListUrl = apiUrl + "getAllCategories_api.php";


    const val getAllBrandsUrl = apiUrl + "getAllBrands_api.php";
    const val addBrandsUrl = apiUrl + "addBrands_api.php";
    const val addCategoryUrl = apiUrl + "addCategory_api.php";
    const val getCustomerSaleReportUrl = apiUrl + "getCustomerSaleReport_api.php";
    const val updateSaleRecordUrl = apiUrl + "updateSaleRecord_api.php";

    const val getProductDetailUrl = apiUrl + "getProductDetail_api.php";
    const val editProductUrl = apiUrl + "editProduct_api.php";
    const val generateBarCodeUrl = apiUrl + "generateBarCode_api.php";
    const val editVariantUrl = apiUrl + "editVariant_api.php";
    const val addVariantUrl = apiUrl + "addVariants_api.php";


    //PATIENT AND TREATMENT
    const val addTreatmentsUrl = apiUrl + "addTreatments_api.php";
    const val getAllTreatmentsUrl = apiUrl + "getAllTreatments_api.php";
    const val addPatientUrl = apiUrl + "addPatient_api.php";
    const val addPatientHistoryUrl = apiUrl + "addPatientHistory_api.php";
    const val getPatientHistoryUrl = apiUrl + "getPatientHistory_api.php";
    const val getAllPatientsUrl = apiUrl + "getAllPatients_api.php";
    const val getAllTreatmentProductsUrl = apiUrl + "getAllTreatmentProducts_api.php";
    const val addTreatmentProductUrl = apiUrl + "addTreatmentProduct_api.php";
    //PATIENT AND TREATMENT


    const val getSaleReportUrl = apiUrl + "reports/getSalesReport.php";
    const val getYearlySaleReportUrl = apiUrl + "reports/getYearlyReport.php";
    const val getEmployeeSalesReport = apiUrl + "reports/getEmployeeSalesReport.php";
    const val getTodaySaleReportUrl = apiUrl + "reports/getTodaySalesReport_api.php";


    val months: List<String> = Arrays.asList(
      "January", "February", "March", "April", "May", "June",
      "July", "August", "September", "October", "November", "December"
    )

}

object Roles {
    const val SALE_PERSON = "1"
    const val ADMIN = "2"
    const val SUPER_ADMIN = "3"
}

object DISCOUNT_CATEGORY {
  const val VARIANT = "variant"
  const val PRODUCT = "product"
}

object DISCOUNTS {
  const val FLAT = "₹"
  const val PERCENTAGE = "%"
}
