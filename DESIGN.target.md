---
version: alpha
name: Next Chapter (Target System · Night-Sea Frost v2)
description: >-
  Unified, offline-first design system for Next Chapter (新篇章) across Android
  Jetpack Compose (Galaxy Z Fold cover & inner screens) and the LAN Desktop
  Companion web app. Preserves the warm Night-Sea Frosted Glass + scoped
  terminal accent soul while enforcing single-source semantic tokens, strict
  4/8px spacing, zero nested modals, drawn chrome icons, accessible touch
  targets, subtle motion/haptics, and Modern Web Guidance standards.
colors:
  primary: "#FFCF7A"
  on-primary: "#1C1404"
  secondary: "#FF8FB1"
  on-secondary: "#2E0B17"
  tertiary: "#4FB3A9"
  on-tertiary: "#07201E"
  accent-career: "#8E94F2"
  on-accent-career: "#0E1130"
  accent-faith: "#E8E3D3"
  on-accent-faith: "#1E1B12"
  accent-health: "#9BE3C0"
  on-accent-health: "#0A2419"
  error: "#FF6B6B"
  on-error: "#2B0808"
  wechat-bubble: "#95EC69"
  on-wechat-bubble: "#111111"
  on-wechat-muted: "#2D4F1E"
  dark:
    ground-top: "#2A3E78"
    ground-mid: "#17214A"
    ground-deep: "#0E1532"
    ground-bottom: "#0B1129"
    surface: "#131B40"
    surface-container-low: "#151D44"
    surface-container: "#18214A"
    surface-container-high: "#1D2752"
    surface-container-highest: "#243063"
    surface-sheet: "#141D42"
    surface-tabbar: "#090D20EB"
    outline: "#2E3866"
    outline-strong: "#6E77A3"
    on-surface: "#EEF1FF"
    on-surface-muted: "#A9B1D6"
    on-surface-subtle: "#8B95BE"
  light:
    surface: "#F6F7FB"
    surface-container: "#FFFFFF"
    surface-container-high: "#ECEFF7"
    outline: "#D0D6E8"
    on-surface: "#141A33"
    on-surface-muted: "#4F5878"
    primary: "#9A6700"
    on-primary: "#FFFFFF"
typography:
  display:
    fontFamily: Fraunces
    fontSize: 32px
    fontWeight: 600
    lineHeight: 1.18
    letterSpacing: -0.02em
    fontFeature: "'tnum' 1"
  title:
    fontFamily: Fraunces
    fontSize: 22px
    fontWeight: 600
    lineHeight: 1.27
    letterSpacing: -0.01em
    fontFeature: "'tnum' 1"
  headline:
    fontFamily: Nunito
    fontSize: 17px
    fontWeight: 700
    lineHeight: 1.3
    fontFeature: "'tnum' 1"
  body:
    fontFamily: Nunito
    fontSize: 15px
    fontWeight: 400
    lineHeight: 1.45
    fontFeature: "'tnum' 1"
  label:
    fontFamily: Nunito
    fontSize: 13px
    fontWeight: 600
    lineHeight: 1.35
    fontFeature: "'tnum' 1"
  mono:
    fontFamily: JetBrains Mono
    fontSize: 12px
    fontWeight: 500
    lineHeight: 1.35
    letterSpacing: 0.02em
    fontFeature: "'tnum' 1"
  hanzi:
    fontFamily: Noto Sans CJK SC, PingFang SC, Microsoft YaHei UI, sans-serif
    fontSize: 28px
    fontWeight: 400
    lineHeight: 1.3
spacing:
  xs: 4px
  sm: 8px
  md: 12px
  lg: 16px
  xl: 20px
  xxl: 24px
  xxxl: 32px
  card-padding: 16px
  hero-padding: 20px
  card-gap: 12px
  group-gap: 24px
  sm-viewport:
    gutter: 16px
    max-width: 720px
    columns: 1
  md-viewport:
    gutter: 24px
    max-width: 680px
    columns: 2
  xl-viewport:
    gutter: 28px
    max-width: 1180px
    columns: 12
rounded:
  xs: 4px
  sm: 12px
  md: 16px
  lg: 20px
  xl: 24px
  full: 9999px
