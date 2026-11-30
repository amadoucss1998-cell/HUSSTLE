# Hustle: Android app

A TaskRabbit-style app for Monrovia, Liberia. Post a task and get offers, pick up tasks and earn,
or book and rate trusted local taskers (plumbers, electricians, cleaners, AC and generator repair,
movers, errands and more).

Native Android: Kotlin + Jetpack Compose (Material 3). Min Android 8.0.

## Features
- Task board: post a task with a budget, receive offers, accept one, mark it done
- Earn from the board: browse open tasks by category and send an offer with your price
- Home with 12 service categories, search (by service, name or area) and top-rated taskers
- Tasker profiles with rating, jobs done, hourly rate, reviews, Call and WhatsApp buttons
- Booking flow: task description, day, time slot, hours, address, payment (Cash / Orange Money / MTN MoMo)
- My Bookings: Active / Completed / Cancelled, mark job done, rate and review
- Earn tab: anyone can sign up as a tasker and appear in listings
- Account: name, stats, reset demo data
- Data is stored on the device (demo taskers included). No backend yet.

## Getting the APK
Every push to `main` builds the APK on GitHub Actions:
- **Releases** page → latest `Hustle build N` → download `Hustle.apk`
- Or **Actions** tab → latest run → `Hustle-apk` artifact

If GitHub Actions can't run on your account, use Codemagic instead: sign in at codemagic.io with
GitHub, add this repo, and start the **Hustle APK** workflow (config in `codemagic.yaml`).
Download the APK from the build's Artifacts.

On the phone: open the APK and allow "Install unknown apps" if asked.

## Build locally
Open the folder in Android Studio and press Run, or with Gradle 8.9+ and the Android SDK installed:
```
./gradlew assembleRelease
```

## Next steps
- Backend (Firebase or Supabase) for real accounts, live bookings and tasker approval
- Real mobile money payments (Orange Money / MTN MoMo APIs)
- Your own signing key before publishing on Google Play

Demo tasker names and phone numbers are fictional.
