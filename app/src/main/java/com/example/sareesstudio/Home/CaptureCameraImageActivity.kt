package com.example.sareesstudio.Home

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageFormat
import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.hardware.Camera
import android.hardware.camera2.CameraCaptureSession
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraDevice
import android.hardware.camera2.CameraManager
import android.hardware.camera2.CameraMetadata
import android.hardware.camera2.CaptureRequest
import android.hardware.camera2.TotalCaptureResult
import android.media.ExifInterface
import android.media.Image
import android.media.ImageReader
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import android.provider.MediaStore
import android.util.Log
import android.util.Size
import android.view.Gravity
import android.view.Surface
import android.view.SurfaceHolder
import android.view.TextureView
import android.view.View
import android.widget.FrameLayout
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.AspectRatio
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.view.isVisible
import androidx.window.layout.WindowMetricsCalculator
import com.bumptech.glide.Glide
import com.example.sareesstudio.R
import com.example.sareesstudio.databinding.ActivityCaptureCameraImageBinding
import com.google.common.util.concurrent.ListenableFuture
import com.yalantis.ucrop.UCrop
import com.yalantis.ucrop.util.FileUtils
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

class CaptureCameraImageActivity : AppCompatActivity(){

    private lateinit var surfaceHolder: SurfaceHolder
    private lateinit var captureCameraImageBinding: ActivityCaptureCameraImageBinding
    private lateinit var previewView: PreviewView
    private lateinit var textureView: TextureView
    private var imageCapture: ImageCapture? = null
    private lateinit var cameraManager: CameraManager
    private var cameraDevice: CameraDevice? = null
    private lateinit var captureRequestBuilder: CaptureRequest.Builder
    private var captureSession: CameraCaptureSession? = null
    private lateinit var cameraProviderFuture: ListenableFuture<ProcessCameraProvider>
    private lateinit var imageReader: ImageReader
    private lateinit var backgroundThread: HandlerThread
    private lateinit var backgroundHandler: Handler
    private var capturePhotoFilePath:String? =null
    private var handler: Handler? = null
    private var countdownRunnable: Runnable? = null
    private lateinit var currentPhotoPath: String
    private var isFromDefaultCameraCapture =  false
    private var dressesFor: String = ""
    private var camera: Camera? = null
    private var isFromUSBCamera = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        captureCameraImageBinding = ActivityCaptureCameraImageBinding.inflate(layoutInflater)
        setContentView(captureCameraImageBinding.root)

        dressesFor = intent.extras?.getString("dresses_for").toString()
        previewView = findViewById(R.id.previewView)
        textureView = findViewById(R.id.textureView)
        textureView.visibility = View.GONE  // Initially hide Camera2 preview

        cameraManager = getSystemService(Context.CAMERA_SERVICE) as CameraManager
        checkPermissionsAndStartCamera()
        captureCameraImageBinding.captureButton.setOnClickListener{
            stopCountdown()
            takePhoto()
        }
        captureCameraImageBinding.llToolbar.icBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun checkPermissionsAndStartCamera() {
        val cameraPermission = Manifest.permission.CAMERA
        val storagePermission = Manifest.permission.WRITE_EXTERNAL_STORAGE // Needed for Android 9 or below
        val granted = PackageManager.PERMISSION_GRANTED

        val permissionsNeeded = mutableListOf<String>()

        // Check Camera permission
        if (ContextCompat.checkSelfPermission(this, cameraPermission) != granted) {
            permissionsNeeded.add(cameraPermission)
        }

        // Check Storage permission for Android 9 or below
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P &&
            ContextCompat.checkSelfPermission(this, storagePermission) != granted) {
            permissionsNeeded.add(storagePermission)
        }

