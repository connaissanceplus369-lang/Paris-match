package com.parimatchs.app

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dp = resources.displayMetrics.density
        val root = FrameLayout(this)
        root.setBackgroundColor(Color.parseColor("#020A1F"))
        val iv = ImageView(this)
        iv.scaleType = ImageView.ScaleType.FIT_CENTER
        iv.adjustViewBounds = true
        root.addView(iv, FrameLayout.LayoutParams(-1, -2, Gravity.CENTER))
        val bar = View(this)
        bar.setBackgroundColor(Color.parseColor("#E3A72F"))
        bar.scaleX = 0f
        val lp = FrameLayout.LayoutParams((140 * dp).toInt(), (3 * dp).toInt(), Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL)
        lp.bottomMargin = (90 * dp).toInt()
        root.addView(bar, lp)
        setContentView(root)
        bar.post {
            bar.pivotX = 0f
            bar.animate().scaleX(1f).setDuration(5000).start()
        }
        Glide.with(this).asGif().load(R.raw.demarrage).into(iv)
        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }, 5200)
    }
}
