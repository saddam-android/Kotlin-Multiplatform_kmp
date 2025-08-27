package com.logituit.logix.playerkmp.ui.player

interface OrientationChangeListener {
    fun onOrientationChanged(isLandscape: Boolean)
}

object OrientationNotifier {
    var listener: OrientationChangeListener? = null

    fun notifyOrientationChanged(isLandscape: Boolean) {
        listener?.onOrientationChanged(isLandscape)
    }
}