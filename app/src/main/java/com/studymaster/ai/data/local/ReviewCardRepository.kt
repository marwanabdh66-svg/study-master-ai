package com.studymaster.ai.data.local

import com.studymaster.ai.learning.ReviewSchedule
import com.studymaster.ai.learning.SpacedRepetition
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf

class ReviewCardRepository(private val dao: ReviewCardDao) {
    fun observeSubject(studentScopeId: String, institutionId: String, subjectId: String): Flow<List<ReviewCardEntity>> {
        if (studentScopeId.isBlank() || institutionId.isBlank() || subjectId.isBlank()) return emptyFlow()
        return dao.observeSubjectCards(studentScopeId.trim(), institutionId.trim(), subjectId.trim())
    }

    fun observeDue(studentScopeId: String, institutionId: String, nowEpochMillis: Long): Flow<List<ReviewCardEntity>> {
        if (studentScopeId.isBlank() || institutionId.isBlank() || nowEpochMillis < 0) return emptyFlow()
        return dao.observeDueCards(studentScopeId.trim(), institutionId.trim(), nowEpochMillis)
    }

    suspend fun save(card: ReviewCardEntity) {
        require(card.cardId.isNotBlank() && card.institutionId.isNotBlank() && card.studentScopeId.isNotBlank() && card.subjectId.isNotBlank())
        require(card.prompt.isNotBlank() && card.expectedAnswer.isNotBlank())
        require(card.repetitionCount >= 0 && card.intervalDays >= 0)
        require(card.easeFactor.isFinite() && card.easeFactor >= 1.3)
        require(card.dueAtEpochMillis >= 0 && card.updatedAtEpochMillis >= 0)
        dao.upsert(card)
    }

    suspend fun grade(card: ReviewCardEntity, quality: Int, reviewedAtEpochMillis: Long) {
        require(card.institutionId.isNotBlank() && card.studentScopeId.isNotBlank() && card.cardId.isNotBlank())
        val next = SpacedRepetition.review(
            ReviewSchedule(card.repetitionCount, card.intervalDays, card.easeFactor, card.dueAtEpochMillis),
            quality,
            reviewedAtEpochMillis
        )
        dao.upsert(card.copy(
            repetitionCount = next.repetitionCount,
            intervalDays = next.intervalDays,
            easeFactor = next.easeFactor,
            dueAtEpochMillis = next.dueAtEpochMillis,
            lastReviewedAtEpochMillis = reviewedAtEpochMillis,
            updatedAtEpochMillis = reviewedAtEpochMillis
        ))
    }

    suspend fun delete(studentScopeId: String, institutionId: String, cardId: String): Int {
        require(studentScopeId.isNotBlank() && institutionId.isNotBlank() && cardId.isNotBlank())
        return dao.delete(studentScopeId.trim(), institutionId.trim(), cardId.trim())
    }
}
