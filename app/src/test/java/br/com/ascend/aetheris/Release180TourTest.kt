package br.com.ascend.aetheris

import android.graphics.Bitmap
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.Density
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.lifecycle.ViewModelProvider
import kotlinx.coroutines.runBlocking
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.LocalDate

/** Capturas reais (Robolectric) da 1.8.0 em build/reports/screenshots/1.8.0/, copiadas depois para docs/screenshots/1.8.0/. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], application = AscendApp::class, qualifiers = "w360dp-h740dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Release180TourTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private val app get() = RuntimeEnvironment.getApplication() as AscendApp
    private val vm get() = ViewModelProvider(compose.activity)[GameViewModel::class.java]
    private fun ago(n: Long) = LocalDate.parse(today()).minusDays(n).toString()
    private val ler = Habit(id = "ler", name = "Ler as crônicas", xp = 40, coins = 8, days = "1,2,3,4,5,6,7", created = "2026-01-01", position = 0)
    private val andar = Habit(id = "andar", name = "Caminhar ao amanhecer", attribute = 1, color = 3, xp = 30, coins = 6, days = "1,2,3,4,5,6,7", created = "2026-01-01", position = 1)
    private val foco = Habit(id = "foco", name = "Foco profundo", type = 2, target = 60, unit = "minutos", color = 1, xp = 60, coins = 10, days = "1,2,3,4,5", created = "2026-01-01", position = 2)

    @After fun close() { compose.activityRule.scenario.close(); app.database.close() }
    private fun wait(test: () -> Boolean) {
        compose.waitUntil(15000) { Shadows.shadowOf(android.os.Looper.getMainLooper()).idle(); test() }
        compose.waitForIdle()
    }
    /** Captura a atividade e, se houver, o diálogo aberto por cima (diálogos ficam em outra janela). */
    private fun shot(name: String) {
        compose.waitForIdle()
        compose.runOnIdle {
            val view = compose.activity.window.decorView
            val b = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            val canvas = android.graphics.Canvas(b)
            view.draw(canvas)
            val dialog = org.robolectric.shadows.ShadowDialog.getLatestDialog()
            if (dialog != null && dialog.isShowing) {
                canvas.drawColor(0x99000000.toInt())
                val dv = dialog.window!!.decorView
                canvas.save(); canvas.translate((view.width - dv.width) / 2f, (view.height - dv.height) / 2f); dv.draw(canvas); canvas.restore()
            }
            val f = File("build/reports/screenshots/1.8.0/$name.png"); f.parentFile!!.mkdirs()
            f.outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }
    private fun dismissSnackbars() { compose.mainClock.advanceTimeBy(15_000); compose.waitForIdle() }

    /** Fixture: 3 hábitos, Lei desde 8 dias, falhas nos dias −2, −3 e −5 (podridão visível), "Ler" feito hoje. */
    private fun seed(theme: String = "dark", minimal: Boolean = false, introSeen: Boolean = true) {
        runBlocking { app.preferences.edit { it.clear(); it[stringPreferencesKey("theme")] = theme; it[booleanPreferencesKey("law_intro_seen")] = introSeen } }
        wait { app.repository.state.value != null }
        var ready = false
        vm.run {
            app.repository.create(Player(name = "Sigrid"), listOf(ler, andar, foco))
            vm.setting("reducedMotion", true); vm.setting("minimal", minimal)
            app.database.dao().reward(lawMarker(true, ago(8)))
            listOf(1L, 4L, 6L, 7L).forEach { n ->
                listOf(ler, andar).forEach { h ->
                    val d = ago(n); app.database.dao().record(HabitRecord("${h.id}@$d", h.id, d, 1, 1, h.xp, h.coins, 0, h.attribute, false, 0, "", "vez", h.name))
                }
            }
            app.repository.settle()
            app.repository.progress(ler, today(), 1)
            ready = true
        }
        wait { ready && vm.reducedMotion.value && compose.onAllNodesWithTag("loom").fetchSemanticsNodes().isNotEmpty() }
        val reward = compose.onAllNodesWithText("Continuar a jornada")
        if (reward.fetchSemanticsNodes().isNotEmpty()) { reward.onFirst().performClick(); compose.waitForIdle() }
        val close = compose.onAllNodesWithText("Fechar")
        if (close.fetchSemanticsNodes().isNotEmpty()) { close.onFirst().performClick(); compose.waitForIdle() }
        dismissSnackbars()
    }

    @Test fun darkTourWithLossesSettingsAndModules() {
        seed()
        assertTrue(lossEntries(app.repository.state.value!!).isNotEmpty())
        shot("01-jornada-escuro")
        compose.onNode(hasText("−", substring = true) and hasText("XP", substring = true) and hasClickAction()).performClick(); compose.waitForIdle()
        shot("02-livro-de-perdas")
        compose.onAllNodesWithText("Corrigir").onFirst().performClick(); compose.waitForIdle()
        shot("03-corrigir-dia-perdido")
        compose.onAllNodesWithContentDescription("Voltar").onLast().performClick(); compose.waitForIdle()
        compose.onAllNodesWithContentDescription("Voltar").onFirst().performClick(); compose.waitForIdle()
        compose.onNodeWithTag("nav:habits").performClick(); shot("04-habitos")
        compose.onNodeWithTag("nav:journey").performClick(); dismissSnackbars()
        compose.onNodeWithTag("journey_list").performScrollToNode(hasText("Mesa de Odin")); compose.onNodeWithText("Mesa de Odin").performClick(); shot("05-mesa-de-odin")
        compose.onNodeWithTag("nav:world").performClick(); compose.onNodeWithText("Crônicas").performClick()
        compose.onNodeWithText("Abrir Biblioteca de Mímir").performScrollTo().performClick(); shot("06-mimir")
        compose.onNodeWithText("Herói").performClick(); compose.onNodeWithContentDescription("Configurações").performClick()
        compose.onNodeWithText("Horários em HH:MM", substring = true).performScrollTo(); dismissSnackbars(); shot("07-configuracoes-lei")
        compose.onNodeWithContentDescription("Lei do Norte").performClick(); shot("08-desligar-lei")
    }

    @Test fun lightJourneyAndIntro() {
        seed(theme = "light", introSeen = false)
        shot("09-jornada-claro")
        compose.onNodeWithTag("journey_list").performScrollToNode(hasText("Ler a Lei"))
        compose.onNodeWithText("Ler a Lei").performClick(); shot("10-apresentacao-da-lei")
    }

    @Test fun minimalJourney() { seed(minimal = true); shot("11-jornada-minimalista") }

    @Test fun levelDropDialog() {
        seed()
        compose.runOnIdle { compose.activity.setContent { AscendTheme("dark") { LevelUp(GameEvent("A Lei do Norte foi aplicada", highlights = listOf("O fio se rompe · Nível 3")), {}) } } }
        shot("12-queda-de-nivel")
    }

    @Test @Config(qualifiers = "w320dp-h740dp-mdpi") fun narrowJourneyLargeText() {
        seed()
        compose.runOnIdle { compose.activity.setContent { val d = LocalDensity.current; CompositionLocalProvider(LocalDensity provides Density(d.density, 1.3f)) { Ascend() } } }
        wait { compose.onAllNodesWithTag("loom").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("loom-today-andar").assertIsDisplayed()
        shot("13-jornada-320-fonte-130")
    }
}
