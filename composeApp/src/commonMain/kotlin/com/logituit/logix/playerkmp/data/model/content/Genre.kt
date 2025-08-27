package com.logituit.logix.playerkmp.data.model.content

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Genre(

    @SerialName("name") var name: String? = null,
    @SerialName("displayName") var displayName: String? = null,
    @SerialName("image") var image: Image? = Image()

)