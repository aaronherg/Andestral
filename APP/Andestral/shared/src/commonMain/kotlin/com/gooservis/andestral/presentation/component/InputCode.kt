package com.gooservis.andestral.presentation.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gooservis.andestral.ui.theme.SecondaryText

@Composable
fun InputCode(
    value: String,
    onValueChange: (String) -> Unit,
    borderRadius: Int,
    borderColor: Brush,
    borderSize: Int,
    textSize: Int,
    verticalPadding: Int,
    type: String,
    isDisabled: Boolean,
    cantidad: Int,
    modifier: Modifier = Modifier.fillMaxWidth()
) {
    val safeCantidad = cantidad.coerceAtLeast(1)
    val normalizedValue = value.take(safeCantidad).uppercase()
    val focusRequesters = remember(safeCantidad) { List(safeCantidad) { FocusRequester() } }

    LaunchedEffect(Unit) {
        focusRequesters.firstOrNull()?.requestFocus()
    }

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val spacing = 8.dp
        val availableCellWidth = (maxWidth - spacing * (safeCantidad - 1)) / safeCantidad
        val cellSize = minOf(52.dp, availableCellWidth)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(safeCantidad) { index ->
                val char = normalizedValue.getOrNull(index)?.toString().orEmpty()

                BasicTextField(
                    value = char,
                    onValueChange = { newValue ->
                        if (!isDisabled) {
                            val nextChar = newValue.lastOrNull()?.uppercaseChar()?.toString().orEmpty()
                            val accepted = when (type) {
                                "Number" -> nextChar.isEmpty() || nextChar.all { it.isDigit() }
                                else -> nextChar.length <= 1
                            }
                            if (accepted) {
                                val chars = normalizedValue.padEnd(safeCantidad).toMutableList()
                                if (nextChar.isEmpty()) {
                                    chars[index] = ' '
                                    onValueChange(chars.joinToString("").replace(" ", ""))
                                    focusRequesters.getOrNull(index - 1)?.requestFocus()
                                } else {
                                    chars[index] = nextChar.first()
                                    onValueChange(chars.joinToString("").replace(" ", ""))
                                    focusRequesters.getOrNull(index + 1)?.requestFocus()
                                }
                            }
                        }
                    },
                    enabled = !isDisabled,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = if (isDisabled) Color.Gray else SecondaryText,
                        fontSize = textSize.sp,
                        textAlign = TextAlign.Center
                    ),
                    decorationBox = { innerTextField ->
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            innerTextField()
                        }
                    },
                    keyboardOptions = KeyboardOptions.Default.copy(
                        keyboardType = if (type == "Number") KeyboardType.Number else KeyboardType.Text
                    ),
                    modifier = Modifier
                        .size(cellSize)
                        .focusRequester(focusRequesters[index])
                        .onKeyEvent { event ->
                            if (event.type == KeyEventType.KeyDown && event.key == Key.Backspace && char.isEmpty()) {
                                focusRequesters.getOrNull(index - 1)?.requestFocus()
                                true
                            } else {
                                false
                            }
                        }
                        .border(
                            BorderStroke(borderSize.dp, borderColor),
                            RoundedCornerShape(borderRadius.dp)
                        )
                        .padding(vertical = verticalPadding.dp)
                )
            }
        }
    }
}
