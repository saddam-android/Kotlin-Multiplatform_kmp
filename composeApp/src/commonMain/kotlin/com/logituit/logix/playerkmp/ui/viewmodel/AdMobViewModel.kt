package com.logituit.logix.playerkmp.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.logituit.logix.playerkmp.ads.AdMobManager
import com.logituit.logix.playerkmp.ads.createAdMobManager
import org.koin.core.component.KoinComponent

class AdMobViewModel : ViewModel(), KoinComponent {
    val adMobManager: AdMobManager = createAdMobManager()
}
