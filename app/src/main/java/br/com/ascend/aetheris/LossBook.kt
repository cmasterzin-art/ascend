package br.com.ascend.aetheris

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.IsoFields

/** Uma linha do Livro de Perdas: um dia programado que sangrou. */
data class LossEntry(val date: String, val habitId: String, val name: String, val xp: Long, val coins: Long)

/** Só sangrias diferentes de zero, da mais recente para a mais antiga. */
fun lossEntries(s: GameState): List<LossEntry> = s.ledger
    .filter { it.id.startsWith("bleed:") && (it.xp != 0L || it.coins != 0L) }
    .map { r ->
        val habitId = r.id.removePrefix("bleed:").substringBeforeLast('@')
        LossEntry(r.date, habitId, s.habits.find { it.id == habitId }?.name ?: r.label.substringAfter("· ", r.label), r.xp, r.coins)
    }
    .sortedWith(compareByDescending<LossEntry> { it.date }.thenBy { it.name })

private fun weekLabel(date: String): String {
    val d = LocalDate.parse(date)
    val monday = d.minusDays((d.dayOfWeek.value - 1).toLong())
    return "Semana de ${displayDate(monday.toString()).substring(0, 5)} · ${d.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR)}"
}

@Composable
fun LossBookScreen(s: GameState, onCorrect: (Habit, String) -> Unit) {
    val nb = LocalNorthborn.current
    val entries = remember(s) { lossEntries(s) }
    val rows = remember(s) { loomRows(s, today(), relaxed = true).associateBy { it.habit.id } }
    Page {
        ChapterHeading("Livro de Perdas", "Cada fio cortado pela Lei do Norte. Corrija um registro esquecido e a perda some.", NorthbornChapter.Utility, Engraving.Tally)
        if (entries.isEmpty()) {
            Empty("Nenhum fio cortado. O tecido segue inteiro.")
            return@Page
        }
        Text("${entries.sumOf { it.xp }.signed()} XP · ${entries.sumOf { it.coins }.signed()} ◈",
            color = nb.accentEmber, fontFamily = SagaFont, fontSize = 24.sp)
        entries.groupBy { weekLabel(it.date) }.forEach { (week, list) ->
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Eyebrow(week, nb.inkSecondary)
                list.forEach { e ->
                    val habit = s.habits.find { it.id == e.habitId }
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("loss-${e.date}-${e.habitId}").semantics(mergeDescendants = true) {},
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(e.name, color = nb.inkPrimary, style = MaterialTheme.typography.bodyMedium)
                            Text("${displayDate(e.date)} · ${e.xp.signed()} XP · ${e.coins.signed()} ◈", color = nb.accentEmber, fontSize = 12.5.sp)
                            rows[e.habitId]?.let { LoomStrip(it) }
                        }
                        if (habit != null) NorthbornButton("Corrigir", { onCorrect(habit, e.date) }, role = NorthbornButtonRole.Tertiary)
                    }
                }
            }
        }
    }
}

private fun Long.signed() = if (this < 0) "−${-this}" else "$this"

/** Seção "Lei do Norte" das Configurações: chave com confirmação e os três horários da cobrança. */
@Composable
fun LawSettingsSection(s: GameState, vm: GameViewModel) {
    val nb = LocalNorthborn.current
    val context = LocalContext.current
    val law = lawState(s.ledger)
    var confirm by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        NorthbornEditorialHeader("Lei do Norte", accent = nb.accentEmber)
        Toggle("Lei do Norte", law?.active == true) { on -> if (on) vm.run { vm.repo.setLaw(true) } else confirm = true }
        Text(
            if (law?.active == true) "Dias programados e não cumpridos sangram XP e moedas: metade na primeira falha, três quartos na segunda, tudo da terceira em diante. O nível pode cair."
            else "A Lei está suspensa. Nenhuma ausência remove XP, níveis ou conquistas.",
            color = nb.inkSecondary, fontSize = 13.sp, lineHeight = 19.sp
        )
        val saved = remember { demandTimes(context) }
        val labels = listOf("Primeira cobrança", "Cobrança da tarde", "Última cobrança")
        val fields = remember { saved.map { mutableStateOf("%02d:%02d".format(it.hour, it.minute)) } }
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            labels.forEachIndexed { i, label ->
                FormField(fields[i].value, { v ->
                    fields[i].value = v
                    val parsed = runCatching { fields.map { LocalTime.parse(it.value.trim()) } }.getOrNull()
                    if (parsed != null && parsed.zipWithNext().all { (a, b) -> a < b }) {
                        saveDemandTimes(context, parsed); runCatching { Demands.schedule(context, s, parsed) }
                    }
                }, label, modifier = Modifier.fillMaxWidth())
            }
        }
        Text("Horários em HH:MM, em ordem. A última cobrança mostra quanto você perde se o dia não fechar.", color = nb.inkTertiary, fontSize = 12.sp, lineHeight = 18.sp)
    }
    if (confirm) AetherDialog(
        onDismissRequest = { confirm = false },
        title = "Desligar a Lei do Norte?",
        confirmButton = { NorthbornButton("Desligar a Lei", { confirm = false; vm.run { vm.repo.setLaw(false) } }, role = NorthbornButtonRole.Primary) },
        dismissButton = { NorthbornButton("Manter", { confirm = false }, role = NorthbornButtonRole.Tertiary) }
    ) {
        Text("Desligar zera todas as perdas registradas. Religar começa hoje, sem retroativo.", color = nb.inkPrimary)
    }
}

/** Apresentação da Lei, uma vez: faixa compacta na Jornada que abre o texto completo. */
@Composable
fun LawIntro(onAccept: () -> Unit, onSettings: () -> Unit = {}) {
    val nb = LocalNorthborn.current
    var open by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().testTag("law-intro").heightIn(min = 56.dp)
            .background(nb.surfaceBase, NorthbornShape.sm)
            .then(if (LocalAppearance.current.minimal) Modifier else Modifier.stitched(nb.accentEmber.copy(alpha = .55f)))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(Modifier.weight(1f)) {
            Text("A Lei do Norte", color = nb.inkPrimary, style = MaterialTheme.typography.titleSmall)
            Text("Dias perdidos agora custam XP e moedas.", color = nb.inkPrimary, style = MaterialTheme.typography.bodySmall)
        }
        NorthbornButton("Ler a Lei", { open = true }, role = NorthbornButtonRole.Tertiary)
    }
    if (open) AetherDialog(
        onDismissRequest = { open = false },
        title = "A partir de hoje, o tear cobra",
        confirmButton = { NorthbornButton("Aceito a Lei", { open = false; onAccept() }, role = NorthbornButtonRole.Primary) },
        dismissButton = { NorthbornButton("Desligar nas configurações", { open = false; onSettings() }, role = NorthbornButtonRole.Tertiary) }
    ) {
        Text("Cobrança · três avisos por dia enquanto houver fio aberto: meio-dia, fim da tarde e o último, antes da névoa.", color = nb.inkSecondary, fontSize = 13.sp, lineHeight = 19.sp)
        Text("Perda · cada dia programado não cumprido sangra 50% do XP e das moedas do hábito; 75% na segunda falha seguida; 100% da terceira em diante. O nível pode cair.", color = nb.inkSecondary, fontSize = 13.sp, lineHeight = 19.sp)
        Text("Podridão · quanto mais dias abertos na semana, mais o mofo sobe pelas bordas da Jornada. Dias tecidos o fazem recuar.", color = nb.inkSecondary, fontSize = 13.sp, lineHeight = 19.sp)
    }
}
