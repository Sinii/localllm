package com.example.localllm

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.localllm.llm.FakeLocalLlm
import com.example.localllm.llm.LlamaLocalLlm
import com.example.localllm.llm.LocalLlm
import com.example.localllm.model.Message
import com.example.localllm.model.Role
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChatState(
	val messages: List<Message> = emptyList(),
	val isGenerating: Boolean = false,
	val engineName: String = "",
	val systemPrompt: String? = null,
	val isModelLoaded: Boolean = false
)

class ChatViewModel : ViewModel() {

    private val engine: LocalLlm = LlamaLocalLlm()

	private val _state = MutableStateFlow(
		ChatState(
			messages = listOf(
				Message(1, Role.SYSTEM, "You're a helpful on-device assistant."),
			)
		)
	)
	val state: StateFlow<ChatState> = _state

	private var generationJob: Job? = null
	@Volatile private var shouldStopFlag: Boolean = false

	init {
		_state.update { it.copy(engineName = engine.displayName) }
	}

	fun loadModel(path: String) {
		viewModelScope.launch {
			try {
				engine.loadModel(path)
				_state.update { it.copy(isModelLoaded = true) }
			} catch (t: Throwable) {
				_state.update { s ->
					s.copy(messages = s.messages + Message(
						(s.messages.maxOfOrNull { it.id } ?: 0L) + 1,
						Role.SYSTEM,
						"Model load failed: ${t.message}"
					))
				}
			}
		}
	}

	fun onSend(text: String) {
		if (text.isBlank()) return
		if (_state.value.isGenerating) return
		if (!_state.value.isModelLoaded) {
			// Inform user to load a model first
			val nextId = (_state.value.messages.maxOfOrNull { it.id } ?: 0L) + 1
			_state.update { it.copy(messages = it.messages + Message(nextId, Role.SYSTEM, "Please load a GGUF model (upload icon).")) }
			return
		}

		val nextId = (_state.value.messages.maxOfOrNull { it.id } ?: 0L) + 1
		_state.update { it.copy(messages = it.messages + Message(nextId, Role.USER, text)) }

		val assistantId = nextId + 1
		_state.update {
			it.copy(
				messages = it.messages + Message(assistantId, Role.ASSISTANT, ""),
				isGenerating = true
			)
		}

		shouldStopFlag = false
		generationJob = viewModelScope.launch {
			try {
				engine.generate(
					state.value.systemPrompt,
					state.value.messages.filter { it.role != Role.SYSTEM },
					text,
					{ token ->
						_state.update { s ->
							val updated = s.messages.toMutableList()
							val idx = updated.indexOfLast { it.id == assistantId }
							if (idx != -1) {
								val m = updated[idx]
								updated[idx] = m.copy(text = m.text + token)
							}
							s.copy(messages = updated)
						}
					},
					shouldStop = { shouldStopFlag }
				)
			} catch (t: Throwable) {
				_state.update { s ->
					val updated = s.messages.toMutableList()
					val idx = updated.indexOfLast { it.id == assistantId }
					if (idx != -1) {
						updated[idx] = updated[idx].copy(text = "Error: ${t.message}")
					}
					s.copy(messages = updated)
				}
			} finally {
				_state.update { it.copy(isGenerating = false) }
			}
		}
	}

	fun onStopGeneration() {
		shouldStopFlag = true
		generationJob?.cancel()
		_state.update { it.copy(isGenerating = false) }
	}
}

