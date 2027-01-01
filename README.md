# 📄 Image-to-PDF Converter

A lightweight, 100% offline Android app built with **Kotlin + Jetpack Compose** and a custom Java PDF engine (`PdfProcessor` / `JpegToPdfWriter`). All image processing and PDF generation happen directly on-device with zero internet permission, zero ads, and zero cloud uploads.

## 📋 Prerequisites

- **JDK 17+**
- **Android SDK** (API 35) with `ANDROID_HOME` configured
- **ADB** (optional, for installing onto a USB-connected device)

## 🛠 Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin 2.0 + Java 17 (PDF core engine) |
| UI | Jetpack Compose + Material 3 |
| Image Loading | Coil Compose |
| PDF Engine | Custom `JpegToPdfWriter` (direct JPEG stream) & Android `PdfDocument` |
| Build | Gradle 8.9 + AGP 8.7.3 + R8 shrinking |

## 🚀 Build & Install

### Build Release APK

```bash
./gradlew assembleRelease
```

Output APK:
```text
app/build/outputs/apk/release/app-release.apk
```

### Install via ADB

```bash
adb install -r app/build/outputs/apk/release/app-release.apk
```

## 📜 License

MIT
