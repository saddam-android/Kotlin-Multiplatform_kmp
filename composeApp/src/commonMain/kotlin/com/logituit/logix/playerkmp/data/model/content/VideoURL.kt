package com.logituit.logix.playerkmp.data.model.content

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VideoURL(

    @SerialName("type") var type: String? = null,
    @SerialName("profile") var profile: String? = null,
    @SerialName("drm_enabled") var drmEnabled: Boolean? = null,
    @SerialName("licenceUrl") var licenceUrl: String? = null,
    @SerialName("contentUrl") var contentUrl: String? = null,
    @SerialName("protocol") var protocol: String? = null,
    @SerialName("encryptionType") var encryptionType: String? = null,
    @SerialName("qualityBitrate") var qualityBitrate: String? = null

)