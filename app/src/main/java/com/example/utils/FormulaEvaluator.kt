package com.example.utils

import com.example.model.ColumnDef
import java.util.Locale
import java.util.Stack
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.round

object FormulaEvaluator {

    /**
     * Evaluates a formula for a given row values map and column definitions.
     * e.g. formula = "[Price] * [Quantity]" or "[Subtotal] + [Tax] - [Discount]"
     */
    fun evaluate(
        formula: String,
        rowValues: Map<String, String>,
        columns: List<ColumnDef>
    ): String {
        if (formula.isBlank()) return ""

        try {
            // Replace [ColumnName] or [ColumnId] with actual numeric values
            var expr = formula
            for (col in columns) {
                val rawVal = rowValues[col.id] ?: ""
                val numVal = parseNumber(rawVal)
                
                // Replace by Name "[Name]"
                expr = expr.replace("[${col.name}]", numVal.toString(), ignoreCase = true)
                // Replace by Id "[col_1]"
                expr = expr.replace("[${col.id}]", numVal.toString(), ignoreCase = true)
            }

            // Handle any lingering unbracketed column references or remaining brackets
            expr = expr.replace(Regex("\\[[^\\]]+\\]"), "0")

            // Evaluate expression
            val result = evaluateMathExpression(expr)
            return if (result % 1.0 == 0.0 && !result.isInfinite() && !result.isNaN()) {
                result.toLong().toString()
            } else {
                String.format(Locale.US, "%.2f", result)
            }
        } catch (e: Exception) {
            return "#ERR"
        }
    }

    private fun parseNumber(value: String): Double {
        if (value.isBlank()) return 0.0
        // Strip currency symbols, commas, spaces
        val clean = value.replace(Regex("[^0-9.-]"), "")
        return clean.toDoubleOrNull() ?: 0.0
    }

    /**
     * Evaluates basic math expressions containing +, -, *, /, ^, %, parentheses and basic functions.
     */
    fun evaluateMathExpression(expression: String): Double {
        val tokens = tokenize(expression.trim())
        if (tokens.isEmpty()) return 0.0
        return parseExpression(tokens)
    }

    private fun tokenize(expr: String): List<String> {
        val tokens = mutableListOf<String>()
        var i = 0
        val len = expr.length
        while (i < len) {
            val c = expr[i]
            when {
                c.isWhitespace() -> i++
                c in "+-*/^%()," -> {
                    tokens.add(c.toString())
                    i++
                }
                c.isDigit() || c == '.' -> {
                    val sb = StringBuilder()
                    while (i < len && (expr[i].isDigit() || expr[i] == '.')) {
                        sb.append(expr[i])
                        i++
                    }
                    tokens.add(sb.toString())
                }
                c.isLetter() -> {
                    val sb = StringBuilder()
                    while (i < len && (expr[i].isLetterOrDigit() || expr[i] == '_')) {
                        sb.append(expr[i])
                        i++
                    }
                    tokens.add(sb.toString().uppercase(Locale.ROOT))
                }
                else -> i++
            }
        }
        return tokens
    }

    private fun parseExpression(tokens: List<String>): Double {
        // Convert to postfix (Shunting-yard algorithm)
        val postfix = mutableListOf<String>()
        val ops = Stack<String>()

        var prevToken: String? = null
        for (token in tokens) {
            if (token.toDoubleOrNull() != null) {
                postfix.add(token)
            } else if (isFunction(token)) {
                ops.push(token)
            } else if (token == ",") {
                while (ops.isNotEmpty() && ops.peek() != "(") {
                    postfix.add(ops.pop())
                }
            } else if (token == "(") {
                ops.push(token)
            } else if (token == ")") {
                while (ops.isNotEmpty() && ops.peek() != "(") {
                    postfix.add(ops.pop())
                }
                if (ops.isNotEmpty() && ops.peek() == "(") {
                    ops.pop()
                }
                if (ops.isNotEmpty() && isFunction(ops.peek())) {
                    postfix.add(ops.pop())
                }
            } else if (isOperator(token)) {
                // Check for unary minus
                val isUnary = token == "-" && (prevToken == null || prevToken == "(" || prevToken == "," || isOperator(prevToken))
                val op = if (isUnary) "NEG" else token
                
                while (ops.isNotEmpty() && precedence(ops.peek()) >= precedence(op)) {
                    postfix.add(ops.pop())
                }
                ops.push(op)
            }
            prevToken = token
        }

        while (ops.isNotEmpty()) {
            postfix.add(ops.pop())
        }

        // Evaluate postfix
        val stack = Stack<Double>()
        for (item in postfix) {
            val num = item.toDoubleOrNull()
            if (num != null) {
                stack.push(num)
            } else if (item == "NEG") {
                val val1 = if (stack.isNotEmpty()) stack.pop() else 0.0
                stack.push(-val1)
            } else if (isOperator(item)) {
                val b = if (stack.isNotEmpty()) stack.pop() else 0.0
                val a = if (stack.isNotEmpty()) stack.pop() else 0.0
                val res = when (item) {
                    "+" -> a + b
                    "-" -> a - b
                    "*" -> a * b
                    "/" -> if (b != 0.0) a / b else 0.0
                    "^" -> a.pow(b)
                    "%" -> a % b
                    else -> 0.0
                }
                stack.push(res)
            } else if (isFunction(item)) {
                val b = if (stack.isNotEmpty()) stack.pop() else 0.0
                val a = if (stack.isNotEmpty()) stack.pop() else 0.0
                val res = when (item) {
                    "SUM" -> a + b
                    "AVG" -> (a + b) / 2.0
                    "MIN" -> minOf(a, b)
                    "MAX" -> maxOf(a, b)
                    "ROUND" -> round(a)
                    "ABS" -> abs(b)
                    else -> b
                }
                stack.push(res)
            }
        }

        return if (stack.isNotEmpty()) stack.pop() else 0.0
    }

    private fun isOperator(t: String): Boolean = t in listOf("+", "-", "*", "/", "^", "%", "NEG")

    private fun isFunction(t: String): Boolean = t in listOf("SUM", "AVG", "MIN", "MAX", "ROUND", "ABS")

    private fun precedence(op: String): Int {
        return when (op) {
            "NEG" -> 4
            "^" -> 3
            "*", "/", "%" -> 2
            "+", "-" -> 1
            "SUM", "AVG", "MIN", "MAX", "ROUND", "ABS" -> 0
            else -> 0
        }
    }
}
