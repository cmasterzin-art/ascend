package br.com.ascend.aetheris

import org.junit.Assert.*
import org.junit.Test

class NorthLawTest {
    private val since = "2026-12-01"
    private val h = Habit(id = "ler", name = "Ler", xp = 40, coins = 8, days = "1,2,3,4,5,6,7", created = "2026-11-01")
    private fun rec(habit: Habit, date: String, progress: Int = habit.target) =
        HabitRecord("${habit.id}@$date", habit.id, date, progress, habit.target, habit.xp, habit.coins, habit.points, habit.attribute, habit.proportional, habit.type, habit.category, habit.unit, habit.name)
    private fun state(
        habits: List<Habit> = listOf(h),
        records: List<HabitRecord> = emptyList(),
        ledger: List<Reward> = listOf(lawMarker(true, since)),
        rest: List<RestDay> = emptyList()
    ) = GameState(player = Player(name = "Teste"), habits = habits, records = records, ledger = ledger, restDays = rest)
    private fun bleeds(s: GameState, today: String) = desiredBleeds(s, today).associateBy { it.id }

    @Test fun noLawNoBleed() = assertTrue(desiredBleeds(state(ledger = emptyList()), "2026-12-10").isEmpty())

    @Test fun markerRoundTrips() {
        assertEquals(LawState(true, since), lawState(listOf(lawMarker(true, since))))
        assertEquals(LawState(false, since), lawState(listOf(lawMarker(false, since))))
        assertNull(lawState(emptyList()))
        val m = lawMarker(true, since); assertEquals(LAW_ID, m.id); assertEquals(0L, m.xp + m.coins + m.points)
        assertEquals("Lei do Norte · ativa", m.label); assertEquals("Lei do Norte · inativa", lawMarker(false, since).label)
    }

    @Test fun missedDaysEscalate() {
        val b = bleeds(state(), "2026-12-04")
        assertEquals(-20L, b[bleedId("ler", "2026-12-01")]!!.xp); assertEquals(-4L, b[bleedId("ler", "2026-12-01")]!!.coins)
        assertEquals(-30L, b[bleedId("ler", "2026-12-02")]!!.xp)
        assertEquals(-40L, b[bleedId("ler", "2026-12-03")]!!.xp)
        assertEquals(-8L, b[bleedId("ler", "2026-12-03")]!!.coins)
        assertNull(b[bleedId("ler", "2026-12-04")])
        assertEquals("Fio cortado · Ler", b[bleedId("ler", "2026-12-01")]!!.label)
        assertEquals("2026-12-02", b[bleedId("ler", "2026-12-02")]!!.date)
    }

    @Test fun completedDayIsZeroAndResetsEscalation() {
        val b = bleeds(state(records = listOf(rec(h, "2026-12-02"))), "2026-12-04")
        assertEquals(-20L, b[bleedId("ler", "2026-12-01")]!!.xp)
        assertEquals(0L, b[bleedId("ler", "2026-12-02")]!!.xp); assertEquals(0L, b[bleedId("ler", "2026-12-02")]!!.coins)
        assertEquals(-20L, b[bleedId("ler", "2026-12-03")]!!.xp)
    }

    @Test fun partialProgressBleedsRemainder() {
        val t = h.copy(type = 2, target = 60, unit = "minutos")
        val b = bleeds(state(habits = listOf(t), records = listOf(rec(t, "2026-12-01", 30))), "2026-12-02")
        assertEquals(-10L, b[bleedId("ler", "2026-12-01")]!!.xp)
    }

    @Test fun nothingBeforeLawSinceOrHabitCreated() {
        val late = h.copy(created = "2026-12-03")
        val b = bleeds(state(habits = listOf(late), ledger = listOf(lawMarker(true, since))), "2026-12-05")
        assertEquals(setOf(bleedId("ler", "2026-12-03"), bleedId("ler", "2026-12-04")), b.keys)
        val early = bleeds(state(ledger = listOf(lawMarker(true, "2026-12-04"))), "2026-12-05")
        assertEquals(setOf(bleedId("ler", "2026-12-04")), early.keys)
    }

