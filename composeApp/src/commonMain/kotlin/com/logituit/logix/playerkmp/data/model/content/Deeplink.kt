package com.logituit.logix.playerkmp.data.model.content

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Deeplink(

    @SerialName("name") var name: String? = null,
    @SerialName("link") var link: String? = null

)