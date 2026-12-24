package com.studymaster.ai.learning

data class BookSpecializedLabSpec(
    val id: String,
    val domain: LabDomain,
    val safetyClass: BookLabSafetyClass
) {
    fun isValid(): Boolean = id.matches(Regex("[a-z0-9-]{3,80}"))
}

object BookSpecializedLabCatalog {
    val specs = listOf(
        BookSpecializedLabSpec("math-functions", LabDomain.MATHEMATICS, BookLabSafetyClass.LOW_RISK_SIMULATION)
    )
}
