# Changelog

All notable changes to **P5 Social Stats Tracker** will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

> **Disclaimer:** Unofficial, non-commercial fan project inspired by Persona 5.
> Not affiliated with, endorsed by, or associated with ATLUS or SEGA.
> Persona 5 and all related IP belong to their respective owners.
> This project is for entertainment and educational purposes only.

---

## [Unreleased]

### Planned
- Velvet Room with Tarot card readings (earn Personas)
- Confidants with chats, social levels & mood system
- Lavenza special events
- Justine & Caroline special requests
- Morgana tutorial + story mode + custom name
- Real-life map marking on in-game map
- Velvet Engine (3D scenes in Velvet Room)
- Persona Card Editor (position/animation/lighting)
- Backup → full save system
- Auto/manual language switching (i18n)
- Goals bar
- Special notifications
- More wallpapers, music, icons, customization
- Mobile widget improvements

---

## [0.9.0] — Feature-Complete Beta

### Summary
All core features implemented: stats, Persona 3D viewer, calendar, notifications,
customization shop, music, and native widgets. Pending: final native compilation
and device testing.

---

### Added — Stats & Core (Fase 1)

- Single-page HTML app with the five classic Persona 5 social stats
  (Knowledge, Guts, Proficiency, Kindness, Charm)
- Star graph with attribute emblems at each point
- Official P5 Royal rank thresholds (34/11/12/14/6) with rank names
  (e.g. *Oblivious* → *Learned* for Knowledge)
- Embedded assets: logo, icons, RANK UP / RANK MAX animations, click sounds
- Note animation over the touched badge when adding points
- Widget mode (hides everything except the star + bottom bar)
- History with undo + daily point total
- Persistence via `localStorage`
- Floating "♪ +N" feedback and badge pop on point gain

### Added — Daily Missions (Fase 1)

- Editable daily missions (add / edit / remove)
- Each mission only completable once per day (resets at midnight, local time)
- Progress counter ("Hoje: 2/7")
- Deleting a mission from the journal re-enables it
- Missions saved with progress and included in backup

### Added — Android App & Widgets (Fase 2)

- Android Studio project (WebView + native widgets), package `com.p5.socialstats`
- "P5 Estrela" widget: +1 direct with 5 buttons (KNOW / GUTS / PROF / KIND / CHARM)
- "P5 Missões do dia" widget: complete daily missions from home screen
- JS ↔ Kotlin bridge for shared data (points, missions, history)
- Quick-add panel (`QuickAddActivity`): tap a label to open +1/+2/+3 with optional description
- App reloads points when returning; widget updates every ~30 min
- Star widget redesigned: star only with labels around it (no black bg, no red border, no bottom buttons)
- Label taps open the same point panel as the app (with animation + sound)
- Center tap opens the app

### Added — Customization Shop (Fase 3)

- Wallpaper shop: 21 items + free "Padrão" (default)
- Currency: each point earned = 1 balance (does not reduce ranks)
- **Categories:**
  | Category | Items | Price |
  |----------|-------|-------|
  | Tokyo (3 city scenes) | 3 | 20–30 pts |
  | Portraits (red bg, 8 characters) | 8 | 50 pts |
  | Wanted Signs (9 characters) | 9 | 75 pts |
  | Special ("Let Us Start the Game") | 1 | 150 pts |
- Two-tap purchase confirmation + equip flow
- Equipped wallpaper appears behind the star (ring background semi-transparent)
- Category tabs; `WALLPAPERS` block at top of file for easy editing
- Shop data stored in secondary `localStorage` slot (widget safety)

### Added — Agenda & Notifications (Fase 3)

- "Agenda" card below the star: today's reminders, overdue, upcoming days
- Monthly calendar grid with color dots (red = pending, yellow = done)
- Reminders with:
  - Title, date, time (or "no time" → defaults to 09:00)
  - Repetition: daily / weekly / monthly
  - Advance warning: at time / 10 min / 30 min / 1 h / 1 day before
  - P5 icon (14 options)
  - Optional attribute points (paid once per occurrence; only if completed today/yesterday)
- Future days cannot be completed; past days count as done but give no points
- In-app banner with Morgana at reminder time; "Agenda: N pendentes" summary on open
- Agenda included in backup and **not** cleared by "Reset All Progress"
- **Native Android code provided:**
  - `ReminderScheduler.java`, `ReminderReceiver.java`, `BootReceiver.java`
  - `BRIDGE_SNIPPET.java` (3 bridge methods)
  - `MANIFEST_ADDITIONS.xml` (permissions + receivers)
