package com.studymaster.ai.ai

/** Rejects malformed or cross-institution provider output before it reaches a student. */
object AiGatewayResultPolicy {
    fun validate(request: AiRequest, result: AiGatewayResult): AiGatewayResult {
        if (!request.isValid()) return AiGatewayResult.Failure("تعذر التحقق من نطاق الطلب.")
        return when (result) {
            is AiGatewayResult.Unavailable -> result
            is AiGatewayResult.Failure -> result
            is AiGatewayResult.Success -> {
                val safe = result.answer.isNotBlank() && result.answer.length <= 20_000 &&
                    result.modelLabel.isNotBlank() && result.modelLabel.length <= 120 &&
                    result.sources.size <= 20 && result.sources.all { source ->
                        source.title.isNotBlank() && source.title.length <= 500 &&
                            (source.institutionId == null || source.institutionId == request.institutionId) &&
                            (source.sourceUrl == null || source.sourceUrl.length <= 2_048 &&
                                runCatching { java.net.URI(source.sourceUrl) }.getOrNull()?.let { uri ->
                                    uri.scheme.equals("https", ignoreCase = true) &&
                                        !uri.host.isNullOrBlank() && uri.userInfo == null &&
                                        uri.fragment == null && uri.port in listOf(-1, 443)
                                } == true)
                    }
                if (safe) result else AiGatewayResult.Failure("تعذر اعتماد إجابة المعلم أو مصادرها.")
            }
        }
    }
}

/** Decorator that enforces response policy for any future authenticated backend adapter. */
class ValidatingAiGateway(private val delegate: AiGateway) : AiGateway {
    override suspend fun execute(request: AiRequest): AiGatewayResult =
        AiGatewayResultPolicy.validate(request, delegate.execute(request))
}
