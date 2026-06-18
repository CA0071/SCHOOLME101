package com.grademasterafrica.tutor.agent.backend

import com.grademasterafrica.tutor.agent.AiProvider
import com.grademasterafrica.tutor.data.model.ClaudeRequest
import com.grademasterafrica.tutor.data.model.ClaudeResponse

sealed interface AiBackend {
    suspend fun send(
        request: ClaudeRequest,
        apiKey: String,
        provider: AiProvider,
        onTextDelta: ((String) -> Unit)? = null,
        onThinkingStarted: (() -> Unit)? = null,
        /** Optional baseUrl override (used by CUSTOM provider for self-hosted endpoints). */
        baseUrlOverride: String? = null,
    ): ClaudeResponse
}