- Re-schedules next 45 days on each app open and on agenda change
- `BootReceiver` re-schedules after device reboot
- White monochrome notification icon (`p5_notif_icon.xml`)
- `USE_EXACT_ALARM` permission for Android 13+ exact timing

### Added — Calendar Visuals (Fase 4)

- Confidant portrait per month (12 months, fixed order):
  Futaba, Sojiro, Ann, Ryuji, Yusuke, Makoto, Haru, Morgana, Goro Akechi, Caroline, Justine, Joker
- Special icons on days with marked events
- Tokyo night background behind the calendar
- Yellow "!" beside month names with reminders (also on ◀ ▶ arrows)
- 12 Tokyo textures (4096 px → 1600 px WebP, ~1.6 MB total)
- Dynamic background by:
  - **Time of day:** day / afternoon / night (night starts ~20h)
  - **Weather:** sun / cloudy / rain / snow
  - **Season:** summer heat (≥30°C) → `af_heat_island`; winter (≤2°C) → snow; hemisphere from saved location (default: Brazil)
  - **Special dates:** July 7 → `night_tanabata`; Dec 24–25 → `night_xmas` (when not raining/snowing)
- Smooth fade on background change
- Horizontal framing at 76% (shows Tokyo Tower)

### Added — Quick Calendar (Fase 5)

- Two-page pager in the star area:
  - Page 1 = star + attribute buttons (intact)
  - Page 2 = quick calendar
- Slide or use arrows/dots; title changes to "CALENDÁRIO" on page 2
- P5-style layout: today large in center with dagger + weekday word;
  previous/next days in arc, edges clipped
- Tap a day to center it with smooth animation; month/year rollover works
- "HOJE" button returns to today; tapping the center day opens the full agenda
- Reuses existing day/twilight/night crossfade (same function + timing)
- **"★ Evento importante"** field in reminder editor:
  - Phantom Thieves top hat on the marked day
  - "Próximo evento importante" sign with title + days remaining
  - Red rings in the sky if today or tomorrow has an important event
- Holidays get a red star marker; common events use the chosen icon
- Recurring reminders do **not** show an icon (avoids daily clutter)
- Day weather displayed at the top

### Added — Persona 3D Viewer (Fase 5)

- Persona tab accessible by swiping the attribute star
- Also accessible via "★ Stats" and "Persona" buttons at the bottom
- Interactive 3D model:
  - Drag to rotate (horizontal); pinch to zoom; double-tap to center
  - Tap model to play an animation once and return to idle
  - Vertical page scroll still works over the model
- `Three.js r147` + `GLTFLoader` + GLB embedded (no CDN, works offline)
- First open loads the model ("Invocando…"); subsequent opens are instant
- 3D renders only while the tab is visible (performance)
- Fallback: "3D indisponível neste aparelho" if WebGL is unavailable

### Added — Persona Lighting Effects (Fase 5)

- Button ✦ (replaces auto-rotate) cycles 6 lighting/reflection effects:
  1. **Azul** (original, default)
  2. **Vermelho** (red backlight + red outline glow)
  3. **Dourado** (gold backlight, lights the wings)
  4. **Brilho** (smoother surface, stronger body reflections)
  5. **Neutro** (flat white light, no outline glow)
  6. **Varredura** (blue reflections orbit the persona continuously)
- Smooth transition between effects
- Effect name shown as tooltip for ~1.5 s
- Choice persisted in `localStorage` (`p5_persona_light`)
- Independent module at end of `index.html`; removable to restore auto-rotate

### Added — Tarot Card Theme (Fase 5)

- Persona tab styled as a Tarot card:
  - White frame, numeral "0" at top
  - Red window with rays and halftone
  - "LE MAT" in white with black outline (French naming, matching other cards)
- Arsène breaks out of the frame (hat, wings, boots extend beyond the border)
- Open wings overlay the grey stars
- Grey star cluster background (from *Dancing in Starlight* sheet, lightened)
- Arsène emblem as a small seal in the top-left corner
- Card tilts and jumps when the model is touched
- Blue/cyan lighting on Arsène (replaced red/yellow backlights + cool fill light)
- Wings get a bluish sheen; outline glow is blue

### Added — Persona Animation & Sound (Fase 5)

