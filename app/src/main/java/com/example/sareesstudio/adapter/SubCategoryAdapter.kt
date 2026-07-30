package com.example.sareesstudio.adapter

import android.app.Activity
import android.content.res.ColorStateList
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
import com.example.sareesstudio.Viewmodel.DressesTypeDataModel
import com.example.sareesstudio.Viewmodel.SareeCateDataModel
import com.example.sareesstudio.databinding.ItemCategoryBinding
import com.example.sareesstudio.databinding.ItemSubCategoryBinding
import java.util.*
import kotlin.collections.ArrayList

class SubCategoryAdapter(private val subcategoryList: ArrayList<DressesTypeDataModel.Data.Subcategory>,
                         private val onClickEvent:(DressesTypeDataModel.Data.Subcategory,Int)->Unit) : RecyclerView.Adapter<RecyclerView.ViewHolder>()
    {

        private var selectedPosition: Int = -1

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            val binding: ItemSubCategoryBinding = DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.item_sub_category, parent, false
            )
            return  RecyclerViewViewHolder(binding)
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            val itemData: DressesTypeDataModel.Data.Subcategory = subcategoryList.get(position)
            val viewHolder: RecyclerViewViewHolder = holder as RecyclerViewViewHolder
            viewHolder.bindItem(itemData)
            // Change border based on selection
            if (position == selectedPosition) {
                viewHolder.binding.rlSubcategory.backgroundTintList = ColorStateList.valueOf(
                    holder.binding.root.context.getColor(R.color.red))
            } else {
                viewHolder.binding.rlSubcategory.backgroundTintList = ColorStateList.valueOf(
                    holder.binding.root.context.getColor(R.color.yellow))
            }
            // Handle item selection
            viewHolder.itemView.setOnClickListener {
               selectedItemPosition(position)
            }
        }

        fun selectedItemPosition(position: Int){
            val previousPosition = selectedPosition
            selectedPosition = position
            notifyItemChanged(previousPosition) // Reset previous selection
            notifyItemChanged(selectedPosition) // Highlight current selection
            onClickEvent(subcategoryList.get(position),position) // Trigger click listener
        }

        override fun getItemCount(): Int {
            return subcategoryList.size
        }

        override fun getItemViewType(position: Int): Int {
            return position
        }


        fun resetSelection() {
            val previousPosition = selectedPosition
            selectedPosition = -1
            if (previousPosition != -1) {
                notifyItemChanged(previousPosition) // Reset previous selection
            }
        }

        class RecyclerViewViewHolder(binding: ItemSubCategoryBinding) :
            RecyclerView.ViewHolder(binding.getRoot()) {
            var binding: ItemSubCategoryBinding

            init {
                this.binding = binding
            }

            fun bindItem(itemData: DressesTypeDataModel.Data.Subcategory) {
                binding.txtCatName.text = itemData.name
                binding.executePendingBindings()
            }
        }
    }

