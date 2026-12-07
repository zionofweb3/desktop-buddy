package com.example.desktopbuddy

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.view.WindowManager
import android.widget.TextView
import android.widget.Toast
import kotlin.math.abs

class BuddyService : Service() {
    private var buddy: TextView? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        // Notification channels only exist on Android 8 and newer
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel("buddy", "Buddy", NotificationManager.IMPORTANCE_LOW)
            )
            Notification.Builder(this, "buddy")
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        startForeground(1, builder
            .setContentTitle("Your buddy is here")
            .setSmallIcon(android.R.drawable.star_on)
            .build())
        showBuddy()
    }

    private fun showBuddy() {
        val windows = getSystemService(WindowManager::class.java)
        val view = TextView(this).apply {
            text = "🐱"
            textSize = 56f
        }
        val overlayType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 100
            y = 300
        }
        val slop = ViewConfiguration.get(this).scaledTouchSlop
        var startX = 0
        var startY = 0
        var downX = 0f
        var downY = 0f
        var dragged = false
        view.setOnTouchListener { _, event ->
            val dx = event.rawX - downX
            val dy = event.rawY - downY
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startX = params.x
                    startY = params.y
                    downX = event.rawX
                    downY = event.rawY
                    dragged = false
                }
                MotionEvent.ACTION_MOVE -> {
                    if (abs(dx) > slop || abs(dy) > slop) dragged = true
                    if (dragged) {
                        params.x = startX + dx.toInt()
                        params.y = startY + dy.toInt()
                        windows.updateViewLayout(view, params)
                    }
                }
                MotionEvent.ACTION_UP -> if (!dragged) {
                    Toast.makeText(this, "Meow! Hello there.", Toast.LENGTH_SHORT).show()
                }
            }
            true
        }
        windows.addView(view, params)
        buddy = view
    }

    override fun onDestroy() {
        buddy?.let { getSystemService(WindowManager::class.java).removeView(it) }
        buddy = null
        super.onDestroy()
    }
}
