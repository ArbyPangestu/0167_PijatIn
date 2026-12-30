package com.example.pijatin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pijatin.repositori.SesiLogin
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

// Memantau sesi login: bernilai false setelah Keluar atau refresh token tidak berlaku
class SesiViewModel(sesiLogin: SesiLogin) : ViewModel() {

    val adaSesi: StateFlow<Boolean> = sesiLogin.adaSesi.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = true
    )
}
