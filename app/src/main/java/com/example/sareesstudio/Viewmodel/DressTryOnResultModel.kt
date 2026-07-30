package com.example.sareesstudio.Viewmodel

import com.fasterxml.jackson.annotation.JsonSetter
import com.fasterxml.jackson.annotation.Nulls
import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class DressTryOnResultModel (
    @SerializedName("status")@JsonSetter(nulls = Nulls.AS_EMPTY) var status: String = "",
    @SerializedName("message")@JsonSetter(nulls = Nulls.AS_EMPTY) var message: String = "",
    @SerializedName("tryon_image")@JsonSetter(nulls = Nulls.AS_EMPTY) var tryon_image: String = ""
):Serializable