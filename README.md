# PlayKey: learn a little, play a lot

![CI](https://github.com/pacoporras7/PlayKey/actions/workflows/ci.yml/badge.svg)
![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?logo=kotlin&logoColor=white)
![Compose Multiplatform](https://img.shields.io/badge/Compose_Multiplatform-1.11-4285F4)
![Platforms](https://img.shields.io/badge/platforms-Android_%7C_iOS_%7C_desktop_%7C_web-3DDC84)
![License: MIT](https://img.shields.io/badge/license-MIT-green)

**▶ [Demo video (3 min 48 s)](https://www.youtube.com/watch?v=7lW6nL5wDuc)**: a challenge with a mistake and a second chance, choosing a buddy, the parents' weekly report and the real Android lock.

[![PlayKey demo video](https://img.youtube.com/vi/7lW6nL5wDuc/hqdefault.jpg)](https://www.youtube.com/watch?v=7lW6nL5wDuc)

| Home | Bip's island | Lightning round | Stickers and diplomas |
|---|---|---|---|
| ![Home](docs/screenshots/home.jpg) | ![Island](docs/screenshots/island.jpg) | ![Lightning round](docs/screenshots/lightning.jpg) | ![Stickers](docs/screenshots/stickers.jpg) |

PlayKey is a parental-control app built with **Kotlin Multiplatform** and **Compose Multiplatform**.
Before a child can play on a phone, tablet or computer, they complete a short learning challenge.
The subject is their choice, and the questions match their age and school year, from Infantil (age 5) to 6º de Primaria (age 11).

**Contents:**

- [Questions by age and school year](#questions-by-age-and-school-year)
- [Platforms](#platforms)
- [How much code is shared](#how-much-code-is-shared)
- [Accessibility](#accessibility)
- [Privacy](#privacy)
- [Running the project](#running-the-project)
- [Trying the key features](#trying-the-key-features)
- [Tech stack](#tech-stack)
- [Future work](#future-work)
- [Essay](#essay)
- [License](#license)

Most screen-time apps hand out minutes for finishing a task. PlayKey uses these ideas instead:

1. **A difficulty ladder inside the child's own school year.** Every skill (addition, fractions, spelling...) has five steps, from the easiest content of the year to the hardest. Everything starts on step 1. Three right answers in a row climb one step; two wrong in a row go one step back. A child of 5 never gets 1º questions, but moves from the easiest Infantil questions to the hardest ones as they show they are ready. Each challenge focuses on two skills, so a child who keeps getting them right sees "Level 2 of 5" go up in the same session.
2. **A second chance in the same session.** A wrong answer adds a similar question (same skill and step, different numbers) at the end of the challenge, to check the child really understood. Getting it right is celebrated, and the question still comes back later through spaced repetition.
3. **A mistake detective that also fixes the mistake.** PlayKey records *why* an answer was wrong, not only *that* it was wrong: forgot to carry, borrowing error, wrong operation, times tables not yet secure, fraction parts mixed up, < and > confused... Then it closes the loop:
   - **Detect:** the same misconception twice in two weeks in the same skill.
   - **Explain:** the next challenge in that subject opens with a 30-second lesson for exactly that mistake (for carrying, a written sum with the carried 1 highlighted). There is a lesson for each of the 19 misconceptions, in both languages.
   - **Practise:** three questions built to trigger that mistake, always offering the "trap" answer the misconception produces.
   - **Check:** three right in a row and the mistake is marked as fixed. Parents see "Fixed on 3/12", the child earns bonus minutes, and if the mistake comes back the cycle starts again.
4. **Different questions every day.** Maths and logic are generated without end, and language, science and geometry come from a bank of about **6,800 questions in Spanish and 3,000 in English**, most of them built from fact tables and word lists: 66 animals, the human body, planets, Spain's provinces and regions, European capitals, the periods of history, shapes and angles, syllables and rhymes, realistic misspellings, synonyms and opposites, idioms, and a verb conjugator for every tense. The app remembers the last 400 questions a child answered and prefers ones not seen lately, and it favours topics of the year not practised recently, so over a few days a child covers the whole year's programme instead of repeating the same questions.
5. **Wrong answers come back (spaced repetition).** Every wrong answer is saved and asked again after 1, 3 and 7 days. A wrong review starts again from 1 day. After three correct reviews the question counts as recovered and earns extra minutes.
6. **Help without giving the answer away.** On a multiple-choice question the child can tap *Help: remove two* once: two wrong options disappear. A right answer found with help still earns its star but does not count for climbing the ladder, so help never inflates the level (the same scaffolding idea as "guided first, then on your own").
7. **Play time rewards growth, not only accuracy.** On top of the minutes for correct answers, a child earns a **growth bonus** when their level rises or their accuracy beats their own recent baseline. A child who struggles but improves is rewarded. Repeating what they already master does not farm unlimited minutes, and parents set a daily cap.
8. **Bip, a companion drawn in code.** Bip is an original little creature drawn with Compose `Canvas` (no image files), so it is identical and sharp on every screen. It bounces, blinks, cheers a right answer, encourages after a wrong one and jumps for joy on a level-up. Children dress Bip up with colours and hats unlocked by stars (every correct answer is a star, and stars are never spent).
9. **Motivation that is not just minutes.** A daily streak, a 16-sticker album won by milestones (first perfect challenge, 7-day streak, reaching level 5, fixing a mistake, winning a second chance...) and a home screen that is a winding path of challenges, with the suggested one bouncing.
10. **A style made for children.** Chunky "toy" buttons that sink when pressed and vibrate lightly, confetti on right answers, a gentle shake on wrong ones, animated progress bars, slide transitions, soft floating shapes in the background. Light and dark mode, and two columns on tablets, desktop and the web.
11. **Sounds made in shared code.** The right/wrong/level-up/sticker sounds are synthesised as PCM samples in `commonMain` (`ToneSynth`), so no audio files are bundled and every platform sounds the same. Each platform only plays the samples: Android `AudioTrack`, Java Sound on desktop, `AVAudioPlayer` on iOS and a WAV data URL in the browser.
12. **For the whole family.** Several children on one device, each with their own school year, levels, stickers and play time. A 4-digit parent PIN protects the parent area: it is stored only as a salted, stretched hash, waits a minute after 5 wrong tries, and can be reset with an adult multiplication if forgotten. A **weekly summary** tells parents in plain words what changed: accuracy compared to last week, skills that levelled up, what needs help, mistakes fixed, stickers won.
13. **Daily missions.** Three small goals every day ("Get 4 right in a row", "Do a Logic challenge", "A challenge with no mistakes"...), the same all day and different the next. Each one gives extra stars, and all three give a ticket for the memory game. Their progress is worked out from the day's answers, so nothing extra is stored apart from which ones were paid.
14. **A kind streak with shields.** Every 5 days in a row the child wins a shield (up to 2). A missed day uses a shield instead of breaking the streak, so a sick day does not wipe out weeks of effort. Covered days keep the streak alive but do not add to it.
15. **Bip's island and a memory game.** A whole island drawn in code grows with every finished challenge, passed or not (effort is what builds it): flowers, a palm tree, a tent, a house, a windmill, a boat, a lighthouse, a rainbow, a castle and a hot-air balloon, with moving waves, sails and blades. Passing a challenge also wins a ticket for **Pairs**, a 12-card memory game whose cards differ by shape *and* colour, with the best score saved.
16. **Real rewards agreed with the family.** Parents add up to 5 rewards ("A trip to the park: 40 stars"). The child sees a progress bar for each on the home screen. Only stars won after the reward was created count, and when it is reached the child is told to ask for it and the parent marks it as given.
17. **Bedtime.** Parents choose the hours (for example 21:00 to 07:00). Earned play time stops at bedtime, the device stays locked, the path of challenges rests and Bip goes to sleep with little "z"s floating up.
18. **A 60-second lightning round.** An optional sprint of quick sums, subtractions and times tables, one step below the child's level so it trains fluency rather than testing new content. It never changes the level, every 5 right answers give a bonus star, and beating the record gets confetti.
19. **Breathe with Bip.** After two wrong answers in a row, Bip offers a short breathing break: three slow breaths while Bip grows and shrinks (4 seconds in, 4 out). It is also always available from the *Calm* button on the home screen. Frustration is the main reason children give up, so the app teaches them to calm down instead of guessing.
20. **Diplomas.** Reaching level 5 in a skill gives a diploma with the child's name, the skill, the school year and the date, drawn in code with a gold border and a seal. All diplomas are collected at the top of the sticker album.
21. **An island that follows the seasons.** At Christmas it snows and a decorated tree appears, in autumn there are falling leaves and a pumpkin, in spring butterflies, and in summer a beach umbrella. The child has a reason to come back and look.
22. **One face everywhere.** Bip is also the app icon: an adaptive vector icon on Android (with a monochrome layer for themed icons), the window icon on desktop, an SVG favicon and an animated loading screen on the web.
23. **Accessible and safe to update.** Larger text sizes, colour-blind friendly colours (blue/orange plus a ✓ or ✗ icon, so meaning never depends on colour alone), and screen-reader descriptions for Bip, the path stops and the answers. Saved data has a version number and upgrades step by step (the old single-child file is upgraded with all its progress), and every save keeps the previous file as a backup, so a damaged file falls back to the last good copy.
24. **A first-run tour.** New installs see five friendly pages (earning play time, Bip, the parent area, how blocking works) after choosing the language. It is shown once and never again. The language picker also lists the languages on the way.
25. **A weekly report for parents.** "This week Samuel did 12 challenges", with four big numbers (challenges, questions, accuracy, streak), the change on last week, what improved, what is hard, mistakes fixed and stickers won, and a button to email it.
26. **Questions read aloud.** A speaker button on every question reads it and its options with the device's own voice (Android TextToSpeech, iOS AVSpeechSynthesizer, the browser's Web Speech API), with maths symbols read as words. Parents can turn on reading every question automatically, for children who cannot read well yet or have dyslexia.
27. **The challenge of the day.** One subject per day, the same for the whole family. Passing it gives 5 extra stars and leads to five exclusive stickers (1, 3, 7, 15 and 30 days).
28. **Medals.** Six medals with bronze, silver, gold and diamond tiers (days in a row, challenges, stars, topics mastered, perfect challenges, challenges of the day), with the next goal of each, worked out from the child's data.
29. **A guide to the parent area, safer PIN recovery, backup.** The first visit to the parent area shows a six-step guide that switches tabs as it explains them. "Forgot the PIN?" asks two two-digit multiplications in a row and then asks for a new PIN. The Family tab says PlayKey works offline and can copy or share the whole family as one line of text to restore on another device.
30. **Notifications and activity.** On Android the parent can get a notification on the device when the child earns play time or runs out of it (sent by the accessibility service, so it arrives with PlayKey closed). Every platform shows a recent activity list.
31. **Daily limits per kind of app (Android).** Even with play time earned, parents can cap games, videos and social networks separately ("30 min of YouTube, 60 of games"). The service counts the minutes used today and sends the child back with a friendly message when a limit is reached.
32. **Accessories for Bip and rewards the child can ask for.** Glasses, sunglasses, a bow tie, a scarf and headphones unlock with stars. On the home screen the child taps *I want it!* on a family reward and the parent gets a notice; parents get reward ideas and a history of rewards already given.
33. **An adventure map and a weekly boss.** Every finished challenge moves Bip along a map of six zones (forest, beach, mountain, desert, volcano, space), each drawn in code. Once a week a friendly monster brings back the questions the child got wrong in the last 7 days; beating it gives 10 stars.
34. **Reading comprehension and answering by typing.** Short bilingual stories with questions about who, where, what, the order of events and clues. Parents can turn on *Answer by typing*: number answers are typed, plurals are written and spelling questions become a dictation read aloud.
35. **School hours and other adults.** Parents set school hours and days; earned time is paused and the path rests. Up to 4 other adults (grandparents, a carer) get their own PIN, and the activity list says who did what.
36. **High contrast and less motion.** Two switches in the Family tab: stronger colours and borders, and no shaking, confetti or moving backgrounds.
37. **A home-screen widget (Android).** Shows the minutes left and the streak without opening the app.
38. **Progress on another phone.** The Family tab copies a short progress code that another adult pastes on their phone to follow the child's weekly summary, without a server or an account.
39. **A one-minute demo.** *Watch a 1-minute demo* on the first screen (and in the Family tab) plays a simulated family of two weeks through home, a challenge, Bip, stickers and the parent report, with captions.

| Child | Parent |
|---|---|
| A path of challenges: Maths, Logic, Language and Science | Parent area protected by a PIN |
| Questions for each school year, from Infantil to 6º | Child's name, age and school year, with the topics practised in that year |
| Endless procedural maths and logic | Minutes today, day streak, 7-day accuracy chart |
| Multiple choice when easy, typed answers when harder | Skill levels with trends, "needs help" and strengths |
| Instant feedback, hints and a countdown of earned play time | Mistake detective with tips |
| Difficulty ladder (level 1 to 5 per skill) and second chances | Weekly summary in plain words |
| Bip the companion, stars, streak and a sticker album | Several children, look and accessibility options |
| Daily missions, streak shields, Bip's island and the Pairs game |
| Lightning round, breathing break, diplomas and seasonal island | Family rewards paid in stars, and bedtime hours |
| | Rules: questions per challenge, minutes per answer, growth bonus, daily cap, pass mark, subjects, school year, language |
| | Device lock (see the platform table) |

The app is available in **English** and **Spanish**, and the question banks are written separately for each language.

## Questions by age and school year

Parents set the child's **age** and **school year** in the parent area (changing the age suggests a year; the year can be changed by hand for children who are ahead or behind).
The content follows the Spanish LOMLOE curriculum (Real Decreto 95/2022 for Infantil and Real Decreto 157/2022 for Primaria). The official curriculum is organised by *ciclos* (two years each), so the split into single years follows the usual order of topics in school programmes.

| Year | Maths examples | Language and science examples |
|---|---|---|
| Infantil (5) | Count dots up to 10, number before and after, sums within 10 | First letters, vowels, rhymes; senses, animals, day and night |
| 1º | Numbers to 99, sums without carrying, coins, o'clock | Syllables, r/rr, m before p; plants, seasons, jobs |
| 2º | Carrying and borrowing, tables 2–5 and 10, half past, m and cm | gue/gui, ¿?; mammals, water states, transport |
| 3º | All tables, exact division, halves and quarters, kg, perimeter | -aba, h, stress on final syllable; vertebrates, solar system, Spain |
| 4º | Rounding, Roman numerals, equivalent fractions, tenths | Subject and predicate; food chains, organs, Romans |
| 5º | Fraction sums, hundredths, percentages, areas | mí/mi, -ger/-gir; cells, kidneys, Constitution |
| 6º | Powers, fraction × fraction, discounts, volume, speed | porque/por qué, hecho/echo; tissues, renewable energy, EU |

Maths and logic are generated, so the numbers change every time; each generator has its own ranges per year (`MathGenerator`, `FractionGenerator`, `DecimalGenerator`, `MeasurementGenerator`, `LogicGenerator`). Language, science, geometry and society come from hand-written banks where every question belongs to one exact year (`content/`). The topics shown to parents are in `content/Curriculum.kt`.

> **Parent PIN:** the first time the parent area is opened, PlayKey offers to create a 4-digit PIN. Parents can choose "Not now" and add, change or remove it later in the Family tab.

## Platforms

| Target | How the lock works | Status |
|---|---|---|
| **Android** | **Selective blocking:** while play time is locked, an accessibility service brings PlayKey back only when a blocked app opens. By default that means games, social and video apps (TikTok, Instagram, YouTube, Roblox…); parents can pick the list in *Choose what gets blocked*. Calls, messages (the SMS app is never suggested), camera and the home screen stay usable. Earned play time only counts down while a blocked app is open; a banner warns the child at 2 minutes and 30 seconds, and opening a blocked app with no time left brings PlayKey back with a message from Bip. It only reads which app is in front, never screen content. | Built; accessibility gate tested on an emulator |
| **Desktop** (Windows, macOS, Linux) | Kiosk mode: while locked, the window goes full screen, stays on top and cannot be closed. | Built |
| **Web** (Kotlin/Wasm) | PlayKey works as the gate inside the browser. Pair it with browser parental controls. | Built and tested in the browser |
| **iOS** | **Screen Time** (`FamilyControls` + `ManagedSettings`): parents pick apps or whole categories in Apple's picker, and while locked they are covered by a PlayKey shield. A `DeviceActivity` extension locks them again when the earned time runs out, even if PlayKey is closed. | Built in the cloud by GitHub Actions; see [docs/IPHONE.md](docs/IPHONE.md) |

## How much code is shared

About **94% of the Kotlin code lives in `commonMain`** and runs unchanged on every platform:

| Module or source set | Contents | Non-blank lines |
|---|---|---|
| `shared/commonMain` | Domain model, difficulty ladder, exercise generators, per-year curriculum and question banks, mistake coach and lessons, spaced review, stickers, weekly summary, parent PIN, versioned storage and migrations, sound synthesis, daily missions, streak shields, the island, family rewards, bedtime, lightning round, diplomas, seasons, reward rules, insights, i18n, **all UI** including Bip and the animations | ~16,200 |
| `shared/{android,ios,jvm,wasmJs}Main` | `expect`/`actual` storage (SharedPreferences, NSUserDefaults, file, localStorage) and playing sounds (AudioTrack, AVAudioPlayer, Java Sound, HTML audio) | ~380 |
| `androidApp` | Activity, the accessibility-service device gate and the app catalogue for selective blocking | ~590 |
| `desktopApp`, `webApp` | Thin entry points (desktop includes the kiosk gate) | ~75 |
| `iosApp` (Swift) | SwiftUI host, the Screen Time gate, the re-lock monitor and the shield screen | ~225 |

Platform differences go through a few small seams:

* `expect fun platformKeyValueStore(): KeyValueStore`: persistence, one `actual` per platform.
* `expect fun platformSoundPlayer()`: a way to play samples made in common code.
* `expect fun platformSpeaker()`: reading questions aloud (TextToSpeech, AVSpeechSynthesizer, the Web Speech API; hidden on desktop, where the JVM has no voice).
* `expect object ParentNotifier`: notifications to the parent on Android; a no-op elsewhere.
* `expect fun updateHomeWidget()` and `expect fun shareText()`: the Android widget and the system share sheet.
* `interface DeviceGate`: shared code decides *when* the device is locked, and each platform decides *how* (accessibility service, kiosk window, Screen Time, or in-app). It also lets each platform offer its own way to choose which apps are blocked.

```
shared/src/commonMain/kotlin/dev/playkey/
├── model/      Subject, Skill, Exercise, AppData, Family (serializable, versioned state)
├── engine/     AdaptiveEngine (difficulty ladder), generators, PracticeCoordinator,
│               MistakeCoach, SpacedReview, Stickers, WeeklySummaries, ParentPin,
│               DailyMissions, StreakShields, Island, FamilyGoals, BedtimeRules,
│               LightningRound, Diplomas, Seasons, RewardCalculator, InsightsAnalyzer,
│               Adventure and WeeklyBoss, SchoolRules, TypedAnswers, DemoFamily
├── content/    English and Spanish question banks, reading stories and lessons
├── data/       KeyValueStore (expect/actual), FamilyRepository with backup, Migrations,
│               Backup and ProgressShare codes, ParentNotifier and HomeWidget
├── sound/      ToneSynth (shared PCM/WAV synthesis), SoundPlayer and Speaker (expect/actual)
├── gate/       DeviceGate interface and GateMode
├── i18n/       Strings in English and Spanish
└── ui/         Compose Multiplatform screens, Bip, effects, theme, the demo and AppController
```

### How the adaptive engine works

Questions follow a **ladder of five steps per skill**, always inside the child's school year.
New questions are asked on the child's current step. Three right answers in a row at that step (or harder) climb one step; two wrong in a row go back one. Easy review questions cannot push the level up.
Each challenge picks two focus skills, weighted towards weak and not-yet-practised ones, and alternates between them, so climbing is visible within one challenge.
Alongside the ladder, each skill keeps an Elo-style rating on the same 1–5 scale: the expected chance of success is `1 / (1 + e^(difficulty − rating))` and after each answer the rating moves by `0.5 × (result − expected)`. The growth bonus uses it.

### How the mistake detective works

The maths and logic generators predict the wrong answers that common misconceptions produce, and save them with the question.
For example, `17 + 28` answered without carrying gives `35`, and `42 − 25` answered by subtracting the smaller digit gives `23`.
When the child gives one of those answers, it is recorded as that misconception.
Language and science questions tag each wrong option with the kind of rule it tests.

## Accessibility

* Larger text sizes, high contrast and colour-blind friendly colours (right and wrong also carry a ✓ or ✗ icon).
* *Less motion* turns off shaking, confetti, moving backgrounds and slide transitions.
* Questions can be read aloud, automatically or with a speaker button, for children who cannot read well yet.
* Screen-reader descriptions for Bip, the path stops and the answers; switches and checkboxes are announced with their label.
* Typed answers are optional, and dictation is only offered where the device can speak.

## Privacy

PlayKey is made for children, so it collects nothing:

* **No account, no server, no analytics.** Everything is saved on the device (SharedPreferences, NSUserDefaults, a file on desktop, localStorage on the web).
* **No internet needed.** The app works fully offline; the read-aloud voice is the device's own.
* **Sharing is manual.** A backup or a progress code is a line of text that the parent copies and sends themselves.
* **No ads and no in-app purchases.** Stars are earned only by learning.
* On Android the accessibility service only reads which app is in front, to send the child back to PlayKey. It never reads what is on screen or typed.

## Running the project

**Without building anything:** every push builds the app on GitHub Actions. Open the latest run of the *CI* workflow and download `playkey-android-debug` (an APK to install on an Android phone) or `playkey-web` (serve the folder with any static server, for example `python -m http.server`).

Requirements: JDK 17 or newer (tested with JDK 25), and the Android SDK for the Android target.
IntelliJ IDEA or Android Studio with the Kotlin Multiplatform plugin can run every target from the run configurations.
On the command line:

```bash
# Desktop
./gradlew :desktopApp:run

# Web (opens http://localhost:8080)
./gradlew :webApp:wasmJsBrowserDevelopmentRun

# Android: install on a connected device or emulator
./gradlew :androidApp:installDebug

# Two demo apps to try the device lock on an emulator: a game ("Caza Estrellas") and a social app ("FotoChat")
./gradlew :demoApps:installGameDebug :demoApps:installSocialDebug

# Unit tests for the shared logic
./gradlew :shared:jvmTest

# Test report: shared/build/reports/tests/jvmTest/index.html
```

**iOS:** the Xcode project is generated with [XcodeGen](https://github.com/yonaskolb/XcodeGen). On a Mac: `brew install xcodegen && cd iosApp && xcodegen generate`, then open `iosApp.xcodeproj`. The build calls `:shared:embedAndSignAppleFrameworkForXcode`.
Without a Mac, the `iPhone` GitHub Actions workflow (`.github/workflows/ios.yml`) builds, signs and delivers the app to a registered iPhone or to TestFlight. The step-by-step guide (in Spanish) is [docs/IPHONE.md](docs/IPHONE.md).

> On Windows, the production web build (`wasmJsBrowserDistribution`) can fail if the project sits in a very deep folder, because `wasm-opt` cannot open paths longer than 260 characters. Move the project to a shorter path, or use the development run above.

## Trying the key features

1. **First run:** pick a language and enter the child's name, age and school year. The year is suggested from the age, and the screen lists the topics for that year.
2. **Locked home:** Bip greets the child and the path of challenges shows each subject's level. Choose **Maths**.
3. **Make a mistake on purpose:** for `17 + 28` answer `35`. The answers shake, Bip encourages, the feedback shows the right answer and a hint, and the challenge grows by one question: a **second chance** that comes at the end with different numbers.
4. **Get three right in a row** in the same skill: confetti, a fanfare and "You reached level 2!".
5. **Results:** minutes for correct answers plus the growth bonus, the levels climbed, the second chances won and any **new stickers**. Open the **sticker album** and **My buddy** to dress Bip up with the stars earned.
6. **Parents:** the first time, the app offers to create a **PIN**. The progress tab opens with the **weekly summary**; the **Mistake detective** lists "Forgets to carry" with a tip; each skill shows "Level 2 of 5" and whether it is going up.
7. **Missions and the island:** the home screen lists today's three missions. Finish a challenge and the results show the missions completed, the extra stars and a ticket. Open **My island** to see what has appeared, and spend the ticket on **Pairs**.
8. **Family tab:** add a second child (the app then asks "Who's playing?"), switch to dark mode, larger text or colour-blind colours, and turn sounds or vibration off.
9. **Extras:** tap **Lightning round** on the home screen and answer as many as you can in 60 seconds. Tap **Calm** to breathe with Bip. In December the island is covered in snow.
10. **Settings:** change the child's age and school year (questions change straight away), the rules and the subjects. Use **Give 15 min** or **Lock now** to control play time directly. Add a family reward (it appears on the child's home screen) and turn on **Bedtime**: set it to start at the current hour and Bip falls asleep.
11. **Device lock:**
   * **Android:** turn on *Enable device lock*, tap *Open settings* and enable the PlayKey accessibility service. Tap *Choose what gets blocked* to see the suggested games and social apps. Tap *Lock now*, then open a game: PlayKey comes back. Other apps keep working.
   * **iPhone:** grant Screen Time access, choose apps or categories in Apple's picker and tap *Lock now*. Blocked apps show the PlayKey shield.
   * **Desktop:** turn on *Enable device lock* and tap *Lock now*. The window goes full screen and stays on top until play time is earned.

12. **New in this version:**
   * **Adventure:** tap the *Adventure* tile on the home screen to see Bip on the map. Get some questions wrong during the week and the *weekly boss* card appears under the challenge of the day.
   * **Accessories:** open *My buddy* and scroll to *Accessories*. On a family reward, tap *I want it!*.
   * **Reading and typing:** in *Parents > Settings* turn on *Answer by typing*, then do a Language challenge to get a dictation or a story.
   * **School hours and other adults:** *Parents > Settings > School hours*; *Parents > Family > PIN > Other adults*.
   * **Accessibility, other phone, demo:** all in *Parents > Family*. Long-press the Android home screen and add the PlayKey widget.

## Tech stack

* Kotlin 2.4 Multiplatform: Android, iOS, JVM desktop, Wasm
* Compose Multiplatform 1.11 with Material 3 (one UI for every platform)
* kotlinx.serialization for persistence, kotlinx-datetime for calendar days
* kotlin.test for common unit tests (88 tests), run on every push by GitHub Actions (`.github/workflows/ci.yml`)

## Future work

* iOS family mode (`.child` authorisation from the parent's iPhone) once Apple grants Family Controls distribution.
* Automatic syncing between devices (today a progress code is shared by hand), so notifications also reach the parent's own phone.
* More question banks (English as a subject, history, geography, music) and more app languages (French, German, Italian, Portuguese, Catalan).

## Essay

The 300-word contest essay is in [ESSAY.md](ESSAY.md).

## License

MIT. See [LICENSE](LICENSE).
