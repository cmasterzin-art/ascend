package br.com.ascend.aetheris

import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.random.Random

/** Fração máxima da altura que as veias alcançam, por nível de podridão (0–4). */
private val veilReach = floatArrayOf(0f, 0f, .18f, .28f, .40f)

/**
 * Podridão (1.8): veias de mofo que sobem das bordas inferior e laterais.
 * Desenhadas ATRÁS do conteúdo, para nunca cobrir o Tear nem os textos; a NavigationBar fica fora do alcance
 * porque o modificador é aplicado só ao corpo da Jornada. Determinístico (seed por nível): sem animação,
 * logo estático também com movimento reduzido. No modo minimalista, alfa pela metade.
 */
fun Modifier.rotVeil(level: Int, appearance: Appearance): Modifier {
    if (level < 2) return this
    return composed {
        val color = LocalNorthborn.current.rot
        val alpha = if (appearance.minimal) .5f else 1f
        drawBehind { drawRotVeins(level.coerceAtMost(4), color, alpha, appearance.dark) }
    }
}

private fun DrawScope.drawRotVeins(level: Int, color: Color, alpha: Float, dark: Boolean) {
    val reach = size.height * veilReach[level]
    val base = if (dark) .85f else .55f
    // Bruma de base: gradiente que sobe do rodapé.
    drawRect(
        Brush.verticalGradient(listOf(Color.Transparent, color.copy(alpha = base * .55f * alpha)), startY = size.height - reach, endY = size.height),
        topLeft = Offset(0f, size.height - reach)
    )
    val rnd = Random(4049 + level * 31)
    val unit = size.minDimension / 90f
    fun vein(from: Offset, dir: Offset, length: Float, width: Float, depth: Int) {
        val path = Path().apply { moveTo(from.x, from.y) }
        var p = from; var d = dir
        val steps = 9
        repeat(steps) {
            val turn = (rnd.nextFloat() - .5f) * .9f
            d = Offset(d.x + turn * d.y.let { if (it == 0f) 1f else it }, d.y + turn * d.x).let { v ->
                val n = kotlin.math.sqrt(v.x * v.x + v.y * v.y).coerceAtLeast(.001f); Offset(v.x / n, v.y / n)
            }
            p = Offset(p.x + d.x * length / steps, p.y + d.y * length / steps)
            path.lineTo(p.x, p.y)
            if (depth > 0 && rnd.nextFloat() < .28f) {
                val side = if (rnd.nextBoolean()) 1f else -1f
                vein(p, Offset(d.x + side * d.y * .8f, d.y - side * d.x * .8f), length * .45f, width * .6f, depth - 1)
            }
        }
        drawPath(path, color.copy(alpha = base * alpha), style = Stroke(width, cap = StrokeCap.Round))
    }
    val count = 3 + level * 2
    repeat(count) { i ->
        val x = size.width * (i + rnd.nextFloat()) / count
        vein(Offset(x, size.height), Offset(0f, -1f), reach * (.55f + rnd.nextFloat() * .45f), unit * (1.6f + rnd.nextFloat()), 2)
    }
    repeat(level) {
        val y = size.height - reach * rnd.nextFloat() * .9f
        vein(Offset(0f, y), Offset(1f, -.3f), size.width * (.08f + .04f * level), unit * 1.3f, 1)
        vein(Offset(size.width, y - unit * 6), Offset(-1f, -.3f), size.width * (.08f + .04f * level), unit * 1.3f, 1)
    }
}

/** Falas do Cronista por nível de podridão; nível 0 devolve "" (valem as falas habituais). */
fun rotLine(level: Int): String = when (level.coerceIn(0, 4)) {
    1 -> "Há fios frouxos na borda do tecido. Ainda se costuram com um dia inteiro."
    2 -> "O mofo chegou às tramas. Eu o vejo daqui, e você também."
    3 -> "O tecido apodrece onde ninguém o tocou. Cada dia aberto deixa a mancha mais funda."
    4 -> "A névoa tomou o tear. Teça um fio hoje, só um, e ela recua um passo."
    else -> ""
}

fun isLevelDrop(event: GameEvent): Boolean = event.highlights.any { it.startsWith("O fio se rompe") }

/** Nível anunciado num evento de queda, lido do destaque "O fio se rompe · Nível N". */
fun droppedLevel(event: GameEvent): Int? =
    event.highlights.firstOrNull { it.startsWith("O fio se rompe") }?.substringAfterLast("Nível ")?.trim()?.toIntOrNull()
