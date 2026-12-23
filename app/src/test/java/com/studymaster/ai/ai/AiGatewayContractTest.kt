package com.studymaster.ai.ai

import org.junit.Assert.*
import org.junit.Test

class AiGatewayContractTest {
    private fun request() = AiRequest(
        requestId = "request-1",
        capability = AiCapability.EXPLAIN_LESSON,
        prompt = "اشرح قانون أوم",
        institutionId = "school-sanaa",
        subjectId = "science",
        sourceContext = listOf(AiSourceReference(
            "كتاب العلوم", "https://example.org/book", "school-sanaa"
        ))
    )

    @Test fun acceptsBoundedArabicRequestWithSecureSources() {
        assertTrue(request().isValid())
    }

    @Test fun rejectsOversizedPromptAndInvalidLocale() {
        assertFalse(request().copy(prompt = "x".repeat(20_001)).isValid())
        assertFalse(request().copy(localeTag = "ar/YE").isValid())
    }

    @Test fun rejectsInsecureAndOversizedSourceReferences() {
        assertFalse(request().copy(sourceContext = listOf(
            AiSourceReference("مصدر", "http://example.org", "school-sanaa")
        )).isValid())
        assertFalse(request().copy(sourceContext = listOf(
            AiSourceReference("x".repeat(501), null, null)
        )).isValid())
        assertFalse(request().copy(sourceContext = List(21) {
            AiSourceReference("مصدر", null, null)
        }).isValid())
    }

    @Test fun rejectsCrossInstitutionAndMalformedSourceUrls() {
        assertFalse(request().copy(sourceContext = listOf(
            AiSourceReference("مصدر جامعة أخرى", "https://example.org/book", "another-school")
        )).isValid())
        listOf(
            "https:///missing-host",
            "https://user:pass@example.org/book",
            "https://example.org:9443/book",
            "https://example.org/book#fragment"
        ).forEach { url ->
            assertFalse(request().copy(sourceContext = listOf(
                AiSourceReference("مصدر", url, "school-sanaa")
            )).isValid())
        }
    }

    @Test fun unavailableGatewayDoesNotPretendToAnswer() {
        kotlinx.coroutines.runBlocking {
            assertTrue(NotConfiguredAiGateway().execute(request()) is AiGatewayResult.Unavailable)
        }
    }
}
