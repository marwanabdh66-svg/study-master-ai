package com.studymaster.ai.learning

enum class LabDomain {
    MATHEMATICS, PHYSICS, CHEMISTRY, BIOLOGY, MEDICINE, ENGINEERING,
    CYBERSECURITY, EARTH_SCIENCE, GENERAL_SCIENCE
}

enum class LabCalculation {
    ADD, MULTIPLY, DIVIDE, DENSITY, OHMS_LAW, PERCENT, LEVERAGE_RATIO,
    GENETIC_PROBABILITY, DEFENSIVE_RISK_SCORE
}

data class LabParameter(
    val label: String,
    val minimum: Float,
    val maximum: Float,
    val initial: Float,
    val unit: String
) {
    fun isValid(): Boolean = label.isNotBlank() && label.length <= 100 &&
        minimum.isFinite() && maximum.isFinite() && initial.isFinite() &&
        minimum < maximum && initial in minimum..maximum && unit.length <= 30
}

data class LabExperimentSpec(
    val id: String,
    val domain: LabDomain,
    val title: String,
    val learningGoal: String,
    val objectName: String,
    val firstParameter: LabParameter,
    val secondParameter: LabParameter,
    val calculation: LabCalculation,
    val formula: String,
    val safetyNote: String
) {
    fun isValid(): Boolean =
        id.matches(Regex("[a-z0-9-]{3,80}")) && title.isNotBlank() && title.length <= 160 &&
            learningGoal.isNotBlank() && learningGoal.length <= 500 &&
            objectName.isNotBlank() && objectName.length <= 120 &&
            firstParameter.isValid() && secondParameter.isValid() &&
            formula.isNotBlank() && formula.length <= 160 &&
            safetyNote.isNotBlank() && safetyNote.length <= 500
}

data class LabResult(val value: Double, val label: String, val explanation: String) {
    fun isValid(): Boolean = value.isFinite() && label.isNotBlank() && explanation.isNotBlank()
}

object UniversalLabEngine {
    fun evaluate(spec: LabExperimentSpec, first: Double, second: Double): LabResult {
        require(spec.isValid()) { "invalid experiment specification" }
        require(first.isFinite() && second.isFinite()) { "inputs must be finite" }
        require(first in spec.firstParameter.minimum.toDouble()..spec.firstParameter.maximum.toDouble())
        require(second in spec.secondParameter.minimum.toDouble()..spec.secondParameter.maximum.toDouble())
        val value = when (spec.calculation) {
            LabCalculation.ADD -> first + second
            LabCalculation.MULTIPLY -> first * second
            LabCalculation.DIVIDE -> {
                require(second != 0.0) { "division by zero" }
                first / second
            }
            LabCalculation.DENSITY -> {
                require(second > 0.0) { "volume must be positive" }
                first / second
            }
            LabCalculation.OHMS_LAW -> {
                require(second > 0.0) { "resistance must be positive" }
                first / second
            }
            LabCalculation.PERCENT -> first * second / 100.0
            LabCalculation.LEVERAGE_RATIO -> {
                require(second > 0.0) { "load must be positive" }
                first / second
            }
            LabCalculation.GENETIC_PROBABILITY -> first * second / 100.0
            LabCalculation.DEFENSIVE_RISK_SCORE -> (first * 0.6 + second * 0.4).coerceIn(0.0, 100.0)
        }
        require(value.isFinite()) { "result is not finite" }
        val unit = when (spec.calculation) {
            LabCalculation.OHMS_LAW -> "أمبير"
            LabCalculation.DENSITY -> "غ/سم³"
            LabCalculation.PERCENT, LabCalculation.GENETIC_PROBABILITY,
            LabCalculation.DEFENSIVE_RISK_SCORE -> "%"
            LabCalculation.LEVERAGE_RATIO -> "نسبة"
            else -> "قيمة"
        }
        return LabResult(value, unit, "${spec.formula} = ${"%.3f".format(java.util.Locale.US, value)} $unit")
    }
}

