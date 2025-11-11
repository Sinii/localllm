package com.example.localllm

import android.content.ContentResolver
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.core.net.toUri
import com.example.localllm.ui.ChatScreen
import com.example.localllm.ui.theme.LocalLlmTheme

class MainActivity : ComponentActivity() {

	private val viewModel: ChatViewModel by viewModels()

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		setContent {
			LocalLlmTheme {
                AppScaffold(
                    title = "Local LLM Chat",
                    onPickModel = { uri ->
                        val path = uri?.let { copyModelToInternal(it) }
                        if (path != null) viewModel.loadModel(path)
                    }
                ) { modifier ->
					ChatScreen(
						modifier = modifier,
						state = viewModel.state.collectAsState().value,
						onSend = { text -> viewModel.onSend(text) },
						onStop = { viewModel.onStopGeneration() }
					)
				}
			}
		}
	}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppScaffold(title: String, onPickModel: (Uri?) -> Unit, content: @Composable (Modifier) -> Unit) {
	var pickedUri by remember { mutableStateOf<Uri?>(null) }
	val launcher = rememberLauncherForActivityResult(
		contract = ActivityResultContracts.OpenDocument(),
		onResult = { uri ->
			pickedUri = uri
			onPickModel(uri)
		}
	)

	Scaffold(
		topBar = {
			TopAppBar(
				title = { Text(title) },
				actions = {
					IconButton(onClick = {
						launcher.launch(arrayOf("application/octet-stream", "*/*"))
					}) {
						Icon(
							painter = painterResource(android.R.drawable.ic_menu_upload),
							contentDescription = "Pick model"
						)
					}
				}
			)
		}
	) { padding -> content(Modifier.padding(padding)) }
}

private fun ComponentActivity.copyModelToInternal(uri: Uri): String? {
    val resolver = contentResolver
    val name = queryDisplayName(resolver, uri) ?: "model.gguf"
    val dir = filesDir.resolve("models").apply { mkdirs() }
    val outFile = dir.resolve(name)
    return try {
        resolver.openInputStream(uri)?.use { input ->
            outFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        outFile.absolutePath
    } catch (_: Exception) {
        null
    }
}

private fun queryDisplayName(resolver: ContentResolver, uri: Uri): String? {
    var name: String? = null
    val cursor: Cursor? = resolver.query(uri, null, null, null, null)
    cursor?.use {
        val nameIndex = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
        if (nameIndex >= 0 && it.moveToFirst()) {
            name = it.getString(nameIndex)
        }
    }
    return name
}

