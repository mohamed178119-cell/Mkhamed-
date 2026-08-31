package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.VideoTranslatorTheme
import java.text.DecimalFormat
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            VideoTranslatorTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CasioCalculatorApp()
                }
            }
        }
    }
}

private enum class Operation(val symbol: String) {
    Add("+"), Subtract("−"), Multiply("×"), Divide("÷")
}

@Composable
fun CasioCalculatorApp(modifier: Modifier = Modifier) {
    var display by remember { mutableStateOf("0") }
    var expression by remember { mutableStateOf("CASIO fx-991ES PLUS") }
    var storedValue by remember { mutableStateOf<Double?>(null) }
    var pendingOperation by remember { mutableStateOf<Operation?>(null) }
    var resetOnNextDigit by remember { mutableStateOf(false) }

    fun formatNumber(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "Error"
        return DecimalFormat("0.##########").format(value)
    }

    fun currentValue(): Double = display.replace(',', '.').toDoubleOrNull() ?: 0.0

    fun commitOperation(operation: Operation) {
        val current = currentValue()
        val result = storedValue?.let { previous ->
            when (pendingOperation) {
                Operation.Add -> previous + current
                Operation.Subtract -> previous - current
                Operation.Multiply -> previous * current
                Operation.Divide -> if (current == 0.0) Double.NaN else previous / current
                null -> current
            }
        } ?: current

        storedValue = result
        pendingOperation = operation
        display = formatNumber(result)
        expression = "${formatNumber(result)} ${operation.symbol}"
        resetOnNextDigit = true
    }

    fun calculateResult() {
        val previous = storedValue ?: return
        val current = currentValue()
        val operation = pendingOperation ?: return
        val result = when (operation) {
            Operation.Add -> previous + current
            Operation.Subtract -> previous - current
            Operation.Multiply -> previous * current
            Operation.Divide -> if (current == 0.0) Double.NaN else previous / current
        }
        expression = "${formatNumber(previous)} ${operation.symbol} ${formatNumber(current)} ="
        display = formatNumber(result)
        storedValue = null
        pendingOperation = null
        resetOnNextDigit = true
    }

    fun appendDigit(value: String) {
        display = when {
            resetOnNextDigit -> value
            display == "0" || display == "Error" -> value
            display.length < 14 -> display + value
            else -> display
        }
        resetOnNextDigit = false
    }

    fun scientific(action: String) {
        val value = currentValue()
        val result = when (action) {
            "sin" -> sin(Math.toRadians(value))
            "cos" -> cos(Math.toRadians(value))
            "tan" -> tan(Math.toRadians(value))
            "√" -> if (value < 0) Double.NaN else sqrt(value)
            "ln" -> if (value <= 0) Double.NaN else ln(value)
            "x²" -> value * value
            else -> value
        }
        expression = "$action($display)"
        display = formatNumber(result)
        resetOnNextDigit = true
    }

    val keys = listOf(
        "SHIFT", "MODE", "DEL", "AC",
        "sin", "cos", "tan", "÷",
        "ln", "√", "x²", "×",
        "7", "8", "9", "−",
        "4", "5", "6", "+",
        "1", "2", "3", "=",
        "0", ".", "ANS", "EXE"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF111827), Color(0xFF3F4658), Color(0xFF0B1020))
                )
            )
            .padding(18.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("casio_calculator"),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF202633)),
            elevation = CardDefaults.cardElevation(defaultElevation = 14.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("CASIO", color = Color.White, fontWeight = FontWeight.Black, fontSize = 28.sp)
                        Text("Scientific Calculator", color = Color(0xFFB8C2D8), fontSize = 12.sp)
                    }
                    Box(
                        modifier = Modifier
                            .size(width = 104.dp, height = 34.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF2F211A))
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFC9D2B3))
                        .padding(14.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(expression, color = Color(0xFF40503B), fontSize = 13.sp, maxLines = 1)
                    Text(
                        text = display,
                        color = Color(0xFF11180F),
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 38.sp,
                        maxLines = 1,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Text(
                    text = "حاسبة كاسيو أصلية بتصميم علمي وأزرار واقعية",
                    color = Color(0xFFE5E7EB),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(470.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    userScrollEnabled = false
                ) {
                    items(keys) { key ->
                        CalculatorKey(
                            label = key,
                            modifier = Modifier.aspectRatio(1.25f),
                            onClick = {
                                when (key) {
                                    "AC" -> {
                                        display = "0"
                                        expression = "CASIO fx-991ES PLUS"
                                        storedValue = null
                                        pendingOperation = null
                                        resetOnNextDigit = false
                                    }
                                    "DEL" -> display = display.dropLast(1).ifBlank { "0" }
                                    "." -> if (!display.contains('.')) display += "."
                                    "+" -> commitOperation(Operation.Add)
                                    "−" -> commitOperation(Operation.Subtract)
                                    "×" -> commitOperation(Operation.Multiply)
                                    "÷" -> commitOperation(Operation.Divide)
                                    "=" , "EXE" -> calculateResult()
                                    "ANS" -> resetOnNextDigit = true
                                    "sin", "cos", "tan", "√", "ln", "x²" -> scientific(key)
                                    "SHIFT", "MODE" -> expression = "$key ready"
                                    else -> appendDigit(key)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalculatorKey(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val isAccent = label in listOf("AC", "DEL")
    val isOperator = label in listOf("+", "−", "×", "÷", "=", "EXE")
    val isScientific = label in listOf("sin", "cos", "tan", "√", "ln", "x²", "SHIFT", "MODE", "ANS")

    Button(
        onClick = onClick,
        modifier = modifier.testTag("key_$label"),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = when {
                isAccent -> Color(0xFFB91C1C)
                isOperator -> Color(0xFF1D4ED8)
                isScientific -> Color(0xFF4B5563)
                else -> Color(0xFFE5E7EB)
            },
            contentColor = if (isScientific || isOperator || isAccent) Color.White else Color(0xFF111827)
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 5.dp)
    ) {
        Text(label, fontWeight = FontWeight.Bold, fontSize = if (label.length > 3) 12.sp else 18.sp)
    }
}
