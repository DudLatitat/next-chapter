---
version: alpha
name: Next Chapter (As-Is Reality · Build 1.126)
description: >-
  Extracted as-is design system of Next Chapter (新篇章) across its Android
  Jetpack Compose app and embedded LAN Desktop Companion web app. Documents
  actual shipped tokens, hardcoded drift, spacing fragmentation, component
  patterns, and concrete UX/a11y/Unslop violations with exact file references.
colors:
  primary: "#FFCF7A"
  on-primary: "#2A1E05"
  secondary: "#FF8FB1"
  on-secondary: "#3A0F1E"
  tertiary: "#4FB3A9"
  accent-career: "#8E94F2"
  accent-faith: "#E8E3D3"
  accent-health: "#9BE3C0"
  error: "#FF6B6B"
  dark:
    ground-top: "#2A3E78"
    ground-mid: "#17214A"
    ground-deep: "#0E1532"
    ground-bottom: "#0B1129"
    surface: "#131B40"
    surface-variant: "#263160"
    card: "#18214A"
    card-high: "#1D2752"
    card-top: "#243063"
    card-bottom: "#1A2350"
    outline: "#2E3866"
    outline-strong: "#6E77A3"
    on-surface: "#EEF1FF"
    on-surface-muted: "#A9B1D6"
    tab-bar: "#090D20EB"
  drift:
    wechat-green: "#95EC69"
    wechat-ink: "#111111"
    wechat-hint: "#335522"
    lantern-orange: "#FF8A5B"
    remote-ink: "#1A1F3D"
    osm-canvas: "#DDE3EA"
    pc-toast: "#222D5E"
    pc-pill-indigo: "#C5C9FF"
    pc-jade-end: "#7ED6C9"
    pc-violet-end: "#B7BBFF"
    pc-term-text: "#CDD3F3"
typography:
  android-display-large:
    fontFamily: Fraunces
    fontSize: 57px
    fontWeight: 400
    lineHeight: 1.12
  android-headline-large:
    fontFamily: Fraunces
    fontSize: 34px
    fontWeight: 500
    lineHeight: 1.18
  android-title-large:
    fontFamily: Nunito
    fontSize: 22px
    fontWeight: 700
    lineHeight: 1.27
  android-body-large:
    fontFamily: Nunito
    fontSize: 16px
    fontWeight: 400
    lineHeight: 1.5
  android-body-small:
    fontFamily: Nunito
    fontSize: 12px
    fontWeight: 400
    lineHeight: 1.33
  android-mono:
    fontFamily: JetBrains Mono
    fontSize: 13px
    fontWeight: 500
    lineHeight: 1.33
    letterSpacing: 0.2px
  pc-body:
    fontFamily: Segoe UI Variable Text, Segoe UI, system-ui, sans-serif
    fontSize: 15px
    fontWeight: 400
    lineHeight: 1.55
  pc-hanzi:
    fontFamily: Microsoft YaHei UI, PingFang SC, Noto Sans SC, sans-serif
    fontSize: 28px
    fontWeight: 400
    lineHeight: 1.25
  pc-mono:
    fontFamily: JetBrains Mono, ui-monospace, Cascadia Mono, Consolas, monospace
    fontSize: 13px
    fontWeight: 500
    lineHeight: 1.45
spacing:
  token-xs: 4px
  token-s: 8px
  token-m: 12px
  token-l: 16px
  token-xl: 24px
  token-xxl: 32px
  gutter-cover: 16px
  gutter-inner: 24px
  actual-card-padding: 18px
  actual-sheet-padding: 22px
  actual-offgrid-10: 10px
  actual-offgrid-6: 6px
  actual-offgrid-14: 14px
rounded:
  bar: 4px
  chip-sm: 10px
  tile: 16px
  button: 16px
  list-group: 22px
  glass-card: 24px
  hero-card: 28px
  pill: 9999px
