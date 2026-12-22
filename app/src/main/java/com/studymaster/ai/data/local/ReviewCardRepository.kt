package com.studymaster.ai.data.local

import com.studymaster.ai.learning.ReviewSchedule
import com.studymaster.ai.learning.SpacedRepetition
import kotlinx.coroutines.flow.Flow

class ReviewCardRepository(private val dao: ReviewCardDao) {
    fun observeSubject(institutionId: String, subjectId: String): Flow<List<ReviewCardEntity>> {
        require(institutionId.isNotBlank() && subjectId.isNotBlank())
        return dao.observeSubjectCards(institutionId.trim(), subjectId.trim())
    }

    fun observeDue(institutionId: String, nowEpochMillis: Long): Flow<List<ReviewCardEntity>> {
        require(institutionId.isNotBlank() && nowEpochMillis >= 0)
        return dao.observeDueCards(institutionId.trim(), nowEpochMillis)
    }

    suspend fun save(card: ReviewCardEntity) {
        require(card.cardId.isNotBlank() && card.institutionId.isNotBlank() && card.subjectId.isNotBlank())
        require(card.prompt.isNotBlank() && card.expectedAnswer.isNotBlank())
        require(card.repetitionCount >= 0 && card.intervalDays >= 0)
        require(card.easeFactor.isFinite() && card.easeFactor >= 1.3)
        require(card.dueAtEpochMillis >= 0 && card.updatedAtEpochMillis >= 0)
        dao.upsert(card)
    }

    suspend fun grade(card: ReviewCardEntity, quality: Int, reviewedAtEpochMillis: Long) {
        require(card.institutionId.isNotBlank() && card.cardId.isNotBlank())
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

    suspend fun delete(institutionId: String, cardId: String): Int {
        require(institutionId.isNotBlank() && cardId.isNotBlank())
        return dao.delete(institutionId.trim(), cardId.trim())
    }
}
