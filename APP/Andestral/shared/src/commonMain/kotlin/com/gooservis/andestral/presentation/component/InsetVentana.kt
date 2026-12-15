package com.gooservis.andestral.presentation.component

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

val LocalInsetVentana = compositionLocalOf<Dp> { 0.dp }

@Composable
fun Modifier.insetsApp(): Modifier = this.windowInsetsPadding(WindowInsets.safeDrawing).padding(top = LocalInsetVentana.current)
