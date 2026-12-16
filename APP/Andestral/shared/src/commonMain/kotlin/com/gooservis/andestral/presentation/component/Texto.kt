package com.gooservis.andestral.presentation.component

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.gooservis.andestral.ui.theme.lapiz
import com.gooservis.andestral.ui.theme.letraTexto
import com.gooservis.andestral.ui.theme.letraTitulo

@Composable
fun Titulo(texto: String, modifier: Modifier = Modifier, tamano: Int = 24, color: Color = lapiz.grafito, alineacion: TextAlign = TextAlign.Start) =
    Text(texto, modifier, color = color, fontFamily = letraTitulo(), fontWeight = FontWeight.Bold, fontSize = tamano.sp, lineHeight = (tamano * 1.25f).sp, textAlign = alineacion)

@Composable
fun Texto(texto: String, modifier: Modifier = Modifier, tamano: Int = 15, color: Color = lapiz.grafito, alineacion: TextAlign = TextAlign.Start, lineas: Int = Int.MAX_VALUE) =
    Text(texto, modifier, color = color, fontFamily = letraTexto(), fontSize = tamano.sp, lineHeight = (tamano * 1.3f).sp, textAlign = alineacion, maxLines = lineas, overflow = TextOverflow.Ellipsis)
