package com.example.data

import java.text.DecimalFormat
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

object ExpressionEvaluator {

    fun evaluate(raw: String, degreesMode: Boolean = true): Double {
        val cleaned = raw
            .replace("×", "*")
            .replace("÷", "/")
            .replace("−", "-")
            .replace("π", PI.toString())
            .replace(" ", "")
        require(cleaned.isNotBlank()) { "Empty expression" }
        val parser = Parser(cleaned, degreesMode)
        val result = parser.parseExpression()
        if (parser.pos < parser.input.length) {
            throw IllegalArgumentException("Unexpected '${parser.input[parser.pos]}'")
        }
        if (result.isNaN() || result.isInfinite()) {
            throw ArithmeticException("Undefined")
        }
        return result
    }

    fun formatResult(value: Double): String {
        val normalized = if (kotlin.math.abs(value) < 1e-12) 0.0 else value
        if (kotlin.math.abs(normalized) >= 1e12 || (normalized != 0.0 && kotlin.math.abs(normalized) < 1e-6)) {
            return String.format("%.6E", normalized)
        }
        val df = DecimalFormat("0.##########")
        return df.format(normalized)
    }

    private class Parser(val input: String, val degreesMode: Boolean) {
        var pos = 0

        fun peek(): Char? = if (pos < input.length) input[pos] else null

        fun parseExpression(): Double {
            var value = parseTerm()
            while (true) {
                when (peek()) {
                    '+' -> { pos++; value += parseTerm() }
                    '-' -> { pos++; value -= parseTerm() }
                    else -> return value
                }
            }
        }

        fun parseTerm(): Double {
            var value = parsePower()
            while (true) {
                when (peek()) {
                    '*' -> { pos++; value *= parsePower() }
                    '/' -> {
                        pos++
                        val divisor = parsePower()
                        if (divisor == 0.0) throw ArithmeticException("Cannot divide by 0")
                        value /= divisor
                    }
                    '%' -> { pos++; value /= 100.0 }
                    else -> return value
                }
            }
        }

        fun parsePower(): Double {
            val base = parseUnary()
            return if (peek() == '^') {
                pos++
                val exp = parsePower()
                base.pow(exp)
            } else {
                base
            }
        }

        fun parseUnary(): Double {
            return when (peek()) {
                '+' -> { pos++; parseUnary() }
                '-' -> { pos++; -parseUnary() }
                '√' -> {
                    pos++
                    val arg = parseUnary()
                    if (arg < 0.0) throw ArithmeticException("Invalid sqrt")
                    sqrt(arg)
                }
                else -> parsePrimary()
            }
        }

        fun parsePrimary(): Double {
            val ch = peek() ?: throw IllegalArgumentException("Unexpected end")
            if (ch == '(') {
                pos++
                val v = parseExpression()
                if (peek() == ')') pos++
                return v
            }
            if (ch.isDigit() || ch == '.') {
                val start = pos
                while (peek()?.let { it.isDigit() || it == '.' } == true) pos++
                if (peek() == 'E' || peek() == 'e') {
                    val saved = pos
                    pos++
                    if (peek() == '+' || peek() == '-') pos++
                    if (peek()?.isDigit() == true) {
                        while (peek()?.isDigit() == true) pos++
                    } else {
                        pos = saved
                    }
                }
                return input.substring(start, pos).toDouble()
            }
            if (ch.isLetter()) {
                val start = pos
                while (peek()?.isLetter() == true) pos++
                val name = input.substring(start, pos).lowercase()
                if (name == "e") return kotlin.math.E
                if (name == "pi") return PI
                val arg = if (peek() == '(') {
                    pos++
                    val inner = parseExpression()
                    if (peek() == ')') pos++
                    inner
                } else {
                    parseUnary()
                }
                val rad = if (degreesMode) Math.toRadians(arg) else arg
                return when (name) {
                    "sin" -> sin(rad)
                    "cos" -> cos(rad)
                    "tan" -> tan(rad)
                    "log" -> log10(arg)
                    "ln" -> ln(arg)
                    "sqrt" -> {
                        if (arg < 0.0) throw ArithmeticException("Invalid sqrt")
                        sqrt(arg)
                    }
                    else -> throw IllegalArgumentException("Unknown fn: $name")
                }
            }
            throw IllegalArgumentException("Invalid token '$ch'")
        }
    }
}
