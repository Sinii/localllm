package com.example.localllm.llm

import com.example.localllm.model.Message
import kotlinx.coroutines.delay
import kotlin.random.Random

class FakeLocalLlm : LocalLlm {
	override val displayName: String = "Stub Engine"

    private var modelPath: String? = null

    override suspend fun loadModel(path: String) {
        modelPath = path
	}

	override suspend fun generate(
		systemPrompt: String?,
		history: List<Message>,
		userMessage: String,
		onToken: (String) -> Unit,
		shouldStop: () -> Boolean
	) {
		// A playful, entirely local fake generation that streams word by word
        val seedText = buildString {
			append("You said: \"")
			append(userMessage)
			append("\". ")
            if (modelPath != null) append("[Model selected] ") else append("[No model selected] ")
			append("Here's a local reply with no internet.")
		}
		val words = seedText.split(" ")
		for ((index, w) in words.withIndex()) {
			if (shouldStop()) return
			onToken(if (index == 0) w else " $w")
			delay(40L + Random.nextLong(0, 40))
		}
	}
}

