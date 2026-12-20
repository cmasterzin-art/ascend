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
    existing.values.filter { it.id !in out }.forEach { out[it.id] = it.copy(xp = 0, coins = 0) }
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
