package com.gooservis.andestral.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AndestralSearchBar(value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().height(54.dp).clip(RoundedCornerShape(18.dp)).background(Color(0xD9221924)).border(1.dp, Color.White.copy(.11f), RoundedCornerShape(18.dp)).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.Search, "Buscar", tint = Color.White.copy(.68f), modifier = Modifier.size(22.dp)); Spacer(Modifier.width(11.dp))
        BasicTextField(value, onValueChange, Modifier.weight(1f), singleLine = true, textStyle = TextStyle(Color.White, 13.sp), decorationBox = { inner -> Box { if (value.isBlank()) Text("Buscar", color = Color.White.copy(.42f), fontSize = 12.sp); inner() } })
        Icon(Icons.Filled.SmartToy, "Asistente", tint = Color.White.copy(.58f), modifier = Modifier.size(22.dp))
    }
}
