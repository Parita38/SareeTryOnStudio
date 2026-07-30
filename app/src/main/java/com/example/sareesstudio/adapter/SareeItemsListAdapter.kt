package com.example.sareesstudio.adapter

import android.annotation.SuppressLint
import android.app.Activity
import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import coil.imageLoader
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.example.facewixlatest.ApiUtils.APIConstant
import com.example.sareesstudio.R
import com.example.sareesstudio.Viewmodel.SareeCateDataModel
import com.example.sareesstudio.databinding.ItemSareePhotoBinding
import com.example.sareesstudio.databinding.LlSareeImageListBinding
import com.example.sareesstudio.utils.ViewControll
import jp.wasabeef.glide.transformations.BlurTransformation

class SareeItemsListAdapter(
    context: Activity, sareeCollectionImageList: ArrayList<SareeCateDataModel.Data.Sarees>,
    private val onSareeItemClick:(SareeCateDataModel.Data.Sarees)->Unit) : RecyclerView.Adapter<RecyclerView.ViewHolder>()
    {

       private var sareeCollectionImageList: ArrayList<SareeCateDataModel.Data.Sarees> = arrayListOf()
       private var activity: Activity? = null
        private var currentIndex = 0
        private var selectedPosition: Int = -1

        init {
            activity = context
            this.sareeCollectionImageList = sareeCollectionImageList
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            val binding: ItemSareePhotoBinding = DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.item_saree_photo, parent, false
            )
            return RecyclerViewViewHolder(binding,activity)
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            val itemData: SareeCateDataModel.Data.Sarees = sareeCollectionImageList.get(position)
            val viewHolder: RecyclerViewViewHolder = holder as RecyclerViewViewHolder
            itemData.let { viewHolder.bindItem(it,position) }
            // Change border based on selection
            if (position == selectedPosition) {
                viewHolder.binding.llDressPhoto.setBackgroundResource(R.drawable.app_background_corner_red_border)
            } else {
                viewHolder.binding.llDressPhoto.setBackgroundResource(R.drawable.app_background_corner_5)
            }

            // Handle item selection
            viewHolder.itemView.setOnClickListener {
                val previousPosition = selectedPosition
                selectedPosition = position
                notifyItemChanged(previousPosition) // Reset previous selection
                notifyItemChanged(selectedPosition) // Highlight current selection
                onSareeItemClick(itemData)// Trigger click listener
            }
        }

        fun resetSelectionPosition(position: Int) {
            val previousPosition = selectedPosition
            selectedPosition = position
            if (previousPosition != -1) {
                notifyItemChanged(previousPosition) // Reset previous selection
            }
        }

        fun showNextSaree() {
            if (currentIndex < sareeCollectionImageList.size - 1) {
                currentIndex++
                onSareeItemClick(sareeCollectionImageList[currentIndex])
            }
        }

        fun showPreviousSaree() {
            if (currentIndex > 0) {
                currentIndex--
                onSareeItemClick(sareeCollectionImageList[currentIndex])
            }
        }

        override fun getItemCount(): Int {
            return 6
        }

        override fun getItemViewType(position: Int): Int {
           return position
        }

        class RecyclerViewViewHolder(binding: ItemSareePhotoBinding, activity: Activity?) :
            RecyclerView.ViewHolder(binding.getRoot()) {
            var binding: ItemSareePhotoBinding
            var activity: Activity

            init {
                this.binding = binding
                this.activity = activity!!
            }

            @SuppressLint("ObjectAnimatorBinding")
            fun bindItem(itemData: SareeCateDataModel.Data.Sarees, position: Int) {
                try {
                val filePath = itemData.image_url.split("/")
                val fileName = filePath.get(filePath.size - 1)
                val folderName = filePath.get(filePath.size - 2)
                    try{
                        val imageLoader = binding.imgSaree.context.imageLoader
                        val request = ImageRequest.Builder(activity)
                            .diskCachePolicy(CachePolicy.ENABLED)
                            .data(APIConstant.BASE_IMAGE_URL+folderName+"/"+fileName)
                            .placeholder(ViewControll.setSimmerDrawble(activity))
                            .target(binding.imgSaree)
                            .build()
                        val disposable = imageLoader.enqueue(request)
                    }catch (e: Exception){
                        e.printStackTrace()
                    }

                }catch (e: Exception) {
                    e.printStackTrace()
                }
                binding.executePendingBindings()
            }

        }

    }