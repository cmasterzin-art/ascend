package br.com.ascend.aetheris

import androidx.room.Room
import kotlinx.coroutines.*
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.time.DayOfWeek
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], application = AscendApp::class)
class NorthLawRepositoryTest {
    private lateinit var db: GameDatabase
    private lateinit var repo: GameRepository
    private val witness = MemoryLawWitness()
    private fun ago(n: Long) = LocalDate.parse(today()).minusDays(n).toString()
    private val h = Habit(id = "ler", name = "Ler", xp = 40, coins = 8, days = "1,2,3,4,5,6,7", created = ago(40))
    private fun state() = repo.state.value!!
    private fun bleedRows() = state().ledger.filter { it.id.startsWith("bleed:") }
    private fun bleedXp() = bleedRows().sumOf { it.xp }

    @Before fun setUp() = runBlocking {
        db = Room.inMemoryDatabaseBuilder(RuntimeEnvironment.getApplication(), GameDatabase::class.java).allowMainThreadQueries().build()
        repo = GameRepository(db, witness = witness); repo.refresh(); repo.create(Player(name = "Senua", heroClass = 1), listOf(h))
    }
    @After fun tearDown() { db.close() }
    private suspend fun lawSince(days: Long) { db.dao().reward(lawMarker(true, ago(days))) }
    private suspend fun record(habit: Habit, date: String, progress: Int = habit.target) =
        db.dao().record(HabitRecord("${habit.id}@$date", habit.id, date, progress, habit.target, habit.xp, habit.coins, habit.points, habit.attribute, habit.proportional, habit.type, habit.category, habit.unit, habit.name))

    @Test fun firstReconcileCreatesActiveMarkerDatedToday() {
        assertEquals(LawState(true, today()), lawState(state().ledger))
        assertTrue(bleedRows().isEmpty())
    }

    @Test fun settleBleedsMissedDaysOnceAndIsIdempotent() = runBlocking {
        lawSince(3); repo.settle()
        assertEquals(3, bleedRows().size); assertEquals(-(20L + 30L + 40L), bleedXp())
        repo.settle(); repo.settle()
        assertEquals(3, bleedRows().size); assertEquals(-90L, bleedXp())
    }

    @Test fun longAbsenceEmitsSingleSummaryEvent() = runBlocking {
        val got = mutableListOf<GameEvent>()
        val job = launch(Dispatchers.Unconfined) { repo.events.collect { got += it } }
        lawSince(10); repo.settle(); repo.settle()
        job.cancel()
        assertEquals(1, got.size)
        assertEquals(10, bleedRows().size)
    }

    @Test fun correctingPastDayZeroesItsBleed() = runBlocking {
        lawSince(2); repo.settle()
        assertEquals(-50L, bleedXp())
        repo.progress(h, ago(1), h.target)
        val row = bleedRows().single { it.id == bleedId("ler", ago(1)) }
        assertEquals(0L, row.xp); assertEquals(0L, row.coins)
    }

    @Test fun levelCanDropAndLevelBonusIsWithdrawn() = runBlocking {
        val heavy = Habit(id = "forja", name = "Forja", xp = 400, coins = 0, days = "1,2,3,4,5,6,7", created = ago(40))
        repo.habit(heavy)
        repo.progress(h, today(), 1); val r = state().records.single { it.habitId == "ler" }
        repo.progress(h, today(), 1, r.copy(xp = 300)); assertEquals(3, state().level)
        record(h, ago(1))
        val got = mutableListOf<GameEvent>()
        val job = launch(Dispatchers.Unconfined) { repo.events.collect { got += it } }
        lawSince(1); repo.settle(); job.cancel()
        assertEquals(2, state().level)
        assertEquals(0L, state().ledger.single { it.id == "level:3" }.coins)
        assertTrue(got.single().highlights.contains("O fio se rompe · Nível 2"))
    }

    @Test fun coinsGoNegativeAsDebt() = runBlocking {
        lawSince(1); repo.settle()
        assertEquals(0L, state().coins); assertEquals(4L, state().debt)
    }

    @Test fun disableZeroesAndReenableIsNotRetroactive() = runBlocking {
        lawSince(3); repo.settle(); assertEquals(-90L, bleedXp())
        repo.setLaw(false)
        assertEquals(false, lawState(state().ledger)!!.active); assertEquals(0L, bleedXp())
        repo.setLaw(true)
        assertEquals(LawState(true, today()), lawState(state().ledger)); assertEquals(0L, bleedXp())
    }