- Pose A/B buttons removed
- Idle (Pose B) plays in a loop; tap triggers Pose A once, then returns to idle
- Tap triggers two sounds:
  - `persona_flame.wav` immediately
  - `laugh.wav` 0.25 s later
- Sounds respect the app's sound toggle
- Interaction volume reduced by 20%
- Remaining buttons: auto-rotate and center
- Double-tap model also centers
- 360° spin removed from the tap interaction
- WAVs converted to MP3 before embedding (~90 KB added instead of ~600 KB)

### Added — Music Shop (Fase 7)

- ♪ Music tab in Customization, next to Wallpapers
- 10 tracks, WAV (~800 MB) → MP3 80 kbps (~40 MB total)
- **Pricing:**
  | Track | Points |
  |-------|--------|
  | Colors Flying High (movie version) | 40 |
  | Life Will Change (instrumental) | 60 |
  | Rivers in the Desert (instrumental) | 60 |
  | Wake Up, Get Up, Get Out There | 100 |
  | Throw Away Your Mask | 100 |
  | Blooming Villain | 100 |
  | I Believe | 100 |
  | Rivers in the Desert (vocal) | 100 |
  | Life Will Change (vocal) | 150 |
  | Last Surprise (vocal) | 150 |
- 18 s preview button + purchase button per track
- Purchase with confirmation; buying immediately plays the track
- Loop playback with top bar showing current track + "Parar" button
- Purchased tracks and selection saved with progress
- **Changed:** 🔊 button now mutes **only** the music track (sound effects always play)
- Auto-pause when app goes to background, in widget, or in quick mode
- "Wake Up, Get Up, Get Out There" cut at first silence: 9:25 → 4:34
- `music/` folder must sit next to `index.html` (`assets/music/*.mp3`)

### Added — Multi-Persona Library (Fase 6)

- Navigation between multiple personas in the Persona tab:
  - ‹ › arrows beside the name
  - List with search (ignores accents, accepts ID)
  - Last persona remembered on reopen
- File priority: `PS####.js` over `PSZ####.js`
- Names and IDs from `persona_5_royal_ids_0000_0461.xlsx`
- Light effect ✦ re-applied on each persona switch
- Memory freed when switching models
- Fallback: tries `Personas/<spreadsheet name>/PS<id>.js`; gives up after 25 missing models
- Index generated by `gerar-indice-personas.bat` / `.ps1` → `Personas/index.js`

### Added — GFD Studio Fork (Fase 6)