motion:
  subscreen-enter:
    duration: 280ms
    delay: 0ms
    timingFunction: cubic-bezier(0.05, 0.7, 0.1, 1)
  subscreen-exit:
    duration: 200ms
    delay: 0ms
    timingFunction: cubic-bezier(0.3, 0, 0.8, 0.15)
  tab-fade-through:
    duration: 210ms
    delay: 90ms
    timingFunction: cubic-bezier(0.05, 0.7, 0.1, 1)
  pc-card-flip:
    duration: 450ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0.8, 0.2, 1)
---

# Design System (As-Is Reality): Next Chapter · 新篇章

> **Audit Basis:** Source extraction at Build `1.126` across `app/src/main/java/com/dudlatitat/nextchapter/ui/**` (47 Kotlin Compose files), `app/src/main/assets/desktop/index.html` (2,383 lines) + `lab/*.js` (5 modules), `app/src/main/res/**`, and `docs/DESIGN.md`. No application source code was modified during this audit.

---

## 1. Overview (Visual Theme & Atmosphere)

Next Chapter is a deeply personal, offline-first Android companion (plus a phone-hosted LAN Desktop web app) for a multi-year life transition: learning conversational Mandarin for real family life, studying for CompTIA IT certifications (A+ Core 1/2, Network+, Security+), managing a nightly routine and health habits, tracking savings/flights/paperwork for an international move to Sichuan, and nurturing faith and a cross-timezone relationship.

Visually, the app commits to a **dark-only "Night-Sea Frosted Glass"** atmosphere inherited from the Two Skies stack: a deep midnight-indigo vertical gradient backdrop (`#2A3E78` → `#0B1129`) scattered with 36 slowly twinkling stars (`StarryBackdrop` at 10 fps), layered beneath translucent frosted glass cards (`Modifier.frost`) with a seeded 96×96px grain shader and a 1dp top-edge specular highlight. On `Today`, the header dynamically tints with `HerSky` — the real-time sky phase in `Asia/Shanghai` (dawn rose, pale day, dusk, deep night) — creating an emotional bridge across the 15–16 hour time gap.

In practice, however, **two competing design generations coexist in the shipped code**. Builds `1.111–1.116` introduced a strong kit (`Kit.kt`, `Motion.kt`, `TabHeader`, `StatusStrip`, `HeroCard`, `ListGroup`/`ListRow`, `PrimaryButton`, `EmptyState`), while older screens (`Flights.kt`, `MoneyAndPacking.kt`, `FareAlerts.kt`, `AlertDetail.kt`, `Remote.kt`, `SpotPicker.kt`) and newer rapid-feature additions (`QuietBreak`, `CharactersScreen`, `PathScreen`, `PlacementScreen`) still rely heavily on `GlassCard` (80 call sites), `AlertDialog` (38 call sites), `TextButton` (200 call sites), hand-rolled headers, and 1,245 literal `.dp` values (only 2 references to `Space.*`). Meanwhile, the Desktop Companion (`index.html`) diverges further: it drops bundled fonts entirely (falling back to Windows Segoe UI / YaHei), misses semantic tokens (`--pearl`, `--mint`), scatters 17+ hardcoded hex values, and uses custom `<div>` modals and `innerHTML` full-DOM re-renders.

---

## 2. Colors

### Defined Core Tokens (`ui/theme/Theme.kt:52-81, 128-148`)

The app is **dark-mode only** (no Light theme exists). Color carries pillar semantics:

