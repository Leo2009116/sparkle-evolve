# Sparkle Evolve

Fish Evolve-inspired mobile web game. Single file, no build step.

**Play:** https://leo2009116.github.io/sparkle-evolve/ (GitHub Pages, once enabled)
**Version:** v0.3 · `20261230-proto3`

## Gameplay

- Pick a starter: Clownfish, Tadpole, Arctic Cod or Shrimp.
- Eat food and smaller animals, avoid bigger ones (red outline).
- Fill the XP bar to evolve: 24 animals across 6 tiers, branching
  choices at every tier, and every animal has a different skill
  (dash, camo, frost, inflate, ink, venom, shock, grab, sonar,
  frenzy, death roll, vortex, apex roar, ...).
- BOOST button for speed, SKILL button for your animal's skill.
- Bot leaderboard, minimap, and a periodic Blood Moon event
  (x1.5 XP, +10% health).
- Evolution Tree button shows the full tree and every skill.

Drag / touch to swim. Keyboard: WASD/arrows, Space = boost, E = skill.

## Hot update + Android APK

Hot update is on. The web build is the source of truth:

- `version.json` carries the current version stamp. The page polls
  it every 60s and when returning to the foreground (never cached);
  if the deployed version differs, it reloads once into the new
  build. No banner. A sessionStorage guard prevents reload loops
  while a deploy is still propagating.
- `android/` is a minimal WebView shell (package
  `com.leo2009116.sparkleevolve`, fullscreen landscape). On boot it
  loads the remote GitHub Pages build with cache-busting, so a web
  push updates the installed app without reinstalling. If the
  remote load errors or times out (8s), it falls back to the
  bundled asset copy, so the game still works offline.

Release steps:

1. Bump the version stamp in `index.html` (title, `#ver`, and
   `APP_VERSION`) and `version.json` together.
2. Push to GitHub: Pages deploys, installed apps hot-update on
   next boot, or within ~60s / on foreground while open.
3. Only when the Android shell itself changes: also bump
   `versionCode`/`versionName` in `android/app/build.gradle`,
   sync the bundled asset, and ship a new APK.

The APK is signed with a fixed private key (never committed), so
new APKs install over old ones and keep data.

GitHub Actions (`.github/workflows/build-apk.yml`) builds the APK
artifact. It needs these repository secrets (values never in repo):

- `SPARKLE_KEYSTORE_BASE64`
- `SPARKLE_KEYSTORE_PASSWORD`
- `SPARKLE_KEY_ALIAS`
- `SPARKLE_KEY_PASSWORD`
