# 美团骑手助手 - 安全合规版

## 项目简介
安全合规的美团众包订单提醒工具

## 功能特点
- ✅ **订单提醒** - 检测美团新订单并发送通知
- ✅ **无需Root** - 使用Android辅助功能API
- ✅ **无需Xposed** - 纯原生Android开发
- ✅ **用户控制** - 所有操作需要用户确认
- ✅ **数据安全** - 本地加密存储

## 技术栈
- Kotlin
- Android Jetpack
- 辅助功能服务 (AccessibilityService)
- Android Security Crypto

## 安全合规
- 不自动点击或模拟操作
- 不修改美团应用
- 不收集用户敏感数据
- 数据仅本地存储

## 项目结构
```
MeituanSafeAssistant/
├── app/
│   ├── build.gradle
│   ├── proguard-rules.pro
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/safe/meituan/assistant/
│       │   ├── MainApplication.kt
│       │   ├── ui/
│       │   │   └── MainActivity.kt
│       │   └── service/
│       │       ├── OrderDetectionService.kt
│       │       └── ForegroundService.kt
│       └── res/
│           ├── layout/activity_main.xml
│           ├── values/{strings,colors,themes}.xml
│           ├── xml/accessibility_service_config.xml
│           ├── drawable/
│           └── mipmap-hdpi/
├── build.gradle
├── settings.gradle
├── gradle.properties
└── gradle/wrapper/
```

## 使用方法
1. 用 Android Studio 打开项目
2. 连接Android设备（API 26+）
3. 运行应用
4. 开启辅助功能权限
5. 允许通知权限

## 权限说明
- VIBRATE - 震动提醒
- ACCESS_NETWORK_STATE - 网络状态检查
- FOREGROUND_SERVICE - 保持后台运行
- POST_NOTIFICATIONS - 通知权限（Android 13+）

## 注意事项
1. 需要Android 8.0及以上版本
2. 需要手动开启辅助功能权限
3. 应用不会后台自动操作，完全由用户控制
4. 如不使用后台检测，可关闭应用

## 开发者
com.safe.meituan.assistant

## 版本
1.0.0