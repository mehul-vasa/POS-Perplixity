package com.pelisoft.adapters

import android.content.Context
import android.graphics.drawable.Drawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseExpandableListAdapter
import android.widget.ImageView
import android.widget.TextView
import com.pelisoft.R


class CustomExpandableListAdapter(
    private val context: Context,
    private val listMenuHeaders: List<String>, // Header titles
    private val listSubMenus: HashMap<String, List<String>>, // Submenus mapped to headers
    private val headerIcons: ArrayList<Drawable> // Icons for headers
    ) : BaseExpandableListAdapter() {

    override fun getGroupCount(): Int {
        return listMenuHeaders.size
    }

    override fun getChildrenCount(groupPosition: Int): Int {
        return listSubMenus[listMenuHeaders[groupPosition]]?.size ?: 0
    }

    override fun getGroup(groupPosition: Int): Any {
        return listMenuHeaders[groupPosition]
    }

    override fun getChild(groupPosition: Int, childPosition: Int): Any? {
        return listSubMenus[listMenuHeaders[groupPosition]]?.get(childPosition)
    }

    override fun getGroupId(groupPosition: Int): Long {
        return groupPosition.toLong()
    }

    override fun getChildId(groupPosition: Int, childPosition: Int): Long {
        return childPosition.toLong()
    }

    override fun hasStableIds(): Boolean {
        return true
    }

    override fun getGroupView(
        groupPosition: Int,
        isExpanded: Boolean,
        convertView: View?,
        parent: ViewGroup
    ): View {
        val header = getGroup(groupPosition) as String
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.nav_menu_header, parent, false)

        val headerTextView: TextView = view.findViewById(R.id.lblListHeader)
        val headerIcon: ImageView = view.findViewById(R.id.headerIcon)

        headerTextView.text = header
        headerIcon.setImageDrawable(headerIcons[groupPosition]) // Set icon

        return view
    }

    override fun getChildView(
        groupPosition: Int,
        childPosition: Int,
        isLastChild: Boolean,
        convertView: View?,
        parent: ViewGroup
    ): View {
        val childText = getChild(groupPosition, childPosition) as String
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.nav_menu_item, parent, false)

        val txtListChild: TextView = view.findViewById(R.id.lblListItem)
        txtListChild.text = childText

        return view
    }

    override fun isChildSelectable(groupPosition: Int, childPosition: Int): Boolean {
        return true
    }
}

