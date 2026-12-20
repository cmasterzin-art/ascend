package br.com.ascend.aetheris

import java.time.LocalDate
import kotlin.math.roundToLong

/**
 * A Lei do Norte (1.8): hábitos programados e não cumpridos sangram XP e moedas.
 * Tudo aqui é puro; o repositório grava o resultado de [desiredBleeds] no ledger dentro do reconcile().
 */
const val LAW_ID = "law:north"
private const val BLEED_PREFIX = "bleed:"

data class LawState(val active: Boolean, val since: String)

fun lawState(ledger: List<Reward>): LawState? =
    ledger.find { it.id == LAW_ID }?.let { LawState(it.label.endsWith("ativa") && !it.label.endsWith("inativa"), it.date) }

fun lawMarker(active: Boolean, since: String): Reward =
    Reward(LAW_ID, date = since, label = if (active) "Lei do Norte · ativa" else "Lei do Norte · inativa")

fun bleedId(habitId: String, date: String): String = "$BLEED_PREFIX$habitId@$date"

fun bleedFactor(consecutiveMissesBefore: Int): Double = when (consecutiveMissesBefore) {
    0 -> 0.5
    1 -> 0.75
    else -> 1.0
}

/** Uma ocorrência programada de um hábito, com quantas falhas consecutivas a precederam. */
private data class Occurrence(val date: String, val record: HabitRecord?, val missesBefore: Int) {
    val complete get() = record?.complete == true
    val remainder get() = record?.let { 1.0 - it.progress.toDouble() / it.target.coerceAtLeast(1) } ?: 1.0
}

private fun recordIndex(s: GameState) = s.records.associateBy { it.habitId to it.date }

/** Ocorrências programadas de [h] dentro da Lei, de max(since, created) até [untilExclusive]. */
private fun occurrences(s: GameState, h: Habit, law: LawState, untilExclusive: String, index: Map<Pair<String, String>, HabitRecord>): List<Occurrence> {
    val start = maxOf(law.since, h.created)
    if (start >= untilExclusive) return emptyList()
    val out = mutableListOf<Occurrence>()
    var misses = 0
    var day = LocalDate.parse(start)
    val end = LocalDate.parse(untilExclusive)
    while (day < end) {
        val d = day.toString()
        if (s.planned(h, d)) {
            val o = Occurrence(d, index[h.id to d], misses)
            out += o
            misses = if (o.complete) 0 else misses + 1
        }
        day = day.plusDays(1)
    }
    return out
}

private fun loss(base: Int, o: Occurrence): Long = -(base * bleedFactor(o.missesBefore) * o.remainder).roundToLong()

fun desiredBleeds(s: GameState, today: String): List<Reward> {
    val law = lawState(s.ledger) ?: return emptyList()
    val existing = s.ledger.filter { it.id.startsWith(BLEED_PREFIX) }.associateBy { it.id }
    val out = linkedMapOf<String, Reward>()
    if (law.active) {
        val index = recordIndex(s)
        s.habits.forEach { h ->
            occurrences(s, h, law, today, index).forEach { o ->
                val id = bleedId(h.id, o.date)
                val prior = existing[id]
                out[id] = when {
                    o.complete -> Reward(id, date = o.date, label = "Fio cortado · ${h.name}")
                    prior != null && (prior.xp != 0L || prior.coins != 0L) -> prior
                    else -> Reward(id, xp = loss(h.xp, o), coins = loss(h.coins, o), date = o.date, label = "Fio cortado · ${h.name}")
                }
            }
        }
    }
    // Com a Lei ativa, uma perda gravada fica fixa mesmo se o dia deixar de ser programado (descanso retroativo,
    // marcador re-datado na restauração); só a correção do registro a zera. Com a Lei suspensa, tudo zera.
    existing.values.filter { it.id !in out }.forEach { r ->
        val key = r.id.removePrefix(BLEED_PREFIX)
        val corrected = s.records.any { it.habitId == key.substringBeforeLast('@') && it.date == key.substringAfterLast('@') && it.complete }
        out[r.id] = if (law.active && !corrected) r else r.copy(xp = 0, coins = 0)
    }
    return out.values.toList()
}

fun pendingLoss(s: GameState, today: String): Pair<Long, Long> {
    val law = lawState(s.ledger)?.takeIf { it.active } ?: return 0L to 0L
    val index = recordIndex(s)
    val tomorrow = LocalDate.parse(today).plusDays(1).toString()
    var xp = 0L; var coins = 0L
    s.habits.forEach { h ->
        occurrences(s, h, law, tomorrow, index).lastOrNull()?.takeIf { it.date == today && !it.complete }?.let {
            xp += loss(h.xp, it); coins += loss(h.coins, it)
        }
    }
    return xp to coins
}

