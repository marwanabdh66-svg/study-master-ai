package com.studymaster.ai.learning

/**
 * Produces transparent, deterministic worked steps for a single arithmetic operation.
 * This is an offline practice aid, not an algebra solver or an AI-generated answer.
 */
data class WorkedStep(val title: String, val explanation: String)

data class WorkedSolution(
    val expression: String,
    val result: Double,
    val steps: List<WorkedStep>
)

object StepByStepMathSolver {
    fun solve(leftText: String, operator: String, rightText: String): WorkedSolution {
        val left = parseOperand(leftText)
        val right = parseOperand(rightText)
        require(operator in setOf("+", "-", "×", "*", "÷", "/")) {
            "العملية غير مدعومة؛ اختر الجمع أو الطرح أو الضرب أو القسمة."
        }
        require(operator !in setOf("÷", "/") || right != 0.0) {
            "لا يمكن القسمة على صفر."
        }

        val normalized = when (operator) {
            "×" -> "*"
            "÷" -> "/"
            else -> operator
        }
        val result = when (normalized) {
            "+" -> left + right
            "-" -> left - right
            "*" -> left * right
            "/" -> left / right
            else -> error("Unsupported operation")
        }
        require(result.isFinite()) { "الناتج خارج النطاق الحسابي." }

        val operationName = when (normalized) {
            "+" -> "الجمع"
            "-" -> "الطرح"
            "*" -> "الضرب"
            else -> "القسمة"
        }
        val explanation = when (normalized) {
            "+" -> "نجمع العددين: $left + $right."
            "-" -> "نطرح العدد الثاني من الأول: $left - $right."
            "*" -> "نضرب العدد الأول في الثاني: $left × $right."
            else -> "نقسم العدد الأول على الثاني: $left ÷ $right."
        }
        return WorkedSolution(
            expression = "$leftText $operator $rightText",
            result = result,
            steps = listOf(
                WorkedStep("الخطوة 1: تحديد العملية", "العملية المطلوبة هي $operationName."),
                WorkedStep("الخطوة 2: تطبيق القاعدة", explanation),
                WorkedStep("الخطوة 3: الناتج", "الناتج النهائي هو $result.")
            )
        )
    }

    private fun parseOperand(value: String): Double {
        val normalized = value.trim()
            .replace('٫', '.')
            .replace('،', '.')
            .replace('٠', '0').replace('١', '1').replace('٢', '2')
            .replace('٣', '3').replace('٤', '4').replace('٥', '5')
            .replace('٦', '6').replace('٧', '7').replace('٨', '8').replace('٩', '9')
        require(normalized.isNotEmpty()) { "أدخل العددين أولاً." }
        val parsed = normalized.toDoubleOrNull()
            ?: throw IllegalArgumentException("أدخل أعداداً صحيحة أو عشرية فقط.")
        require(parsed.isFinite()) { "العدد غير صالح." }
        return parsed
    }
}
