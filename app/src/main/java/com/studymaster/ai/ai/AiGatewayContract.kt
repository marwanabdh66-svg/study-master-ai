package com.studymaster.ai.ai

enum class AiCapability {
    CHAT,
    EXPLAIN_LESSON,
    SOLVE_PROBLEM,
    ANALYZE_HOMEWORK_IMAGE,
    GENERATE_PRACTICE_QUESTIONS
}

data class AiSourceReference(
    val title: String,
    val sourceUrl: String?,
    val institutionId: String?
)

data class AiRequest(
    val requestId: String,
    val capability: AiCapability,
    val prompt: String,
    val localeTag: String = "ar",
    val institutionId: String? = null,
    val subjectId: String? = null,
    val sourceContext: List<AiSourceReference> = emptyList()
) {
    fun isValid(): Boolean =
        requestId.isNotBlank() && prompt.isNotBlank() &&
            (institutionId == null || institutionId.isNotBlank()) &&
            (subjectId == null || subjectId.isNotBlank())
}

sealed class AiGatewayResult {
    data class Success(
        val answer: String,
        val sources: List<AiSourceReference>,
        val modelLabel: String
    ) : AiGatewayResult()

    data class Unavailable(val reason: String) : AiGatewayResult()
    data class Failure(val safeMessage: String) : AiGatewayResult()
}

/**
 * The app depends on this contract, not on a provider key or vendor SDK.
 * A real implementation must call an authenticated backend gateway.
 */
interface AiGateway {
    suspend fun execute(request: AiRequest): AiGatewayResult
}

class NotConfiguredAiGateway : AiGateway {
    override suspend fun execute(request: AiRequest): AiGatewayResult {
        require(request.isValid()) { "invalid AI request" }
        return AiGatewayResult.Unavailable("خدمة المعلم الذكي غير متصلة حالياً.")
    }
}