/** Podridão 0–4 a partir dos 7 dias anteriores a [today] (hoje ainda não terminou). */
fun rotLevel(s: GameState, today: String): Int {
    val law = lawState(s.ledger)?.takeIf { it.active } ?: return 0
    val windowStart = LocalDate.parse(today).minusDays(7).toString()
    val scoped = law.copy(since = maxOf(law.since, windowStart))
    val index = recordIndex(s)
    val byDay = s.habits.flatMap { h -> occurrences(s, h, scoped, today, index) }.groupBy { it.date }
    val total = byDay.values.sumOf { it.size }
    if (total == 0) return 0
    val missRate = byDay.values.sumOf { day -> day.count { !it.complete } }.toDouble() / total
    var level = when {
        missRate < 0.15 -> 0
        missRate < 0.35 -> 1
        missRate < 0.55 -> 2
        missRate < 0.75 -> 3
        else -> 4
    }
    var run = 0; var longest = 0
    byDay.keys.sorted().forEach { d ->
        val empty = byDay.getValue(d).none { it.complete }
        run = if (empty) run + 1 else 0
        longest = maxOf(longest, run)
    }
    if (longest >= 2) level = (level + 1).coerceAtMost(4)
    return level
}


/** Testemunha da Lei: guarda, entre processos, o estado anterior a uma sangria que ninguém viu. */
interface LawWitness { fun get(): String?; fun put(value: String); fun clear() }
class MemoryLawWitness : LawWitness {
    private var v: String? = null
    override fun get() = v
    override fun put(value: String) { v = value }
    override fun clear() { v = null }
}

/** Só as linhas desejadas que diferem do que já está gravado. */
fun changedRows(desired: List<Reward>, existing: List<Reward>): List<Reward> {
    val byId = existing.associateBy { it.id }
    return desired.filter { byId[it.id] != it }
}

/** Maior nível já alcançado: as linhas `level:N` permanecem (com 0 moedas) depois de uma queda. */
fun peakLevel(s: GameState): Int =
    maxOf(s.level, s.ledger.filter { it.id.startsWith("level:") }.maxOfOrNull { it.id.substringAfter(':').toIntOrNull() ?: 0 } ?: 0)

/** Retrato líquido usado para avisar uma sangria que aconteceu sem ninguém olhando. */
data class LawSnapshot(val xp: Long, val coins: Long, val level: Int) {
    fun encode() = "$xp,$coins,$level"
    companion object {
        fun of(s: GameState) = LawSnapshot(s.ledger.sumOf { it.xp }, s.rawCoins, s.level)
        fun decode(v: String?) = v?.split(',')?.takeIf { it.size == 3 }?.let { (x, c, l) -> runCatching { LawSnapshot(x.toLong(), c.toLong(), l.toInt()) }.getOrNull() }
    }
}

fun lawEvent(base: LawSnapshot, now: LawSnapshot) = GameEvent(
    "A Lei do Norte foi aplicada",
    highlights = if (now.level < base.level) listOf("O fio se rompe · Nível ${now.level}") else emptyList()
)

fun rhythmText(relaxed: Boolean, lawActive: Boolean): String =
    if (relaxed && lawActive) "A jornada oferece hábitos ativos todos os dias. A Lei do Norte segue cobrando pela programação original, preservada no calendário."
    else if (relaxed) "A jornada oferece hábitos ativos todos os dias, sem cobrança por atraso. A programação original é preservada no calendário."
    else if (lawActive) "Dias não programados são descanso. Dias programados e não cumpridos sangram pela Lei do Norte."
    else "Dias não programados são descanso. Nenhuma ausência remove XP, níveis ou conquistas."

/** Testemunha persistente do app (SharedPreferences), para sobreviver ao processo morto à meia-noite. */
class PrefsLawWitness(context: android.content.Context) : LawWitness {
    private val prefs = context.getSharedPreferences("ascend_law", android.content.Context.MODE_PRIVATE)
    override fun get(): String? = prefs.getString("witness", null)
    override fun put(value: String) { prefs.edit().putString("witness", value).commit() }
    override fun clear() { if (prefs.contains("witness")) prefs.edit().remove("witness").commit() }
}
