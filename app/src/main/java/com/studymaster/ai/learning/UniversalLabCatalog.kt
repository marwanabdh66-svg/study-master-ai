package com.studymaster.ai.learning

enum class LabDomain {
    MATHEMATICS, PHYSICS, CHEMISTRY, BIOLOGY, MEDICINE, ENGINEERING,
    CYBERSECURITY, EARTH_SCIENCE, COMPUTER_SCIENCE, ASTRONOMY, GEOGRAPHY, ECONOMICS, GENERAL_SCIENCE
}

enum class LabCalculation {
    ADD, MULTIPLY, DIVIDE, DENSITY, OHMS_LAW, PERCENT, LEVERAGE_RATIO,
    GENETIC_PROBABILITY, DEFENSIVE_RISK_SCORE, SPEED, FORCE, KINETIC_ENERGY,
    TRIANGLE_AREA, PYTHAGOREAN_HYPOTENUSE, MOLARITY, RATE, PERCENT_CHANGE, HEART_RATE, CELL_TRANSPORT, MECHANICAL_POWER, ATOM_BALANCE, BRIDGE_SAFETY_FACTOR, ORBITAL_PERIOD, MAP_SCALE_DISTANCE, SIMPLE_INTEREST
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
                require(second > 0.0) { "load arm must be positive" }
                first / second
            }
            LabCalculation.GENETIC_PROBABILITY -> first * second / 100.0
            LabCalculation.DEFENSIVE_RISK_SCORE -> (first * 0.6 + second * 0.4).coerceIn(0.0, 100.0)
            LabCalculation.SPEED, LabCalculation.RATE -> {
                require(second > 0.0) { "time or denominator must be positive" }
                first / second
            }
            LabCalculation.FORCE -> first * second
            LabCalculation.KINETIC_ENERGY -> 0.5 * first * second * second
            LabCalculation.TRIANGLE_AREA -> first * second / 2.0
            LabCalculation.PYTHAGOREAN_HYPOTENUSE -> kotlin.math.sqrt(first * first + second * second)
            LabCalculation.MOLARITY -> {
                require(second > 0.0) { "solution volume must be positive" }
                first / second
            }
            LabCalculation.PERCENT_CHANGE -> {
                require(first > 0.0) { "baseline must be positive" }
                (second - first) / first * 100.0
            }
            LabCalculation.HEART_RATE -> {
                require(second > 0.0) { "measurement duration must be positive" }
                first / second * 60.0
            }
            LabCalculation.CELL_TRANSPORT -> first * second / 100.0
            LabCalculation.MECHANICAL_POWER -> first * second
            LabCalculation.ATOM_BALANCE -> first - second
            LabCalculation.MAP_SCALE_DISTANCE -> first * second / 100_000.0
            LabCalculation.SIMPLE_INTEREST -> first * second / 100.0
            LabCalculation.ORBITAL_PERIOD -> {
                require(second > 0.0) { "central mass must be positive" }
                kotlin.math.sqrt(first * first * first / second)
            }
            LabCalculation.BRIDGE_SAFETY_FACTOR -> {
                require(second > 0.0) { "applied load must be positive" }
                first / second
            }
        }
        require(value.isFinite()) { "result is not finite" }
        val unit = when (spec.calculation) {
            LabCalculation.OHMS_LAW -> "أمبير"
            LabCalculation.DENSITY -> "غ/سم³"
            LabCalculation.PERCENT, LabCalculation.GENETIC_PROBABILITY,
            LabCalculation.DEFENSIVE_RISK_SCORE, LabCalculation.PERCENT_CHANGE -> "%"
            LabCalculation.LEVERAGE_RATIO -> "نسبة"
            LabCalculation.DIVIDE -> if (spec.firstParameter.unit == spec.secondParameter.unit) "نسبة" else "${spec.firstParameter.unit}/${spec.secondParameter.unit}"
            LabCalculation.MULTIPLY -> if (spec.firstParameter.unit == spec.secondParameter.unit) "${spec.firstParameter.unit}²" else "${spec.firstParameter.unit}·${spec.secondParameter.unit}"
            LabCalculation.SPEED -> "${spec.firstParameter.unit}/${spec.secondParameter.unit}"
            LabCalculation.FORCE -> "نيوتن"
            LabCalculation.KINETIC_ENERGY -> "جول"
            LabCalculation.TRIANGLE_AREA -> "وحدة²"
            LabCalculation.PYTHAGOREAN_HYPOTENUSE -> "وحدة"
            LabCalculation.MOLARITY -> "مول/لتر"
            LabCalculation.RATE -> "${spec.firstParameter.unit}/${spec.secondParameter.unit}"
            LabCalculation.HEART_RATE -> "نبضة/دقيقة"
            LabCalculation.CELL_TRANSPORT -> "مؤشر انتقال افتراضي"
            LabCalculation.MECHANICAL_POWER -> "واط"
            LabCalculation.ATOM_BALANCE -> "ذرة فرق"
            LabCalculation.BRIDGE_SAFETY_FACTOR -> "معامل أمان افتراضي"
            LabCalculation.ORBITAL_PERIOD -> "سنة افتراضية"
            LabCalculation.MAP_SCALE_DISTANCE -> "كم افتراضي"
            LabCalculation.SIMPLE_INTEREST -> "عائد سنوي افتراضي"
            else -> "قيمة"
        }
        val explanation = if (spec.calculation == LabCalculation.ATOM_BALANCE) {
            if (value == 0.0) "النموذج متوازن: عدد الذرات متساوٍ في الجانبين."
            else "يوجد فرق مقداره ${kotlin.math.abs(value).toInt()} ذرة بين الجانبين؛ راجع معاملات المعادلة."
        } else "${spec.formula} = ${"%.3f".format(java.util.Locale.US, value)} $unit"
        return LabResult(value, unit, explanation)
    }
}

