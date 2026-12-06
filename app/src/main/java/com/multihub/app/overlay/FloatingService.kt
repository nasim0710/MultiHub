
package com.multihub.app.overlay

import android.app.*
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class FloatingService : Service() {

    private lateinit var windowManager: WindowManager
    private var bubble: TextView? = null
    private var panel: LinearLayout? = null

    private lateinit var bubbleParams: WindowManager.LayoutParams

    private val density: Float
        get() = resources.displayMetrics.density

    private fun dp(value: Int) = (value * density).toInt()

    override fun onCreate() {
        super.onCreate()

        windowManager =
            getSystemService(WINDOW_SERVICE) as WindowManager

        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "multihub_channel",
                "MultiHub Floating Service",
                NotificationManager.IMPORTANCE_LOW
            )

            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }

    private fun startServiceNotification() {
        val notification = if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
        ) {
            Notification.Builder(this, "multihub_channel")
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
            .setContentTitle("MultiHub is running")
            .setContentText("Floating Hub is active")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setOngoing(true)
            .build()

        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(
                101,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(101, notification)
        }
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        startServiceNotification()

        if (bubble == null) {
            showBubble()
        }

        return START_NOT_STICKY
    }

    private fun background(color: Int, radius: Int) =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }

    private fun showBubble() {

        val view = TextView(this).apply {
            text = "M"
            textSize = 20f
            setTextColor(Color.BLACK)
            gravity = Gravity.CENTER
            background = background(
                Color.rgb(102, 230, 194), 50
            )
            elevation = dp(8).toFloat()
        }

        bubbleParams = WindowManager.LayoutParams(
            dp(56),
            dp(56),
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(20)
            y = dp(180)
        }

        view.setOnTouchListener(
            object : android.view.View.OnTouchListener {

                private var startX = 0
                private var startY = 0
                private var touchX = 0f
                private var touchY = 0f
                private var moved = false

                override fun onTouch(
                    v: android.view.View,
                    event: MotionEvent
                ): Boolean {

                    when (event.action) {

                        MotionEvent.ACTION_DOWN -> {
                            startX = bubbleParams.x
                            startY = bubbleParams.y
                            touchX = event.rawX
                            touchY = event.rawY
                            moved = false
                            return true
                        }

                        MotionEvent.ACTION_MOVE -> {
                            val dx = event.rawX - touchX
                            val dy = event.rawY - touchY

                            if (
                                kotlin.math.abs(dx) > dp(8) ||
                                kotlin.math.abs(dy) > dp(8)
                            ) moved = true

                            bubbleParams.x = startX + dx.toInt()
                            bubbleParams.y = startY + dy.toInt()

                            windowManager.updateViewLayout(
                                view, bubbleParams
                            )
                            return true
                        }

                        MotionEvent.ACTION_UP -> {
                            if (!moved) togglePanel()
                            return true
                        }
                    }
                    return false
                }
            }
        )

        windowManager.addView(view, bubbleParams)
        bubble = view
    }

    private fun togglePanel() {
        if (panel != null) removePanel()
        else showPanel()
    }

    private fun showPanel() {

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
            background = background(
                Color.rgb(29, 35, 45), 20
            )
        }

        val title = TextView(this).apply {
            text = "MULTIHUB"
            textSize = 18f
            setTextColor(Color.rgb(102, 230, 194))
        }

        val message = TextView(this).apply {
            text = "Floating Hub is active."
            textSize = 14f
            setTextColor(Color.WHITE)
            setPadding(0, dp(12), 0, dp(12))
        }

        val closeButton = Button(this).apply {
            text = "Close Panel"
            setOnClickListener { removePanel() }
        }

        container.addView(title)
        container.addView(message)
        container.addView(closeButton)

        val params = WindowManager.LayoutParams(
            dp(230),
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(16)
            y = bubbleParams.y + dp(65)
        }

        windowManager.addView(container, params)
        panel = container
    }

    private fun removePanel() {
        panel?.let {
            if (it.isAttachedToWindow) {
                windowManager.removeView(it)
            }
        }
        panel = null
    }

    override fun onDestroy() {
        removePanel()

        bubble?.let {
            if (it.isAttachedToWindow) {
                windowManager.removeView(it)
            }
        }

        bubble = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
