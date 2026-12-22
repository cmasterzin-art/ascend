package br.com.ascend.aetheris

import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.lifecycle.ViewModelProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], application = AscendApp::class, qualifiers = "w360dp-h740dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class LossBookTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private val app get() = RuntimeEnvironment.getApplication() as AscendApp
    private val vm get() = ViewModelProvider(compose.activity)[GameViewModel::class.java]
    private fun ago(n: Long) = LocalDate.parse(today()).minusDays(n).toString()
    private val h = Habit(id = "ler", name = "Ler", xp = 40, coins = 8, days = "1,2,3,4,5,6,7", created = "2026-01-01")
    private fun bleed(n: Long, xp: Long, coins: Long) = Reward(bleedId("ler", ago(n)), xp = xp, coins = coins, date = ago(n), label = "Fio cortado · Ler")

    @Before fun setup() {
        runBlocking { app.preferences.edit { it.clear() } }
        wait { app.repository.state.value != null }
        vm.run { vm.setting("reducedMotion", true) }
        wait { vm.reducedMotion.value }
    }
    @After fun close() { compose.activityRule.scenario.close(); app.database.close() }
    private fun wait(test: () -> Boolean) {
        compose.waitUntil(15000) { Shadows.shadowOf(android.os.Looper.getMainLooper()).idle(); test() }
        compose.waitForIdle()
    }

    @Test fun entriesOnlyNonZeroNewestFirst() {
        val s = GameState(player = Player(name = "S"), habits = listOf(h),
            ledger = listOf(bleed(5, -20, -4), bleed(2, -40, -8), bleed(3, 0, 0), Reward("habit:ler@x", xp = 40)))
        val e = lossEntries(s)
        assertEquals(listOf(ago(2), ago(5)), e.map { it.date })
        assertEquals(LossEntry(ago(2), "ler", "Ler", -40, -8), e.first())
    }

    @Test fun correctOpensProgressEditorForThatDate() {
        var got: Pair<Habit, String>? = null
        val s = GameState(player = Player(name = "S"), habits = listOf(h), ledger = listOf(bleed(2, -40, -8), bleed(5, -20, -4)))
        compose.runOnIdle { compose.activity.setContent { AscendTheme("dark") { LossBookScreen(s) { hh, d -> got = hh to d } } } }
        compose.onNodeWithTag("loss-${ago(2)}-ler").performScrollTo()
        compose.onNode(hasText("Corrigir") and hasAnyAncestor(hasTestTag("loss-${ago(2)}-ler"))).performClick()
        assertEquals("ler" to ago(2), got?.let { it.first.id to it.second })
        compose.onNodeWithText("−60 XP · −12 ◈", substring = true).assertExists()
    }

    @Test fun emptyBookCopy() {
        val s = GameState(player = Player(name = "S"), habits = listOf(h))
        compose.runOnIdle { compose.activity.setContent { AscendTheme("dark") { LossBookScreen(s) { _, _ -> } } } }
        compose.onNodeWithText("Nenhum fio cortado. O tecido segue inteiro.").assertExists()
    }

    @Test fun disablingAsksConfirmation() {
        vm.run { app.repository.create(Player(name = "Senua"), listOf(h)) }
        wait { app.repository.state.value!!.player != null && lawState(app.repository.state.value!!.ledger)?.active == true }
        compose.runOnIdle { compose.activity.setContent { AscendTheme("dark") { val s = app.repository.state.collectAsStateValue(); LawSettingsSection(s, vm) } } }
        compose.onNodeWithContentDescription("Lei do Norte").performClick()
        compose.onNodeWithText("Desligar zera todas as perdas registradas. Religar começa hoje, sem retroativo.").assertExists()
        assertTrue(lawState(app.repository.state.value!!.ledger)!!.active)
        compose.onNodeWithText("Desligar a Lei").performClick()
        wait { lawState(app.repository.state.value!!.ledger)?.active == false }
    }

    @Test fun demandTimesAreEditable() {
        vm.run { app.repository.create(Player(name = "Senua"), listOf(h)) }
        wait { app.repository.state.value!!.player != null }
        compose.runOnIdle { compose.activity.setContent { AscendTheme("dark") { val s = app.repository.state.collectAsStateValue(); LawSettingsSection(s, vm) } } }
        compose.onNodeWithText("Última cobrança").performTextReplacement("22:15")
        wait { demandTimes(app)[2] == java.time.LocalTime.of(22, 15) }
    }

    @Test fun introShownOnceThenNever() {
        vm.run { app.repository.create(Player(name = "Senua"), listOf(h)) }
        wait { app.repository.state.value!!.player != null }
        compose.onNodeWithTag("journey_list").performScrollToNode(hasText("Ler a Lei"))
        compose.onNodeWithText("Ler a Lei").performClick()
        compose.onNodeWithText("Aceito a Lei").performClick()
        wait { runBlocking { app.preferences.data.first()[booleanPreferencesKey("law_intro_seen")] == true } }
        compose.onAllNodesWithText("Ler a Lei").assertCountEquals(0)
    }
}

@androidx.compose.runtime.Composable
private fun <T> kotlinx.coroutines.flow.StateFlow<T?>.collectAsStateValue(): T {
    val v = collectAsState()
    return v.value!!
}
