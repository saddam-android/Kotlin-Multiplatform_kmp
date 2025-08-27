package com.logituit.logix.playerkmp.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PlaybackVideoSettingsResponseDomainModel(
    @SerialName("vod_settings")
    val vodSettings: VideoSettings?,
    @SerialName("live_settings")
    val liveSettings: VideoSettings?,
)

@Serializable
data class VideoSettings(
    @SerialName("video_playback_settings")
    val videoPlaybackSettings: List<VideoPlaybackSettings>? = null,
    @SerialName("video_quality")
    val videoQuality: List<VideoQuality>? = null,
    @SerialName("video_playback_speed")
    val videoPlaybackSpeed: List<VideoPlaybackSpeed>? = null
)

@Serializable
data class VideoPlaybackSettings(
    @SerialName("id")
    val id: String,
    @SerialName("title")
    val title: String
)

@Serializable
data class VideoQuality(
    @SerialName("id")
    val id: String,
    @SerialName("quality")
    val quality: String,
    @SerialName("height_from")
    val heightFrom: Int,
    @SerialName("height_to")
    val heightTo: Int
)

@Serializable
data class VideoPlaybackSpeed(
    @SerialName("title")
    val title: String,
    @SerialName("speed")
    val speed: Float? = 1.0f
)