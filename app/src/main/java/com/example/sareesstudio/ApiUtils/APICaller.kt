package com.example.facewixlatest.ApiUtils

import android.util.Log
import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.ObjectMapper
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import okhttp3.ResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

object APICaller {
    val retrofitInstance: APIInterface
        get() {
            val httpLoggingInterceptor = HttpLoggingInterceptor()
                .setLevel(HttpLoggingInterceptor.Level.BODY)
            val okHttpClient: OkHttpClient = OkHttpClient.Builder()
                .addInterceptor(httpLoggingInterceptor)
                .connectTimeout(90, TimeUnit.SECONDS)
                .readTimeout(90, TimeUnit.SECONDS)
                .writeTimeout(90, TimeUnit.SECONDS)
                .build()
            val retrofit = Retrofit.Builder().baseUrl(baseURL())
                .addConverterFactory(GsonConverterFactory.create()).client(okHttpClient).build()
            return retrofit.create(APIInterface::class.java)
        }

    fun <T> getRequest(
        url: String?,
        params: HashMap<String, String>,
        modelclass: Class<T>?,
        apiCallBack: APICallBack
    ): Class<T>? {
        retrofitInstance
        retrofitInstance.requestWithGet(url, HashMap<String?, String?>(), params)!!
            .enqueue(object : Callback<ResponseBody?> {
                override fun onResponse(
                    call: Call<ResponseBody?>,
                    response: Response<ResponseBody?>
                ) {
                    if (response.body() == null) {
                        apiCallBack.onFailure()
                        return
                    }
                    val objectMapper = ObjectMapper()
                    objectMapper.configure(JsonParser.Feature.AUTO_CLOSE_SOURCE, true)
                    objectMapper.configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true)
                    objectMapper.configure(DeserializationFeature.ACCEPT_EMPTY_ARRAY_AS_NULL_OBJECT, true)
                    objectMapper.configure(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY, true)


                    try {
                        val responseData : ResponseBody? = response.body()
                        val model: T =
                            objectMapper.readValue(responseData?.string(),modelclass)
                        Log.d("response===",""+responseData?.string())
                        apiCallBack.onSuccess(model)
                    } catch (e: IOException) {
                        apiCallBack.onFailure()
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<ResponseBody?>, t: Throwable) {
                    apiCallBack.onFailure()
                }
            })
        return null
    }

    fun <T> getRequestWithJSONARRAY(
        url: String?,
        params: HashMap<String, String>,
        modelclass: Class<T>?,
        apiCallBack: APICallBack
    ): Class<T>? {
        retrofitInstance.requestWithGet(url, HashMap<String?, String?>(), params)!!
            .enqueue(object : Callback<ResponseBody?> {
                override fun onResponse(
                    call: Call<ResponseBody?>,
                    response: Response<ResponseBody?>
                ) {
                    if (response.body() == null) {
                        apiCallBack.onFailure()
                        return
                    }
                    val objectMapper = ObjectMapper()
                    objectMapper.configure(JsonParser.Feature.AUTO_CLOSE_SOURCE, true)
                    objectMapper.configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true)
                    objectMapper.configure(DeserializationFeature.ACCEPT_EMPTY_ARRAY_AS_NULL_OBJECT, true)
                    objectMapper.configure(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY, true)

                    try {
                        val responseData : ResponseBody? = response.body()
                        val model: T? = objectMapper.readValue(responseData?.string(),
                        objectMapper.getTypeFactory().constructCollectionType(List::class.java, modelclass))

                        Log.d("response===",""+responseData?.string())
                        apiCallBack.onSuccess(model)
                    } catch (e: IOException) {
                        apiCallBack.onFailure()
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<ResponseBody?>, t: Throwable) {
                    apiCallBack.onFailure()
                }
            })
        return null
    }

