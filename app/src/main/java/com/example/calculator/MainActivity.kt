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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Color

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
    isBold: Boolean,
    modifier: Modifier = Modifier,
    maxFontSize: Float = 80f,
    minFontSize: Float = 12f
) {
    BoxWithConstraints(modifier = modifier) {
        val textMeasurer = rememberTextMeasurer()
        val constraintsPx = constraints.maxWidth
        var calculatedFontSize by remember { mutableStateOf(maxFontSize) }

        LaunchedEffect(text, constraintsPx, isBold) {
            var testFontSize = maxFontSize
            var measuredWidth: Int

            do {
                // Apply fontWeight to the measurement for accurate sizing
                val style = TextStyle(
                    fontSize = testFontSize.sp,
                    fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal
                )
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

            calculatedFontSize = (testFontSize - 2f).coerceAtLeast(minFontSize)
        }

        Text(
            text = text,
            style = TextStyle(
                fontSize = calculatedFontSize.sp,
                textAlign = TextAlign.End,
                fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal
            ),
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
    var isResultShown by remember { mutableStateOf(false) }
    // New state to control the '~' indicator's visibility
    var showApproximationIndicator by remember { mutableStateOf(false) }

    // This logic is updated to format huge numbers correctly
    val integerPart = displayText.substringBefore('.')
    val decimalPart = displayText.substringAfter('.', "")
    val formattedInteger = try {
        // Use BigDecimal to format numbers larger than Long.MAX_VALUE
        NumberFormat.getNumberInstance(Locale.US).format(BigDecimal(integerPart))
    } catch (e: NumberFormatException) {
        integerPart // Fallback if not a valid number
    }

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
                .weight(2f)
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.BottomEnd // Aligns the whole Column to the bottom-right
        ) {
            // Column to stack the '~' indicator on top of the number
            Column(horizontalAlignment = Alignment.End) { // Aligns items inside the Column to the right
                // Show the '~' symbol when needed
                if (showApproximationIndicator) {
                    Text(
                        text = "~",
                        fontSize = 32.sp, // Increased font size
                        color = Color.Gray
                    )
                }

                AutoResizeText(
                    text = textToShow,
                    isBold = isResultShown,
                    modifier = Modifier
                        .fillMaxWidth()
                )
            }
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
                Button(
                    modifier = Modifier.fillMaxHeight().weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    onClick = {
                        val currentNum = displayText.toBigDecimalOrNull() ?: BigDecimal.ZERO

                        // --- THIS LINE IS LIKELY MISSING ---
                        // You need to calculate the 'result' before you can use it.
                        val result = currentNum.divide(BigDecimal("100"))

                        // This is where your screenshot's code starts
                        val needsApproximation = result.scale() > 10
                        showApproximationIndicator = needsApproximation

                        val roundedResult = result.setScale(10, RoundingMode.HALF_UP)
                        displayText = roundedResult.stripTrailingZeros().toPlainString()

                        isResultShown = true
                    }
                ) { Text("%", fontSize = 24.sp) }
                Button(modifier = Modifier.fillMaxHeight().weight(1f), shape = RoundedCornerShape(16.dp), onClick = {
                    displayText = "0"; firstNumber = ""; operation = ""; isResultShown = false; showApproximationIndicator = false // Reset here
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

            // ... (The number button rows 7,8,9 and 4,5,6 and 1,2,3 are unchanged)
            // Row 2: 7, 8, 9, *
            Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("7", "8", "9").forEach { num ->
                    Button(modifier = Modifier.fillMaxHeight().weight(1f), shape = RoundedCornerShape(16.dp), onClick = {
                        if (isResultShown || displayText == "0") {
                            displayText = num
                            isResultShown = false
                            showApproximationIndicator = false // Reset here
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
                // In the final Row, for the "=" button
                Button(
                    modifier = Modifier.fillMaxHeight().weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    onClick = {
                        if (firstNumber.isNotEmpty() && operation.isNotEmpty()) {
                            val first = firstNumber.toBigDecimalOrNull() ?: BigDecimal.ZERO
                            val second = displayText.toBigDecimalOrNull() ?: BigDecimal.ZERO

                            val result: BigDecimal? = try {
                                when (operation) {
                                    "+" -> first.add(second)
                                    "-" -> first.subtract(second)
                                    "*" -> first.multiply(second)
                                    "/" -> first.divide(second, 32, RoundingMode.HALF_UP)
                                    else -> second
                                }
                            } catch (e: ArithmeticException) {
                                null
                            }

                            if (result != null) {
                                // First, simplify the result to check its true scale
                                val simplifiedResult = result.stripTrailingZeros()

                                // Check if the simplified result has more than 10 decimal places
                                val needsApproximation = simplifiedResult.scale() > 10
                                showApproximationIndicator = needsApproximation

                                // Round the result to 10 decimal places for display
                                val roundedResult = result.setScale(10, RoundingMode.HALF_UP)
                                displayText = roundedResult.stripTrailingZeros().toPlainString()
                            } else {
                                displayText = "Error"
                            }

                            firstNumber = ""
                            operation = ""
                        }
                        isResultShown = true
                    }
                ) { Text("=", fontSize = 24.sp) }
            }
        }
    }
}
