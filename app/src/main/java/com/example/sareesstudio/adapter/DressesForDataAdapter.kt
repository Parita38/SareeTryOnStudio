package com.example.sareesstudio.adapter

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import coil.imageLoader
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.example.facewixlatest.ApiUtils.APIConstant
import com.example.sareesstudio.R
import com.example.sareesstudio.Viewmodel.DressesForDataModel
import com.example.sareesstudio.Viewmodel.SareeCateDataModel
import com.example.sareesstudio.databinding.ItemCategoryBinding
import com.example.sareesstudio.databinding.ItemDressForBinding
import com.example.sareesstudio.utils.ViewControll
import java.util.*
import kotlin.collections.ArrayList

class DressesForDataAdapter(
    context: Activity, dressesForList: ArrayList<DressesForDataModel.Data>,
    private val clickListener: (DressesForDataModel.Data) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var dressesForList: ArrayList<DressesForDataModel.Data> = arrayListOf()
    private var activity: Activity? = null
    private var selectedPosition: Int = -1
    private var recyclerViewHeight: Int = 0  // Store RecyclerView height

    init {
        this.activity = context
        this.dressesForList = dressesForList
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val binding: ItemDressForBinding = DataBindingUtil.inflate(
            LayoutInflater.from(parent.context),
            R.layout.item_dress_for, parent, false
        )
        return RecyclerViewViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val itemData: DressesForDataModel.Data = dressesForList.get(position)
        val viewHolder: RecyclerViewViewHolder = holder as RecyclerViewViewHolder
        viewHolder.bindItem(itemData)
        // Change border based on selection
        /*if (position == selectedPosition) {
             viewHolder.binding.imgCard.setImageResource(R.drawable.border_selected)
         } else {
             viewHolder.binding.imgCard.setImageResource(R.drawable.border_unselected)
         }*/
        if (recyclerViewHeight > 0) {
            val itemHeight = recyclerViewHeight / itemCount  // Divide equally
            val layoutParams = holder.itemView.layoutParams
            layoutParams.height = itemHeight
            holder.itemView.layoutParams = layoutParams
        }
        // Handle item selection
        viewHolder.itemView.setOnClickListener {
            val previousPosition = selectedPosition
            selectedPosition = position
            notifyItemChanged(previousPosition) // Reset previous selection
            notifyItemChanged(selectedPosition) // Highlight current selection
            clickListener(itemData) // Trigger click listener
        }
    }

    override fun getItemCount(): Int {
        return dressesForList.size
    }

    override fun getItemViewType(position: Int): Int {
        return position
    }


    fun setRecyclerViewHeight(height: Int) {
        recyclerViewHeight = height
        notifyDataSetChanged()  // Refresh items when height is set
    }

    interface itemClickListener {
        fun itemClick(itemData: DressesForDataModel.Data)
    }

    fun resetSelection() {
        val previousPosition = selectedPosition
        selectedPosition = -1
        if (previousPosition != -1) {
            notifyItemChanged(previousPosition) // Reset previous selection
        }
    }

    class RecyclerViewViewHolder(binding: ItemDressForBinding) :
        RecyclerView.ViewHolder(binding.getRoot()) {
        var binding: ItemDressForBinding

        init {
            this.binding = binding
        }

        fun bindItem(itemData: DressesForDataModel.Data) {
//                binding.txtCatName.text = itemData.title
            try {
                val imageLoader = binding.imgCard.context.imageLoader
                val request = ImageRequest.Builder(binding.root.context)
                    .diskCachePolicy(CachePolicy.ENABLED)
                    .data(itemData.card_image)
                    .target(binding.imgCard)
                    .build()
                val disposable = imageLoader.enqueue(request)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            binding.executePendingBindings()
        }
    }
}

