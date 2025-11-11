package com.example.localllm.model

data class Message(
	val id: Long,
	val role: Role,
	val text: String
)

enum class Role { USER, ASSISTANT, SYSTEM }

