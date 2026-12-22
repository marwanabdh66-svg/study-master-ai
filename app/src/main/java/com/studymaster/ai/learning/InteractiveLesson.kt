package com.studymaster.ai.learning

data class LessonStep(
    val id: String,
    val title: String,
    val body: String,
    val activityPrompt: String? = null
)

data class InteractiveLesson(
    val id: String,
    val institutionId: String,
    val subjectId: String,
    val title: String,
    val sourceReference: String?,
    val steps: List<LessonStep>
) {
    fun isValid(): Boolean =
        id.isNotBlank() && institutionId.isNotBlank() && subjectId.isNotBlank() &&
            title.isNotBlank() && steps.isNotEmpty() &&
            steps.all { it.id.isNotBlank() && it.title.isNotBlank() && it.body.isNotBlank() } &&
            steps.map { it.id }.distinct().size == steps.size
}

data class LessonProgress(
    val lessonId: String,
    val completedStepIds: Set<String>
) {
    fun percentage(lesson: InteractiveLesson): Int {
        require(lesson.id == lessonId && lesson.isValid()) { "progress does not match lesson" }
        val validIds = lesson.steps.map { it.id }.toSet()
        require(completedStepIds.all { it in validIds }) { "progress contains an unknown step" }
        return (completedStepIds.size * 100) / lesson.steps.size
    }

    fun markCompleted(lesson: InteractiveLesson, stepId: String): LessonProgress {
        require(lesson.id == lessonId && lesson.isValid()) { "progress does not match lesson" }
        require(lesson.steps.any { it.id == stepId }) { "unknown lesson step" }
        return copy(completedStepIds = completedStepIds + stepId)
    }
}
