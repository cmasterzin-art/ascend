package br.com.ascend.aetheris

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.LocalTime

/** O Tear (1.8): cada hábito de hoje é um fio; cada dia, um ponto da trama. */
enum class Weave { WOVEN, PARTIAL, CUT, REST, IDLE }

data class LoomCell(val date: String, val weave: Weave, val stain: Float)

data class LoomRow(val habit: Habit, val cells: List<LoomCell>, val todayRecord: HabitRecord?)

private fun weaveOf(s: GameState, h: Habit, date: String, today: String): Weave {
    val r = s.record(h.id, date)
    return when {
        r?.complete == true -> Weave.WOVEN
        r != null && r.progress > 0 -> Weave.PARTIAL
        date in s.restDates -> Weave.REST
        !s.planned(h, date) -> Weave.IDLE
        date >= today -> Weave.IDLE
        else -> Weave.CUT
    }
}

fun loomRows(s: GameState, today: String, days: Int = 14, relaxed: Boolean = false): List<LoomRow> {
    val habits = if (relaxed && today !in s.restDates)
        s.habits.filter { !it.deleted && !it.archived && !it.paused }.sortedBy { it.position }
    else s.due(today)
    val law = lawState(s.ledger)?.active == true
    val rot = rotLevel(s, today)
    val cutStain = if (law) 0.35f + 0.65f * rot / 4f else 0f
    val start = LocalDate.parse(today).minusDays((days - 1).toLong())
    val dates = (0 until days).map { start.plusDays(it.toLong()).toString() }
    return habits.map { h ->
        val weaves = dates.map { weaveOf(s, h, it, today) }
        val cells = dates.mapIndexed { i, d ->
            val stain = when {
                weaves[i] == Weave.CUT -> cutStain
                rot >= 2 && (weaves.getOrNull(i - 1) == Weave.CUT || weaves.getOrNull(i + 1) == Weave.CUT) -> cutStain * 0.4f
                else -> 0f
            }
            LoomCell(d, weaves[i], stain)
        }
        LoomRow(h, cells, s.record(h.id, today))
    }
}

fun loomFooter(done: Int, total: Int, lastDemand: LocalTime?): String = when {
    total == 0 -> "Nenhum fio para hoje"
    done >= total -> "Dia tecido"
    lastDemand != null -> "$done de $total · a névoa chega às %02d:%02d".format(lastDemand.hour, lastDemand.minute)
    else -> "$done de $total · a névoa chega à meia-noite"
}

private data class LoomInk(val thread: Color, val cut: Color, val rest: Color, val idle: Color, val rot: Color, val stainAlpha: Float)

@Composable
private fun loomInk(): LoomInk {
    val nb = LocalNorthborn.current
    return LoomInk(nb.inkPrimary, nb.accentEmber, nb.inkTertiary, nb.hairline, nb.rot, if (nb.dark) .6f else .18f)
}

/** Desenha um ponto da trama numa caixa [size] com origem em [at]. */
private fun DrawScope.weaveCell(cell: LoomCell, at: Offset, size: Float, color: Color, ink: LoomInk) {
    val c = Offset(at.x + size / 2, at.y + size / 2)
    if (cell.stain > 0f) drawCircle(ink.rot.copy(alpha = (cell.stain * ink.stainAlpha).coerceIn(0f, 1f)), radius = size * 0.5f, center = c)
    val pad = size * 0.14f
    val w = size - 2 * pad
    val stroke = (size * 0.12f).coerceAtLeast(1f)
    when (cell.weave) {
        Weave.WOVEN -> drawRoundRect(color, Offset(at.x + pad, at.y + pad), Size(w, w), CornerRadius(size * 0.12f))
        Weave.PARTIAL -> {
            drawRoundRect(color.copy(alpha = .55f), Offset(at.x + pad, at.y + pad), Size(w, w), CornerRadius(size * 0.12f), style = androidx.compose.ui.graphics.drawscope.Stroke(stroke))
            drawRect(color, Offset(at.x + pad, c.y), Size(w, w / 2))
        }
        Weave.CUT -> {
            val gap = size * 0.18f
            drawLine(ink.cut.copy(alpha = .55f), Offset(at.x, c.y), Offset(c.x - gap, c.y), stroke)
            drawLine(ink.cut.copy(alpha = .55f), Offset(c.x + gap, c.y), Offset(at.x + size, c.y), stroke)
            val k = size * 0.2f
            drawLine(ink.cut, Offset(c.x - k, c.y - k), Offset(c.x + k, c.y + k), stroke)
            drawLine(ink.cut, Offset(c.x - k, c.y + k), Offset(c.x + k, c.y - k), stroke)
        }
        Weave.REST -> drawCircle(ink.rest, radius = size * 0.12f, center = c)
        Weave.IDLE -> drawCircle(ink.idle, radius = size * 0.07f, center = c)
    }
}

@Composable
private fun LoomCells(cells: List<LoomCell>, color: Color, cell: Dp, modifier: Modifier = Modifier) {
    val ink = loomInk()
    Canvas(modifier.size(cell * cells.size, cell)) {
        val px = cell.toPx()
        cells.forEachIndexed { i, c -> weaveCell(c, Offset(i * px, 0f), px, color, ink) }
    }
}

private fun weaveLabel(w: Weave) = when (w) {
    Weave.WOVEN -> "tecido"; Weave.PARTIAL -> "em curso"; Weave.CUT -> "cortado"; Weave.REST -> "descanso"; Weave.IDLE -> "aberto"
}

