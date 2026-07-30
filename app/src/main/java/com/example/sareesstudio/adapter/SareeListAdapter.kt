package com.example.sareesstudio.adapter

import android.annotation.SuppressLint
import android.app.Activity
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
import com.example.sareesstudio.databinding.LlSareeImageListBinding
import com.example.sareesstudio.utils.ViewControll
import jp.wasabeef.glide.transformations.BlurTransformation

class SareeListAdapter(
    context: Activity, sareeCollectionImageList: ArrayList<SareeCateDataModel.Data.Sarees>) : RecyclerView.Adapter<RecyclerView.ViewHolder>()
    {

       private var sareeCollectionImageList: ArrayList<SareeCateDataModel.Data.Sarees> = arrayListOf()
       private var activity: Activity? = null

        init {
            activity = context
            this.sareeCollectionImageList = sareeCollectionImageList
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            val binding: LlSareeImageListBinding = DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.ll_saree_image_list, parent, false
            )
            return RecyclerViewViewHolder(binding,activity)
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            val itemData: SareeCateDataModel.Data.Sarees = sareeCollectionImageList.get(position)
            val viewHolder: RecyclerViewViewHolder = holder as RecyclerViewViewHolder
            itemData.let { viewHolder.bindItem(it,position) }
        }

        override fun getItemCount(): Int {
            return sareeCollectionImageList.size
        }

        override fun getItemViewType(position: Int): Int {
           return position
        }

        class RecyclerViewViewHolder(binding: LlSareeImageListBinding, activity: Activity?) :
            RecyclerView.ViewHolder(binding.getRoot()) {
            var binding: LlSareeImageListBinding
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
                        //for blur
                        Glide.with(activity)
                            .load(APIConstant.BASE_IMAGE_URL + folderName + "/" + fileName)
                            .transform(BlurTransformation(25,20))
                            .diskCacheStrategy(DiskCacheStrategy.ALL)
                            .into(binding.imgThemeItemBlur)

                        val imageLoader = binding.imgThemeItem.context.imageLoader
                        val request = ImageRequest.Builder(activity)
                            .diskCachePolicy(CachePolicy.ENABLED)
                            .data(APIConstant.BASE_IMAGE_URL+folderName+"/"+fileName)
                            .placeholder(ViewControll.setSimmerDrawble(activity))
                            .target(binding.imgThemeItem)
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