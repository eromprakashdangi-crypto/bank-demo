# BankDemo

Multi-module Android retail banking app in Kotlin and Jetpack Compose.

The goal is simple: keep common banking stuff (auth, networking, local DB, shared UI) in separate library modules so other apps (corporate, wealth, cards) can reuse them without copy-pasting code.

## Demo

https://github.com/user-attachments/assets/22978151-bd9c-48d3-baf9-a5137cd3ad01

## Architecture

```mermaid
flowchart TB
    app[":app<br/>MainActivity, DashboardRepository"]
    ui[":core-ui<br/>BalanceCard"]
    net[":core-network<br/>Retrofit + OkHttp interceptor"]
    auth[":core-auth<br/>EncryptedSharedPreferences"]
    db[":core-db<br/>Room balance cache"]

    app --> ui
    app --> net
    app --> db
    net -. "token lambda" .-> auth
```

## Modules

- **`:app`** - Sample retail banking app with a **Welcome → Dashboard** flow:
  - **Stale-while-revalidate UX:** Navigating to the dashboard immediately renders the last cached balance (no blank loading screen), triggers a simulated 1.5s background refresh, updates the balance with Indian currency formatting (`en_IN`), and persists it across visits.
  - **Back & re-enter flow:** Tapping **Back** returns to the Welcome screen, entering the dashboard again shows the cached amount right away and fetches a fresh balance in the background.
  - `DashboardRepository` runs parallel calls inside `supervisorScope` with `runCatching` so if one API fails, the rest of the dashboard still loads.
- **`:core-auth`** - Token storage using `EncryptedSharedPreferences` and `MasterKey`.
- **`:core-network`** - Retrofit + OkHttp builder. Takes `baseUrl`, timeouts, and a `tokenProvider` lambda so nothing is hardcoded.
- **`:core-db`** - Room database cache for account balance, exposed as a `Flow`.
- **`:core-ui`** - Reusable Compose `BalanceCard` featuring:
  - Sensitive data masking with an eye-icon toggle (`₹••,•••.••`)
  - Dynamic `Last updated at:` timestamp
  - Subtle background `LinearProgressIndicator` and disabled `Refresh` state while fetching

## Testing

Instrumented Compose UI tests are included in both `:core-ui` and `:app`:

- **`:core-ui` (`BalanceCardTest.kt`)** — Verifies title, balance, and timestamp rendering, eye-icon show/hide masking, `Refresh` click callback, and button disabled state during refresh.
- **`:app` (`MainActivityTest.kt`)** — Verifies the **Welcome → Dashboard → Back** flow and confirms the cached balance renders immediately on entry.

Run them with an emulator or device connected:

```bash
./gradlew :core-ui:connectedDebugAndroidTest :app:connectedDebugAndroidTest
```

## Using these modules in other apps

All four `core-*` modules have `maven-publish` configured (`com.dev.bankdemo:<module>:1.0.0`) and `consumer-rules.pro` files in place.

**Local testing (`mavenLocal`):**
```bash
./gradlew publishToMavenLocal
```

Add `mavenLocal()` in the other app's `settings.gradle.kts`, then pull what you need:
```kotlin
dependencies {
    implementation("com.dev.bankdemo:core-auth:1.0.0")
    implementation("com.dev.bankdemo:core-network:1.0.0")
    implementation("com.dev.bankdemo:core-db:1.0.0")
    implementation("com.dev.bankdemo:core-ui:1.0.0")
}
```

**For teams / CI:** Point the `publishing` block in each `core-*` module to GitHub Packages or Artifactory and run `./gradlew publish`.

**Monorepo:** If the other app lives in this same repo, just add it to `settings.gradle.kts` and use `implementation(project(":core-network"))`, etc.

## Notes

- Dependencies are managed in `gradle/libs.versions.toml` (including `material-icons-extended` in `:core-ui` for the eye-icon toggle).
- The demo simulates the Room cache in `MainActivity` state (`cachedBalance` + `lastUpdated`) so navigating back and forth demonstrates the stale-while-revalidate pattern cleanly.
- For a full production setup, the next steps would be adding KSP for Room schema migrations, an OkHttp `Authenticator` for 401 token refreshes, and a `ViewModel` + `StateFlow` layer.

## Running

```bash
./gradlew clean assembleDebug
./gradlew installDebug
```