@Composable
fun Loom(rows: List<LoomRow>, footer: String, onWeave: (Habit) -> Unit, onOpen: (Habit) -> Unit) {
    val nb = LocalNorthborn.current
    val minimal = LocalAppearance.current.minimal
    Column(
        Modifier.fillMaxWidth().testTag("loom").clip(NorthbornShape.md).background(nb.surfaceBase)
            .then(if (minimal) Modifier.border(1.dp, nb.hairline, NorthbornShape.md) else Modifier.stitched(nb.hairlineStrong))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Eyebrow("O Tear · 14 dias", nb.inkSecondary)
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val cell = ((maxWidth - 52.dp) / 13).coerceIn(12.dp, 20.dp)
            Column {
                rows.forEachIndexed { index, row ->
                    val h = row.habit
                    if (index > 0) Box(Modifier.padding(vertical = 8.dp).fillMaxWidth().height(1.dp).background(nb.hairlineStrong))
                    val color = habitColor(h.color)
                    val today = row.cells.last()
                    Text(
                        if (LocalNarrativeNames.current && h.narrativeName.isNotBlank()) h.narrativeName else h.name,
                        Modifier.fillMaxWidth(), color = nb.inkPrimary, fontWeight = FontWeight.Medium,
                        style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis
                    )
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        LoomCells(row.cells.dropLast(1), color, cell,
                            Modifier.semantics { contentDescription = "${h.name}: ${row.cells.dropLast(1).count { it.weave == Weave.CUT }} fios cortados em 13 dias" })
                        Box(
                            Modifier.size(48.dp).testTag("loom-today-${h.id}")
                                .clickable(role = Role.Button, onClickLabel = if (h.type == 0 && today.weave != Weave.WOVEN) "Tecer" else "Abrir") {
                                    if (h.type == 0 && row.todayRecord?.complete != true) onWeave(h) else onOpen(h)
                                }
                                .semantics { contentDescription = "Hoje · ${h.name}"; stateDescription = weaveLabel(today.weave) },
                            contentAlignment = Alignment.Center
                        ) {
                            val woven = today.weave == Weave.WOVEN
                            Box(
                                Modifier.size(28.dp).clip(NorthbornShape.sm)
                                    .background(if (woven) color else Color.Transparent)
                                    .then(if (woven) Modifier else Modifier.stitched(if (today.weave == Weave.PARTIAL) color else nb.inkSecondary, inset = 1.dp))
                            ) {
                                if (today.weave == Weave.PARTIAL) Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().fillMaxHeight(.5f).background(color.copy(alpha = .8f)))
                            }
                        }
                    }
                }
            }
        }
        Text(footer, color = nb.inkSecondary, style = MaterialTheme.typography.labelMedium, fontSize = 12.5.sp)
    }
}

/** Faixa de 13 dias passados, sem a coluna de hoje (usada no cartão do hábito). */
@Composable
fun LoomStrip(row: LoomRow) {
    LoomCells(row.cells.dropLast(1), habitColor(row.habit.color), 10.dp,
        Modifier.semantics { contentDescription = "Últimos 13 dias de ${row.habit.name}" })
}

/** Soma (negativa) da sangria registrada nos últimos [days] dias, hoje incluído. */
fun recentBleed(s: GameState, today: String, days: Int = 7): Pair<Long, Long> {
    val from = LocalDate.parse(today).minusDays(days.toLong()).toString()
    val bleeds = s.ledger.filter { it.id.startsWith("bleed:") && it.date >= from }
    return bleeds.sumOf { it.xp } to bleeds.sumOf { it.coins }
}

/** Barra compacta da Jornada (1.8): data, moedas, nível e XP com a sangria da semana em garança. */
@Composable
fun JourneyBar(s: GameState, day: String, onLosses: () -> Unit) {
    val nb = LocalNorthborn.current
    val level = s.level
    val current = Progression.current(s.xp)
    val goal = Progression.requirement(level).coerceAtLeast(1)
    val (bleedXp, _) = recentBleed(s, day)
    Column(Modifier.fillMaxWidth().testTag("journey-bar"), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(displayDate(day), color = nb.inkSecondary, style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.weight(1f))
            Text("◈ ${s.coins}", color = nb.inkPrimary, style = MaterialTheme.typography.labelMedium)
            Text("Nível $level", color = nb.inkPrimary, fontFamily = SagaFont, fontSize = 16.sp)
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val fill = (current.toFloat() / goal).coerceIn(0f, 1f)
            val bleed = minOf((-bleedXp).toFloat() / goal, .3f, 1f - fill)
            val track = nb.hairline; val gain = nb.accentBronze; val loss = nb.accentEmber
            Canvas(Modifier.weight(1f).height(6.dp).semantics { contentDescription = "XP $current de $goal" }) {
                drawRect(track)
                drawRect(gain, size = Size(size.width * fill, size.height))
                if (bleed > 0f) {
                    val y = size.height / 2
                    drawLine(loss, Offset(size.width * fill, y), Offset(size.width * (fill + bleed), y), size.height,
                        pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 2.dp.toPx())))
                }
            }
            Text("$current/$goal XP", color = nb.inkSecondary, style = MaterialTheme.typography.labelMedium)
        }
        // XP abaixo de zero não some: aparece como dívida, que os próximos ganhos pagam antes de encher a barra.
        val owed = s.xpDebt
        if (bleedXp < 0 || owed > 0) Text(
            listOfNotNull(if (bleedXp < 0) "−${-bleedXp} XP · 7 dias" else null, if (owed > 0) "$owed XP em dívida" else null).joinToString(" · "), color = nb.accentEmber, style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.align(Alignment.End).heightIn(min = 48.dp).wrapContentHeight()
                .clickable(role = Role.Button, onClickLabel = "Abrir o Livro de Perdas", onClick = onLosses).padding(horizontal = 4.dp)
        )
    }
}
