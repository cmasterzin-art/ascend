package br.com.ascend.aetheris

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Razão de contraste WCAG 2.x entre duas cores opacas. */
internal fun contrast(a: Color, b: Color): Double {
    val la = a.luminance().toDouble(); val lb = b.luminance().toDouble()
    return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05)
}

/** Trama de lã: urdidura e trama finas sobre o chão. Desligada no modo minimalista. */
fun Modifier.wovenGround(palette: NorthbornPalette, minimal: Boolean): Modifier =
    if (minimal) this else drawBehind {
        val ink = palette.inkPrimary.copy(alpha = if (palette.dark) .07f else .06f)
        val step = 3.dp.toPx(); val w = .6.dp.toPx()
        var x = 0f
        while (x < size.width) { drawLine(ink, Offset(x, 0f), Offset(x, size.height), w); x += step }
        var y = 0f; var row = 0
        while (y < size.height) {
            if (row % 2 == 0) drawLine(ink, Offset(0f, y), Offset(size.width, y), w)
            y += step; row++
        }
    }

/** Costura tracejada interna, a assinatura dos controles foscos de lã. */
fun Modifier.stitched(color: Color, inset: Dp = 3.dp): Modifier = drawBehind {
    val i = inset.toPx()
    if (size.width <= i * 4 || size.height <= i * 4) return@drawBehind
    val dash = 4.dp.toPx(); val gap = 3.dp.toPx()
    drawRoundRect(
        color, Offset(i, i), Size(size.width - 2 * i, size.height - 2 * i), CornerRadius(2.dp.toPx()),
        style = Stroke(1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, gap)))
    )
}

/** Divisor de costura: linha tracejada de 1 dp com respiro vertical (substitui trilhos de bronze). */
@androidx.compose.runtime.Composable
fun StitchRule(modifier: Modifier = Modifier) {
    val color = LocalNorthborn.current.hairlineStrong
    androidx.compose.foundation.Canvas(modifier.fillMaxWidth().height(13.dp)) {
        drawLine(color, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx())))
    }
}
