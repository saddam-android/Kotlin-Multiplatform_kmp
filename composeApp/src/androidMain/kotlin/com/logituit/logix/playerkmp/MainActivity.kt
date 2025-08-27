package com.logituit.logix.playerkmp

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.app.PictureInPictureParams
import android.app.RemoteAction
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.OptIn
import androidx.annotation.RequiresApi
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.media3.common.util.UnstableApi
import co.touchlab.kermit.Logger
import com.logituit.logix.playerkmp.LogixPlayerApp.isPipSupported
import com.logituit.logix.playerkmp.ads.AdViewCache
import com.logituit.logix.playerkmp.player.PlayerManager
import com.logituit.logix.playerkmp.player.PlayerViewModel
import com.logituit.logix.playerkmp.player.VideoPlayer
import com.logituit.logix.playerkmp.ui.player.OrientationNotifier
import com.logituit.logix.playerkmp.ui.player.PlayerCallbackHolder
import com.logituit.logix.playerkmp.ui.player.PlayerListeners
import com.logituit.logix.playerkmp.ui.screens.MinimizeLayoutValue
import com.logituit.logix.playerkmp.ui.viewmodel.ConfigurationViewModel
import com.logituit.logix.playerkmp.ui.viewmodel.DeviceConfigurationUiState
import com.logituit.logix.playerkmp.ui.viewmodel.MenuUiState
import com.logituit.logix.playerkmp.ui.viewmodel.MenuViewModel
import com.logituit.logix.playerkmp.ui.viewmodel.MobileHomeViewModel
import com.logituit.logix.playerkmp.ui.viewmodel.PlayerDetailsViewModel
import com.logituit.logix.playerkmp.util.Constants
import com.logituit.logix.playerkmp.util.enterFullScreen
import com.logituit.logix.playerkmp.util.exitFullScreen
import com.logituit.logix.playerkmp.util.versionContext
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject

@UnstableApi
class MainActivity : ComponentActivity(), PlayerListeners {

    private val configViewModel: ConfigurationViewModel by inject()
    private val menuViewModel: MenuViewModel by inject()
    private val playerManager: PlayerManager by inject()
    private val playerViewModel: PlayerViewModel by inject()
    private val playerDetailsViewModel: PlayerDetailsViewModel by inject()
    private val mobileHomeViewModel: MobileHomeViewModel by inject()
    private val videoPlayer: VideoPlayer by inject()
    private var isPrefetchAdPaused = false

    companion object {
        const val ACTION_PLAY = "ACTION_PLAY"
        const val ACTION_PAUSE = "ACTION_PAUSE"
        const val ACTION_FORWARD = "ACTION_FORWARD"
        const val ACTION_REWIND = "ACTION_REWIND"
        const val SEEK_TO_SECONDS = 10 * 1000L
    }

    @SuppressLint("SourceLockedOrientationActivity")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        versionContext = applicationContext
        LogixPlayerApp.initialize()
        LogixPlayerApp.initializeWithContext(this)
        playerViewModel.registerWithPlayer()
        PlayerCallbackHolder.callback = this
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
       requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT

        val splashScreen = installSplashScreen().apply {
            lifecycleScope.launch {
                configViewModel.loadDeviceConfiguration()
            }
        }
        var keepSplashVisible = true

        splashScreen.setKeepOnScreenCondition {
            keepSplashVisible
        }

        lifecycleScope.launch {
            configViewModel.deviceConfiguration.collectLatest { configUiState ->
                when (configUiState) {
                    is DeviceConfigurationUiState.Loading -> Unit

                    is DeviceConfigurationUiState.Error -> {
                        keepSplashVisible = false
                        setContent {
                            ErrorScreen("Failed to load device configuration")
                        }
                    }

                    is DeviceConfigurationUiState.Success -> {
                        val menuGroup = configUiState.data.firstOrNull()?.configs?.androidMobile
                        coroutineScope {
                            menuGroup?.let {
                                menuViewModel.loadMenuItemData(it)
                            }
                        }
                    }
                }
            }
        }

        lifecycleScope.launch {
            menuViewModel.menuItems.collectLatest { menuUiState ->
                when (menuUiState) {
                    is MenuUiState.Loading -> Unit

                    is MenuUiState.Error -> {
                        keepSplashVisible = false
                        setContent {
                            ErrorScreen("Failed to load menu UI")
                        }
                    }

                    is MenuUiState.Success -> {
                        keepSplashVisible = false
                        setContent {
                            App()
                        }
                    }
                }
            }
        }

