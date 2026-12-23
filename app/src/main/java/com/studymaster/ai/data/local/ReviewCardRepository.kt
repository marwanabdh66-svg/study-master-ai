package com.studymaster.ai.data.local

import androidx.room.withTransaction
import com.studymaster.ai.learning.ReviewSchedule
import com.studymaster.ai.learning.SpacedRepetition
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import java.util.UUID

class ReviewCardRepository(
    private val dao: ReviewCardDao,
    private val database: StudyMasterDatabase? = null
) {
    fun observeSubject(
        policy: StudentExperiencePolicy,
        subjectId: String
    ): Flow<List<ReviewCardEntity>> {
        val institutionId = policy.contentScope.institutionId
        if (!policy.isConfigured || subjectId.isBlank() ||
            !policy.ownsInstitutionScope(policy.studentScopeId, institutionId)
        ) return emptyFlow()
        return dao.observeSubjectCards(policy.studentScopeId, institutionId, subjectId.trim())
    }

    fun observeDue(
        policy: StudentExperiencePolicy,
        nowEpochMillis: Long
    ): Flow<List<ReviewCardEntity>> {
        val institutionId = policy.contentScope.institutionId
        if (!policy.isConfigured || nowEpochMillis < 0 ||
            !policy.ownsInstitutionScope(policy.studentScopeId, institutionId)
        ) return emptyFlow()
        return dao.observeDueCards(policy.studentScopeId, institutionId, nowEpochMillis)
    }

    suspend fun save(card: ReviewCardEntity, policy: StudentExperiencePolicy) {
        require(policy.ownsInstitutionScope(card.studentScopeId, card.institutionId)) {
            "review card is outside the active student's institution scope"
        }
        require(card.cardId.isNotBlank() && card.subjectId.isNotBlank())
        require(card.prompt.isNotBlank() && card.expectedAnswer.isNotBlank())
        require(card.repetitionCount >= 0 && card.intervalDays >= 0)
        require(card.easeFactor.isFinite() && card.easeFactor >= 1.3)
        require(card.dueAtEpochMillis >= 0 && card.updatedAtEpochMillis >= 0)
        inDatabaseTransaction {
            dao.upsert(card)
            recordChange(card.studentScopeId, card.cardId, "UPSERT", card.updatedAtEpochMillis)
        }
    }

    suspend fun grade(
        card: ReviewCardEntity,
        policy: StudentExperiencePolicy,
        quality: Int,
        reviewedAtEpochMillis: Long
    ) {
        require(policy.ownsInstitutionScope(card.studentScopeId, card.institutionId)) {
            "review card is outside the active student's institution scope"
        }
        val next = SpacedRepetition.review(
            ReviewSchedule(card.repetitionCount, card.intervalDays, card.easeFactor, card.dueAtEpochMillis),
            quality,
            reviewedAtEpochMillis
        )
        inDatabaseTransaction {
            dao.upsert(
                card.copy(
                    repetitionCount = next.repetitionCount,
                    intervalDays = next.intervalDays,
                    easeFactor = next.easeFactor,
                    dueAtEpochMillis = next.dueAtEpochMillis,
                    lastReviewedAtEpochMillis = reviewedAtEpochMillis,
                    updatedAtEpochMillis = reviewedAtEpochMillis
                )
            )
            recordChange(card.studentScopeId, card.cardId, "UPSERT", reviewedAtEpochMillis)
        }
    }

    suspend fun delete(
        policy: StudentExperiencePolicy,
        cardId: String
    ): Int {
        val institutionId = policy.contentScope.institutionId
        require(policy.ownsInstitutionScope(policy.studentScopeId, institutionId))
        require(cardId.isNotBlank())
        return inDatabaseTransaction {
            val normalizedId = cardId.trim()
            val deleted = dao.delete(policy.studentScopeId, institutionId, normalizedId)
            if (deleted > 0) {
                recordChange(policy.studentScopeId, normalizedId, "DELETE", System.currentTimeMillis())
            }
            deleted
        }
    }

    private suspend fun recordChange(
        studentScopeId: String,
        entityId: String,
        operation: String,
        timestamp: Long
    ) {
        database?.studentSyncDao()?.appendLocalChange(
            StudentSyncChangeEntity(
                changeId = UUID.randomUUID().toString(),
                studentScopeId = studentScopeId,
                revision = 1L,
                entityType = "review_card",
                entityId = entityId,
                operation = operation,
                payloadDigest = null,
                createdAtEpochMillis = timestamp.coerceAtLeast(1L)
            )
        )
    }

    private suspend fun <T> inDatabaseTransaction(block: suspend () -> T): T {
        val db = database ?: return block()
        return db.withTransaction { block() }
    }
}
