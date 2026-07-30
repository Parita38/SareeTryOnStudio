package com.example.sareesstudio.Home

import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewTreeObserver
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.example.sareesstudio.R
import com.example.sareesstudio.Viewmodel.DressesForDataModel
import com.example.sareesstudio.Viewmodel.SareeCateDataModel
import com.example.sareesstudio.Viewmodel.SareeCategoryDataRepository
import com.example.sareesstudio.Viewmodel.SareecategoryDataViewModel
import com.example.sareesstudio.adapter.DressesForDataAdapter
import com.example.sareesstudio.databinding.ActivityHomeDressesForBinding
import com.example.sareesstudio.dialog.UploadPhotoDialog


class HomeDressesForActivity : AppCompatActivity() {

    private var dressesForAdapter: DressesForDataAdapter?= null
    private lateinit var sareeCategoryBinding: ActivityHomeDressesForBinding
    private lateinit var sareeCatViewmodel: SareecategoryDataViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        sareeCategoryBinding = ActivityHomeDressesForBinding.inflate(layoutInflater)
        setContentView(sareeCategoryBinding.root)
        sareeCatViewmodel = ViewModelProvider(this).get(SareecategoryDataViewModel::class.java)
        initView()
    }

    private fun initView() {
        sareeCatViewmodel.getDressesForList()
        sareeCatViewmodel.dressesForData.observe(this, Observer { dressesForList ->
            dressesForAdapter = DressesForDataAdapter(this,dressesForList){dressesForItem->
                gotoNextScreen(dressesForItem)
            }
            // Force RecyclerView to layout first
            sareeCategoryBinding.recyclerSareeCategory.post {
                sareeCategoryBinding.recyclerSareeCategory.requestLayout()
                sareeCategoryBinding.recyclerSareeCategory.invalidate()

                // Delay execution slightly to ensure measurement is complete
                sareeCategoryBinding.recyclerSareeCategory.postDelayed({
                    val height = sareeCategoryBinding.recyclerSareeCategory.height
                    if (height > 0) {
                        dressesForAdapter?.setRecyclerViewHeight(height)
                        sareeCategoryBinding.recyclerSareeCategory.adapter = dressesForAdapter
                    }
                }, 100) // Small delay
            }
        })
        // Observe error LiveData
        sareeCatViewmodel.error.observe(this, Observer { error ->
            Log.e("SareeStudio", localClassName + " Error:=" + error)
        })

    }

    private fun gotoNextScreen(itemData: DressesForDataModel.Data) {
        /*val intent = Intent(this, TakeCameraPhotoActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        intent.putExtra("dresses_for", itemData.ctype)
        startActivity(intent)*/
        val uploadPhotoDialog = UploadPhotoDialog(itemData.ctype)
        uploadPhotoDialog.show(supportFragmentManager, "UploadPhotoDialog")
    }

    // Handle the permission result
    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == 107) {
            val fragment = supportFragmentManager.findFragmentByTag("UploadPhotoDialog")
            if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                if (fragment is UploadPhotoDialog) {
                    fragment.openCamera()
                }
            } else {
                Toast.makeText(this, "Permissions required to use camera", Toast.LENGTH_SHORT).show()
                if (fragment is UploadPhotoDialog) {
                    fragment.dismiss()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (dressesForAdapter != null) {
            dressesForAdapter?.resetSelection()
        }
    }
}