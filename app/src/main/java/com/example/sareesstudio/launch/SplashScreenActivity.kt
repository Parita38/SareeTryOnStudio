package com.example.sareesstudio.launch

import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.util.Log
import android.view.animation.AnimationUtils
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.example.facewixlatest.ApiUtils.APIConstant
import com.example.sareesstudio.Home.HomeDressesForActivity
import com.example.sareesstudio.R
import com.example.sareesstudio.Viewmodel.SareecategoryDataViewModel
import com.example.sareesstudio.databinding.ActivitySplashScreenBinding

class SplashScreenActivity : AppCompatActivity() {

    private lateinit var splashScreenBinding: ActivitySplashScreenBinding
    private lateinit var  sareeCatViewmodel : SareecategoryDataViewModel
    private var isAnimComplete:Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        splashScreenBinding  = ActivitySplashScreenBinding.inflate(layoutInflater)
        setContentView(splashScreenBinding.root)
        sareeCatViewmodel = ViewModelProvider(this).get(SareecategoryDataViewModel::class.java)
        loadingScreen()
        loadSareeCategoryData()
    }

    private fun loadingScreen(){
        val bottomToTop = AnimationUtils.loadAnimation(this, R.anim.bottom_to_top)

        splashScreenBinding.imgAppLogo.startAnimation(bottomToTop)

        // Start the second animation after the first one ends
        bottomToTop.setAnimationListener(object : android.view.animation.Animation.AnimationListener {
            override fun onAnimationStart(animation: android.view.animation.Animation?) {}

            override fun onAnimationEnd(animation: android.view.animation.Animation?) {
                isAnimComplete = true
            }

            override fun onAnimationRepeat(animation: android.view.animation.Animation?) {}
        })
    }

    private fun loadSareeCategoryData(){
        sareeCatViewmodel.fetchDressesForAPI()
        sareeCatViewmodel.dressesForData.observe(this, Observer { dressesForDataList ->
            splashScreenBinding.llPrepareAsset.visibility = LinearLayout.GONE
            val intent = Intent(this@SplashScreenActivity, HomeDressesForActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
        })
        // Observe error LiveData
        sareeCatViewmodel.error.observe(this, Observer { error ->
            Log.e("SareeStudio",localClassName+" Error:="+error)
            Toast.makeText(this, APIConstant.errorSomethingWrong, Toast.LENGTH_SHORT).show()
            finish()
        })
    }
}