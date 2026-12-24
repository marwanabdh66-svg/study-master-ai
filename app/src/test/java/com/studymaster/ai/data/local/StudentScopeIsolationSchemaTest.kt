package com.studymaster.ai.data.local

import androidx.room.Entity
import org.junit.Assert.assertEquals
import org.junit.Test

class StudentScopeIsolationSchemaTest {
    @Test fun studentOwnedRecordsUseCompositePrimaryKeys() {
        assertEquals(
            listOf("taskId", "studentScopeId"),
            StudyTaskEntity::class.java.getAnnotation(Entity::class.java)?.primaryKeys?.toList()
        )
        assertEquals(
            listOf("attemptId", "studentScopeId"),
            QuizAttemptEntity::class.java.getAnnotation(Entity::class.java)?.primaryKeys?.toList()
        )
        assertEquals(
            listOf("questionId", "studentScopeId"),
            StudentQuestionEntity::class.java.getAnnotation(Entity::class.java)?.primaryKeys?.toList()
        )
    }
}
