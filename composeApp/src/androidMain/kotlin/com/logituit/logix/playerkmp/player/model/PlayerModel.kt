package com.logituit.logix.playerkmp.player.model

import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import com.logituit.logixsdk.logixplayer.error.LogixPlayerError
import com.logituit.logixsdk.logixplayer.model.AudioTrack
import com.logituit.logixsdk.logixplayer.model.MultiAudioTrack
import com.logituit.logixsdk.logixplayer.model.SubtitleTrack
import com.logituit.logixsdk.logixplayer.model.VideoTrack

data class SkipButtonCta(val title: String, val startPositionInMs: Long, val endPositionInMs: Long)

data class Subtitle @OptIn(UnstableApi::class) constructor
    (val label: String, val track: SubtitleTrack?, var isSelected: Boolean)

//data class AudioLanguage(val label: String, val track: MultiAudioTrack?, var isSelected: Boolean)

data class VideoQuality @OptIn(UnstableApi::class) constructor
    (val label: String, val track: VideoTrack?, var isSelected: Boolean)

data class PlaybackSpeed(val label: String, val speed: Float, var isSelected: Boolean)

data class PlayerError(
    val type: PlayerErrorType,
    val code: Int,
    val message: String,
    val error: LogixPlayerError?
)

enum class PlayerErrorType {
    NETWORK_ERROR,
    SERVER_ERROR,
    PLAYER_ERROR,
    GEO_BLOCK_ERROR,
    FREE_PREVIEW_ERROR
}