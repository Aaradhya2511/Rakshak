# 🛡️ Rakshak AI
### Your Offline Survival & Emergency Companion

Rakshak AI is an Android-based survival and personal safety application designed to provide essential emergency assistance, first-aid knowledge, and survival resources — even when internet connectivity is unavailable.

Built with **Kotlin and Jetpack Compose**, Rakshak AI aims to make critical survival information accessible through a lightweight, offline-first mobile experience.

---

## 🚀 Features

### 🚨 Emergency Assistance
- Quick access to emergency calling.
- SOS siren functionality.
- Morse code flashlight.
- Trusted emergency contacts.
- Emergency assistance tools.

### 🏥 Offline Survival & First Aid
- CPR guidance.
- Snakebite awareness and first aid.
- Severe bleeding guidance.
- Earthquake safety.
- Water purification techniques.
- Offline survival knowledge.

### 🤖 Offline AI Survival Triage
- Local rule-based keyword matching engine.
- Provides relevant survival and emergency guidance.
- Works without requiring an internet connection.
- Designed for lightweight Android devices.

> Note: The current implementation uses a deterministic rule-based matcher, not a full Large Language Model (LLM) or Retrieval-Augmented Generation (RAG) system.

### 🧭 Compass & Waypoint Tools
- Sensor-based compass.
- Heading stabilization.
- Saved offline waypoints.
- Bearing and distance assistance.

### 📦 Offline Resource Vault
- Organizes bundled offline survival resources.
- Tracks available and planned offline modules.
- Designed for future offline map and knowledge-pack support.

### 📱 Device Diagnostics
- Automatic device detection.
- RAM and storage information.
- Battery status.
- Sensor availability.
- Compass and location permission status.

---

## 🛠️ Tech Stack

| Technology | Purpose |
|---|---|
| Kotlin | Primary programming language |
| Jetpack Compose | Modern Android UI |
| Material 3 | UI components |
| Room Database | Local data persistence |
| SQLite | Offline database |
| Kotlin Coroutines | Asynchronous operations |
| Android Sensor APIs | Compass and hardware interaction |
| MVVM Architecture | Application architecture |

---

## 🏗️ Architecture

Rakshak AI follows the MVVM (Model-View-ViewModel) architecture with a Repository layer.

```text
Rakshak_AI/
│
└── app/
    └── src/main/
        ├── java/com/example/
        │   ├── data/
        │   │   └── local/
        │   │       ├── RakshakEntities.kt
        │   │       ├── RakshakDao.kt
        │   │       ├── RakshakDatabase.kt
        │   │       ├── RakshakRepository.kt
        │   │       └── OfflineSurvivalEngine.kt
        │   │
        │   ├── ui/
        │   │   ├── screens/
        │   │   └── theme/
        │   │
        │   ├── util/
        │   │
        │   └── MainActivity.kt
        │
        └── res/
```

---

## 📲 Installation & Setup

### Requirements
- Android Studio
- JDK compatible with the project's Gradle configuration
- Android SDK
- Android device or emulator
- Minimum Android version: Android 7.0 (API 24)

### Run Locally

**1. Clone the repository**

```bash
git clone YOUR_REPOSITORY_URL
```

**2. Open the project**

Open the cloned folder in Android Studio.

**3. Sync Gradle**

Allow Android Studio to download and configure the required dependencies.

**4. Build the application**

Windows:

```bash
gradlew.bat assembleDebug
```

Linux/macOS:

```bash
./gradlew assembleDebug
```

**5. Run the application**

Connect an Android device with USB debugging enabled and run the project from Android Studio.

---

## 📱 Device Compatibility

Designed with lightweight performance and low-end Android devices in mind.

Development and testing include:
- OPPO A17
- Android 12
- 4 GB RAM

Compatibility with other Android devices may vary depending on hardware and sensor availability.

---

## 🔮 Future Development

The following features are planned for future versions:

- [ ] Real on-device AI model integration.
- [ ] Advanced offline RAG knowledge system.
- [ ] Downloadable offline maps.
- [ ] Offline route planning and rescue navigation.
- [ ] Live information and connectivity monitoring.
- [ ] Secure user authentication and cloud synchronization.
- [ ] Google Play Billing integration.
- [ ] Expanded multilingual survival knowledge.
- [ ] Improved emergency location sharing.

These are planned features, not claims of current functionality.

---

## 🔐 Privacy & Offline-First Approach

Rakshak AI is designed around local-first functionality.

- Essential bundled resources are available offline.
- Local application data is stored using Room and SQLite.
- Hardware information is detected through Android APIs.
- Internet-dependent features are intended to remain separate from core offline functionality.

---

## ⚠️ Disclaimer

Rakshak AI is an educational and emergency-assistance tool. Its survival and first-aid information should not replace professional medical care, emergency services, or instructions from qualified responders.

Always contact local emergency services when necessary.

---

## 🎯 Project Vision

To build a reliable, accessible, and lightweight survival companion that helps people stay prepared during emergencies — regardless of internet availability.

**Stay Prepared. Stay Aware. Stay Safe.**

---

## 👨‍💻 Project Status

**Status:** Active Development

**Platform:** Android

**Category:** Personal Safety | Emergency Assistance | Survival Technology

**License:** To be determined.

---

*Built with ❤️ for a safer and more prepared world.*