motion:
  press:
    duration: 150ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0.8, 0.2, 1)
  state-change:
    duration: 180ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0.8, 0.2, 1)
  surface-enter:
    duration: 220ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0.8, 0.2, 1)
  surface-exit:
    duration: 160ms
    delay: 0ms
    timingFunction: cubic-bezier(0.3, 0, 0.8, 0.15)
  ring-fill:
    duration: 600ms
    delay: 0ms
    timingFunction: cubic-bezier(0.05, 0.7, 0.1, 1)
components:
  hero-card:
    backgroundColor: "{colors.dark.surface-container-highest}"
    rounded: "{rounded.xl}"
    padding: "{spacing.xl}"
  frost-card:
    backgroundColor: "{colors.dark.surface-container}"
    rounded: "{rounded.lg}"
    padding: "{spacing.lg}"
  button-primary:
    backgroundColor: "{colors.primary}"
    textColor: "{colors.on-primary}"
    typography: "{typography.headline}"
    rounded: "{rounded.md}"
    height: 52px
    padding: "{spacing.lg}"
  button-secondary:
    backgroundColor: "transparent"
    textColor: "{colors.dark.on-surface}"
    typography: "{typography.label}"
    rounded: "{rounded.md}"
    height: 48px
    padding: "{spacing.lg}"
  list-row:
    height: 56px
    padding: "{spacing.lg}"
  chip-action:
    rounded: "{rounded.full}"
    height: 44px
    padding: "{spacing.md}"
  input-field:
    backgroundColor: "{colors.dark.surface-container-low}"
    textColor: "{colors.dark.on-surface}"
    rounded: "{rounded.sm}"
    padding: "{spacing.md}"
  skeleton-shimmer:
    backgroundColor: "{colors.dark.surface-container-high}"
    rounded: "{rounded.sm}"
---

# Target Design System: Next Chapter · 新篇章 (Night-Sea Frost v2)

## 1. Overview (Brand, Soul & Non-Negotiables)

**What must be preserved:** Next Chapter's soul is warm, unhurried, deeply human, and quietly motivating. Its **Night-Sea Frosted Glass** canvas (`#2A3E78` → `#0B1129` starry sky + fine-grain translucent frost cards), real-time **`HerSky`** Chengdu sky tinting on Today, **six forward-looking 3-year pillars** (`话`, `业`, `钱`, `身`, `祷`, `心`), **zero-guilt product rules** (daily slice never backlog, offers not debts, sacred 7–8 pm call hour, one 🔥 streak, zero-free empty states), and **100% offline / Mainland China / zero-VPN** architecture are its unmistakable identity.

**What changes:** Night-Sea Frost v2 eliminates the split personality between legacy and redesigned screens, unifies the Android Compose app and the LAN Desktop Companion under **one single token and font source of truth**, removes all nested modals, replaces emoji chrome with crisp drawn icons, enforces a strict `4 / 8 / 12 / 16 / 20 / 24 / 32px` spatial rhythm, and hardens both accessibility (≥ 44×44px / 48×48dp tap targets, WCAG AA contrast, zero CLS, full keyboard & TalkBack semantics) and LAN/intent security.

---

## 2. Colors

### Semantic Palette & Strict Pillar Binding

Night-Sea Dark is the default experience. A high-contrast Light token group is reserved in YAML for optional future daylight parity (e.g., outdoor transit / Trip Mode readability) without leaking raw hex values anywhere in UI code.

- **Restrained Primary Accent (`primary: #FFCF7A` — Warm Lantern Sun):** Used for the **single primary filled CTA per screen**, active navigation indicator, Chinese pillar (`话`), and daily streak (`🔥`).
- **Pillar Colors (strict 1:1 mapping, max 2 accents per card):**
  - **Chinese / Primary CTA:** `primary` (`#FFCF7A`)
  - **Us / Partner / Trips / Play:** `secondary` (`#FF8FB1`)
  - **Career / CompTIA / IT Lab:** `accent-career` (`#8E94F2`)
  - **Done / Savings / Runway:** `tertiary` (`#4FB3A9`)
  - **Faith / Prayer:** `accent-faith` (`#E8E3D3`) — fixes the `TodayThree.kt:86` violet drift so `祷` is always `pearl`
  - **Health / Body / Routine Nights:** `accent-health` (`#9BE3C0`) — applied consistently in `BodySheet` and `BodyGlance`
  - **Exception / Urgent Only:** `error` (`#FF6B6B`) — strictly for hard deadlines ≤ 3 days, destructive actions, and validation errors; never for "missed" days or routine labels
