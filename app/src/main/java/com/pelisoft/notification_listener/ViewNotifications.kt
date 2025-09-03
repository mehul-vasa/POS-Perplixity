package com.pelisoft.notification_listener

import android.app.ProgressDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.ContextMenu
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.*
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Response
import com.android.volley.RetryPolicy
import com.android.volley.VolleyError
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.pelisoft.BaseActivity
import com.pelisoft.R
import com.pelisoft.models.Notification
import com.pelisoft.models.UserNotifications
import com.pelisoft.utils.Constants
import com.pelisoft.utils.Utility
import org.json.JSONException
import org.json.JSONObject


class ViewNotifications : BaseActivity() {

    private lateinit var list: RecyclerView
    private lateinit var adapter: NotificationListAdapter
    private lateinit var modelList: ArrayList<UserNotifications>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setView(
            R.layout.activity_view_notifications,
            resources.getString(R.string.notificationSettings)
        )

        list = findViewById(R.id.list)
        modelList = ArrayList<UserNotifications>()

        list.layoutManager = LinearLayoutManager(this);
        list.setHasFixedSize(true)
        adapter = NotificationListAdapter(this, modelList)
        list.adapter = adapter

        val params = HashMap<String, String>()
        params.put("requestUserId", Utility.getSharedPreference(this, Constants.userId))
//        params.put("requestDeviceId", Utility.getSharedPreference(this, Constants.userId))
        params.put("requestDeviceId", Utility.getDeviceId(contentResolver))
        fetchNotificationsFromApi(params)

//        LocalBroadcastManager.getInstance(this).registerReceiver(onNotice, new IntentFilter("Msg"));

        registerForContextMenu(settingsBtn)
        settingsBtn.visibility = View.VISIBLE
        settingsBtn.setOnClickListener(View.OnClickListener {

            val popupMenu: PopupMenu = PopupMenu(this,it)
            popupMenu.menuInflater.inflate(R.menu.settings_menu,popupMenu.menu)
            popupMenu.setOnMenuItemClickListener(PopupMenu.OnMenuItemClickListener { item ->
                when(item.itemId) {
                    R.id.settingsMenu_settings ->
                        startActivity(Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"))

                    R.id.settingsMenu_copyDeviceId ->
                        copyDeviceIdToClipboard()

                    R.id.settingsMenu_enterDeviceId ->
                        openDeviceIdBottomSheet()


                }
                true
            })
            popupMenu.show()

            Log.e("status", "menu clicked")

        })

    }

    private fun openDeviceIdBottomSheet() {
        val view: View = layoutInflater.inflate(R.layout.bottomsheet_enter_deviceid, null)
        view.minimumHeight = 500
        val crossBtn =view.findViewById<ImageView>(R.id.bottomSheet_addCustomer_crossBtn)
        val submitBtn = view.findViewById<TextView>(R.id.bottomSheet_addCustomer_submitBtn)
        var addProductBottomSheet = BottomSheetDialog(this)

        addProductBottomSheet.setContentView(view)
        addProductBottomSheet.show()
        crossBtn.setOnClickListener { addProductBottomSheet.dismiss() }

    }


    private fun copyDeviceIdToClipboard() {

        val clipboard: ClipboardManager =
            getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("deviceId", Utility.getDeviceId(contentResolver))
        clipboard.setPrimaryClip(clip)
        Toast.makeText(this, "Device ID copied", Toast.LENGTH_SHORT).show()

    }


    private fun fetchNotificationsFromApi(params: HashMap<String, String>) {

        val pd = ProgressDialog(this)
        pd.setMessage("Loading")
        pd.setCancelable(false)
        pd.show()

        val url: String = Constants.fetchNotificationsUrl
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
                            Log.e("result", result)
                            val json = JSONObject(result)
                            if (json.getString("success") == "1") {

                                val recordsArray = json.getJSONArray("records")

                                for (i in 0 until recordsArray.length()) {
                                    val recordsObject = recordsArray.getJSONObject(i)
                                    val source = recordsObject.getString("key")
                                    val notificationsJson = recordsObject.getJSONArray("value")
                                    val notificationList = ArrayList<Notification>()

                                    for (j in 0 until notificationsJson.length()) {
                                        val model = Notification()
                                        model.title =
                                            notificationsJson.getJSONObject(j).getString("title")
                                        model.msg =
                                            notificationsJson.getJSONObject(j).getString("msg")
                                        model.source = notificationsJson.getJSONObject(j).getString(
                                            "source"
                                        )
                                        model.time =
                                            notificationsJson.getJSONObject(j).getString("time")
                                        notificationList.add(model)
                                    }

                                    val userNotification = UserNotifications(
                                        source,
                                        notificationList
                                    )
                                    modelList.add(userNotification)
                                    adapter.notifyDataSetChanged()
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
                    Log.e("fetch notif params", params.toString())
                    return params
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



//    private BroadcastReceiver onNotice= new BroadcastReceiver() {
//
//        @Override
//        public void onReceive(Context context, Intent intent) {
//            String pack = intent.getStringExtra("package");
//            String title = intent.getStringExtra("title");
//            String text = intent.getStringExtra("text");
//            //int id = intent.getIntExtra("icon",0);
//
//            Context remotePackageContext = null;
//            try {
////                remotePackageContext = getApplicationContext().createPackageContext(pack, 0);
////                Drawable icon = remotePackageContext.getResources().getDrawable(id);
////                if(icon !=null) {
////                    ((ImageView) findViewById(R.id.imageView)).setBackground(icon);
////                }
//                byte[] byteArray =intent.getByteArrayExtra("icon");
//                Bitmap bmp = null;
//                if(byteArray !=null) {
//                    bmp = BitmapFactory.decodeByteArray(byteArray, 0, byteArray.length);
//                }
//                //TODO manage bitmap here if required..
//                Notification model = new Notification();
//                model.setTitle(title);
//                model.setSource(pack);
//                model.setTime("time here");
//                //TODO set time here
//                model.setMsg(text);
//
//                if(modelList !=null) {
//                    modelList.add(model);
//                    adapter.notifyDataSetChanged();
//                }else {
//                    modelList = new ArrayList<Notification>();
//                    modelList.add(model);
//                    adapter = new CustomListAdapter(getApplicationContext(), modelList);
//                    list=(ListView)findViewById(R.id.list);
//                    list.setAdapter(adapter);
//                }
//
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//    };

}