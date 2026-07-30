package com.example.sareesstudio.Viewmodel

import android.app.Activity
import android.provider.Settings
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.facewixlatest.ApiUtils.APICaller
import com.example.facewixlatest.ApiUtils.APIConstant
import com.example.sareesstudio.utils.PrefsManager
import com.example.sareesstudio.utils.ViewControll
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody.Part.Companion.createFormData
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class SareecategoryDataViewModel () : ViewModel() {

    private val repository = SareeCategoryDataRepository
    private val _allSareeCategory = MutableLiveData<ArrayList<SareeCateDataModel.Data>>()
    val allSareeCategoryList: LiveData<ArrayList<SareeCateDataModel.Data>> get() = _allSareeCategory

    private val _dressesForData = MutableLiveData<ArrayList<DressesForDataModel.Data>>()
    val dressesForData: LiveData<ArrayList<DressesForDataModel.Data>> get() = _dressesForData

    private val _dressesTypeData = MutableLiveData<ArrayList<DressesTypeDataModel.Data>>()
    val dressesTypeData: LiveData<ArrayList<DressesTypeDataModel.Data>> get() = _dressesTypeData

    private val _dressesItemsListData = MutableLiveData<ArrayList<DressesTypeDataModel.Data.Subcategory.Item>>()
    val dressesItemsListData: LiveData<ArrayList<DressesTypeDataModel.Data.Subcategory.Item>> get() = _dressesItemsListData

    private val _selectedCatItem = MutableLiveData<SareeCateDataModel.Data>()
    val selectedCatItem: LiveData<SareeCateDataModel.Data> get() = _selectedCatItem

    private val _selectedDressType = MutableLiveData<DressesTypeDataModel.Data>()
    val selectedDressType: LiveData<DressesTypeDataModel.Data> get() = _selectedDressType

    private val _dressTryOnResultData = MutableLiveData<DressTryOnResultModel?>()
    val dressTryOnResultData: LiveData<DressTryOnResultModel?> get() = _dressTryOnResultData

    private val _uploadUserImageData = MutableLiveData<UploadImageModel?>()
    val uploadUserImageData: LiveData<UploadImageModel?> get() = _uploadUserImageData

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> get() = _error

    // Call API to get all posts
    fun fetchSareeCategoryData() {
        viewModelScope.launch {
            try {
                repository.getSareecategoryListAPI(object : APICaller.APICallBack{
                    override fun <T> onSuccess(modelclass: T): Class<T>? {
                        val getModelClass = modelclass as SareeCateDataModel
                        val categoryList:ArrayList<SareeCateDataModel.Data> = arrayListOf()
                        categoryList.addAll(getModelClass.data)
                        _allSareeCategory.value = categoryList
                        SareeCategoryDataRepository.saveAllSareeCatData(categoryList)
                        return null
                    }

                    override fun onFailure() {
                        _error.postValue("Error: ${APIConstant.errorSomethingWrong}")
                    }
                })
            } catch (e: Exception) {
                _error.postValue("Error: ${e.message}")
            }
        }
    }

    fun fetchDressesTypeData(cType:String) {
        viewModelScope.launch {
            try {
                repository.getDressesTypeAPI(cType,object : APICaller.APICallBack{
                    override fun <T> onSuccess(modelclass: T): Class<T>? {
                        val getModelClass = modelclass as DressesTypeDataModel
                        _dressesTypeData.value = getModelClass.data
                        SareeCategoryDataRepository.savDressesTypeData(getModelClass.data)
                        return null
                    }

                    override fun onFailure() {
                        _error.postValue("Error: ${APIConstant.errorSomethingWrong}")
                    }
                })
            } catch (e: Exception) {
                _error.postValue("Error: ${e.message}")
            }
        }
    }

    fun fetchDressesItemsData(dressItemList: ArrayList<DressesTypeDataModel.Data.Subcategory.Item>) {
        _dressesItemsListData.value = dressItemList
      /*  viewModelScope.launch {
            try {
                repository.getDressesItemsDataAPI(dressTypeId,object : APICaller.APICallBack{
                    override fun <T> onSuccess(modelclass: T): Class<T>? {
                        val getModelClass = modelclass as DressesItemsDataModel
                        _dressesItemsListData.value = getModelClass.data
                        return null
                    }

                    override fun onFailure() {
                        _error.postValue("Error: ${APIConstant.errorSomethingWrong}")
                    }
                })
            } catch (e: Exception) {
                _error.postValue("Error: ${e.message}")
            }
        }*/
    }

    // Call API to get all posts
    fun fetchDressesForAPI() {
        viewModelScope.launch {
            try {
                repository.getDressesForDataAPI(object : APICaller.APICallBack{
                    override fun <T> onSuccess(modelclass: T): Class<T>? {
                        val getModelClass = modelclass as DressesForDataModel
                        _dressesForData.value = getModelClass.data
                        SareeCategoryDataRepository.savDressesForData(getModelClass.data)
                        return null
                    }

                    override fun onFailure() {
                        _error.postValue("Error: ${APIConstant.errorSomethingWrong}")
                    }
                })
            } catch (e: Exception) {
                _error.postValue("Error: ${e.message}")
            }
        }
    }

    fun resetTryOnResultData() {
        _dressTryOnResultData.postValue(null)  // Clear the previous value before calling API
        _error.postValue(null)  // Clear the previous value before calling API
    }

    fun resetUploadImageData() {
        _uploadUserImageData.postValue(null)  // Clear the previous value before calling API
        _error.postValue(null)  // Clear the previous value before calling API
    }

    fun fetchDressTryOnAPI(activity: Activity,imgFile: File,garmentId:String,deviceId:String) {
        viewModelScope.launch {
            try {
                Log.e("garmentId===",""+garmentId)
                val requestBody = imgFile.asRequestBody("image".toMediaTypeOrNull())
                val imageMultiPart = requestBody.let {
                   createFormData("uploadthisimage", imgFile.name, it)
                }
                val imageId  = PrefsManager.getImageID(activity)
                val hashMapData : HashMap<String?, RequestBody?> = HashMap<String?, RequestBody?> ()
                hashMapData.put(APIConstant.Parameter.HUMAN_ID,ViewControll.convertStringToRequestBody(imageId))
                hashMapData.put(APIConstant.Parameter.WIX_USER,ViewControll.convertStringToRequestBody(deviceId))
                hashMapData.put(APIConstant.Parameter.GARMENT_ID,ViewControll.convertStringToRequestBody(garmentId))
                repository.uploadUserFaceSwapAPI(hashMapData,object : APICaller.APICallBackWithError{
                    override fun <T> onSuccess(modelclass: T): Class<T>? {
                        val getModelClass = modelclass as DressTryOnResultModel
                        if (getModelClass.status.equals("error")) {
                            _error.postValue(APIConstant.fileNotSupported)
                            return null
                        }
                        if (getModelClass.tryon_image.isEmpty()) {
                            _error.postValue(APIConstant.fileNotSupported)
                            return null
                        }
                        _dressTryOnResultData.value = getModelClass
                        return null
                    }

                    override fun onFailure(errorMsg: String) {
                        if(errorMsg.equals(APIConstant.serverTimeOut)){
                            _error.postValue(APIConstant.serverTimeOut)
                        }else{
                            _error.postValue(APIConstant.fileNotSupported)
                        }
                    }

                })
            } catch (e: Exception) {
                _error.postValue("Error: ${e.message}")
            }
        }
    }

    fun fetchCustomSareeTryOnAPI(activity: Activity,imgFile: File,deviceId:String) {
        viewModelScope.launch {
            try {
                val requestBody = imgFile.asRequestBody("image".toMediaTypeOrNull())
                val imageMultiPart = requestBody.let {
                    createFormData("userfile", imgFile.name, it)
                }
                val imageId  = PrefsManager.getImageID(activity)
                val hashMapData : HashMap<String, RequestBody> = HashMap<String, RequestBody> ()
                hashMapData.put(APIConstant.Parameter.HUMAN_ID,ViewControll.convertStringToRequestBody(imageId))
                hashMapData.put(APIConstant.Parameter.WIX_USER,ViewControll.convertStringToRequestBody(deviceId))
                hashMapData.put(APIConstant.Parameter.THEMES_FOR,ViewControll.convertStringToRequestBody("women"))
                hashMapData.put(APIConstant.Parameter.DRESS_TYPE,ViewControll.convertStringToRequestBody("Saree"))
                repository.uploadUserCustomSareeSwapAPI(hashMapData,imageMultiPart,object : APICaller.APICallBack{
                    override fun <T> onSuccess(modelclass: T): Class<T>? {
                        val getModelClass = modelclass as DressTryOnResultModel
                        if (getModelClass.status.equals("error")) {
                            _error.postValue(APIConstant.fileNotSupported)
                            return null
                        }
                        if (getModelClass.tryon_image.isEmpty()) {
                            _error.postValue(APIConstant.fileNotSupported)
                            return null
                        }
                        _dressTryOnResultData.value = getModelClass
                        return null
                    }

                    override fun onFailure() {
                        _error.postValue(APIConstant.serverTimeOut)
                    }
                })
            } catch (e: Exception) {
                _error.postValue("Error: ${e.message}")
            }
        }
    }

    fun uploadCaptureImageAPI(activity: Activity,imgFile: File) {
        viewModelScope.launch {
            try {
                val requestBody = imgFile.asRequestBody("image".toMediaTypeOrNull())
                val imageMultiPart = requestBody.let {
                    createFormData("userfile", imgFile.name, it)
                }
                val deviceId = Settings.Secure.getString(activity.contentResolver, Settings.Secure.ANDROID_ID)
                val hashMapData : HashMap<String, RequestBody> = HashMap<String, RequestBody> ()
                hashMapData.put(APIConstant.Parameter.USER_ID,ViewControll.convertStringToRequestBody(deviceId))
                repository.uploadUserImageAPI(hashMapData,imageMultiPart,object : APICaller.APICallBack{
                    override fun <T> onSuccess(modelclass: T): Class<T>? {
                        val getModelClass = modelclass as UploadImageModel
                        if (getModelClass.status==false) {
                            _error.postValue(APIConstant.fileNotSupported)
                            return null
                        }
                        _uploadUserImageData.value = getModelClass
                        PrefsManager.saveImageId(activity,getModelClass.id)
                        SareeCategoryDataRepository.saveUploadedImageData(getModelClass)
                        return null
                    }

                    override fun onFailure() {
                        _error.postValue("Error: ${APIConstant.errorSomethingWrong}")
                    }
                })
            } catch (e: Exception) {
                _error.postValue("Error: ${e.message}")
            }
        }
    }


    fun getSelectedCatItem(){
        val selectedItem = SareeCategoryDataRepository.getSelectedSareeCatData()
        _selectedCatItem.postValue(selectedItem)
    }

    fun getSelectedDressType(){
        val selectedItem = SareeCategoryDataRepository.getSelectedDressTypeData()
        _selectedDressType.postValue(selectedItem)
    }

    fun getAllCatList(){
        val allCatList = SareeCategoryDataRepository.getAllSareeCatData()
        _allSareeCategory.postValue(allCatList)
    }

    fun getDressesForList(){
        val dressesForDataList = SareeCategoryDataRepository.getDressesForData()
        _dressesForData.postValue(dressesForDataList)
    }

    fun getDressesTypeList(){
        val dressesTypeDataList = SareeCategoryDataRepository.getDressesTypeData()
        _dressesTypeData.postValue(dressesTypeDataList)
    }

    fun setAllCatList(list: ArrayList<SareeCateDataModel.Data>) {
        _allSareeCategory.value = list
    }

    fun setSelectedCatItem(selectedItem: SareeCateDataModel.Data) {
        _selectedCatItem.value = selectedItem
    }
}