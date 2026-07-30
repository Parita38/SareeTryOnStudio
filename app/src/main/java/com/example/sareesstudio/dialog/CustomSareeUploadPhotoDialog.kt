package com.example.sareesstudio.dialog

import android.Manifest
import android.app.Activity
import android.app.Dialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.drawable.ColorDrawable
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity.RESULT_OK
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.bumptech.glide.Glide
import com.example.sareesstudio.Home.SelectDressTypeActivity
import com.example.sareesstudio.R
import com.example.sareesstudio.databinding.DialogErrorAlertBinding
import com.example.sareesstudio.databinding.DialogUploadPhotoBinding
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.yalantis.ucrop.UCrop
import com.yalantis.ucrop.util.FileUtils
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class CustomSareeUploadPhotoDialog(private val dressesFor: String,private val callBackSuccess:(File)->Unit) : BottomSheetDialogFragment(),View.OnClickListener {

    private lateinit var binding: DialogUploadPhotoBinding
    private var currentPhotoPath:String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DialogUploadPhotoBinding.inflate(inflater, container, false)
        initView()
        return binding.root
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return super.onCreateDialog(savedInstanceState).apply {
            setOnShowListener { dialogInterface ->
                val bottomSheet = (dialogInterface as BottomSheetDialog)
                    .findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)

                bottomSheet?.background = ColorDrawable(Color.TRANSPARENT) // Force transparency
            }
        }
    }

    override fun getTheme(): Int = R.style.BottomSheetDialogThemeFullWidth


    private fun initView() {
        binding.llOpenGallery.setOnClickListener(this)
        binding.llOpenCamera.setOnClickListener(this)
        binding.btnCancle.setOnClickListener{
            dismiss()
        }
    }

    private fun checkPermissionsAndStartCamera() {
        val cameraPermission = Manifest.permission.CAMERA
        val storagePermission = Manifest.permission.WRITE_EXTERNAL_STORAGE // Needed for Android 9 or below
        val granted = PackageManager.PERMISSION_GRANTED

        val permissionsNeeded = mutableListOf<String>()

        // Check Camera permission
        if (ContextCompat.checkSelfPermission(requireActivity(), cameraPermission) != granted) {
            permissionsNeeded.add(cameraPermission)
        }

        // Check Storage permission for Android 9 or below
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P &&
            ContextCompat.checkSelfPermission(requireActivity(), storagePermission) != granted) {
            permissionsNeeded.add(storagePermission)
        }

        // Request permissions if needed
        if (permissionsNeeded.isNotEmpty()) {
            ActivityCompat.requestPermissions(requireActivity(), permissionsNeeded.toTypedArray(), 107)
        } else {
            dispatchTakePictureIntent()  // Start CameraX if all required permissions are granted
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
            val photoFile =  createImageFile()
            if(photoFile!=null){
                val photoURI: Uri = FileProvider.getUriForFile(
                    requireActivity(),
                    "${requireActivity().packageName}.provider",
                    photoFile
                )
                currentPhotoPath = photoFile.absolutePath
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI)
                takePictureIntent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                requireActivity().grantUriPermission(
                    takePictureIntent.resolveActivity(requireActivity().packageManager)?.packageName ?: "",
                    photoURI,
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION or Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
                takePictureLauncher.launch(takePictureIntent)
            }
        } catch (e: ActivityNotFoundException) {
           e.printStackTrace()
        }catch (e: Exception) {
            e.printStackTrace()
        }
    }

    @Throws(IOException::class)
    private fun createImageFile(): File? {
        val storageDir = requireActivity().getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        if(storageDir==null){
            Toast.makeText(requireActivity(), "External storage picture directory not available", Toast.LENGTH_SHORT).show()
            return null
        }
        val timeStamp: String = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val file =  File.createTempFile("IMG_${timeStamp}_", ".jpg", storageDir)
        return file
    }

    // Initialize ActivityResultLauncher
    val takePictureLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                // Handle the captured image
                if(currentPhotoPath!=null){
                    val rotationFixedFilePath = fixImageRotation(currentPhotoPath!!)
                    val photoURI: Uri = FileProvider.getUriForFile(
                        requireActivity(),
                        "${requireActivity().packageName}.provider",
                        File(rotationFixedFilePath)
                    )
                    startUCropImage(photoURI)
                }
            }
        }

    private fun startUCropImage(uri: Uri) {
        try {
            val uniqueFileName = "croppedImage_${UUID.randomUUID()}.png"
            val destinationUri = Uri.fromFile(File(requireActivity().cacheDir, uniqueFileName))
            val intent = UCrop.of(uri, destinationUri)
                .withMaxResultSize(1080, 1920) // Increase resolution
                .withOptions(getUCropOptions()) // Set high-quality options
                .getIntent(requireActivity())
            uCropActivityResult.launch(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun getUCropOptions(): UCrop.Options {
        return UCrop.Options().apply {
            setCompressionQuality(100) // Max quality
            setCompressionFormat(Bitmap.CompressFormat.PNG) // Avoid quality loss
        }
    }

    val uCropActivityResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result: ActivityResult ->
            if (result.data != null && result.resultCode == RESULT_OK) {
                val uri = UCrop.getOutput(result.data!!)
                if(uri!=null){
                    val selectedImageFile = File(FileUtils.getPath(requireActivity(), uri))
                    gotoNextScreen(selectedImageFile)
                }
            }
        }

    // Initialize the image picker launcher
    val selectImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            startUCropImage(it) // Handle the selected image URI
        }
    }

    fun openCamera(){
        binding.llOpenCamera.performClick()
    }

    private fun fixImageRotation(imagePath: String): String {
        return try {
            val exif = ExifInterface(imagePath)

            // Read EXIF rotation (may be 0 on some devices)
            var rotationDegrees = when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90
                ExifInterface.ORIENTATION_ROTATE_180 -> 180
                ExifInterface.ORIENTATION_ROTATE_270 -> 270
                else -> 0
            }

            Log.e("Camera2", "Camera Orientation from EXIF: $rotationDegrees")

            // Load Bitmap
            val bitmap = BitmapFactory.decodeFile(imagePath)

            // If EXIF is 0 but image is sideways (width > height), fix rotation
          /*  if (rotationDegrees == 0 && bitmap.width > bitmap.height) {
                rotationDegrees = -90
                Log.e("Camera2", "Image is sideways, fixing rotation: $rotationDegrees")
            }*/

            // Create Matrix for transformation
            val matrix = Matrix()
            matrix.postRotate(rotationDegrees.toFloat())

            val isFrontCamera = isFrontCameraImage(imagePath)

            // Fix Mirroring for Front Camera
            if (isFrontCamera) {
                matrix.postScale(-1f, 1f, bitmap.width / 2f, bitmap.height / 2f)
                Log.e("Camera2", "Front Camera detected, fixing mirroring")
            }

            // Rotate the bitmap
            val rotatedBitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)

            // Save the corrected image
            val correctedFile = File(requireActivity().getExternalFilesDir(null), "corrected_${System.currentTimeMillis()}.jpg")
            FileOutputStream(correctedFile).use { out ->
                rotatedBitmap.compress(Bitmap.CompressFormat.JPEG, 100, out)
            }

            correctedFile.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            imagePath
        }
    }

    private fun isFrontCameraImage(imagePath: String): Boolean {
        return try {
            val exif = ExifInterface(imagePath)

            // Some devices store front camera as orientation 270 or 90
            val orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_UNDEFINED)

            // Check camera lens information (some devices include it)
            val lensMake = exif.getAttribute(ExifInterface.TAG_MAKE) ?: ""
            val lensModel = exif.getAttribute(ExifInterface.TAG_MODEL) ?: ""

            Log.e("Camera2", "Orientation: $orientation, LensMake: $lensMake, LensModel: $lensModel")

            // If orientation is 270 or 90, likely a front camera (some devices)
            return orientation == ExifInterface.ORIENTATION_ROTATE_270 || orientation == ExifInterface.ORIENTATION_ROTATE_90

        } catch (e: Exception) {
            e.printStackTrace()
            false // Assume back camera if unknown
        }
    }

    private fun gotoNextScreen(capturePhotoFilePath:File){
      /*  val fileSizeInBytes = getFileSize(capturePhotoFilePath)
        val fileSizeInKB = fileSizeInBytes / 1024
        val fileSizeInMB = fileSizeInKB / 1024
        Log.d("FileSize", "Size: $fileSizeInMB MB")
        val intent = Intent(requireActivity(), SelectDressTypeActivity::class.java)
        intent.flags =  Intent.FLAG_ACTIVITY_NEW_TASK
        intent.putExtra("capture_photo",capturePhotoFilePath)
        intent.putExtra("dresses_for",dressesFor)
        startActivity(intent)
        dismiss()*/
        callBackSuccess(capturePhotoFilePath)
        dismiss()
    }

    fun getFileSize(filePath: String): Long {
        val file = File(filePath)
        return file.length() // Returns size in bytes
    }

    override fun onClick(v: View?) {
        val id = v?.id
        if (id == R.id.ll_open_gallery) {
            selectImageLauncher.launch("image/*")
        }
        if (id == R.id.ll_open_camera) {
            checkPermissionsAndStartCamera()
        }
    }
}