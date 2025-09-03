package com.pelisoft.utils;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;


import com.pelisoft.models.Brands;
import com.pelisoft.models.Category;
import com.pelisoft.models.Notification;
import com.pelisoft.models.Product;
import com.pelisoft.models.ProductVariant;
import com.pelisoft.models.TreatmentProducts;
import com.pelisoft.models.Treatments;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final int DB_VERSION = 1;
    private static final String DB_NAME = "stockManager.db";

    //-------------------------------NOTIFICATION TABLE STARTS--------------------------------------
    public final static String TABLE_NOTIFICATIONS = "notifications";
    public final static String KEY_notificationId = "notification_id";
    public final static String KEY_notificationApp = "notification_app";
    public final static String KEY_notificationTitle = "notification_title";
    public final static String KEY_notificationMsg = "notification_msg";
    public final static String KEY_notificationTime = "notification_time";

    //-------------------------------NOTIFICATION TABLE ENDS----------------------------------------


    //-------------------------------CATEGORY TABLE STARTS------------------------------------------
    public final static String TABLE_CATEGORY = "category";
    public final static String KEY_categoryId = "category_id";
    public final static String KEY_categoryName = "category_name";

    //-------------------------------CATEGORY TABLE ENDS--------------------------------------------


    //-------------------------------BRANDS TABLE STARTS--------------------------------------
    public final static String TABLE_BRANDS = "brands";
    public final static String KEY_brandId = "brand_id";
    public final static String KEY_brandName = "brand_name";

    //-------------------------------BRANDS TABLE ENDS--------------------------------------



    //-------------------------------TREATMENT TABLE STARTS--------------------------------------
    public final static String TABLE_TREATMENT = "treatments";
    public final static String KEY_treatmentId = "treatment_id";
    public final static String KEY_treatmentName = "treatment_name";

    //-------------------------------TREATMENT TABLE ENDS--------------------------------------


    //-------------------------------TREATMENT PRODUCTS TABLE STARTS--------------------------------
    public final static String TABLE_TREATMENT_PRODUCTS = "treatment_products";
    public final static String KEY_treatmentProductId = "product_id";
    public final static String KEY_treatmentProductName = "product_name";

    //-------------------------------TREATMENT PRODUCTS TABLE ENDS--------------------------------



    //-------------------------------PRODUCTS TABLE STARTS--------------------------------------
    public final static String TABLE_PRODUCTS = "products";
    public final static String KEY_productId = "product_id";
    public final static String KEY_productName = "product_name";
    public final static String KEY_productCode = "product_code";
    public final static String KEY_productQty = "product_qty";
    public final static String KEY_productRate = "product_rate";
    public final static String KEY_productImage = "product_image";
    //-------------------------------PRODUCTS TABLE ENDS--------------------------------------

    //-------------------------------PRODUCTS VARIANT TABLE STARTS--------------------------------------
    public final static String TABLE_VARIANTS = "product_variants";
    public final static String KEY_variantId = "variant_id";
    public final static String KEY_variantName = "variant_name";
    public final static String KEY_variantSize = "variant_size";
    public final static String KEY_variantQtyAvailable = "variant_qty";
    public final static String KEY_variantPrice = "variant_price";
    public final static String KEY_variantBarcode = "variant_barcode";
    //-------------------------------PRODUCTS VARIANT TABLE ENDS--------------------------------------




    //COMMON KEYS
    public final static String KEY_status = "status";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL(QueryHelper.NOTIFICATION_TABLE_QUERY);
        db.execSQL(QueryHelper.CATEGORY_TABLE_QUERY);
        db.execSQL(QueryHelper.BRAND_TABLE_QUERY);
        db.execSQL(QueryHelper.TREATMENT_TABLE_QUERY);
        db.execSQL(QueryHelper.TREATMENT_PRODUCTS_TABLE_QUERY);
        db.execSQL(QueryHelper.PRODUCT_TABLE_QUERY);
        db.execSQL(QueryHelper.PRODUCT_TABLE_QUERY);
        db.execSQL(QueryHelper.VARIANT_TABLE_QUERY);

        Log.d("CREATE NOTIFICATION TABLE", QueryHelper.NOTIFICATION_TABLE_QUERY);
        Log.d("CREATE CATEGORY TABLE", QueryHelper.CATEGORY_TABLE_QUERY);
        Log.d("CREATE BRAND TABLE", QueryHelper.BRAND_TABLE_QUERY);
        Log.d("CREATE TREATMENT TABLE", QueryHelper.TREATMENT_TABLE_QUERY);
        Log.d("CREATE TREATMENT PRODUCT TABLE", QueryHelper.TREATMENT_PRODUCTS_TABLE_QUERY);
        Log.d("CREATE PRODUCT TABLE", QueryHelper.PRODUCT_TABLE_QUERY);
        Log.d("CREATE VARIANT TABLE", QueryHelper.VARIANT_TABLE_QUERY);

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

