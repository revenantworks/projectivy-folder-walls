# Folder Walls for Projectivy

A wallpaper plugin for [Projectivy Launcher](https://github.com/spocky/miproja1) on Android TV and
Fire TV. It rotates your own pictures from one folder on the TV, on Projectivy's own timer.

Why it exists: on Fire TV and other non-Shield devices, Projectivy's built-in folder picker often
fails, and its video, GIF and Lottie wallpapers can show only a still frame. A plugin sidesteps
both: Projectivy asks it for pictures and swaps between them every N minutes.

## Use it

1. Install the APK from [Releases](../../releases) (sideload it with Downloader, a file manager or
   `adb install`).
2. Copy your pictures (JPG, PNG, WebP, GIF, BMP, HEIC) into **`Pictures/Wallpapers`** on the TV's
   storage. Any way works: a file manager, a "send files to TV" app, or
   `adb push mypic.jpg /sdcard/Pictures/Wallpapers/`.
3. Open **Folder Walls** from the TV's app list once and choose **Allow access to photos**. The
   screen then shows how many pictures it found.
4. In Projectivy: **Settings > Appearance > Wallpaper > Launcher wallpaper > Folder Walls** (near
   the bottom of the list). Set **Update frequency** to how often it should change.

New pictures show up within about 30 minutes. Projectivy picks at random, so the same picture can
come up twice in a row. 4K pictures look best on a 4K TV.

## Privacy

Folder Walls reads only the files directly inside `Pictures/Wallpapers`. It has no internet
permission, and it hands pictures to Projectivy only: any other app that asks is refused.
To report a way around that, see [`SECURITY.md`](SECURITY.md).

## Build

Local checks in one command (one PASS/FAIL line per step): `python tools/ci_local.py`.

JDK 21 and the Android SDK (platform 37).

```
./gradlew assembleDebug
```

Release builds are signed by the maintainer with `python tools/release.py`. The key stays off
GitHub, and the signing certificate's SHA-256 is
`350708c3547cb6b79e124c8d8e8b4e4403077d27b0c4d75c6298bda858e192b5`.

`api/` is Projectivy's plugin API, unchanged from the developer's Apache-2.0 template
([spocky/projectivy-plugin-wallpaper-provider](https://github.com/spocky/projectivy-plugin-wallpaper-provider)).
`app/` is this plugin.

## Made with AI

Revenantworks™ builds with AI: an AI model wrote this plugin, and a person tested it on a Fire TV
(Hisense AFTCIBFBD1, Fire OS 8) before release.

## License

Apache License 2.0. See `LICENSE` and `NOTICE`. Projectivy is spocky's project; this plugin is not
affiliated with it.
