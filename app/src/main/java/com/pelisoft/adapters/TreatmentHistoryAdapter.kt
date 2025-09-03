package com.pelisoft.adapters

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.recyclerview.widget.RecyclerView
import com.pelisoft.BuildConfig
import com.pelisoft.R
import com.pelisoft.fragments.ImageSliderDialogFragment
import com.pelisoft.models.PatientHistory
import com.pelisoft.utils.Utility.replacePlaceholder
import com.squareup.picasso.Picasso

import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import kotlin.collections.ArrayList


class TreatmentHistoryAdapter(
    private val context: AppCompatActivity,
    private val list: ArrayList<PatientHistory>,
) : RecyclerView.Adapter<TreatmentHistoryAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val containerView = LayoutInflater.from(parent.context).inflate(R.layout.adapter_treatment_history_list, parent, false);
        return ViewHolder(containerView);
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val patient = list[position]

        holder.visitDateTV.text = "Visit Date : ${patient.date}"
        holder.treatmentGivenTV.text = "${context.resources.getString(R.string.productsGiven)} : ${patient.treatmentGiven}"
        holder.patientRemarkTV.text = "${context.resources.getString(R.string.patientRemark)} : ${patient.patientRemark}"
        holder.remarkTV.text = "${context.resources.getString(R.string.remark)} : ${patient.remark}"

        if(patient.treatmentGiven.isEmpty()) {
            holder.treatmentGivenTV.visibility = View.GONE
        } else if(patient.patientRemark.isEmpty()) {
            holder.patientRemarkTV.visibility = View.GONE
        } else if(patient.remark.isEmpty()) {
            holder.remarkTV.visibility = View.GONE
        }

        Picasso.get().load(patient.images[0]).placeholder(R.drawable.placeholder_user).into(holder.imageIV)

        holder.imageIV.tag = position
        holder.imageIV.setOnClickListener {

            val dialog = ImageSliderDialogFragment.newInstance(list[it.tag as Int].images, 0) // Pass the image list and position
            dialog.show(context.supportFragmentManager, "ImageSliderDialog")
        }

        holder.shareBtn.tag = position
        holder.shareBtn.setOnClickListener {

            var msg = context.resources.getString(R.string.whatsappMsg)
            msg = replacePlaceholder(msg, "%CustomerName%", patient.patient.name)
            msg = replacePlaceholder(msg, "%Age%", patient.patient.age)
            msg = replacePlaceholder(msg, "%TreatmentType%", patient.patient.treatmentName)
            msg = replacePlaceholder(msg, "%TreatmentDuration%", "Duration Here")
            msg = replacePlaceholder(msg, "%Products%", patient.treatmentGiven)

            val imageUris = ArrayList<Uri>()
            val remoteUrls = list[it.tag as Int].images

            for ((index, url) in remoteUrls.withIndex()) {
                // Use Picasso to download and save the image locally
                Picasso.get()
                    .load(url)
                    .into(object : com.squareup.picasso.Target {
                        override fun onBitmapLoaded(bitmap: Bitmap?, from: Picasso.LoadedFrom?) {
                            bitmap?.let {
                                try {
                                    // Save the bitmap locally
                                    val file = File(context.getExternalFilesDir(null), "image_$index.jpg")
                                    val outputStream = FileOutputStream(file)
                                    bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
                                    outputStream.flush()
                                    outputStream.close()

                                    // Convert the file to URI
                                    val uri = FileProvider.getUriForFile(
                                        context,
                                        "${BuildConfig.APPLICATION_ID}.fileprovider",
                                        file
                                    )
                                    imageUris.add(uri)

                                    // Once all images are ready, share them
                                    if (imageUris.size == remoteUrls.size) {
                                        shareToSpecificNumber(msg, patient.patient.contact, imageUris)
                                    }
                                } catch (e: IOException) {
                                    e.printStackTrace()
                                }
                            }
                        }

                        override fun onBitmapFailed(e: Exception?, errorDrawable: Drawable?) {
                            e?.printStackTrace()
                        }

                        override fun onPrepareLoad(placeHolderDrawable: Drawable?) {
                            // Optional: Handle image loading state
                        }
                    })
            }


                // Or use shareToSpecificNumber(patientVisit) to send directly
        }