//        if(oldVersion == 3 && newVersion == 4) {
//            // Drop older table if existed
//            db.execSQL("DROP TABLE IF EXISTS " + TABLE_CATEGORY);
//            db.execSQL("DROP TABLE IF EXISTS " + TABLE_BRANDS);
//            db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTIFICATIONS);
//            db.execSQL("DROP TABLE IF EXISTS " + TABLE_TREATMENT);
//            db.execSQL("DROP TABLE IF EXISTS " + TABLE_TREATMENT_PRODUCTS);
//            db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCTS);
//            onCreate(db);
//            // Create tables again
//        }
//
//        if(newVersion == 5) {
//            db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCTS);
//            db.execSQL(QueryHelper.PRODUCT_TABLE_QUERY);
//        }
//
//        if(newVersion == 7) {
//            db.execSQL("DROP TABLE IF EXISTS " + TABLE_VARIANTS);
//            db.execSQL(QueryHelper.VARIANT_TABLE_QUERY);
//        }

    }


    public void saveNotification (ContentValues values) {
        this.getWritableDatabase().insert(TABLE_NOTIFICATIONS, null, values);
        Log.d("DATABASE STATUS", "NOTIFICATION INSERTED");
    }

    @SuppressLint("Range")
    public ArrayList<Notification> getAllNotifications() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor data = db.rawQuery( "select * from " + TABLE_NOTIFICATIONS, null );

        ArrayList<Notification> notifications = new ArrayList<>();

        if(data.moveToFirst()) {
            do {
                Notification model = new Notification();
                model.setTitle(data.getString(data.getColumnIndex(KEY_notificationTitle)));
                model.setMsg(data.getString(data.getColumnIndex(KEY_notificationMsg)));
                model.setSource(data.getString(data.getColumnIndex(KEY_notificationApp)));
                model.setTime(data.getString(data.getColumnIndex(KEY_notificationTime)));
                notifications.add(model);
            } while (data.moveToNext());

        }

        return notifications;
    }

    public void saveCategories (Category category) {

        SQLiteDatabase db = this.getReadableDatabase();
        try {
            db.beginTransaction();
            ContentValues values = new ContentValues();

            values.put(KEY_categoryId, category.getId());
            values.put(KEY_categoryName, category.getName());
            values.put(KEY_status, category.getStatus());

            db.insertWithOnConflict(TABLE_CATEGORY, null, values, SQLiteDatabase.CONFLICT_REPLACE);
            values.clear();
            Log.e("DB STATUS", "Category inserted");
            db.setTransactionSuccessful();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            db.endTransaction();
            closeDb();
        }
    }

    @SuppressLint("Range")
    public ArrayList<Category> getCategories() {
        SQLiteDatabase db = this.getReadableDatabase();

        String sql = "SELECT * FROM "+ TABLE_CATEGORY  + " WHERE " + KEY_status + " = ? " ;
        Cursor data = db.rawQuery(sql , new String[] {"active"});

        ArrayList<Category> categories = new ArrayList<>();
        if(data.moveToFirst()) {
            do {
                 Category model = new Category(
                        data.getString(data.getColumnIndex(KEY_categoryId)),
                        data.getString(data.getColumnIndex(KEY_categoryName)),
                        data.getString(data.getColumnIndex(KEY_status))
                );
                categories.add(model);
            } while (data.moveToNext());
        }
        data.close();
        return categories;
    }


    public void saveBrand (Brands brand) {

        SQLiteDatabase db = this.getReadableDatabase();
        try {
            db.beginTransaction();
            ContentValues values = new ContentValues();
            values.put(KEY_brandId, brand.getId());
            values.put(KEY_brandName, brand.getName());
            values.put(KEY_status, brand.getStatus());
            db.insertWithOnConflict(TABLE_BRANDS, null, values, SQLiteDatabase.CONFLICT_REPLACE);
            values.clear();
            Log.e("DB STATUS", "Brand inserted");
            db.setTransactionSuccessful();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            db.endTransaction();
            closeDb();
        }
    }

    @SuppressLint("Range")
    public ArrayList<Brands> getBrands() {
        SQLiteDatabase db = this.getReadableDatabase();


        String sql = "SELECT * FROM "+ TABLE_BRANDS  + " WHERE " + KEY_status + " = ? " ;
        Cursor data = db.rawQuery(sql , new String[] {"active"});
        ArrayList<Brands> brands = new ArrayList<>();

        if(data.moveToFirst()) {
            do {
                Brands model = new Brands(
                        data.getString(data.getColumnIndex(KEY_brandId)),
                        data.getString(data.getColumnIndex(KEY_brandName)),
                        data.getString(data.getColumnIndex(KEY_status))
                );
                brands.add(model);
            } while (data.moveToNext());
        }
        data.close();
        return brands;
    }

    public void saveTreatments (Treatments category) {

        SQLiteDatabase db = this.getReadableDatabase();
        try {
            db.beginTransaction();
            ContentValues values = new ContentValues();

            values.put(KEY_treatmentId, category.getId());
            values.put(KEY_treatmentName, category.getName());
            values.put(KEY_status, category.getStatus());

            db.insertWithOnConflict(TABLE_TREATMENT, null, values, SQLiteDatabase.CONFLICT_REPLACE);
            values.clear();
            Log.e("DB STATUS", "Treatment inserted");
            db.setTransactionSuccessful();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            db.endTransaction();
            closeDb();
        }
    }

    @SuppressLint("Range")
    public ArrayList<Treatments> getTreatments() {
        SQLiteDatabase db = this.getReadableDatabase();

        String sql = "SELECT * FROM " + TABLE_TREATMENT  + " WHERE " + KEY_status + " = ? " ;
        Cursor data = db.rawQuery(sql , new String[] {"active"});
        ArrayList<Treatments> treatments = new ArrayList<>();

        if(data.moveToFirst()) {
            do {
                Treatments model = new Treatments(
                        data.getString(data.getColumnIndex(KEY_treatmentId)),
                        data.getString(data.getColumnIndex(KEY_treatmentName)),
                        data.getString(data.getColumnIndex(KEY_status))
                );
                treatments.add(model);
            } while (data.moveToNext());
        }
        data.close();
        return treatments;
    }

    public void saveTreatmentProducts (TreatmentProducts category) {

        SQLiteDatabase db = this.getReadableDatabase();
        try {
            db.beginTransaction();
            ContentValues values = new ContentValues();

            values.put(KEY_treatmentProductId, category.getId());
            values.put(KEY_treatmentProductName, category.getName());
            values.put(KEY_status, category.getStatus());

            db.insertWithOnConflict(TABLE_TREATMENT_PRODUCTS, null, values, SQLiteDatabase.CONFLICT_REPLACE);
            values.clear();
            Log.e("DB STATUS", "Treatment Product Inserted");
            db.setTransactionSuccessful();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            db.endTransaction();
            closeDb();
        }
    }

    @SuppressLint("Range")
    public ArrayList<TreatmentProducts> getTreatmentProducts() {
        SQLiteDatabase db = this.getReadableDatabase();

        String sql = "SELECT * FROM " + TABLE_TREATMENT_PRODUCTS  + " WHERE " + KEY_status + " = ? " ;
        Cursor data = db.rawQuery(sql , new String[] {"active"});
        ArrayList<TreatmentProducts> treatments = new ArrayList<>();

        if(data.moveToFirst()) {
            do {
                TreatmentProducts model = new TreatmentProducts(
                        data.getString(data.getColumnIndex(KEY_treatmentProductId)),
                        data.getString(data.getColumnIndex(KEY_treatmentProductName)),
                        data.getString(data.getColumnIndex(KEY_status))
                );
                treatments.add(model);
            } while (data.moveToNext());
        }
        data.close();
        return treatments;
    }

    public void saveProducts (Product category) {

        SQLiteDatabase db = this.getReadableDatabase();
        try {
            db.beginTransaction();
            ContentValues values = new ContentValues();

            values.put(KEY_productId, category.getProductId());
            values.put(KEY_productName, category.getProductName());
            values.put(KEY_productCode, category.getProductCode());
            values.put(KEY_productImage, category.getImage());
            values.put(KEY_status, category.getStatus());

            for (ProductVariant variants : category.getVariants()) {
                ContentValues variantValue = new ContentValues();
                variantValue.put(KEY_variantId, variants.getVariantId());
                variantValue.put(KEY_productId, variants.getProductId());
                variantValue.put(KEY_variantName, variants.getVariantName());
                variantValue.put(KEY_variantPrice, variants.getPrice());
                variantValue.put(KEY_variantSize, variants.getSize());
                variantValue.put(KEY_variantQtyAvailable, variants.getQtyAvailable());
                variantValue.put(KEY_variantBarcode, variants.getBarcode());
                variantValue.put(KEY_status, variants.getStatus());
                db.insertWithOnConflict(TABLE_VARIANTS, null, variantValue, SQLiteDatabase.CONFLICT_REPLACE);
            }

            db.insertWithOnConflict(TABLE_PRODUCTS, null, values, SQLiteDatabase.CONFLICT_REPLACE);
            values.clear();
            Log.e("DB STATUS", "Product Inserted");
            db.setTransactionSuccessful();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            db.endTransaction();
            closeDb();
        }
    }

    @SuppressLint("Range")
    public ArrayList<Product> getProducts() {
        SQLiteDatabase db = this.getReadableDatabase();

        String sql = "SELECT * FROM " + TABLE_PRODUCTS  + " WHERE " + KEY_status + " = ? " ;
        Cursor data = db.rawQuery(sql , new String[] {"active"});
        ArrayList<Product> treatments = new ArrayList<>();

        if(data.moveToFirst()) {
            do {
                Product model = new Product(
                        data.getString(data.getColumnIndex(KEY_productId)),
                        data.getString(data.getColumnIndex(KEY_productName)),
                        data.getString(data.getColumnIndex(KEY_productCode)),
                        data.getString(data.getColumnIndex(KEY_productImage)),
                        data.getString(data.getColumnIndex(KEY_status)),
                        getVariants(data.getString(data.getColumnIndex(KEY_productId)))
                );
                treatments.add(model);
            } while (data.moveToNext());
        }
        data.close();
        return treatments;
    }

    @SuppressLint("Range")
    public ArrayList<ProductVariant> getVariants(String productId) {
        SQLiteDatabase db = this.getReadableDatabase();
        //todo maange product id
        String sql = "SELECT * FROM " + TABLE_VARIANTS  + " WHERE " + KEY_status + " = ? " ;
        Cursor data = db.rawQuery(sql , new String[] {"active"});
        ArrayList<ProductVariant> treatments = new ArrayList<>();

        if(data.moveToFirst()) {
            do {
                    ProductVariant model = new ProductVariant(
                    data.getString(data.getColumnIndex(KEY_variantId)),
                    data.getString(data.getColumnIndex(KEY_productId)),
                    data.getString(data.getColumnIndex(KEY_variantName)),
                    data.getString(data.getColumnIndex(KEY_variantSize)),
                    data.getString(data.getColumnIndex(KEY_variantQtyAvailable)),
                    data.getString(data.getColumnIndex(KEY_variantPrice)),
                    data.getString(data.getColumnIndex(KEY_variantBarcode)),
                    data.getString(data.getColumnIndex(KEY_variantBarcode)),
                    data.getString(data.getColumnIndex(KEY_variantBarcode)),
                    //todo manage discount
                    data.getString(data.getColumnIndex(KEY_status))
                );
                treatments.add(model);
            } while (data.moveToNext());
        }
        data.close();
        return treatments;
    }

    public void deleteMaster(String id, String source) {

        String query = "DELETE FROM ";

        switch (source) {
            case "category" ->
                    query += " " + TABLE_CATEGORY + " WHERE " + KEY_categoryId + " = " + id;
            case "brand" -> query += " " + TABLE_BRANDS + " WHERE " + KEY_brandId + " = " + id;
            case "treatments" ->
                    query += " " + TABLE_TREATMENT + " WHERE " + KEY_treatmentId + " = " + id;
            case "treatmentProducts" ->
                    query += " " + TABLE_TREATMENT_PRODUCTS + " WHERE " + KEY_treatmentProductId + " = " + id;
        }

        SQLiteDatabase db = this.getReadableDatabase();
        db.execSQL(query);
        Log.e("STATUS", source + "(" + id + ") DELETED");

    }


    public void clearNotifications() {
        SQLiteDatabase db = this.getReadableDatabase();
        db.execSQL( "delete from " + TABLE_NOTIFICATIONS);

        Log.e("STATUS", "DATABASE CLEARED");

    }

    public void clearDatabase() {
        SQLiteDatabase db = this.getReadableDatabase();
        db.execSQL( "delete from " + TABLE_NOTIFICATIONS);
        db.execSQL( "delete from " + TABLE_CATEGORY);
        db.execSQL( "delete from " + TABLE_BRANDS);
        db.execSQL( "delete from " + TABLE_TREATMENT);
        db.execSQL( "delete from " + TABLE_TREATMENT_PRODUCTS);
        db.execSQL( "delete from " + TABLE_PRODUCTS);
        db.execSQL( "delete from " + TABLE_VARIANTS);
        Log.e("STATUS", "DATABASE CLEARED");
    }


    public void clearDB (Context context) {
        context.deleteDatabase(DB_NAME);
    }

    private void closeDb() {
        //close();
    }


}

