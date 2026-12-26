package com.homeoassist.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.homeoassist.ai.DrEahmaAssistant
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
    val text: String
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
            if (!licenseManager.canUseDrEahmaChat()) {
                _messages.value = _messages.value + ChatMessage(
                    nextId.getAndIncrement(),
                    false,
                    "Dr. Eahma chat requires a paid license."
                )
                return@launch
            }
            val answer = try {
                assistant.answer(query)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                "I could not complete that request on this device. Please try again."
            }
            _messages.value = _messages.value + ChatMessage(nextId.getAndIncrement(), false, answer)
        }
    }
}
