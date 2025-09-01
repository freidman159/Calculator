package com.example.calculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.ui.theme.CalculatorTheme
import java.text.NumberFormat
import java.util.Locale
import java.math.BigDecimal
import java.math.RoundingMode
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CalculatorTheme {
                CalculatorLayout()
            }
        }
    }
}

@Composable
fun AutoResizeText(
    text: String,
    modifier: Modifier = Modifier,
    maxFontSize: Float = 80f,
    minFontSize: Float = 12f
) {
    BoxWithConstraints(modifier = modifier) {
        val textMeasurer = rememberTextMeasurer()
        val constraintsPx = constraints.maxWidth
        var calculatedFontSize by remember { mutableStateOf(maxFontSize) }

        LaunchedEffect(text, constraintsPx) {
            var testFontSize = maxFontSize
            var measuredWidth: Int

            do {
                measuredWidth = textMeasurer.measure(
                    text = AnnotatedString(text),
                    style = TextStyle(fontSize = testFontSize.sp),
                    maxLines = 1,
                    softWrap = false
                ).size.width

                if (measuredWidth > constraintsPx && testFontSize > minFontSize) {
                    testFontSize -= 1f
                } else {
                    break
                }
            } while (true)

            calculatedFontSize = testFontSize
        }

        Text(
            text = text,
            style = TextStyle(fontSize = calculatedFontSize.sp, textAlign = TextAlign.End),
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
fun CalculatorLayout() {
    var displayText by remember { mutableStateOf("0") }
    var firstNumber by remember { mutableStateOf("") }
    var operation by remember { mutableStateOf("") }
    // New state to track if the display shows a result
    var isResultShown by remember { mutableStateOf(false) }

    val integerPart = displayText.substringBefore('.')
    val decimalPart = displayText.substringAfter('.', "")
    val formattedInteger = integerPart.toLongOrNull()?.let {
        NumberFormat.getNumberInstance(Locale.US).format(it)
    } ?: integerPart

    val textToShow = if (decimalPart.isNotEmpty() || displayText.endsWith(".")) {
        "$formattedInteger.$decimalPart"
    } else {
        formattedInteger
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(2f),
            contentAlignment = Alignment.BottomEnd
        ) {
            AutoResizeText(
                text = textToShow,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 16.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(3f)
                .padding(top = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Row 1: %, C, BS, /
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(modifier = Modifier.fillMaxHeight().weight(1f), shape = RoundedCornerShape(16.dp), onClick = {
                    displayText = (displayText.toDoubleOrNull()?.div(100) ?: 0.0).toString()
                    isResultShown = true
                }) { Text("%", fontSize = 24.sp) }
                Button(modifier = Modifier.fillMaxHeight().weight(1f), shape = RoundedCornerShape(16.dp), onClick = {
                    displayText = "0"; firstNumber = ""; operation = ""; isResultShown = false
                }) { Text("C", fontSize = 24.sp) }
                Button(modifier = Modifier.fillMaxHeight().weight(1f), shape = RoundedCornerShape(16.dp), onClick = {
                    if (!isResultShown) {
                        displayText = if (displayText.length > 1) displayText.dropLast(1) else "0"
                    }
                }) { Text("BS", fontSize = 24.sp) }
                Button(modifier = Modifier.fillMaxHeight().weight(1f), shape = RoundedCornerShape(16.dp), onClick = {
                    firstNumber = displayText; operation = "/"; isResultShown = false; displayText = "0"
                }) { Text("/", fontSize = 24.sp) }
            }

            // Row 2: 7, 8, 9, *
            Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("7", "8", "9").forEach { num ->
                    Button(modifier = Modifier.fillMaxHeight().weight(1f), shape = RoundedCornerShape(16.dp), onClick = {
                        if (isResultShown || displayText == "0") {
                            displayText = num
                            isResultShown = false
                        } else {
                            displayText += num
                        }
                    }) { Text(num, fontSize = 24.sp) }
                }
                Button(modifier = Modifier.fillMaxHeight().weight(1f), shape = RoundedCornerShape(16.dp), onClick = {
                    firstNumber = displayText; operation = "*"; isResultShown = false; displayText = "0"
                }) { Text("*", fontSize = 24.sp) }
            }

            // Row 3: 4, 5, 6, -
            Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("4", "5", "6").forEach { num ->
                    Button(modifier = Modifier.fillMaxHeight().weight(1f), shape = RoundedCornerShape(16.dp), onClick = {
                        if (isResultShown || displayText == "0") {
                            displayText = num
                            isResultShown = false
                        } else {
                            displayText += num
                        }
                    }) { Text(num, fontSize = 24.sp) }
                }
                Button(modifier = Modifier.fillMaxHeight().weight(1f), shape = RoundedCornerShape(16.dp), onClick = {
                    firstNumber = displayText; operation = "-"; isResultShown = false; displayText = "0"
                }) { Text("-", fontSize = 24.sp) }
            }

            // Row 4: 1, 2, 3, +
            Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("1", "2", "3").forEach { num ->
                    Button(modifier = Modifier.fillMaxHeight().weight(1f), shape = RoundedCornerShape(16.dp), onClick = {
                        if (isResultShown || displayText == "0") {
                            displayText = num
                            isResultShown = false
                        } else {
                            displayText += num
                        }
                    }) { Text(num, fontSize = 24.sp) }
                }
                Button(modifier = Modifier.fillMaxHeight().weight(1f), shape = RoundedCornerShape(16.dp), onClick = {
                    firstNumber = displayText; operation = "+"; isResultShown = false; displayText = "0"
                }) { Text("+", fontSize = 24.sp) }
            }

            // Row 5: -/+, 0, ., =
            Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(modifier = Modifier.fillMaxHeight().weight(1f), shape = RoundedCornerShape(16.dp), onClick = {
                    if (displayText != "0" && !isResultShown) {
                        displayText = if (displayText.startsWith("-")) displayText.drop(1) else "-$displayText"
                    }
                }) { Text("-/+", fontSize = 24.sp) }
                Button(modifier = Modifier.fillMaxHeight().weight(1f), shape = RoundedCornerShape(16.dp), onClick = {
                    if (isResultShown) {
                        displayText = "0"
                        isResultShown = false
                    } else if (displayText != "0") {
                        displayText += "0"
                    }
                }) { Text("0", fontSize = 24.sp) }
                Button(modifier = Modifier.fillMaxHeight().weight(1f), shape = RoundedCornerShape(16.dp), onClick = {
                    if (isResultShown) {
                        displayText = "0."
                        isResultShown = false
                    } else if (!displayText.contains(".")) {
                        displayText += "."
                    }
                }) { Text(".", fontSize = 24.sp) }
                Button(modifier = Modifier.fillMaxHeight().weight(1f), shape = RoundedCornerShape(16.dp), onClick = {
                    if (firstNumber.isNotEmpty() && operation.isNotEmpty()) {
                        val first = firstNumber.toDoubleOrNull() ?: 0.0
                        val second = displayText.toDoubleOrNull() ?: 0.0
                        val result = when (operation) {
                            "+" -> first + second
                            "-" -> first - second
                            "*" -> first * second
                            "/" -> if (second != 0.0) first / second else Double.NaN
                            else -> second
                        }
                        displayText = if (result.isNaN()) "Error" else result.toString()
                        firstNumber = ""
                        operation = ""
                    }
                    isResultShown = true
                }) { Text("=", fontSize = 24.sp) }
            }
        }
    }
}