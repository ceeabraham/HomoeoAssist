package com.homeoassist.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.homeoassist.security.PinStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class PinState {
    LOADING,
    NOT_SET,
    LOCKED,
    UNLOCKED
}

@HiltViewModel
class SecurityViewModel @Inject constructor(private val pinStore: PinStore) : ViewModel() {
    private val _state = MutableStateFlow(PinState.LOADING)
    val state = _state.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    init {
        viewModelScope.launch {
            _state.value = if (pinStore.hasPin()) PinState.LOCKED else PinState.NOT_SET
        }
    }

    fun setPin(pin: String) {
        viewModelScope.launch {
            try {
                pinStore.savePin(pin)
                _state.value = PinState.UNLOCKED
                _error.value = null
            } catch (exception: Exception) {
                _error.value = exception.message
            }
        }
    }

    fun unlock(pin: String) {
        viewModelScope.launch {
            if (pinStore.verifyPin(pin)) {
                _state.value = PinState.UNLOCKED
                _error.value = null
            } else {
                _error.value = "Incorrect PIN"
            }
        }
    }

    fun unlockWithBiometric() {
        _state.value = PinState.UNLOCKED
        _error.value = null
    }

    fun clearError() {
        _error.value = null
    }
}
