package br.com.ascend.aetheris

import android.appwidget.AppWidgetManager
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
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
@Config(sdk = [28], application = AscendApp::class, qualifiers = "w411dp-h891dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class WidgetLoomTest {
    private val app get() = RuntimeEnvironment.getApplication() as AscendApp
    private fun ago(n: Long) = LocalDate.parse(today()).minusDays(n).toString()
    private val habits = listOf("ler", "andar", "escrever").mapIndexed { i, id ->
        Habit(id = id, name = id.replaceFirstChar { it.uppercase() }, xp = 40, coins = 8, days = "1,2,3,4,5,6,7", created = "2026-01-01", position = i)
    }
    private fun rec(h: Habit, date: String) = HabitRecord("${h.id}@$date", h.id, date, 1, 1, h.xp, h.coins, 0, 0, false, 0, "", "vez", h.name)

    @After fun close() { app.database.close() }

    /** 3 hábitos diários; dias −2, −4, −6 vazios (podridão 2); hoje só "ler" feito. */
    private fun rotTwoState() = GameState(
        player = Player(name = "Eira"), habits = habits,
        records = habits.flatMap { h -> listOf(1L, 3L, 5L, 7L).map { rec(h, ago(it)) } } + rec(habits[0], today()),
        ledger = listOf(lawMarker(true, ago(8)))
    )

    @Test fun widgetShowsCountAndRotLabel() {
        val s = rotTwoState()
        assertEquals(2, rotLevel(s, today()))
        val v = HabitWidget.views(app, s, true).apply(app, FrameLayout(app))
        assertEquals("1 de 3", v.findViewById<TextView>(R.id.widget_loom_count).text.toString())
        assertEquals("Mofo nas tramas", v.findViewById<TextView>(R.id.widget_rot).text.toString())
        assertEquals(View.VISIBLE, v.findViewById<ImageView>(R.id.widget_loom).visibility)
        assertEquals(listOf("Tecido inteiro", "Bordas gastas", "Mofo nas tramas", "O tecido apodrece", "A névoa tomou o tear"), (0..4).map { rotLabel(it) })
    }

    @Test fun loomBitmapHasRequestedSize() {
        val rows = loomRows(rotTwoState(), today())
        val b = loomBitmap(rows, 600, 120, dark = true)
        assertEquals(600, b.width); assertEquals(120, b.height)
        val px = IntArray(b.width * b.height).also { b.getPixels(it, 0, b.width, 0, 0, b.width, b.height) }
        assertTrue(px.any { it != 0 })
    }

    @Test fun widgetUpdateRunsSettle() {
        runBlocking {
            app.repository.refresh(); app.repository.create(Player(name = "Eira"), listOf(habits[0]))
            app.database.dao().reward(lawMarker(true, ago(2)))
        }
        HabitWidget().onUpdate(app, AppWidgetManager.getInstance(app), intArrayOf())
        val deadline = System.currentTimeMillis() + 10000
        while (System.currentTimeMillis() < deadline && app.repository.state.value!!.ledger.none { it.id.startsWith("bleed:") }) {
            Shadows.shadowOf(android.os.Looper.getMainLooper()).idle(); Thread.sleep(50)
        }
        assertEquals(2, app.repository.state.value!!.ledger.count { it.id.startsWith("bleed:") && it.xp < 0 })
    }

    private fun shot(view: View, name: String, width: Int, height: Int) {
        view.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY))
        view.layout(0, 0, width, height)
        val bitmap = android.graphics.Bitmap.createBitmap(width, height, android.graphics.Bitmap.Config.ARGB_8888)
        view.draw(android.graphics.Canvas(bitmap))
        val file = File("build/reports/screenshots/1.8.0/$name.png"); file.parentFile!!.mkdirs()
        file.outputStream().use { bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test @Config(qualifiers = "w411dp-h891dp-night-mdpi") fun captureWidgetDark() {
        shot(HabitWidget.views(app, rotTwoState(), true).apply(app, FrameLayout(app)), "widget-escuro", 340, 320)
    }

    @Test @Config(qualifiers = "w411dp-h891dp-notnight-mdpi") fun captureWidgetLight() {
        shot(HabitWidget.views(app, rotTwoState(), true).apply(app, FrameLayout(app)), "widget-claro", 340, 320)
    }
}
