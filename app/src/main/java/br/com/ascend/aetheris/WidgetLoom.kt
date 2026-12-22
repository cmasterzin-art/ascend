package br.com.ascend.aetheris

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.compose.ui.graphics.toArgb

/** Rótulos da podridão (0–4) no widget. */
fun rotLabel(level: Int): String = when (level.coerceIn(0, 4)) {
    0 -> "Tecido inteiro"
    1 -> "Bordas gastas"
    2 -> "Mofo nas tramas"
    3 -> "O tecido apodrece"
    else -> "A névoa tomou o tear"
}

/**
 * O Tear desenhado com Canvas Android para o widget (RemoteViews não roda Compose).
 * Mesmo vocabulário do [Loom]: fio cheio, meio fio, corte em garança, ponto cru, vazio e halo de mofo.
 */
fun loomBitmap(rows: List<LoomRow>, widthPx: Int, heightPx: Int, dark: Boolean): Bitmap {
    val bmp = Bitmap.createBitmap(widthPx.coerceAtLeast(1), heightPx.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
    if (rows.isEmpty()) return bmp
    val p = if (dark) NorthbornDarkPalette else NorthbornLightPalette
    val canvas = Canvas(bmp)
    val rowH = heightPx.toFloat() / rows.size
    val cell = minOf(rowH * .78f, widthPx * .6f / 14f)
    val gridW = cell * 14
    val nameW = widthPx - gridW - cell * .5f
    val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = p.inkPrimary.toArgb(); textSize = (rowH * .42f).coerceAtMost(cell * 1.1f); typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    }
    val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = (cell * .12f).coerceAtLeast(1f); strokeCap = Paint.Cap.ROUND }
    rows.forEachIndexed { r, row ->
        val cy = rowH * r + rowH / 2
        val name = row.habit.name
        val shown = if (text.measureText(name) <= nameW) name else {
            var n = name; while (n.isNotEmpty() && text.measureText("$n…") > nameW) n = n.dropLast(1); "$n…"
        }
        canvas.drawText(shown, 0f, cy - (text.ascent() + text.descent()) / 2, text)
        val color = habitColorFor(row.habit.color, dark).toArgb()
        row.cells.takeLast(14).forEachIndexed { i, c ->
            val x = widthPx - gridW + i * cell
            val cx = x + cell / 2
            val pad = cell * .14f
            val box = RectF(x + pad, cy - cell / 2 + pad, x + cell - pad, cy + cell / 2 - pad)
            if (c.stain > 0f) { fill.color = p.rot.copy(alpha = (c.stain * if (dark) .6f else .3f).coerceIn(0f, 1f)).toArgb(); canvas.drawCircle(cx, cy, cell * .72f, fill) }
            val today = i == 13
            when (c.weave) {
                Weave.WOVEN -> { fill.color = color; canvas.drawRoundRect(box, cell * .12f, cell * .12f, fill) }
                Weave.PARTIAL -> {
                    stroke.color = color; canvas.drawRoundRect(box, cell * .12f, cell * .12f, stroke)
                    fill.color = color; canvas.drawRect(box.left, cy, box.right, box.bottom, fill)
                }
                Weave.CUT -> {
                    stroke.color = p.accentEmber.toArgb(); val k = cell * .2f
                    canvas.drawLine(cx - k, cy - k, cx + k, cy + k, stroke); canvas.drawLine(cx - k, cy + k, cx + k, cy - k, stroke)
                }
                Weave.REST -> { fill.color = p.inkTertiary.toArgb(); canvas.drawCircle(cx, cy, cell * .12f, fill) }
                Weave.IDLE -> if (today) {
                    stroke.color = p.inkSecondary.toArgb(); canvas.drawRoundRect(box, cell * .12f, cell * .12f, stroke)
                } else { fill.color = p.hairlineStrong.toArgb(); canvas.drawCircle(cx, cy, cell * .08f, fill) }
            }
        }
    }
    return bmp
}
