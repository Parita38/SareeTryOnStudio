package com.example.facewixlatest.ApiUtils

object APIConstant {
    const val errorSomethingWrong = "Opps!!Something went wrong, Please try again!"
    const val fileNotSupported = "Selected File not supported,Please try with another image!"
    const val serverTimeOut = "Server time out"
    const val BASE_URL = "BASE_URL"
    const val BASE_IMAGE_URL = "BASE_IMAGE_URL"
    const val BASE_IMAGE_URL_TRYON = "BASE_IMAGE_URL_TRYON"

    object API_ENDPOINTS {
        val GET_SAREE_CATEGORY_LIST: String = "app_garmentlist/"
        val SAREE_FACE_SWAP_API: String = "app_garments_tryonnew"
        val CUSTOM_SAREE_SWAP_API: String = "app_custome_tryonnew"
        val GET_DRESSES_FOR: String = "app_dressfors"
        val GET_DRESSES_TYPE: String = "app_fortype/"
        val GET_DRESSES_ITEMS: String = "app_dresslist/"
        val UPLOAD_USER_IMAGE: String = "appuser_image"
    }

    object Parameter {
        val WIX_USER: String = "wixuser"
        val GARMENT_ID: String = "garment_id"
        val AUTHORIZATION: String = "Authorization"
        val USER_ID: String = "user_id"
        val HUMAN_ID: String = "human_id"
        val THEMES_FOR: String = "themesfor"
        val DRESS_TYPE: String = "dress_type"
    }

    object KeyParameter {
        val USER_HEADER_AUTHORIZATION_KEY: String = "USER_HEADER_AUTHORIZATION_KEY"
    }
}

