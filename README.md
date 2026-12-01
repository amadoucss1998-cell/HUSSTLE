# LIBhustle: Android app

A TaskRabbit-style app for Monrovia, Liberia. Post a task and get offers, pick up tasks and earn,
or book and rate trusted local taskers (plumbers, electricians, cleaners, AC and generator repair,
movers, errands and more).

Native Android: Kotlin + Jetpack Compose (Material 3). Min Android 8.0.

## Features
- **Sign up / log in** with phone number + 4-digit PIN, and choose a role: **"I need help"** (client) or **"I want to earn"** (hustler). Switch roles anytime in Account.
- **In-app chat** between clients and hustlers (from offers, tasks, bookings and profiles), with photo messages, unread badges and typing indicator
- **Profile photos** and **task photos** using the Android photo picker (no permissions needed)
- **Client:** home with a three.js 3D hero, bento service grid, top hustlers carousel, search, book a hustler, post a task (with photos, budget, "Need it NOW" urgent flag), compare and accept offers, rate hustlers
- **Hustler:** job feed with urgent jobs carousel, send offers, "My jobs" (offers / won / done), mark jobs complete and get paid
- **Earnings dashboard:** animated total, weekly bar chart, Hustle Score ring, levels (Rookie → Rising Star → Pro → Legend) and badges
- **Liberian flag colours**: navy, red and white, animated flag, white lone star logo
- **L$ / US$ switch** with an editable exchange rate
- Design: dark theme, violet → pink → amber gradients, Plus Jakarta Sans font, animated splash, onboarding pager, sliding screen transitions, floating animated nav bar, stagger-in lists, bouncy buttons, confetti
- Data is stored on the device (demo jobs and hustlers included). Sample posters accept your offers after a few seconds so you can try the earning flow.

## Getting the APK
Every push to `main` builds the APK on GitHub Actions:
- **Releases** page → latest `Hustle build N` → download `Hustle.apk`
- Or **Actions** tab → latest run → `Hustle-apk` artifact

If GitHub Actions can't run on your account, use Codemagic instead: sign in at codemagic.io with
GitHub, add this repo, and start the **LIBhustle APK** workflow (config in `codemagic.yaml`).
Download the APK from the build's Artifacts.

On the phone: open the APK and allow "Install unknown apps" if asked.

## Build locally
Open the folder in Android Studio and press Run, or with Gradle 8.9+ and the Android SDK installed:
```
./gradlew assembleRelease
```

## Credits
- 3D: [three.js](https://threejs.org) r158 (MIT), bundled in `app/src/main/assets`
- Font: Plus Jakarta Sans (SIL Open Font License)

## Next steps
- Backend (Firebase or Supabase) for real accounts, live bookings and tasker approval
- Real mobile money payments (Orange Money / MTN MoMo APIs)
- Your own signing key before publishing on Google Play

Demo tasker names and phone numbers are fictional.
