package com.logituit.logix.playerkmp.util

import androidx.compose.ui.text.style.TextAlign
import com.logituit.logix.playerkmp.util.commonUI.PlatformInformation

object CommonFunctions {
    /**
     * Get TextAlign Based on  AlignmentType passed by client
     */
    fun getTextAlignment(alignmentType: PlatformInformation.AlignmentType?): TextAlign =
        when (alignmentType) {
            PlatformInformation.AlignmentType.START -> TextAlign.Start
            PlatformInformation.AlignmentType.END -> TextAlign.End
            else -> TextAlign.Center
        }


}