    @Test fun scheduleChangeMidWindowUsesOldDays() = runBlocking {
        val weekdays = Habit(id = "semana", name = "Semana", xp = 40, coins = 0, days = "1,2,3,4,5", created = ago(40),
            scheduleHistory = "${ago(40)}|1,2,3,4,5|false;${ago(2)}|1,2,3,4,5,6,7|false")
        db.dao().habit(weekdays)
        lawSince(14); repo.settle()
        val rows = bleedRows().filter { it.id.startsWith("bleed:semana@") }.map { it.id.substringAfter('@') }.toSet()
        (3L..14L).map { ago(it) }.filter { LocalDate.parse(it).dayOfWeek >= DayOfWeek.SATURDAY }.forEach { assertFalse(it in rows) }
        assertTrue(ago(2) in rows && ago(1) in rows)
    }

    @Test fun importingBackupWithoutMarkerDoesNotBleedHistory() = runBlocking {
        lawSince(5); repo.settle()
        val old = state().copy(ledger = state().ledger.filterNot { it.id == LAW_ID || it.id.startsWith("bleed:") })
        repo.importState(old)
        assertEquals(LawState(true, today()), lawState(state().ledger))
        assertEquals(0L, bleedXp())
    }

    @Test fun backupRoundTripKeepsBleedRows() = runBlocking {
        lawSince(2); repo.settle()
        val back = Backup.decode(Backup.encode(state()))
        assertEquals(bleedRows().toSet(), back.ledger.filter { it.id.startsWith("bleed:") }.toSet())
        assertNotNull(back.ledger.find { it.id == LAW_ID })
    }

    private suspend fun dropToLevelTwo() {
        repo.habit(Habit(id = "forja", name = "Forja", xp = 400, coins = 0, days = "1,2,3,4,5,6,7", created = ago(40)))
        repo.progress(h, today(), 1); val r = state().records.single { it.habitId == "ler" }
        repo.progress(h, today(), 1, r.copy(xp = 300)); assertEquals(3, state().level)
        record(h, ago(1)); lawSince(1)
    }

    @Test fun levelDropSettledWithoutListenerIsShownToNextListener() = runBlocking {
        dropToLevelTwo()
        repo.settle()  // ninguém ouvindo: o processo do app estava morto
        assertEquals(2, state().level)
        val fresh = GameRepository(db, witness = witness); fresh.refresh()
        val got = mutableListOf<GameEvent>()
        val job = launch(Dispatchers.Unconfined) { fresh.events.collect { got += it } }
        fresh.settle(); fresh.settle(); job.cancel()
        assertEquals(1, got.size)
        assertTrue(got.single().highlights.contains("O fio se rompe · Nível 2"))
    }

    @Test fun settleWithoutNetLossEmitsNothing() = runBlocking {
        repo.progress(h, ago(1), h.target)
        val got = mutableListOf<GameEvent>()
        val job = launch(Dispatchers.Unconfined) { repo.events.collect { got += it } }
        lawSince(1); repo.settle(); job.cancel()
        assertEquals(1, bleedRows().size); assertEquals(0L, bleedXp())
        assertTrue(got.isEmpty())
    }

    @Test fun restOnPastDayKeepsFrozenBleed() = runBlocking {
        db.dao().player(state().player!!.copy(created = ago(40)))
        lawSince(2); repo.settle(); assertEquals(-50L, bleedXp())
        repo.rest(ago(1), true)
        assertEquals(-50L, bleedXp())
    }

    @Test fun importingActiveMarkerReDatesItWithoutBleedingTheGap() = runBlocking {
        lawSince(2); repo.settle(); assertEquals(-50L, bleedXp())
        val old = state().copy(ledger = state().ledger.map { if (it.id == LAW_ID) lawMarker(true, ago(10)) else it })
        repo.importState(old)
        assertEquals(LawState(true, today()), lawState(state().ledger))
        assertEquals(-50L, bleedXp()); assertEquals(2, bleedRows().size)
    }

    @Test fun xpBelowZeroIsShownAsDebt() = runBlocking {
        lawSince(1); repo.settle()
        assertEquals(0L, state().xp); assertEquals(20L, state().xpDebt)
    }

    @Test fun unchangedBleedRowsAreNotRewritten() {
        val a = Reward("bleed:a@1", xp = -10); val b = Reward("bleed:b@1", xp = -5)
        assertEquals(listOf(b.copy(xp = 0)), changedRows(listOf(a, b.copy(xp = 0)), listOf(a, b)))
    }
}
