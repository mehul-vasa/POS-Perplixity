package com.pelisoft.adapters

import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.pelisoft.R
import com.pelisoft.TreatmentDetailActivity
import com.pelisoft.models.Patients
import com.squareup.picasso.Picasso
import kotlin.collections.ArrayList


class TreatmentListAdapter(
    private val context: Context,
    private val list: ArrayList<Patients>,
) : RecyclerView.Adapter<TreatmentListAdapter.ViewHolder>() {

    private var filteredList = list as List<Patients>

    private var tempArrayList = ArrayList(list)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val containerView = LayoutInflater.from(parent.context).inflate(R.layout.adapter_treatment_plan_list, parent, false);
        return ViewHolder(containerView);
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val patient = filteredList[position]

        holder.patientNameTV.text = patient.name
        holder.treatmentNameTV.text = patient.treatmentName
        holder.treatmentStartDateTV.text = "${context.resources.getString(R.string.startDate)} : ${patient.startDate}"
        holder.treatmentFollowDateTV.text = ""

        Picasso.get().load(patient.images[0]).placeholder(R.drawable.placeholder_user).into(holder.patientImgIV)

        holder.viewHolder.tag = position
        holder.viewHolder.setOnClickListener {
            val selectedPatient = list[it.tag as Int]
            val asd = Intent(context, TreatmentDetailActivity::class.java)
            asd.putExtra("patient", selectedPatient)
            context.startActivity(asd)
        }

    }

    override fun getItemCount(): Int {
        return  filteredList.size;
    }

    class ViewHolder(itemView : View) : RecyclerView.ViewHolder(itemView) {

        val patientImgIV : ImageView = itemView.findViewById(R.id.treatmentListAdapter_patientImageIV)
        val patientNameTV : TextView = itemView.findViewById(R.id.treatmentListAdapter_patientNameTV)
        val treatmentNameTV : TextView = itemView.findViewById(R.id.treatmentListAdapter_treatmentNameTV)
        val treatmentStartDateTV : TextView = itemView.findViewById(R.id.treatmentListAdapter_treatmentDateTV)
        val treatmentFollowDateTV : TextView = itemView.findViewById(R.id.treatmentListAdapter_treatmentFollowUpTV)
        val viewHolder : CardView = itemView.findViewById(R.id.treatmentListAdapter_viewHolder)

    }

    fun filter(query: String) {

        filteredList = if (query.isEmpty()) {
            list
        } else {
            list.filter {
                it.name.contains(query, ignoreCase = true)
//                ||it.contact.contains(query, ignoreCase = true)
            }
        }
        notifyDataSetChanged()
    }

}