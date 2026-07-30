package com.example.sareesstudio.Home

import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.provider.Settings
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import com.airbnb.lottie.LottieCompositionFactory
import com.airbnb.lottie.LottieDrawable
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.request.RequestOptions
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.example.facewixlatest.ApiUtils.APIConstant
import com.example.sareesstudio.R
import com.example.sareesstudio.Viewmodel.DressesTypeDataModel
import com.example.sareesstudio.Viewmodel.SareecategoryDataViewModel
import com.example.sareesstudio.Viewmodel.DressTryOnResultModel
import com.example.sareesstudio.adapter.DressItemsListAdapter
import com.example.sareesstudio.adapter.DressesTypeDataAdapter
import com.example.sareesstudio.adapter.SubCategoryAdapter
import com.example.sareesstudio.dialog.ShowErrorAlertDialog
import com.example.sareesstudio.databinding.ActivityDressTryOnBinding
import com.example.sareesstudio.dialog.CustomSareeUploadPhotoDialog
import com.example.sareesstudio.dialog.UploadPhotoDialog
import com.example.sareesstudio.utils.ViewControll
import jp.wasabeef.glide.transformations.BlurTransformation
import java.io.File

class DressTryOnActivity : AppCompatActivity() {

    private lateinit var sareeCatViewmodel: SareecategoryDataViewModel
    private lateinit var binding:ActivityDressTryOnBinding
    private var capturedImageFilePath: String = ""
    private var lastDressTryOnResultData : DressTryOnResultModel? =null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        binding = ActivityDressTryOnBinding.inflate(layoutInflater)
        setContentView(binding.root)
        sareeCatViewmodel = ViewModelProvider(this).get(SareecategoryDataViewModel::class.java)
        capturedImageFilePath = intent.extras?.getString("capture_photo").toString()
        initView()
    }

    private fun initView() {
        Glide.with(this).asBitmap().load(File(capturedImageFilePath))
            .transform(BlurTransformation(25,12))
            .apply(RequestOptions.diskCacheStrategyOf(DiskCacheStrategy.NONE))
            .skipMemoryCache(true)
            .into(binding.imgBlurBg)
        Glide.with(this).asBitmap().load(File(capturedImageFilePath))
            .apply(RequestOptions.diskCacheStrategyOf(DiskCacheStrategy.NONE))
            .skipMemoryCache(true)
            .into(binding.imgCaptured)
        getSelectedDressTypeItemsData()
        binding.llToolbar.imgAppLogo.isVisible = true
        binding.llToolbar.icDone.setOnClickListener{
            lastDressTryOnResultData?.let { it1 -> gotoNextScreen(it1) }
        }
        binding.llToolbar.icBack.setOnClickListener{
            onBackPressedDispatcher.onBackPressed()
        }
        binding.btnCaptureSaree.setOnClickListener({
            capturedSareeButtonClick()
        })
    }

    private fun getSelectedDressTypeItemsData() {
        sareeCatViewmodel.getSelectedDressType()
        sareeCatViewmodel.selectedDressType.observe(this) { dressTypeData ->
            if (dressTypeData != null) {
                setSubcategoryList(dressTypeData)
                if(dressTypeData.subcategory.isNotEmpty()){
                    sareeCatViewmodel.fetchDressesItemsData(dressTypeData.subcategory.get(0).items)
                }
            }
        }
        sareeCatViewmodel.dressesItemsListData.observe(this) { dressesItemList ->
            if (dressesItemList != null) {
                if(dressesItemList.isNotEmpty()){
                    val dressesItemAdapter = DressItemsListAdapter(this,dressesItemList){dressItemData->
                        val filePath = dressItemData.fullpath.split("/")
                        val fileName = filePath.get(filePath.size - 1)
                        val folderName = filePath.get(filePath.size - 2)
                        val dressUrl = APIConstant.BASE_IMAGE_URL+folderName+"/"+fileName
                        startFaceSwapProcess(dressUrl,dressItemData.garmentid)
                    }
                    binding.recyclerDressItems.adapter = dressesItemAdapter
                }
            }
        }
    }

    private fun setSubcategoryList(selectedDressType:DressesTypeDataModel.Data){
        val dressTypeSubcatAdapter = SubCategoryAdapter(selectedDressType.subcategory){selectedSubcategoryData,position->
            sareeCatViewmodel.fetchDressesItemsData(selectedSubcategoryData.items)
            binding.recyclerSubcategoryItems.scrollToPosition(position)
        }
        binding.recyclerSubcategoryItems.adapter = dressTypeSubcatAdapter
        if(selectedDressType.subcategory.isNotEmpty()){
            dressTypeSubcatAdapter.selectedItemPosition(0)
        }
    }

    private fun startFaceSwapProcess(dressUrl: String, dressTryOnID: String) {
        /*val bottomSheet = DressTryOnProcessDialog(dressUrl)
        bottomSheet.show(supportFragmentManager, "DressTryOnProcessDialog")*/
        ViewControll.diableActivityClick(this)
        binding.llDressTryOnProcess.llMainRoot.isVisible = true
        val selectedImageFile = File(capturedImageFilePath)
        setLottieDressTryOnAnimation(selectedImageFile)
        val deviceId = Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID)
        sareeCatViewmodel.fetchDressTryOnAPI(this,selectedImageFile,dressTryOnID,deviceId)
        sareeCatViewmodel.dressTryOnResultData.observe(this){tryOnResultData->
            if(tryOnResultData!=null){
                lastDressTryOnResultData = tryOnResultData
                resetAllOberserver()
                changeSareeTryOnResult(tryOnResultData.tryon_image)
            }
        }
        sareeCatViewmodel.error.observe(this){errorMsg->
            if(errorMsg!=null){
                var title = getString(R.string.no_clear_photo_detect)
                var message = getString(R.string.no_body_detect_msg)
                if(errorMsg.equals(APIConstant.serverTimeOut)){
                    title = getString(R.string.server_busy)
                    message = getString(R.string.server_traffic)
                }
                val alertDialog = ShowErrorAlertDialog(
                    ShowErrorAlertDialog.ImageSourceType.FromFile(selectedImageFile), title, message)
                alertDialog.show(supportFragmentManager, "ShowErrorAlertDialog")
                resetAllOberserver()
                binding.llDressTryOnProcess.llMainRoot.isVisible = false
                ViewControll.enableActivityClick(this)
            }
        }
    }

    private fun startCapturedSareePhotoTryOnProcess(selectedSareeImage:File) {
        /*val bottomSheet = DressTryOnProcessDialog(dressUrl)
        bottomSheet.show(supportFragmentManager, "DressTryOnProcessDialog")*/
        ViewControll.diableActivityClick(this)
        binding.llDressTryOnProcess.llMainRoot.isVisible = true
        setLottieDressTryOnAnimation(selectedSareeImage)
        val deviceId = Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID)
        sareeCatViewmodel.fetchCustomSareeTryOnAPI(this,selectedSareeImage,deviceId)
        sareeCatViewmodel.dressTryOnResultData.observe(this){tryOnResultData->
            if(tryOnResultData!=null){
                lastDressTryOnResultData = tryOnResultData
                resetAllOberserver()
                changeSareeTryOnResult(tryOnResultData.tryon_image)
            }
        }
        sareeCatViewmodel.error.observe(this){errorMsg->
            if(errorMsg!=null){
                var title = getString(R.string.no_clear_photo_detect)
                var message = getString(R.string.no_body_detect_msg)
                if(errorMsg.equals(APIConstant.serverTimeOut)){
                    title = getString(R.string.server_busy)
                    message = getString(R.string.server_traffic)
                }
                val alertDialog = ShowErrorAlertDialog(
                    ShowErrorAlertDialog.ImageSourceType.FromFile(selectedSareeImage), title, message)
                alertDialog.show(supportFragmentManager, "ShowErrorAlertDialog")
                resetAllOberserver()
                binding.llDressTryOnProcess.llMainRoot.isVisible = false
                ViewControll.enableActivityClick(this)
            }
        }
    }

    private fun setLottieDressTryOnAnimation(selectedFile:File) {
        getImageDimensions(selectedFile){size->
            val width = size.first
            val height = size.second
            val lottieDrawable = LottieDrawable()
            val composition = LottieCompositionFactory.fromRawResSync(
                this,
                R.raw.dress_tryon_processing
            ).value

            lottieDrawable.composition = composition
            lottieDrawable.repeatMode = LottieDrawable.REVERSE
            lottieDrawable.repeatCount = LottieDrawable.INFINITE
            val maxFrame = (lottieDrawable.maxFrame - 5).toInt()
            lottieDrawable.setMinAndMaxFrame(1, maxFrame)
            if (width != 0 && height!=0) {
                /* // Get screen dimensions
                 val displayMetrics = resources.displayMetrics
                 val screenWidth = displayMetrics.widthPixels
                 val screenHeight = displayMetrics.heightPixels
                 // Scale down the Lottie animation proportionally
                 val widthRatio = screenWidth.toFloat() / width
                 val heightRatio = screenHeight.toFloat() / height
                 val scaleFactor = minOf(widthRatio, heightRatio) // Choose the smallest ratio to fit
                 val adjustedWidth = (width * scaleFactor).toInt()
                 val adjustedHeight = (height * scaleFactor).toInt()
                 binding.llDressTryOnProcess.llMainRoot.layoutParams.width = adjustedWidth
                 binding.llDressTryOnProcess.llMainRoot.layoutParams.height = adjustedHeight
                 binding.llDressTryOnProcess.llMainRoot.requestLayout()*/
                val displayMetrics = resources.displayMetrics
                val screenWidth = displayMetrics.widthPixels / displayMetrics.density
                val screenHeight = displayMetrics.heightPixels / displayMetrics.density
                val imgWidth = width.toFloat().div(displayMetrics.density) ?: 0f
                val imgHeight = height.toFloat().div(displayMetrics.density) ?: 0f

                // Scale proportionally
                val widthRatio = screenWidth / imgWidth
                val heightRatio = screenHeight / imgHeight
                val scaleFactor = minOf(widthRatio, heightRatio)

                // Convert back to pixels
                val adjustedWidth = (imgWidth * scaleFactor * displayMetrics.density).toInt()
                val adjustedHeight = (imgHeight * scaleFactor * displayMetrics.density).toInt()
                binding.llDressTryOnProcess.llMainRoot.layoutParams.width = adjustedWidth
                binding.llDressTryOnProcess.llMainRoot.layoutParams.height = adjustedHeight
                binding.llDressTryOnProcess.llMainRoot.requestLayout()
            }
            binding.llDressTryOnProcess.lottieView.setImageDrawable(lottieDrawable)
            lottieDrawable.playAnimation()
        }
    }

    private fun capturedSareeButtonClick(){
        val uploadPhotoDialog = CustomSareeUploadPhotoDialog("Women"){selectedFile->
            startCapturedSareePhotoTryOnProcess(selectedFile)
        }
        uploadPhotoDialog.show(supportFragmentManager, "CustomSareeUploadPhotoDialog")
    }

    fun getImageDimensions(file: File,callback:(Pair<Int, Int>)->Unit) {
        try {
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, options)
            return callback(Pair(options.outWidth, options.outHeight))
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return callback(Pair(0,0))
    }

    private fun changeSareeTryOnResult(dressTryOnResultUrl: String) {
        try {
            Glide.with(this)
                .asBitmap()
                .load(dressTryOnResultUrl)
                .into(object : CustomTarget<Bitmap>() {
                    override fun onResourceReady(
                        resource: Bitmap,
                        transition: Transition<in Bitmap>?
                    ) {
                        // Use the bitmap here
                        binding.imgCaptured.setImageBitmap(resource)
                        binding.llDressTryOnProcess.llMainRoot.isVisible = false
                        ViewControll.enableActivityClick(this@DressTryOnActivity)
                        binding.llToolbar.icDone.isVisible = true
                    }

                    override fun onLoadCleared(placeholder: Drawable?) {
                        // Handle cleanup if necessary
                    }

                    override fun onLoadFailed(errorDrawable: Drawable?) {
                        binding.llDressTryOnProcess.llMainRoot.isVisible = false
                        ViewControll.enableActivityClick(this@DressTryOnActivity)
                    }
                })
        }catch (e:Exception){
            binding.llDressTryOnProcess.llMainRoot.isVisible = false
            ViewControll.enableActivityClick(this)
            e.printStackTrace()
        }

    }

    private fun gotoNextScreen(dressTryOnResultData:DressTryOnResultModel){
        val intent = Intent(this, SaveSareeFaceSwapActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        intent.putExtra("data", dressTryOnResultData)
        startActivity(intent)
    }

    private fun resetAllOberserver(){
        sareeCatViewmodel.resetTryOnResultData()
        sareeCatViewmodel.dressTryOnResultData.removeObservers(this)
        sareeCatViewmodel.error.removeObservers(this)
    }

}