        lifecycleScope.launch {
            playerViewModel.isAdPlaying.collectLatest {
                updatePipParams(isPlaying = true)
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    @OptIn(UnstableApi::class)
    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (!applicationContext.isPipSupported()) {
            playerManager.pause()
            return
        }

        if (shouldEnterPipMode()) {
            enterPictureInPictureMode(createPipParams(this, playerManager.isPlaying()))
        }
    }

    private fun shouldEnterPipMode(): Boolean {
        return playerManager.isPlaying()
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean, newConfig: Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)

        playerManager.setPipMode(isInPictureInPictureMode)
        //playerManager.hidePlayerControls(!isInPictureInPictureMode)

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                playerDetailsViewModel.minimizeState.collect { state ->
                    if (state == MinimizeLayoutValue.Minimized) {
                        playerDetailsViewModel.setHomeToolBarVisibility(!isInPictureInPictureMode)
                        playerDetailsViewModel.setPipVisibility(!isInPictureInPictureMode)
                        mobileHomeViewModel.bottomMenuVisible.value = !isInPictureInPictureMode
                    }
                }
            }
        }

        if (!isInPictureInPictureMode) {
            playerManager.switchToPortrait()
            unregisterPipReceiver()
        } else {
            registerPipReceiver()
            updatePipParams(playerManager.isPlaying())
        }
    }

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    private fun registerPipReceiver() {
        val intentFilter = IntentFilter().apply {
            addAction(ACTION_REWIND)
            addAction(ACTION_PLAY)
            addAction(ACTION_PAUSE)
            addAction(ACTION_FORWARD)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(pipReceiver, intentFilter, RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(pipReceiver, intentFilter)
        }
    }

    private fun unregisterPipReceiver() {
        try {
            unregisterReceiver(pipReceiver)
        } catch (e: Exception) {
            Logger.e("Receiver unregister error: $e")
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun createPipParams(context: Context, isPlaying: Boolean): PictureInPictureParams {
        val actions = ArrayList<RemoteAction>()

        // Rewind
        val rewindIntent = PendingIntent.getBroadcast(
            context, 1, Intent(ACTION_REWIND),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val rewindAction = RemoteAction(
            Icon.createWithResource(context, R.drawable.ic_rewind),
            "Rewind", "Rewind 10 seconds", rewindIntent
        )
        if (playerManager.isAdPlaying().not()) actions.add(rewindAction)

        // Play or Pause
        val playPauseIntent = PendingIntent.getBroadcast(
            context, 2,
            Intent(if (isPlaying) ACTION_PAUSE else ACTION_PLAY),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val playPauseAction = RemoteAction(
            Icon.createWithResource(context, if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play),
            if (isPlaying) "Pause" else "Play",
            "Toggle playback", playPauseIntent
        )
        actions.add(playPauseAction)

        // Forward
        val forwardIntent = PendingIntent.getBroadcast(
            context, 3, Intent(ACTION_FORWARD),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val forwardAction = RemoteAction(
            Icon.createWithResource(context, R.drawable.ic_forward),
            "Forward", "Forward 10 seconds", forwardIntent
        )
        if (playerManager.isAdPlaying().not()) actions.add(forwardAction)

        return PictureInPictureParams.Builder()
            .setActions(actions)
            .setAspectRatio(Rational(16, 9))
            .build()
    }


    private val pipReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                ACTION_REWIND -> {
                    val newPosition = (playerManager.getCurrentPosition() - SEEK_TO_SECONDS).coerceAtLeast(0L)
                    playerManager.seekToPosition(newPosition)
                }
                ACTION_PLAY -> {
                    playerManager.play()
                    updatePipParams(true)
                }
                ACTION_PAUSE -> {
                    playerManager.pause()
                    updatePipParams(false)
                }
                ACTION_FORWARD -> {
                    val duration = playerManager.getDuration()
                    val newPosition = (playerManager.getCurrentPosition() + SEEK_TO_SECONDS).coerceAtMost(duration)
                    playerManager.seekToPosition(newPosition)
                }
            }
        }
    }

    fun updatePipParams(isPlaying: Boolean) {
        if (applicationContext.isPipSupported()) {
            setPictureInPictureParams(createPipParams(this, isPlaying = isPlaying))
        }
    }

    override fun onPause() {
        if(playerManager.isPlaying() && !isInPictureInPictureMode){
            videoPlayer.pauseOnBackground()
        }
       else if(playerManager.isPreFetchAdPlaying()){
            videoPlayer.pausePrefetchAd()
            isPrefetchAdPaused = true
        }
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        if(getPlatform().name == PlatformUtils.ANDROID && Constants.IS_PREROLL_PREFETCH_ENABLED) {
            if (isPrefetchAdPaused) {
                videoPlayer.playPreFetchAd()
                isPrefetchAdPaused = false
            } else {
                playerViewModel.prefetchAd(this, Constants.PREORLL_PREFETCH_AD_TAG)
                videoPlayer.resumeOnForeground()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        LogixLogger.d("LogixLog","ON_DESTROY_CALLED STOP KOIN")
        if(Constants.IS_PREROLL_PREFETCH_ENABLED){
            playerViewModel.destroyPrefetchAd()
        }
        AdViewCache.clearCache()
        stopKoinOnExit()
    }

    override fun onOrientationChange(isLandscape: Boolean) {
        Logger.e("orientation_change onFullScreenModeChange $isLandscape")
        if (isLandscape) {
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            playerManager.switchToLandscape()
            enterFullScreen()
        } else {
            lifecycleScope.launch {
                repeatOnLifecycle(Lifecycle.State.STARTED) {
                    playerDetailsViewModel.minimizeState.collect { state ->
                        if (state == MinimizeLayoutValue.Minimized) {
                            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
                        } else {
                            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
                            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_USER
                        }
                    }
                }
            }
            playerManager.switchToPortrait()
            exitFullScreen()
        }
    }


    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        OrientationNotifier.notifyOrientationChanged(true)
        if (newConfig.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            playerManager.switchToLandscape()
            enterFullScreen()
        } else if (newConfig.orientation == Configuration.ORIENTATION_PORTRAIT) {
            playerManager.switchToPortrait()
            exitFullScreen()
        }
    }
    override fun onBackPressed() {
        val orientation = resources.configuration.orientation
        if (orientation == Configuration.ORIENTATION_LANDSCAPE) {
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        } else {
            super.onBackPressed()
        }
    }

    override fun onStop() {
        super.onStop()
        if (isInPictureInPictureMode) {
           playerManager.pause()
        }
    }

}
