package com.example.sareesstudio.Viewmodel

import com.example.facewixlatest.ApiUtils.APICaller
import com.example.facewixlatest.ApiUtils.APIConstant
import okhttp3.MultipartBody
import okhttp3.RequestBody


object SareeCategoryDataRepository {

    private var sareeCatData: SareeCateDataModel.Data = SareeCateDataModel.Data()
    private var selectedDressType: DressesTypeDataModel.Data = DressesTypeDataModel.Data()
    private var uploadedImageData: UploadImageModel = UploadImageModel()
    private var allcategoryList: ArrayList<SareeCateDataModel.Data> = arrayListOf()
    private var dressesForDataList: ArrayList<DressesForDataModel.Data> = arrayListOf()
    private var dressesTypeDataList: ArrayList<DressesTypeDataModel.Data> = arrayListOf()

     fun getSareecategoryListAPI(apiCallBack: APICaller.APICallBack) {
        APICaller.getRequest(APIConstant.API_ENDPOINTS.GET_SAREE_CATEGORY_LIST, HashMap<String, String>(),
            SareeCateDataModel::class.java, apiCallBack)
    }

    fun getDressesForDataAPI(apiCallBack: APICaller.APICallBack) {
        APICaller.getRequest(APIConstant.API_ENDPOINTS.GET_DRESSES_FOR, HashMap<String, String>(),
            DressesForDataModel::class.java, apiCallBack)
    }

    fun getDressesTypeAPI(cType:String,apiCallBack: APICaller.APICallBack) {
        APICaller.getRequest(APIConstant.API_ENDPOINTS.GET_DRESSES_TYPE+cType, HashMap<String, String>(),
            DressesTypeDataModel::class.java, apiCallBack)
    }

    fun getDressesItemsDataAPI(dressTypeId:String,apiCallBack: APICaller.APICallBack) {
        APICaller.getRequest(APIConstant.API_ENDPOINTS.GET_DRESSES_ITEMS+dressTypeId, HashMap<String, String>(),
            DressesItemsDataModel::class.java, apiCallBack)
    }

    fun uploadUserFaceSwapAPI(hashMapData: HashMap<String?, RequestBody?>, apiCallBack: APICaller.APICallBackWithError) {
        val headerData : HashMap<String?, String?>
                = HashMap<String?, String?>()
        headerData.put(APIConstant.Parameter.AUTHORIZATION,APIConstant.KeyParameter.USER_HEADER_AUTHORIZATION_KEY)
        APICaller.postRequest(APIConstant.API_ENDPOINTS.SAREE_FACE_SWAP_API, hashMapData, headerData, DressTryOnResultModel::class.java, apiCallBack)
    }

    fun uploadUserCustomSareeSwapAPI(hashMapData: HashMap<String, RequestBody>, image : MultipartBody.Part, apiCallBack: APICaller.APICallBack) {
        val headerData : HashMap<String, String> = HashMap<String, String>()
        headerData.put(APIConstant.Parameter.AUTHORIZATION,APIConstant.KeyParameter.USER_HEADER_AUTHORIZATION_KEY)
        APICaller.postMultipartRequest(APIConstant.API_ENDPOINTS.CUSTOM_SAREE_SWAP_API, headerData, hashMapData,
            image, DressTryOnResultModel::class.java, apiCallBack)
    }

    fun uploadUserImageAPI(hashMapData: HashMap<String, RequestBody>, image : MultipartBody.Part, apiCallBack: APICaller.APICallBack) {
        val headerData : HashMap<String, String> = HashMap<String, String>()
        headerData.put(APIConstant.Parameter.AUTHORIZATION,APIConstant.KeyParameter.USER_HEADER_AUTHORIZATION_KEY)
        APICaller.postMultipartRequest(APIConstant.API_ENDPOINTS.UPLOAD_USER_IMAGE, headerData, hashMapData,
            image, UploadImageModel::class.java, apiCallBack)
    }

    fun setSelectedSareeCatData(selectedCatData:SareeCateDataModel.Data){
        sareeCatData = selectedCatData
    }

    fun getSelectedSareeCatData(): SareeCateDataModel.Data {
        return sareeCatData
    }

    fun setSelectedDressTypeData(selectedType:DressesTypeDataModel.Data){
        selectedDressType = selectedType
    }

    fun getSelectedDressTypeData(): DressesTypeDataModel.Data {
        return selectedDressType
    }

    fun saveUploadedImageData(imageData:UploadImageModel){
        uploadedImageData = imageData
    }

    fun getUploadedImageData(): UploadImageModel {
        return uploadedImageData
    }

    fun saveAllSareeCatData(allCatDataList:ArrayList<SareeCateDataModel.Data>){
        allcategoryList = allCatDataList
    }

    fun savDressesForData(dressesForList:ArrayList<DressesForDataModel.Data>){
        dressesForDataList = dressesForList
    }

    fun getDressesForData(): ArrayList<DressesForDataModel.Data> {
        return dressesForDataList
    }

    fun savDressesTypeData(dressesTypeList:ArrayList<DressesTypeDataModel.Data>){
        dressesTypeDataList = dressesTypeList
    }

    fun getDressesTypeData(): ArrayList<DressesTypeDataModel.Data> {
        return dressesTypeDataList
    }

    fun getAllSareeCatData(): ArrayList<SareeCateDataModel.Data> {
        return allcategoryList
    }
}