//        holder.shareBtn.setOnClickListener {
//
//            var msg = context.resources.getString(R.string.whatsappMsg)
//            msg = replacePlaceholder(msg, "%CustomerName%", patient.patient.name)
//            msg = replacePlaceholder(msg, "%Age%", patient.patient.age)
//            msg = replacePlaceholder(msg, "%TreatmentType%", patient.patient.treatmentName)
//            msg = replacePlaceholder(msg, "%TreatmentDuration%", "Duration Here")
//            msg = replacePlaceholder(msg, "%Products%", patient.treatmentGiven)
//
//            val imageUris = ArrayList<Uri>()
//
//            val remoteUrls = list[it.tag as Int].images
//
//            for ((index, url) in remoteUrls.withIndex()) {
//                // Use Picasso to download and save the image locally
//                Picasso.get()
//                    .load(url)
//                    .into(object : com.squareup.picasso.Target {
//                        override fun onBitmapLoaded(bitmap: Bitmap?, from: Picasso.LoadedFrom?) {
//                            bitmap?.let {
//                                try {
//                                    // Save the bitmap locally
//                                    val file = File(context.getExternalFilesDir(null), "image_$index.jpg")
//                                    val outputStream = FileOutputStream(file)
//                                    bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
//                                    outputStream.flush()
//                                    outputStream.close()
//
//                                    // Convert the file to URI
//                                    val uri = FileProvider.getUriForFile(
//                                        context,
//                                        "${BuildConfig.APPLICATION_ID}.fileprovider",
//                                        file
//                                    )
//                                    imageUris.add(uri)
//
//                                    // Once all images are ready, share them
//                                    if (imageUris.size == remoteUrls.size) {
//                                        shareContentWithChooser(imageUris, context, msg)
//                                    }
//                                } catch (e: IOException) {
//                                    e.printStackTrace()
//                                }
//                            }
//                        }
//
//                        override fun onBitmapFailed(e: Exception?, errorDrawable: Drawable?) {
//                            e?.printStackTrace()
//                        }
//
//                        override fun onPrepareLoad(placeHolderDrawable: Drawable?) {
//                            // Optional: Handle image loading state
//                        }
//                    })
//            }
//
//
//
//        }

    }


//    private fun shareToSpecificNumber(msg: String, contact: String) {
//        try {
//
//            // Create intent with specific phone number
//            val uri = Uri.parse("https://api.whatsapp.com/send?phone=${contact}&text=${Uri.encode(msg)}")
//            val intent = Intent(Intent.ACTION_VIEW, uri)
//            context.startActivity(intent)
//
//        } catch (e: Exception) {
//            Toast.makeText(
//                context,
//                "Error opening WhatsApp",
//                Toast.LENGTH_SHORT
//            ).show()
//        }
//    }

    private fun shareToSpecificNumber(msg: String, contact: String, mediaUris: ArrayList<Uri>) {

        try {
            // First send the message
            val messageIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                setPackage("com.whatsapp.w4b")
                putExtra("jid", "91${contact}@s.whatsapp.net")
                putExtra(Intent.EXTRA_TEXT, msg)
            }
            context.startActivity(messageIntent)

            // Then send the images without any caption
            val postDelayed = Handler(Looper.getMainLooper()).postDelayed({
                val imageIntent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                    type = "image/*"
                    setPackage("com.whatsapp.w4b")
                    putExtra("jid", "91${contact}@s.whatsapp.net")

                    // Add the images without any caption
                    putParcelableArrayListExtra(Intent.EXTRA_STREAM, mediaUris)
                }
                context.startActivity(imageIntent)
            }, 1000) // 1 second delay to ensure message is sent first

        } catch (e: Exception) {
            Toast.makeText(
                context,
                "Error opening WhatsApp: ${e.message}",
                Toast.LENGTH_SHORT
            ).show()
        }

