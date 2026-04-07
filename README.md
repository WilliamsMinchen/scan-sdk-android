# Scan SDK Android Demo

基于 CameraX + ML Kit 的 Android 扫码识别示例项目。

## 功能特性

- 📷 **CameraX** - 现代相机 API，支持预览、拍照、视频
- 🔍 **ML Kit Barcode Scanning** - Google 官方扫码识别库
- ✅ 支持二维码、条形码等多种码制
- 🎯 实时识别，自动返回结果

## 项目结构

```
scan_sdk_android/
├── app/
│   ├── src/main/
│   │   ├── java/com/example/scansdk/
│   │   │   ├── MainActivity.kt      # 主界面
│   │   │   └── ScanActivity.kt      # 扫码界面
│   │   └── res/
│   │       ├── layout/
│   │       │   ├── activity_main.xml
│   │       │   └── activity_scan.xml
│   │       └── drawable/
│   │           └── scan_frame.xml
│   └── build.gradle
├── build.gradle
├── settings.gradle
└── gradle.properties
```

## 技术栈

| 组件 | 版本 |
|------|------|
| compileSdk | 34 |
| minSdk | 21 |
| targetSdk | 34 |
| CameraX | 1.3.1 |
| ML Kit Barcode | 17.2.0 |

## 构建说明

### 环境要求

- Android Studio 或 Gradle 8.5+
- Android SDK 34
- JDK 17

### 本地构建

```bash
# 克隆项目
git clone <repo-url>
cd scan_sdk_android

# 构建 Debug APK
./gradlew assembleDebug

# APK 输出路径
app/build/outputs/apk/debug/app-debug.apk
```

## 使用说明

1. 安装 APK
2. 点击"开始扫码"按钮
3. 授权相机权限
4. 对准二维码/条形码
5. 自动识别并返回结果

## 扫码支持格式

- QR Code
- Code 128
- Code 39
- Code 93
- Codabar
- EAN-13
- EAN-8
- ITF
- UPC-A
- UPC-E
- PDF417
- Aztec
- Data Matrix

## 许可证

MIT License