- **Domain Tokens (No Magic Hex Literals):**
  - WeChat practice bubbles (`TextingScreen.kt` + PC Texting) reference `WeChat.bubble` (`#95EC69`), `WeChat.onBubble` (`#111111`), and `WeChat.onBubbleMuted` (`#2D4F1E`).
  - `DayClaim` lantern glow moves into `Night.lantern` (`#FF8A5B`).
- **Contrast Guard (WCAG AA ≥ 4.5:1):**
  - `on-surface` (`#EEF1FF`) and `on-surface-muted` (`#A9B1D6`) must hold ≥ 4.5:1 over all frosted surfaces even at peak `HerSky` dawn luminance (enforced by `ContrastTest`).
  - Neutral/inactive pills use `surface-container-highest` fill with `on-surface-muted` text instead of `muted@18%` low-contrast fills.
- **Cross-Platform Parity:** Desktop `assets/desktop/index.html` `:root` defines the exact 1:1 token map (including `--pearl`, `--mint`, `--card-high`, `--wechat-bubble`) and deletes all 20+ ad-hoc hex overrides.

---

## 3. Typography

### 5 Clear UI Roles + CJK Reading Scale (Shared Across Android & Desktop)

Both Android (`app/src/main/res/font/`) and Desktop (`assets/desktop/fonts/`, served locally from the phone with zero external CDN loads) use the exact same three bundled OFL font families:
1. **Fraunces (SemiBold 600)** — editorial warmth for `display` (tab titles, primary clock, hero countdown) and `title` (sub-screen headers, hero headlines).
2. **Nunito (Regular 400 / SemiBold 600 / Bold 700)** — approachable humanist sans for `headline` (card titles), `body` (all prose and list items), and `label` (secondary details, chips, metadata).
3. **JetBrains Mono (Medium 500, Latin+digits subset)** — scoped terminal accent strictly for `mono` (status strip, countdowns, timers, money readouts, and IT Lab terminal/diagnostics). Never used for sentences or Chinese.
4. **`HanziText` (System CJK SC)** — all Chinese ≥ `20sp` uses `1.3×` line-height and `Sizes.hanzi` length stepping so wrapped characters never collide.

**Strict Rules:**
- **Tabular numerals (`tnum`) enabled globally** on `AppTypography` and Desktop `body` (`font-variant-numeric: tabular-nums`) so clocks, streaks, timers, and money figures never jitter horizontally.
- **Zero `< 12sp` text** anywhere in the UI (except legally required map tile attribution at `11sp`).
- **Sentence case** for all buttons, tabs, labels, and headers; uppercase reserved strictly for `SectionLabel` group dividers (`12sp`, `letter-spacing: 0.08em`).
- **Delete all ad-hoc `fontSize = XX.sp` overrides** outside `HanziText` and `Theme.kt`.

---

## 4. Layout & Spacing

### Strict 4px/8px Grid (`Space` Tokens Only)

Every margin, padding, and gap must come from the 7-step scale: **`4 / 8 / 12 / 16 / 20 / 24 / 32px`** (`Space.xs`, `Space.s`, `Space.m`, `Space.l`, `Space.xl`, `Space.xxl`, `Space.xxxl`).
- **Banned values:** `3`, `5`, `6`, `10`, `14`, `18`, `22`, `26`, `30`, `34` dp/px (except `1dp`/`2dp` hairline dividers and stroke widths).
- **Card geometry:** `FrostCard` / `ListGroup` internal padding = `16dp`; `HeroCard` internal padding = `20dp`; gap between cards = `12dp`; gap between sections = `24dp`; modal/sheet horizontal padding = `20dp`, bottom padding = `32dp` (plus IME/navigation bar insets).

