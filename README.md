# OmniCalc Pro 🧮

[![Swift](https://img.shields.io/badge/Swift-5.0-orange.svg?style=flat-square)](https://developer.apple.com/swift/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-2025.01-green.svg?style=flat-square)](https://developer.android.com/jetpack/compose)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-blue.svg?style=flat-square)](https://kotlinlang.org/)
[![Platform](https://img.shields.io/badge/Platform-iPadOS%20%7C%20iOS%20%7C%20Android%20%7C%20Desktop-lightgrey.svg?style=flat-square)](https://apple.com)
[![License](https://img.shields.io/badge/License-MIT-blue.svg?style=flat-square)](LICENSE)

**OmniCalc Pro** is a modern, high-precision scientific calculator application natively designed for **iPadOS 18**, **iOS**, **Android Tablets/Phones**, and **Desktop**. It features an adaptive full-width grid layout, calculation history tape, advanced scientific functions, and responsive haptic interactions.

---

## ✨ Features

- **📱 Adaptive iPadOS 18 Layout**:
  - Automatically transitions between a full-width **10-Column Scientific Keyboard** on iPads/tablets and a compact **4-Column Keypad** on iPhones/mobile phones.
  - Dynamically scales button height, text typography, and grid padding to eliminate unused screen space on large iPad displays.

- **📜 Calculation History Tape Sidebar**:
  - Slide-out history tape drawer tracking recent operations (e.g. `125 × 8 = 1,000`).
  - Single-tap expression recall to re-use previous result values instantly.

- **🔬 Full Scientific Math Engine**:
  - **Trigonometric**: `sin`, `cos`, `tan`, `sinh`, `cosh`, `tanh` with live `Rad` / `Deg` mode toggle.
  - **Logarithmic & Exponential**: `ln`, `log₁₀`, `eˣ`, `x²`, `x³`, `xʸ`, `1/x`, `√`, `³√`.
  - **Constants & Utilities**: `π` (Pi), `e` (Euler's number), `Rand` (random number generator), `⁺/₋` sign toggle, and `%` percentage.

- **💾 Memory Accumulator**:
  - `mc` (Memory Clear), `m+` (Memory Add), `m-` (Memory Subtract) with persistent active memory indicator.

- **🖐️ Gestures & Haptic Feedback**:
  - **Swipe-to-Backspace**: Swipe left or right across the main result display to delete digits individually.
  - Touch haptic click response on every key tap.

---

## 📁 Repository Structure

```
├── iOSCalculator.xcodeproj/        # Native Xcode Project configuration
├── iOSCalculator/                  # Native iOS & iPadOS SwiftUI Source
│   ├── ContentView.swift          # iPadOS 18 adaptive layout & scientific engine
│   ├── iOSCalculatorApp.swift       # SwiftUI @main entry point
│   └── Info.plist                 # Bundle identity & display configuration
├── app/                            # Android Jetpack Compose Module
│   ├── src/main/java/             # Kotlin ViewModel, Engine & Compose UI
│   └── src/main/res/              # Adaptive vector launcher icons & resources
├── src/Main.java                   # Standalone Java Swing Desktop GUI
├── app_icon.svg                    # 1024x1024 Master Vector App Icon
├── build.gradle.kts                # Root Gradle configuration
├── settings.gradle.kts             # Gradle project setup
└── README.md                       # Project documentation
```

---

## 🚀 Getting Started & Build Instructions

### 1. iOS / iPadOS (Xcode)

**Requirements**: macOS, Xcode 15.0+

```bash
# Open project in Xcode
open iOSCalculator.xcodeproj
```

- Select target device (e.g. **iPad Pro** or **iPhone 16**).
- Press `⌘ + R` to run in the iOS Simulator.

**Build via Terminal**:
```bash
export DEVELOPER_DIR="/Applications/Xcode.app/Contents/Developer"
xcodebuild -project iOSCalculator.xcodeproj \
           -scheme iOSCalculator \
           -sdk iphonesimulator \
           -configuration Debug build
```

---

### 2. Android App (Android Studio)

**Requirements**: JDK 17+, Android Studio Ladybug/Meerkat or Gradle 8.8+

```bash
# Build Android APK
./gradlew assembleDebug

# Install and run on connected emulator
./gradlew installDebug
adb shell am start -n com.omnicalc.app/com.example.ioscalculator.MainActivity
```

---

### 3. Java Desktop App

Run directly in macOS Terminal or IDE:

```bash
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
export PATH="$JAVA_HOME/bin:$PATH"

# Compile and run Java Swing GUI
javac -d build/classes src/Main.java
java -cp build/classes Main
```

---

## 📤 Publishing to Apple App Store

1. Open `iOSCalculator.xcodeproj` in Xcode.
2. Under Target `iOSCalculator` → **Signing & Capabilities**, select your **Apple Developer Team**.
3. Set destination to **Any iOS Device (arm64)**.
4. Select **Product → Archive**.
5. In Xcode **Organizer**, click **Distribute App** to upload directly to **App Store Connect**.

---

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
