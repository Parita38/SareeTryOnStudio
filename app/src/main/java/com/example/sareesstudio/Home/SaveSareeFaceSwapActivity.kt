package com.example.sareesstudio.Home

import android.app.Activity
import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.media.MediaScannerConnection
import android.os.Bundle
import android.os.Environment
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import coil.Coil
import coil.request.ImageRequest
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.request.RequestOptions
import com.example.sareesstudio.R
import com.example.sareesstudio.Viewmodel.DressTryOnResultModel
import com.example.sareesstudio.databinding.ActivitySaveSareeFaceSwapBinding
import com.example.sareesstudio.utils.ViewControll
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.google.zxing.common.BitMatrix
import com.journeyapps.barcodescanner.BarcodeEncoder
import java.io.File
import java.io.FileOutputStream

class SaveSareeFaceSwapActivity : AppCompatActivity() {
    private lateinit var faceSwapData: DressTryOnResultModel
    private lateinit var saveSareeFaceSwapBinding:ActivitySaveSareeFaceSwapBinding
    private var downloadFile:File? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        saveSareeFaceSwapBinding = ActivitySaveSareeFaceSwapBinding.inflate(layoutInflater)
        setContentView(saveSareeFaceSwapBinding.root)
        initView()
    }

    private fun initView() {
        faceSwapData = intent.getSerializableExtra("data") as DressTryOnResultModel
        Glide.with(this).load(faceSwapData.tryon_image)
            .apply(RequestOptions.diskCacheStrategyOf(DiskCacheStrategy.NONE))
            .skipMemoryCache(true)
            .placeholder(ViewControll.setSimmerDrawble(this))
            .into(saveSareeFaceSwapBinding.imgThemeItem)
        setQrCodeScanner()
        saveSareeFaceSwapBinding.icArrowBack.setOnClickListener({
            onBackPressedDispatcher.onBackPressed()
        })
        saveSareeFaceSwapBinding.btnDownload.setOnClickListener({
            if(downloadFile==null){
                if(ViewControll.checkStoragePermission(this)){
                    saveOrShareSwapPhoto(faceSwapData.tryon_image)
                }
            }else{
                Toast.makeText(this, "File Already Exist", Toast.LENGTH_SHORT).show()
            }
        })
    }

    fun generateQRCode(imageUrl: String): Bitmap? {
        return try {
            val bitMatrix: BitMatrix = MultiFormatWriter().encode(imageUrl, BarcodeFormat.QR_CODE, 650, 650)

            // Remove white padding (find the first and last black pixel)
            val width = bitMatrix.width
            val height = bitMatrix.height
            var minX = width
            var minY = height
            var maxX = 0
            var maxY = 0

            for (x in 0 until width) {
                for (y in 0 until height) {
                    if (bitMatrix[x, y]) {
                        if (x < minX) minX = x
                        if (y < minY) minY = y
                        if (x > maxX) maxX = x
                        if (y > maxY) maxY = y
                    }
                }
            }

            // Create a new BitMatrix without padding
            val newWidth = maxX - minX + 1
            val newHeight = maxY - minY + 1
            val trimmedMatrix = BitMatrix(newWidth, newHeight)
            for (x in 0 until newWidth) {
                for (y in 0 until newHeight) {
                    if (bitMatrix[x + minX, y + minY]) {
                        trimmedMatrix.set(x, y)
                    }
                }
            }

            val barcodeEncoder = BarcodeEncoder()
            barcodeEncoder.createBitmap(trimmedMatrix)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun setQrCodeScanner(){
        val qrCodeBitmap = generateQRCode(faceSwapData.tryon_image)
        if(qrCodeBitmap!=null){
            saveSareeFaceSwapBinding.imgQrCodeScan.setImageBitmap(qrCodeBitmap)
            saveSareeFaceSwapBinding.llQrCodeScanner.isVisible = true
        }
    }

    private fun saveOrShareSwapPhoto(imgUrl: String?){
        try{
            ViewControll.showPhotoSaveDialog(this,getString(R.string.saving))
            val filePath= imgUrl?.split("/")
            val fileName = filePath?.get(filePath.size -1)
            val request = ImageRequest.Builder(this)
                .data(imgUrl)
                .target { drawable ->
                    val bitmap = (drawable as BitmapDrawable).bitmap
                    fileName?.let { savePhotoToGallery(this, it, bitmap) }
                }
                .build()
            Coil.imageLoader(this).enqueue(request)
        }catch (e: Exception){
            ViewControll.hideDialog()
            e.printStackTrace()
        }
    }

    fun savePhotoToGallery(activity: Activity, fileName: String, bitmap: Bitmap) {
        try {
            val externalPath =
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                    .toString()
            val fileFolder = File(externalPath, activity.getString(R.string.app_name))
            if (!fileFolder.exists()) {
                fileFolder.mkdir()
            }
            val photoFile = File(fileFolder, fileName)
            val out = FileOutputStream(photoFile)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            out.flush()
            out.close()
            MediaScannerConnection.scanFile(
                activity, arrayOf<String>(photoFile.absolutePath), null
            ) { _, _ ->
                activity.runOnUiThread {
                    downloadFile = photoFile
                    ViewControll.hideDialog()
                    Toast.makeText(this, "Photo Saved To Gallery", Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: java.lang.Exception) {
            ViewControll.hideDialog()
            e.printStackTrace()
        }
    }
}