### Above-the-Fold Priority & Responsive Form Factors

- **Cover Screen (`~373dp`, 1 column, `16dp` gutter):**
  - Header (`TabHeader`, ≤ 3 controls: Title + Search + Settings) → 1-line `StatusStrip` (≤ 3 tappable facts, ≥ 44dp touch height) → **Exactly 1 `HeroCard`** → Primary `ListGroup` → Folded extras (`Collapsible`).
  - **Today consolidation:** `Quiet break` and `Heard a word on the call?` fold into `NowHero` priority logic (never stacked as extra cards above `NowHero`), and `TodayThree` renders as a `FrostCard` (not a second `HeroCard`), guaranteeing `Header + NowHero + TodayThree` fit cleanly above the fold.
- **Inner Screen (`~884dp`, `24dp` gutter, `isWide()`):**
  - Left `NavigationRail` (hidden during `FocusMode()`).
  - `TwoPanes` only when both panes balance within ~50% height (Today, Chinese, Life).
  - `MoveHome` caps hero/doors/savings at `readable(720.dp)` or balances in `TwoPanes` so nothing stretches 884dp edge-to-edge.
  - All `SubNav` sub-screens use `ReadableWidth(680.dp)` and center short stages vertically with the primary action anchored in the bottom thumb zone.
- **Desktop Companion (`1280px+`):**
  - Consistent `max-width: 1180px` container across all views (`860px` for focused review/sprint stages).
  - Sticky top header with wordmark, single-line pill nav, compact mono status readout (replacing 3 floating status pills), and 44×44px `?` shortcut trigger.

---

## 5. Elevation, Depth & Shapes

### Tonal Glass Layering (Zero Heavy Drop Shadows on Android)
- **Level 0 (Backdrop):** `StarryBackdrop` (10 fps twinkle when motion allowed; static starfield when `LocalReduceMotion` is true). On `Today`, `HerSky` vertical gradient tint fades cleanly into `ground-mid`.
- **Level 1 (`FrostCard` / `ListGroup`):** Translucent vertical gradient (`cardTop@66%` → `cardBottom@54%`), cached 96px grain shader, 1dp vertical gradient border, 1dp top-edge highlight. Solid `surface-container` when Glass Effects is off.
- **Level 2 (`HeroCard`):** Slightly brighter frost (`78%` → `66%`) with subtle single-accent radial wash (`12%` alpha) and `18%` accent border. Maximum **one per tab**.
- **Level 3 (Sheets & Top-Layer Dialogs):** Solid `surface-sheet` (`#141D42`) with `1dp` top outline so legibility is guaranteed without translucent bleed over dense content underneath.

### Unified Corner Radius Scale (5 Steps Only)
- `xs (4dp)`: Progress bars, thin indicators
- `sm (12dp)`: Inputs, nested sub-tiles, search suggestion cells
- `md (16dp)`: Primary/Secondary buttons, deck tiles, tool chips
- `lg (20dp)`: Standard `FrostCard` and `ListGroup` (replaces mixed `22dp`/`24dp`)
- `xl (24dp)`: `HeroCard` and `ModalBottomSheet` top corners (replaces `28dp`)
- `full (9999dp)`: Pills, `IconBadge`, `GoChip`, `SegmentedChips`

---

## 6. Motion & Micro-interactions

- **Crisp Ease-Out Curve:** Interactive state changes use **`150–220ms`** with `cubic-bezier(0.2, 0.8, 0.2, 1)` (entering/settling) and `160ms` `cubic-bezier(0.3, 0, 0.8, 0.15)` (exiting). Never `transition: all` or slow sluggish fades.
- **Tactile Press Feedback:** Every interactive card, row, chip, and button (`PrimaryButton`, `SecondaryButton`, `ListRow`, `FrostCard(onClick)`, Desktop `.btn`/`.pc`) applies a subtle **`scale(0.97)`** press state (`150ms` ease-out).
- **Compositor-Only Motion:** Animate only `transform` (`scale`, `translate`) and `opacity` (plus `clip-path` where needed). On Desktop, use `transition-behavior: allow-discrete` + `@starting-style` for `<dialog>` and `[popover]` top-layer entry/exit.
- **Strict Reduced Motion Compliance:**
  - Android: `LocalReduceMotion` (Settings "Calm motion" OR system animator scale `0`) pauses `StarryBackdrop` twinkling, `Remote.kt` breathing dot, `QuestRow` glow, `CountUp`, and `DayClaim` sparks/lanterns.
  - Desktop: Opt into decorative loops (`twinkle`, `shimmer`, `skyTimer`) inside `@media (prefers-reduced-motion: no-preference)` rather than globally overriding with `animation: none !important` (keeps safe color/focus transitions intact while halting spatial/looping motion, per Modern Web Guidance).
