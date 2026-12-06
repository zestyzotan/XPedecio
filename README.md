# XPedíció

<img src="./assets/icon.png" width="120" align="right">

**Level up with your habits.** XPedíció is a habit tracker for Android that turns consistency
into a game: every finished habit and good deed earns XP, and XP turns into levels, both overall
and in five areas of life: Body, Mind, Soul, Community and Creativity.

The idea comes from the anime *Solo Leveling*, where the hero levels up by finishing his daily
quests. Most apps like this are paid or keep their best features behind a subscription. XPedíció
is free, with every feature available.

The app is available in English and Hungarian (the screenshots below show the Hungarian UI).

<p align="center">
<img src="./assets/today.png" width="240">
<img src="./assets/profile.png" width="240">
<img src="./assets/habit_edit.png" width="240">
</p>

## Features

### Habits
- Create habits with a name, an icon (70+ icons in themed groups), one or more categories, any
  XP value from 1 to 999, and the days of the week they are due.
- The **Today** screen lists the habits due today. Tap to complete, tap again to undo. A "+XP"
  label floats up, and a ring at the top shows the day's progress. When everything is done, the
  ring changes color and celebrates.
- Each habit shows its current **streak**. Every day of the streak adds a +10% bonus, up to +100%.
- Long-press to enter edit mode: reorder by dragging, edit or delete.
- Habits that are not due today live in a collapsible section, so they can still be opened,
  edited and deleted on any day.
- Deleting a habit keeps the XP it earned. Only its calendar and statistics go away.

### Quick actions
- One-tap actions that **give XP** (a glass of water) or **take XP away** (a cigarette), as many
  times a day as needed, with a counter for today and an undo snackbar.

### XP and levels
- Every 100 XP is a level, overall and separately for each category. A habit in several
  categories counts in full for each of them.
- An animated **LEVEL UP!** banner appears when a level is reached. When XP drops (an undo, or a
  negative quick action), a level can be lost too, and a **LEVEL LOST** banner says so.

### Level effects
- The level card on the Profile screen gets more spectacular as you level up: a new tier every
  10 levels up to 100, then further and further apart (125, 150, 200, 300, 500), with the last
  one at **level 1000**.
- 16 tiers, from Bronze to Divine, each with its own colors, keeping the effects of the ones
  before: gradient and rotating rainbow borders, steady and pulsing glow, comets running around
  the border, twinkling stars, rising embers, a sweeping shimmer, explosions with sparks and
  shockwaves, a swirling nebula and a gradient level number.

<p align="center">
<img src="./assets/level_effect_preview.png" width="240">
<img src="./assets/profile_categories.png" width="240">
<img src="./assets/level_up.png" width="240">
</p>

### Statistics
- **Profile**: overall level, XP to the next level, total XP, a radar chart of the balance
  between the categories, and each category's level and XP.
- **Habit details**: current and longest streak, weekly and monthly completion rate, and a
  monthly calendar that marks completed and missed days and joins streaks together.
- **Quick action details**: today's count, daily average, totals, and a GitHub-style heatmap of
  the last 17 weeks. Tap a day to see its numbers.

<p align="center">
<img src="./assets/habit_detail.png" width="240">
<img src="./assets/quick_action_detail.png" width="240">
<img src="./assets/edit_mode.png" width="240">
</p>

### Reminders
- Three kinds of reminders per habit:
  - **once a day** at a set time,
  - **repeating** between a start and an end time, every 30 minutes, every 1 to 4 hours, or at
    any interval typed in (5 minutes to 12 hours),
  - at **any list of times**.
- Reminders only come on the days the habit is due, and stop for the day once it is done.
- Every notification has a **Done** button that completes the habit without opening the app.
- Reminders survive a reboot.
- **Sadistic mode** (optional): the app mocks you on the Today screen and when you undo, and
  sends taunting notifications five times a day while habits are left. No swearing, no mercy.

<p align="center">
<img src="./assets/reminder_interval.png" width="240">
<img src="./assets/reminder_times.png" width="240">
<img src="./assets/notifications.png" width="240">
</p>

### Look and feel
- Light, dark or system theme.
- 18 color themes: dynamic colors from the wallpaper (Android 12+), the app's own theme, basic
  colors, brand-inspired themes and code editor themes (Gruvbox, Monokai Pro, Catppuccin…).
  Switching is animated.
- An animated 8-page introduction on first launch, which can be watched again from Settings.
- Open screens roll over to the new day at midnight.

<p align="center">
<img src="./assets/settings.png" width="240">
<img src="./assets/theme_dark.png" width="240">
<img src="./assets/sadistic_mode.png" width="240">
</p>

### Developer options
Hold the app's name at the bottom of Settings for 5 seconds to unlock a hidden developer
section: load four months of demo data, send a reminder or a taunt right away, and preview all
the level effects by tapping the level card.

## Tech stack

- **Kotlin**, **Jetpack Compose** and **Material 3**
- **MVVM** with ViewModel, StateFlow and Coroutines/Flow; screen state is derived reactively
  from the database
- **Hilt** for dependency injection
- **Room** with type converters, foreign keys and migrations, so updates never lose data
- **DataStore Preferences** for settings
- **Navigation Compose** with a bottom bar and custom transitions
- **AlarmManager** (exact alarms where allowed) and **BroadcastReceivers** for reminders,
  rescheduled after boot. Each habit has only its next reminder scheduled; when it fires,
  the next one is computed from the reminder mode, the times and the due days.
- Notifications with action buttons and runtime permission handling (Android 13+)
- **Custom Canvas drawing**: radar chart, progress ring, calendar streaks, heatmap, and all the
  level effects, driven by a single frame clock only while the screen is visible, with no
  external libraries or image files
- Drag-to-reorder list with its own gesture handling
- Localization (English and Hungarian) with plurals and locale-aware dates
- Core library desugaring, so `java.time` works down to Android 7 (API 24)
- **Unit tests** (JUnit) for XP, streaks, statistics, level changes, ordering, reminder
  scheduling and color theme contrast
- R8 shrinking and optimization for release builds

## How XP stays correct

Every completion and quick action press stores the XP it was worth at the time (with the streak
bonus) and the categories it counted for. Editing a habit's categories or deleting it never
rewrites history: deleted habits leave their completions behind (`ON DELETE SET NULL`), so XP
and levels stay where they were. Per-category XP is summed by the database per category set
and split up in a unit-tested class, and a `LevelUpDetector` compares levels after every change
to raise the level up and level lost banners, without false alarms when the app opens.

## AI usage

XPedíció was built with the help of **Claude Code** (Anthropic's Claude). AI assisted with
writing and refactoring code, debugging, writing unit tests, wording the documentation and
taking the screenshots. The idea, the features and the design, the decisions, and trying out
and checking the results are my own work.

## Building

Requirements: Android Studio (recent stable), JDK 25 for the Gradle daemon (see
`gradle/gradle-daemon-jvm.properties`), and the Android SDK with API 37.

```sh
./gradlew assembleDebug        # build the debug APK
./gradlew testDebugUnitTest    # run the unit tests
```

The APK ends up in `app/build/outputs/apk/debug/`. The app runs on Android 7.0 (API 24) and
newer.
