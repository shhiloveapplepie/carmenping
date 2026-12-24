# Carmenping

Android-first movie and TV discovery and playback app.

## Stack
- Kotlin + Jetpack Compose for Android UI
- Rust shared library for source-resolution logic (JNI)
- AndroidX Media3 ExoPlayer for authorized playback URLs
- GitHub Actions builds the ARM64 debug APK

## Build
Pushes to `main` and manual Actions runs build a debug APK. Download it from the workflow run's Artifacts section.

The initial app is a working scaffold. Catalog metadata and provider adapters are integration points; no third-party streaming provider is assumed to be authorized or available until its documented API/embed integration is configured.

## Local build requirements
- JDK 17
- Android SDK 35 and NDK 27.0.12077973
- Rust stable
- `cargo-ndk`
- Gradle 8.9+
