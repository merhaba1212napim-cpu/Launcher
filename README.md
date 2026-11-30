<h1 align="center">Enhanced Launcher</h1>

<p align="center">
  <img src="assets/logo.png" width="200" alt="Enhanced Launcher logo">
</p>

<p align="center">
  <b>An Android launcher for Minecraft: Java Edition, based on PojavLauncher.</b>
</p>

---

## About

**Enhanced Launcher** is an Android application that runs Minecraft: Java Edition on your phone or tablet. It is a modified version of [PojavLauncher](https://github.com/PojavLauncherTeam/PojavLauncher), which provides the core technology: a Java runtime, OpenGL-to-OpenGL-ES translation, and the glue that lets the desktop game run on Android.

This project keeps that foundation and adds a set of settings, diagnostics, and quality-of-life improvements on top of it. The package is published as `com.enhancedlauncher`, so it can be installed next to the original PojavLauncher.

> **Note on the base project:** PojavLauncher itself has been discontinued upstream. Enhanced Launcher is maintained separately and is not affiliated with the PojavLauncher team. For the successor of the upstream project, see [Amethyst-Android](https://github.com/AngelAuraMC/Amethyst-Android).

Minecraft is a trademark of Mojang Studios / Microsoft. This launcher does not include the game. You need a legitimately purchased Minecraft: Java Edition account to play the full game.

---

## What is new compared to PojavLauncher

- **Themes:** Light, Dark (default), and Pojav green color schemes for the launcher screens. The theme is changed in the main settings and applies immediately.
- **Animations:** Screen transitions (slide and fade), slide-in side panels, and the login progress bar. A switch in the main settings turns all of them off for instant changes.
- **Renderer diagnostics:** The video processor screen lists which renderers are usable on your device and build, and explains why any other renderer is unavailable (missing Vulkan, no Zink binary, missing OpenGL ES 3, missing library in the build).
- **Automatic fallback to gl4es:** If the selected renderer does not finish starting within 30 seconds, the next launch uses gl4es (`opengles2`) and tells you why.
- **Memory counter:** An optional on-screen counter shows the memory used by the app process. The game's JVM runs inside this process, so the number includes the game's memory.
- **Quick renderer switch in game:** The in-game quick settings menu lets you pick a renderer. Applying it saves the choice and restarts the launcher (the running game closes, so start it again afterwards).
- **Settings backup and restore:** Export your launcher settings to a JSON file and import them later from the Miscellaneous screen. Tokens, passwords, and email addresses are never written to the backup and are ignored on import.
- **Full game by default:** An account without a Minecraft profile now shows an error instead of silently falling back to a demo session.
- **Shader cache:** Compiled shaders are kept between launches (`MESA_GLSL_CACHE_DIR`). You can turn the cache off or clear it from the video processor screen.
- **Renderer-specific image settings:** The video processor screen shows the settings of the selected renderer only: gl4es mipmap and normal handling, and VSync for Zink.
- **Debug screen:** Device, Android version, ABI, GPU, renderer, installed Java runtimes and the latest log size, with a button to share the log. It is under Miscellaneous.
- **Cleaner main menu:** The wiki and Discord buttons were removed.
- **Experimental sharpening setting:** A switch in the video processor screen, stored for future use. In this version it has no visible effect yet.
- **FSR 1 sources:** AMD FidelityFX Super Resolution 1.0 headers are included under `app_pojavlauncher/src/main/jni/third_party/fsr/` (MIT license). They are not wired into the render path yet.

---

## Renderers

| Renderer | Based on | Notes |
|---|---|---|
| OpenGL ES 2 (gl4es) | gl4es 1.1.4 | Default and the fallback renderer |
| Vulkan (Zink) | Mesa Zink over Vulkan | Needs a device with Vulkan support and the Zink binary |
| OpenGL ES 3 (LTW) | LTW library | Used automatically for Minecraft 1.17 and newer when available |
| OpenGL ES 3 (LTW custom) | Custom LTW build | Included in the APK for arm64 devices |
| MobileGlues (custom) | [MobileGlues](https://github.com/MobileGL-Dev/MobileGlues) | OpenGL to OpenGL ES translation layer, bundled as `libr_mobileglues.so` (LGPL-2.1). Its settings are read from `/sdcard/MG` |
| OpenGL ES 2 (NG-GL4ES) | NG-GL4ES | Available when `libr_ng_gl4es.so` is present in the build |

Custom renderers can be dropped into `app_pojavlauncher/src/main/jniLibs/arm64-v8a/` as `libr_<name>.so`. See `RENDERER_DROPIN.md` for the requirements.

---

## About MobileGlues

MobileGlues is an OpenGL to OpenGL ES translation layer. It is bundled in the APK as `libr_mobileglues.so` and selected as the custom MobileGlues renderer. It is distributed under the GNU LGPL-2.1, see the MobileGlues project for its license and documentation. Its own configuration is read from `/sdcard/MG`, and the debug screen shows which renderer is active.

## Requirements

- An Android device running Android 5.0 (API 21) or newer, arm64 recommended.
- At least 2 GB of RAM for modern Minecraft versions.
- A Microsoft account that owns Minecraft: Java Edition.

---

## Building from source

Prerequisites:

- JDK 8 for the Java modules and JDK 17 for Gradle (the CI workflow sets up both).
- Android SDK with platform 34 and build tools.
- Android NDK `25.2.9519653`.

Build a debug APK:

```bash
./gradlew :app_pojavlauncher:assembleDebug
```

On Windows:

```bat
gradlew.bat :app_pojavlauncher:assembleDebug
```

The APK is written to `app_pojavlauncher/build/outputs/apk/debug/`. The debug build uses the `.debug` package suffix, so it installs next to the original PojavLauncher.

GitHub Actions runs the same build on every push to `main` (see `.github/workflows/build.yml`).

---

## Installation

1. Build the APK or download it from the Actions artifacts.
2. Install it on your device and allow installation from unknown sources if asked.
3. Open the launcher, add your Microsoft account, and create a profile for the Minecraft version you want.
4. Press **Play**. For the best performance, start with the default renderer and try the others from the video processor screen.

---

## Known limitations

- The experimental sharpening switch does nothing visible yet.
- Some panels use fixed dark colors, so the light theme is not complete everywhere.
- The changes were written and syntax-checked, but they have not been tested on every device and renderer. Please report build errors and crashes.
- Performance depends heavily on the device. The FPS counter and the memory counter help compare settings.

---

## Credits

- **PojavLauncher team** for the original launcher and its runtime work.
- **gl4es** and **NG-GL4ES** contributors for the OpenGL-to-OpenGLES layer.
- **AMD FidelityFX** for FSR 1.0 (MIT license).
- **LWJGL**, **Mesa**, and the other open-source projects this launcher builds on.

---

## License

This project is licensed under the **GNU Lesser General Public License v3.0**. See [LICENSE](LICENSE) for the full text. Third-party components keep their own licenses, see the files under `third_party/` and `app_pojavlauncher/src/main/jni/third_party/`.