| Role | Token | Hex | Actual Usage & Drift |
|---|---|---|---|
| **Primary / Chinese** | `Night.sun` | `#FFCF7A` | Primary filled CTA, active nav tab, Chinese pillar, streak, tone 2 |
| **Her / Trips / Us** | `Night.rose` | `#FF8FB1` | Partner time, call card, trip countdowns, Play/game accents, Again button |
| **Career / A+ / IT** | `Night.violet` | `#8E94F2` | A+ cards, career path, IT Lab, terminal accents, tone 4. **Drift:** Also used for `祷` Prayer on `TodayThree.kt:86` (should be `Night.pearl`) and Body sheet primary button (`BodySheet.kt:94, 145`, should be `Night.mint` or `Night.sun`). |
| **Done / Money** | `Night.jade` | `#4FB3A9` | Completion states, savings, runway, tone 3 |
| **Urgent / Error** | `Night.coral` | `#FF6B6B` | Deadlines ≤ 3–14d, destructive text, tone 1, error messages |
| **Faith** | `Night.pearl` | `#E8E3D3` | Faith row on `LifeScreen.kt:173`, `NowHero` Early card (`TodayParts.kt:68`). Missing in `index.html :root` (hardcoded `#e8e3d3` at `index.html:521`). |
| **Health** | `Night.mint` | `#9BE3C0` | Health pillar (`TodayParts.kt:134`). Missing in `index.html :root` (hardcoded `#9be3c0` at `index.html:521`). Unused inside `BodySheet.kt`! |
| **Text Primary** | `Night.ink` | `#EEF1FF` | Primary body/headings (contrast ~13.8:1 on `ground2`, ≥ 4.5:1 verified by `ContrastTest` over brightest `HerSky`) |
| **Text Muted** | `Night.muted` | `#A9B1D6` | Secondary labels, captions, unselected nav (~5.8:1 on `cardTop`, lower on `Night.muted@18%` pills) |
| **Surfaces** | `Night.groundTop`..`groundBottom`, `card`, `cardHigh`, `cardTop`, `cardBottom`, `outline`, `tabBar` | `#2A3E78`..`#0B1129`, `#18214A`..`#2E3866` | Frosted fills (`cardTop@66-78%` → `cardBottom@54-66%`) or solid fallback when Glass Effects is off. |

### Hardcoded / Off-Token Color Drift

- **Android Compose (9 hardcoded `Color(0x...)` outside `Theme.kt`):**
  - `ui/learn/TextingScreen.kt:77, 231, 252, 257`: `WeGreen = Color(0xFF95EC69)`, `Color(0xFF111111)`, `Color(0xFF335522)` (WeChat light-mode green chat bubble — intentional domain cue, but untokenized).
  - `ui/components/Payoff.kt:234`: `Color(0xFFFF8A5B)` (rising lantern glow).
  - `ui/settings/Remote.kt:364`: `Color(0xFF1A1F3D)` (duplicate dark ink instead of `Night.ground2`).
  - `ui/settings/SpotPicker.kt:155, 156, 225`: `Color(0xFF333333)`, `Color(0xCCFFFFFF)`, `Color(0xFFDDE3EA)` (light OpenStreetMap canvas & attribution badge embedded inside the dark screen).
- **Desktop Web App (`assets/desktop/index.html`):**
  - `:root` (`index.html:9-13`) defines 11 tokens (`--ground`, `--ground2`, `--card`, `--line`, `--ink`, `--muted`, `--sun`, `--rose`, `--jade`, `--violet`, `--coral`) — omits `--pearl`, `--mint`, `--card-high`, `--outline`.
  - **20+ scattered raw hex literals** throughout `<style>` and JS templates (`#2c4280`, `#1a1f3d`, `#c5c9ff`, `#141a3a`, `#7ed6c9`, `#b7bbff`, `#1d2a5c`, `#070b1d`, `#cdd3f3`, `#e8c88a`, `#ff9d9d`, `#8fe3d6`, `#ffc2c2`, `#10203c`, `#ffb0b0`, `#222d5e`, `#ffd6d6`, `#9be3c0`, `#e8e3d3`, `#ffc85a`, `#95ec69`, `#111`, `#335522`).

---

## 3. Typography

### Android Font Stack (`ui/theme/Theme.kt:83-126`, `app/src/main/res/font/`)

