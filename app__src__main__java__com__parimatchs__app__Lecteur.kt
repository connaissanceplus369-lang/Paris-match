package com.parimatchs.app

import com.google.mlkit.vision.text.Text
import kotlin.math.abs

private class El(val t: String, val cx: Int, val cy: Int, val top: Int, val bot: Int)

private val NUM = Regex("^\\d+[.,]\\d+$|^\\d{1,3}$")
private val DATE = Regex("^\\d{2}\\.\\d{2}\\.\\d{4}$")
private val MOT = Regex("^[\\p{L}\\d.'-]{2,}$")
private val BRUIT = Regex("^(vs|démarre|dans)$", RegexOption.IGNORE_CASE)

object Lecteur {
    private fun eq(t: String, k: String) = t.equals(k, true) || (k == "V1" && (t == "VI" || t == "Vl"))

    private fun valide(o: List<Double>?): Boolean {
        if (o == null || o.size < 3 || o.any { it < 1.01 || it > 500 }) return false
        val s = o.sumOf { 1.0 / it }
        return s > 0.97 && s < 1.3
    }

    private fun dessous(els: List<El>, lab: El, tol: Int, haut: Int): Double? =
        els.filter { it.cy > lab.cy && it.cy - lab.cy < haut && abs(it.cx - lab.cx) < tol && NUM.matches(it.t) }
            .minByOrNull { it.cy }?.t?.replace(',', '.')?.toDoubleOrNull()

    private fun trio(els: List<El>, a: String, b: String, c: String, tol: Int, haut: Int, sansNul: Boolean): List<Double>? {
        for (x in els.filter { eq(it.t, a) }.sortedBy { it.cy }) {
            val tr = maxOf(x.bot - x.top, 10)
            val y = els.firstOrNull { eq(it.t, c) && abs(it.cy - x.cy) < tr && it.cx > x.cx } ?: continue
            if (sansNul && els.any { it.t.equals("nul", true) && abs(it.cy - x.cy) < tr }) continue
            val m = els.firstOrNull { eq(it.t, b) && abs(it.cy - x.cy) < tr && it.cx > x.cx && it.cx < y.cx }
                ?: El(b, (x.cx + y.cx) / 2, x.cy, x.top, x.bot)
            val r = listOf(x, m, y).map { dessous(els, it, tol, haut) }
            if (r.all { it != null }) return r.map { it!! }
        }
        return null
    }

    private fun equipes(els: List<El>, w: Int): Pair<String, String>? {
        val tour = els.firstOrNull { it.t.equals("Tour", true) } ?: return null
        val d = els.firstOrNull { DATE.matches(it.t) } ?: return null
        val ws = els.filter { it.top > tour.bot && it.bot < d.top + 5 && MOT.matches(it.t) && !BRUIT.matches(it.t) }
        fun cote(g: (El) -> Boolean) =
            ws.filter(g).sortedWith(compareBy({ it.cy / 40 }, { it.cx })).joinToString(" ") { it.t }
        val h = cote { it.cx < w / 2 }
        val a = cote { it.cx >= w / 2 }
        return if (h.isNotEmpty() && a.isNotEmpty()) Pair(h, a) else null
    }

    fun lire(t: Text, w: Int, n: Int): Match? {
        val els = t.textBlocks.flatMap { it.lines }.flatMap { it.elements }.mapNotNull { e ->
            e.boundingBox?.let { El(e.text, it.centerX(), it.centerY(), it.top, it.bottom) }
        }
        val o = trio(els, "V1", "X", "V2", w / 10, w / 4, true)
        if (o == null || !valide(o)) return null
        var dc = trio(els, "1X", "12", "2X", w / 10, w / 4, false)
        if (dc != null && dc.any { it < 1.0 || it > 300.0 }) dc = null
        val d = Regex("(\\d{2})\\.(\\d{2})\\.\\d{4}\\s*\\(?(\\d{2}:\\d{2})").find(t.text)
        val e = equipes(els, w) ?: Pair("Match $n", "")
        val date = if (d != null) "${d.groupValues[1]}/${d.groupValues[2]} à ${d.groupValues[3]}" else ""
        return Match(e.first, e.second, o, dc, date)
    }
}
