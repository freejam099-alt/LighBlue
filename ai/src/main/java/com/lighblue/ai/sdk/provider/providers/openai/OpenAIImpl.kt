package com.lighblue.ai.sdk.provider.providers.openai

import kotlinx.coroutines.flow.Flow
import com.lighblue.ai.sdk.provider.ProviderSetting
import com.lighblue.ai.sdk.provider.TextGenerationResult
import com.lighblue.ai.sdk.provider.TextGenerationParams
import com.lighblue.ai.sdk.ui.StreamChunk
import com.lighblue.ai.sdk.ui.UIMessage

interface OpenAIImpl {
    suspend fun generateText(
        providerSetting: ProviderSetting.OpenAI,
        messages: List<UIMessage>,
        params: TextGenerationParams,
    ): TextGenerationResult

    suspend fun streamText(
        providerSetting: ProviderSetting.OpenAI,
        messages: List<UIMessage>,
        params: TextGenerationParams,
    ): Flow<StreamChunk>
}
