package com.example.sareesstudio.Home

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.app.Activity
import android.app.Dialog
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.graphics.Point
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.Display
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.request.RequestOptions
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.example.facewixlatest.ApiUtils.APICaller
import com.example.facewixlatest.ApiUtils.APIConstant
import com.example.sareesstudio.R
import com.example.sareesstudio.Viewmodel.SareeCateDataModel
import com.example.sareesstudio.Viewmodel.SareeCategoryDataRepository
import com.example.sareesstudio.Viewmodel.SareecategoryDataViewModel
import com.example.sareesstudio.Viewmodel.DressTryOnResultModel
import com.example.sareesstudio.adapter.SareeCategoryHorizontalAdapter
import com.example.sareesstudio.adapter.SareeItemsListAdapter
import com.example.sareesstudio.databinding.ActivitySareeTryOnBinding
import com.example.sareesstudio.utils.ViewControll
import jp.wasabeef.glide.transformations.BlurTransformation
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody.Part.Companion.createFormData
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class SareeTryOnActivity : AppCompatActivity() {

    private lateinit var sareeCatViewmodel: SareecategoryDataViewModel
    private lateinit var sareeTryOnBinding: ActivitySareeTryOnBinding
    private var capturedImageFilePath: String = ""
    private lateinit var sareeItemsAdapter: SareeItemsListAdapter
    private var popupWindow: Dialog? = null
    private var isFromOnCreate = true
    private var selectedCategory : SareeCateDataModel.Data? =null
    private var lastSareeTryOnResultData : DressTryOnResultModel? =null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        sareeTryOnBinding = ActivitySareeTryOnBinding.inflate(layoutInflater)
        setContentView(sareeTryOnBinding.root)
        sareeCatViewmodel = ViewModelProvider(this).get(SareecategoryDataViewModel::class.java)
        capturedImageFilePath = intent.extras?.getString("capture_photo").toString()
        initView()
    }

    private fun initView() {
        Glide.with(this).asBitmap().load(File(capturedImageFilePath))
            .transform(BlurTransformation(25,12))
            .apply(RequestOptions.diskCacheStrategyOf(DiskCacheStrategy.NONE))
            .skipMemoryCache(true)
            .into(sareeTryOnBinding.imgBlurBg)
        Glide.with(this).asBitmap().load(File(capturedImageFilePath))
            .apply(RequestOptions.diskCacheStrategyOf(DiskCacheStrategy.NONE))
            .skipMemoryCache(true)
            .into(sareeTryOnBinding.imgCaptured)
        sareeCatViewmodel.getSelectedCatItem()
        sareeCatViewmodel.selectedCatItem.observe(this) { catItemData ->
            if (catItemData != null) {
                selectedCategory = catItemData
                if (catItemData.sarees.isNotEmpty()) {
                    sareeItemsAdapter =
                        SareeItemsListAdapter(this, catItemData.sarees) { sareeItemData ->
                            val filePath = sareeItemData.image_url.split("/")
                            val fileName = filePath.get(filePath.size - 1)
                            val folderName = filePath.get(filePath.size - 2)
                            val sareeUrl = APIConstant.BASE_IMAGE_URL + folderName + "/" + fileName
                            startFaceSwapProcess(sareeUrl, sareeItemData.id)
                        }
                    sareeTryOnBinding.recyclerSareeItems.adapter = sareeItemsAdapter
                    if (isFromOnCreate) {
                        val filePath = catItemData.sarees.get(0).image_url.split("/")
                        val fileName = filePath.get(filePath.size - 1)
                        val folderName = filePath.get(filePath.size - 2)
                        val sareeUrl = APIConstant.BASE_IMAGE_URL + folderName + "/" + fileName
                        startFaceSwapProcess(sareeUrl, catItemData.sarees.get(0).id)
                        sareeItemsAdapter.resetSelectionPosition(0)
                        isFromOnCreate = false
                    }
                }
            }
            sareeCatViewmodel.getAllCatList()
        }

        sareeCatViewmodel.allSareeCategoryList.observe(this) { allSareeCatList ->
            if (allSareeCatList.isNotEmpty()) {
                val sareeCatAdapter =
                    SareeCategoryHorizontalAdapter(this, allSareeCatList,
                        object : SareeCategoryHorizontalAdapter.itemClickListener {
                            override fun itemClick(
                                itemData: SareeCateDataModel.Data,
                                position: Int
                            ) {
                                SareeCategoryDataRepository.setSelectedSareeCatData(itemData)
                                sareeCatViewmodel.getSelectedCatItem()
                            }
                        })
                sareeTryOnBinding.recyclerCatItems.adapter = sareeCatAdapter
               allSareeCatList.forEachIndexed { index, data ->
                   if(selectedCategory!=null){
                       if(selectedCategory?.category_id.equals(data.category_id)){
                           sareeCatAdapter.resetSelectionPosition(index)
                           return@forEachIndexed
                       }
                   }
               }
            }
        }

        sareeTryOnBinding.llToolbar.icDone.setOnClickListener {
            lastSareeTryOnResultData?.let { it1 -> gotoNextScreen(it1) }
        }
        sareeTryOnBinding.llToolbar.icBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun startFaceSwapProcess(sareeUrl: String, sareeTryOnID: String) {
        lastSareeTryOnResultData = null
        sareeTryOnBinding.llToolbar.icDone.isVisible = false
        val selectedImageFile = File(capturedImageFilePath)
        popupWindow = File(capturedImageFilePath).let { showFaceSwapProcessPopup(sareeUrl, it) }
        sareeTryOnID.let {
            if (selectedImageFile != null) {
                fetchSareeFaceSwapData(
                    this, selectedImageFile,
                    sareeTryOnID
                )
            } else {
                Toast.makeText(
                    this,
                    "Please select valid image for saree try on!",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    fun fetchSareeFaceSwapData(activity: Activity, imgFile: File, garmentId: String) {
        try {
            Log.e("garmentId===", "" + garmentId)
            val requestBody = imgFile.asRequestBody("image".toMediaTypeOrNull())
            val imageMultiPart = requestBody.let {
                createFormData("uploadthisimage", imgFile.name, it)
            }
            val deviceId =
                Settings.Secure.getString(activity.contentResolver, Settings.Secure.ANDROID_ID)
            val hashMapData: HashMap<String, RequestBody> = HashMap<String, RequestBody>()
            hashMapData.put(
                APIConstant.Parameter.WIX_USER,
                ViewControll.convertStringToRequestBody(deviceId)
            )
            hashMapData.put(
                APIConstant.Parameter.GARMENT_ID,
                ViewControll.convertStringToRequestBody(garmentId)
            )
            SareeCategoryDataRepository.uploadUserImageAPI(
                hashMapData,
                imageMultiPart,
                object : APICaller.APICallBack {
                    override fun <T> onSuccess(modelclass: T): Class<T>? {
                        val getModelClass = modelclass as DressTryOnResultModel
                        if (getModelClass.status.equals("error")) {
                            Toast.makeText(
                                this@SareeTryOnActivity,
                                getModelClass.tryon_image,
                                Toast.LENGTH_SHORT
                            ).show()
                            return null
                        }
                        if (getModelClass.tryon_image.isEmpty()) {
                            Toast.makeText(
                                this@SareeTryOnActivity,
                                APIConstant.fileNotSupported,
                                Toast.LENGTH_SHORT
                            ).show()
                            return null
                        }
                        lastSareeTryOnResultData = getModelClass
                        changeSareeTryOnResult(getModelClass.tryon_image)
                        return null
                    }

                    override fun onFailure() {
                       dismissPopup()
                        Toast.makeText(
                            this@SareeTryOnActivity,
                            APIConstant.fileNotSupported,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                })
        } catch (e: Exception) {
            dismissPopup()
            Log.e("faceswap==", "" + e.message)
            Toast.makeText(this, "" + e.message, Toast.LENGTH_SHORT).show()
        }

    }

    private fun gotoNextScreen(sareeTryOnResultData:DressTryOnResultModel){
        val intent = Intent(this@SareeTryOnActivity, SaveSareeFaceSwapActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        intent.putExtra("data", sareeTryOnResultData)
        startActivity(intent)
    }

    private fun changeSareeTryOnResult(sareeUrl: String) {
        Glide.with(this).asBitmap().load(sareeUrl)
            .transform(BlurTransformation(25,25))
            .apply(RequestOptions.diskCacheStrategyOf(DiskCacheStrategy.NONE))
            .skipMemoryCache(true)
            .into(sareeTryOnBinding.imgBlurBg)

        Glide.with(this)
            .asBitmap()
            .load(sareeUrl)
            .into(object : CustomTarget<Bitmap>() {
                override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
                    // Use the bitmap here
                    sareeTryOnBinding.imgCaptured.setImageBitmap(resource)
                    dismissPopup()
                    sareeTryOnBinding.llToolbar.icDone.isVisible = true
                }

                override fun onLoadCleared(placeholder: Drawable?) {
                    // Handle cleanup if necessary
                }
            })
    }

    private fun dismissPopup(){
        if (popupWindow != null && popupWindow?.isShowing == true) {
            popupWindow?.dismiss()
            popupWindow = null
        }
    }

    private fun showFaceSwapProcessPopup(
        sareeImagUrl: String,
        selectedFaceFile: File
    ): Dialog {
        // Inflate the custom layout for the popup window
        val dialog = Dialog(this)
        dialog.setCancelable(false)
        dialog.setCanceledOnTouchOutside(false)
        dialog.setContentView(R.layout.popup_face_swap_loading)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.window?.setDimAmount(0.7f)
        dialog.window?.setLayout(
            getPopupWidth(this),
            WindowManager.LayoutParams.WRAP_CONTENT
        )
        dialog.window?.setWindowAnimations(R.style.DialogAnimation)
        try {
            Glide.with(this).asBitmap().load(sareeImagUrl)
                .apply(RequestOptions.diskCacheStrategyOf(DiskCacheStrategy.NONE))
                .skipMemoryCache(true)
                .placeholder(ViewControll.setSimmerDrawble(this))
                .into(dialog.findViewById(R.id.img_theme))
            Glide.with(this).asBitmap().load(selectedFaceFile)
                .apply(RequestOptions.diskCacheStrategyOf(DiskCacheStrategy.NONE))
                .skipMemoryCache(true)
                .placeholder(ViewControll.setSimmerDrawble(this))
                .into(dialog.findViewById(R.id.img_user_face))
        } catch (e: Exception) {
            e.printStackTrace()
        }
        rotate_Clockwise(dialog.findViewById(R.id.img_swap))
        dialog.show()
        return dialog
    }

    fun getPopupWidth(activity: Activity): Int {
        val display: Display = activity.getWindowManager().getDefaultDisplay()
        val size = Point()
        display.getSize(size)
        val width = size.x
        return width - 100
    }

    fun rotate_Clockwise(view: View) {
        val rotate = ObjectAnimator.ofFloat(view, "rotation", 0f, 180f)
        rotate.repeatCount = ValueAnimator.INFINITE
        rotate.duration = 500
        rotate.start()
    }

}

