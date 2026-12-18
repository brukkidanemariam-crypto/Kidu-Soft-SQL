# KiduSQL Mobile — Complete Universal Android Project (v1.0.3 / v4)
**Prepared by:** Kidu Soft (ኪዱ ሶፍት)  
**Package:** `com.kidusoft.kidusql`

## What's Included in v4
- **Custom Logo Included:** Your uploaded `KiduSQL` logo across all `mipmap-*` (square & round), `mipmap-anydpi-v26` adaptive icons, and `drawable/kidusql_logo.png`.
- **32-bit & 64-bit Compatibility:** `abiFilters` for `armeabi-v7a`, `arm64-v8a`, `x86`, and `x86_64`, with `minSdk = 21` and `targetSdk = 34`.
- **Gradle 8.9 + AGP 8.7.3 Fix:** Resolves the Gradle 9.9.4 `debugCompileClasspath` mutation error and removes the deprecated `setup-android` `tools` package step.
- **Configuration Cache Disabled:** `org.gradle.configuration-cache=false` set in `gradle.properties`.
- **GitHub Actions Ready:** `.github/workflows/android-build.yml` builds the universal `app-debug.apk` automatically using `gradle/actions/setup-gradle@v3`.
