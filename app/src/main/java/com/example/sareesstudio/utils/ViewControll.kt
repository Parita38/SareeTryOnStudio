package com.example.sareesstudio.utils

import android.Manifest
import android.app.Activity
import android.app.Dialog
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Build
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.ContextCompat.getColor
import androidx.swiperefreshlayout.widget.CircularProgressDrawable
import com.example.sareesstudio.R
import com.facebook.shimmer.Shimmer
import com.facebook.shimmer.ShimmerDrawable
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody

class ViewControll {
    companion object{

        private var dialog: Dialog? = null

        fun showMessage(activity: Activity, message: String) {
            Toast.makeText(activity, message, Toast.LENGTH_SHORT).show()
        }

        fun setSimmerDrawble(activity: Activity): Drawable {
            val shimmer = Shimmer.ColorHighlightBuilder()
                .setBaseColor(activity.getColor(R.color.light_gray))
                .setWidthRatio(5f)
                .setHighlightColor(getColor(activity, R.color.light_gray))
                .setShape(Shimmer.Shape.RADIAL)
                .setDuration(1000)
                .setDirection(Shimmer.Direction.LEFT_TO_RIGHT)
                .setAutoStart(true)
                .build()

            //create ShimmerDrawable()
            val shimmerDrawable = ShimmerDrawable()
            shimmerDrawable.setShimmer(shimmer)
            return shimmerDrawable
        }

        fun convertStringToRequestBody(itemValue: String): RequestBody {
            return itemValue.toRequestBody("multipart/form-data".toMediaTypeOrNull())
        }


        fun checkStoragePermission(activity: Activity): Boolean {
            return if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) { // Android 9 and below
                if (ContextCompat.checkSelfPermission(activity, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED
                ) {
                    ActivityCompat.requestPermissions(activity, arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), 101)
                    false
                } else {
                    true
                }
            } else {
                true // No permission needed for Android 10+
            }
        }

        fun showPhotoSaveDialog(activity: Activity, txt_message: String) {
            dialog = Dialog(activity)
            dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
            dialog?.setCancelable(false)
            dialog?.setCanceledOnTouchOutside(false)
            dialog?.setContentView(R.layout.popup_save_photo)
            val txtMessage = dialog?.findViewById<View>(R.id.tv_title) as TextView
            txtMessage.text = txt_message
            dialog?.getWindow()?.setBackgroundDrawableResource(android.R.color.transparent)
            dialog?.getWindow()?.setDimAmount(0.70f)
            if (activity.isFinishing) {
                return
            }
            dialog?.show()
        }

        fun hideDialog() {
            try {
                if (dialog != null && dialog?.isShowing() == true) {
                    dialog?.dismiss()
                    dialog = null
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        fun diableActivityClick(activity: Activity){
            activity.window.setFlags(
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
        }
        fun enableActivityClick(activity: Activity){
            activity.window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
        }


        fun setLoaderDrawble(activity: Activity): Drawable {
            val drawable = CircularProgressDrawable(activity)
            drawable.setColorSchemeColors(
                activity.getColor(R.color.purple),
                activity.getColor(R.color.purple_200),
                activity.getColor(R.color.purple_500)
            )
            drawable.centerRadius = 30f
            drawable.strokeWidth = 5f
            drawable.start()
            return drawable
        }

    }
}