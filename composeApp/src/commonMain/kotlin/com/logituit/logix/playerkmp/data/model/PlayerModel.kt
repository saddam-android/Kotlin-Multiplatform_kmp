package com.logituit.logix.playerkmp.data.model


data class SkipButtonCta(val title: String, val startPositionInMs: Long, val endPositionInMs: Long)

data class PlaybackSpeed(val label: String, val speed: Float, var isSelected: Boolean)

data class AudioLanguage(val label: String, val track: MultiAudioTracks?, var isSelected: Boolean)

data class Subtitle(val label: String, val track: SubtitleTracks?, var isSelected: Boolean)

data class Video(val label: String, val track: VideoTracks?, var isSelected: Boolean)

data class MultiAudioTracks(
    val languageCode: String,
    val label: String?,
    var audioTrack: ArrayList<AudioTrack>?,
)

data class AudioTrack(
    val channelCount: Int,
    val codecs: String?,
    val label: String?,
    val language: String?,
    val sampleRate: Int,
    val sampleMimeType: String?,
    val selectionFlags: Int,
)

data class SubtitleTracks(
    val id: String?,
    val label: String?,
    val language: String?,
    val mimeType: String?,
)

data class VideoTracks(
    val id: String?,
    val heightFrom: Int,
    val heightTo: Int,
)

data class PlayerError(
    val type: PlayerErrorType,
    val code: Int,
    val message: String,
    val error: String? = null
)

enum class PlayerErrorType {
    NETWORK_ERROR,
    SERVER_ERROR,
    PLAYER_ERROR,
    GEO_BLOCK_ERROR,
    FREE_PREVIEW_ERROR
}