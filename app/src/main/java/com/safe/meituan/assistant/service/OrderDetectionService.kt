package com.safe.meituan.assistant.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.safe.meituan.assistant.MainApplication
import com.safe.meituan.assistant.R
import com.safe.meituan.assistant.ui.MainActivity

/**
 * 订单检测辅助功能服务
 * 仅读取美团众包App界面信息，检测新订单
 * 不进行任何自动操作，所有操作需要用户确认
 */
class OrderDetectionService : AccessibilityService() {

    companion object {
        // 美团众包包名
        const val MEITUAN_PACKAGE = "com.sankuai.meituan"
        
        // 订单页面关键词
        private val ORDER_KEYWORDS = listOf(
            "新订单", "立即抢单", "配送费", "距离", "送达时间",
            "元", "km", "千米", "订单详情", "抢单成功"
        )
        
        // 用于避免重复提醒
        private var lastDetectedOrderId: String? = null
        private var lastDetectionTime: Long = 0
        private const val DETECTION_COOLDOWN = 10000L // 10秒冷却时间
    }

    private lateinit var notificationManager: NotificationManager

    override fun onCreate() {
        super.onCreate()
        notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        
        // 配置辅助服务
        serviceInfo = AccessibilityServiceInfo().apply {
            eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or
                        AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            notificationTimeout = 100
            flags = AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS or
                   AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return

        // 只处理美团众包应用
        if (event.packageName?.toString() != MEITUAN_PACKAGE) {
            return
        }

        // 检查是否是订单相关页面
        when (event.eventType) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> {
                handleWindowChange(event)
            }
            AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED -> {
                handleContentChange(event)
            }
        }
    }

    private fun handleWindowChange(event: AccessibilityEvent) {
        val rootNode = rootInActiveWindow ?: return
        
        // 检查是否在订单列表页面
        if (isOrderListPage(rootNode)) {
            detectNewOrders(rootNode)
        }
    }

    private fun handleContentChange(event: AccessibilityEvent) {
        val rootNode = rootInActiveWindow ?: return
        
        // 检查是否在订单列表页面
        if (isOrderListPage(rootNode)) {
            detectNewOrders(rootNode)
        }
    }

    /**
     * 检测是否在订单列表页面
     */
    private fun isOrderListPage(rootNode: AccessibilityNodeInfo): Boolean {
        val pageText = rootNode.text?.toString() ?: ""
        
        // 检查页面是否包含订单相关关键词
        return ORDER_KEYWORDS.any { keyword ->
            rootNode.findAccessibilityNodeInfosByText(keyword).isNotEmpty()
        }
    }

    /**
     * 检测新订单
     */
    private fun detectNewOrders(rootNode: AccessibilityNodeInfo) {
        val currentTime = System.currentTimeMillis()
        
        // 冷却时间内不重复提醒
        if (currentTime - lastDetectionTime < DETECTION_COOLDOWN) {
            return
        }

        // 查找订单相关的视图节点
        val orderNodes = findOrderNodes(rootNode)
        
        if (orderNodes.isNotEmpty()) {
            // 检测到新订单
            lastDetectionTime = currentTime
            lastDetectedOrderId = "order_${currentTime}"
            
            // 发送订单提醒
            showOrderNotification()
        }
    }

    /**
     * 查找订单节点
     */
    private fun findOrderNodes(rootNode: AccessibilityNodeInfo): List<AccessibilityNodeInfo> {
        val orderNodes = mutableListOf<AccessibilityNodeInfo>()
        
        // 查找包含"新订单"或"立即抢单"的节点
        val newOrderNodes = rootNode.findAccessibilityNodeInfosByText("新订单")
        val grabOrderNodes = rootNode.findAccessibilityNodeInfosByText("立即抢单")
        
        orderNodes.addAll(newOrderNodes)
        orderNodes.addAll(grabOrderNodes)
        
        return orderNodes
    }

    /**
     * 显示订单提醒通知
     */
    private fun showOrderNotification() {
        // 创建打开应用的Intent
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // 创建通知
        val notification = Notification.Builder(this, MainApplication.CHANNEL_ORDER_REMINDER)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(getString(R.string.notification_new_order))
            .setContentText("检测到新订单！点击查看详情")
            .setPriority(Notification.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setVibrate(longArrayOf(0, 500, 200, 500))
            .setDefaults(Notification.DEFAULT_LIGHTS or Notification.DEFAULT_SOUND)
            .build()

        // 发送通知
        notificationManager.notify(1001, notification)
    }

    override fun onInterrupt() {
        // 服务中断时的处理
    }

    override fun onDestroy() {
        super.onDestroy()
    }
}