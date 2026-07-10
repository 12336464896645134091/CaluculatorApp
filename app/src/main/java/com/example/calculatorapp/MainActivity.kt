package com.example.calculatorapp
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle

class MainActivity : AppCompatActivity() {

    private lateinit var tvDisplay: TextView
    private var lastNumeric: Boolean = false
    private var lastDot: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvDisplay = findViewById(R.id.tvDisplay)

        val numberIds = listOf(
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        )

        for (id in numberIds) {
            findViewById<Button>(id).setOnClickListener { view ->
                val button = view as Button
                tvDisplay.append(button.text)
                lastNumeric = true
            }
        }

        findViewById<Button>(R.id.btnDot).setOnClickListener {
            if (lastNumeric && !lastDot) {
                tvDisplay.append(".")
                lastNumeric = false
                lastDot = true
            }
        }

        findViewById<Button>(R.id.btnPi).setOnClickListener {
            if (tvDisplay.text.isEmpty() || !lastNumeric) {
                tvDisplay.append("3.14159")
                lastNumeric = true
            }
        }

        findViewById<Button>(R.id.btnClear).setOnClickListener {
            tvDisplay.text = ""
            lastNumeric = false
            lastDot = false
        }

        findViewById<Button>(R.id.btnDelete).setOnClickListener {
            val text = tvDisplay.text.toString()
            if (text.isNotEmpty()) {
                tvDisplay.text = text.substring(0, text.length - 1)

                val newText = tvDisplay.text.toString()
                if (newText.isNotEmpty()) {
                    val lastChar = newText.last()
                    lastNumeric = lastChar.isDigit()
                    lastDot = newText.contains(".") && !newText.split("+", "-", "×", "/").last().contains(".")
                } else {
                    lastNumeric = false
                    lastDot = false
                }
            }
        }

        val operatorIds = listOf(R.id.btnPlus, R.id.btnMinus, R.id.btnMultiply, R.id.btnDivide, R.id.btnPercent)
        for (id in operatorIds) {
            findViewById<Button>(id).setOnClickListener { view ->
                val operator = (view as Button).text.toString()
                if (lastNumeric && !isOperatorAdded(tvDisplay.text.toString())) {
                    tvDisplay.append(operator)
                    lastNumeric = false
                    lastDot = false
                }
            }
        }

        findViewById<Button>(R.id.btnEqual).setOnClickListener {
            if (lastNumeric) {
                var tvValue = tvDisplay.text.toString()
                var prefix = ""

                try {
                    if (tvValue.startsWith("-")) {
                        prefix = "-"
                        tvValue = tvValue.substring(1)
                    }

                    if (tvValue.contains("-")) {
                        val splitValue = tvValue.split("-")
                        var one = splitValue[0]
                        val two = splitValue[1]

                        if (prefix.isNotEmpty()) {
                            one = prefix + one
                        }
                        tvDisplay.text = removeZeroAfterDot((one.toDouble() - two.toDouble()).toString())
                    }
                    else if (tvValue.contains("+")) {
                        val splitValue = tvValue.split("+")
                        var one = splitValue[0]
                        val two = splitValue[1]

                        if (prefix.isNotEmpty()) {
                            one = prefix + one
                        }
                        tvDisplay.text = removeZeroAfterDot((one.toDouble() + two.toDouble()).toString())
                    }
                    else if (tvValue.contains("×")) {
                        val splitValue = tvValue.split("×")
                        var one = splitValue[0]
                        val two = splitValue[1]

                        if (prefix.isNotEmpty()) {
                            one = prefix + one
                        }
                        tvDisplay.text = removeZeroAfterDot((one.toDouble() * two.toDouble()).toString())
                    }
                    else if (tvValue.contains("/")) {
                        val splitValue = tvValue.split("/")
                        var one = splitValue[0]
                        val two = splitValue[1]

                        if (prefix.isNotEmpty()) {
                            one = prefix + one
                        }
                        if (two.toDouble() == 0.0) {
                            tvDisplay.text = "Error"
                        } else {
                            tvDisplay.text = removeZeroAfterDot((one.toDouble() / two.toDouble()).toString())
                        }
                    }
                    else if (tvValue.contains("%")) {
                        val splitValue = tvValue.split("%")
                        var one = splitValue[0]
                        if (prefix.isNotEmpty()) {
                            one = prefix + one
                        }
                        tvDisplay.text = removeZeroAfterDot((one.toDouble() / 100).toString())
                    }

                } catch (e: Exception) {
                    tvDisplay.text = "Error"
                }
            }
        }
    }

    private fun isOperatorAdded(value: String): Boolean {
        return if (value.startsWith("-")) {
            false
        } else {
            value.contains("/") || value.contains("×") || value.contains("+") || value.contains("-") || value.contains("%")
        }
    }

    private fun removeZeroAfterDot(result: String): String {
        var value = result
        if (result.contains(".0") && result.endsWith(".0")) {
            value = result.substring(0, result.length - 2)
        }
        return value
    }
}