/**
 * Starter catalog of safe, adjustable experiment templates. Each template is a reusable
 * simulation primitive, not evidence that every textbook object has already been authored.
 */
object UniversalLabCatalog {
    val experiments: List<LabExperimentSpec> = listOf(
        spec("math-area", LabDomain.MATHEMATICS, "مختبر المساحة", "اكتشف أثر تغيير الطول والعرض على مساحة الشكل.", "مستطيل", "الطول", 1f, 20f, 5f, "سم", "العرض", 1f, 20f, 3f, "سم", LabCalculation.MULTIPLY, "المساحة = الطول × العرض", "تجربة حسابية افتراضية."),
        spec("math-functions", LabDomain.MATHEMATICS, "مختبر الدوال الرياضية", "غيّر قيمة المدخل ومعامل الميل واستكشف قيمة الدالة الخطية.", "تمثيل دالة خطية افتراضي", "قيمة المدخل", -20f, 20f, 3f, "س", "معامل الميل", -10f, 10f, 2f, "م", LabCalculation.MULTIPLY, "قيمة الجزء المتغير = معامل الميل × قيمة المدخل", "محاكاة رياضية افتراضية؛ لا تمثل قياساً واقعياً."),
        spec("math-triangle", LabDomain.MATHEMATICS, "مختبر مساحة المثلث", "غيّر القاعدة والارتفاع ولاحظ تغير المساحة.", "مثلث", "القاعدة", 1f, 30f, 8f, "سم", "الارتفاع", 1f, 30f, 5f, "سم", LabCalculation.TRIANGLE_AREA, "المساحة = القاعدة × الارتفاع ÷ 2", "رسم وقياس افتراضيان."),
        spec("math-pythagoras", LabDomain.MATHEMATICS, "مختبر فيثاغورس", "غيّر ضلعي القائمة واستكشف طول الوتر.", "مثلث قائم", "الضلع الأول", 1f, 20f, 3f, "وحدة", "الضلع الثاني", 1f, 20f, 4f, "وحدة", LabCalculation.PYTHAGOREAN_HYPOTENUSE, "الوتر = √(الضلع الأول² + الضلع الثاني²)", "نموذج هندسي افتراضي."),
        spec("physics-ohm", LabDomain.PHYSICS, "مختبر قانون أوم", "غيّر الجهد والمقاومة ولاحظ تغير التيار.", "دائرة كهربائية افتراضية", "الجهد", 1f, 24f, 12f, "فولت", "المقاومة", 1f, 100f, 6f, "أوم", LabCalculation.OHMS_LAW, "التيار = الجهد ÷ المقاومة", "محاكاة منخفضة الجهد داخل التطبيق؛ لا توصل أجهزة حقيقية."),
        spec("physics-speed", LabDomain.PHYSICS, "مختبر السرعة", "غيّر المسافة والزمن ولاحظ أثرهما على السرعة.", "حركة جسم افتراضي", "المسافة", 1f, 500f, 100f, "متر", "الزمن", 1f, 120f, 10f, "ثانية", LabCalculation.SPEED, "السرعة = المسافة ÷ الزمن", "محاكاة حركة افتراضية."),
        spec("physics-force", LabDomain.PHYSICS, "مختبر القوة", "استكشف أثر الكتلة والتسارع على القوة.", "عربة افتراضية", "الكتلة", 0.5f, 100f, 5f, "كغ", "التسارع", 0.1f, 20f, 2f, "م/ث²", LabCalculation.FORCE, "القوة = الكتلة × التسارع", "محاكاة ميكانيكية؛ لا تختبر أحمالاً حقيقية."),
        spec("physics-energy", LabDomain.PHYSICS, "مختبر الطاقة الحركية", "لاحظ كيف تتغير الطاقة مع الكتلة والسرعة.", "جسم متحرك افتراضي", "الكتلة", 0.5f, 100f, 2f, "كغ", "السرعة", 0.1f, 30f, 4f, "م/ث", LabCalculation.KINETIC_ENERGY, "الطاقة = ½ × الكتلة × السرعة²", "محاكاة حسابية افتراضية."),
        spec("chemistry-reaction", LabDomain.CHEMISTRY, "مختبر اتزان الذرات في التفاعل", "قارن عدد الذرات في جانبي معادلة افتراضية للتحقق من حفظ الذرات.", "معادلة كيميائية افتراضية", "ذرات المتفاعلات", 1f, 100f, 12f, "ذرة", "ذرات النواتج", 1f, 100f, 12f, "ذرة", LabCalculation.ATOM_BALANCE, "فرق الذرات = ذرات المتفاعلات − ذرات النواتج", "موازنة رمزية افتراضية؛ لا تخلط أو تحضر مواد كيميائية فعلية."),
        spec("chemistry-density", LabDomain.CHEMISTRY, "مختبر الكثافة", "قارن الكتلة والحجم وتأثيرهما على الكثافة.", "عينة افتراضية", "الكتلة", 1f, 500f, 18f, "غ", "الحجم", 1f, 250f, 6f, "سم³", LabCalculation.DENSITY, "الكثافة = الكتلة ÷ الحجم", "محاكاة حسابية؛ لا تخلط مواد حقيقية."),
        spec("chemistry-molarity", LabDomain.CHEMISTRY, "مختبر التركيز المولاري", "غيّر كمية المادة وحجم المحلول الافتراضي.", "محلول افتراضي", "كمية المادة", 0.1f, 5f, 1f, "مول", "حجم المحلول", 0.1f, 10f, 2f, "لتر", LabCalculation.MOLARITY, "التركيز المولاري = عدد المولات ÷ حجم المحلول", "محاكاة تعليمية؛ لا تحضّر محاليل فعلية اعتماداً عليها."),
        spec("biology-cell", LabDomain.BIOLOGY, "مختبر انتقال المواد عبر غشاء الخلية", "غيّر فرق التركيز ونفاذية الغشاء لاستكشاف انتقال افتراضي مبسط.", "غشاء خلية افتراضي", "فرق التركيز", 0f, 100f, 60f, "%", "نفاذية الغشاء", 0f, 100f, 50f, "%", LabCalculation.CELL_TRANSPORT, "مؤشر الانتقال = فرق التركيز × النفاذية ÷ 100", "نموذج تعليمي مبسط للانتشار وليس محاكاة خلوية حيوية كاملة."),
        spec("biology-genetics", LabDomain.BIOLOGY, "مختبر الوراثة", "استكشف النسب الاحتمالية المبسطة للصفات.", "نموذج وراثي افتراضي", "احتمال الأليل الأول", 0f, 100f, 50f, "%", "احتمال الأليل الثاني", 0f, 100f, 50f, "%", LabCalculation.GENETIC_PROBABILITY, "نموذج احتمالي مبسط = النسبة الأولى × الثانية ÷ 100", "نموذج تعليمي مبسط لا يتنبأ بصفات شخص حقيقي."),
        spec("biology-growth", LabDomain.BIOLOGY, "مختبر تغير الجماعة الحيوية", "قارن حجم جماعة افتراضية قبل التغير وبعده.", "جماعة حيوية افتراضية", "الحجم الأول", 1f, 10000f, 100f, "فرد", "الحجم الثاني", 1f, 10000f, 125f, "فرد", LabCalculation.PERCENT_CHANGE, "نسبة التغير = (القيمة الجديدة − القديمة) ÷ القديمة × 100", "بيانات افتراضية وليست توقعاً بيولوجياً حقيقياً."),
        spec("medicine-heart-rate", LabDomain.MEDICINE, "مختبر معدل نبض افتراضي", "احسب معدل نبض اصطناعي من عدد النبضات ومدة القياس.", "قلب افتراضي تعليمي", "عدد النبضات", 1f, 200f, 20f, "نبضة", "مدة القياس", 1f, 60f, 15f, "ثانية", LabCalculation.HEART_RATE, "معدل النبض = عدد النبضات ÷ الزمن × 60", "بيانات اصطناعية للتعلم فقط؛ لا تستخدم للقياس الطبي أو التشخيص أو العلاج."),
        spec("medicine-vitals", LabDomain.MEDICINE, "مختبر معدل التدفق الافتراضي", "تدرّب على حساب معدل تدفق تعليمي ببيانات اصطناعية.", "نموذج تدفق تعليمي افتراضي", "حجم سائل افتراضي", 10f, 1000f, 120f, "مل", "الزمن", 1f, 60f, 10f, "دقيقة", LabCalculation.RATE, "المعدل = الحجم ÷ الزمن", "بيانات اصطناعية للتعلم فقط؛ ليست جرعة أو تشخيصاً أو توصية علاجية."),
        spec("engineering-bridge", LabDomain.ENGINEERING, "مختبر أمان الجسر الافتراضي", "قارن سعة تحمل افتراضية بحمل مطبق لفهم معامل الأمان.", "جسر تعليمي افتراضي", "سعة التحمل", 1f, 10000f, 500f, "كيلونيوتن", "الحمل المطبق", 1f, 10000f, 250f, "كيلونيوتن", LabCalculation.BRIDGE_SAFETY_FACTOR, "معامل الأمان = سعة التحمل ÷ الحمل المطبق", "محاكاة هندسية مبسطة؛ لا تستخدم لتصميم أو اعتماد منشآت حقيقية."),
        spec("engineering-motor", LabDomain.ENGINEERING, "مختبر المحرك الافتراضي", "استكشف أثر عزم الدوران والسرعة الزاوية على القدرة الميكانيكية.", "محرك تعليمي افتراضي", "عزم الدوران", 0.1f, 100f, 12f, "نيوتن·متر", "السرعة الزاوية", 1f, 1000f, 50f, "راديان/ث", LabCalculation.MECHANICAL_POWER, "القدرة = العزم × السرعة الزاوية", "محاكاة تعليمية؛ لا توصل محركاً أو آلة حقيقية."),
        spec("engineering-lever", LabDomain.ENGINEERING, "مختبر الرافعة", "غيّر ذراع القوة والحمل لفهم النسبة الميكانيكية.", "رافعة افتراضية", "ذراع القوة", 1f, 100f, 40f, "سم", "ذراع الحمل", 1f, 100f, 10f, "سم", LabCalculation.LEVERAGE_RATIO, "النسبة = ذراع القوة ÷ ذراع الحمل", "محاكاة آمنة؛ لا تختبر أحمالاً حقيقية."),
        spec("engineering-gears", LabDomain.ENGINEERING, "مختبر التروس", "قارن عدد أسنان ترسين لفهم نسبة النقل.", "مجموعة تروس افتراضية", "أسنان الترس القائد", 4f, 120f, 20f, "سن", "أسنان الترس التابع", 4f, 120f, 40f, "سن", LabCalculation.DIVIDE, "نسبة السرعة = أسنان القائد ÷ أسنان التابع", "نموذج افتراضي؛ لا توصل آلات حقيقية."),
        spec("economics-simple-interest", LabDomain.ECONOMICS, "مختبر الفائدة البسيطة", "غيّر رأس المال ومعدل الفائدة لاستكشاف العائد السنوي الافتراضي.", "نموذج ادخار تعليمي", "رأس المال", 10f, 100_000f, 1000f, "وحدة نقدية", "معدل الفائدة", 0f, 100f, 5f, "%", LabCalculation.SIMPLE_INTEREST, "العائد السنوي = رأس المال × معدل الفائدة ÷ 100", "محاكاة تعليمية حسابية وليست عرضاً مالياً أو توصية استثمارية."),
        spec("geography-map-scale", LabDomain.GEOGRAPHY, "مختبر مقياس الخريطة", "حوّل المسافة المقاسة على خريطة إلى مسافة أرضية باستخدام مقياس الرسم.", "خريطة تعليمية افتراضية", "المسافة على الخريطة", 0.1f, 100f, 5f, "سم", "مقام مقياس الرسم", 1000f, 10_000_000f, 100_000f, "مقام", LabCalculation.MAP_SCALE_DISTANCE, "المسافة الحقيقية بالكيلومتر = المسافة على الخريطة × المقام ÷ 100000", "حساب تعليمي تقريبي؛ لا يستخدم للملاحة أو المسح الميداني."),
        spec("astronomy-orbit", LabDomain.ASTRONOMY, "مختبر المدار الكوكبي", "استكشف العلاقة المبسطة بين نصف المحور الأكبر وكتلة النجم وزمن الدورة.", "كوكب افتراضي", "نصف المحور الأكبر", 0.1f, 20f, 1f, "وحدة فلكية", "كتلة النجم", 0.1f, 20f, 1f, "كتلة شمسية", LabCalculation.ORBITAL_PERIOD, "الزمن = √(نصف المحور الأكبر³ ÷ كتلة النجم)", "نموذج مبسط لقانون كبلر وليس تنبؤاً فلكياً دقيقاً."),
        spec("computer-algorithm", LabDomain.COMPUTER_SCIENCE, "مختبر تعقيد الخوارزمية", "غيّر حجم البيانات وقارن عدد العمليات التقريبي في نموذج تربيعي.", "خوارزمية فرز افتراضية", "عدد العناصر", 1f, 100f, 10f, "عنصر", "عمليات لكل زوج", 1f, 100f, 10f, "عملية", LabCalculation.MULTIPLY, "العمليات التقريبية = عدد العناصر × العمليات لكل زوج", "نموذج تعليمي مبسط للتعقيد وليس قياساً لأداء جهاز حقيقي."),
        spec("cyber-risk", LabDomain.CYBERSECURITY, "مختبر الدفاع السيبراني", "قيّم مؤشرات خطر افتراضية وتعلم ترتيب أولويات الحماية.", "شبكة تدريب معزولة", "مؤشر التعرض", 0f, 100f, 70f, "%", "مؤشر ضعف الحماية", 0f, 100f, 40f, "%", LabCalculation.DEFENSIVE_RISK_SCORE, "مؤشر تدريبي = 60% من التعرض + 40% من ضعف الحماية", "بيئة افتراضية دفاعية فقط؛ لا اتصال بأهداف أو شبكات حقيقية."),
        spec("earth-rainfall", LabDomain.EARTH_SCIENCE, "مختبر معدل الهطول", "قارن كمية الهطول الافتراضية بالمدة الزمنية.", "محطة رصد افتراضية", "كمية الهطول", 0f, 500f, 80f, "ملم", "المدة", 1f, 120f, 10f, "ساعة", LabCalculation.RATE, "معدل الهطول = كمية الهطول ÷ المدة", "بيانات محاكاة وليست قياسات طقس حية."),
        spec("general-scientific-method", LabDomain.GENERAL_SCIENCE, "مختبر المنهج العلمي", "غيّر متغيرين افتراضيين ولاحظ أثرهما على النتيجة قبل صياغة الفرضية.", "تجربة علمية افتراضية", "المتغير الأول", 0f, 100f, 40f, "وحدة", "معامل التأثير", 0f, 100f, 50f, "%", LabCalculation.PERCENT, "الأثر النسبي = المتغير الأول × معامل التأثير ÷ 100", "بيانات محاكاة تعليمية.")
    )

