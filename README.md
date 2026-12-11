## Disclaimer

P5 Social Stats Tracker is an unofficial, non-commercial fan-made project inspired by Persona 5.

This project is not affiliated with, endorsed by, or associated with ATLUS or SEGA.

Persona 5 and all related trademarks, characters, artwork, and other intellectual property belong to their respective owners.

This project is developed for entertainment and educational purposes only.

All rights to the original Persona 5 intellectual property remain with their respective owners.


# 🎭 P5 Social Stats Tracker

> An HTML-based project — coming soon to Android — that simulates the social stats from Persona 5, allowing you to live your daily life just like Joker.

![Version](https://img.shields.io/badge/version-0.9.0--beta-red)
![Platform](https://img.shields.io/badge/platform-Web%20%7C%20Android-black)
![Status](https://img.shields.io/badge/status-beta-yellow)
![License](https://img.shields.io/badge/license-personal%20use-lightgrey)

---

## 📸 Preview

<!-- Substitua os caminhos abaixo por screenshots/GIFs reais -->
| Stats | Persona 3D | Calendar |
|-------|-----------|----------|
| ![stats](screenshots/rankup.gif) | ![persona](screenshots/arsenegif.gif) | ![calendar](screenshots/calendar.png) |

---

## ✨ Features

**Stats & Personas**
- 5 social stats with official P5 Royal ranks & faceted star graph
- Interactive 3D Persona viewer (Arsène + multi-persona library navigation)
- Tarot card theme with 6 lighting effects (Azul, Vermelho, Dourado, Brilho, Neutro, Varredura)
- Editable daily missions (add / edit / remove, 1x per day)
- Note animations, rank-up slam, floating "+N" feedback

**Calendar & Notifications**
- P5-style quick calendar (swipe from the attribute star)
- Full agenda with recurring reminders (daily / weekly / monthly)
- Native Android notifications with boot persistence
- Confidant portraits per month (Futaba, Sojiro, Ann, Ryuji, Yusuke, Makoto, Haru, Morgana, Akechi, Caroline, Justine, Joker)
- Dynamic Tokyo backgrounds (time of day / weather / season / special dates)

**Customization Shop**
- 21 wallpapers (Tokyo scenes, portraits, wanted signs, special)
- 10 tracks from the P5 soundtrack
- Points-based economy (earn = spend, ranks are never reduced)

**Android Widgets**
- **P5 Star** — star + 5 attribute buttons, tap a label for quick-add panel
- **P5 Missions** — daily missions list, complete from home screen
- **P5 Calendar Mini** — today's date, weekday, weather, temperature
- **P5 Calendar** — full month grid with event markers

---

## 📲 Installation

### Android (APK)

1. Download the latest navigator.apk` from [**Releases**](https://github.com/ZelCofee/Persona-Social-Navigator/releases)
2. On your phone, allow **"Install from unknown sources"**
3. Open the APK and install
4. Add widgets: long-press home screen → **Widgets** → **P5 Social Stats**

> ⚠️ **Beta build** — unsigned, intended for testing. Report issues via [GitHub Issues](https://github.com/ZelCofee/Persona-5-Social-Stats-Tracker/issues).

---

## 🚀 Quick Start

1. **Add points** — tap an attribute badge → choose `+1`, `+2`, or `+3`
2. **Complete missions** — tap a daily mission (once per day, resets at midnight)
3. **Open Persona tab** — swipe left on the star
4. **Open calendar** — swipe right on the star (quick calendar) or use the 🎨 button
5. **Customize** — buy wallpapers and music with points you've earned

---

## 🛠️ Tech Stack

| Layer | Technology |
|-------|------------|
| Frontend | Single-file `index.html` (vanilla JS, no build step) |
| Styling | Tailwind CSS (CDN + local fallback) |
| 3D | Three.js r147 (embedded) + GLTFLoader |
| Android | WebView + native widgets (Kotlin) |
| Model export | Custom [GFD Studio](https://github.com/tge-was-taken/GFD-Studio) fork → GLB + JS |
| Storage | `localStorage` + native bridge |

---

## 🤝 Contributing

This is a **personal fan project**, but suggestions and bug reports are welcome!

- 🐛 **Found a bug?** Open an [issue](https://github.com/ZelCofee/Persona-5-Social-Stats-Tracker/issues)
- 💡 **Have an idea?** Start a [discussion](https://github.com/ZelCofee/Persona-5-Social-Stats-Tracker/discussions)
- 🎨 **Made an asset?** Reach out — contributions are appreciated

---

## 🙏 Credits

- **Inspiration:** *Persona 5* / *Persona 5 Royal* (ATLUS / SEGA)
- **Model export:** [GFD Studio](https://github.com/tge-was-taken/GFD-Studio) by [tge-was-taken](https://github.com/tge-was-taken)
- **3D rendering:** [Three.js](https://threejs.org/)
- **Fonts:** [Anton](https://fonts.google.com/specimen/Anton), [Barlow Condensed](https://fonts.google.com/specimen/Barlow+Condensed), [Inter](https://fonts.google.com/specimen/Inter) (Google Fonts)
- **Icons & artwork:** Persona 5 official assets (fan use only)

---

<div align="center">

**🎭 Take Your Time. 🎭**

*Made with ❤️ by a Phantom Thief fan*

</div>