/**
 * Starter catalog of safe, adjustable experiments. Book objects should resolve to a
 * specific experiment asset over time; these are reusable domain templates, not a claim
 * that every textbook object already has a complete simulation.
 */
object UniversalLabCatalog {
    val experiments: List<LabExperimentSpec> = listOf(
        spec("math-area", LabDomain.MATHEMATICS, "مختبر المساحة", "اكتشف أثر تغيير الطول والعرض على مساحة الشكل.", "مستطيل", "الطول", 1f, 20f, 5f, "سم", "العرض", 1f, 20f, 3f, "سم", LabCalculation.MULTIPLY, "المساحة = الطول × العرض", "تجربة حسابية افتراضية."),
        spec("physics-ohm", LabDomain.PHYSICS, "مختبر قانون أوم", "غيّر الجهد والمقاومة ولاحظ تغير التيار.", "دائرة كهربائية افتراضية", "الجهد", 1f, 24f, 12f, "فولت", "المقاومة", 1f, 100f, 6f, "أوم", LabCalculation.OHMS_LAW, "التيار = الجهد ÷ المقاومة", "محاكاة منخفضة الجهد داخل التطبيق؛ لا توصل أجهزة حقيقية."),
        spec("chemistry-density", LabDomain.CHEMISTRY, "مختبر الكثافة", "قارن الكتلة والحجم وتأثيرهما على الكثافة.", "عينة افتراضية", "الكتلة", 1f, 500f, 18f, "غ", "الحجم", 1f, 250f, 6f, "سم³", LabCalculation.DENSITY, "الكثافة = الكتلة ÷ الحجم", "محاكاة حسابية؛ لا تخلط مواد حقيقية."),
        spec("biology-genetics", LabDomain.BIOLOGY, "مختبر الوراثة", "استكشف النسب الاحتمالية المبسطة للصفات.", "نموذج وراثي افتراضي", "احتمال الأليل الأول", 0f, 100f, 50f, "%", "احتمال الأليل الثاني", 0f, 100f, 50f, "%", LabCalculation.GENETIC_PROBABILITY, "نموذج احتمالي مبسط = النسبة الأولى × الثانية ÷ 100", "نموذج تعليمي مبسط لا يتنبأ بصفات شخص حقيقي."),
        spec("medicine-vitals", LabDomain.MEDICINE, "مختبر المؤشرات الحيوية", "تدرّب على قراءة مؤشرات افتراضية ومقارنة النسب.", "حالة تدريب افتراضية", "المؤشر الأول", 0f, 100f, 72f, "وحدة", "المؤشر الثاني", 0f, 100f, 88f, "وحدة", LabCalculation.PERCENT, "مقارنة نسبية = المؤشر الأول × المؤشر الثاني ÷ 100", "بيانات اصطناعية للتعلم فقط؛ ليست تشخيصاً أو توصية علاجية."),
        spec("engineering-lever", LabDomain.ENGINEERING, "مختبر الرافعة", "غيّر ذراع القوة والحمل لفهم النسبة الميكانيكية.", "رافعة افتراضية", "ذراع القوة", 1f, 100f, 40f, "سم", "ذراع الحمل", 1f, 100f, 10f, "سم", LabCalculation.LEVERAGE_RATIO, "النسبة = ذراع القوة ÷ ذراع الحمل", "محاكاة آمنة؛ لا تختبر أحمالاً حقيقية."),
        spec("cyber-risk", LabDomain.CYBERSECURITY, "مختبر الدفاع السيبراني", "قيّم مؤشرات خطر افتراضية وتعلم ترتيب أولويات الحماية.", "شبكة تدريب معزولة", "مؤشر التعرض", 0f, 100f, 70f, "%", "مؤشر ضعف الحماية", 0f, 100f, 40f, "%", LabCalculation.DEFENSIVE_RISK_SCORE, "مؤشر تدريبي = 60% من التعرض + 40% من ضعف الحماية", "بيئة افتراضية دفاعية فقط؛ لا اتصال بأهداف أو شبكات حقيقية."),
        spec("earth-rainfall", LabDomain.EARTH_SCIENCE, "مختبر علوم الأرض", "قارن كميات افتراضية لفهم التغيرات البيئية.", "محطة رصد افتراضية", "كمية الهطول", 0f, 500f, 80f, "ملم", "مساحة القياس", 1f, 100f, 10f, "م²", LabCalculation.DIVIDE, "معدل الهطول النسبي = الكمية ÷ مساحة القياس", "بيانات محاكاة وليست قياسات طقس حية.")
,
        spec("general-scientific-method", LabDomain.GENERAL_SCIENCE, "مختبر المنهج العلمي", "غيّر متغيرين افتراضيين ولاحظ أثرهما على النتيجة قبل صياغة الفرضية.", "تجربة علمية افتراضية", "المتغير الأول", 0f, 100f, 40f, "وحدة", "معامل التأثير", 0f, 100f, 50f, "%", LabCalculation.PERCENT, "الأثر النسبي = المتغير الأول × معامل التأثير ÷ 100", "بيانات محاكاة تعليمية.")
    )

