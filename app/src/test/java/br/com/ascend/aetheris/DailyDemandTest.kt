package br.com.ascend.aetheris

import android.app.NotificationManager
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], application = AscendApp::class)
class DailyDemandTest {
    private val day = "2026-12-01"
    private fun habit(id: String, name: String, xp: Int) = Habit(id = id, name = name, xp = xp, coins = 10, days = "1,2,3,4,5,6,7", created = "2026-11-01")
    private val habits = listOf(habit("ler", "Ler", 40), habit("treino", "Treino", 60), habit("med", "Meditação", 20))
    private fun done(h: Habit) = HabitRecord("${h.id}@$day", h.id, day, 1, 1, h.xp, h.coins, h.points, h.attribute, false, 0, h.category, h.unit, h.name)
    private fun state(records: List<HabitRecord> = emptyList()) =
        GameState(player = Player(name = "Senua"), habits = habits, records = records, ledger = listOf(lawMarker(true, day)))

    @Test fun noPendingHabitsMeansNoDemand() {
        val s = state(habits.map(::done))
        (0..2).forEach { assertNull(demandText(it, s, day)) }
    }

    @Test fun stageCopy() {
        val s = state()
        assertEquals("O tear espera", demandText(0, s, day)!!.first)
        assertEquals("3 fios abertos hoje.", demandText(0, s, day)!!.second)
        assertEquals("A tarde cai", demandText(1, s, day)!!.first)
        assertEquals("Faltam 3: Ler, Treino, Meditação.", demandText(1, s, day)!!.second)
        assertEquals("A névoa chega à meia-noite", demandText(2, s, day)!!.first)
        assertEquals("Se não tecer: −60 XP, −15 ◈.", demandText(2, s, day)!!.second)
        assertEquals("1 fio aberto hoje.", demandText(0, state(habits.drop(1).map(::done)), day)!!.second)
    }

    @Test fun lastStageWithoutLawHasNoAmount() {
        val s = state().copy(ledger = listOf(lawMarker(false, day)))
        assertEquals("Feche o dia antes da meia-noite.", demandText(2, s, day)!!.second)
    }

    @Test fun triggersSkipPastTimes() {
        val now = ZonedDateTime.of(2026, 12, 1, 19, 0, 0, 0, ZoneId.of("America/Sao_Paulo"))
        val t = nextDemandTriggers(now, defaultDemandTimes)
        assertEquals(listOf(2), t.map { it.first })
        assertEquals(LocalTime.of(21, 30), t.single().second.toLocalTime())
        assertEquals(3, nextDemandTriggers(now.withHour(8), defaultDemandTimes).size)
    }

    @Test fun invalidTimesFallBackToDefaults() {
        assertEquals(defaultDemandTimes, parseDemandTimes("25:99,x"))
        assertEquals(defaultDemandTimes, parseDemandTimes(null))
        assertEquals(listOf(LocalTime.of(9, 0), LocalTime.of(14, 15), LocalTime.of(22, 0)), parseDemandTimes("09:00,14:15,22:00"))
    }

    @Test fun receiverDoesNotNotifyWhenDayClosed() {
        val context = RuntimeEnvironment.getApplication()
        val nm = shadowOf(context.getSystemService(NotificationManager::class.java))
        Demands.notify(context, 2, state(habits.map(::done)), day)
        assertTrue(nm.allNotifications.isEmpty())
        Demands.notify(context, 2, state(), day)
        assertEquals(1, nm.allNotifications.size)
        assertEquals("cobranca", nm.allNotifications.single().channelId)
    }
}
