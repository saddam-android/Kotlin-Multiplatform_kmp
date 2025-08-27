package com.logituit.logix.playerkmp.ui.viewmodel

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.ViewModel
import com.logituit.logix.playerkmp.manager.SettingsManager
import com.logituit.logix.playerkmp.util.Constants.SharePerformance.LOGIN_STATUS
import com.logituit.logix.playerkmp.util.Constants.UIConstants.ELEVEN
import com.logituit.logix.playerkmp.util.Constants.UIConstants.KEY
import com.logituit.logix.playerkmp.util.Constants.UIConstants.NINE
import com.logituit.logix.playerkmp.util.Constants.UIConstants.ZERO

class UserSessionViewModel(
    private val settingsManager: SettingsManager
) : ViewModel() {

    private val correctKey = KEY

    fun formatInputField(newValue: TextFieldValue): TextFieldValue {
        val rawDigits = newValue.text.filter { it.isDigit() }.take(NINE)
        val formatted = rawDigits.chunked(3).joinToString(" ")

        val digitsBeforeCursor = newValue.text
            .substring(ZERO, newValue.selection.start)
            .count { it.isDigit() }

        var newCursor = ZERO
        var digitsSeen = ZERO
        while (digitsSeen < digitsBeforeCursor && newCursor < formatted.length) {
            if (formatted[newCursor].isDigit()) digitsSeen++
            newCursor++
        }

        return TextFieldValue(
            text = formatted,
            selection = TextRange(newCursor)
        )
    }

    fun isKeyValid(input: String): Boolean = input == correctKey

    fun isButtonEnabled(input: String): Boolean = input.length == ELEVEN

    fun saveLogin(loginStatus: Boolean) {
        settingsManager.saveBoolean(LOGIN_STATUS, loginStatus)
    }

    fun isLoggedIn(): Boolean {
        return settingsManager.getBoolean(LOGIN_STATUS)
    }

}
