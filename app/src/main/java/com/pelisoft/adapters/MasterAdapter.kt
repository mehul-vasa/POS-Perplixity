package com.pelisoft.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.recyclerview.widget.RecyclerView
import com.pelisoft.R
import com.pelisoft.models.Master

import kotlin.collections.ArrayList


class MasterAdapter(
    private val context: Context,
    private val itemList: ArrayList<Master>,
    private val source: String,
    private val listener: RecyclerTouchListener,

    ) : RecyclerView.Adapter<MasterAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val containerView = LayoutInflater.from(parent.context).inflate(R.layout.adapter_master_detail, parent, false);
        return ViewHolder(containerView);
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val item = itemList[position];

        holder.masterNameTV.text = item.name

        holder.deleteBtn.tag = position
        holder.deleteBtn.setOnClickListener {
            listener.deleteMaster(source, itemList[it.tag.toString().toInt()].id)
        }

        holder.editBtn.tag = position
        holder.editBtn.setOnClickListener {
            listener.editMaster(source, itemList[it.tag.toString().toInt()])
        }


    }

    override fun getItemCount(): Int {
        return  itemList.size;
    }

    class ViewHolder(itemView : View) : RecyclerView.ViewHolder(itemView) {

        val masterNameTV : TextView = itemView.findViewById(R.id.masterDetailAdapter_nameTV)
        val deleteBtn : ImageView = itemView.findViewById(R.id.masterDetailAdapter_deleteBtn)
        val editBtn : ImageView = itemView.findViewById(R.id.masterDetailAdapter_editBtn)

    }

    interface  RecyclerTouchListener {
        fun deleteMaster(source : String, id : String)
        fun editMaster (source : String, item : Master)
    }

}