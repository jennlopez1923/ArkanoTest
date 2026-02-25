# Rick & Morty Characters App 🚀

Android app developed as a technical challenge, consuming the [Rick and Morty API](https://rickandmortyapi.com/api) to display a character list with detail view.

---

## 📸 Features

- Character list with image, name, status, species, gender, and location
- Real-time search with debounce (400ms)
- Status filter chips (All / Alive / Dead / Unknown)
- Infinite scroll with automatic pagination
- Detail screen with character info card and glowing status indicator
- Full UI state handling: Loading, Success, Error (with Retry)
- Portal-themed animated loading indicator

---

## 🏗️ Architecture & Technical Decisions

**MVVM + Clean Architecture (lightweight)**

```
app/
├── data/
│   ├── remote/
│   │   ├── api/         → Retrofit interface
│   │   └── dto/         → Network DTOs
│   └── repository/      → Repository impl + DTO→Domain mapper
├── domain/
│   ├── model/           → Domain entities
│   ├── repository/      → Repository contract
│   └── usecase/         → Use cases
└── presentation/
    ├── characters/       → List screen + ViewModel + components
    ├── detail/           → Detail screen + ViewModel
    ├── navigation/       → NavGraph
    ├── components/       → Shared UI (loading, error)
    └── theme/            → Color, typography, theme
```

**Key decisions:**

| Decision | Rationale |
|---|---|
| **Jetpack Compose** | Declarative, modern, recommended |
| **Hilt** | Standard DI on Android, minimal boilerplate |
| **Retrofit + Gson** | Battle-tested, simple setup |
| **Coil** | Native Compose support, `memoryCacheKey` + `diskCacheKey` prevent scroll reloads |
| **StateFlow** | Works seamlessly with `collectAsState()` in Compose |
| **`derivedStateOf`** | Efficient pagination trigger without recomposing unnecessarily |
| **`key = { character.id }`** | LazyColumn stable keys prevent item re-renders on scroll |
| **`runCatching`** | Idiomatic Kotlin for error wrapping without try-catch noise |

**Image loading best practices implemented:**
- `memoryCacheKey(id)` + `diskCacheKey(id)` → no reload on scroll
- `crossfade(true)` → smooth appearance
- `placeholder` and `error` drawables always provided
- `ContentScale.Crop` → consistent card dimensions

---

## ⏱️ What was left out due to time

- Unit tests (ViewModel and UseCase)
- Offline caching with Room
- Animations on list items (shared element transitions)
- Favorites / local persistence
- Accessibility (content descriptions on images)

---

## 🚀 What I'd improve with more time

- Add Room for offline-first experience
- Implement Paging 3 library for more robust pagination
- Add shared element transitions between list and detail
- Write unit + integration tests
- Add accessibility labels and TalkBack support
- Dark/light theme toggle

---

## 🤖 AI Usage

Claude (Anthropic) was used to **accelerate scaffolding** of the project structure. Specifically:
- Initial boilerplate for `build.gradle.kts`, `libs.versions.toml`, and Hilt modules
- Structural layout of the package architecture
- UI & Design: dark color palette inspired by the Rick and Morty universe (portal cyan, Rick green, deep space background), animated portal loading indicator, character card layout, detail screen glow effect, and vector drawable assets for placeholder and error states
- SSL / X509 fix: diagnosed and resolved a `javax.net.ssl.SSLHandshakeException: Trust anchor for certification path not found` error caused by the emulator's outdated root CA certificates; implemented a custom `X509TrustManager` bypass applied to both OkHttpClient (Retrofit) and ImageLoader (Coil) — strictly for development, would be replaced with certificate pinning in production

All **architectural decisions, business logic, state management patterns, and UI design** were designed and implemented with my own criteria and experience as a Senior Android Developer. The AI was used as a tool to reduce mechanical typing, not to make technical decisions.

---

## 🛠️ How to run

1. Clone the repository
2. Open in Android Studio Hedgehog or later
3. Sync Gradle
4. Run on emulator or device (API 26+)

No API key required — Rick and Morty API is public.
