package com.studymaster.ai

/** Pure navigation rules for the student onboarding wizard. */
object StudentRegistrationFlowPolicy {
    fun questionKeys(track: String): List<String> = buildList {
        add("companion")
        add("name")
        add("age")
        add("track")
        when (track) {
            "مدرسي" -> {
                add("region")
                add("system")
                add("school")
                add("grade")
            }
            "جامعي" -> {
                add("universitySearch")
                add("institution")
                add("college")
                add("department")
                add("program")
                add("level")
                add("semester")
                add("year")
            }
            "معهد" -> {
                add("instituteSearch")
                add("institution")
                add("program")
                add("level")
                add("semester")
                add("year")
            }
        }
        add("review")
    }

    fun previousIndex(currentIndex: Int, questionCount: Int): Int {
        require(questionCount > 0) { "questionCount must be positive" }
        return currentIndex.coerceIn(0, questionCount - 1).let { (it - 1).coerceAtLeast(0) }
    }

    fun nextIndex(currentIndex: Int, questionCount: Int): Int {
        require(questionCount > 0) { "questionCount must be positive" }
        return currentIndex.coerceIn(0, questionCount - 1).let { (it + 1).coerceAtMost(questionCount - 1) }
    }
}
