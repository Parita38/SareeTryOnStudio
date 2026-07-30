package com.example.sareesstudio.dialog

import android.animation.ObjectAnimator
import android.app.Dialog
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.constraintlayout.motion.widget.Animatable
import androidx.core.animation.doOnEnd
import coil.imageLoader
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.sareesstudio.R
import com.example.sareesstudio.databinding.DialogDressTryonProcessingBinding
import com.example.sareesstudio.utils.ViewControll
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DressTryOnProcessDialog(private val themeUrl: String) :
    BottomSheetDialogFragment() {

    private lateinit var dressTryOnBinding : DialogDressTryonProcessingBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        dressTryOnBinding =
            DialogDressTryonProcessingBinding.inflate(inflater, container, false)
        initView()
        return dressTryOnBinding.root
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return super.onCreateDialog(savedInstanceState).apply {
            setOnShowListener { dialogInterface ->
                val bottomSheet = (dialogInterface as BottomSheetDialog)
                    .findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)

                bottomSheet?.background = ColorDrawable(Color.TRANSPARENT) // Force transparency
                if (bottomSheet != null) {
                    // Set the background to transparent
                    bottomSheet.setBackgroundColor(Color.TRANSPARENT)

                    // Force full height
                    val behavior = BottomSheetBehavior.from(bottomSheet)
                    behavior.state = BottomSheetBehavior.STATE_EXPANDED
                    behavior.skipCollapsed = true
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()

        // Make the dialog full-screen immediately
        dialog?.let { dlg ->
            dlg.setCancelable(false)  // Prevents dismiss on back press
            dlg.setCanceledOnTouchOutside(false)  // Prevents dismiss on outside touch

            val bottomSheet =
                dlg.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
            bottomSheet?.layoutParams?.height = ViewGroup.LayoutParams.MATCH_PARENT
        }
    }

    override fun getTheme(): Int = R.style.BottomSheetDialogTheme

    private fun initView() {
        setSelectedThemeImage()
        startFaceSwapProcess()
    }

    private fun setSelectedThemeImage() {
        try {
            val imageLoader = dressTryOnBinding.imgThemeItem.context.imageLoader
            val request = ImageRequest.Builder(requireActivity())
                .diskCachePolicy(CachePolicy.ENABLED)
                .data(themeUrl)
                .target(dressTryOnBinding.imgThemeItem)
                .placeholder(ViewControll.setLoaderDrawble(requireActivity()))
                .crossfade(true)
                .build()
            val disposable = imageLoader.enqueue(request)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun startFaceSwapProcess() {
        var isTextANimationStart = false
        CoroutineScope(Dispatchers.IO).launch {
            val stepCount = 2
            for (progress in 0..100 step stepCount) {  // Simulate progress update every 10%
                delay(500)  // Simulate API processing delay
                withContext(Dispatchers.Main) {
                    dressTryOnBinding.faceSwapProgress.progress = progress
                    if(isTextANimationStart==false){
                        if(progress>=50){
                            isTextANimationStart =true
                            startTextCycle()
                        }else if(progress>10){
                            isTextANimationStart = true
                            startTextCycle()
                        }
                    }
                }
            }

            withContext(Dispatchers.Main) {
                // Ensure progress reaches 100% when completed
                dressTryOnBinding.faceSwapProgress.progress = 100
            }
        }
    }

    private fun startTextCycle() {
        if(!isAdded){
            return
        }
        val faceSwapProcessText = listOf(
            getString(R.string.ai_generating),
            getString(R.string.please_wait_moment),
            getString(R.string.ai_master_peace_is_ready)
        )
        val handler = Handler(Looper.getMainLooper())
        val interval = 2500L
        var currentIndex = 1
        val runnable = object : Runnable {
            override fun run() {
                // Fade out animation
                val fadeOut =
                    ObjectAnimator.ofFloat(dressTryOnBinding.txtMsg, "alpha", 1f, 0f)
                fadeOut.duration = 500
                fadeOut.start()

                fadeOut.doOnEnd {
                    // Update text after fade out
                    dressTryOnBinding.txtMsg.text = faceSwapProcessText[currentIndex]

                    // Move to the next text
                    currentIndex++
                    // Check if all texts are displayed
                    if (currentIndex == faceSwapProcessText.size) {
                        currentIndex = 0
                    }

                    // Fade in animation
                    val fadeIn =
                        ObjectAnimator.ofFloat(dressTryOnBinding.txtMsg, "alpha", 0f, 1f)
                    fadeIn.duration = 500
                    fadeIn.start()
                }

                // Schedule the next update
                handler.postDelayed(this, interval)
            }
        }

        // Start the cycle immediately
        handler.post(runnable)
    }

}