package br.com.ascend.aetheris

import android.graphics.Bitmap
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.edit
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

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], application = AscendApp::class, qualifiers = "w360dp-h740dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RotUiTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private val app get() = RuntimeEnvironment.getApplication() as AscendApp
    private fun ago(n: Long) = LocalDate.parse(today()).minusDays(n).toString()
    private val h = Habit(id = "ler", name = "Ler", xp = 40, coins = 8, days = "1,2,3,4,5,6,7", created = "2026-01-01")

    @Before fun setup() {
        runBlocking { app.preferences.edit { it.clear() } }
        wait { app.repository.state.value != null }
        vm.run { vm.setting("reducedMotion", true) }
        wait { vm.reducedMotion.value }
    }
    @After fun close() { app.database.close() }

    /** Desenha a janela num Bitmap e recorta os limites do nó com [tag] (captureToImage não redesenha no Robolectric). */
    private fun capture(tag: String): Bitmap {
        compose.waitForIdle()
        val r = compose.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot
        var out: Bitmap? = null
        compose.runOnIdle {
            val view = compose.activity.findViewById<android.view.View>(android.R.id.content)
            val full = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            view.draw(android.graphics.Canvas(full))
            out = Bitmap.createBitmap(full, r.left.toInt(), r.top.toInt(), r.width.toInt().coerceAtLeast(1), r.height.toInt().coerceAtLeast(1))
        }
        return out!!
    }
    private fun pixels(b: Bitmap) = IntArray(b.width * b.height).also { b.getPixels(it, 0, b.width, 0, 0, b.width, b.height) }

    private var veilLevel by mutableStateOf<Int?>(null)
    private fun showVeil() = compose.runOnIdle {
        compose.activity.setContent {
            AscendTheme("dark") {
                Box(Modifier.size(200.dp, 300.dp).background(LocalNorthborn.current.canvas).testTag("v")
                    .then(veilLevel?.let { Modifier.rotVeil(it, Appearance()) } ?: Modifier))
            }
        }
    }
    private fun veiled(level: Int?): IntArray {
        compose.runOnIdle { veilLevel = level }
        compose.waitForIdle()
        return pixels(capture("v"))
    }

    @Test fun levelZeroDrawsNothing() {
        showVeil(); assertArrayEquals(veiled(null), veiled(0))
    }

    @Test fun levelFourDrawsVeins() {
        showVeil(); assertFalse(veiled(0).contentEquals(veiled(4)))
    }

    @Test fun levelDropDialogCopy() {
        compose.runOnIdle { compose.activity.setContent {
            AscendTheme("dark") { LevelUp(GameEvent("A Lei do Norte foi aplicada", highlights = listOf("O fio se rompe · Nível 2")), {}) }
        } }
        compose.onNodeWithText("O fio se rompe").assertExists()
        compose.onNodeWithText("Você caiu para o nível 2").assertExists()
        compose.onNodeWithText("Você caiu para o nível", substring = true).assertExists()
        compose.onNodeWithText("Ver perdas").assertExists()
        assertTrue(isLevelDrop(GameEvent("x", highlights = listOf("O fio se rompe · Nível 2"))))
        assertFalse(isLevelDrop(GameEvent("x", level = 3, highlights = listOf("Nível 3 alcançado"))))
    }

    @Test fun rotLinesAreFixedPerLevel() {
        assertEquals("", rotLine(0))
        val lines = (1..4).map { rotLine(it) }
        assertTrue(lines.all { it.isNotBlank() }); assertEquals(4, lines.toSet().size)
    }

    private val vm get() = ViewModelProvider(compose.activity)[GameViewModel::class.java]
    private fun wait(test: () -> Boolean) {
        compose.waitUntil(15000) { Shadows.shadowOf(android.os.Looper.getMainLooper()).idle(); test() }
        compose.waitForIdle()
    }

    /** Monta o estado do jogo na Jornada e devolve a imagem do item "Jornada" da navegação. */
    private fun journeyWith(missed: Set<Long>, light: Boolean = false): Bitmap {
        if (light) runBlocking { app.preferences.edit { it[androidx.datastore.preferences.core.stringPreferencesKey("theme")] = "light" } }
        var ready = false
        vm.run {
            app.repository.create(Player(name = "Senua"), listOf(h))
            app.database.dao().reward(lawMarker(true, ago(8)))
            (1L..7L).filter { it !in missed }.forEach { n ->
                val d = ago(n)
                app.database.dao().record(HabitRecord("ler@$d", "ler", d, 1, 1, 40, 8, 0, 0, false, 0, "", "vez", "Ler"))
            }
            app.repository.settle(); ready = true
        }
        wait { ready && compose.onAllNodesWithTag("loom").fetchSemanticsNodes().isNotEmpty() }
        return capture("nav:journey")
    }

    private fun shot(name: String) {
        compose.waitForIdle()
        compose.runOnIdle {
            val view = compose.activity.findViewById<android.view.View>(android.R.id.content)
            val bitmap = Bitmap.createBitmap(view.width.coerceAtLeast(1), view.height.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
            view.draw(android.graphics.Canvas(bitmap))
            val file = File("build/reports/screenshots/1.8.0/$name.png")
            file.parentFile!!.mkdirs()
            file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    @Test fun veilNeverCoversNavigationAndCaptureRot4() {
        val rotted = journeyWith(missed = (1L..7L).toSet())
        assertEquals(4, rotLevel(app.repository.state.value!!, today()))
        shot("rot-4")
        vm.run { app.repository.setLaw(false) }
        compose.waitUntil(15000) { Shadows.shadowOf(android.os.Looper.getMainLooper()).idle(); rotLevel(app.repository.state.value!!, today()) == 0 }
        compose.waitForIdle()
        val clean = capture("nav:journey")
        assertArrayEquals(pixels(clean), pixels(rotted))
    }

    @Test fun captureRot0() { journeyWith(missed = emptySet()); assertEquals(0, rotLevel(app.repository.state.value!!, today())); shot("rot-0") }
    @Test fun captureRot2() { journeyWith(missed = setOf(2L, 4L, 6L)); assertEquals(2, rotLevel(app.repository.state.value!!, today())); shot("rot-2") }
    @Test fun captureRot4Light() { journeyWith(missed = (1L..7L).toSet(), light = true); shot("rot-4-claro") }
}
