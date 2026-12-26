package com.studymaster.ai.learning

enum class CompanionDialogueTopic {
    MOTIVATION, FOCUS, STUDY_PLAN, CELEBRATION, REVIEW_MISTAKES, REST_BREAK
}

object CompanionDialogue {
    fun reply(
        topic: CompanionDialogueTopic,
        studentName: String,
        completedTasks: Int,
        dailyStreak: Int
    ): String {
        val name = studentName.filterNot(Char::isISOControl).trim().take(40).ifBlank { "صديقي" }
        val tasks = completedTasks.coerceAtLeast(0)
        val streak = dailyStreak.coerceAtLeast(0)
        return when (topic) {
            CompanionDialogueTopic.MOTIVATION ->
                if (tasks > 0) "يا $name، أنجزت $tasks مهمة حتى الآن. لا تقلل من قيمة تقدمك؛ خطوة أخرى اليوم تصنع فرقاً!"
                else "يا $name، لا تنتظر الحماس حتى تبدأ. افتح درساً واحداً وامنح نفسك عشر دقائق فقط، وأنا أشجعك!"
            CompanionDialogueTopic.FOCUS ->
                "يا $name، أبعد المشتتات واختر هدفاً واحداً واضحاً. ادرس 25 دقيقة ثم خذ استراحة قصيرة."
            CompanionDialogueTopic.STUDY_PLAN ->
                "يا $name، خطتنا الآن: 1) اختر أصعب مادة. 2) راجع فكرة واحدة لمدة 15 دقيقة. 3) حل سؤالين. 4) سجّل ما يحتاج مراجعة."
            CompanionDialogueTopic.CELEBRATION ->
                if (streak > 0) "أحسنت يا $name! حافظت على التعلم $streak يوماً متتالياً. احتفل بتقدمك ثم واصل بهدوء."
                else if (tasks > 0) "رائع يا $name! كل مهمة أنجزتها دليل على اجتهادك. خذ نفساً وابدأ هدفك التالي."
                else "أنا بانتظار أول إنجاز لك يا $name. ابدأ بمهمة صغيرة وستكون هذه بداية جميلة!"
            CompanionDialogueTopic.REVIEW_MISTAKES ->
                "يا $name، الخطأ فرصة للفهم وليس سبباً للإحباط. اختر سؤالاً أخطأت فيه، واكتب: ماذا فهمت؟ أين تعثرت؟ وما القاعدة الصحيحة؟ ثم أعد حله دون النظر إلى الإجابة."
            CompanionDialogueTopic.REST_BREAK ->
                "يا $name، خذ استراحة قصيرة بعيداً عن الشاشة، اشرب الماء وتحرك قليلاً. عد عندما تشعر بالاستعداد، فالراحة جزء من التعلم وليست تقصيراً."
        }
    }
}