- **Centralized Haptics (`triggerHaptic(kind)`):**
  - Single Android helper in `ui/components/Haptics.kt` (`HapticKind.Tap`, `Select`, `Success`, `Warning`, `Celebrate`) mapping cleanly to Android `HapticFeedbackConstants` (`CLOCK_TICK`, `CONFIRM`, `REJECT`, `LONG_PRESS`) and gated by a Settings/calm preference, with a safe `navigator.vibrate?.()` no-op fallback on Web.

---

## 7. Voice & Content Strategy (Enforcing Unslop Rules 2, 4, 5, 6)

- **Tone of Voice:** Warm, literal, second-person, concrete minutes (`"about 5 min"`). Never scolding, never corporate, never verbose.
- **Delete AI Helper Text (Rule 2):** Remove multi-sentence explanations from cards and dialogs (`SettingsScreen`, `FareAlerts`, `BodySheet`, `SpotPicker`, `index.html`). Move optional setup guides behind a single quiet `"How this works"` action opening a sheet.
- **Zero Fake Greetings or Personal Leaks (Rule 5 & Privacy):** Replace `"晚上好 · Good evening, <name>"` (`TodayScreen.kt:308`) with clean date/time hierarchy (`"Today · 今天"` or optional user-entered display name from `AppState`, never hardcoded in code). Remove hardcoded personal names from `Models.kt:43-44` and `Stories.kt:11`.
- **Plain, Consistent Copy (Rule 4):**
  - Replace `"Bad-day minimum"` (`Routine.kt:256`) → `"Low-energy minimum"`.
  - Replace `"tap to set"` (`MoneyAndPacking.kt:114`) → `"Add amount"`.
  - Standardize navigation cues: `›` means "opens a screen or sheet", never `→` on list rows.
  - Never use `"0/N"` before started; lead with the first concrete action (`"18 steps · start with Passport"`).
- **Badges for Exceptions Only (Rule 6):**
  - Remove decorative status pills from Desktop header (`#stats` becomes a clean mono `StatusStrip`), IT Lab cards (render exam codes as subtle muted metadata text), and neutral `"Not checked yet"` / `"Not booked"` states.
  - Reserve colored pills strictly for actionable exceptions (`≤ 3d deadline`, `Best match found`, `Trip prep open`, `★ Said for real`).

---

## 8. Components & Interaction Standards

### Navigation & Headers
- **Tab Pages (`TabHeader`):** Shared across all 4 tabs (`Today`, `Chinese`, `Life`, `Move`). Maximum **3 controls**: title left, `Search` and `Settings` icon buttons right (48×48dp). Followed by one `StatusStrip` (`≤ 3` facts, each ≥ 44dp touch height).
- **Sub-Screens (`SubHeader`):** Mandatory on every pushed screen (`Flights`, `AlertDetail`, `Money`, `Packing`, `Remote`, `SpotPicker`, `Settings`, `Career`, `Routine`, all Chinese tools). Always `←` Back (48×48dp) + Fraunces `title` (22sp) + optional Chinese subtitle + at most 1 labelled trailing action (`"+ Trip"`, `"Edit"`). Retire `ScreenTitle` and all 6 hand-rolled headers.
- **Sticky Primary CTA:** Multi-step or form sub-screens pin their single `PrimaryButton` in a bottom `Surface(Night.surfaceSheet)` bar with `imePadding()` + `navigationBarsPadding()` so Save/Start is always reachable in the thumb zone.