    fun forDomain(domain: LabDomain): List<LabExperimentSpec> = experiments.filter { it.domain == domain }

    fun resolveDomain(subjectOrTopic: String): LabDomain {
        val value = subjectOrTopic.lowercase()
        return when {
            listOf("رياض", "math", "هندسة تحليلية").any { keyword -> value.contains(keyword) } -> LabDomain.MATHEMATICS
            listOf("فيزياء", "physics", "كهرب", "ميكانيك").any { keyword -> value.contains(keyword) } -> LabDomain.PHYSICS
            listOf("كيمياء", "chem", "تفاعل", "ذرة").any { keyword -> value.contains(keyword) } -> LabDomain.CHEMISTRY
            listOf("أحياء", "احياء", "biology", "وراث", "خلية").any { keyword -> value.contains(keyword) } -> LabDomain.BIOLOGY
            listOf("طب", "medicine", "تشريح", "جسم", "صحة").any { keyword -> value.contains(keyword) } -> LabDomain.MEDICINE
            listOf("هندس", "engineering", "محرك", "جسر", "آلة").any { keyword -> value.contains(keyword) } -> LabDomain.ENGINEERING
            listOf("أمن", "امن", "cyber", "سيبر", "شبكة").any { keyword -> value.contains(keyword) } -> LabDomain.CYBERSECURITY
            listOf("أرض", "ارض", "جيولوج", "بيئة", "جغراف").any { keyword -> value.contains(keyword) } -> LabDomain.EARTH_SCIENCE
            else -> LabDomain.GENERAL_SCIENCE
        }
    }

    fun forTopic(subjectOrTopic: String): List<LabExperimentSpec> {
        val domain = resolveDomain(subjectOrTopic)
        return forDomain(domain).ifEmpty { experiments.filter { it.domain == LabDomain.PHYSICS || it.domain == LabDomain.MATHEMATICS } }
    }

    private fun spec(
        id: String, domain: LabDomain, title: String, goal: String, objectName: String,
        firstLabel: String, firstMin: Float, firstMax: Float, firstInitial: Float, firstUnit: String,
        secondLabel: String, secondMin: Float, secondMax: Float, secondInitial: Float, secondUnit: String,
        calculation: LabCalculation, formula: String, safety: String
    ) = LabExperimentSpec(
        id, domain, title, goal, objectName,
        LabParameter(firstLabel, firstMin, firstMax, firstInitial, firstUnit),
        LabParameter(secondLabel, secondMin, secondMax, secondInitial, secondUnit),
        calculation, formula, safety
    )
}
