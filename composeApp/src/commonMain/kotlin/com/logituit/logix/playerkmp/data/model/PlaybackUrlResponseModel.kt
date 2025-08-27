package com.logituit.logix.playerkmp.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Response model for the detailPage Video URL API endpoint.
 */
@Serializable
data class PlaybackUrlResponseModel(
    @SerialName("code")
    val code: Int? = null,
    @SerialName("data")
    val data: List<Data?>? = null,
    @SerialName("request_id")
    val requestId: String? = null,
    @SerialName("status")
    val status: String? = null
)

/**
 * Response model for the detailPage Video URL data item.
 */
@Serializable
data class Data(
    @SerialName("adInfo")
    val adInfo: AdInfo? = null,
    @SerialName("contentUrl")
    val contentUrl: String? = null,
    @SerialName("drm_enabled")
    val drmEnabled: Boolean? = null,
    @SerialName("encryptionType")
    val encryptionType: String? = null,
    @SerialName("licenceUrl")
    val licenceUrl: String? = null,
    @SerialName("profile")
    val profile: String? = null,
    @SerialName("protocol")
    val protocol: String? = null,
    @SerialName("qualityGroup")
    val qualityGroup: QualityGroup? = null,
    @SerialName("type")
    val type: String? = null,
    @SerialName("subtitle")
    val subtitles: List<Subtitles?>? = null,
    @SerialName("contentType")
    val contentType : ContentType,
)

/**
 * Model for the detailPage asset Quality .
 */
@Serializable
data class QualityGroup(
    @SerialName("displayName")
    val displayName: String? = null,
    @SerialName("name")
    val name: String? = null
)

/**
 * Model for the detailPage  AdInfo .
 */
@Serializable
data class AdInfo(
    @SerialName("adUrl")
    val adUrl: String? = null,
    @SerialName("cuePoints")
    val cuePoints: String? = null,
    @SerialName("provider")
    val provider: String? = null
)

@Serializable
data class Subtitles(
    @SerialName("languageCode")
    val language: String? = null,
    @SerialName("url")
    val url: String? = null,
    @SerialName("mimetype")
    val mimetype: String? = null,
    @SerialName("displayName")
    val displayName: String? = null
)