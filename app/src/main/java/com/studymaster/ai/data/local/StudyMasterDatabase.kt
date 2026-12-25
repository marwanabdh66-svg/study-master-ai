package com.studymaster.ai.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [StudyRecord::class, StudyTaskEntity::class, ReviewCardEntity::class, QuizAttemptEntity::class, StudentSyncStateEntity::class, StudentSyncChangeEntity::class, BookReadingProgressEntity::class, StudentQuestionEntity::class, StudyScheduleBlockEntity::class, QuizAttemptQuestionEntity::class, QuizDraftQuestionEntity::class, StudyActivitySessionEntity::class],
    version = 18,
    exportSchema = false
)
abstract class StudyMasterDatabase : RoomDatabase() {
    abstract fun studyRecordDao(): StudyRecordDao
    abstract fun studyTaskDao(): StudyTaskDao
    abstract fun reviewCardDao(): ReviewCardDao
    abstract fun quizAttemptDao(): QuizAttemptDao
    abstract fun studentSyncDao(): StudentSyncDao
    abstract fun bookReadingProgressDao(): BookReadingProgressDao
    abstract fun studentQuestionDao(): StudentQuestionDao
    abstract fun studyScheduleBlockDao(): StudyScheduleBlockDao
    abstract fun studyActivitySessionDao(): StudyActivitySessionDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("DROP INDEX IF EXISTS index_study_records_institutionId_courseCode")
                database.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_study_records_institutionId_courseCode_academicYear_levelName_semesterName " +
                        "ON study_records(institutionId, courseCode, academicYear, levelName, semesterName)"
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS study_tasks (" +
                        "taskId TEXT NOT NULL, title TEXT NOT NULL, subjectName TEXT NOT NULL, " +
                        "estimatedMinutes INTEGER NOT NULL, priority INTEGER NOT NULL, " +
                        "dueAtEpochMillis INTEGER, isCompleted INTEGER NOT NULL, " +
                        "updatedAtEpochMillis INTEGER NOT NULL, PRIMARY KEY(taskId))"
                )
                database.execSQL("CREATE INDEX IF NOT EXISTS index_study_tasks_dueAtEpochMillis ON study_tasks(dueAtEpochMillis)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_study_tasks_isCompleted ON study_tasks(isCompleted)")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS review_cards (" +
                        "cardId TEXT NOT NULL, institutionId TEXT NOT NULL, subjectId TEXT NOT NULL, " +
                        "prompt TEXT NOT NULL, expectedAnswer TEXT NOT NULL, repetitionCount INTEGER NOT NULL, " +
                        "intervalDays INTEGER NOT NULL, easeFactor REAL NOT NULL, dueAtEpochMillis INTEGER NOT NULL, " +
                        "lastReviewedAtEpochMillis INTEGER, updatedAtEpochMillis INTEGER NOT NULL, PRIMARY KEY(cardId, institutionId))"
                )
                database.execSQL("CREATE INDEX IF NOT EXISTS index_review_cards_institutionId_subjectId_dueAtEpochMillis ON review_cards(institutionId, subjectId, dueAtEpochMillis)")
                database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_review_cards_institutionId_cardId ON review_cards(institutionId, cardId)")
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS quiz_attempts (" +
                        "attemptId TEXT NOT NULL, institutionId TEXT NOT NULL, subjectId TEXT NOT NULL, " +
                        "totalQuestions INTEGER NOT NULL, answeredQuestions INTEGER NOT NULL, correctAnswers INTEGER NOT NULL, " +
                        "incorrectAnswers INTEGER NOT NULL, unansweredQuestions INTEGER NOT NULL, percentage INTEGER NOT NULL, " +
                        "submittedAtEpochMillis INTEGER NOT NULL, PRIMARY KEY(attemptId))"
                )
                database.execSQL("CREATE INDEX IF NOT EXISTS index_quiz_attempts_institutionId_subjectId_submittedAtEpochMillis ON quiz_attempts(institutionId, subjectId, submittedAtEpochMillis)")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE study_tasks ADD COLUMN studentScopeId TEXT NOT NULL DEFAULT ''")
                database.execSQL("DROP INDEX IF EXISTS index_study_tasks_dueAtEpochMillis")
                database.execSQL("DROP INDEX IF EXISTS index_study_tasks_isCompleted")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_study_tasks_studentScopeId_dueAtEpochMillis ON study_tasks(studentScopeId, dueAtEpochMillis)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_study_tasks_studentScopeId_isCompleted ON study_tasks(studentScopeId, isCompleted)")

