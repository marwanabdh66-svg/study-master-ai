package com.studymaster.ai.learning

/**
 * Safe arithmetic expression evaluator for the offline math practice area.
 * Supports +, -, *, /, unary signs, decimals and parentheses; no code execution.
 */
object MathLabCalculator {
    const val MAX_ABSOLUTE_RESULT = 1_000_000_000_000.0

    fun evaluate(expression: String): Double {
        require(expression.isNotBlank()) { "expression is empty" }
        val parser = Parser(expression)
        val result = parser.parseExpression()
        parser.skipSpaces()
        require(parser.isAtEnd()) { "unexpected character at position ${parser.position() + 1}" }
        require(result.isFinite() && kotlin.math.abs(result) <= MAX_ABSOLUTE_RESULT) {
            "result is outside the supported range"
        }
        return result
    }

    private class Parser(private val input: String) {
        private var index = 0
        fun position(): Int = index
        fun isAtEnd(): Boolean = index >= input.length
        fun skipSpaces() {
            while (!isAtEnd() && input[index].isWhitespace()) index++
        }

        fun parseExpression(): Double {
            var value = parseTerm()
            while (true) {
                skipSpaces()
                value = when {
                    consume('+') -> value + parseTerm()
                    consume('-') -> value - parseTerm()
                    else -> return value
                }
            }
        }

        private fun parseTerm(): Double {
            var value = parseFactor()
            while (true) {
                skipSpaces()
                when {
                    consume('*') -> value *= parseFactor()
                    consume('/') -> {
                        val divisor = parseFactor()
                        require(divisor != 0.0) { "division by zero" }
                        value /= divisor
                    }
                    else -> return value
                }
            }
        }

        private fun parseFactor(): Double {
            skipSpaces()
            if (consume('+')) return parseFactor()
            if (consume('-')) return -parseFactor()
            if (consume('(')) {
                val value = parseExpression()
                skipSpaces()
                require(consume(')')) { "missing closing parenthesis" }
                return value
            }
            val start = index
            var decimalSeen = false
            while (!isAtEnd()) {
                val char = input[index]
                if (char.isDigit()) {
                    index++
                } else if (char == '.' && !decimalSeen) {
                    decimalSeen = true
                    index++
                } else break
            }
            require(index > start) { "number expected at position ${index + 1}" }
            val value = input.substring(start, index).toDouble()
            require(value.isFinite() && kotlin.math.abs(value) <= MAX_ABSOLUTE_RESULT) {
                "number is outside the supported range"
            }
            return value
        }

        private fun consume(char: Char): Boolean {
            if (!isAtEnd() && input[index] == char) {
                index++
                return true
            }
            return false
        }
    }
}
