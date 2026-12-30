# 🎬 LogixPlayerKMP – Cross-Platform Media Streaming Application

![Kotlin](https://img.shields.io/badge/Kotlin-2.1.0-7F52FF?logo=kotlin&logoColor=white)
![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin-Multiplatform-7F52FF?logo=kotlin&logoColor=white)
![Compose Multiplatform](https://img.shields.io/badge/Compose-Multiplatform-4285F4?logo=jetpackcompose&logoColor=white)
![Platform](https://img.shields.io/badge/Platform-Android%20%7C%20iOS-3DDC84?logo=android&logoColor=white)
![Architecture](https://img.shields.io/badge/Architecture-MVVM%20%7C%20MVI-orange)
![Material 3](https://img.shields.io/badge/Material-3-757575?logo=materialdesign&logoColor=white)

**LogixPlayerKMP** is a modern, cross-platform media streaming and video playback application built using **Kotlin Multiplatform (KMP)** and **Compose Multiplatform (CMP)**.

The application delivers a unified development experience across Android and iOS by sharing common business logic, UI components, application architecture, networking, and state management while leveraging native media playback capabilities on each platform.

It demonstrates modern cross-platform mobile engineering with a focus on scalable architecture, high-performance media playback, reusable UI components, and seamless content discovery.

---

## 🚀 Key Features

### 🎥 1. Cross-Platform Media Streaming
- Shared application architecture for Android and iOS.
- Native video playback integration using Android Media3 / ExoPlayer and Apple's AVPlayer.
- Adaptive streaming support using HLS and DASH.
- Platform-specific media playback implementations.
- Seamless integration between shared application logic and native media frameworks.

### 🎮 2. Advanced Video Player
- Custom video player interface with interactive overlay controls.
- Full-screen video playback experience.
- Play, pause, seek, and playback controls.
- Subtitle parsing and subtitle management.
- Multi-camera (MultiCam) stream switching.
- Picture-in-Picture (PiP) support.
- Native player integration for Android and iOS.

### 🏠 3. Dynamic Home & Content Discovery
- Dynamic home screen with multiple content rails.
- Horizontal carousels and category-based content sections.
- Featured content and media collections.
- Search functionality with real-time filtering.
- View More functionality with pagination.
- Reusable Compose UI components.

### 📺 4. Mini-Player & Picture-in-Picture
- Mini-player interface for continued playback while browsing.
- Full-screen and minimized player transitions.
- Picture-in-Picture integration.
- Smooth player layout transitions.

### 💰 5. Monetization & Advertising
- Google AdMob banner advertisements.
- Interstitial advertising integration.
- Google Interactive Media Ads (IMA) SDK.
- Client-side video advertising integration.

### 🔐 6. Authentication & Application Settings
- User authentication and login workflows.
- Configurable application settings.
- Dark and Light theme support.
- Customizable video player preferences.
- Persistent user preferences.

---

## 🏗️ Architecture & Design Patterns

The application follows a **shared-codebase, platform-specific integration approach**, combining modern Kotlin Multiplatform architecture with native media playback capabilities.

### 1. Kotlin Multiplatform Architecture
- Shares business logic, domain models, repositories, networking, and application state across platforms.
- Uses `commonMain` for shared application functionality.
- Uses `androidMain` and `iosMain` for platform-specific implementations.
- Reduces code duplication while preserving native platform capabilities.

### 2. Declarative UI Development
- Built using Compose Multiplatform and Material 3.
- Reusable composable UI components.
- Shared UI implementation across Android and iOS.
- Responsive layouts and consistent design language.
- Declarative navigation and UI state rendering.

### 3. MVVM / MVI Architecture
- ViewModels manage presentation logic and UI state.
- StateFlow provides reactive state management.
- Unidirectional Data Flow (UDF) for predictable UI updates.
- Repository pattern for data access abstraction.
- Separation of UI, business logic, and data responsibilities.

### 4. Dependency Injection
- Koin for dependency management.
- Shared dependency configuration using Koin Core.
- Compose integration through Koin Compose.
- Android-specific dependency integration through Koin Android.

### 5. Asynchronous & Reactive Programming
- Kotlin Coroutines for asynchronous operations.
- Flow and StateFlow for reactive data streams.
- Structured concurrency for lifecycle-aware operations.
- Reactive UI updates based on application state changes.

---

## 🛠️ Technology Stack & Libraries

### 💻 Core Languages & Frameworks
| Technology | Purpose |
|---|---|
| Kotlin 2.1.0 | Primary programming language |
| Kotlin Multiplatform | Shared cross-platform business logic |
| Compose Multiplatform 1.8.0 | Shared declarative UI |
| Material 3 | UI components and design system |
| Kotlin Coroutines | Asynchronous programming |
| Kotlin Flow | Reactive data streams |
| Lifecycle ViewModel | Presentation and state management |

### 🌐 Networking & Serialization
| Technology | Purpose |
|---|---|
| Ktor Client | Multiplatform HTTP networking |
| Ktor Android Engine | Android networking |
| Ktor Darwin Engine | iOS networking |
| Kotlinx Serialization | JSON serialization and deserialization |
| OkHttp | Android HTTP client and logging integration |

### 🎬 Media Player & Streaming
| Technology | Platform | Purpose |
|---|---|---|
| Android Media3 | Android | Modern media playback |
| ExoPlayer | Android | Video playback engine |
| HLS | Android / iOS | Adaptive HTTP Live Streaming |
| DASH | Android | MPEG-DASH streaming |
| AVPlayer | iOS | Native video playback |
| AVFoundation | iOS | Native media framework |
| Picture-in-Picture | Android / iOS | Minimized video playback |
| Custom Subtitle Parser | iOS | Subtitle parsing and rendering |
| Google IMA SDK | Android | Video advertising |

### 💰 Monetization & Advertising
- Google AdMob
  - Banner Ads
  - Interstitial Ads
- Google Interactive Media Ads (IMA) SDK
  - Video Ad Integration
  - Client-Side Ad Insertion

### 💉 Dependency Injection
- Koin Core
- Koin Compose
- Koin Android

### 💾 Local Storage & Image Loading
| Technology | Purpose |
|---|---|
| Multiplatform Settings | Cross-platform key-value storage |
| Kamel | Multiplatform image loading |
| Coil 3 | Image loading and caching |
| Glide | Android image loading |
| Kotlin Serialization | Data serialization |

### 📄 Pagination & Content Loading
- Cash App Paging (`app.cash.paging`)
- Infinite scrolling lists.
- Paginated content rails.
- Incremental content loading.

---

## 📂 Project Structure

The project follows the Kotlin Multiplatform source-set structure, separating shared code from platform-specific implementations.

```text
LogixPlayerKMP/
│
├── composeApp/
│   │
│   └── src/
│       │
│       ├── commonMain/
│       │   └── kotlin/
│       │       ├── data/
│       │       │   ├── remote/
│       │       │   ├── repository/
│       │       │   └── model/
│       │       │
│       │       ├── domain/
│       │       │   ├── model/
│       │       │   ├── repository/
│       │       │   └── usecase/
│       │       │
│       │       ├── presentation/
│       │       │   ├── home/
│       │       │   ├── player/
│       │       │   ├── search/
│       │       │   ├── settings/
│       │       │   └── authentication/
│       │       │
│       │       ├── navigation/
│       │       ├── di/
│       │       └── ui/
│       │           └── theme/
│       │
│       ├── androidMain/
│       │   └── kotlin/
│       │       ├── player/
│       │       │   └── ExoPlayer/
│       │       ├── ads/
│       │       └── platform/
│       │
│       ├── iosMain/
│       │   └── kotlin/
│       │       ├── player/
│       │       │   └── AVPlayer/
│       │       ├── ads/
│       │       └── platform/
│       │
│       └── commonTest/
│
├── iosApp/
│   └── iOS application entry point
│
├── gradle/
│   └── libs.versions.toml
│
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

---

## 🔄 Cross-Platform Implementation

One of the key engineering aspects of LogixPlayerKMP is the separation of shared application functionality from native platform integrations.

| Component | Shared Implementation | Android | iOS |
|---|---|---|---|
| UI | Compose Multiplatform | Shared UI | Shared UI |
| Business Logic | Kotlin | Shared | Shared |
| State Management | StateFlow | Shared | Shared |
| Networking | Ktor Client | Android Engine | Darwin Engine |
| Dependency Injection | Koin | Koin Android | Koin Core |
| Video Playback | Shared player logic | Media3 / ExoPlayer | AVPlayer |
| Advertising | Shared ad-related logic where applicable | AdMob / IMA | Platform-specific integration |
| Local Storage | Multiplatform Settings | Native implementation | Native implementation |

---

## 🎯 Engineering Focus

This project demonstrates practical implementation of:

- Kotlin Multiplatform application architecture.
- Compose Multiplatform UI development.
- Native Android and iOS media framework integration.
- Modern video streaming architecture.
- MVVM / MVI-inspired state management.
- Reactive programming using Coroutines and Flow.
- Multiplatform networking using Ktor.
- Dependency management using Koin.
- Media playback lifecycle and player state management.
- Content discovery, pagination, and dynamic UI rendering.
- Video advertising and monetization integration.
- Shared code architecture with platform-specific capabilities.

---

## 📌 Project Highlights

| Area | Implementation |
|---|---|
| Platforms | Android & iOS |
| Development Approach | Kotlin Multiplatform |
| UI Framework | Compose Multiplatform |
| Architecture | MVVM / MVI |
| State Management | Coroutines & StateFlow |
| Networking | Ktor Client |
| Dependency Injection | Koin |
| Android Media | Media3 / ExoPlayer |
| iOS Media | AVPlayer |
| Streaming | HLS / DASH |
| Advertising | Google AdMob / IMA |
| Storage | Multiplatform Settings |
| Pagination | Cash App Paging |

---

## 👨‍💻 About This Project

LogixPlayerKMP represents practical cross-platform mobile engineering, combining shared Kotlin development with platform-specific media capabilities.

The primary engineering focus is to build a maintainable and scalable media application while leveraging Kotlin Multiplatform to maximize code reuse without compromising native playback experiences.

**Core Focus:** Kotlin Multiplatform · Compose Multiplatform · Android · iOS · Media3 · ExoPlayer · AVPlayer · Ktor · Koin · Coroutines · StateFlow
