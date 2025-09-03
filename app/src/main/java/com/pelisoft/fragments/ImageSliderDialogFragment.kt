package com.pelisoft.fragments

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.ImageButton
import android.widget.ImageView
import androidx.fragment.app.DialogFragment
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.pelisoft.R
import com.pelisoft.adapters.ImageSliderAdapter

class ImageSliderDialogFragment: DialogFragment() {

    private lateinit var imageList: List<String>
    private var initialPosition: Int = 0

    companion object {
        fun newInstance(imageList: List<String>, position: Int): ImageSliderDialogFragment {
            val fragment = ImageSliderDialogFragment()
            val args = Bundle()
            args.putStringArrayList("imageList", ArrayList(imageList))
            args.putInt("initialPosition", position)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_image_slider, container, false)
    }

    override fun onStart() {
        super.onStart()
        val dialog = dialog
        dialog?.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))  // Set background as transparent
            setDimAmount(0.5f)  // Dim amount (can be adjusted)
            addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)  // Make sure dimming is applied
        }
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        imageList = arguments?.getStringArrayList("imageList") ?: emptyList()
        initialPosition = arguments?.getInt("initialPosition") ?: 0

        val viewPager: ViewPager2 = view.findViewById(R.id.viewPager)
        val indicator: TabLayout = view.findViewById(R.id.indicator)
        val closeButton: ImageView = view.findViewById(R.id.closeButton)

        // Set up adapter
        val adapter = ImageSliderAdapter(requireContext(), imageList)
        viewPager.adapter = adapter
        viewPager.setCurrentItem(initialPosition, false)

        // Set up TabLayoutMediator for indicators
        TabLayoutMediator(indicator, viewPager) { _, _ -> }.attach()

        // Close button
        closeButton.setOnClickListener {
            dismiss()
        }
    }

    override fun getTheme(): Int = R.style.FullScreenDialog
}