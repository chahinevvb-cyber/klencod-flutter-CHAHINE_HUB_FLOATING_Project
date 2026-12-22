package com.chahine.floating

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color
import android.view.Gravity

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 36, 28, 36)
            setBackgroundColor(Color.rgb(7, 19, 13))
        }
        val title = TextView(this).apply {
            text = "CHAHINE HUB FLOATING"
            textSize = 23f
            setTextColor(Color.rgb(85, 242, 138))
            gravity = Gravity.CENTER
        }
        val info = TextView(this).apply {
            text = "فعّل صلاحية الظهور فوق التطبيقات، ثم شغّل النافذة العائمة."
            textSize = 15f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 22, 0, 22)
        }
        val permission = Button(this).apply {
            text = "السماح بالظهور فوق التطبيقات"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")))
            }
        }
        val start = Button(this).apply {
            text = "تشغيل الواجهة العائمة"
            setOnClickListener {
                if (Settings.canDrawOverlays(this@MainActivity)) {
                    startForegroundService(Intent(this@MainActivity, FloatingService::class.java))
                } else {
                    info.text = "امنح الصلاحية أولاً ثم اضغط تشغيل."
                }
            }
        }
        layout.addView(title); layout.addView(info); layout.addView(permission); layout.addView(start)
        setContentView(layout)
    }
}
