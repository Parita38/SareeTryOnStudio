package com.example.sareesstudio.adapter

import android.app.Activity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import coil.imageLoader
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.facewixlatest.ApiUtils.APIConstant
import com.example.sareesstudio.R
import com.example.sareesstudio.Viewmodel.SareeCateDataModel
import com.example.sareesstudio.databinding.ItemCategoryBinding
import java.util.*
import kotlin.collections.ArrayList

class SareeCategoryAdapter(context: Activity, imageList: ArrayList<SareeCateDataModel.Data>,
                           clickListener: itemClickListener) : RecyclerView.Adapter<RecyclerView.ViewHolder>()
    {

       private var imagesList: ArrayList<SareeCateDataModel.Data> = arrayListOf()
       private var activity: Activity? = null
       private var clickListener: itemClickListener? = null
        private var selectedPosition: Int = -1

        init {
            this.activity = context
            this.imagesList = imageList
            this.clickListener = clickListener
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            val binding: ItemCategoryBinding = DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.item_category, parent, false
            )
            return  RecyclerViewViewHolder(binding)
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            val itemData: SareeCateDataModel.Data = imagesList.get(position)
            val viewHolder: RecyclerViewViewHolder = holder as RecyclerViewViewHolder
            itemData.let {
                activity?.let { it2 ->
                    viewHolder.bindItem(
                        it2, it, position,selectedPosition
                    )
                }
            }
            // Change border based on selection
            if (position == selectedPosition) {
                viewHolder.binding.icCategory.setBackgroundResource(R.drawable.bg_circle_border_purple)
            } else {
                viewHolder.binding.icCategory.setBackgroundResource(R.drawable.bg_circle_border_light_gray)
            }
            // Handle item selection
            viewHolder.itemView.setOnClickListener {
                val previousPosition = selectedPosition
                selectedPosition = position
                notifyItemChanged(previousPosition) // Reset previous selection
                notifyItemChanged(selectedPosition) // Highlight current selection
                clickListener?.itemClick(itemData) // Trigger click listener
            }
        }

        override fun getItemCount(): Int {
            return imagesList.size
        }

        override fun getItemViewType(position: Int): Int {
            return position
        }


        interface itemClickListener{
            fun itemClick(itemData: SareeCateDataModel.Data)
        }

        fun resetSelection() {
            val previousPosition = selectedPosition
            selectedPosition = -1
            if (previousPosition != -1) {
                notifyItemChanged(previousPosition) // Reset previous selection
            }
        }

        class RecyclerViewViewHolder(binding: ItemCategoryBinding) :
            RecyclerView.ViewHolder(binding.getRoot()) {
            var binding: ItemCategoryBinding

            init {
                this.binding = binding
            }

            fun bindItem(activity: Activity,itemData: SareeCateDataModel.Data,position: Int,selectedPosition: Int) {
                binding.txtCatName.text = itemData.category_name
                val filePath= itemData.category_image.split("/")
                    val fileName = filePath.get(filePath.size -1)
                    val folderName = filePath.get(filePath.size -2)
                    try{
                        val imageLoader = binding.icCategory.context.imageLoader
                        val request = ImageRequest.Builder(activity)
                            .diskCachePolicy(CachePolicy.ENABLED)
                            .data(APIConstant.BASE_IMAGE_URL+folderName+"/"+fileName)
                            .target(binding.icCategory)
                            .build()
                        val disposable = imageLoader.enqueue(request)
                    }catch (e: Exception){
                        e.printStackTrace()
                    }
                binding.executePendingBindings()
            }
        }
    }

