<div align="center">
  <h1>🚀 ZeroCode Studio</h1>
  <p><strong>A Next-Generation Android IDE & Code Assistant on your Mobile</strong></p>

  ![Kotlin](https://img.shields.io/badge/Kotlin-100%25-blue?style=for-the-badge&logo=kotlin)
  ![Android](https://img.shields.io/badge/Android-Jetpack_Compose-green?style=for-the-badge&logo=android)
  ![AI](https://img.shields.io/badge/AI-Multi--Model-purple?style=for-the-badge)
  ![License](https://img.shields.io/badge/License-MIT-orange?style=for-the-badge)
</div>

<br>

## 🌟 Overview

**ZeroCode Studio** is an innovative Android application that brings the power of multiple Artificial Intelligence models and seamless Expo integration directly to your smartphone. Built entirely with **Jetpack Compose**, it provides a stunning, reactive interface for coding, viewing, and dynamic AI-assisted interactions.

Whether you're generating boilerplate code, analyzing existing architecture, or initiating cloud builds via Expo, ZeroCode Studio puts a full-fledged intelligent workspace in your pocket.

---

## ✨ Key Features

🤖 **Multi-Model AI Ecosystem**
Connect and switch between top-tier AI providers instantly. Support includes:
* **OpenAI** (GPT-4o, GPT-4 Turbo)
* **Anthropic** (Claude 3.5 Sonnet)
* **Google** (Gemini 1.5 Pro)
* **Meta & Open-Source** (Mistral, Llama via Groq/Together)
* **Others:** DeepSeek, Cohere, NVIDIA, and Custom Providers.

⚡ **Expo Cloud Builds**
Initiate and manage Expo React Native builds directly from the app without opening a laptop.

🎨 **Beautiful Code Viewer**
A highly optimized, syntax-highlighted code editor and viewer built natively in Compose for the best reading and editing experience on mobile.

🔒 **Secure & Local**
No hardcoded API keys. All your sensitive keys and tokens are encrypted and stored safely on your device using **Jetpack DataStore**.

---

## 🛠️ Tech Stack & Architecture

ZeroCode Studio is built following the latest **Modern Android Development (MAD)** guidelines:

| Component | Technology Used | Description |
| :--- | :--- | :--- |
| **UI Framework** | Jetpack Compose | 100% declarative UI with Material 3 |
| **Architecture** | MVVM | Clean separation of concerns |
| **Dependency Injection** | Dagger Hilt | Robust and scalable DI container |
| **Local Database** | Room Database | Offline storage for projects and history |
| **Preferences** | Jetpack DataStore | Safe storage for API keys and settings |
| **Networking** | Retrofit & OkHttp | Fast, reliable API communication |
| **JSON Parsing** | Moshi | Code-gen based fast JSON serialization |
| **Concurrency** | Coroutines & Flow | Smooth asynchronous data streams |

---

## 🚀 Getting Started

Follow these instructions to get a copy of the project up and running on your local machine.

### Prerequisites

* **Android Studio:** Jellyfish (2023.3.1) or newer recommended.
* **JDK:** Version 11 or higher.
* **Android SDK:** API Level 34.

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/er-sunny-me/ZeroCode-Studio.git
   ```

2. **Open in Android Studio**
   Open the cloned directory in Android Studio. Gradle will automatically start syncing the dependencies.

3. **Run the App**
   Connect your Android device (Android 8.0+ / API 26+) or start an emulator and click the Run button (`Shift + F10`).

---

## 🔑 Configuration (API Keys)

> **Important:** Never commit your API keys to version control!

1. Launch ZeroCode Studio on your device.
2. Navigate to the **Settings ⚙️** screen.
3. Paste your respective API keys (OpenAI, Gemini, Expo Token, etc.) into the secure input fields.
4. The app will encrypt and save them locally using DataStore.

---

## 🤝 Contributing

Contributions are always welcome! If you have ideas to improve the UI, add new AI models, or fix bugs:
1. Fork the Project
2. Create your Feature Branch (`git checkout -b feature/AmazingFeature`)
3. Commit your Changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the Branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

---

## 📄 License

Distributed under the MIT License. See `LICENSE` for more information.

<br>
<div align="center">
  <i>Built with ❤️ by er-sunny-me</i>
</div>
