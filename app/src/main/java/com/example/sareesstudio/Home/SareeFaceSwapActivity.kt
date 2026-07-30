package com.example.sareesstudio.Home

import android.Manifest
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.app.Activity
import android.app.Dialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.graphics.Point
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings
import android.util.Log
import android.view.Display
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.SnapHelper
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.request.RequestOptions
import com.example.facewixlatest.ApiUtils.APICaller
import com.example.facewixlatest.ApiUtils.APIConstant
import com.example.sareesstudio.R
import com.example.sareesstudio.Viewmodel.SareeCateDataModel
import com.example.sareesstudio.Viewmodel.SareeCategoryDataRepository
import com.example.sareesstudio.Viewmodel.SareecategoryDataViewModel
import com.example.sareesstudio.Viewmodel.DressTryOnResultModel
import com.example.sareesstudio.adapter.SareeCategoryHorizontalAdapter
import com.example.sareesstudio.adapter.SareeListAdapter
import com.example.sareesstudio.databinding.ActivitySareeFaceSwapBinding
import com.example.sareesstudio.interfaces.OnSnapPositionChangeListener
import com.example.sareesstudio.utils.MarginDecoration
import com.example.sareesstudio.utils.SnapOnScrollListener
import com.example.sareesstudio.utils.ViewControll
import com.yalantis.ucrop.UCrop
import com.yalantis.ucrop.util.FileUtils
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody.Part.Companion.createFormData
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class SareeFaceSwapActivity : AppCompatActivity(), View.OnClickListener {
    private lateinit var sareeFaceSwapBinding: ActivitySareeFaceSwapBinding
    private var sareeCatAdapter: SareeCategoryHorizontalAdapter? = null
    private lateinit var sareeCatViewmodel: SareecategoryDataViewModel
    private lateinit var currentPhotoPath: String
    private var selectedSareeData: SareeCateDataModel.Data.Sarees? = null
    private var popupWindow: Dialog? = null
    private var selectedImageFile: File? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sareeFaceSwapBinding = ActivitySareeFaceSwapBinding.inflate(layoutInflater)
        setContentView(sareeFaceSwapBinding.root)
        sareeCatViewmodel = ViewModelProvider(this).get(SareecategoryDataViewModel::class.java)
        initView()
    }

    private fun initView() {
        val list = intent.getSerializableExtra("list") as ArrayList<SareeCateDataModel.Data>
        val selectedItem = intent.getSerializableExtra("item") as SareeCateDataModel.Data
        sareeCatViewmodel.setAllCatList(list)
        sareeCatViewmodel.setSelectedCatItem(selectedItem)
        SareeCategoryDataRepository.setSelectedSareeCatData(selectedItem)
        Log.e("item==", "" + sareeCatViewmodel.selectedCatItem.value?.category_name)
        sareeCatViewmodel.allSareeCategoryList.observe(this, Observer { sareeCatList ->
            sareeCatAdapter = sareeCatViewmodel.allSareeCategoryList.value?.let {
                SareeCategoryHorizontalAdapter(this, it,
                    object : SareeCategoryHorizontalAdapter.itemClickListener {
                        override fun itemClick(itemData: SareeCateDataModel.Data, position: Int) {
                            selectedSareeData = itemData.sarees.get(0)
                            sareeCatViewmodel.setSelectedCatItem(itemData)
                            SareeCategoryDataRepository.setSelectedSareeCatData(selectedItem)
                            setSareeListAccordingCategory()
                        }
                    })
            }
            sareeFaceSwapBinding.recyclerSareeCategory.adapter = sareeCatAdapter
        })
        setSareeListAccordingCategory()
        sareeFaceSwapBinding.icArrowBack.setOnClickListener(this)
        sareeFaceSwapBinding.llOpenCamera.setOnClickListener(this)
        sareeFaceSwapBinding.llOpenGallery.setOnClickListener(this)
        sareeFaceSwapBinding.btnSeeTheMagic.setOnClickListener(this)
    }

    private fun setSareeListAccordingCategory() {
        sareeFaceSwapBinding.txtItemCount.text = "1"
        sareeFaceSwapBinding.txtItemSize.text =
            " / " + sareeCatViewmodel.selectedCatItem.value?.sarees?.size.toString()
        val sareeListAdapter = sareeCatViewmodel.selectedCatItem.value?.sarees?.let {
            SareeListAdapter(this, it)
        }
        sareeFaceSwapBinding.recyclerSareeList.adapter = sareeListAdapter
        selectedSareeData = sareeCatViewmodel.selectedCatItem.value?.sarees?.get(0)
        val itemSpacing = resources.getDimensionPixelSize(com.intuit.sdp.R.dimen._2sdp)
        if (sareeFaceSwapBinding.recyclerSareeList.itemDecorationCount == 0) {
            sareeFaceSwapBinding.recyclerSareeList.addItemDecoration(MarginDecoration(itemSpacing))
        }
        val snapHelper: SnapHelper = PagerSnapHelper()
        sareeFaceSwapBinding.recyclerSareeList.onFlingListener = null
        snapHelper.attachToRecyclerView(sareeFaceSwapBinding.recyclerSareeList)
        sareeFaceSwapBinding.recyclerSareeList.attachSnapHelperWithListener(
            snapHelper, SnapOnScrollListener.Behavior.NOTIFY_ON_SCROLL_STATE_IDLE, object :
                OnSnapPositionChangeListener {
                override fun onSnapPositionChange(position: Int) {
                    Log.e(
                        "snap position===", "$position" + "sareeposition:==" +
                                sareeCatViewmodel.selectedCatItem.value?.sarees?.get(position)
                    )
                    try {
                        sareeFaceSwapBinding.txtItemCount.text = "${position + 1}"
                        selectedSareeData =
                            sareeCatViewmodel.selectedCatItem.value?.sarees?.get(position)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            })
        sareeCatViewmodel.allSareeCategoryList.observe(this, Observer { sareeCatList ->
            sareeCatList.forEachIndexed { index, data ->
                if (data.category_name.equals(sareeCatViewmodel.selectedCatItem.value?.category_name)) {
                    if (sareeCatAdapter != null) {
                        sareeFaceSwapBinding.recyclerSareeCategory.scrollToPosition(index)
                        sareeCatAdapter?.resetSelectionPosition(index)
                    }
                }
            }
        })
    }

    fun RecyclerView.attachSnapHelperWithListener(
        snapHelper: SnapHelper,
        behavior: SnapOnScrollListener.Behavior = SnapOnScrollListener.Behavior.NOTIFY_ON_SCROLL,
        onSnapPositionChangeListener: OnSnapPositionChangeListener
    ) {
        snapHelper.attachToRecyclerView(this)
        val snapOnScrollListener =
            SnapOnScrollListener(snapHelper, behavior, onSnapPositionChangeListener)
        addOnScrollListener(snapOnScrollListener)
    }

    // Initialize the image picker launcher
    val selectImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            startUCropImage(it) // Handle the selected image URI
        }
    }

    // Initialize ActivityResultLauncher
    val takePictureLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                // Handle the captured image
                val imageUri = Uri.parse(currentPhotoPath)
                val photoURI: Uri = FileProvider.getUriForFile(
                    this,
                    "${packageName}.provider",
                    File(currentPhotoPath)
                )
                startUCropImage(photoURI)
            }
        }

    val uCropActivityResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result: ActivityResult ->
            if (result.data != null && result.resultCode == RESULT_OK) {
                val uri = UCrop.getOutput(result.data!!)
                uri?.let { handleImageUri(it) }
            }
        }

    private fun startUCropImage(uri: Uri) {
        try {
            val uniqueFileName = "croppedImage_${UUID.randomUUID()}.jpg"
            val destinationUri = Uri.fromFile(File(cacheDir, uniqueFileName))
            val intent = UCrop.of(uri, destinationUri)
                .getIntent(this)
            uCropActivityResult.launch(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun dispatchTakePictureIntent() {
        try {
            val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            takePictureIntent.putExtra("android.intent.extras.CAMERA_FACING", 1) // 1 = Front Camera
            takePictureIntent.putExtra("android.intent.extras.LENS_FACING_FRONT", 1) // Alternative
            takePictureIntent.putExtra("android.intent.extras.USE_FRONT_CAMERA", true) // Some devices support this

           /* // Check if a camera app is available
            if (takePictureIntent.resolveActivity(packageManager) == null) {
                Toast.makeText(this, "No camera app available", Toast.LENGTH_SHORT).show()
                return
            }*/
            val photoFile: File? = try {
                createImageFile()
            } catch (ex: IOException) {
                Toast.makeText(this, "File creation failed"+"==${ex.message}", Toast.LENGTH_SHORT).show()
                null
            }
            if(photoFile!=null){
                val photoURI: Uri = FileProvider.getUriForFile(
                    this,
                    "${packageName}.provider",
                    photoFile
                )
                currentPhotoPath = photoFile.absolutePath
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI)
                takePictureIntent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                grantUriPermission(
                    takePictureIntent.resolveActivity(packageManager)?.packageName ?: "",
                    photoURI,
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION or Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
                takePictureLauncher.launch(takePictureIntent)
            }else{
                Toast.makeText(this, "Photo file is null", Toast.LENGTH_SHORT).show()
            }
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "No camera app available", Toast.LENGTH_SHORT).show()
        }
//        val intent = Intent(this, CaptureCameraImageActivity::class.java)
//        captureImageLauncher.launch(intent)
    }

    private fun checkPermissions() {
        val requiredPermissions = mutableListOf(Manifest.permission.CAMERA)

        // Storage permission is only needed for Android 9 and below
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) { // Android 9 (API 28) and below
            requiredPermissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }

        val permissionsToRequest = requiredPermissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (permissionsToRequest.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, permissionsToRequest.toTypedArray(), 101)
        } else {
            dispatchTakePictureIntent()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 101) {
            if (grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                dispatchTakePictureIntent()
            } else {
                Toast.makeText(this, "Permissions required for camera access", Toast.LENGTH_SHORT).show()
            }
        }
    }

    @Throws(IOException::class)
    private fun createImageFile(): File? {
        val storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        if(storageDir==null){
            Toast.makeText(this, "External storage picture directory not available", Toast.LENGTH_SHORT).show()
            return null
        }
        val timeStamp: String = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val file =  File.createTempFile("IMG_${timeStamp}_", ".jpg", storageDir)
        return file
    }

    private fun handleImageUri(uri: Uri) {
        // Handle the selected image URI here (e.g., display it in an ImageView)
        Log.e("uri==", "" + uri)
        selectedImageFile = File(FileUtils.getPath(this, uri))
        if(selectedImageFile!=null){
            sareeFaceSwapBinding.btnSeeTheMagic.backgroundTintList = ColorStateList.valueOf(getColor(R.color.red))
        }else{
            sareeFaceSwapBinding.btnSeeTheMagic.backgroundTintList = ColorStateList.valueOf(getColor(R.color.light_gray))
        }
        try {
            Glide.with(this).asBitmap().load(selectedImageFile)
                .apply(RequestOptions.diskCacheStrategyOf(DiskCacheStrategy.NONE))
                .skipMemoryCache(true)
                .into(sareeFaceSwapBinding.selectedPhoto)
            Glide.with(this).asBitmap().load(selectedImageFile)
                .apply(RequestOptions.diskCacheStrategyOf(DiskCacheStrategy.NONE))
                .skipMemoryCache(true)
                .into(sareeFaceSwapBinding.selectedCameraPhoto)
            sareeFaceSwapBinding.selectedPhoto.visibility = View.VISIBLE
            sareeFaceSwapBinding.selectedCameraPhoto.visibility = View.VISIBLE
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun handleImageFile(file: File) {
        // Handle the selected image URI here (e.g., display it in an ImageView)
        selectedImageFile = file
        if(selectedImageFile!=null){
            sareeFaceSwapBinding.btnSeeTheMagic.backgroundTintList = ColorStateList.valueOf(getColor(R.color.red))
        }else{
            sareeFaceSwapBinding.btnSeeTheMagic.backgroundTintList = ColorStateList.valueOf(getColor(R.color.light_gray))
        }
        try {
            Glide.with(this).asBitmap().load(selectedImageFile)
                .apply(RequestOptions.diskCacheStrategyOf(DiskCacheStrategy.NONE))
                .skipMemoryCache(true)
                .into(sareeFaceSwapBinding.selectedPhoto)
            Glide.with(this).asBitmap().load(selectedImageFile)
                .apply(RequestOptions.diskCacheStrategyOf(DiskCacheStrategy.NONE))
                .skipMemoryCache(true)
                .into(sareeFaceSwapBinding.selectedCameraPhoto)
            sareeFaceSwapBinding.selectedPhoto.visibility = View.VISIBLE
            sareeFaceSwapBinding.selectedCameraPhoto.visibility = View.VISIBLE
        } catch (e: Exception) {
            e.printStackTrace()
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

    private fun dimBackground(dim: Boolean) {
        val window = window
        val layoutParams = window.attributes
        if (dim) {
            layoutParams.alpha = 0.7f  // Set background alpha to 50% (dimmed)
        } else {
            layoutParams.alpha = 1.0f  // Reset background alpha to 100% (no dimming)
        }
        window.attributes = layoutParams
    }

    fun rotate_Clockwise(view: View) {
        val rotate = ObjectAnimator.ofFloat(view, "rotation", 0f, 180f)
        rotate.repeatCount = ValueAnimator.INFINITE
        rotate.duration = 500
        rotate.start()
    }

    private fun startFaceSwapProcess() {
        val filePath = selectedSareeData?.image_url?.split("/")
        val fileName = filePath?.get(filePath.size - 1)
        val folderName = filePath?.get(filePath.size - 2)
        val imgUrl = APIConstant.BASE_IMAGE_URL + folderName + "/" + fileName
        popupWindow = selectedImageFile?.let { showFaceSwapProcessPopup(imgUrl, it) }
        selectedSareeData?.id?.let {
            if (selectedImageFile != null) {
                fetchSareeFaceSwapData(
                    this, selectedImageFile!!,
                    selectedSareeData?.id!!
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
                        if (popupWindow != null && popupWindow?.isShowing == true) {
                            popupWindow?.dismiss()
                            popupWindow = null
                        }
                        if (getModelClass.status.equals("error")) {
                            Toast.makeText(
                                this@SareeFaceSwapActivity,
                                getModelClass.tryon_image,
                                Toast.LENGTH_SHORT
                            ).show()
                            return null
                        }
                        if(getModelClass.tryon_image.isEmpty()){
                            Toast.makeText(
                                this@SareeFaceSwapActivity,
                                APIConstant.fileNotSupported,
                                Toast.LENGTH_SHORT
                            ).show()
                            return null
                        }
                        val intent = Intent(this@SareeFaceSwapActivity, SaveSareeFaceSwapActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        intent.putExtra("data", getModelClass)
                        startActivity(intent)
                        Log.e("faceswap==", getModelClass.tryon_image)
                        return null
                    }

                    override fun onFailure() {
                        if (popupWindow != null && popupWindow?.isShowing == true) {
                            popupWindow?.dismiss()
                            popupWindow = null
                        }
                        Toast.makeText(
                            this@SareeFaceSwapActivity,
                            APIConstant.fileNotSupported,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                })
        } catch (e: Exception) {
            if (popupWindow != null && popupWindow?.isShowing == true) {
                popupWindow?.dismiss()
                popupWindow = null
            }
            Log.e("faceswap==", "" + e.message)
            Toast.makeText(this, "" + e.message, Toast.LENGTH_SHORT).show()
        }

    }

    override fun onClick(v: View?) {
        val id = v?.id
        if (id == R.id.ic_arrow_back) {
            onBackPressedDispatcher.onBackPressed()
        }
        if (id == R.id.btn_see_the_magic) {
            startFaceSwapProcess()
        }
        if (id == R.id.ll_open_camera) {
            // Check if permission is granted
           /* if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED
            ) {

                // Request permission
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(android.Manifest.permission.CAMERA), 100
                )
            } else {
                // Permission is already granted, proceed with camera intent
                dispatchTakePictureIntent()
            }*/
            checkPermissions()
        }
        if (id == R.id.ll_open_gallery) {
            selectImageLauncher.launch("image/*")
        }
    }

    private val captureImageLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val imagePath = result.data?.getStringExtra("captured_image_path")
            if (imagePath != null) {
                handleImageFile(File(imagePath))
            }
        }
    }
}