                database.execSQL("ALTER TABLE quiz_attempts ADD COLUMN studentScopeId TEXT NOT NULL DEFAULT ''")
                database.execSQL("DROP INDEX IF EXISTS index_quiz_attempts_institutionId_subjectId_submittedAtEpochMillis")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_quiz_attempts_studentScopeId_subjectId_submittedAtEpochMillis ON quiz_attempts(studentScopeId, subjectId, submittedAtEpochMillis)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_quiz_attempts_institutionId_subjectId_submittedAtEpochMillis ON quiz_attempts(institutionId, subjectId, submittedAtEpochMillis)")
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("DROP INDEX IF EXISTS index_review_cards_institutionId_subjectId_dueAtEpochMillis")
                database.execSQL("DROP INDEX IF EXISTS index_review_cards_institutionId_cardId")
                database.execSQL("ALTER TABLE review_cards RENAME TO review_cards_legacy")
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS review_cards (" +
                        "cardId TEXT NOT NULL, institutionId TEXT NOT NULL, subjectId TEXT NOT NULL, " +
                        "prompt TEXT NOT NULL, expectedAnswer TEXT NOT NULL, repetitionCount INTEGER NOT NULL, " +
                        "intervalDays INTEGER NOT NULL, easeFactor REAL NOT NULL, dueAtEpochMillis INTEGER NOT NULL, " +
                        "lastReviewedAtEpochMillis INTEGER, updatedAtEpochMillis INTEGER NOT NULL, " +
                        "studentScopeId TEXT NOT NULL DEFAULT '', PRIMARY KEY(cardId, institutionId, studentScopeId))"
                )
                database.execSQL(
                    "INSERT INTO review_cards (cardId, institutionId, subjectId, prompt, expectedAnswer, repetitionCount, " +
                        "intervalDays, easeFactor, dueAtEpochMillis, lastReviewedAtEpochMillis, updatedAtEpochMillis, studentScopeId) " +
                        "SELECT cardId, institutionId, subjectId, prompt, expectedAnswer, repetitionCount, intervalDays, " +
                        "easeFactor, dueAtEpochMillis, lastReviewedAtEpochMillis, updatedAtEpochMillis, '' FROM review_cards_legacy"
                )
                database.execSQL("DROP TABLE review_cards_legacy")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_review_cards_studentScopeId_institutionId_subjectId_dueAtEpochMillis ON review_cards(studentScopeId, institutionId, subjectId, dueAtEpochMillis)")
                database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_review_cards_studentScopeId_institutionId_cardId ON review_cards(studentScopeId, institutionId, cardId)")
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS student_sync_state (" +
                        "studentScopeId TEXT NOT NULL, localRevision INTEGER NOT NULL DEFAULT 0, " +
                        "remoteRevision INTEGER, lastSyncedRevision INTEGER, status TEXT NOT NULL DEFAULT 'LOCAL_SAVED', " +
                        "updatedAtEpochMillis INTEGER NOT NULL, PRIMARY KEY(studentScopeId))"
                )
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS student_sync_changes (" +
                        "changeId TEXT NOT NULL, studentScopeId TEXT NOT NULL, revision INTEGER NOT NULL, " +
                        "entityType TEXT NOT NULL, entityId TEXT NOT NULL, operation TEXT NOT NULL, " +
                        "payloadDigest TEXT, createdAtEpochMillis INTEGER NOT NULL, " +
                        "deliveryState TEXT NOT NULL DEFAULT 'PENDING', retryCount INTEGER NOT NULL DEFAULT 0, " +
                        "lastErrorCode TEXT, PRIMARY KEY(changeId))"
                )
                database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_student_sync_changes_studentScopeId_revision ON student_sync_changes(studentScopeId, revision)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_student_sync_changes_studentScopeId_deliveryState_createdAtEpochMillis ON student_sync_changes(studentScopeId, deliveryState, createdAtEpochMillis)")
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("UPDATE study_records SET collegeName = '' WHERE collegeName IS NULL")
                database.execSQL("UPDATE study_records SET departmentName = '' WHERE departmentName IS NULL")
                database.execSQL("UPDATE study_records SET programName = '' WHERE programName IS NULL")
                database.execSQL("DROP INDEX IF EXISTS index_study_records_institutionId_courseCode_academicYear_levelName_semesterName")
                database.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_study_records_institutionId_collegeName_departmentName_programName_courseCode_academicYear_levelName_semesterName " +
                        "ON study_records(institutionId, collegeName, departmentName, programName, courseCode, academicYear, levelName, semesterName)"
                )
            }
        }

        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS book_reading_progress (" +
                        "studentScopeId TEXT NOT NULL, bookId TEXT NOT NULL, " +
                        "currentPageIndex INTEGER NOT NULL, zoom REAL NOT NULL, " +
                        "updatedAtEpochMillis INTEGER NOT NULL, " +
                        "PRIMARY KEY(studentScopeId, bookId))"
                )
            }
        }

        private val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE study_records ADD COLUMN downloadId INTEGER")
                database.execSQL("ALTER TABLE study_records ADD COLUMN downloadStudentScopeId TEXT")
            }
        }

        private val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS student_question_bank (" +
                        "questionId TEXT NOT NULL, studentScopeId TEXT NOT NULL, institutionId TEXT NOT NULL, " +
                        "subjectId TEXT NOT NULL, gradeOrLevel TEXT NOT NULL, semester TEXT NOT NULL, " +
                        "academicYear TEXT NOT NULL, schoolSystem TEXT NOT NULL, college TEXT NOT NULL, " +
                        "department TEXT NOT NULL, program TEXT NOT NULL, prompt TEXT NOT NULL, " +
                        "optionA TEXT NOT NULL, optionB TEXT NOT NULL, optionC TEXT NOT NULL, optionD TEXT NOT NULL, " +
                        "correctOptionIndex INTEGER NOT NULL, explanation TEXT NOT NULL, difficulty INTEGER NOT NULL, " +
                        "sourceReference TEXT, verificationState TEXT NOT NULL DEFAULT 'STUDENT_AUTHORED', " +
                        "updatedAtEpochMillis INTEGER NOT NULL, PRIMARY KEY(questionId))"
                )
                database.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_student_question_bank_studentScopeId_institutionId_subjectId_gradeOrLevel_semester_academicYear " +
                        "ON student_question_bank(studentScopeId, institutionId, subjectId, gradeOrLevel, semester, academicYear)"
                )
                database.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_student_question_bank_studentScopeId_institutionId_subjectId_questionId " +
                        "ON student_question_bank(studentScopeId, institutionId, subjectId, questionId)"
                )
            }
        }


        private val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE study_tasks_new (" +
                        "taskId TEXT NOT NULL, title TEXT NOT NULL, subjectName TEXT NOT NULL, " +
                        "estimatedMinutes INTEGER NOT NULL, priority INTEGER NOT NULL, dueAtEpochMillis INTEGER, " +
                        "isCompleted INTEGER NOT NULL, updatedAtEpochMillis INTEGER NOT NULL, " +
                        "studentScopeId TEXT NOT NULL DEFAULT '', PRIMARY KEY(taskId, studentScopeId))"
                )
                database.execSQL(
                    "INSERT INTO study_tasks_new (taskId, title, subjectName, estimatedMinutes, priority, " +
                        "dueAtEpochMillis, isCompleted, updatedAtEpochMillis, studentScopeId) " +
                        "SELECT taskId, title, subjectName, estimatedMinutes, priority, dueAtEpochMillis, " +
                        "isCompleted, updatedAtEpochMillis, studentScopeId FROM study_tasks"
                )
                database.execSQL("DROP TABLE study_tasks")
                database.execSQL("ALTER TABLE study_tasks_new RENAME TO study_tasks")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_study_tasks_studentScopeId_dueAtEpochMillis ON study_tasks(studentScopeId, dueAtEpochMillis)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_study_tasks_studentScopeId_isCompleted ON study_tasks(studentScopeId, isCompleted)")

                database.execSQL(
                    "CREATE TABLE quiz_attempts_new (" +
                        "attemptId TEXT NOT NULL, institutionId TEXT NOT NULL, subjectId TEXT NOT NULL, " +
                        "totalQuestions INTEGER NOT NULL, answeredQuestions INTEGER NOT NULL, correctAnswers INTEGER NOT NULL, " +
                        "incorrectAnswers INTEGER NOT NULL, unansweredQuestions INTEGER NOT NULL, percentage INTEGER NOT NULL, " +
                        "submittedAtEpochMillis INTEGER NOT NULL, studentScopeId TEXT NOT NULL DEFAULT '', " +
                        "PRIMARY KEY(attemptId, studentScopeId))"
                )
                database.execSQL(
                    "INSERT INTO quiz_attempts_new (attemptId, institutionId, subjectId, totalQuestions, answeredQuestions, " +
                        "correctAnswers, incorrectAnswers, unansweredQuestions, percentage, submittedAtEpochMillis, studentScopeId) " +
                        "SELECT attemptId, institutionId, subjectId, totalQuestions, answeredQuestions, correctAnswers, " +
                        "incorrectAnswers, unansweredQuestions, percentage, submittedAtEpochMillis, studentScopeId FROM quiz_attempts"
                )
                database.execSQL("DROP TABLE quiz_attempts")
                database.execSQL("ALTER TABLE quiz_attempts_new RENAME TO quiz_attempts")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_quiz_attempts_studentScopeId_subjectId_submittedAtEpochMillis ON quiz_attempts(studentScopeId, subjectId, submittedAtEpochMillis)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_quiz_attempts_institutionId_subjectId_submittedAtEpochMillis ON quiz_attempts(institutionId, subjectId, submittedAtEpochMillis)")

                database.execSQL(
                    "CREATE TABLE student_question_bank_new (" +
                        "questionId TEXT NOT NULL, studentScopeId TEXT NOT NULL, institutionId TEXT NOT NULL, " +
                        "subjectId TEXT NOT NULL, gradeOrLevel TEXT NOT NULL, semester TEXT NOT NULL, " +
                        "academicYear TEXT NOT NULL, schoolSystem TEXT NOT NULL, college TEXT NOT NULL, " +
                        "department TEXT NOT NULL, program TEXT NOT NULL, prompt TEXT NOT NULL, " +
                        "optionA TEXT NOT NULL, optionB TEXT NOT NULL, optionC TEXT NOT NULL, optionD TEXT NOT NULL, " +
                        "correctOptionIndex INTEGER NOT NULL, explanation TEXT NOT NULL, difficulty INTEGER NOT NULL, " +
                        "sourceReference TEXT, verificationState TEXT NOT NULL DEFAULT 'STUDENT_AUTHORED', " +
                        "updatedAtEpochMillis INTEGER NOT NULL, PRIMARY KEY(questionId, studentScopeId))"
                )
                database.execSQL(
                    "INSERT INTO student_question_bank_new (questionId, studentScopeId, institutionId, subjectId, " +
                        "gradeOrLevel, semester, academicYear, schoolSystem, college, department, program, prompt, " +
                        "optionA, optionB, optionC, optionD, correctOptionIndex, explanation, difficulty, " +
                        "sourceReference, verificationState, updatedAtEpochMillis) " +
                        "SELECT questionId, studentScopeId, institutionId, subjectId, gradeOrLevel, semester, " +
                        "academicYear, schoolSystem, college, department, program, prompt, optionA, optionB, " +
                        "optionC, optionD, correctOptionIndex, explanation, difficulty, sourceReference, " +
                        "verificationState, updatedAtEpochMillis FROM student_question_bank"
                )
                database.execSQL("DROP TABLE student_question_bank")
                database.execSQL("ALTER TABLE student_question_bank_new RENAME TO student_question_bank")
                database.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_student_question_bank_studentScopeId_institutionId_subjectId_gradeOrLevel_semester_academicYear " +
                        "ON student_question_bank(studentScopeId, institutionId, subjectId, gradeOrLevel, semester, academicYear)"
                )
                database.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_student_question_bank_studentScopeId_institutionId_subjectId_questionId " +
                        "ON student_question_bank(studentScopeId, institutionId, subjectId, questionId)"
                )
            }
        }


        private val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS study_schedule_blocks (" +
                        "studentScopeId TEXT NOT NULL, blockId TEXT NOT NULL, taskId TEXT NOT NULL, " +
                        "title TEXT NOT NULL, dayOfWeek INTEGER NOT NULL, startMinute INTEGER NOT NULL, " +
                        "endMinute INTEGER NOT NULL, isPartial INTEGER NOT NULL, updatedAtEpochMillis INTEGER NOT NULL, " +
                        "PRIMARY KEY(studentScopeId, blockId))"
                )
                database.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_study_schedule_blocks_studentScopeId_dayOfWeek_startMinute " +
                        "ON study_schedule_blocks(studentScopeId, dayOfWeek, startMinute)"
                )
            }
        }

        private val MIGRATION_13_14 = object : Migration(13, 14) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS quiz_attempt_questions (" +
                        "attemptId TEXT NOT NULL, studentScopeId TEXT NOT NULL, questionId TEXT NOT NULL, " +
                        "subjectId TEXT NOT NULL, prompt TEXT NOT NULL, optionA TEXT NOT NULL, " +
                        "optionB TEXT NOT NULL, optionC TEXT NOT NULL, optionD TEXT NOT NULL, " +
                        "selectedOptionIndex INTEGER, correctOptionIndex INTEGER NOT NULL, " +
                        "explanation TEXT NOT NULL, isCorrect INTEGER NOT NULL, " +
                        "PRIMARY KEY(attemptId, studentScopeId, questionId))"
                )
                database.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_quiz_attempt_questions_studentScopeId_attemptId " +
                        "ON quiz_attempt_questions(studentScopeId, attemptId)"
                )
                database.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_quiz_attempt_questions_studentScopeId_questionId " +
                        "ON quiz_attempt_questions(studentScopeId, questionId)"
                )
            }
        }

        private val MIGRATION_14_15 = object : Migration(14, 15) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS quiz_draft_questions (" +
                        "attemptId TEXT NOT NULL, studentScopeId TEXT NOT NULL, institutionId TEXT NOT NULL, " +
                        "subjectId TEXT NOT NULL, questionId TEXT NOT NULL, questionOrder INTEGER NOT NULL, " +
                        "prompt TEXT NOT NULL, optionA TEXT NOT NULL, optionB TEXT NOT NULL, " +
                        "optionC TEXT NOT NULL, optionD TEXT NOT NULL, correctOptionIndex INTEGER NOT NULL, " +
                        "explanation TEXT NOT NULL, selectedOptionIndex INTEGER, totalSeconds INTEGER NOT NULL, " +
                        "remainingSeconds INTEGER NOT NULL, startedAtEpochMillis INTEGER NOT NULL, " +
                        "updatedAtEpochMillis INTEGER NOT NULL, PRIMARY KEY(attemptId, studentScopeId, questionId))"
                )
                database.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_quiz_draft_questions_studentScopeId_subjectId " +
                        "ON quiz_draft_questions(studentScopeId, subjectId)"
                )
                database.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_quiz_draft_questions_studentScopeId_attemptId " +
                        "ON quiz_draft_questions(studentScopeId, attemptId)"
                )
            }
        }


        private val MIGRATION_15_16 = object : Migration(15, 16) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS study_activity_sessions (" +
                        "sessionId TEXT NOT NULL, studentScopeId TEXT NOT NULL, institutionId TEXT NOT NULL, " +
                        "subjectId TEXT NOT NULL, sourceType TEXT NOT NULL, sourceId TEXT NOT NULL, " +
                        "startedAtEpochMillis INTEGER NOT NULL, updatedAtEpochMillis INTEGER NOT NULL, " +
                        "durationMillis INTEGER NOT NULL, status TEXT NOT NULL, endedAtEpochMillis INTEGER, " +
                        "lastCheckpointId TEXT, PRIMARY KEY(sessionId))"
                )
                database.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_study_activity_sessions_studentScopeId_startedAtEpochMillis " +
                        "ON study_activity_sessions(studentScopeId, startedAtEpochMillis)"
                )
                database.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_study_activity_sessions_studentScopeId_status " +
                        "ON study_activity_sessions(studentScopeId, status)"
                )
                database.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_study_activity_sessions_studentScopeId_subjectId_startedAtEpochMillis " +
                        "ON study_activity_sessions(studentScopeId, subjectId, startedAtEpochMillis)"
                )
            }
        }

        private val MIGRATION_16_17 = object : Migration(16, 17) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE quiz_attempt_questions_new (" +
                        "attemptId TEXT NOT NULL, studentScopeId TEXT NOT NULL, questionId TEXT NOT NULL, " +
                        "questionOrder INTEGER NOT NULL, subjectId TEXT NOT NULL, prompt TEXT NOT NULL, " +
                        "optionA TEXT NOT NULL, optionB TEXT NOT NULL, optionC TEXT NOT NULL, optionD TEXT NOT NULL, " +
                        "selectedOptionIndex INTEGER, correctOptionIndex INTEGER NOT NULL, " +
                        "explanation TEXT NOT NULL, isCorrect INTEGER NOT NULL, " +
                        "PRIMARY KEY(attemptId, studentScopeId, questionId))"
                )
                database.execSQL(
                    "INSERT INTO quiz_attempt_questions_new (attemptId, studentScopeId, questionId, questionOrder, " +
                        "subjectId, prompt, optionA, optionB, optionC, optionD, selectedOptionIndex, " +
                        "correctOptionIndex, explanation, isCorrect) " +
                        "SELECT attemptId, studentScopeId, questionId, 0, subjectId, prompt, optionA, optionB, " +
                        "optionC, optionD, selectedOptionIndex, correctOptionIndex, explanation, isCorrect " +
                        "FROM quiz_attempt_questions"
                )
                database.execSQL("DROP TABLE quiz_attempt_questions")
                database.execSQL("ALTER TABLE quiz_attempt_questions_new RENAME TO quiz_attempt_questions")
                database.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_quiz_attempt_questions_studentScopeId_attemptId " +
                        "ON quiz_attempt_questions(studentScopeId, attemptId)"
                )
                database.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_quiz_attempt_questions_studentScopeId_questionId " +
                        "ON quiz_attempt_questions(studentScopeId, questionId)"
                )
            }
        }

        private val MIGRATION_17_18 = object : Migration(17, 18) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("DROP INDEX IF EXISTS index_study_activity_sessions_studentScopeId_startedAtEpochMillis")
                database.execSQL("DROP INDEX IF EXISTS index_study_activity_sessions_studentScopeId_status")
                database.execSQL("DROP INDEX IF EXISTS index_study_activity_sessions_studentScopeId_subjectId_startedAtEpochMillis")
                database.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_study_activity_sessions_studentScopeId_institutionId_startedAtEpochMillis " +
                        "ON study_activity_sessions(studentScopeId, institutionId, startedAtEpochMillis)"
                )
                database.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_study_activity_sessions_studentScopeId_institutionId_status " +
                        "ON study_activity_sessions(studentScopeId, institutionId, status)"
                )
                database.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_study_activity_sessions_studentScopeId_institutionId_subjectId_startedAtEpochMillis " +
                        "ON study_activity_sessions(studentScopeId, institutionId, subjectId, startedAtEpochMillis)"
                )
            }
        }

        @Volatile private var instance: StudyMasterDatabase? = null

        fun getInstance(context: Context): StudyMasterDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    StudyMasterDatabase::class.java,
                    "study_master_local.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10, MIGRATION_10_11, MIGRATION_11_12, MIGRATION_12_13, MIGRATION_13_14, MIGRATION_14_15, MIGRATION_15_16, MIGRATION_16_17, MIGRATION_17_18).build().also { instance = it }
            }
    }
}