class QueryHelper {

    public static final String NOTIFICATION_TABLE_QUERY = "CREATE TABLE IF NOT EXISTS " + DatabaseHelper.TABLE_NOTIFICATIONS +
            "(" + DatabaseHelper.KEY_notificationId + "  INTEGER PRIMARY KEY, " +
            DatabaseHelper.KEY_notificationApp + " VARCHAR, " +
            DatabaseHelper.KEY_notificationTitle + " VARCHAR, " +
            DatabaseHelper.KEY_notificationMsg + " TEXT, " +
            DatabaseHelper.KEY_notificationTime + " VARCHAR " +
            " );";


    public static final String CATEGORY_TABLE_QUERY = "CREATE TABLE IF NOT EXISTS " + DatabaseHelper.TABLE_CATEGORY +
            "(" + DatabaseHelper.KEY_categoryId + "  INTEGER PRIMARY KEY, " +
            DatabaseHelper.KEY_categoryName + " VARCHAR, " +
            DatabaseHelper.KEY_status + " TEXT CHECK("+ DatabaseHelper.KEY_status +" IN ('active', 'inactive'))" +
            " );";

    public static final String BRAND_TABLE_QUERY = "CREATE TABLE IF NOT EXISTS " + DatabaseHelper.TABLE_BRANDS +
            "(" + DatabaseHelper.KEY_brandId + "  INTEGER PRIMARY KEY, " +
            DatabaseHelper.KEY_brandName + " VARCHAR, " +
            DatabaseHelper.KEY_status + " TEXT CHECK("+ DatabaseHelper.KEY_status +" IN ('active', 'inactive'))" +
            " );";

