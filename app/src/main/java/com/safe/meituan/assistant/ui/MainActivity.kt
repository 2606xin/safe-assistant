package com.safe.meituan.assistant.ui

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.safe.meituan.assistant.R
import com.safe.meituan.assistant.databinding.ActivityMainBinding
import com.safe.meituan.assistant.service.ForegroundService
import com.safe.meituan.assistant.service.OrderDetectionService

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        checkServiceStatus()
    }

    override fun onResume() {
        super.onResume()
        checkServiceStatus()
    }

    private fun setupUI() {
        // 开启订单检测按钮
        binding.btnEnableService.setOnClickListener {
            if (isAccessibilityServiceEnabled()) {
                startOrderDetectionService()
            } else {
                showAccessibilityPermissionDialog()
            }
        }

        // 打开美团按钮
        binding.btnOpenMeituan.setOnClickListener {
            openMeituanApp()
        }

        // 测试通知按钮
        binding.btnTestNotification.setOnClickListener {
            showTestNotification()
        }
    }

    private fun checkServiceStatus() {
        val isEnabled = isAccessibilityServiceEnabled()
        
        if (isEnabled) {
            binding.tvServiceStatus.text = getString(R.string.status_service_enabled)
            binding.tvServiceStatus.setTextColor(getColor(R.color.status_success))
            binding.btnEnableService.text = "重新开启"
            binding.btnEnableService.isEnabled = true
        } else {
            binding.tvServiceStatus.text = getString(R.string.status_service_disabled)
            binding.tvServiceStatus.setTextColor(getColor(R.color.status_error))
            binding.btnEnableService.text = getString(R.string.btn_enable_service)
            binding.btnEnableService.isEnabled = true
        }
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val accessibilityManager = getSystemService(ACCESSIBILITY_SERVICE) as AccessibilityManager
        val enabledServices = accessibilityManager.getEnabledAccessibilityServiceList(
            AccessibilityServiceInfo.FEEDBACK_ALL_MASK
        )
        
        val serviceName = "${packageName}/${OrderDetectionService::class.java.name}"
        return enabledServices.any { it.id == serviceName }
    }

    private fun showAccessibilityPermissionDialog() {
        AlertDialog.Builder(this)
            .setTitle("需要辅助功能权限")
            .setMessage("为了检测美团订单，需要开启辅助功能权限。\n\n此权限仅用于读取界面信息，不会进行任何自动操作或修改您的手机设置。")
            .setPositiveButton("去设置") { _, _ ->
                openAccessibilitySettings()
            }
            .setNegativeButton("取消") { dialog, _ ->
                dialog.dismiss()
            }
            .setCancelable(false)
            .show()
    }

    private fun openAccessibilitySettings() {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
        startActivity(intent)
    }

    private fun startOrderDetectionService() {
        // 启动前台服务保持运行
        val serviceIntent = Intent(this, ForegroundService::class.java)
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }
        
        checkServiceStatus()
    }

    private fun openMeituanApp() {
        try {
            val intent = packageManager.getLaunchIntentForPackage("com.sankuai.meituan")
            startActivity(intent)
        } catch (e: Exception) {
            // 未安装，跳转应用商店
            try {
                val uri = Uri.parse("market://details?id=com.sankuai.meituan")
                val intent = Intent(Intent.ACTION_VIEW, uri)
                startActivity(intent)
            } catch (e2: Exception) {
                // 也没有应用商店
                AlertDialog.Builder(this)
                    .setTitle("提示")
                    .setMessage("未找到美团众包App，请先安装。")
                    .setPositiveButton("确定", null)
                    .show()
            }
        }
    }

    private fun showTestNotification() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val pendingIntent = android.app.PendingIntent.getActivity(
            this, 0, intent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )

        val notification = androidx.core.app.NotificationCompat.Builder(this, MainApplication.CHANNEL_ORDER_REMINDER)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(getString(R.string.notification_new_order))
            .setContentText("测试订单：配送费 ¥8 | 距离 2.5km")
            .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setVibrate(longArrayOf(0, 500, 200, 500))
            .build()

        val notificationManager = getSystemService(android.app.NotificationManager::class.java)
        notificationManager.notify(1001, notification)
    }
}