package app.khafi.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.khafi.data.Design
import app.khafi.data.History
import app.khafi.data.Material
import app.khafi.data.Tasbih
import app.khafi.data.onDay
import app.khafi.data.stats
import app.khafi.feel.Touch
import app.khafi.ui.motion.Anchor
import app.khafi.ui.motion.LocalHaptics
import app.khafi.ui.motion.Odometer
import app.khafi.ui.motion.SpringValue
import app.khafi.ui.motion.trimRoll
import app.khafi.ui.parts.Card
import app.khafi.ui.parts.Moving
import app.khafi.ui.parts.TopBar
import app.khafi.ui.parts.Words
import app.khafi.ui.parts.fadeTop
import app.khafi.ui.strand.bead
import app.khafi.ui.strand.rememberBeads
import app.khafi.ui.theme.Khafi
import app.khafi.ui.theme.bead
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.WeekFields
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.sqrt

private const val WEEKS = 5

@Composable
fun HistoryScreen(history: History, all: List<Tasbih>, material: Material, onBack: () -> Unit) {
    val colors = Khafi.colors
    val type = Khafi.type
    val today = remember { LocalDate.now().toEpochDay() }
    var day by rememberSaveable { mutableLongStateOf(today) }
    val stats = remember(history) { history.stats(today) }
    val count = history.onDay(day)
    val roll = remember { SpringValue(count.toFloat()) }
    LaunchedEffect(count) { roll.aim(count.toFloat(), 120f, 1f) }
    LaunchedEffect(Unit) { roll.run() }

    val scroll = rememberScrollState()
    Column(Modifier.fillMaxSize().background(colors.ground)) {
        TopBar("History", onBack)
        Column(
            Modifier.fadeTop(scroll).verticalScroll(scroll).navigationBarsPadding().padding(start = 20.dp, end = 20.dp, bottom = 32.dp),
            Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.padding(start = 4.dp, bottom = 8.dp)) {
                Odometer({ roll.value }, count, type.number.copy(fontSize = 88.sp), colors.ink, Modifier.trimRoll(), Anchor.Start, places = 5)
                Moving(day, align = Alignment.CenterStart) { Words(dayName(it, today), type.body, color = colors.mute) }
            }

            Card { DayGrid(history, today, day, material) { day = it } }

            val rows = history[day].orEmpty().filterValues { it > 0 }.toList().sortedByDescending { it.second }
            Card(Modifier.animateContentSize(spring(0.86f, 320f))) {
                if (rows.isEmpty()) {
                    Words(if (day == today) "Nothing yet today. One is enough to begin." else "Nothing counted this day.", type.body, color = colors.mute)
                }
                rows.forEach { (id, n) ->
                    val tasbih = all.firstOrNull { it.id == id }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(12.dp).clip(CircleShape).background((tasbih?.material ?: Material.Onyx).bead))
                        Words(tasbih?.name ?: "Removed", type.body, Modifier.padding(horizontal = 12.dp).weight(1f), maxLines = 1)
                        Words("$n", type.heading)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Stat("${stats.week}", "last 7 days", Modifier.weight(1f))
                Stat("${stats.total}", "all time", Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Stat("${stats.streak}", if (stats.streak == 1) "day in a row" else "days in a row", Modifier.weight(1f))
                Stat("${stats.best}", "longest run", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun Stat(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier.clip(Khafi.look.card).background(Khafi.colors.surface).padding(20.dp)) {
        Words(value, Khafi.type.title, maxLines = 1)
        Words(label, Khafi.type.label, color = Khafi.colors.mute)
    }
}

/**
 * Five weeks of days. Slide a finger across and each day clicks as it is passed.
 * Strand threads them as beads that grow with the count, Ring fills circles.
 */
@Composable
private fun DayGrid(history: History, today: Long, selected: Long, material: Material, onSelect: (Long) -> Unit) {
    val haptics = LocalHaptics.current
    val colors = Khafi.colors
    val strand = Khafi.look.design == Design.Strand
    val beads = rememberBeads(material)
    val locale = LocalConfiguration.current.locales[0]
    val weekStart = remember(locale) { WeekFields.of(locale).firstDayOfWeek }
    val first = remember(today, weekStart) {
        val date = LocalDate.ofEpochDay(today)
        val into = Math.floorMod(date.dayOfWeek.value - weekStart.value, 7)
        today - into - (WEEKS - 1) * 7
    }
    val most = remember(history) { (first..today).maxOf { history.onDay(it) }.coerceAtLeast(33) }
    val enter = remember { Animatable(0f) }
    LaunchedEffect(Unit) { enter.animateTo(1f, spring(0.62f, 70f)) }
    val current by rememberUpdatedState(selected)

    Row {
        repeat(7) {
            Words(
                weekStart.plus(it.toLong()).getDisplayName(TextStyle.NARROW, locale),
                Khafi.type.label.copy(textAlign = TextAlign.Center),
                Modifier.weight(1f),
                color = colors.mute,
            )
        }
    }
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(48.dp * WEEKS)
            .semantics { contentDescription = "Calendar, ${dayName(selected, today)}, ${history.onDay(selected)} counted" }
            .pointerInput(first, today) {
                fun pick(at: Offset) {
                    val column = (at.x / size.width * 7).toInt().coerceIn(0, 6)
                    val row = (at.y / size.height * WEEKS).toInt().coerceIn(0, WEEKS - 1)
                    val day = (first + row * 7 + column).coerceAtMost(today)
                    if (day != current) {
                        haptics.touch(Touch.Detent)
                        onSelect(day)
                    }
                }
                awaitEachGesture {
                    val down = awaitFirstDown()
                    pick(down.position)
                    while (true) {
                        val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break
                        pick(change.position)
                        change.consume()
                    }
                }
            },
    ) {
        val cell = size.width / 7
        val line = size.height / WEEKS
        fun sag(x: Float) = sin(x / size.width * PI.toFloat()) * 7.dp.toPx() * enter.value
        for (week in 0 until WEEKS) {
            val base = line * (week + 0.42f)
            if (strand) {
                val cord = Path().apply {
                    moveTo(0f, base)
                    for (i in 1..28) (size.width * i / 28).let { lineTo(it, base + sag(it)) }
                }
                drawPath(cord, colors.ink, 0.4f, Stroke(2.dp.toPx()))
            }
            for (weekday in 0..6) {
                val day = first + week * 7 + weekday
                if (day > today) continue
                val x = cell * (weekday + 0.5f)
                val at = Offset(x, base + if (strand) sag(x) else 0f)
                val n = history.onDay(day)
                val late = ((enter.value * 1.7f) - (week * 7 + weekday) / 35f * 0.7f).coerceIn(0f, 1.15f)
                val full = sqrt(n / most.toFloat()).coerceAtMost(1f)
                val reach = 19.dp.toPx()
                when {
                    n == 0 -> drawCircle(if (strand) colors.ink else colors.line, (if (strand) 4.dp else 5.dp).toPx() * late, at, alpha = if (strand) 0.55f else 1f)
                    strand -> bead(beads, day.toInt(), at, (18.dp.toPx() + 18.dp.toPx() * full) * late, colors, material.bead)
                    else -> drawCircle(colors.accent, (7.dp.toPx() + 11.dp.toPx() * full) * late, at, alpha = 0.35f + 0.65f * full)
                }
                if (day == selected) drawCircle(colors.ink, reach + 2.dp.toPx(), at, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
            }
        }
    }
}

private fun dayName(day: Long, today: Long): String = when (day) {
    today -> "Today"
    today - 1 -> "Yesterday"
    else -> LocalDate.ofEpochDay(day).format(DateTimeFormatter.ofPattern("EEEE d MMMM"))
}
