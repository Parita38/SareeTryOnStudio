package com.example.sareesstudio.Viewmodel

import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.annotation.JsonSetter
import com.fasterxml.jackson.annotation.Nulls
import java.io.Serializable

data class UploadImageModel(

    @JsonProperty("status") @JsonSetter(nulls = Nulls.AS_EMPTY) var status: Boolean = false,
    @JsonProperty("message") @JsonSetter(nulls = Nulls.AS_EMPTY) var message: String= "",
    @JsonProperty("id") @JsonSetter(nulls = Nulls.AS_EMPTY) var id: String = "",
    @JsonProperty("user_id") @JsonSetter(nulls = Nulls.AS_EMPTY) var userId: String= "",
    @JsonProperty("image_path") @JsonSetter(nulls = Nulls.AS_EMPTY) var imagePath: String= ""

):Serializable