package com.studymaster.ai.ai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AiGatewayResultPolicyTest {
    private val request = AiRequest(
        requestId = "request-1",
        capability = AiCapability.EXPLAIN_LESSON,
        prompt = "اشرح قانون أوم",
        institutionId = "school-sanaa",
        subjectId = "physics"
    )

    @Test fun acceptsWellFormedScopedProviderResponse() {
        val result = AiGatewayResult.Success(
            answer = "التيار يساوي الجهد مقسوماً على المقاومة.",
            sources = listOf(AiSourceReference("مرجع الدرس", "https://example.edu/physics", "school-sanaa")),
            modelLabel = "Configured backend model"
        )
        assertEquals(result, AiGatewayResultPolicy.validate(request, result))
    }

    @Test fun rejectsCrossInstitutionOrUnsafeResponseSources() {
        val crossScope = AiGatewayResult.Success(
            "شرح", listOf(AiSourceReference("مرجع", "https://example.edu", "another-school")), "model"
        )
        val unsafeUrl = AiGatewayResult.Success(
            "شرح", listOf(AiSourceReference("مرجع", "https://user:pass@example.edu", "school-sanaa")), "model"
        )
        assertTrue(AiGatewayResultPolicy.validate(request, crossScope) is AiGatewayResult.Failure)
        assertTrue(AiGatewayResultPolicy.validate(request, unsafeUrl) is AiGatewayResult.Failure)
    }

    @Test fun rejectsBlankOversizedOrUnlabelledAnswers() {
        val blank = AiGatewayResult.Success(" ", emptyList(), "model")
        val oversized = AiGatewayResult.Success("x".repeat(20_001), emptyList(), "model")
        val noModel = AiGatewayResult.Success("answer", emptyList(), " ")
        assertTrue(AiGatewayResultPolicy.validate(request, blank) is AiGatewayResult.Failure)
        assertTrue(AiGatewayResultPolicy.validate(request, oversized) is AiGatewayResult.Failure)
        assertTrue(AiGatewayResultPolicy.validate(request, noModel) is AiGatewayResult.Failure)
    }

    @Test fun preservesUnavailableWithoutInventingAnAnswer() {
        val unavailable = AiGatewayResult.Unavailable("الخدمة غير متصلة")
        assertEquals(unavailable, AiGatewayResultPolicy.validate(request, unavailable))
    }
}
