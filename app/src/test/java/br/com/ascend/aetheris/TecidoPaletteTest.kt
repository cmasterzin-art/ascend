package br.com.ascend.aetheris

import org.junit.Assert.*
import org.junit.Test

class TecidoPaletteTest {
    private val palettes = listOf(NorthbornDarkPalette, NorthbornLightPalette)

    @Test fun inkContrastAA() = palettes.forEach { p ->
        assertTrue("ink/canvas ${p.dark}", contrast(p.inkPrimary, p.canvas) >= 4.5)
        assertTrue("ink/surface ${p.dark}", contrast(p.inkPrimary, p.surfaceBase) >= 4.5)
        assertTrue("secondary/surface ${p.dark}", contrast(p.inkSecondary, p.surfaceBase) >= 4.5)
    }

    @Test fun accentsReadableOnSurfaces() = palettes.forEach { p ->
        listOf(p.accentEmber, p.accentFjord, p.accentBronze, p.accentPatina).forEach {
            assertTrue("accent $it on ${p.dark}", contrast(it, p.surfaceBase) >= 3.0)
        }
    }

    @Test fun madderIsTheLossAndActionColor() {
        assertEquals(androidx.compose.ui.graphics.Color(0xFFB5432F), NorthbornDarkPalette.accentEmber)
        assertEquals(androidx.compose.ui.graphics.Color(0xFF8E2B1E), NorthbornLightPalette.accentEmber)
        assertNotEquals(NorthbornDarkPalette.canvas, NorthbornDarkPalette.rot)
    }

    @Test fun noMetalPlatesInSharedControls() = NorthbornButtonRole.values().forEach { role ->
        listOf(true, false).forEach { dark -> assertNull(plateResource(role, dark, minimal = false, enabled = true)) }
    }

    @Test fun contrastIsSymmetricAndBounded() {
        val black = androidx.compose.ui.graphics.Color.Black; val white = androidx.compose.ui.graphics.Color.White
        assertEquals(21.0, contrast(black, white), 0.01); assertEquals(contrast(white, black), contrast(black, white), 0.0)
        assertEquals(1.0, contrast(white, white), 0.0)
    }
}
