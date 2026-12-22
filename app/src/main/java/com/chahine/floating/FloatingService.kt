package com.chahine.floating

import android.app.*
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.*
import android.webkit.WebView
import android.widget.FrameLayout

class FloatingService : Service() {
    private lateinit var wm: WindowManager
    private var panel: View? = null
    private val channel = "chahine_floating"

    override fun onCreate() {
        super.onCreate()
        createNotification()
        if (!Settings.canDrawOverlays(this)) { stopSelf(); return }
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val web = WebView(this).apply {
            setBackgroundColor(android.graphics.Color.TRANSPARENT)
            settings.javaScriptEnabled = false
            loadUrl("file:///android_asset/index.html")
        }
        val holder = FrameLayout(this).apply { addView(web) }
        val type = if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                   else WindowManager.LayoutParams.TYPE_PHONE
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
            type, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START; x = 24; y = 180 }
        holder.setOnTouchListener(object : View.OnTouchListener {
            var sx = 0; var sy = 0; var wx = 0; var wy = 0
            override fun onTouch(v: View, e: MotionEvent): Boolean {
                when (e.action) {
                    MotionEvent.ACTION_DOWN -> { sx=e.rawX.toInt(); sy=e.rawY.toInt(); wx=params.x; wy=params.y; return true }
                    MotionEvent.ACTION_MOVE -> { params.x=wx+(e.rawX.toInt()-sx); params.y=wy+(e.rawY.toInt()-sy); wm.updateViewLayout(holder,params); return true }
                }
                return false
            }
        })
        panel = holder
        wm.addView(holder, params)
    }

    private fun createNotification() {
        if (Build.VERSION.SDK_INT >= 26) {
            val c = NotificationChannel(channel, "Floating panel", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(c)
        }
        val n = Notification.Builder(this, if (Build.VERSION.SDK_INT >= 26) channel else "")
            .setContentTitle("CHAHINE HUB FLOATING")
            .setContentText("الواجهة العائمة تعمل")
            .setSmallIcon(android.R.drawable.ic_dialog_info).build()
        startForeground(7, n)
    }

    override fun onDestroy() {
        panel?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        panel = null
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
