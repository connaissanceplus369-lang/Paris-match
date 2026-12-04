package com.parimatchs.app

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.Locale
import java.util.concurrent.CopyOnWriteArrayList

class MainActivity : AppCompatActivity() {
    private val ms = CopyOnWriteArrayList<Match>()
    private val vert = Color.parseColor("#0F3D2E")
    private val or = Color.parseColor("#E3A72F")
    private val creme = Color.parseColor("#FBF8F0")
    private val encre = Color.parseColor("#16231C")
    private val rouge = Color.parseColor("#B83A26")
    private val sauge = Color.parseColor("#DCE7DD")
    private val tailles = listOf(1, 2, 3, 4, 5, 6, 8)
    private lateinit var etat: TextView
    private lateinit var res: LinearLayout
    private lateinit var reg: LinearLayout
    private lateinit var note: TextView
    private lateinit var spin: Spinner

    private val picker = registerForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        if (uris.isNotEmpty()) lire(uris)
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun f2(d: Double) = String.format(Locale.FRANCE, "%.2f", d)
    private fun pct(d: Double) = Math.round(d * 100).toString() + " %"
    private fun fond(c: Int, r: Int) = GradientDrawable().apply { setColor(c); cornerRadius = dp(r).toFloat() }
    private fun marge() = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 0, 0, dp(12)) }

    private fun tv(t: String, sp: Float = 15f, gras: Boolean = false, c: Int = encre, serif: Boolean = false): TextView {
        val v = TextView(this)
        v.text = t
        v.textSize = sp
        v.setTextColor(c)
        v.setTypeface(if (serif) Typeface.SERIF else Typeface.SANS_SERIF, if (gras) Typeface.BOLD else Typeface.NORMAL)
        return v
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = vert
        val sv = ScrollView(this)
        sv.setBackgroundColor(creme)
        val col = LinearLayout(this)
        col.orientation = LinearLayout.VERTICAL
        sv.addView(col)

        val head = LinearLayout(this)
        head.orientation = LinearLayout.HORIZONTAL
        head.gravity = android.view.Gravity.CENTER_VERTICAL
        head.setBackgroundColor(vert)
        head.setPadding(dp(20), dp(22), dp(20), dp(22))
        val logo = ImageView(this)
        logo.setImageResource(R.drawable.logo)
        head.addView(logo, LinearLayout.LayoutParams(dp(64), dp(64)))
        val tt = LinearLayout(this)
        tt.orientation = LinearLayout.VERTICAL
        tt.setPadding(dp(14), 0, 0, 0)
        tt.addView(tv("Pari Matchs", 26f, true, Color.WHITE, true))
        tt.addView(tv("Ajoute tes captures, les coupons se composent tout seuls.", 14f, false, Color.parseColor("#D9FFFFFF")))
        head.addView(tt)
        col.addView(head)

        val corps = LinearLayout(this)
        corps.orientation = LinearLayout.VERTICAL
        corps.setPadding(dp(16), dp(18), dp(16), dp(40))
        val btn = Button(this)
        btn.text = "Ajouter des captures"
        btn.isAllCaps = false
        btn.textSize = 17f
        btn.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD)
        btn.setTextColor(encre)
        btn.background = fond(or, 14)
        btn.setOnClickListener { picker.launch("image/*") }
        corps.addView(btn, LinearLayout.LayoutParams(-1, dp(56)))
        etat = tv("")
        etat.setPadding(0, dp(12), 0, dp(4))
        corps.addView(etat)

        reg = LinearLayout(this)
        reg.orientation = LinearLayout.HORIZONTAL
        reg.gravity = android.view.Gravity.CENTER_VERTICAL
        reg.addView(tv("Matchs par coupon"), LinearLayout.LayoutParams(0, -2, 1f))
        spin = Spinner(this)
        spin.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listOf("1 (paris simples)", "2", "3", "4", "5", "6", "8"))
        spin.setSelection(2)
        spin.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, i: Int, id: Long) { if (ms.isNotEmpty()) aff() }
            override fun onNothingSelected(p: AdapterView<*>?) {}
        }
        reg.addView(spin)
        corps.addView(reg)

        res = LinearLayout(this)
        res.orientation = LinearLayout.VERTICAL
        corps.addView(res)
        note = tv("Les pourcentages sont des estimations : aucun gain n’est garanti. Vérifie les règles de chaque type de pari sur le site. Joue avec modération.", 13f, c = Color.GRAY)
        note.setPadding(0, dp(20), 0, 0)
        corps.addView(note)
        col.addView(corps)
        setContentView(sv)
        aff()
    }

    private fun lire(uris: List<Uri>) {
        val rec = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        Thread {
            var ok = 0
            var mal = 0
            uris.forEachIndexed { i, u ->
                runOnUiThread { etat.text = "Lecture en cours : ${i + 1} sur ${uris.size}" }
                try {
                    val img = InputImage.fromFilePath(this, u)
                    val t = Tasks.await(rec.process(img))
                    val m = Lecteur.lire(t, img.width, ms.size + 1)
                    if (m != null) { ms.add(m); ok++ } else mal++
                } catch (e: Exception) {
                    mal++
                }
            }
            rec.close()
            runOnUiThread {
                etat.text = "$ok match(s) ajouté(s)." + (if (mal > 0) " $mal capture(s) illisible(s) : choisis une image plus nette." else "")
                aff()
            }
        }.start()
    }

    private fun titre(t: String) = tv(t, 21f, true, encre, true).apply { setPadding(0, dp(20), 0, dp(10)) }

    private fun aff() {
        res.removeAllViews()
        if (ms.isEmpty()) {
            reg.visibility = View.GONE
            note.visibility = View.GONE
            res.addView(tv("Aucun match pour l’instant. Ajoute des captures pour commencer."))
            return
        }
        reg.visibility = View.VISIBLE
        note.visibility = View.VISIBLE
        res.addView(titre("Tes coupons"))
        faireCoupons(ms, tailles[spin.selectedItemPosition]).forEachIndexed { i, c -> res.addView(carteCoupon(i + 1, c)) }
        res.addView(titre("Tes matchs"))
        ms.forEach { res.addView(carteMatch(it)) }
    }

    private fun carteCoupon(n: Int, c: Coupon): View {
        val couleur = when (c.niveau) { "Prudent" -> vert; "Équilibré" -> or; else -> rouge }
        val ext = LinearLayout(this)
        ext.orientation = LinearLayout.HORIZONTAL
        ext.background = fond(Color.WHITE, 12)
        ext.clipToOutline = true
        ext.layoutParams = marge()
        val bande = View(this)
        bande.setBackgroundColor(couleur)
        ext.addView(bande, LinearLayout.LayoutParams(dp(6), -1))
        val d = LinearLayout(this)
        d.orientation = LinearLayout.VERTICAL
        d.setPadding(dp(14), dp(14), dp(14), dp(14))
        val t = LinearLayout(this)
        t.orientation = LinearLayout.HORIZONTAL
        t.addView(tv("Coupon $n : ${c.niveau}", 18f, true, encre, true), LinearLayout.LayoutParams(0, -2, 1f))
        t.addView(tv("cote ${f2(c.cote)}", 18f, true, encre, true))
        d.addView(t)
        c.s.forEach { m ->
            val r = LinearLayout(this)
            r.orientation = LinearLayout.HORIZONTAL
            r.setPadding(0, dp(8), 0, dp(4))
            val l = LinearLayout(this)
            l.orientation = LinearLayout.VERTICAL
            l.addView(tv(m.nom))
            l.addView(tv(m.choix.t, 13f, false, Color.GRAY))
            r.addView(l, LinearLayout.LayoutParams(0, -2, 1f))
            r.addView(tv(f2(m.choix.o), 15f, true))
            d.addView(r)
        }
        val ch = tv("Chances de réussite : ${pct(c.chance)}", 13f)
        ch.setPadding(0, dp(8), 0, dp(8))
        d.addView(ch)
        val p = LinearLayout(this)
        p.orientation = LinearLayout.VERTICAL
        p.background = fond(sauge, 10)
        p.setPadding(dp(12), dp(10), dp(12), dp(10))
        p.addView(tv("Type de pari conseillé : ${c.pari.first}", 16f, true))
        p.addView(tv(c.pari.second, 14f))
        d.addView(p)
        ext.addView(d, LinearLayout.LayoutParams(0, -2, 1f))
        return ext
    }

    private fun carteMatch(m: Match): View {
        val c = LinearLayout(this)
        c.orientation = LinearLayout.VERTICAL
        c.background = fond(Color.WHITE, 12)
        c.setPadding(dp(14), dp(12), dp(14), dp(12))
        c.layoutParams = marge()
        c.addView(tv(m.nom, 16f, true))
        if (m.date.isNotEmpty()) c.addView(tv(m.date, 13f, false, Color.GRAY))
        val barre = LinearLayout(this)
        barre.orientation = LinearLayout.HORIZONTAL
        val cols = listOf(vert, or, Color.parseColor("#9DB8A4"))
        m.p.forEachIndexed { i, x ->
            val seg = View(this)
            seg.setBackgroundColor(cols[i])
            barre.addView(seg, LinearLayout.LayoutParams(0, dp(8), x.toFloat()))
        }
        val lpb = LinearLayout.LayoutParams(-1, dp(8))
        lpb.setMargins(0, dp(8), 0, dp(4))
        c.addView(barre, lpb)
        c.addView(tv("Victoire 1 : ${pct(m.p[0])}    Nul : ${pct(m.p[1])}    2 : ${pct(m.p[2])}", 13f))
        val ch = tv("Notre choix : ${m.choix.t} (cote ${f2(m.choix.o)})", 14f, true)
        ch.setPadding(0, dp(6), 0, 0)
        c.addView(ch)
        return c
    }
}
