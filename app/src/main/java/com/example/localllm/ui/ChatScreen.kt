package com.example.localllm.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.localllm.ChatState
import com.example.localllm.model.Message
import com.example.localllm.model.Role

@Composable
fun ChatScreen(
	modifier: Modifier = Modifier,
	state: ChatState,
	onSend: (String) -> Unit,
	onStop: () -> Unit
) {
	Column(modifier.fillMaxSize()) {
		ConversationList(
			modifier = Modifier.weight(1f).fillMaxWidth(),
			messages = state.messages
		)
		Spacer(Modifier.height(8.dp))
		Composer(
			modifier = Modifier.fillMaxWidth().padding(12.dp),
			isGenerating = state.isGenerating,
			onSend = onSend,
			onStop = onStop
		)
	}
}

@Composable
private fun ConversationList(modifier: Modifier, messages: List<Message>) {
	LazyColumn(modifier = modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
		items(messages) { message ->
			MessageBubble(message)
		}
	}
}

@Composable
private fun MessageBubble(message: Message) {
	val isUser = message.role == Role.USER
	Row(
		modifier = Modifier.fillMaxWidth(),
		horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
	) {
		Box(
			modifier = Modifier
				.clip(RoundedCornerShape(12.dp))
				.background(if (isUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)
				.padding(12.dp)
		) {
			Text(message.text)
		}
	}
}

@Composable
private fun Composer(
	modifier: Modifier,
	isGenerating: Boolean,
	onSend: (String) -> Unit,
	onStop: () -> Unit
) {
	var text by remember { mutableStateOf("") }
	Column(modifier) {
		OutlinedTextField(
			value = text,
			onValueChange = { text = it },
			modifier = Modifier.fillMaxWidth(),
			placeholder = { Text("Type a message...") }
		)
		Spacer(Modifier.height(8.dp))
		Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
			Button(onClick = { if (text.isNotBlank()) { onSend(text); text = "" } }, enabled = !isGenerating) {
				Text("Send")
			}
			Button(onClick = onStop, enabled = isGenerating) {
				Text("Stop")
			}
		}
		if (isGenerating) {
			Text(
				text = "Generating locally...",
				modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
				textAlign = TextAlign.Center,
				color = MaterialTheme.colorScheme.primary
			)
		}
	}
}

