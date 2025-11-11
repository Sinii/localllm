package com.example.localllm.llm

import com.example.localllm.model.Message

interface LocalLlm {
	val displayName: String

    /** Load or switch the local model by absolute file path. */
    suspend fun loadModel(path: String)

	/**
	 * Generate assistant tokens from the given conversation. Tokens are delivered via [onToken].
	 * Implementation must be fully local with no network calls.
	 */
	suspend fun generate(
		systemPrompt: String?,
		history: List<Message>,
		userMessage: String,
		onToken: (String) -> Unit,
		shouldStop: () -> Boolean
	)
}

