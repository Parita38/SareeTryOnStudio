package com.example.sareesstudio.Home

import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.request.RequestOptions
import com.example.sareesstudio.R
import com.example.sareesstudio.Viewmodel.DressesTypeDataModel
import com.example.sareesstudio.Viewmodel.SareeCategoryDataRepository
import com.example.sareesstudio.Viewmodel.SareecategoryDataViewModel
import com.example.sareesstudio.adapter.DressesTypeDataAdapter
import com.example.sareesstudio.adapter.SareeCategoryHorizontalAdapter
import com.example.sareesstudio.databinding.ActivitySelectDressTypeBinding
import com.example.sareesstudio.utils.ViewControll
import jp.wasabeef.glide.transformations.BlurTransformation
import java.io.File

class SelectDressTypeActivity : AppCompatActivity() {
    private lateinit var binding:ActivitySelectDressTypeBinding
    private var capturedImageFilePath: String = ""
    private var dressesFor: String = ""
    private lateinit var sareeCatViewmodel: SareecategoryDataViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        binding = ActivitySelectDressTypeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initView()
    }

    private fun initView() {
        sareeCatViewmodel = ViewModelProvider(this).get(SareecategoryDataViewModel::class.java)
        capturedImageFilePath = intent.extras?.getString("capture_photo").toString()
        dressesFor = intent.extras?.getString("dresses_for").toString()
        Glide.with(this).asBitmap().load(File(capturedImageFilePath))
            .apply(RequestOptions.diskCacheStrategyOf(DiskCacheStrategy.NONE))
            .skipMemoryCache(true)
            .into(binding.imgCaptured)
        getDressesTypeList()
        binding.llToolbar.icBack.setOnClickListener{
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun getDressesTypeList(){
        binding.llLoading.txtMsg.text = getString(R.string.uploading_your_photo)
        sareeCatViewmodel.uploadCaptureImageAPI(this,File(capturedImageFilePath))
        sareeCatViewmodel.uploadUserImageData.observe(this) { uploadUserImageData ->
            if(uploadUserImageData!=null){
                resetObserver()
                binding.llLoading.txtMsg.text = getString(R.string.fetching_data)
                sareeCatViewmodel.fetchDressesTypeData(dressesFor)
            }
        }
        sareeCatViewmodel.error.observe(this){errorMsg->
            if(errorMsg!=null){
                binding.llLoading.llFetchingData.isVisible = false
                ViewControll.showMessage(this,errorMsg)
                resetObserver()
            }
        }
        sareeCatViewmodel.dressesTypeData.observe(this){dressesTypeList->
            binding.llLoading.llFetchingData.isVisible = false
            if(dressesTypeList!=null && dressesTypeList.isNotEmpty()){
                val dressesTypeAdapter = DressesTypeDataAdapter(this,dressesTypeList){dressTypeItemData->
                    gotoNextScreen(capturedImageFilePath,dressTypeItemData)
                }
                binding.recyclerDressType.adapter = dressesTypeAdapter
                binding.recyclerDressType.isVisible = true
            }
        }
    }

    private fun resetObserver(){
        sareeCatViewmodel.resetUploadImageData()
        sareeCatViewmodel.error.removeObservers(this)
        sareeCatViewmodel.uploadUserImageData.removeObservers(this)
    }

    private fun gotoNextScreen(capturePhotoFilePath:String,selectedDressTypeData:DressesTypeDataModel.Data){
        SareeCategoryDataRepository.setSelectedDressTypeData(selectedDressTypeData)
        val intent = Intent(this,DressTryOnActivity::class.java)
        intent.putExtra("capture_photo",capturePhotoFilePath)
        startActivity(intent)
    }
}