        // Request permissions if needed
        if (permissionsNeeded.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, permissionsNeeded.toTypedArray(), 107)
        } else {
            startCameraX()  // Start CameraX if all required permissions are granted
        }
    }

    // Handle the permission result
    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == 107) {
            if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                startCameraX()
            } else {
                Toast.makeText(this, "Permissions required to use camera", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun startCameraX() {
        cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        cameraProviderFuture.addListener({
            try {
                val cameraProvider = cameraProviderFuture.get()
                val metrics = WindowMetricsCalculator.getOrCreate().computeCurrentWindowMetrics(this).bounds
                val screenAspectRatio = aspectRatio(metrics.width(), metrics.height()) // Match screen ratio

                val preview = Preview.Builder()
                    .setTargetAspectRatio(screenAspectRatio) // Set aspect ratio
                    .setTargetRotation(previewView.display.rotation)
                    .build()
                    .also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }

                imageCapture = ImageCapture.Builder()
                    .setTargetAspectRatio(screenAspectRatio) // Match screen aspect ratio
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                    .setTargetRotation(previewView.display.rotation)
                    .build()

                val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA

                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageCapture)
                startCountdown(10)

            }catch (e: Exception) {
                Log.e("CameraX", "CameraX failed, switching to Camera2", e)
                startCamera2()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun startCountdown(seconds: Int) {
        val countdownText = findViewById<TextView>(R.id.countdownText)
        countdownText.visibility = View.VISIBLE
        captureCameraImageBinding.capturText.isVisible = true
        var timeLeft = seconds
        handler = Handler(Looper.getMainLooper())

         countdownRunnable = object : Runnable {
            override fun run() {
                if (timeLeft > 0) {
                    countdownText.text = timeLeft.toString()
                    countdownText.animate()
                        .scaleX(1.5f).scaleY(1.5f)
                        .setDuration(500)
                        .withEndAction {
                            countdownText.animate().scaleX(1f).scaleY(1f).duration = 500
                        }
                        .start()
                    timeLeft--
                    handler?.postDelayed(this, 1000)
                } else {
                    countdownText.visibility = View.GONE
                    captureCameraImageBinding.capturText.isVisible = false
                    takePhoto() // 🔥 Auto Capture Photo when countdown finishes
                }
            }
        }

        handler?.post(countdownRunnable as Runnable)
    }

    // 🚀 Call this when the button is clicked to stop the countdown
    private fun stopCountdown() {
        countdownRunnable?.let { handler?.removeCallbacks(it) }
        captureCameraImageBinding.countdownText.visibility = View.GONE
        captureCameraImageBinding.capturText.isVisible = false
    }

    private fun aspectRatio(width: Int, height: Int): Int {
        val previewRatio = max(width, height).toDouble() / min(width, height)
        return if (abs(previewRatio - 4.0 / 3.0) <= abs(previewRatio - 16.0 / 9.0)) {
            AspectRatio.RATIO_4_3
        } else {
            AspectRatio.RATIO_16_9
        }
    }

    private fun startBackgroundThread() {
        backgroundThread = HandlerThread("CameraBackground").apply { start() }
        backgroundHandler = Handler(backgroundThread.looper)
    }

    private fun stopBackgroundThread() {
        if(::backgroundThread.isInitialized){
            backgroundThread.quitSafely()
            backgroundThread.join()
        }
    }

    // Initialize ImageReader for capturing images
    private fun setupImageReader() {
        imageReader = ImageReader.newInstance(1920, 1080, ImageFormat.JPEG, 2)
        imageReader.setOnImageAvailableListener({ reader ->
            val image = reader.acquireLatestImage()
            image?.let {
                saveImage(it)
            }
        }, backgroundHandler)
    }


    private fun startCamera2() {
        previewView.visibility = View.GONE  // Hide CameraX preview
        textureView.visibility = View.VISIBLE  // Show Camera2 preview

        val cameraId = cameraManager.cameraIdList.find { id ->
            val characteristics = cameraManager.getCameraCharacteristics(id)
            characteristics.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_FRONT
        }

        if (textureView.isAvailable) {
            openCamera2(cameraId)
        } else {
            textureView.surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
                    openCamera2(cameraId)
                }

                override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {}

                override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean = false

                override fun onSurfaceTextureUpdated(surface: SurfaceTexture) {}
            }
        }

    }

    // Open Camera2 and create session
    private fun openCamera2(cameraId: String?) {
        if(cameraId==null){
            dispatchTakePictureIntent()
            return
        }
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), 101)
            return
        }

        startBackgroundThread()
        setupImageReader()

        cameraManager.openCamera(cameraId, object : CameraDevice.StateCallback() {
            override fun onOpened(camera: CameraDevice) {
                cameraDevice = camera
                val targets = listOf(Surface(textureView.surfaceTexture),imageReader.surface)
                captureRequestBuilder = camera.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW)
                captureRequestBuilder.addTarget(targets[0])

                camera.createCaptureSession(targets, object : CameraCaptureSession.StateCallback() {
                    override fun onConfigured(session: CameraCaptureSession) {
                        captureSession = session
                        captureSession?.setRepeatingRequest(captureRequestBuilder.build(), null, backgroundHandler)
                    }

                    override fun onConfigureFailed(session: CameraCaptureSession) {}
                }, backgroundHandler)
            }

            override fun onDisconnected(camera: CameraDevice) {
                camera.close()
            }

            override fun onError(camera: CameraDevice, error: Int) {
                camera.close()
            }
        }, backgroundHandler)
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
                isFromDefaultCameraCapture = true

            }else{
                Toast.makeText(this, "Photo file is null", Toast.LENGTH_SHORT).show()
                finish()
            }
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "No camera app available", Toast.LENGTH_SHORT).show()
            finish()
        }catch (e: Exception) {
            Toast.makeText(this, "Failed to capture photo", Toast.LENGTH_SHORT).show()
            finish()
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

    // Initialize ActivityResultLauncher
    val takePictureLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                // Handle the captured image
                val rotationFixedFilePath = fixImageRotation(currentPhotoPath)
                val photoURI: Uri = FileProvider.getUriForFile(
                    this,
                    "${packageName}.provider",
                    File(rotationFixedFilePath)
                )
                startUCropImage(photoURI)
            }else{
                finish()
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

    val uCropActivityResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result: ActivityResult ->
            if (result.data != null && result.resultCode == RESULT_OK) {
                val uri = UCrop.getOutput(result.data!!)
                if(uri!=null){
                    val selectedImageFile = File(FileUtils.getPath(this, uri))
                    gotoNextScreen(selectedImageFile.absolutePath)
                    if(isFromDefaultCameraCapture){
                        finish()
                    }
                }else{
                    finish()
                }
            }else{
                finish()
            }
        }


    fun takePhoto() {
        imageCapture?.let {
            val file = File(getExternalFilesDir(null), "${System.currentTimeMillis()}.jpg")
            val outputOptions = ImageCapture.OutputFileOptions.Builder(file).build()

            it.takePicture(outputOptions, ContextCompat.getMainExecutor(this),
                object : ImageCapture.OnImageSavedCallback {
                    override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                        // 🔥 Fix rotation
                        val rotateImagePath = fixImageRotation(file.absolutePath)
                        gotoNextScreen(rotateImagePath)
                    }

                    override fun onError(exception: ImageCaptureException) {
                        exception.printStackTrace()
                        captureWithCamera2() // Fallback to Camera2
                    }
                })
        } ?: captureWithCamera2() // If imageCapture is null, use Camera2

    }

    // Capture Image using Camera2
    private fun captureWithCamera2() {
        if(::captureRequestBuilder.isInitialized){
            captureRequestBuilder.set(CaptureRequest.CONTROL_AF_TRIGGER, CameraMetadata.CONTROL_AF_TRIGGER_START)
            captureRequestBuilder.addTarget(imageReader.surface)
            captureSession?.capture(captureRequestBuilder.build(), object : CameraCaptureSession.CaptureCallback() {
                override fun onCaptureCompleted(session: CameraCaptureSession, request: CaptureRequest, result: TotalCaptureResult) {
                    super.onCaptureCompleted(session, request, result)
                    Log.e("Camera2", "Image Capture Completed")
                }
            }, backgroundHandler)
        }
    }

    // Save captured image
    private fun saveImage(image: Image) {
        val buffer = image.planes[0].buffer
        val bytes = ByteArray(buffer.remaining())
        buffer.get(bytes)

        val file = File(getExternalFilesDir(null), "captured_${System.currentTimeMillis()}.jpg")
        try {
            FileOutputStream(file).use { output ->
                output.write(bytes)
            }

            // 🔥 Fix rotation
            val rotateImagePath = fixImageRotation(file.absolutePath)

            // ✅ Send to next screen
            gotoNextScreen(rotateImagePath)
            Log.e("Camera2", "Image saved at: ${file.absolutePath}")

        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            image.close()
        }
    }

    // Save captured image
    private fun saveCamera1CaptureImage(data: ByteArray) {
        try {
            val bitmap = BitmapFactory.decodeByteArray(data, 0, data.size)
            val rotatedBitmap = rotateBitmapIfNeeded(bitmap, Camera.CameraInfo.CAMERA_FACING_FRONT)

            val file = File(getExternalFilesDir(null), "captured_image.jpg")
            FileOutputStream(file).use { out ->
                rotatedBitmap.compress(Bitmap.CompressFormat.JPEG, 100, out)
            }
            gotoNextScreen(file.absolutePath)
            Log.d("CameraCapture", "Image saved at: ${file.absolutePath}")
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun rotateBitmapIfNeeded(bitmap: Bitmap, cameraId: Int): Bitmap {
        val rotation = getCameraRotation(cameraId)
        val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    private fun getCameraRotation(cameraId: Int): Int {
        val cameraInfo = Camera.CameraInfo()
        Camera.getCameraInfo(cameraId, cameraInfo)

        val rotation = (windowManager.defaultDisplay.rotation * 90) % 360
        return if (cameraInfo.facing == Camera.CameraInfo.CAMERA_FACING_FRONT) {
            (360 - (cameraInfo.orientation + rotation) % 360) % 360
        } else {
            (cameraInfo.orientation - rotation + 360) % 360
        }
    }

    private fun fixImageRotation(imagePath: String): String {
        return try {
            val exif = ExifInterface(imagePath)
            // Get sensor rotation
            val sensorOrientation = if(cameraDevice?.id!=null){
                getCameraSensorOrientation(cameraDevice!!.id)
            } else{
                windowManager.defaultDisplay.rotation
            }

            val exifOrientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            val rotationDegrees = when (exifOrientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90
                ExifInterface.ORIENTATION_ROTATE_180 -> 180
                ExifInterface.ORIENTATION_ROTATE_270 -> 270
                else -> 0
            }

            val finalRotation = (sensorOrientation + rotationDegrees) % 360
            Log.e("Camera2", "Sensor Orientation: $sensorOrientation, Rotation Fix: $finalRotation")

            if (finalRotation != 0) {
                val bitmap = BitmapFactory.decodeFile(imagePath)
                val matrix = Matrix()
                matrix.postRotate(finalRotation.toFloat())

                val rotatedBitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)

                val correctedFile = File(getExternalFilesDir(null), "corrected_${System.currentTimeMillis()}.jpg")
                FileOutputStream(correctedFile).use { out ->
                    rotatedBitmap.compress(Bitmap.CompressFormat.JPEG, 100, out)
                }

                correctedFile.absolutePath
            } else {
                imagePath // No rotation needed
            }
        } catch (e: Exception) {
            e.printStackTrace()
            imagePath
        }
    }

    private fun getCameraSensorOrientation(cameraId: String): Int {
        val characteristics = cameraManager.getCameraCharacteristics(cameraId)
        return characteristics.get(CameraCharacteristics.SENSOR_ORIENTATION) ?: 0
    }

    private fun gotoNextScreen(capturePhotoFilePath:String){
        val intent = Intent(this,SelectDressTypeActivity::class.java)
        intent.flags =  Intent.FLAG_ACTIVITY_NEW_TASK
        intent.putExtra("capture_photo",capturePhotoFilePath)
        intent.putExtra("dresses_for",dressesFor)
        startActivity(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        stopCountdown()
        stopBackgroundThread()
    }
}
