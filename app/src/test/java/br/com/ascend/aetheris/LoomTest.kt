package br.com.ascend.aetheris

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalTime

class LoomTest {
    private val day = "2026-12-14" // segunda-feira
    private fun d(n: Int) = "2026-12-%02d".format(n)
    private val h = Habit(id = "ler", name = "Ler", xp = 40, coins = 8, days = "1,2,3,4,5,6,7", created = "2026-11-01")
    private val q = Habit(id = "min", name = "Minutos", type = 2, target = 60, unit = "minutos", days = "1,2,3,4,5", created = "2026-11-01")
    private fun rec(habit: Habit, date: String, progress: Int = habit.target) =
        HabitRecord("${habit.id}@$date", habit.id, date, progress, habit.target, habit.xp, habit.coins, habit.points, habit.attribute, habit.proportional, habit.type, habit.category, habit.unit, habit.name)

    @Test fun cellsMapRecordsAndSchedule() {
        val s = GameState(player = Player(name = "S"), habits = listOf(h, q),
            records = listOf(rec(h, d(13)), rec(h, d(12), 0), rec(q, d(11), 30)),
            restDays = listOf(RestDay(d(10))), ledger = listOf(lawMarker(true, d(1))))
        val rows = loomRows(s, day).associateBy { it.habit.id }
        val ler = rows.getValue("ler").cells
        assertEquals(14, ler.size); assertEquals(day, ler.last().date); assertEquals(d(1), ler.first().date)
        assertEquals(Weave.WOVEN, ler.single { it.date == d(13) }.weave)
        assertEquals(Weave.CUT, ler.single { it.date == d(12) }.weave)
        assertEquals(Weave.REST, ler.single { it.date == d(10) }.weave)
        assertEquals(Weave.IDLE, ler.last().weave) // hoje ainda aberto
        val min = rows.getValue("min").cells
        assertEquals(Weave.PARTIAL, min.single { it.date == d(11) }.weave)
        assertEquals(Weave.IDLE, min.single { it.date == d(13) }.weave) // domingo fora da programação
    }

    @Test fun onlyTodaysHabitsBecomeRows() {
        val weekend = Habit(id = "fds", name = "Fim de semana", days = "6,7", created = "2026-11-01")
        val s = GameState(player = Player(name = "S"), habits = listOf(h, weekend))
        assertEquals(listOf("ler"), loomRows(s, day).map { it.habit.id })
        assertEquals(listOf("ler", "fds"), loomRows(s, day, relaxed = true).map { it.habit.id })
    }

    @Test fun stainGrowsNearCutsWithRot() {
        val s = GameState(player = Player(name = "S"), habits = listOf(h), ledger = listOf(lawMarker(true, d(1))))
        val cells = loomRows(s, day).single().cells
        assertTrue(cells.filter { it.weave == Weave.CUT }.all { it.stain > 0f })
        val clean = GameState(player = Player(name = "S"), habits = listOf(h), records = (1..13).map { rec(h, d(it)) }, ledger = listOf(lawMarker(true, d(1))))
        assertTrue(loomRows(clean, day).single().cells.all { it.stain == 0f })
    }

    @Test fun footerCopy() {
        assertEquals("Dia tecido", loomFooter(3, 3, null))
        assertEquals("1 de 3 · a névoa chega às 21:30", loomFooter(1, 3, LocalTime.of(21, 30)))
        assertEquals("1 de 3 · a névoa chega à meia-noite", loomFooter(1, 3, null))
        assertEquals("Nenhum fio para hoje", loomFooter(0, 0, null))
    }

    @Test fun recentBleedSumsLastSevenDays() {
        val s = GameState(player = Player(name = "S"), ledger = listOf(
            Reward(bleedId("ler", d(13)), xp = -20, coins = -4, date = d(13)),
            Reward(bleedId("ler", d(8)), xp = -10, coins = -2, date = d(8)),
            Reward(bleedId("ler", d(6)), xp = -99, coins = -9, date = d(6)),
            Reward("habit:ler@${d(13)}", xp = 40, date = d(13))))
        assertEquals(-30L to -6L, recentBleed(s, day))
    }
}