### Zero Nested Modals & Native Pickers (Rule 3)
- **Modal Depth ≤ 1 (Hard Invariant):** A modal (`ModalBottomSheet` or `AlertDialog`) may **NEVER** open another modal (`DatePickerDialog`, `TimePicker`, `AlertDialog`, or `window.confirm()`).
- **Smart Pattern Assignment:**
  - **Quick single-group edits** (`BodySheet`, `PrayerSheet`, `WinsSheet`, `CertSheet`) → `ModalBottomSheet` with **inline** expandable date/confirmation sections (e.g., tapping "I passed" expands an inline confirm bar inside `CertSheet` instead of spawning `PassedDialog`; tapping "Set exam date" expands an inline date selector or promotes `CertSheet` to a `SubNav` page).
  - **Multi-field editors with dates/times** (`EditRoutineDay`, `EditFareAlert`, `EditJobPosting`, `EditTrip`) → Full pushed `SubNav` screens with sticky bottom Save button, so Material 3 `DatePickerDialog` and `TimePicker` open cleanly at depth 1.
  - **Desktop Companion (`index.html`):** Replace custom `.veil` `<div>` with native **`<dialog closedby="any">`** (`showModal()`, native inert page, focus trap, `Esc` dismiss, `overscroll-behavior: contain` on `dialog:modal` and `dialog::backdrop`, pointer fallback for Safari). Replace `window.confirm()` inside the phrase editor with an inline `"Confirm delete?"` button row inside the same `<dialog>` (reserved height so buttons never jump under the pointer).

### Unified Toasts, Snackbars & Undo
- **Android:** One app-level `SnackbarHost` inside `NextChapterApp`'s `Scaffold` replaces all 6 raw `Toast.makeText` calls and powers 4-second **Undo** for all destructive deletes (phrases, classes, packing items, price points, move steps) and SRS card grades. Zero long-press-only deletes — every deletable row gets an explicit `IconButton(Icons.Rounded.MoreVert)` or `DeleteOutline` action + Snackbar Undo.
- **Desktop Companion (`index.html`):** Upgrade `.toast` to a top-layer **`popover="manual"`** notification region (`role="region" aria-label="Notifications"`) with an explicit close button, focus-aware pause before auto-dismiss, and `ariaNotify()` (with ARIA live-region fallback), per Modern Web Guidance. Never pop toasts behind an open `<dialog>`.

### Drawn Iconography & `Glyphs.kt` Registry (Rule 9)
- **UI Chrome = Drawn Vector Icons Only:**
  - Android: Standardize on `Icons.Rounded.*` (`VolumeUp`, `Mic`, `Edit`, `DeleteOutline`, `Search`, `Settings`, `KeyboardArrowDown`, `ChevronRight`, `MyLocation`, `Add`, `Remove`, `Close`, `MoreVert`) with explicit `contentDescription` on every icon button.
  - Desktop: Inline 20×20 / 24×24 SVG sprite (`stroke="currentColor" stroke-width="1.75" stroke-linecap="round"`) for play/speaker, edit, search, mic, keyboard, help, close — replacing `🔊`, `✎`, `🔍`, `🎤`, `⌨️`, `🎮`.
- **`ui/components/Glyphs.kt` (Single Source of Truth):** Central enum/registry mapping every feature to a unique 1–2 character CJK `IconBadge` and its canonical pillar color (`TALK="话"/sun`, `PRAYER="祷"/pearl`, `HEALTH="身"/mint`, `APLUS_CARDS="考"/violet`, `EXAM_TEST="试"/violet`, `EXAM_DATE="日"/sun`, `TIMER="时"/violet`, `ROUTINE_TIME="刻"/sun`, etc.), eliminating all duplicate glyphs and color mismatches.

