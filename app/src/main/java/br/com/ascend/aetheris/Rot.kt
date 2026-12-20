package br.com.ascend.aetheris

import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.random.Random

/** Fração máxima da altura que o mofo alcança, por nível de podridão (0–4). */
private val veilReach = floatArrayOf(0f, 0f, .18f, .28f, .40f)

/**
 * Podridão (1.8): aglomerados de mofo nas bordas laterais e no rodapé, sem gradiente.
 * Desenhados ATRÁS do conteúdo, para nunca cobrir o Tear nem os textos; a NavigationBar fica fora do alcance
 * porque o modificador é aplicado só ao corpo da Jornada. Determinístico (seed por nível): sem animação,
 * logo estático também com movimento reduzido. No modo minimalista, alfa pela metade.
 */
fun Modifier.rotVeil(level: Int, appearance: Appearance): Modifier {
    if (level < 2) return this
    return composed {
        val color = LocalNorthborn.current.rot
        val alpha = if (appearance.minimal) .5f else 1f
        drawBehind { drawRotMold(level.coerceAtMost(4), color, alpha) }
    }
}

private fun DrawScope.drawRotMold(level: Int, color: Color, alpha: Float) {
    val reach = size.height * veilReach[level]
    val rnd = Random(4049 + level * 31)
    val dp = density
    val clusters = 6 * level
    repeat(clusters) { i ->
        // Distribui entre rodapé (metade) e as duas laterais, sempre dentro do alcance do nível.
        val center = when (i % 4) {
            0, 2 -> Offset(size.width * rnd.nextFloat(), size.height - reach * rnd.nextFloat() * .7f)
            1 -> Offset(size.width * rnd.nextFloat() * .12f, size.height - reach * rnd.nextFloat())
            else -> Offset(size.width * (1f - rnd.nextFloat() * .12f), size.height - reach * rnd.nextFloat())
        }
        val spread = (10f + rnd.nextFloat() * 18f) * dp
        repeat(12 + rnd.nextInt(19)) {
            val a = rnd.nextFloat() * 6.2832f
            val r = spread * kotlin.math.sqrt(rnd.nextFloat())
            val p = Offset(center.x + kotlin.math.cos(a) * r, center.y + kotlin.math.sin(a) * r)
            drawCircle(color.copy(alpha = (.25f + rnd.nextFloat() * .35f) * alpha), radius = (.8f + rnd.nextFloat() * 2.7f) * dp, center = p)
        }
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
