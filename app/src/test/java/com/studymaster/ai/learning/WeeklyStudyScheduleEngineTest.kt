package com.studymaster.ai.learning

import org.junit.Assert.*
import org.junit.Test

class WeeklyStudyScheduleEngineTest {
    @Test fun prioritizesTasksAndNeverExceedsWindows() {
        val tasks = listOf(
            SchedulableStudyTask("low", "مراجعة", 60, 1),
            SchedulableStudyTask("high", "رياضيات", 30, 5)
        )
        val blocks = WeeklyStudyScheduleEngine.create(tasks, listOf(StudyTimeWindow(1, 480, 540)))
        assertEquals("high", blocks.first().taskId)
        assertTrue(blocks.all { it.startMinute >= 480 && it.endMinute <= 540 })
    }

    @Test fun splitsLongTaskAcrossDaysWithoutOverlap() {
        val tasks = listOf(SchedulableStudyTask("long", "علوم", 90, 3))
        val blocks = WeeklyStudyScheduleEngine.create(
            tasks,
            listOf(StudyTimeWindow(1, 480, 525), StudyTimeWindow(2, 480, 525)),
            breakMinutes = 0
        )
        assertEquals(2, blocks.size)
        assertEquals(90, blocks.sumOf { it.durationMinutes })
        assertTrue(blocks.first().isPartial)
        assertFalse(blocks.last().isPartial)
    }

    @Test fun ignoresCompletedTasks() {
        val blocks = WeeklyStudyScheduleEngine.create(
            listOf(SchedulableStudyTask("done", "مكتمل", 30, 5, completed = true)),
            listOf(StudyTimeWindow(1, 480, 540))
        )
        assertTrue(blocks.isEmpty())
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsOverlappingWindows() {
        WeeklyStudyScheduleEngine.create(
            emptyList(),
            listOf(StudyTimeWindow(1, 480, 540), StudyTimeWindow(1, 530, 600))
        )
    }
}
