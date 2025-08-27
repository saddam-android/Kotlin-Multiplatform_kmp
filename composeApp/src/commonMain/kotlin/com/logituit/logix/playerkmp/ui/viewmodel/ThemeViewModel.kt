package com.logituit.logix.playerkmp.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.logituit.logix.playerkmp.data.model.DynamicTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ThemeViewModel : ViewModel() {

    private val _darkTheme = MutableStateFlow(false)
    val isDarkTheme = _darkTheme.asStateFlow()
    fun changeTheme() {
        _darkTheme.value = !_darkTheme.value
    }

    private val _dynamicTheme = MutableStateFlow(DynamicTheme())
    val dynamicTheme: StateFlow<DynamicTheme> = _dynamicTheme
    fun updateTheme(theme: DynamicTheme) {
        _dynamicTheme.value = theme
    }
}