Three bundled OFL font families (100% offline, zero Google Fonts fetches):
1. **Fraunces** (`light`, `medium`, `semibold`, `italic`) — warm editorial serif mapped to Material `display*` and `headline*`.
2. **Nunito** (`regular`, `semibold`, `bold`, `extrabold`) — friendly rounded humanist sans mapped to `title*`, `body*`, `label*`.
3. **JetBrains Mono Medium** (`jbmono_medium.ttf`, 37 KB Latin+digits subset) — `MonoStyle` (`13.sp`, `letterSpacing = 0.2.sp`) for status strips and select readouts.
4. **CJK / Chinese (`HanziText.kt`, `data/Sizes.kt`)** — relies on system Chinese font fallback (`Noto Sans CJK SC` / Samsung Gothic) with explicit `1.3×` line-height scaling (`Sizes.hanzi` steps down font size for long phrases so wrapped characters never collide).

### Typography Reality & Gaps

- **Unconfigured Material Type Scale (`Theme.kt:106-126`):** `AppTypography` inherits all 15 Material 3 default sizes and line-heights (only overriding `headlineLarge = 34.sp`), instead of locking down the 4–5 clean roles specified in `docs/DESIGN.md` (`display 32/38`, `title 22/28`, `headline 17/22`, `body 15/21`, `label 13/18`, `caption 12/16`, `mono 12/16`).
- **Missing Tabular Numerals:** `fontFeatureSettings = "tnum"` is NOT applied to `AppTypography` body/title/display styles, causing non-mono clocks, counters, and money values to jitter horizontally during updates.
- **77+ Ad-Hoc `fontSize = XX.sp` Overrides:** Scattered across `ui/` (`22.sp` ×13, `11.sp` ×12, `20.sp` ×11, `24.sp` ×10, `34.sp` ×6, `56.sp` ×5, `26.sp` ×5, `30.sp` ×5, `18.sp` ×4, plus `10.sp` at `SpotPicker.kt:155`).
- **Desktop Font Divergence (`index.html:12, 18, 339`):** None of the three Android fonts are bundled in `assets/desktop/fonts/`. The PC page renders body copy in `"Segoe UI Variable Text"` / `system-ui`, Chinese in `"Microsoft YaHei UI"`, and monospace in `"JetBrains Mono", ui-monospace` (only works if installed locally on Windows). `Fraunces` does not appear anywhere on the desktop web app.

---

## 4. Layout & Spacing

### Spacing Scale Reality (Major Drift)

`Theme.kt:42-50` defines `object Space { xs=4, s=8, m=12, l=16, xl=24, xxl=32, card=12 }`.
**Actual adoption in `app/src/main/java/.../ui/`:**
- `Space.*` references: **2** total across the entire codebase.
- Hardcoded literal `.dp` values: **1,245** total.
- **Off-4dp grid violations: 466 occurrences (37.4% of all `.dp` literals!)**, led by:
  - `10.dp` (135×) — `Kit.kt:89, 97, 151`, `Components.kt:123`, `Collapsible.kt:79`, `TodayThree.kt:75`, `MoveScreen.kt:117, 143`, `SettingsScreen.kt:271, 311, 312, 445`, `Routine.kt:245`
  - `6.dp` (125×) — `TodayScreen.kt:187`, `TodayThree.kt:83, 95, 129, 185`, `NextChapterApp.kt:186`, `BodySheet.kt:105, 142, 172, 218`
  - `18.dp` (65×) — `GlassCard` padding (`Components.kt:56`), `HeroCard` vertical padding (`Kit.kt:58`), `Flights.kt:94`, `MoneyAndPacking.kt:70, 165`, `Remote.kt:104`, `AlertDetail.kt:83`
  - `14.dp` (62×) — `Kit.kt:92, 288`, `TodayThree.kt:87, 99, 143`, `SpotPicker.kt:117`, `Practice.kt:139`
  - `5.dp` (20×), `3.dp` (18×), `22.dp` (8× — `TodayScreen.kt:237, 263`, `BodySheet.kt:59`), `26.dp` (4×), `30.dp` (4×), `34.dp` (2× — `TodayParts.kt:147`), `50.dp` (2× — `SpotPicker.kt:179`), `70.dp` (3× — `Kit.kt:99`).

