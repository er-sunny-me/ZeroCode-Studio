# ZeroCode Studio

ZeroCode Studio is an innovative Android application designed to leverage the power of multiple Artificial Intelligence models and seamless Expo integration right from your device. The app provides a powerful code viewing experience and dynamic interactions powered by various AI providers.

## Features

- **Multi-Model AI Support**: Built-in support for top-tier AI providers including OpenAI, Anthropic, Gemini, DeepSeek, Mistral, Cohere, Groq, NVIDIA, and more.
- **Expo Integration**: Supports initiating Expo builds directly from the app.
- **Modern Android Architecture**: 
  - **100% Kotlin** with **Jetpack Compose** for a reactive, modern UI.
  - **Hilt** for robust Dependency Injection.
  - **Room Database** for local storage.
  - **Jetpack DataStore** for secure user preferences and API key management.
  - **Retrofit & Moshi** for clean, efficient networking and JSON parsing.
  - **Coroutines & Flow** for asynchronous programming and state management.

## Getting Started

### Prerequisites

- Android Studio (latest recommended)
- JDK 11
- Android SDK 34

### Installation & Setup

1. **Clone the repository:**
   ```bash
   git clone <your-repository-url>
   ```
2. **Open the project in Android Studio.**
3. **Sync Gradle** to download all dependencies.
4. **Run the app** on an emulator or a physical device running Android 8.0 (API 26) or higher.

### API Keys Configuration

**Note:** All API keys and sensitive tokens are managed dynamically within the app interface. 
- You do **not** need to hardcode any API keys in the source code.
- To configure your AI models or Expo tokens, launch the app, navigate to the **Settings** screen, and securely input your keys. These are saved locally using Jetpack DataStore.

## Security

- There are no hardcoded API keys or sensitive data within this repository.
- `local.properties` has been included in `.gitignore` by default to prevent leaking local SDK paths.

## Tech Stack

- **UI:** Jetpack Compose, Material 3, Navigation Compose
- **Network:** Retrofit, OkHttp
- **Local Data:** Room, DataStore Preferences
- **DI:** Dagger Hilt
- **Async:** Kotlin Coroutines

## License

[Add License Information Here]
