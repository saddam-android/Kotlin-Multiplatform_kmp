package com.logituit.logix.playerkmp.ui.player

interface PlayerListeners {
    fun onOrientationChange(isLandscape: Boolean)
}

object PlayerCallbackHolder {
    var callback: PlayerListeners? = null
}