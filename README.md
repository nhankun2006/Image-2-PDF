# 📄 Image-to-PDF Converter

A lightweight, 100% offline Android app built with **Kotlin + Jetpack Compose** and a custom Java PDF engine (`PdfProcessor` / `JpegToPdfWriter`). All image processing and PDF generation happen directly on-device with zero internet permission, zero ads, and zero cloud uploads.

## ✨ Features

- **Multi-image selection** from gallery (`ActivityResultContracts.GetMultipleContents`)
- **Camera capture** via system camera + `FileProvider`
- **Reorder & rotate** (90° rotation applied both in preview and in the generated PDF)
- **PDF output configuration**
  - Page Size: A4, Letter, Fit Image
  - Orientation: Portrait, Landscape
  - Compression: Origin (zero-decode raw JPEG passthrough when unrotated) or Decompress (Android `PdfDocument`)
  - Quality: Low, Medium, High (for Decompress mode)
- **Native share sheet** to save, send, or print the generated PDF
- **Adaptive light/dark theme**

## 🛠 Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin 2.0 + Java 17 (PDF core engine) |
| UI | Jetpack Compose + Material 3 |
| Image Loading | Coil Compose |
| PDF Engine | Custom `JpegToPdfWriter` (direct JPEG stream) & Android `PdfDocument` |
| Build | Gradle 8.9 + AGP 8.7.3 + R8 shrinking |

## 🚀 Build & Install

### Prerequisites

- **JDK 17+**
- **Android SDK** (API 35) with `ANDROID_HOME` configured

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
