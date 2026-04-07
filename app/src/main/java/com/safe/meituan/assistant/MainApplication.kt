package com.safe.meituan.assistant

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build

class MainApplication : Application() {

    companion object {
        const val CHANNEL_ORDER_REMINDER = "order_reminder_channel"
        const val CHANNEL_SERVICE_STATUS = "service_status_channel"
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = getSystemService(NotificationManager::class.java)

            // 订单提醒通道
            val orderChannel = NotificationChannel(
                CHANNEL_ORDER_REMINDER,
                getString(R.string.channel_order_reminder),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = getString(R.string.channel_order_description)
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 200, 500)
                enableLights(true)
                setShowBadge(true)
            }

            // 服务状态通道
            val serviceChannel = NotificationChannel(
                CHANNEL_SERVICE_STATUS,
                getString(R.string.channel_service_status),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.channel_service_description)
                setShowBadge(false)
            }

            notificationManager.createNotificationChannels(listOf(orderChannel, serviceChannel))
        }
    }
}