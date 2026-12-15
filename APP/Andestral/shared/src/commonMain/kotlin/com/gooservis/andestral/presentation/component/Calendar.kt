package com.gooservis.andestral.presentation.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import com.gooservis.andestral.ui.theme.VerdeModernoEnd
import com.gooservis.andestral.ui.theme.VerdeModernoStart
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.time.Clock

@Composable
fun Calendar(
    label: String,
    selectedDate: String,
    onDateChange: (String) -> Unit,
    borderRadius: Int,
    borderColor: Brush,
    borderSize: Int = 2,
    textSize: Int,
    verticalPadding: Int,
    modifier: Modifier = Modifier
) {
    var isOpen by remember { mutableStateOf(false) }
    val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
    val normalizedDate = remember(selectedDate) {
        selectedDate
            .trim()
            .substringBefore('T')
            .substringBefore(' ')
    }
    val initial = remember(normalizedDate) {
        parseDate(normalizedDate, now.year, now.monthNumber, now.dayOfMonth)
    }

    var month by remember { mutableStateOf(initial.month) }
    var day by remember { mutableStateOf(initial.day) }
    var year by remember { mutableStateOf(initial.year) }

    val shape = RoundedCornerShape(borderRadius.dp)

    LaunchedEffect(month, year) {
        val maxDay = getDaysInMonth(year, month)
        if (day > maxDay) {
            day = maxDay
        }
    }

    LaunchedEffect(normalizedDate) {
        val parsed = parseDate(
            normalizedDate,
            now.year,
            now.monthNumber,
            now.dayOfMonth
        )
        year = parsed.year
        month = parsed.month
        day = parsed.day
    }

    Box(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .border(
                    BorderStroke(borderSize.dp, borderColor),
                    shape
                )
                .clickable {
                    isOpen = !isOpen
                }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 16.dp,
                        vertical = verticalPadding.dp
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = normalizedDate.ifEmpty { label },
                    fontSize = textSize.sp,
                    color = Color.White.copy(alpha = .68f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Icon(
                    imageVector = CalendarIcon,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = Color.White.copy(alpha = .68f)
                )
            }
        }

        if (isOpen) {
            Popup(
                alignment = Alignment.TopStart,
                onDismissRequest = {
                    isOpen = false
                }
            ) {
                DateWheelPopup(
                    modifier = Modifier.padding(top = 60.dp),
                    month = month,
                    day = day,
                    year = year,
                    onMonthChange = {
                        month = it
                    },
                    onDayChange = {
                        day = it
                    },
                    onYearChange = {
                        year = it
                    },
                    onCancel = {
                        isOpen = false
                    },
                    onDone = {
                        onDateChange(formatDate(year, month, day))
                        isOpen = false
                    }
                )
            }
        }
    }
}

