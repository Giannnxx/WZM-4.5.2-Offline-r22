# WZM Offline (Android — Kotlin & Jetpack Compose)

A native Android rewrite of `Giannnxx/WZM-4.5.2-Offline-r22` built with Kotlin, Jetpack Compose, Material 3, and Gradle Kotlin DSL.

## Architecture & Features

- **Launcher & Data Pack Manager (`LauncherScreen.kt`, `PackManager.kt`)**:
  - Checks script build updates via `https://wzm.tomato.loan/hot/manifest.json`.
  - Reads data pack mirror metadata and device requirements from `https://wzm.tomato.loan/pack.txt` (mirror URL: `https://1823187554.share.123pan.cn/123pan/zM5wjv-Oi43A`).
  - Safely imports user-selected `.zip` data packs via Android's Document Picker (`ActivityResultContracts.OpenDocument`) with Zip Slip protection into `Android/data/com.aistudio.wzmoffline.k7m4pq/files/wzm_datapack/`.
- **Match Configuration (`MatchScreen.kt`)**:
  - Map, mode, bot difficulty, enemy/friendly bot counts, loadout slot, random loadout, and third-person view toggles.
  - Preserves the **Kill Confirmed guard (`kcFix`)**: selecting Kill Confirmed locks the map to Nuketown; leaving Nuketown switches the mode back to Team Deathmatch.
- **Graphics Tuning (`GraphicsScreen.kt`)**:
  - Display, Quality, Effects, and Advanced Dvar (`adv1`–`adv12`) controls with master toggle, mobile data download toggle, and reset-to-default.
  - Displays a lobby-hold warning banner when changing match-locked parameters while a match profile is active.
- **Community Hub (`CommunityScreen.kt`, `WzmApi.kt`)**:
  - Real `HttpURLConnection` client targeting `https://wzm.tomato.loan/api/v1/*` with bearer token persistence and bilingual `X-WZM-Lang` headers.
  - Feed sections (Square, Settings, Bugs, Controls, Weapons, Following, Search, Stickers, Me), post details, replies, likes/favorites, one-tap shared graphics config apply, draft persistence, photo picker image compression, daily check-in, and XP/points history.
- **Tools & About (`ToolsAboutScreen.kt`)**:
  - Live `Choreographer` FPS counter overlay, high refresh rate window request, draggable floating quick ball overlay, controller-mode preference, share-sheet diagnostic log export, manual update check, author credits, and QQ group quick copy/link.
- **Adaptive & Bilingual UI**:
  - Reactive English / Chinese toggle across all screens.
  - Uses `NavigationBar` on compact screens and `NavigationRail` on screens ≥ `600.dp`.

## Original Data File Sources (Reference)

- **Original repository (`launcher/src/Dl7723.java`)**: Queried the 7723 API gateway (`http://m.gateway.7723api.com/v3/` for `GAME_ID = "222824"`) using placeholder signing/encryption keys (`__WZM_7723_SIGN_KEY__`, `__WZM_7723_AES_KEY__`) and unpacked into `getExternalFilesDir(null)`.
- **Mirror link (`server/site/pack.txt`)**: `https://1823187554.share.123pan.cn/123pan/zM5wjv-Oi43A`.

## Omitted / Stubbed Features

- Automatic 7723 download (original repo only ships placeholder API keys).
- Frida runtime script injection, native `libgame.so` hooking, and dynamic `.dex`/`.so` loading.
- Slider captcha UI for email registration (existing account sign-in is supported).
- PHP/MySQL backend (`server/`).

## Build

- Package / Application ID: `com.aistudio.wzmoffline.k7m4pq`
- Namespace: `com.aistudio.wzmoffline`
- Min SDK: 26 · Target/Compile SDK: 36 · JDK: 17
- Run `./gradlew :app:assembleDebug` to build the APK.
