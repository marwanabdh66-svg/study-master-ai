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
        requestId.length in 1..128 && requestId.isNotBlank() &&
            prompt.length in 1..20_000 && prompt.isNotBlank() &&
            localeTag.matches(Regex("[A-Za-z]{2,8}(-[A-Za-z0-9]{1,8})*")) &&
            (institutionId == null || institutionId.length in 1..128 && institutionId.isNotBlank()) &&
            (subjectId == null || subjectId.length in 1..128 && subjectId.isNotBlank()) &&
            sourceContext.size <= 20 && sourceContext.all { source ->
                source.title.isNotBlank() && source.title.length <= 500 &&
                    (source.institutionId == null ||
                        source.institutionId.length in 1..128 && source.institutionId.isNotBlank()) &&
                    (source.institutionId == null || source.institutionId == institutionId) &&
                    (source.sourceUrl == null || source.sourceUrl.length <= 2_048 &&
                        runCatching { java.net.URI(source.sourceUrl) }.getOrNull()?.let { uri ->
                            uri.scheme.equals("https", ignoreCase = true) &&
                                !uri.host.isNullOrBlank() && uri.userInfo == null &&
                                uri.fragment == null && uri.port in listOf(-1, 443)
                        } == true)
            }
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