- Fork of [GFD Studio](https://github.com/tge-was-taken/GFD-Studio) with GLB export
- New GLB exporter (no Assimp, no FBX SDK dependency):
  - `GFDLibrary/Conversion/GlbExporter.cs`
  - `GFDStudio/IO/GlbBatchExporter.cs`
  - `GFDStudio/GUI/Forms/MainForm.GlbExport.cs`
- Two new menu items in Tools:
  - **Export Models + Animations to GLB (select files)**
  - **Mass Export Models + Animations to GLB (directory)**
- Each model exports as `.glb` with mesh, skeleton, textures, and all animations
- Merges animations from `.gap` files in the same folder (by name prefix, or all if no match)
- Generates `manifest.json` + `export_log.txt` per output folder
- **Material fixes:**
  - `OPAQUE` vs `BLEND` based on game `DrawMethod`
  - `KeepAlpha` option preserves glow-map alpha
  - All material maps exported (including `eye_uvscrl`, listed in `materials[].extras.gfd.maps`)
  - Material animation tracks exported to `animations[].extras.gfdMaterialTracks`
- Duplicate animations discarded and logged
- Textures resized to 1024 px by default (`MaxTextureSize` option)
- **Also exports `.js`** alongside `.glb` (format: `window.PERSONAS["ps0458"] = "..."`)
- `GFD-Studio-sem-FBXSDK.zip` alternative build (uses Assimp instead of FBX SDK)

### Changed — Refactors & Renames

- **Points scale:** 2/4/7 → **1/2/3** (bottom bar +1, panel +1/+2/+3, custom task starts at +1, quick missions rescaled)
- **Star visual:** redesigned as faceted star (light/dark side per point, mini-star at center, rank dots on each axis, soft golden glow) — fixes deformation when one stat far exceeds neighbors
- **Button rename:** "Modo Widget" → **"Customização"** (with 🎨 icon; empty panel with "Em breve")
- **Node format:** single embedded GLB (~7 MB base64) → `arsene.js` file (`window.PERSONAS["arsene"]`)
- **Persona file format:** `.glb` (6.2 MB) → `.js` with 1024 px textures (`kaguya.js` = 5.3 MB, `ps0452.js` = 2.5 MB)
- **Auto-rotate button** → lighting effects cycle button (✦)
- **Pose A/B buttons** → tap-to-trigger Pose A + return to idle
- **Music mute** now affects only the music track (not sound effects)
- **Star widget layout** → star only with labels around (no bg/border/bottom buttons)
- **Mini calendar widget** → removed red background and rays (now just date, weekday, weather, period, temperature with white outline)
- **Calendar stars** → removed from holidays (red number + "★ Holiday" label suffice)
- **Arsène default animation** → Pose B as idle (tap triggers Pose A)

### Fixed — Bugs

- **Duplicate animation** (`BASE|0` = `BASE|2`) auto-discarded by comparing data
- **Animation only played once** — browser reused finished image; now a fresh copy fires each time
- **Normal point sound too quiet** — tripled (+200%) with limiter
- **Special animation played twice** — video contained the cycle twice; now uses only the first cycle (sound cut at same point, smooth fade-out)
- **Custom task delay** 6.8 s → 3.6 s (matches other sounds)
- **Widget package conflict** — manifest pointed to `com.zelcofee…` but code was in `com.p5.socialstats`; Android couldn't find widget and rendered an empty layout
- **Blank widget** — same package conflict; fixed in subsequent APK
- **FBX SDK path mismatch** — `.vcxproj` pointed to `2020.3.7`, user had `2020.3.12`; 6 paths corrected (4 in `2020.3.7` configs + 2 in `2020.0.1` Release Win32)
- **v143 C++ toolset missing** — `GFD-Studio-sem-FBXSDK.zip` alternative bypasses the C++ project entirely
- **Tailwind via CDN in APK** — `tailwind.js` must be included in `www/`; without it, layout breaks offline
- **Duplicate twin portrait** — months 10 & 11 reused the same image; Caroline (coques + "X-M-R-N") vs Justine (braid + "O-Y-O-O") corrected
- **Calendar background changed month-to-month** — should be stable Tokyo background
- **Shop render bug** — `renderShop` rename picked up the new version instead of the original, showing wallpapers in the music tab; patch order corrected
- **`C2001_000_00.js`** — 0 animations exported (probable `.gap` absent or name mismatch)
- **4 missing animations** (`BPS####_000|1` to `|4`) — systematic across all models; pending diagnosis via updated `export_log.txt`

### Testing

- **100+ automated checks passing:**
  - 26 shop checks (purchase, balance, equip, backup, reset, corrupted data)
  - 50 agenda checks
  - 20 quick calendar behavior checks
  - Multi-persona navigation tests
  - Point/rank/save/reload/undo flows
- **3D rendering verified** in headless Chromium:
  - Arsène: solid (no hollow), rotates, reacts to touch
  - Kaguya (PS0458): 125 nodes, 17 meshes, 64 bones, **8 animations**
  - Izanagi (ps0452): 118 nodes, 13 meshes, 61 bones, **8 animations**
- **Not tested on real Android device** (author's environment lacks SDK)

### Known Limitations

- Native Android notification code **not compiled** in author's environment
- Wallpaper **not shown in widget** (StarRenderer/StatsWidget not in repo)
- Music folder must sit next to `index.html` (not embedded)
- Tailwind requires internet unless `tailwind.js` is included in `www/`
- Android 12+ exact alarm timing requires permission grant
- Repeating reminders pause after 45 days without opening the app
- Persona models with non-`PS####`/`PSZ####` prefixes (e.g. `C2001_...`) excluded from index
- Arsène eye-fire effect only works if texture name contains `aura` or `scrl`
- Persona 5 assets (images, sounds, models) belong to Atlus/SEGA — personal use only

---

## [0.8.0] — First Public Beta *(superseded by 0.9.0)*

### Added
- Initial public release of the web app
- P5-style calendar with live weather, holidays, current-day highlight, activity tracking
- Social Stats Tracker with rank-up animation
- Persona section with asset index
- Shop & Equipment with visual feedback
- Widgets (mini + grande offscreen render modes via `#widget=mini` / `#widget=grande`)
- Quick mode overlay via `#quick`
- Local backup (export/import JSON)
- Full P5 aesthetic (skewed badges, halftone, Anton/Barlow, red/black/yellow palette)
- Safe-area + mobile viewport support
- Pager navigation between Stats and Persona

---

## Version Scheme