### Responsive Architecture (Galaxy Z Fold Cover `373dp` vs. Inner `884dp` vs. Desktop)

- **Breakpoint:** Single boolean `isWide()` (`screenWidthDp >= 600` at `Components.kt:135`).
- **Navigation chrome:** Bottom `NavigationBar` when narrow; left `NavigationRail` when wide (`NextChapterApp.kt:162-190`); hidden via `FocusMode()` during active review/practice exams.
- **Wide layout:** `TwoPanes` on Today (`1.1:1`), Chinese (`1:1`), Life (`1:1`); 2-column checklist on Move; `ReadableWidth(680.dp)` wraps `SubNav` sub-screens, Search, and Settings.
- **Gaps:**
  - `MoveScreen.kt:102` and `LearnScreen.kt:251` re-inline `LocalConfiguration.current.screenWidthDp >= 600` instead of calling `isWide()`.
  - `MoveHome` (`MoveScreen.kt:103`) does not apply `readable()` on the hero/tools/savings cards when unfolded, stretching the 3-door row and savings card across the full `884dp` width.
  - `TodayScreen.kt:224` caps at `1100.dp` wide / `720.dp` narrow, while `TodayScreen.kt:121-148` stacks up to **6 blocks above/inside the left pane** on cover (`Header` + `TripModeCard` + `ExamDayCard` + `Quiet break` + `After-call` + `NowHero` + `TodayThree`), pushing core actions well below the fold on 373dp screens.
  - Desktop `index.html` uses breakpoints at `1000px`, `900px`, `820px`, `600px` with inconsistent container max-widths (`1400px` Sky, `1320px` Dojo, `1280px` Phrases, `1180px` Home/A+/Talk/IT Lab, `900px` Game mode, `860px` Review, `760px` Sprint/Lookup).

---

## 5. Elevation, Depth & Shapes

### Frosted Glass & Surface Hierarchy
- **`Modifier.frost(shape, strong)` (`Kit.kt:186-202`):** Zero-`RenderEffect` faux-glass (translucent vertical gradient + 96px tiled grain `ShaderBrush` + 1dp vertical gradient border + 1dp top-edge horizontal highlight). Solid fallback when `LocalGlass.current == false`.
- **Corner Radius Fragmentation (8 different card/container radii):**
  - `HeroCard`: `28.dp` (`Kit.kt:53`)
  - `GlassCard`: `24.dp` (`Components.kt:48`)
  - `ListGroup`: `22.dp` (`Kit.kt:66`)
  - `SituationTiles`: `20.dp` (`Practice.kt:132`)
  - `SuggestedNext` / `SpotPicker` map: `18.dp` (`Practice.kt:113`, `SpotPicker.kt:139`)
  - `DeckTile` / `PrimaryButton` / `SecondaryButton`: `16.dp` (`LearnScreen.kt:310`, `Kit.kt:267, 276`)
  - `SearchScreen` tiles / `PayoffPanel` next card: `14.dp` (`Search.kt:143`, `Payoff.kt:119`)
  - `WeekdayPicker`: `10.dp` (`FareAlerts.kt:281`)
- **Desktop `.glass` (`index.html:54`):** Uses real `backdrop-filter: blur(6px)`, `22px` radius, and `box-shadow: 0 20px 50px -30px #000a`, while `.pc` cards use `18px` radius and no blur.

---

## 6. Component & Interaction Inventory

