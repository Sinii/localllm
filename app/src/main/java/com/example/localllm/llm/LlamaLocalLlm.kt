package com.example.localllm.llm

import com.example.llama.Llm
import com.example.localllm.model.Message

class LlamaLocalLlm : LocalLlm {
	override val displayName: String = "llama.cpp"

	private val llm: Llm = Llm.instance()

	override suspend fun loadModel(path: String) {
		llm.load(path)
	}

	override suspend fun generate(
		systemPrompt: String?,
		history: List<Message>,
		userMessage: String,
		onToken: (String) -> Unit,
		shouldStop: () -> Boolean
	) {
		val prompt = buildString {
			if (!systemPrompt.isNullOrBlank()) append(systemPrompt).append('\n')
			history.forEach { m ->
				when (m.role) {
					com.example.localllm.model.Role.USER -> append("User: ").append(m.text).append('\n')
					com.example.localllm.model.Role.ASSISTANT -> append("Assistant: ").append(m.text).append('\n')
					else -> {}
				}
			}
			append("User: ").append(userMessage).append("\nAssistant: ")
		}
		llm.send(prompt).collect { token ->
			if (shouldStop()) return@collect
			if (!token.isNullOrEmpty()) onToken(token)
		}
	}
}