    fun <T> postRequest(
        url: String?,
        params: HashMap<String?, RequestBody?>,
        headers: HashMap<String?, String?>,
        modelclass: Class<T>?,
        apiCallBack: APICallBackWithError
    ): Class<T>? {
        retrofitInstance.requestWithPost(url, headers, params)!!
            .enqueue(object : Callback<ResponseBody?> {
                override fun onResponse(
                    call: Call<ResponseBody?>,
                    response: Response<ResponseBody?>
                ) {
                    if (!response.isSuccessful) {
                        Log.e("API_ERROR", "Code: ${response.code()}, Error: ${response.errorBody()?.string()}")
                        apiCallBack.onFailure(APIConstant.serverTimeOut)
                        return
                    }

                    if (response.body() == null) {
                        Log.e("API_ERROR", "Response body is null. Code: ${response.code()}")
                        apiCallBack.onFailure(APIConstant.serverTimeOut)
                        return
                    }
                    val objectMapper = ObjectMapper()
                    objectMapper.configure(JsonParser.Feature.AUTO_CLOSE_SOURCE, true)
                    objectMapper.configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true)
                    objectMapper.configure(DeserializationFeature.ACCEPT_EMPTY_ARRAY_AS_NULL_OBJECT, true)
                    objectMapper.configure(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY, true)

                    try {
                        val responseData : ResponseBody? = response.body()
                        val model: T =
                            objectMapper.readValue(responseData?.string(),modelclass)
                        Log.d("response===",""+responseData?.string())
                        apiCallBack.onSuccess(model)
                    } catch (e: IOException) {
                        apiCallBack.onFailure("")
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<ResponseBody?>, t: Throwable) {
                    apiCallBack.onFailure(APIConstant.serverTimeOut)
                }
            })
        return null
    }

    fun <T> postMultipartRequest(
        url: String?, headers: HashMap<String, String>?,
        params: HashMap<String, RequestBody>?, image: MultipartBody.Part?,
        modelclass: Class<T>?, apiCallBack: APICallBack
    ): Class<T>? {
        retrofitInstance.requestWithPostImage(url, headers, params, image)
            ?.enqueue(object : Callback<ResponseBody?> {

                override fun onResponse(
                    call: Call<ResponseBody?>,
                    response: Response<ResponseBody?>
                ) {
                    if (!response.isSuccessful) {
                        Log.e("API_ERROR", "Code: ${response.code()}, Error: ${response.errorBody()?.string()}")
                        apiCallBack.onFailure()
                        return
                    }

                    if (response.body() == null) {
                        Log.e("API_ERROR", "Response body is null. Code: ${response.code()}")
                        apiCallBack.onFailure()
                        return
                    }

                    val objectMapper = ObjectMapper().apply {
                        configure(JsonParser.Feature.AUTO_CLOSE_SOURCE, true)
                        configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true)
                        configure(DeserializationFeature.ACCEPT_EMPTY_ARRAY_AS_NULL_OBJECT, true)
                        configure(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY, true)
                    }

                    try {
                        val responseString = response.body()?.string() ?: ""
                        Log.d("API_SUCCESS", "Response: $responseString")

                        val model: T = objectMapper.readValue(responseString, modelclass)
                        apiCallBack.onSuccess(model)
                    } catch (e: IOException) {
                        Log.e("JSON_PARSE_ERROR", "Failed to parse response: ${e.message}")
                        apiCallBack.onFailure()
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<ResponseBody?>, t: Throwable) {
                    Log.e("NETWORK_ERROR", "Request failed: ${t.message}", t)
                    apiCallBack.onFailure()
                }
            })
        return null
    }


    fun <T> postMultipleMultipartRequest(
        url: String?, headers: HashMap<String, String>?,
        params: HashMap<String, RequestBody>?, images: MutableList<MultipartBody.Part>,
        modelclass: Class<T>?, apiCallBack: APICallBack
    ): Class<T>? {
        retrofitInstance.requestWithPostMultipleImages(url, headers, params, images)!!
            .enqueue(object : Callback<ResponseBody?> {

                override fun onResponse(
                    call: Call<ResponseBody?>,
                    response: Response<ResponseBody?>
                ) {
                    if (response.body() == null) {
                        apiCallBack.onFailure()
                        return
                    }

                    val objectMapper = ObjectMapper()
                    objectMapper.configure(JsonParser.Feature.AUTO_CLOSE_SOURCE, true)
                    objectMapper.configure(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT, true)
                    objectMapper.configure(DeserializationFeature.ACCEPT_EMPTY_ARRAY_AS_NULL_OBJECT, true)
                    objectMapper.configure(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY, true)

                    try {
                        val responseData : ResponseBody? = response.body()
                        val model: T =
                            objectMapper.readValue(responseData?.string(),modelclass)
                        Log.d("response===",""+responseData?.string())
                        apiCallBack.onSuccess(model)
                    } catch (e: IOException) {
                        apiCallBack.onFailure()
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<ResponseBody?>, t: Throwable) {
                    apiCallBack.onFailure()
                }
            })
        return null
    }


    fun baseURL(): String {
        return APIConstant.BASE_URL
    }

    interface APICallBack {
        fun <T> onSuccess(modelclass: T): Class<T>?
        fun onFailure()
    }

    interface APICallBackWithError {
        fun <T> onSuccess(modelclass: T): Class<T>?
        fun onFailure(errorMsg:String)
    }

}
