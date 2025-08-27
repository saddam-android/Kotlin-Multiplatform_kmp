package com.logituit.logix.playerkmp.player

/**
 * Represents the different states of the video player
 * This is used to update the UI based on the current state of playback
 */
sealed class PlaybackState {
    data object Idle : PlaybackState()
    data object Loading : PlaybackState()
    data object Playing : PlaybackState()
    data object Paused : PlaybackState()
    data object Stopped : PlaybackState()
    data class Error(val message: String) : PlaybackState()
}

/**
 * Data class to encapsulate all playback state information
 * This follows the single responsibility principle by keeping all state in one place
 */
data class PlayerState(
    val playbackState: PlaybackState = PlaybackState.Idle,
    val isLoading: Boolean = false,
    val isFreePreview: Boolean = false,
    val isLive: Boolean = false,
    val isPipMode: Boolean = false,
    val isAdPlaying: Boolean = false,
    val showContentRating: Boolean = false,
    val showLanguageRail: Boolean = false,
    val showUpNext: Boolean = false,
    val currentPosition: Float = 0F,
    val currentProgress: Float = 0F,
    val duration: Long = 0,
    val volume: Float = 1.0f,
    val mediaUrl: String? = null
)