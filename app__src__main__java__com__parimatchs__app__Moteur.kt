package com.parimatchs.app

class Choix(val t: String, val o: Double, val p: Double)

class Match(val h: String, val a: String, val o: List<Double>, val dc: List<Double>?, val date: String) {
    val p: List<Double>
    val choix: Choix
    val nom: String get() = if (a.isEmpty()) h else "$h – $a"

    init {
        val s = o.sumOf { 1.0 / it }
        p = o.map { 1.0 / it / s }
        val i = p.indices.maxByOrNull { p[it] } ?: 0
        val ext = if (a.isEmpty()) "Équipe 2" else a
        var c = Choix(listOf(h, "Match nul", ext)[i], o[i], p[i])
        if (p[i] < 0.6 && dc != null) {
            val q = listOf(p[0] + p[1], p[0] + p[2], p[1] + p[2])
            val j = q.indices.maxByOrNull { q[it] } ?: 0
            c = Choix(listOf("$h ou nul", "Pas de match nul", "$ext ou nul")[j], dc[j], q[j])
        }
        choix = c
    }
}

class Coupon(val s: List<Match>) {
    val cote: Double = s.fold(1.0) { x, m -> x * m.choix.o }
    val chance: Double = s.fold(1.0) { x, m -> x * m.choix.p }
    val niveau: String
    val pari: Pair<String, String>

    init {
        val av = s.sumOf { it.choix.p } / s.size
        niveau = if (av >= 0.72) "Prudent" else if (av >= 0.55) "Équilibré" else "Audacieux"
        val n = s.size
        val comb = Pair("Pari combiné", "Tous les matchs doivent être gagnants : les cotes se multiplient.")
        pari = when {
            n == 1 -> Pair("Pari simple", "Un seul match : ton gain dépend d’une seule issue.")
            niveau == "Prudent" ->
                if (n >= 3 && s.all { it.choix.p >= 0.8 }) Pair("Pari à la chaîne", "Les paris sont joués à la suite, selon les règles du site.") else comb
            n == 4 && niveau == "Audacieux" ->
                Pair("Pari chanceux", "Toutes les combinaisons de tes 4 matchs sont jouées : un seul match gagnant peut déjà rapporter.")
            n >= 4 -> Pair("Pari système", "Plusieurs combinaisons de tes matchs sont jouées : tu peux gagner même si un match est perdu.")
            else -> comb
        }
    }
}

fun faireCoupons(ms: List<Match>, per: Int): List<Coupon> {
    val g = ms.sortedByDescending { it.choix.p }.chunked(per).toMutableList()
    if (g.size > 1 && g.last().size == 1 && per > 1) {
        val x = g.removeAt(g.size - 1)
        g[g.size - 1] = g.last() + x
    }
    return g.map { Coupon(it) }
}