    fun forDomain(domain: LabDomain): List<LabExperimentSpec> = experiments.filter { it.domain == domain }

    fun resolveDomain(subjectOrTopic: String): LabDomain {
        val value = subjectOrTopic.lowercase()
        return when {
            listOf("رياض", "math", "هندسة تحليلية").any { keyword -> value.contains(keyword) } -> LabDomain.MATHEMATICS
            listOf("هندس", "engineering", "محرك", "جسر", "آلة", "ميكانيك").any { keyword -> value.contains(keyword) } -> LabDomain.ENGINEERING
            listOf("فيزياء", "physics", "كهرب").any { keyword -> value.contains(keyword) } -> LabDomain.PHYSICS
            listOf("كيمياء", "chem", "تفاعل", "ذرة").any { keyword -> value.contains(keyword) } -> LabDomain.CHEMISTRY
            listOf("أحياء", "احياء", "biology", "وراث", "خلية").any { keyword -> value.contains(keyword) } -> LabDomain.BIOLOGY
            listOf("طب", "medicine", "تشريح", "جسم", "صحة").any { keyword -> value.contains(keyword) } -> LabDomain.MEDICINE
            listOf("حاسوب", "كمبيوتر", "برمجة", "خوارزم", "computer", "programming", "algorithm").any { keyword -> value.contains(keyword) } -> LabDomain.COMPUTER_SCIENCE
            listOf("فلك", "فضاء", "كوكب", "مدار", "astronomy", "orbit", "planet").any { keyword -> value.contains(keyword) } -> LabDomain.ASTRONOMY
            listOf("جغرافيا", "خريطة", "مقياس رسم", "geography", "map scale").any { keyword -> value.contains(keyword) } -> LabDomain.GEOGRAPHY
            listOf("اقتصاد", "فائدة", "ادخار", "مصرف", "economics", "interest", "savings").any { keyword -> value.contains(keyword) } -> LabDomain.ECONOMICS
            listOf("أمن", "امن", "cyber", "سيبر", "شبكة").any { keyword -> value.contains(keyword) } -> LabDomain.CYBERSECURITY
            listOf("أرض", "ارض", "جيولوج", "بيئة", "جغراف").any { keyword -> value.contains(keyword) } -> LabDomain.EARTH_SCIENCE
            else -> LabDomain.GENERAL_SCIENCE
        }
    }

    fun forTopic(subjectOrTopic: String): List<LabExperimentSpec> =
        forDomain(resolveDomain(subjectOrTopic))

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
