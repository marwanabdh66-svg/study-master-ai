package com.studymaster.ai.learning

/**
 * Book-embedded lab registry.
 *
 * Every verified universal experiment is registered here with the safety class
 * required by the book publication gate. A book object is not publishable just
 * because a similarly named experiment exists: its binding must still match
 * the object's domain and safety requirements.
 */
data class BookSpecializedLabSpec(
    val id: String,
    val domain: LabDomain,
    val safetyClass: BookLabSafetyClass
) {
    fun isValid(): Boolean = id.matches(Regex("[a-z0-9-]{3,80}"))
}

object BookSpecializedLabCatalog {
    private fun safetyFor(domain: LabDomain): BookLabSafetyClass = when (domain) {
        LabDomain.MEDICINE -> BookLabSafetyClass.CLINICAL_EDUCATION_ONLY
        LabDomain.CYBERSECURITY -> BookLabSafetyClass.DEFENSIVE_SANDBOX
        LabDomain.CHEMISTRY -> BookLabSafetyClass.EDUCATIONAL_ONLY
        else -> BookLabSafetyClass.LOW_RISK_SIMULATION
    }

    /** Derived from the actual universal catalog to prevent stale hand-maintained IDs. */
    val specs: List<BookSpecializedLabSpec> = UniversalLabCatalog.experiments
        .map { experiment ->
            BookSpecializedLabSpec(
                id = experiment.id,
                domain = experiment.domain,
                safetyClass = safetyFor(experiment.domain)
            )
        }
        .distinctBy(BookSpecializedLabSpec::id)
}
