package com.example.sareesstudio.Home

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.hardware.Camera
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Surface
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.impl.utils.MatrixExt.postRotate
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import com.example.sareesstudio.R
import com.example.sareesstudio.databinding.ActivityUsbCameraBinding
import com.journeyapps.barcodescanner.CameraPreview
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class UsbCameraActivity : AppCompatActivity() {
    private lateinit var binding: ActivityUsbCameraBinding
    private var camera: Camera? = null
    private lateinit var preview: CameraPreview
    private var dressesFor: String = ""
    private var capturedPhotoFile: File? = null
    private var handler: Handler? = null
    private var countdownRunnable: Runnable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        binding = ActivityUsbCameraBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initView()
    }

    private fun initView() {
        dressesFor = intent.extras?.getString("dresses_for").toString()
        checkPermissionsAndStartCamera()
        binding.captureButton.setOnClickListener {
            stopCountdown()
            takePhoto()
        }
        binding.llToolbar.icBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        binding.icCameraRetake.setOnClickListener{
            binding.llCapturePreview.isVisible = false
            binding.llCapturePhoto.isVisible = true
        }
        binding.icDone.setOnClickListener{
            if(capturedPhotoFile!=null){
                binding.llCapturePreview.isVisible = false
                binding.llCapturePhoto.isVisible = true
                capturedPhotoFile?.absolutePath?.let { it1 -> gotoNextScreen(it1) }
            }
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
            startUSBCamera(false)  // Start CameraX if all required permissions are granted
        }
    }

    // Handle the permission result
    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ){
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 107) {
            if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                startUSBCamera(false)
            }else {
                Toast.makeText(this, "Permissions required to use camera", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun startUSBCamera(isFromResume:Boolean){
        camera = getCameraInstance()
        camera?.let {
            preview = CameraPreview(this, it)
            binding.previewView.addView(preview)
            if(!isFromResume){
                startCountdown(10)
            }
        }
    }

    private fun takePhoto(){
        camera?.takePicture(null, null, pictureCallback)
    }

    private fun getCameraInstance(): Camera? {
        return try {
            camera = Camera.open(Camera.CameraInfo.CAMERA_FACING_FRONT)
            camera?.setDisplayOrientation(getCameraRotation(Camera.CameraInfo.CAMERA_FACING_FRONT)) // Apply correct rotation
            return camera
        } catch (e: Exception) {
            null
        }
    }

    private fun getBestSize(sizes: List<Camera.Size>): Camera.Size {
        val (screenWidth, screenHeight) = getScreenSize()

        // Find the closest size that matches the screen aspect ratio
        return sizes.minByOrNull {
            Math.abs(it.width - screenWidth) + Math.abs(it.height - screenHeight)
        } ?: sizes[0] // Fallback to the first available size
    }

    private fun getScreenSize(): Pair<Int, Int> {
        val displayMetrics = resources.displayMetrics
        return Pair(displayMetrics.widthPixels, displayMetrics.heightPixels)
    }

    private val pictureCallback = Camera.PictureCallback { data, camera ->
        val pictureFile = getOutputMediaFile() ?: return@PictureCallback

        try {
            // Decode Byte Array to Bitmap
            val bitmap = BitmapFactory.decodeByteArray(data, 0, data.size)
            val rotatedBitmap = rotateBitmap(bitmap, getCameraRotation(Camera.CameraInfo.CAMERA_FACING_FRONT),true)

            // Save Image
            FileOutputStream(pictureFile).use { fos ->
                rotatedBitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos)
            }

            capturedPhotoFile = pictureFile
            binding.imgPreview.setImageBitmap(rotatedBitmap)
            binding.llCapturePreview.isVisible = true
            binding.llCapturePhoto.isVisible = false

            // Restart Preview
            camera.startPreview()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun gotoNextScreen(capturePhotoFilePath:String){
        val intent = Intent(this,SelectDressTypeActivity::class.java)
        intent.flags =  Intent.FLAG_ACTIVITY_NEW_TASK
        intent.putExtra("capture_photo",capturePhotoFilePath)
        intent.putExtra("dresses_for",dressesFor)
        startActivity(intent)
    }

    private fun getOutputMediaFile(): File? {
        val mediaStorageDir = File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "MyCameraApp")
        if (!mediaStorageDir.exists()) {
            if (!mediaStorageDir.mkdirs()) return null
        }
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        return File("${mediaStorageDir.path}${File.separator}IMG_$timeStamp.jpg")
    }

    private fun rotateBitmap(bitmap: Bitmap, rotation: Int,flip:Boolean): Bitmap {
        val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
        if (flip) {
            // Flip horizontally for front camera
            matrix.postScale(-1f, 1f)
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    private fun getCameraRotation(cameraId: Int): Int {
        val cameraInfo = Camera.CameraInfo()
        Camera.getCameraInfo(cameraId, cameraInfo)

        val rotation = windowManager.defaultDisplay.rotation
        val degrees = when (rotation) {
            Surface.ROTATION_0 -> 0
            Surface.ROTATION_90 -> 90
            Surface.ROTATION_180 -> 180
            Surface.ROTATION_270 -> 270
            else -> 0
        }

        return if (cameraInfo.facing == Camera.CameraInfo.CAMERA_FACING_FRONT) {
            // For front camera, compensate for mirroring
            (cameraInfo.orientation + degrees) % 360
        } else {
            // For back camera
            (cameraInfo.orientation - degrees + 360) % 360
        }
    }

    private fun startCountdown(seconds: Int) {
        val countdownText = findViewById<TextView>(R.id.countdownText)
        countdownText.visibility = View.VISIBLE
        binding.capturText.isVisible = true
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
                    binding.capturText.isVisible = false
                    takePhoto() // 🔥 Auto Capture Photo when countdown finishes
                }
            }
        }

        handler?.post(countdownRunnable as Runnable)
    }

    // 🚀 Call this when the button is clicked to stop the countdown
    private fun stopCountdown() {
        countdownRunnable?.let { handler?.removeCallbacks(it) }
        binding.countdownText.visibility = View.GONE
        binding.capturText.isVisible = false
    }

  override fun onResume() {
        super.onResume()
        if (camera == null) {
            startUSBCamera(true)
        }
    }

    override fun onPause() {
        super.onPause()
        releaseCamera()
    }

    private fun releaseCamera() {
        camera?.stopPreview()
        camera?.release()
        camera = null
    }

    override fun onDestroy() {
        super.onDestroy()
        stopCountdown()
        releaseCamera()
    }

    inner class CameraPreview(context: Context, private val camera: Camera) : SurfaceView(context), SurfaceHolder.Callback {
        private val holderCallback: SurfaceHolder = holder.apply {
            addCallback(this@CameraPreview)
        }

        override fun surfaceCreated(holder: SurfaceHolder) {
            try {
                camera.setPreviewDisplay(holder)
                camera.setDisplayOrientation(90) // Adjust preview orientation
                camera.startPreview()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            if (holder.surface == null) return
            try {
                camera.stopPreview()
            } catch (e: Exception) {}

            try {
                camera.setPreviewDisplay(holder)
                camera.setDisplayOrientation(90) // Adjust preview orientation
                camera.startPreview()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        override fun surfaceDestroyed(holder: SurfaceHolder) {
            camera.release()
        }
    }
}

