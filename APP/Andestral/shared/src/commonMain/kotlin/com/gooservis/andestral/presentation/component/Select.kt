package com.gooservis.andestral.presentation.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gooservis.andestral.ui.theme.VerdeModernoStart

@Composable
fun Select(
    selectedOption: String,
    onOptionChange: (String) -> Unit,
    titulo: String,
    options: List<Pair<String, String>>,
    borderRadius: Int,
    borderColor: Brush,
    borderSize: Int = 2,
    textSize: Int,
    iconSize: Int,
    verticalPadding: Int,
    modifier: Modifier,
    isDisabled: Boolean = false
) {
    val expanded = remember {
        mutableStateOf(false)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .border(
                BorderStroke(borderSize.dp, borderColor),
                shape = RoundedCornerShape(borderRadius.dp)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = !isDisabled) {
                    expanded.value = !expanded.value
                }
                .padding(
                    horizontal = 16.dp,
                    vertical = verticalPadding.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = options
                    .find { it.first == selectedOption }
                    ?.second
                    ?: titulo,
                style = TextStyle(
                    color = Color.Gray,
                    fontSize = textSize.sp
                ),
                modifier = Modifier.weight(1f)
            )

            if (isDisabled) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = "Bloqueado",
                    tint = Color.Gray,
                    modifier = Modifier.size(iconSize.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.ArrowDropDown,
                    contentDescription = "Dropdown Arrow",
                    tint = VerdeModernoStart,
                    modifier = Modifier.size(iconSize.dp)
                )
            }
        }

        DropdownMenu(
            expanded = expanded.value && !isDisabled,
            onDismissRequest = {
                expanded.value = false
            },
            containerColor = Color(0xFF211823),
            modifier = Modifier
                .width(265.dp)
                .background(
                    color = Color(0xFF211823),
                    shape = RoundedCornerShape(borderRadius.dp)
                )
                .border(
                    BorderStroke(borderSize.dp, borderColor),
                    shape = RoundedCornerShape(borderRadius.dp)
                )
                .align(Alignment.TopStart)
        ) {
            options.forEach { (value, text) ->
                DropdownMenuItem(
                    onClick = {
                        onOptionChange(value)
                        expanded.value = false
                    },
                    text = {
                        Text(
                            text = text,
                            color = Color.White.copy(alpha = .86f)
                        )
                    }
                )
            }
        }
    }
}
