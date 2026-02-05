package com.flash.hijibiji_app

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.flash.hijibiji_app.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize View Binding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Ac button: clear display
        binding.acBtn.setOnClickListener {
            binding.editText.setText("")
        }

        // Delete button logic
        binding.delBtn.setOnClickListener {
            val currentText = binding.editText.text.toString()

            if (currentText.isNotEmpty()) {
                // Remove the last character
                val newText = currentText.substring(0, currentText.length - 1)
                binding.editText.setText(newText)

                // Move cursor to the end after deleting
                binding.editText.setSelection(binding.editText.text.length)
            }
        }

        // Number buttons
        binding.zeroBtn.setOnClickListener { appendText("0") }
        binding.oneBtn.setOnClickListener { appendText("1") }
        binding.twoBtn.setOnClickListener { appendText("2") }
        binding.threeBtn.setOnClickListener { appendText("3") }
        binding.fourBtn.setOnClickListener { appendText("4") }
        binding.fiveBtn.setOnClickListener { appendText("5") }
        binding.sixBtn.setOnClickListener { appendText("6") }
        binding.sevenBtn.setOnClickListener { appendText("7") }
        binding.EightBtn.setOnClickListener { appendText("8") }
        binding.nineBtn.setOnClickListener { appendText("9") }

        // Operators
        binding.addBtn.setOnClickListener { appendText("+") }
        binding.subBtn.setOnClickListener { appendText("-") }
        binding.multipleBtn.setOnClickListener { appendText("×") }
        binding.divideBtn.setOnClickListener { appendText("÷") }

        // Equal logic
        binding.equalBtn.setOnClickListener {
            calculate()
        }
    }

    private fun appendText(value: String) {
        binding.editText.append(value)
    }

    private fun calculate() {
        try {
            val expression = binding.editText.text.toString()
                .replace("×", "*") // Replace display symbols with math symbols
                .replace("÷", "/")

            if (expression.isNotEmpty()) {
                val result = eval(expression)
                // Remove .0 if it's a whole number
                val formattedResult = if (result % 1 == 0.0) result.toLong().toString() else result.toString()
                binding.editText.setText(formattedResult)
                binding.editText.setSelection(binding.editText.text.length)
            }
        } catch (e: Exception) {
            binding.editText.setText("Error")
        }
    }

    // Simple expression evaluator
    private fun eval(expression: String): Double {
        return object {
            var pos = -1
            var ch = 0

            fun nextChar() {
                ch = if (++pos < expression.length) expression[pos].code else -1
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
                if (pos < expression.length) throw RuntimeException("Unexpected: " + ch.toChar())
                return x
            }

            fun parseExpression(): Double {
                var x = parseTerm()
                while (true) {
                    when {
                        eat('+'.code) -> x += parseTerm()
                        eat('-'.code) -> x -= parseTerm()
                        else -> return x
                    }
                }
            }

            fun parseTerm(): Double {
                var x = parseFactor()
                while (true) {
                    when {
                        eat('*'.code) -> x *= parseFactor()
                        eat('/'.code) -> x /= parseFactor()
                        else -> return x
                    }
                }
            }

            fun parseFactor(): Double {
                if (eat('+'.code)) return parseFactor()
                if (eat('-'.code)) return -parseFactor()

                var x: Double
                val startPos = pos
                if (ch in '0'.code..'9'.code || ch == '.'.code) {
                    while (ch in '0'.code..'9'.code || ch == '.'.code) nextChar()
                    x = expression.substring(startPos, pos).toDouble()
                } else {
                    throw RuntimeException("Unexpected")
                }
                return x
            }
        }.parse()
    }
}