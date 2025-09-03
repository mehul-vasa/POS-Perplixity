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
import com.pelisoft.models.UserNotifications



class NotificationListAdapter(
    private val context: Activity,
    private val itemList: ArrayList<UserNotifications>
) : RecyclerView.Adapter<NotificationListAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val containerView = LayoutInflater.from(parent.context).inflate(
            R.layout.adapter_notifcation_listner,
            parent,
            false
        );
        return ViewHolder(containerView);
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val records = itemList[position];

        holder.nameTV.text = records.source.toUpperCase()

        holder.viewContainer.setOnClickListener(View.OnClickListener { view ->
            val intent = Intent(context, NotificationDetailActivity::class.java)
            intent.putExtra("key", records.source)
            context.startActivity(intent)
        })

    }

    override fun getItemCount(): Int {
        return  itemList.size;
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val nameTV : TextView = itemView.findViewById(R.id.adapter_notification_sourceNameTV)
        val viewContainer : LinearLayout = itemView.findViewById(R.id.adapter_notification_viewHolder)

    }


}