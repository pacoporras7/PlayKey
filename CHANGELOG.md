# Changelog

All notable changes to PlayKey. Dates are in 2026.

## 5 December

### New
- A 4-minute demo video, linked at the top of the README.
- Choose your buddy: Bip (round, with an antenna), Bop (square, with ears) or Bup (a little ghost with a sprout). Free, saved with the avatar, and every colour, hat and costume fits all three.

### Changed
- The home screen only redraws the countdown every second instead of the whole screen.
- Shared helpers for accuracy, card titles and section headings replace repeated code.
- Imports instead of fully qualified names, sorted as in the Kotlin coding conventions.
- Named constants for the accuracy thresholds and the demo's play time.
- One `BackHeader`, one `SwitchRow` and one `controller.avatar` instead of copies on every screen.
- Switch rows and app checkboxes can be tapped anywhere and are read as one control by screen readers.
- Named colours for the island drawings and the diploma gold.

### Fixed
- Android: after tapping Open settings, games and YouTube stayed open for 3 minutes. That setup window now only opens the system settings.
- `oneDecimal` dropped the minus sign for values between -1 and 0.
- No compiler warnings left.

### Added
- Tests for number and countdown formats, accuracy, adventure zones, the weekly boss,
  bedtime with school hours, damaged save files, translations, lesson markup and the PIN.
- CI publishes the Android APK and the web build, and shows the test count.
- README sections on privacy and accessibility, and how to try the app without building it.
- Contest essay, editor settings, Dependabot, issue and pull request templates.

## 4 December

### Added
- Bip's accessories and family rewards the child can ask for.
- An adventure map with six zones and a weekly boss made of the week's mistakes.
- Reading comprehension stories and answering by typing, with dictation.
- School hours, and other adults with their own PIN.
- High contrast and less motion.
- An Android home-screen widget.
- Following a child's progress on another phone, without a server.
- A one-minute demo that plays by itself.
- Weekly report, read-aloud questions, challenge of the day, medals, safer PIN recovery,
  backup and restore, parent notifications and daily limits per kind of app.

### Fixed
- CI: `gradlew` keeps Unix line endings; the iPhone build uses the newest Xcode.

## Before

- The first version: adaptive challenges by age and school year that unlock play time,
  Bip, stickers, the island, the parent area and device locking on Android, iOS and desktop.