    public static final String TREATMENT_TABLE_QUERY = "CREATE TABLE IF NOT EXISTS " + DatabaseHelper.TABLE_TREATMENT +
            "(" + DatabaseHelper.KEY_treatmentId + "  INTEGER PRIMARY KEY, " +
            DatabaseHelper.KEY_treatmentName + " VARCHAR, " +
            DatabaseHelper.KEY_status + " TEXT CHECK("+ DatabaseHelper.KEY_status +" IN ('active', 'inactive'))" +
            " );";

    public static final String TREATMENT_PRODUCTS_TABLE_QUERY = "CREATE TABLE IF NOT EXISTS " + DatabaseHelper.TABLE_TREATMENT_PRODUCTS +
            "(" + DatabaseHelper.KEY_treatmentProductId + "  INTEGER PRIMARY KEY, " +
            DatabaseHelper.KEY_treatmentProductName + " VARCHAR, " +
            DatabaseHelper.KEY_status + " TEXT CHECK("+ DatabaseHelper.KEY_status +" IN ('active', 'inactive'))" +
            " );";


    public static final String PRODUCT_TABLE_QUERY = "CREATE TABLE IF NOT EXISTS " + DatabaseHelper.TABLE_PRODUCTS +
            "(" + DatabaseHelper.KEY_productId + "  INTEGER PRIMARY KEY, " +
            DatabaseHelper.KEY_productName + " VARCHAR, " +
            DatabaseHelper.KEY_productCode + " VARCHAR, " +
            DatabaseHelper.KEY_productQty + " VARCHAR, " +
            DatabaseHelper.KEY_productRate + " VARCHAR, " +
            DatabaseHelper.KEY_productImage + " VARCHAR, " +
            DatabaseHelper.KEY_status + " TEXT CHECK("+ DatabaseHelper.KEY_status +" IN ('active', 'inactive'))" +
            " );";

    public static final String VARIANT_TABLE_QUERY = "CREATE TABLE IF NOT EXISTS " + DatabaseHelper.TABLE_VARIANTS +
            "(" + DatabaseHelper.KEY_variantId + "  INTEGER PRIMARY KEY, " +
            DatabaseHelper.KEY_productId + " INTEGER, " +
            DatabaseHelper.KEY_variantName + " VARCHAR, " +
            DatabaseHelper.KEY_variantPrice + " VARCHAR, " +
            DatabaseHelper.KEY_variantSize + " VARCHAR, " +
            DatabaseHelper.KEY_variantBarcode + " VARCHAR, " +
            DatabaseHelper.KEY_status + " TEXT CHECK("+ DatabaseHelper.KEY_status +" IN ('active', 'inactive'))" +
            " );";

}

