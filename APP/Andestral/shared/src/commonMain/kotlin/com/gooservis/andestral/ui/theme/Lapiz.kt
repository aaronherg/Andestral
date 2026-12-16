package com.gooservis.andestral.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import andestral.shared.generated.resources.Res
import andestral.shared.generated.resources.kalam_bold
import andestral.shared.generated.resources.patrick_hand
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.gooservis.andestral.presentation.component.papel
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.Font

data class ColoresLapiz(
    val oscuro: Boolean,
    val papel: Color,
    val hoja: Color,
    val grafito: Color,
    val suave: Color,
    val tenue: Color,
    val rojo: Color,
    val verde: Color,
    val azul: Color,
    val naranja: Color
)

val PapelClaro = ColoresLapiz(
    oscuro = false,
    papel = Color(0xFFF6F1E6),
    hoja = Color(0xFFFCF9F1),
    grafito = Color(0xFF2B2B2E),
    suave = Color(0xFF66666B),
    tenue = Color(0xFFB9B4A8),
    rojo = Color(0xFFB4453C),
    verde = Color(0xFF3F7A55),
    azul = Color(0xFF3D628F),
    naranja = Color(0xFFC9762B)
)

val PapelOscuro = ColoresLapiz(
    oscuro = true,
    papel = Color(0xFF17171A),
    hoja = Color(0xFF202025),
    grafito = Color(0xFFEDEAE1),
    suave = Color(0xFFAAA79F),
    tenue = Color(0xFF55545A),
    rojo = Color(0xFFE5867C),
    verde = Color(0xFF86C79C),
    azul = Color(0xFF8FB3E0),
    naranja = Color(0xFFE8A65E)
)

object TemaApp {
    var oscuro by mutableStateOf(false)
    var movimiento by mutableStateOf(true)
    val colores: ColoresLapiz get() = if (oscuro) PapelOscuro else PapelClaro
}

val LocalLapiz = compositionLocalOf { PapelClaro }
val LocalTrazo = compositionLocalOf<State<Int>> { mutableStateOf(0) }

val lapiz: ColoresLapiz
    @Composable get() = LocalLapiz.current

@Composable
fun letraTitulo(): FontFamily = FontFamily(Font(Res.font.kalam_bold, FontWeight.Bold))

@Composable
fun letraTexto(): FontFamily = FontFamily(Font(Res.font.patrick_hand))

@Composable
fun TemaLapiz(contenido: @Composable () -> Unit) {
    val colores = TemaApp.colores
    val cuadro = remember { mutableStateOf(0) }
    LaunchedEffect(TemaApp.movimiento) {
        while (TemaApp.movimiento) {
            delay(220)
            cuadro.value = (cuadro.value + 1) % 3
        }
        cuadro.value = 0
    }
    val texto = letraTexto()
    val esquema = if (colores.oscuro) darkColorScheme(
        primary = colores.grafito, background = colores.papel, surface = colores.hoja,
        onBackground = colores.grafito, onSurface = colores.grafito
    ) else lightColorScheme(
        primary = colores.grafito, background = colores.papel, surface = colores.hoja,
        onBackground = colores.grafito, onSurface = colores.grafito
    )
    val base = Typography()
    val tipografia = base.copy(
        bodyLarge = base.bodyLarge.copy(fontFamily = texto, letterSpacing = 0.2.sp),
        bodyMedium = base.bodyMedium.copy(fontFamily = texto),
        bodySmall = base.bodySmall.copy(fontFamily = texto),
        labelLarge = base.labelLarge.copy(fontFamily = texto),
        titleLarge = base.titleLarge.copy(fontFamily = letraTitulo())
    )
    CompositionLocalProvider(LocalLapiz provides colores, LocalTrazo provides cuadro) {
        MaterialTheme(colorScheme = esquema, typography = tipografia, content = contenido)
    }
}