    @Test fun restDaysPausedArchivedDeletedNeverBleed() {
        // descanso em 02: não sangra, não zera a escalada; 03 é a 2ª falha consecutiva (×0,75)
        val rest = bleeds(state(rest = listOf(RestDay("2026-12-02"))), "2026-12-04")
        assertNull(rest[bleedId("ler", "2026-12-02")])
        assertEquals(-20L, rest[bleedId("ler", "2026-12-01")]!!.xp)
        assertEquals(-30L, rest[bleedId("ler", "2026-12-03")]!!.xp)
        listOf(h.copy(paused = true), h.copy(archived = true), h.copy(deleted = true)).forEach {
            assertTrue(desiredBleeds(state(habits = listOf(it)), "2026-12-05").isEmpty())
        }
    }

    @Test fun existingNonZeroBleedKeepsItsValues() {
        val old = Reward(bleedId("ler", "2026-12-01"), xp = -99, coins = -7, date = "2026-12-01", label = "Fio cortado · Ler")
        val b = bleeds(state(ledger = listOf(lawMarker(true, since), old)), "2026-12-02")
        assertEquals(-99L, b[old.id]!!.xp); assertEquals(-7L, b[old.id]!!.coins)
    }

    @Test fun inactiveLawZeroesEveryBleed() {
        val old = Reward(bleedId("ler", "2026-12-01"), xp = -20, coins = -4, date = "2026-12-01", label = "Fio cortado · Ler")
        val b = desiredBleeds(state(ledger = listOf(lawMarker(false, since), old)), "2026-12-05")
        assertEquals(listOf(old.id), b.map { it.id })
        assertEquals(0L, b.single().xp); assertEquals(0L, b.single().coins)
    }

    @Test fun rotLevelThresholds() {
        val today = "2026-12-10"
        val all = (3..9).map { rec(h, "2026-12-%02d".format(it)) }
        assertEquals(0, rotLevel(state(records = all), today))
        assertEquals(1, rotLevel(state(records = all.filterNot { it.date in setOf("2026-12-05", "2026-12-08") }), today))
        assertEquals(4, rotLevel(state(), today))
        // 3 de 7 perdidos (→2) com dois dias vazios seguidos (+1) → 3
        val three = all.filterNot { it.date in setOf("2026-12-04", "2026-12-05", "2026-12-08") }
        assertEquals(3, rotLevel(state(records = three), today))
        assertEquals(0, rotLevel(state(ledger = emptyList()), today))
    }

    @Test fun pendingLossForToday() {
        val other = Habit(id = "treino", name = "Treino", xp = 60, coins = 10, days = "1,2,3,4,5,6,7", created = "2026-11-01")
        val today = "2026-12-01"
        assertEquals(-50L to -9L, pendingLoss(state(habits = listOf(h, other)), today))
        assertEquals(-30L to -5L, pendingLoss(state(habits = listOf(h, other), records = listOf(rec(h, today))), today))
    }

    @Test fun bleedFactorSteps() {
        assertEquals(0.5, bleedFactor(0), 0.0); assertEquals(0.75, bleedFactor(1), 0.0)
        assertEquals(1.0, bleedFactor(2), 0.0); assertEquals(1.0, bleedFactor(9), 0.0)
    }
}

class LevelDropMemoryTest {
    @Test fun levelDropKeepsMilestonesRegionsAndTitles() {
        // Nível 5 alcançado no passado; bônus retirado (coins = 0) e XP atual de volta ao nível 1.
        val ledger = (2..5).map { Reward("level:$it", coins = 0, date = "2026-11-0$it", label = "Nível $it") }
        val s = GameState(player = Player(name = "Senua", created = "2026-11-01"), ledger = ledger)
        assertEquals(1, s.level); assertEquals(5, peakLevel(s))
        val ids = hallMemories(s).map { it.id }
        assertTrue("level:5" in ids)
        assertTrue("region:2" in ids)   // regionLevels[2] = 5
        assertTrue("title:5" in ids)
    }
}