@Composable
private fun DateWheelPopup(
    month: Int,
    day: Int,
    year: Int,
    onMonthChange: (Int) -> Unit,
    onDayChange: (Int) -> Unit,
    onYearChange: (Int) -> Unit,
    onCancel: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentYear = Clock.System
        .now()
        .toLocalDateTime(TimeZone.currentSystemDefault())
        .year
    val months = listOf(
        "Enero",
        "Febrero",
        "Marzo",
        "Abril",
        "Mayo",
        "Junio",
        "Julio",
        "Agosto",
        "Septiembre",
        "Octubre",
        "Noviembre",
        "Diciembre"
    )
    val days = (1..getDaysInMonth(year, month)).map {
        it.toString()
    }
    val years = ((currentYear - 80)..(currentYear + 20)).map {
        it.toString()
    }

    Column(
        modifier = modifier
            .width(340.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.98f))
            .border(
                BorderStroke(
                    0.8.dp,
                    Color.Black.copy(alpha = 0.08f)
                ),
                RoundedCornerShape(20.dp)
            )
            .padding(vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 14.dp,
                    vertical = 4.dp
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Cancelar",
                color = Color(0xFF64748B),
                fontSize = 13.sp,
                modifier = Modifier
                    .clickable {
                        onCancel()
                    }
                    .padding(6.dp)
            )
            Text(
                text = "Fecha",
                color = Color(0xFF111827),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Listo",
                color = Color(0xFF2563EB),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clickable {
                        onDone()
                    }
                    .padding(6.dp)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(184.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .align(Alignment.Center)
                    .background(Color(0xFFF8FAFC))
                    .border(
                        BorderStroke(
                            0.6.dp,
                            Color.Black.copy(alpha = 0.08f)
                        )
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp)
                    .align(Alignment.Center),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                WheelColumn(
                    items = months,
                    selectedIndex = month - 1,
                    onSelectedIndex = {
                        onMonthChange(it + 1)
                    },
                    modifier = Modifier.weight(1.35f)
                )
                WheelColumn(
                    items = days,
                    selectedIndex = day - 1,
                    onSelectedIndex = {
                        onDayChange(it + 1)
                    },
                    modifier = Modifier.weight(0.8f)
                )
                WheelColumn(
                    items = years,
                    selectedIndex = years
                        .indexOf(year.toString())
                        .coerceAtLeast(0),
                    onSelectedIndex = {
                        onYearChange(years[it].toInt())
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(184.dp)
            ) {
                drawLine(
                    color = Color.Black.copy(alpha = 0.12f),
                    start = Offset(
                        0f,
                        size.height / 2f - 21.dp.toPx()
                    ),
                    end = Offset(
                        size.width,
                        size.height / 2f - 21.dp.toPx()
                    ),
                    strokeWidth = 1.dp.toPx()
                )
                drawLine(
                    color = Color.Black.copy(alpha = 0.12f),
                    start = Offset(
                        0f,
                        size.height / 2f + 21.dp.toPx()
                    ),
                    end = Offset(
                        size.width,
                        size.height / 2f + 21.dp.toPx()
                    ),
                    strokeWidth = 1.dp.toPx()
                )
            }
        }
    }
}

@Composable
private fun WheelColumn(
    items: List<String>,
    selectedIndex: Int,
    onSelectedIndex: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) {
        return
    }

    var dragOffset by remember {
        mutableStateOf(0f)
    }
    val clampedIndex = selectedIndex.coerceIn(0, items.lastIndex)
    val itemHeightPx = 34f
    val dragSensitivity = 0.55f
    val dragSteps = (dragOffset / itemHeightPx).toInt()
    val visualOffset = dragOffset - (dragSteps * itemHeightPx)
    val progress = visualOffset / itemHeightPx

    Column(
        modifier = modifier
            .height(184.dp)
            .pointerInput(items.size, clampedIndex) {
                detectVerticalDragGestures(
                    onDragEnd = {
                        val steps = (dragOffset / itemHeightPx).roundToInt()
                        if (steps != 0) {
                            onSelectedIndex(
                                circularIndex(
                                    clampedIndex - steps,
                                    items.size
                                )
                            )
                        }
                        dragOffset = 0f
                    },
                    onVerticalDrag = { change, dragAmount ->
                        dragOffset += dragAmount * dragSensitivity
                        change.consume()
                    }
                )
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        (-2..2).forEach { offset ->
            val index = circularIndex(
                clampedIndex + offset - dragSteps,
                items.size
            )
            val distance = abs(offset + progress)
            val selected = distance < 0.5f
            val alpha = (1f - (distance * 0.34f))
                .coerceIn(0.18f, 1f)

            Text(
                text = items[index],
                color = Color(0xFF111827).copy(alpha = alpha),
                fontSize = if (selected) {
                    25.sp
                } else {
                    20.sp
                },
                fontWeight = if (selected) {
                    FontWeight.Medium
                } else {
                    FontWeight.Normal
                },
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .graphicsLayer {
                        translationY = visualOffset
                    }
                    .clickable {
                        onSelectedIndex(index)
                    }
            )
        }
    }
}

private fun circularIndex(
    index: Int,
    size: Int
): Int {
    return ((index % size) + size) % size
}

private data class ParsedDate(
    val year: Int,
    val month: Int,
    val day: Int
)

private fun parseDate(
    value: String,
    fallbackYear: Int,
    fallbackMonth: Int,
    fallbackDay: Int
): ParsedDate {
    val normalizedValue = value
        .trim()
        .substringBefore('T')
        .substringBefore(' ')
    val parts = normalizedValue.split("-")

    if (parts.size != 3) {
        return ParsedDate(
            fallbackYear,
            fallbackMonth,
            fallbackDay
        )
    }

    val year = parts.getOrNull(0)?.toIntOrNull() ?: fallbackYear
    val month = (
        parts.getOrNull(1)?.toIntOrNull() ?: fallbackMonth
        ).coerceIn(1, 12)
    val day = (
        parts.getOrNull(2)?.toIntOrNull() ?: fallbackDay
        ).coerceIn(
        1,
        getDaysInMonth(year, month)
    )

    return ParsedDate(year, month, day)
}

private fun formatDate(
    year: Int,
    month: Int,
    day: Int
): String {
    return "$year-${month.toString().padStart(2, '0')}-${day.toString().padStart(2, '0')}"
}

fun getDaysInMonth(
    year: Int,
    month: Int
): Int {
    return when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if (isLeapYear(year)) 29 else 28
        else -> 30
    }
}

fun isLeapYear(year: Int): Boolean {
    return (
        year % 4 == 0 && year % 100 != 0
        ) || year % 400 == 0
}

@Preview
@Composable
fun CalendarPreview() {
    var date by remember {
        mutableStateOf("2026-05-28")
    }

    Box(
        modifier = Modifier
            .width(360.dp)
            .background(Color(0xFF07111F))
            .padding(18.dp)
    ) {
        Calendar(
            label = "Fecha",
            selectedDate = date,
            onDateChange = {
                date = it
            },
            borderRadius = 14,
            borderColor = Brush.horizontalGradient(
                listOf(
                    VerdeModernoStart,
                    VerdeModernoEnd
                )
            ),
            borderSize = 1,
            textSize = 14,
            verticalPadding = 14
        )
    }
}

private val CalendarIcon: ImageVector
    get() {
        return ImageVector.Builder(
            name = "CalendarIcon",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveTo(7f, 2f)
                verticalLineTo(4f)
                horizontalLineTo(17f)
                verticalLineTo(2f)
                horizontalLineTo(19f)
                verticalLineTo(4f)
                horizontalLineTo(20f)
                curveTo(21.1f, 4f, 22f, 4.9f, 22f, 6f)
                verticalLineTo(20f)
                curveTo(22f, 21.1f, 21.1f, 22f, 20f, 22f)
                horizontalLineTo(4f)
                curveTo(2.9f, 22f, 2f, 21.1f, 2f, 20f)
                verticalLineTo(6f)
                curveTo(2f, 4.9f, 2.9f, 4f, 4f, 4f)
                horizontalLineTo(5f)
                verticalLineTo(2f)
                horizontalLineTo(7f)
                close()

                moveTo(4f, 9f)
                verticalLineTo(20f)
                horizontalLineTo(20f)
                verticalLineTo(9f)
                horizontalLineTo(4f)
                close()

                moveTo(4f, 6f)
                verticalLineTo(7f)
                horizontalLineTo(20f)
                verticalLineTo(6f)
                horizontalLineTo(4f)
                close()
            }
        }.build()
    }