| Category | Current Implementation | Audit Issues & File References |
|---|---|---|
| **Tab Headers** | `TabHeader` + `StatusStrip` on Chinese, Life, Move; custom `Header` on Today | Today doesn't share `TabHeader` and hardcodes a personal first name (`TodayScreen.kt:308`). `StatusStrip` tappable `Fact` height is `36.dp` (`Kit.kt:225`, < 44dp). `TodayScreen` stacks **two `HeroCard`s** (`NowHero` + `TodayThree`, `TodayThree.kt:57`). |
| **Sub-Screen Headers** | `SubHeader` (`Motion.kt:135`) on newer screens; custom `Row`s on legacy screens | 6 screens hand-roll custom headers with mismatched typography (`headlineSmall` Fraunces vs `SubHeader`'s `titleLarge` Nunito) and padding (`Flights.kt:98`, `AlertDetail.kt:87`, `MoneyAndPacking.kt:71, 166`, `Remote.kt:105`, `SpotPicker.kt:118`). `ScreenTitle` still exists (`Components.kt:148`). |
| **Buttons & CTAs** | `PrimaryButton`, `SecondaryButton`, `GoChip`, raw `Button`, `OutlinedButton`, 200 `TextButton`s | `GoChip` is `40.dp` min height (`Kit.kt:150`). `BodySheet.kt` uses 3 filled `Button`s on one sheet (`BodySheet.kt:91, 123, 143`). `LearnScreen.kt:220` and `Routine.kt:270` and `SpotPicker.kt:177` use raw `Button` instead of `PrimaryButton`. |
| **Dialogs & Sheets** | **38 `AlertDialog`**, **12 `ModalBottomSheet`**, **64 `Dialog`**, **2 `DatePickerDialog`**, custom `.veil` `<div>` on PC | **5 confirmed nested modal chains** (see Unslop Rule 3 below). Desktop `.veil` lacks focus trapping and uses `window.confirm()` inside modal (`index.html:719`). |
| **Pickers & Forms** | Material 3 `DatePickerDialog` (`MoveScreen.kt:240`), `TimePicker` inside `AlertDialog` (`SettingsScreen.kt:335, 355`, `Routine.kt:286`), raw numeric `OutlinedTextField`s for budget/savings/fares | No native `TimePicker` sheet/dialog standardization (wrapped in `AlertDialog` with unstyled M3 container). `FareAlerts.kt:280` `WeekdayPicker` chips are `40.dp` high. |
| **Toasts & Feedback** | **6 `Toast.makeText`**, **0 `SnackbarHost`**, custom inline Undo pill on Review, `.toast` `<div>` on PC | Android mixes system `Toast.makeText` (`SettingsScreen.kt:77,80,95,101,368`, `QuickAddActivity.kt:26`) with silent failures (`SettingsScreen.kt:88` voice log export catches and ignores exceptions!). Zero unified Snackbar with Undo for destructive actions. |
| **Loading States** | Plain `"Searching…"` text on Android (`Search.kt:156`); `.pc.skel` shimmer ONLY on PC Phrases (`index.html:650`) | No reusable skeleton component on Android; PC Home, Review, A+, Talk, and IT Lab flash empty or jump on load. |
| **Icons vs. Emoji Chrome** | Material Rounded icons (nav/header/back) + `IconBadge` CJK badges + inline emoji chrome | `Glyphs.kt` registry **does not exist** despite `CLAUDE.md` & `docs/DESIGN.md` referencing it; glyph collisions (`考`, `试`, `日`, `时`, `祷`). Emoji used as interactive chrome buttons (`🔊` at `TodayScreen.kt:188,207`, `TodayParts.kt:64,123`, `index.html:669,774,1009,1158`; `🙏` at `TodayThree.kt:89`; `📍` at `SpotPicker.kt:142`; `🔍`/`✎`/`🎤`/`💻` in PC buttons). |
| **Destructive Affordances** | Mix of visible `✕`, dialog buttons, and **long-press-only** triggers | 5 long-press-only deletes violate discoverability & a11y (`LearnScreen.kt:367,388`, `LifeScreen.kt:589,764,769`, `Flights.kt:180`, `MoneyAndPacking.kt:176,184`). |
| **Motion & Haptics** | `Motion.kt` (`Emph`/`EmphAcc`, `SubNav`, `pressClick`) + `LocalReduceMotion` + 16 scattered `performHapticFeedback` calls | No centralized `triggerHaptic()` semantic helper (`Motion.kt:114` uses `TextHandleMove`, `Payoff.kt:96` & `Remote.kt:100` use `LongPress`; `PrimaryButton` and `SecondaryButton` lack press scale/haptic). `StarryBackdrop` (`Theme.kt:165`) ignores `LocalReduceMotion` and keeps ticking at 10 fps! `Remote.kt:123` breathing dot ignores `LocalReduceMotion`. |

---

## 7. Audit Against the 10 "Unslop Your UI" Rules

| # | Rule | As-Is Status | Exact Code Violations |
|---|---|---|---|
| **1** | **No colored left borders / rainbow boxed cards** | **Partial fail** | Desktop `index.html:79` (`.deck.on { box-shadow: inset 3px 0 0 var(--sun) }`), `index.html:236` (`.ticket .said2 { border-left: 3px solid var(--violet) }`). Android `TodayThree.kt:118` + `Practice.kt:52-70` + `TodayParts.kt:132-135` use 6+ simultaneous pastel accents on one screen (generally disciplined by pillar, except `BodySheet.kt` mixing violet + sun + jade + coral + muted on one sheet). |
| **2** | **Delete extra AI helper text** | **Fail** | Verbose instructional prose on cards & dialogs: `SettingsScreen.kt:138` ("Saved only on this phone (and in your backups), never in the app's code."), `SettingsScreen.kt:260` (30-word Voice Log explainer), `SettingsScreen.kt:302`, `FareAlerts.kt:190` ("Tap for fares, flight details and links →"), `MoneyAndPacking.kt:184`, `LearnScreen.kt:388`, `BodySheet.kt:159, 231`, `SpotPicker.kt:163`, `index.html:979` (Windows keyboard tutorial inline in Talk list), `index.html:776`, `index.html:1208`. |
| **3** | **Never nest modals** | **Fail (5 instances)** | 1) `Routine.kt:238` (`ModalBottomSheet`) → `Routine.kt:284` (`AlertDialog` TimePicker). 2) `LifeScreen.kt:499` (`CertSheet` `ModalBottomSheet`) → `LifeScreen.kt:545` (`PickDate` `DatePickerDialog`). 3) `LifeScreen.kt:499` (`CertSheet`) → `LifeScreen.kt:546` (`PassedDialog` `AlertDialog`). 4) `LifeScreen.kt:647` (`JobDialog` `AlertDialog`) → `PickDate`. 5) `FareAlerts.kt:214` (`FareAlertDialog`) → `FareAlerts.kt:258` (`PickDate`). 6) Desktop `index.html:687` (`.veil` Edit dialog) → `index.html:719` (`window.confirm()`). |
| **4** | **Plain, literal copy across all languages** | **Mostly good, some drift** | Generally warm and concrete, but inconsistent terminology: `"Bad-day minimum"` (`Routine.kt:256`) contradicts `docs/DESIGN.md §2` ("Short on energy?"); `"tap to set"` (`MoneyAndPacking.kt:114`) contradicts `docs/DESIGN.md §2` ("Add rent first"); `"Tap ✏️ to set a goal"` (`MoveScreen.kt:139`); `"You're home"` vs `"I'm home 🏠"`; mixed `›` and `→` navigation arrows (`SettingsScreen.kt:252,301`, `TodayScreen.kt:273`). |
| **5** | **Critique it, then delete more** | **Partial fail** | Time-based greeting `"晚上好 · Good evening, <name>"` (`TodayScreen.kt:308` — fake greeting + hardcoded real name). Conditional cards on `Today` (`TripModeCard`, `ExamDayCard`, `Quiet break`, `After-call`, `NowHero`, `TodayThree`) stack vertically and duplicate entry points. `Move` still has a separate `Price tracker` card alongside `Fare alerts` (`Flights.kt:150-187`). `DayTimeline` (`TodayParts.kt:165`) is dead/unused UI code still compiled in `TodayParts.kt`, and `SituationTiles`/`SituationSheet` (`Practice.kt:126-160`) + `PhraseRow` (`TodayScreen.kt:348`) + `DateCard` (`MoveScreen.kt:222`) + `ScreenTitle` (`Components.kt:148`) are orphaned dead composables. |
| **6** | **Badges for exceptions only** | **Partial fail** | Routine status pills used everywhere: `index.html:513` (3 header pills for streak/known/due), `index.html:1390` (exam tags on every IT Lab card), `FareAlerts.kt:186-189` (`Pill("Not checked yet", Night.muted)`), `Flights.kt:125` (`Pill("Not booked", Night.sun)`), `LifeScreen.kt:626`. |
| **7** | **Zero layout shift (CLS)** | **Fail (Desktop), Partial (Android)** | Desktop `index.html:310` (`body.offline #app { padding-top: 40px }`) shifts entire layout when offline banner toggles. `index.html:1272` rewrites `#main.innerHTML` every 1 second in Game mode; `talkDraw()`/`textDraw()` replace full `#main` on every keystroke/hint, destroying focus and causing scroll jumps. Android conditional cards on `TodayScreen.kt:118-148` pop in/out without animation or reserved slots. |
| **8** | **Full-row clickable targets** | **Mostly good, gaps** | `ListRow` is full-row `56.dp` with `›` (`Kit.kt:87`). Gaps: `SettingsScreen.kt:193-196` (only the right-side `TextButton` time is clickable, not the row), `SettingsScreen.kt:225-244` (steppers), `MoveScreen.kt:141` (only small edit icon opens money plan), `Desktop .quest` (`index.html:530`) is a `<div>` instead of `<button>`. |
| **9** | **Consistent drawn SVG/line icons for UI chrome** | **Fail** | Mixes Material Rounded vector icons (`Icons.Rounded.*`), `IconBadge` CJK characters, Unicode arrows (`›`, `→`, `▴`, `▾`, `×`, `↶`), and raw emoji chrome (`🔊`, `🙏`, `📍`, `🔍`, `✎`, `🎤`, `💻`, `🎮`, `🔫`, `🪂`, `⌨️`, `🔥`, `✏️`). Even `TodayScreen.kt` uses `Icons.Rounded.PlayArrow` at line 358 and `"🔊"` at lines 188 & 207! |
| **10** | **One consistent loading skeleton matching real geometry** | **Fail** | Android has **zero** skeleton components (`SearchScreen.kt:156` shows plain `"Searching…"`). Desktop only has `.pc.skel` on Phrases (`index.html:650`), none on Home, Review, A+, Talk, or IT Lab. |

