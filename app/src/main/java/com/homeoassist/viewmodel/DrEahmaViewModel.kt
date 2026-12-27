package com.homeoassist.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.homeoassist.BuildConfig
import com.homeoassist.ai.DrEahmaAssistant
import com.homeoassist.ai.DrEahmaErrorDiagnostic
import com.homeoassist.ai.DrEahmaRequestException
import com.homeoassist.security.LicenseManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChatMessage(
    val id: Long,
    val isUser: Boolean,
    val text: String,
    val diagnostics: String? = null
)

@HiltViewModel
class DrEahmaViewModel @Inject constructor(
    private val assistant: DrEahmaAssistant,
    private val licenseManager: LicenseManager
) : ViewModel() {
    private val nextId = java.util.concurrent.atomic.AtomicLong(1)
    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages = _messages.asStateFlow()

    fun sendMessage(text: String) {
        val query = text.trim()
        if (query.isEmpty()) return
        _messages.value = _messages.value + ChatMessage(nextId.getAndIncrement(), true, query)
        viewModelScope.launch {
            try {
                if (!licenseManager.canUseDrEahmaChat()) {
                    _messages.value = _messages.value + ChatMessage(
                        nextId.getAndIncrement(),
                        false,
                        "Dr. Eahma chat requires a paid license."
                    )
                    return@launch
                }
                val answer = assistant.answer(query)
                _messages.value = _messages.value + ChatMessage(nextId.getAndIncrement(), false, answer)
            } catch (error: CancellationException) {
                throw error
            } catch (error: DrEahmaRequestException) {
                showError(error.userMessage, error, query)
            } catch (error: Exception) {
                showError("I could not complete that request on this device. Please try again.", error, query)
            }
        }
    }

    private fun showError(message: String, error: Exception, query: String) {
        Log.e(TAG, "Dr. Eahma request failed", error)
        val diagnostics = if (BuildConfig.DEBUG) DrEahmaErrorDiagnostic.from(error, query) else null
        _messages.value = _messages.value + ChatMessage(
            nextId.getAndIncrement(),
            false,
            message,
            diagnostics
        )
    }

    private companion object {
        const val TAG = "DrEahmaViewModel"
    }
}
