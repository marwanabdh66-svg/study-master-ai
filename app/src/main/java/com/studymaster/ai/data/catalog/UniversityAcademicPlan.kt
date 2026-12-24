package com.studymaster.ai.data.catalog

data class PlannedUniversityCourse(
    val key: UniversityCourseKey,
    val title: String,
    val creditHours: Int,
    val prerequisiteCourseCodes: Set<String> = emptySet()
)

data class UniversityAcademicPlan(
    val institutionId: String,
    val college: String,
    val department: String,
    val program: String,
    val academicYear: String,
    val courses: List<PlannedUniversityCourse>
) {
    fun validationErrors(): List<String> {
        val errors = mutableListOf<String>()
        if (institutionId.isBlank() || college.isBlank() || department.isBlank() ||
            program.isBlank() || academicYear.isBlank()
        ) errors += "plan_identity_incomplete"
        if (courses.isEmpty()) errors += "plan_has_no_courses"
        if (courses.any {
                !it.key.isValid() || it.title.isBlank() || it.creditHours !in 1..12 ||
                    it.key.institutionId != institutionId || it.key.college != college ||
                    it.key.department != department || it.key.program != program ||
                    it.key.academicYear != academicYear
            }
        ) errors += "course_identity_mismatch"
        val codes = courses.map { it.key.courseCode }
        if (codes.any { it.isBlank() } || codes.distinct().size != codes.size)
            errors += "course_codes_invalid_or_duplicated"
        val codeSet = codes.toSet()
        if (courses.any { course ->
                course.key.courseCode in course.prerequisiteCourseCodes ||
                    !codeSet.containsAll(course.prerequisiteCourseCodes)
            }
        ) errors += "prerequisite_reference_invalid"
        if (hasPrerequisiteCycle()) errors += "prerequisite_cycle"
        return errors
    }

    fun availableCourses(completedCourseCodes: Set<String>): List<PlannedUniversityCourse> {
        require(validationErrors().isEmpty()) { "academic plan is invalid" }
        val known = courses.map { it.key.courseCode }.toSet()
        require(completedCourseCodes.all { it in known }) { "completed course is outside this plan" }
        return courses.filter { course ->
            course.key.courseCode !in completedCourseCodes &&
                completedCourseCodes.containsAll(course.prerequisiteCourseCodes)
        }
    }

    private fun hasPrerequisiteCycle(): Boolean {
        val prerequisites = courses.associate { it.key.courseCode to it.prerequisiteCourseCodes }
        val visiting = mutableSetOf<String>()
        val visited = mutableSetOf<String>()
        fun visit(code: String): Boolean {
            if (code in visiting) return true
            if (code in visited) return false
            visiting += code
            for (dependency in prerequisites[code].orEmpty()) {
                if (visit(dependency)) return true
            }
            visiting -= code
            visited += code
            return false
        }
        return prerequisites.keys.any(::visit)
    }
}
