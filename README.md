# Local LLM Chat (Android, Jetpack Compose)

This is a minimal Android app scaffold for a chat experience that runs a local LLM on-device. It ships with:

- A chat UI (Compose) where users can post and read messages
- A pluggable `LocalLlm` interface
- A fully offline stub engine (`FakeLocalLlm`) so the app runs out of the box with no network and no APIs
- A model picker via the Storage Access Framework for selecting a local model file (future real engine)

No external API endpoints are used.

## Getting Started

1. Open the project in Android Studio (Giraffe+ recommended).
2. Build and run on a device (minSdk 26). The app runs fully offline.
3. Use the upload icon in the top app bar to select a local model file (optional for the stub engine).

## How to plug in a real local LLM

This project isolates inference behind `LocalLlm`. Replace `FakeLocalLlm` with a real on-device engine. Two common options:

- llama.cpp (GGUF) via Android JNI bindings
- ONNX Runtime (small ONNX LLMs, quantized)

### Option A: llama.cpp-based engine (GGUF)

1. Add your llama.cpp Android AAR/JNI (or build from source with NDK).
2. Implement `LocalLlm` in a new class, e.g. `LlamaCppLocalLlm`:
   - Load the model from a URI selected via SAF
   - Implement tokenization, generation loop, and call `onToken` for streaming
   - Ensure everything is done locally (no network)
3. Wire it in `ChatViewModel` by replacing `FakeLocalLlm()` with your implementation.

### Option B: ONNX Runtime-based engine

1. Add dependencies in `app/build.gradle.kts`:

```kotlin
dependencies {
    implementation("ai.onnxruntime:onnxruntime-android:1.19.2")
}
```

2. Convert/obtain a compact ONNX text generation model (e.g., 0.5–1B). Place it on-device and select it using the existing file picker.
3. Implement `OnnxLocalLlm` that:
   - Loads the model via ONNX Runtime
   - Uses a tokenizer (you can integrate a tokenizer library or bundle a simple one) 
   - Implements greedy/sampling decode and streams tokens via `onToken`

Note: For best performance and feasibility on phones, prefer very small models and aggressive quantization. Larger models will require significant RAM and be slower.

## Project structure

- `app/src/main/java/com/example/localllm/`:
  - `MainActivity.kt`: App scaffold and model picker action
  - `ChatViewModel.kt`: Chat state, generation orchestration, streaming updates
  - `model/Message.kt`: Data types
  - `llm/LocalLlm.kt`: LLM interface
  - `llm/FakeLocalLlm.kt`: Offline stub engine
  - `ui/ChatScreen.kt`: Compose chat UI

## Policy & Privacy

- All inference is performed on-device. No servers, no APIs.
- The included stub engine is purely local and does not access the network.

## Notes

- When you integrate a real engine, test on a physical device. LLM inference is CPU/GPU/NNAPI intensive.
- Avoid network permissions if you want to enforce fully offline behavior.

