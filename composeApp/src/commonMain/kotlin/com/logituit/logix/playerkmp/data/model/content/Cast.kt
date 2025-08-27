package com.logituit.logix.playerkmp.data.model.content

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Cast(

    @SerialName("name") var name: String? = null,
    @SerialName("displayName") var displayName: String? = null,
    @SerialName("gender") var gender: String? = null,
    @SerialName("ordering") var ordering: Int? = null,
    @SerialName("popularity") var popularity: Int? = null,
    @SerialName("image") var image: Image? = Image()

)