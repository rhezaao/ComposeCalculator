package com.example.composecalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CalculatorApp()
        }
    }
}

@Composable
fun CalculatorApp() {
    var display by remember { mutableStateOf("0") }
    var firstOperand by remember { mutableStateOf<Double?>(null) }
    var operator by remember { mutableStateOf<String?>(null) }
    var isNewEntry by remember { mutableStateOf(false) }

    fun onNumber(num: String) {
        if (isNewEntry) {
            display = if (num == ".") "0." else num
            isNewEntry = false
        } else {
            if (!(num == "." && display.contains("."))) {
                display = if (display == "0" && num != ".") num else display + num
            }
        }
    }

    fun onOperator(op: String) {
        firstOperand = display.toDoubleOrNull()
        operator = op
        isNewEntry = true
    }

    fun onEqual() {
        val secondOperand = display.toDoubleOrNull() ?: return
        val result = when (operator) {
            "+" -> (firstOperand ?: 0.0) + secondOperand
            "-" -> (firstOperand ?: 0.0) - secondOperand
            "×" -> (firstOperand ?: 0.0) * secondOperand
            "÷" -> if (secondOperand != 0.0) (firstOperand ?: 0.0) / secondOperand else Double.NaN
            else -> secondOperand
        }
        display = result.toString()
        firstOperand = null
        operator = null
        isNewEntry = true
    }

    fun onClear() {
        display = "0"
        firstOperand = null
        operator = null
        isNewEntry = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Display
        Text(
            text = display,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.End
        )

        // Buttons Grid
        Column {
            val buttons = listOf(
                listOf("7", "8", "9", "÷"),
                listOf("4", "5", "6", "×"),
                listOf("1", "2", "3", "-"),
                listOf("0", ".", "=", "+")
            )

            buttons.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    row.forEach { label ->
                        CalcButton(label,
                            modifier = Modifier
                                .weight(1f)
                                .padding(4.dp)
                        ) {
                            when (label) {
                                in "0".."9", "." -> onNumber(label)
                                "+", "-", "×", "÷" -> onOperator(label)
                                "=" -> onEqual()
                            }
                        }
                    }
                }
            }

            // Clear button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                CalcButton("C",
                    modifier = Modifier
                        .weight(1f)
                        .padding(4.dp)
                ) {
                    onClear()
                }
            }
        }
    }
}

@Composable
fun CalcButton(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .aspectRatio(1f)
            .background(Color.DarkGray)
            .clickable { onClick() }
            .padding(8.dp)
    ) {
        Text(
            text = label,
            fontSize = 28.sp,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
    }
}
