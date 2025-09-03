package com.pelisoft.notification_listener

import android.app.Activity
import android.content.Intent
import android.os.Parcelable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.pelisoft.R
import com.pelisoft.models.Notification
import com.pelisoft.models.UserNotifications



class NotificationAdapter(
    private val context: Activity,
    private val itemList: ArrayList<Notification>
) : RecyclerView.Adapter<NotificationAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val containerView = LayoutInflater.from(parent.context).inflate(
            R.layout.adapter_notifcation,
            parent,
            false
        );
        return ViewHolder(containerView);
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val records = itemList[position];

        holder.titleTV.text = records.title
        holder.msgTV.text = records.msg
        holder.timeTV.text = records.time

    }

    override fun getItemCount(): Int {
        return  itemList.size;
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val titleTV : TextView = itemView.findViewById(R.id.adapter_notification_titleTV)
        val msgTV : TextView = itemView.findViewById(R.id.adapter_notification_msgTV)
        val timeTV : TextView = itemView.findViewById(R.id.adapter_notification_timeTV)

    }


}