//        try {
//            // Create intent for sharing multiple images
//            val shareIntent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
//                type = "image/*"
//                setPackage("com.whatsapp")
//
//                // Add the images
//                val imageUris = ArrayList<Uri>()
//                mediaUris.forEach { uri ->
//                    imageUris.add(uri)
//                }
//                putParcelableArrayListExtra(Intent.EXTRA_STREAM, imageUris)
//
//                // Add the message
//                putExtra(Intent.EXTRA_TEXT, msg)
//
//                // Add phone number as extra
//                putExtra("jid", "${917974470504}@s.whatsapp.net")
//            }
//
//            context.startActivity(shareIntent)
//
//        } catch (e: Exception) {
//            Toast.makeText(
//                context,
//                "Error opening WhatsApp: ${e.message}",
//                Toast.LENGTH_SHORT
//            ).show()
//
//
//        }
    }

    // Example usage in your activity


    private fun shareContentWithChooser(mediaUris: ArrayList<Uri>, context: Context, message : String) {
        try {
            // Create an Intent for sharing multiple images
            val intent = Intent(Intent.ACTION_SEND_MULTIPLE)
            intent.type = "image/*"
            intent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, mediaUris)
            intent.putExtra(Intent.EXTRA_TEXT, message)

            // Launch a chooser to let the user pick the app
            val chooserIntent = Intent.createChooser(intent, "Share via")
            context.startActivity(chooserIntent)
        } catch (e: Exception) {
            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun shareToWhatsApp(mediaUris: ArrayList<Uri>, context: Context) {
        try {
            // Check if WhatsApp or WhatsApp Business is installed
            val packageManager = context.packageManager
            val standardWhatsApp = "com.whatsapp"
            val businessWhatsApp = "com.whatsapp.w4b"

            val isStandardWhatsAppInstalled =
                try {
                    packageManager.getPackageInfo(standardWhatsApp, PackageManager.GET_ACTIVITIES)
                    true
                } catch (e: PackageManager.NameNotFoundException) {
                    false
                }

            val isBusinessWhatsAppInstalled =
                try {
                    packageManager.getPackageInfo(businessWhatsApp, PackageManager.GET_ACTIVITIES)
                    true
                } catch (e: PackageManager.NameNotFoundException) {
                    false
                }

            val targetPackage = when {
                isStandardWhatsAppInstalled -> standardWhatsApp
                isBusinessWhatsAppInstalled -> businessWhatsApp
                else -> throw Exception("WhatsApp not installed")
            }

            // Create the Intent
            val intent = Intent(Intent.ACTION_SEND_MULTIPLE)
            intent.type = "image/*"
            intent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, mediaUris)
            intent.putExtra(Intent.EXTRA_TEXT, "Here are the images!")
            intent.putExtra("jid", "917974470504@s.whatsapp.net") // Optional: Add recipient's number
            intent.setPackage(targetPackage)

            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }


    override fun getItemCount(): Int {
        return  list.size;
    }

    class ViewHolder(itemView : View) : RecyclerView.ViewHolder(itemView) {

        val imageIV : ImageView = itemView.findViewById(R.id.treatmentHistoryAdapter_imageIV)
        val shareBtn : ImageView = itemView.findViewById(R.id.treatmentHistoryAdapter_shareBtn)
        val visitDateTV : TextView = itemView.findViewById(R.id.treatmentHistoryAdapter_visitDateTV)
        val treatmentGivenTV : TextView = itemView.findViewById(R.id.treatmentHistoryAdapter_treatmentGivenTV)
        val patientRemarkTV : TextView = itemView.findViewById(R.id.treatmentHistoryAdapter_patientRemarkTV)
        val remarkTV : TextView = itemView.findViewById(R.id.treatmentHistoryAdapter_remarkTV)

    }

}