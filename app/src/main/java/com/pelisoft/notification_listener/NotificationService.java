package com.pelisoft.notification_listener;

import android.app.Notification;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.util.Log;

import androidx.localbroadcastmanager.content.LocalBroadcastManager;


import com.pelisoft.utils.DatabaseHelper;

import java.io.ByteArrayOutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;


public class NotificationService extends NotificationListenerService {

    Context context;
    DatabaseHelper dbHelper;

    @Override

    public void onCreate() {

        super.onCreate();
        context = getApplicationContext();

        dbHelper = new DatabaseHelper(context);

    }
    @Override

    public void onNotificationPosted(StatusBarNotification sbn) {


        Bundle extras;
        String title, text, pack, ticker;
        int id1;
        Bitmap id;

        try {

            pack = sbn.getPackageName();
            ticker ="";
            if(sbn.getNotification().tickerText !=null) {
                ticker = sbn.getNotification().tickerText.toString();
            }

            extras = sbn.getNotification().extras;
            title = extras.getString("android.title");
            text = extras.getCharSequence("android.text").toString();
//            id1 = sbn.getNotification().largeIcon;
            id = sbn.getNotification().largeIcon;
            text = URLEncoder.encode(text, "UTF-8");

            Long timeStamp = System.currentTimeMillis()/1000;

            ContentValues values = new ContentValues();
            values.put(dbHelper.KEY_notificationApp, pack);
            values.put(dbHelper.KEY_notificationMsg, text);
            values.put(dbHelper.KEY_notificationTitle, title);
            values.put(dbHelper.KEY_notificationTime,   timeStamp.toString());

            dbHelper.saveNotification(values);

            Intent msgrcv = new Intent("Msg");
            msgrcv.putExtra("package", pack);
            msgrcv.putExtra("ticker", ticker);
            msgrcv.putExtra("title", title);
            msgrcv.putExtra("text", text);
            if(id != null) {
                ByteArrayOutputStream stream = new ByteArrayOutputStream();
                id.compress(Bitmap.CompressFormat.PNG, 100, stream);
                byte[] byteArray = stream.toByteArray();
                msgrcv.putExtra("icon",byteArray);
            }
            LocalBroadcastManager.getInstance(context).sendBroadcast(msgrcv);

            Log.i("Package",pack);
            Log.i("Ticker",ticker);
            Log.i("Title",title);
            Log.i("Text",text);


        } catch (Exception e) {
            Log.d("SERVICE EXCEPTION", e.toString());
//            extras = ;
            title = "than than gopal";
            text = "than than gopal";
            pack = "than than gopal";
            ticker = "than than gopal";
//            id1 = extras.getInt(Notification.EXTRA_SMALL_ICON);
//            id = sbn.getNotification().largeIcon;
        }


    }

    @Override

    public void onNotificationRemoved(StatusBarNotification sbn) {
        Log.i("Msg","Notification Removed");

    }
}
