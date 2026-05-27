package com.zerocode.studio.data.model

enum class AiProvider(val displayName: String, val baseUrl: String, val defaultModel: String, val models: List<String>) {
    OPENROUTER(
        displayName = "OpenRouter (Free)",
        baseUrl = "https://openrouter.ai/api/",
        defaultModel = "meta-llama/llama-3.1-8b-instruct:free",
        models = listOf(
            "meta-llama/llama-3.1-8b-instruct:free",
            "google/gemma-2-9b-it:free",
            "mistralai/mistral-7b-instruct:free",
            "qwen/qwen-2.5-coder-32b-instruct:free"
        )
    ),
    GROQ(
        displayName = "Groq (Free & Fast)",
        baseUrl = "https://api.groq.com/openai/",
        defaultModel = "llama-3.1-70b-versatile",
        models = listOf(
            "llama-3.1-70b-versatile",
            "llama3-70b-8192",
            "mixtral-8x7b-32768",
            "gemma2-9b-it"
        )
    ),
    NVIDIA(
        displayName = "NVIDIA NIM",
        baseUrl = "https://integrate.api.nvidia.com/",
        defaultModel = "minimaxai/minimax-m2.7",
        models = listOf(
            "minimaxai/minimax-m2.7",
            "moonshotai/kimi-k2.6",
            "meta/llama-3.1-70b-instruct",
            "meta/llama-3.1-405b-instruct"
        )
    ),
    OPENAI(
        displayName = "OpenAI",
        baseUrl = "https://api.openai.com/",
        defaultModel = "gpt-4o",
        models = listOf(
            "gpt-4o",
            "gpt-4o-mini",
            "gpt-4.1-mini",
            "gpt-4.1-nano"
        )
    ),
    GEMINI(
        displayName = "Google Gemini",
        baseUrl = "https://generativelanguage.googleapis.com/v1beta/openai/",
        defaultModel = "gemini-2.5-flash",
        models = listOf(
            "gemini-2.5-flash",
            "gemini-2.5-pro",
            "gemini-2.0-flash",
            "gemini-2.0-pro-exp-02-05"
        )
    ),
    ANTHROPIC(
        displayName = "Anthropic Claude",
        baseUrl = "https://api.anthropic.com/",
        defaultModel = "claude-3-7-sonnet-20250219",
        models = listOf(
            "claude-3-7-sonnet-20250219",
            "claude-3-5-sonnet-20241022",
            "claude-3-5-haiku-20241022",
            "claude-3-opus-20240229"
        )
    ),
    DEEPSEEK(
        displayName = "DeepSeek",
        baseUrl = "https://api.deepseek.com/",
        defaultModel = "deepseek-chat",
        models = listOf(
            "deepseek-chat",
            "deepseek-reasoner"
        )
    ),
    MISTRAL(
        displayName = "Mistral AI",
        baseUrl = "https://api.mistral.ai/",
        defaultModel = "mistral-large-latest",
        models = listOf(
            "mistral-large-latest",
            "mistral-small-latest",
            "codestral-latest",
            "open-mixtral-8x22b"
        )
    ),
    COHERE(
        displayName = "Cohere",
        baseUrl = "https://api.cohere.com/",
        defaultModel = "command-r-plus-08-2024",
        models = listOf(
            "command-r-plus-08-2024",
            "command-r-08-2024",
            "command-light-nightly"
        )
    ),
    TOGETHER(
        displayName = "Together AI",
        baseUrl = "https://api.together.xyz/",
        defaultModel = "meta-llama/Llama-3.3-70B-Instruct-Turbo",
        models = listOf(
            "meta-llama/Llama-3.3-70B-Instruct-Turbo",
            "Qwen/Qwen2.5-Coder-32B-Instruct",
            "deepseek-ai/DeepSeek-R1-Distill-Llama-70B",
            "mistralai/Mixtral-8x22B-Instruct-v0.1"
        )
    ),
    FIREWORKS(
        displayName = "Fireworks AI",
        baseUrl = "https://api.fireworks.ai/inference/",
        defaultModel = "accounts/fireworks/models/llama-v3p3-70b-instruct",
        models = listOf(
            "accounts/fireworks/models/llama-v3p3-70b-instruct",
            "accounts/fireworks/models/qwen2p5-coder-32b-instruct",
            "accounts/fireworks/models/mixtral-8x22b-instruct"
        )
    )
}
