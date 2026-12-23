<div align="center">

# Sonic

**A pure, minimal, open-source music player for Android — built with high priority for local device music, fast online search, playback, and offline downloads.**

*Forked from [Mochy Music](https://github.com/realidkroo/mochy-music) by realidkroo · Maintained by [JishnuPG-tech](https://github.com/JishnuPG-tech)*

</div>

---

### Why Sonic?
- **Local Music First:** Instant, 100% offline playback of your device's local audio (`MediaStore`), sorted newest-first with zero internet required.
- **Minimal & Fast:** Streamlined Home screen (**Trending Now**, **Top Charts**, **New Releases**, **Top Playlists** via JioSaavn) and clean Library (**All**, **Downloads**, **Playlists**, **History**).
- **Search & Download:** Search across **JioSaavn** and **YouTube Music**, stream seamlessly, or download tracks for offline listening.
- **Private & Free:** Open source (GPL-3.0), zero ads, zero paywalls, and no telemetry.

---

## How to Build

- **Android Studio** (latest stable, JDK 21)
- **Android SDK 37** & **NDK `27.0.12077973`**

```bash
git clone https://github.com/JishnuPG-tech/Sonic.git
cd Sonic
./gradlew :app:assembleArm64FossRelease
```

---

<!-- mochy-credit:start · f208ad37 -->
## Forking Mochy

Forks are welcome, that's what open source is for! Just two asks:

- **Keep the credit.** If you rename it, please keep credits of this app, the other project that helped mochy possible.
- **Keep it free.** Mochy is not monetized and never will be. Please don't put features behind a paywall. A donation page is fine.

<!-- mochy-credit:end -->

---

## Upstream Credits

- **Mochy Music** by [realidkroo](https://github.com/realidkroo/mochy-music) — Base project.
- **ViviMusic** by [vivizzz007Z](https://github.com/vivizzz007/vivi-music) — Base app.
- **Metrolist** by [Mostafa Alagamy](https://github.com/mostafaalagamy/Metrolist) — Base framework.
- **SimpMusic** by [maxrave-dev](https://github.com/maxrave-dev/SimpMusic) — Lyrics API provider.
- **ArchiveTune** by [Rukamori](https://github.com/rukamori/ArchiveTune) — Design and architectural inspiration.
- **RiMusic / InnerTube** by [fast4x](https://github.com/fast4x/RiMusic) — YouTube Music InnerTube API wrapper.
- **LRCLib** by [tranxuanthang](https://github.com/tranxuanthang/lrclib) — Synchronized LRC lyrics.
- **Monochrome Music** by [monochrome-music](https://github.com/monochrome-music/monochrome).
- **InnertubeX** by [nyxiereal](https://github.com/metrolistGroup/innertubex).
