package com.studymaster.ai.learning

/**
 * Conservative automatic binding for recognizable book objects.
 * Unknown or ambiguous objects stay unpublished until an educator maps them explicitly.
 */
object BookLabBindingResolver {
    fun resolve(item: BookLearningObject): BookLabBinding? {
        if (!item.isValid()) return null
        val title = item.displayName.lowercase()
        val experimentId = when (item.domain) {
            LabDomain.MATHEMATICS -> when {
                title.containsAny("دالة", "دوال", "رسم بياني", "graph", "function") -> "math-functions"
                title.containsAny("فيثاغورس", "وتر", "pythagoras") -> "math-pythagoras"
                title.containsAny("مثلث", "triangle") -> "math-triangle"
                title.containsAny("مساحة", "مستطيل", "area", "rectangle") -> "math-area"
                else -> null
            }
            LabDomain.PHYSICS -> when {
                title.containsAny("كهرب", "دائرة", "أوم", "ohm", "circuit") -> "physics-ohm"
                title.containsAny("سرعة", "حركة", "speed", "motion") -> "physics-speed"
                title.containsAny("قوة", "تسارع", "force") -> "physics-force"
                title.containsAny("طاقة", "energy") -> "physics-energy"
                else -> null
            }
            LabDomain.CHEMISTRY -> when {
                title.containsAny("تفاعل", "معادلة", "ذرات", "reaction", "equation") -> "chemistry-reaction"
                title.containsAny("كثافة", "density") -> "chemistry-density"
                title.containsAny("تركيز", "مولاري", "molarity") -> "chemistry-molarity"
                else -> null
            }
            LabDomain.BIOLOGY -> when {
                title.containsAny("خلية", "غشاء", "cell", "membrane") -> "biology-cell"
                title.containsAny("وراث", "جين", "genetic", "dna") -> "biology-genetics"
                title.containsAny("جماعة", "نمو", "population", "growth") -> "biology-growth"
                else -> null
            }
            LabDomain.MEDICINE -> when {
                title.containsAny("قلب", "نبض", "heart", "pulse") -> "medicine-heart-rate"
                title.containsAny("تدفق", "معدل", "flow rate") -> "medicine-vitals"
                else -> null
            }
            LabDomain.ENGINEERING -> when {
                title.containsAny("جسر", "bridge") -> "engineering-bridge"
                title.containsAny("محرك", "motor", "موتور") -> "engineering-motor"
                title.containsAny("رافعة", "lever") -> "engineering-lever"
                title.containsAny("ترس", "تروس", "gear") -> "engineering-gears"
                else -> null
            }
            LabDomain.ECONOMICS -> when {
                title.containsAny("فائدة", "ادخار", "interest", "savings") -> "economics-simple-interest"
                else -> null
            }
            LabDomain.GEOGRAPHY -> when {
                title.containsAny("خريطة", "مقياس رسم", "map", "scale") -> "geography-map-scale"
                else -> null
            }
            LabDomain.ASTRONOMY -> when {
                title.containsAny("مدار", "كوكب", "فلك", "orbit", "planet") -> "astronomy-orbit"
                else -> null
            }
            LabDomain.COMPUTER_SCIENCE -> when {
                title.containsAny("خوارزم", "فرز", "ترتيب", "algorithm", "sort") -> "computer-algorithm"
                else -> null
            }
            LabDomain.CYBERSECURITY -> when {
                title.containsAny("مخاطر", "حماية", "دفاع", "risk", "defense") -> "cyber-risk"
                else -> null
            }
            LabDomain.EARTH_SCIENCE -> when {
                title.containsAny("هطول", "أمطار", "rainfall") -> "earth-rainfall"
                else -> null
            }
            LabDomain.GENERAL_SCIENCE -> when {
                title.containsAny("فرضية", "منهج علمي", "خطوات البحث", "متغير مستقل", "متغير تابع",
                    "scientific method", "hypothesis", "independent variable", "dependent variable") ->
                    "general-scientific-method"
                else -> null
            }
        } ?: return null
        val modes = when {
            experimentId == "physics-ohm" -> setOf(
                BookLabInteractionMode.ADJUST_PARAMETERS,
                BookLabInteractionMode.CONNECT_COMPONENTS,
                BookLabInteractionMode.DISCONNECT_COMPONENTS,
                BookLabInteractionMode.OBSERVE_SIMULATION,
                BookLabInteractionMode.MEASURE_AND_COMPARE
            )
            item.domain == LabDomain.MEDICINE -> setOf(BookLabInteractionMode.ADJUST_PARAMETERS, BookLabInteractionMode.OBSERVE_SIMULATION)
            item.domain == LabDomain.CYBERSECURITY -> setOf(BookLabInteractionMode.ADJUST_PARAMETERS, BookLabInteractionMode.DEFENSIVE_SANDBOX)
            item.domain == LabDomain.MATHEMATICS -> setOf(BookLabInteractionMode.ADJUST_PARAMETERS, BookLabInteractionMode.MEASURE_AND_COMPARE)
            else -> setOf(BookLabInteractionMode.ADJUST_PARAMETERS, BookLabInteractionMode.OBSERVE_SIMULATION)
        }
        val safety = when (item.domain) {
            LabDomain.MEDICINE -> BookLabSafetyClass.CLINICAL_EDUCATION_ONLY
            LabDomain.CYBERSECURITY -> BookLabSafetyClass.DEFENSIVE_SANDBOX
            LabDomain.CHEMISTRY -> BookLabSafetyClass.EDUCATIONAL_ONLY
            else -> BookLabSafetyClass.LOW_RISK_SIMULATION
        }
        return BookLabBinding(item.objectId, experimentId, modes, safety)
    }

    private fun String.containsAny(vararg values: String): Boolean =
        values.any { contains(it) }
}