---

## 8. Accessibility, Responsive & Technical Hygiene Snapshot

- **Tap targets < 44px/48dp:** `GoChip` (`40.dp`, `Kit.kt:150`), `StatusStrip` facts (`36.dp`, `Kit.kt:225`), `Collapsible` header (`40.dp`, `Collapsible.kt:62`), `WeekdayPicker` (`40.dp`, `FareAlerts.kt:280`), `SpotPicker` `MapButton` (`40.dp`, `SpotPicker.kt:189`), Desktop `.icon` & `.help` (`32×32px`, `index.html:94, 312`).
- **Missing Semantics:** `SpotPicker` map buttons, `SettingsScreen` `−`/`+` steppers, `BodyGraph` Canvas, emoji speaker buttons (`🔊`), and keyboard-unreachable `<div onclick>` elements on Desktop (`index.html:530, 1009, 1094`).
- **Reduced Motion Leaks:** `StarryBackdrop` (`Theme.kt:165`) and `Remote.kt:123` animate indefinitely even when `LocalReduceMotion` is true.
- **Monolithic Files:** `assets/desktop/index.html` (2,383 lines), `ui/life/LifeScreen.kt` (964 lines), `ui/learn/LearnScreen.kt` (759 lines), `ui/settings/Remote.kt` (485 lines), `ui/settings/SettingsScreen.kt` (452 lines), `ui/move/MoveScreen.kt` (438 lines), plus dead composables (`DayTimeline`, `SituationTiles`, `SituationSheet`, `PhraseRow`, `DateCard`, `ScreenTitle`).
