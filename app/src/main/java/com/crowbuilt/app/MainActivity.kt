package com.crowbuilt.app

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private var display: TextView? = null
    private var current = ""
    private var stored = 0.0
    private var op = ""
    private var fresh = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(11, 5, 7)); setPadding(36, 48, 36, 36)
        }
        root.addView(TextView(this).apply {
            text = "CrowCalculator"; textSize = 26f; setTextColor(Color.rgb(224, 27, 60))
            gravity = Gravity.CENTER
        })
        display = TextView(this).apply {
            text = "0"; textSize = 44f; setTextColor(Color.WHITE)
            gravity = Gravity.END; setPadding(16, 48, 16, 48)
        }
        root.addView(display)
        val grid = GridLayout(this).apply { columnCount = 4 }
        val keys = listOf("C", "÷", "×", "⌫", "7", "8", "9", "-",
            "4", "5", "6", "+", "1", "2", "3", "=", "0", ".", "%", "±")
        for (key in keys) {
            val b = Button(this).apply {
                text = key; textSize = 22f
                setTextColor(if (key in listOf("C", "÷", "×", "-", "+", "="))
                    Color.rgb(224, 27, 60) else Color.WHITE)
                setBackgroundColor(Color.rgb(28, 16, 22))
                setOnClickListener { press(key) }
            }
            grid.addView(b, GridLayout.LayoutParams().apply {
                width = 0; height = 170
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(6, 6, 6, 6)
            })
        }
        root.addView(grid)
        setContentView(root)
    }

    private fun show(v: String) { display?.text = v }
    private fun fmt(v: Double): String =
        if (v == v.toLong().toDouble() && kotlin.math.abs(v) < 1e15) v.toLong().toString()
        else v.toString()

    private fun press(key: String) {
        when {
            key == "C" -> { current = ""; stored = 0.0; op = ""; fresh = true; show("0") }
            key == "⌫" -> { current = current.dropLast(1); show(current.ifBlank { "0" }) }
            key == "±" -> { val v = -(current.toDoubleOrNull() ?: 0.0); current = fmt(v); show(current) }
            key == "%" -> { val v = (current.toDoubleOrNull() ?: 0.0) / 100.0; current = fmt(v); show(current) }
            key in listOf("+", "-", "×", "÷") -> {
                stored = current.toDoubleOrNull() ?: stored; op = key; fresh = true
            }
            key == "=" -> {
                val rhs = current.toDoubleOrNull() ?: 0.0
                val result = when (op) {
                    "+" -> stored + rhs; "-" -> stored - rhs
                    "×" -> stored * rhs; "÷" -> if (rhs == 0.0) Double.NaN else stored / rhs
                    else -> rhs
                }
                current = if (result.isNaN()) "" else fmt(result)
                show(if (result.isNaN()) "خطأ" else current)
                op = ""; fresh = true
            }
            else -> {
                if (fresh) { current = ""; fresh = false }
                if (key == "." && current.contains(".")) return
                current += key; show(current)
            }
        }
    }
}