### Consistent Loading Skeletons (Rule 10) & Zero CLS (Rule 7)
- **`FrostSkeleton` (Android) & `.skel` (Desktop):** One shared skeleton primitive matching actual target geometry (`RowSkeleton`, `CardSkeleton`, `HeroSkeleton`), animated with a subtle `1.4s` opacity/shimmer sweep when motion is enabled and rendered as a calm static placeholder under `LocalReduceMotion` / `prefers-reduced-motion`.
- **Zero CLS Fixes:**
  - Desktop offline banner overlays cleanly at the top without shifting `#app` (`padding-top: 40px` removed).
  - Desktop `gameDraw()`, `talkDraw()`, and `textDraw()` patch targeted DOM nodes (`.countdown`, `#tchat`, `#nudge`) instead of wiping `#main.innerHTML` every second.

---

## 9. Accessibility, Offline & Security Guardrails

### Accessibility (WCAG AA)
- **Touch Targets:** Minimum **`48×48dp`** on Android (`GoChip`, `StatusStrip` `Fact`, `Collapsible` header, `WeekdayPicker`, `SpotPicker` `MapButton`, `PillarStrip` tiles) and **`44×44px`** on Desktop (`.icon`, `.help`, `.chipf`, `.deck`).
- **Keyboard & Screen Readers:**
  - Desktop: Convert all interactive `<div onclick>` (`.quest`, `.bub .h`, `.voicemsg`) to native `<button type="button">` elements.
  - Android: Add `semantics { contentDescription = ... }` to `BodyGraph`, `PriceChart`, `RoadCard`, `SpotPicker` map controls, and `SettingsScreen` `−`/`+` steppers.

### Offline & Security Hygiene
- **Zero External Runtime Dependencies:** Bundle `Fraunces`, `Nunito`, and `JetBrains Mono` subsets inside `assets/desktop/fonts/` so the PC page renders identically offline and in Mainland China without a VPN.
- **Hardened `DesktopServer.kt` & `Http.kt`:**
  - Emit security headers on every response: `Content-Security-Policy` (nonce/self-only, `object-src 'none'`, `base-uri 'none'`, `frame-ancestors 'none'`), `X-Frame-Options: DENY`, `Cross-Origin-Resource-Policy: same-origin`, `Referrer-Policy: no-referrer`, `Permissions-Policy: camera=(), geolocation=(), microphone=()`.
  - Validate `Host` (must be private IP / localhost on port 8090) and `Origin` (same-origin on state-changing `POST`) to block DNS rebinding and LAN CSRF.
  - Remove `?t=` query-string token authentication; fetch `/voice/<md5>.mp3` via `fetch(..., { headers: { 'X-Token': token } })` → `Blob` object URL so tokens never leak to URLs/history.
  - Reject negative `Content-Length` with `400 Bad Request`; add `429 Too Many Requests` status text; warn or auto-pause `DesktopService` when leaving trusted home Wi-Fi.
- **Safe Intents & Bounded I/O:**
  - Central `SafeLinks.openHttps(context, url)` validating `scheme == "https"` (and optional host allowlist for SerpApi's `google_flights_url`) before firing `ACTION_VIEW`.
  - Scrub `api_key` from any exception logged to `AppState.fareLog`.
  - Cap backup restore file reads (e.g., 10 MB) and OSM tile downloads (1 MB) with `disconnect()` in `finally` and LRU cache pruning.

---

## 10. Do's and Don'ts

- **Do** use `Space.*` tokens (`4/8/12/16/20/24/32dp`) and `Night.*` / CSS `:root` tokens exclusively; reject off-grid `.dp` and raw hex in review.
- **Do** keep one `HeroCard` and one filled `PrimaryButton` per screen, with `SubHeader` on every pushed page.
- **Do** pair every destructive action with a visible control and 4-second `Snackbar` Undo.
- **Do** test every layout change on both Galaxy Z Fold cover (`373dp`), inner (`884dp`), and Desktop (`1280px` & `600px`).
- **Don't** open a dialog or picker from inside a `ModalBottomSheet` or another `AlertDialog` (modal depth ≤ 1).
- **Don't** use emojis (`🔊`, `✎`, `🔍`, `🙏`, `📍`) as interactive UI buttons; use drawn icons and `Glyphs.kt` `IconBadge`s.
- **Don't** hardcode personal names, schools, or secrets in code or logs, and never add an online CDN or Google Play Services dependency.
- **Don't** wipe `#main.innerHTML` on 1-second timers or push the page down with non-overlay banners.
