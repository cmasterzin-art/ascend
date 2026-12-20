package br.com.ascend.aetheris

import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.Density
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

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], application = AscendApp::class, qualifiers = "w360dp-h740dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class LoomUiTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private val app get() = RuntimeEnvironment.getApplication() as AscendApp
    private val vm get() = ViewModelProvider(compose.activity)[GameViewModel::class.java]
    private val simple = Habit(id = "ler", name = "Ler", xp = 40, created = "2026-01-01")
    private val timed = Habit(id = "foco", name = "Foco profundo", type = 2, target = 60, unit = "minutos", created = "2026-01-01")

    @Before fun setup() {
        runBlocking { app.preferences.edit { it.clear() } }
        wait { app.repository.state.value != null }
        vm.run { app.repository.create(Player(name = "Senua"), listOf(simple, timed)); vm.setting("reducedMotion", true) }
        wait { app.repository.state.value!!.player != null }
    }
    @After fun close() { compose.activityRule.scenario.close(); app.database.close() }
    private fun wait(test: () -> Boolean) {
        compose.waitUntil(15000) { Shadows.shadowOf(android.os.Looper.getMainLooper()).idle(); test() }
        compose.waitForIdle()
    }

    @Test fun tapTodayWeavesSimpleHabit() {
        compose.onNodeWithTag("loom-today-ler").performClick()
        wait { app.repository.state.value!!.records.any { it.habitId == "ler" && it.complete } }
    }

    @Test fun tapTodayOnTimedHabitOpensEditorInsteadOfCompleting() {
        compose.onNodeWithTag("loom-today-foco").performClick(); compose.waitForIdle()
        assertTrue(app.repository.state.value!!.records.none { it.habitId == "foco" })
    }

    @Test fun todayTargetIsAtLeast48dp() {
        compose.onNodeWithTag("loom-today-ler").assertHeightIsAtLeast(48.dp).assertWidthIsAtLeast(48.dp)
    }

    @Test fun loomIsInFirstViewportOfJourney() {
        val node = compose.onNodeWithTag("loom").assertIsDisplayed().fetchSemanticsNode()
        assertTrue(node.boundsInRoot.top < 740f * compose.density.density / 2)
        compose.onNodeWithText("0 de 2", substring = true).assertExists()
    }

    @Test @Config(qualifiers = "w320dp-h740dp-mdpi") fun loomAt320dpAndFont130() {
        compose.runOnIdle { compose.activity.setContent { val d = LocalDensity.current; CompositionLocalProvider(LocalDensity provides Density(d.density, 1.3f)) { Ascend() } } }
        compose.waitForIdle()
        compose.onNodeWithTag("loom-today-ler").assertIsDisplayed().assertWidthIsAtLeast(48.dp)
        compose.onNodeWithText("Foco profundo", useUnmergedTree = true).assertIsDisplayed()
    }
}
