package com.logituit.logix.playerkmp.data.model.content

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Preview(

    @SerialName("type") var type: String? = null,
    @SerialName("mimetype") var mimetype: String? = null,
    @SerialName("carouselType") var carouselType: String? = null,
    @SerialName("image") var image: Image? = Image(),
    @SerialName("videoURL") var videoURL: VideoURL? = VideoURL()

)