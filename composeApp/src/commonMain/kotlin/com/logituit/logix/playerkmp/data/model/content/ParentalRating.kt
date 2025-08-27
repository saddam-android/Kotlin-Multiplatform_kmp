package com.logituit.logix.playerkmp.data.model.content

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ParentalRating(

    @SerialName("id") var id: Int? = null,
    @SerialName("name") var name: String? = null,
    @SerialName("shortName") var shortName: String? = null,
    @SerialName("tagline") var tagline: String? = null,
    @SerialName("description") var description: String? = null,
    @SerialName("warningTitle") var warningTitle: String? = null,
    @SerialName("isKid") var isKid: Boolean? = null,
    @SerialName("image") var image: Image? = Image()

)