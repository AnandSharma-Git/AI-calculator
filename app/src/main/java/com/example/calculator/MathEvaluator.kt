package com.example.calculator

import kotlin.math.*

class MathEvaluator(private val isRadians: Boolean = true) {

    fun evaluate(expressionStr: String): Double {
        // Clean up expression (replace mathematical symbols with standard characters)
        val cleanedStr = expressionStr
            .replace("×", "*")
            .replace("÷", "/")
            .replace("π", "pi")
            .replace("−", "-") // standard minus sign cleanup
            .replace(" ", "") // remove spaces

        if (cleanedStr.isEmpty()) return 0.0

        return object : Any() {
            var pos = -1
            var ch = 0

            fun nextChar() {
                ch = if (++pos < cleanedStr.length) cleanedStr[pos].code else -1
            }

            fun eat(charToEat: Int): Boolean {
                while (ch == ' '.code) nextChar()
                if (ch == charToEat) {
                    nextChar()
                    return true
                }
                return false
            }

            fun parse(): Double {
                nextChar()
                val x = parseExpression()
                if (pos < cleanedStr.length) throw RuntimeException("Unexpected character: " + ch.toChar() + " at position " + pos)
                return x
            }

            // Grammar:
            // expression = term | expression `+` term | expression `-` term
            // term = factor | term `*` factor | term `/` factor
            // factor = `+` factor | `-` factor | `(` expression `)` | number | functionName factor | factor `^` factor | factor `!`

            fun parseExpression(): Double {
                var x = parseTerm()
                while (true) {
                    if (eat('+'.code)) x += parseTerm() // addition
                    else if (eat('-'.code)) x -= parseTerm() // subtraction
                    else break
                }
                return x
            }

            fun parseTerm(): Double {
                var x = parseFactor()
                while (true) {
                    if (eat('*'.code)) x *= parseFactor() // multiplication
                    else if (eat('/'.code)) {
                        val divisor = parseFactor()
                        if (divisor == 0.0) throw ArithmeticException("Division by zero")
                        x /= divisor // division
                    }
                    else break
                }
                return x
            }

            fun parseFactor(): Double {
                if (eat('+'.code)) return parseFactor() // unary plus
                if (eat('-'.code)) return -parseFactor() // unary minus

                var x: Double
                val startPos = pos
                if (eat('('.code)) { // parentheses
                    x = parseExpression()
                    eat(')'.code)
                } else if ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) { // numbers
                    while ((ch >= '0'.code && ch <= '9'.code) || ch == '.'.code) nextChar()
                    val numStr = cleanedStr.substring(startPos, pos)
                    x = numStr.toDoubleOrNull() ?: throw RuntimeException("Invalid number format: $numStr")
                } else if (ch >= 'a'.code && ch <= 'z'.code) { // functions or constants
                    while (ch >= 'a'.code && ch <= 'z'.code) nextChar()
                    val func = cleanedStr.substring(startPos, pos)
                    if (func == "pi") {
                        x = PI
                    } else if (func == "e") {
                        x = E
                    } else {
                        // Function call, expect argument in parentheses
                        val argInParens = eat('('.code)
                        val arg = parseExpression()
                        if (argInParens) {
                            eat(')'.code)
                        }
                        x = when (func) {
                            "sqrt" -> {
                                if (arg < 0.0) throw ArithmeticException("Square root of negative number")
                                sqrt(arg)
                            }
                            "cbrt" -> cbrt(arg)
                            "sin" -> if (isRadians) sin(arg) else sin(Math.toRadians(arg))
                            "cos" -> if (isRadians) cos(arg) else cos(Math.toRadians(arg))
                            "tan" -> if (isRadians) tan(arg) else tan(Math.toRadians(arg))
                            "asin" -> {
                                if (arg < -1.0 || arg > 1.0) throw ArithmeticException("Asin argument out of domain [-1, 1]")
                                if (isRadians) asin(arg) else Math.toDegrees(asin(arg))
                            }
                            "acos" -> {
                                if (arg < -1.0 || arg > 1.0) throw ArithmeticException("Acos argument out of domain [-1, 1]")
                                if (isRadians) acos(arg) else Math.toDegrees(acos(arg))
                            }
                            "atan" -> if (isRadians) atan(arg) else Math.toDegrees(atan(arg))
                            "ln" -> {
                                if (arg <= 0.0) throw ArithmeticException("Natural log of zero or negative number")
                                ln(arg)
                            }
                            "log" -> {
                                if (arg <= 0.0) throw ArithmeticException("Log base 10 of zero or negative number")
                                log10(arg)
                            }
                            "abs" -> abs(arg)
                            else -> throw RuntimeException("Unknown function: $func")
                        }
                    }
                } else {
                    throw RuntimeException("Unexpected character: " + ch.toChar() + " at position " + pos)
                }

                // Handle trailing operators like power, factorial, or percentage
                while (true) {
                    if (eat('^'.code)) {
                        x = x.pow(parseFactor()) // exponentiation
                    } else if (eat('!'.code)) {
                        x = factorial(x)
                    } else if (eat('%'.code)) {
                        x /= 100.0
                    } else {
                        break
                    }
                }

                return x
            }

            fun factorial(n: Double): Double {
                if (n < 0.0) throw ArithmeticException("Factorial of negative number")
                val intValue = n.toInt()
                if (intValue.toDouble() != n) {
                    throw ArithmeticException("Factorial only supported for integers")
                }
                if (intValue > 170) return Double.POSITIVE_INFINITY
                var result = 1.0
                for (i in 2..intValue) {
                    result *= i
                }
                return result
            }
        }.parse()
    }
}
