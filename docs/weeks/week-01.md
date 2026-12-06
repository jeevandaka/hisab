# Week 1 — Setting up the project

**Version 2: easy English, learn first** · written 5 Dec 2026 (version 1 was 4 Dec) · planned week: Mon 7 – Sun 13 Dec 2026
**Status:** in progress since Sun 6 Dec 2026. Until Jeevan says otherwise, the open decisions in Part 5 follow the recommendations.
**Where this file lives:** here in the repo. It was written in the project files and moved here in step 1.
**What changed from version 1:** the same plan and the same decisions, rewritten in plainer English, with the learning first. Nothing was added to or dropped from the work.

## Start here

### This week in one picture

Think of the app as a house. Before anyone moves furniture in (features like groups and expenses), the house needs:

- **A plot with a gate.** This is the GitHub **repo**, where all the code lives, plus the rule that every change is checked at the gate before it gets in.
- **A building plan and a crew.** This is **Gradle**, the tool that turns our code into an app.
- **Three copies of the house.** A practice house (**Dev**), a test house (**Staging**) and the real house (**Prod**). All three stand side by side on your phone.
- **A box of approved paint, tiles and fittings.** This is the **design system**: the colours, fonts, buttons and cards that every screen will reuse.
- **An inspector at the gate.** This is **CI**, a robot that checks every change automatically.

Nobody visits a house to admire its foundation. But every room you build later stands on it, and fixing a foundation later means lifting the whole house. That's why Week 1 is all setup.

### By Sunday you will have

1. A GitHub repo for the whole project, with a README, a PR template and automatic checks.
2. An Android project that builds three versions of the app, **Dev, Staging and Prod**, which install side by side on one phone.
3. The design system from our designs, built in Compose: colours, fonts, shapes, spacing, motion, icons and the core components, in light and dark mode.
4. A **catalog screen** that shows every component in light and dark mode.
5. Automatic checks (CI) that run on every pull request.

No product features yet. The first real screens arrive in Week 3, built from this week's pieces.

### How to read this doc

| Part | What's in it | Time |
| --- | --- | --- |
| Start here | The goal and the map | 5 min |
| **Part 1: Learn** | 11 short topics: the ideas behind setting up a project | 60 to 75 min |
| **Part 2: Build** | The 10 steps we follow, and what you'll see after each one | 10 min |
| Part 3: Design | How the design was reached, with diagrams | 30 min |
| Part 4: Check | Tests, "done when", the three gates, five questions | 10 min |
| **Part 5: Decide** | What I need from you | 5 min |
| Extras A to D, Glossary | Reference: renames, future features, versions, risks, a word list | When needed |

- Every topic in Part 1 has the same five parts: **the idea**, **why it matters**, **what teams usually do**, **choices and trade-offs**, and **what we do in Hisaab, and why**.
- Five boxes marked **Handoff fix** settle the five small mismatches that were found when the plan was packed up.
- If a word is new, look it up in the **Glossary** at the end.

---

## Part 1: Learn

### Topic 1: The repo, branches and pull requests

**The idea.** A **repository** (repo) is a project folder whose full history is saved by **Git**. Git records every change: who made it, when, and why. **GitHub** is a website that keeps the repo online. A **branch** is your own copy of the code, where you can work without disturbing anyone. A **pull request** (PR) asks to bring a branch's changes into the main copy, which is called `main`. Someone reviews the PR first.

*Analogy:* `main` is the final copy of a book. You write a new chapter in your own notebook (a branch). A PR is handing that chapter to an editor before it goes into the book.

**Why it matters.**

- `main` should always work. If it breaks, everyone is stuck.
- A PR is where mistakes get caught and questions get asked. For you, it's also where you study each change.
- Months later, the history tells you *why* a line of code exists.

**What teams usually do.**

- Nobody changes `main` directly. Every change goes through a PR.
- PRs stay small, one concern each. A 200-line PR gets a real review. A 2,000-line PR gets "looks good to me".
- Commit messages and PR titles follow **Conventional Commits**: a short type in front, such as `feat:` (new feature), `fix:` (bug fix), `build:` (build setup), `ci:` (automatic checks) or `docs:` (documents).
- A **PR template** gives every PR the same headings, so nothing is forgotten.
- **Branch protection** is a GitHub setting that refuses a merge until the rules are met, for example "the checks passed".
- Secrets (passwords, keys) never go into the repo. Git keeps them in its history forever, even after you delete the file.

**Choices and trade-offs.**

- **One repo or several?** A **monorepo** keeps Android, backend and docs in one repo: one place to look, and one PR can change the app and its docs together. Separate repos keep each part fully apart, but a change that touches two parts needs two PRs.
- **Public or private?** A public repo is readable by anyone. Branch protection and CI minutes are free, and recruiters can read your code. A private repo is hidden, but branch protection needs a paid plan (GitHub Pro).
- **Licence?** With no licence, the law says "all rights reserved": people can read the code but not reuse it. An open-source licence such as MIT lets anyone reuse it.

**In Hisaab, and why.**

- One monorepo: `github.com/jeevandaka/hisab`, with `android/`, `docs/` and, from Week 2, `backend/`. One person and one product, so one place is simpler.
- The very first commit goes straight to `main`: README, `.gitignore`, `CLAUDE.md` and today's `docs/`. After that, every change is a PR.
- Small PRs, one concern each, each with a walkthrough: what each file does, why this design, and what was rejected.
- I can only create **private** repos from here. My recommendation is to make it public in Week 1 (decision 3 in Part 5).

### Topic 2: Gradle, the build tool

**The idea.** **Gradle** turns your Kotlin code, images and settings into an app file you can install: an **APK** for a phone, or an **AAB** for the Play Store. The **Android Gradle Plugin** (AGP) teaches Gradle how to build Android apps. Each part of the project has a small build file, `build.gradle.kts`, that says what it needs.

*Analogy:* Gradle is a kitchen. Build files are recipes, libraries are ingredients, and AGP is the chef who knows how to cook Android dishes.

**Why it matters.**

- Every build, on your laptop and in CI, goes through Gradle. A messy setup means slow builds and "it works on my machine" problems.
- When an app grows to 15 or more modules, copy-pasted settings drift apart. One module quietly ends up on a different Java version, and nobody notices.

**What teams usually do.**

- **A version catalog.** One file, `gradle/libs.versions.toml`, lists every library and its version. A module writes `libs.androidx.activity.compose` instead of a name with a version number in it. Upgrading a library is one line.
- **Convention plugins.** Small Gradle plugins you write yourself. They hold the settings many modules share: SDK levels, Java version, lint. Each module's build file then shrinks to 5 to 10 lines.
- **Modules.** The app is split into parts such as `:app`, `:core:designsystem` and `:feature:groups`. A **module** is a part with its own build file, built separately. Builds get faster, because Gradle rebuilds only what changed. And there are walls: one feature can't reach into another feature's insides.
- A new module is added only when real code needs it, because each one costs setup time and build time.

**Choices and trade-offs.**

- **Where do the shared build settings live?** Option one is `buildSrc`, a special folder Gradle builds first. Option two is `build-logic` as an **included build**: a small separate Gradle project that ours uses. They do the same job. But any change in `buildSrc` makes Gradle treat the whole build as out of date, while an included build is compiled and cached on its own. Google's "Now in Android" sample app uses `build-logic`.
- **Copy-paste or convention plugins?** Copy-paste is fine for 2 modules and painful for 15. Convention plugins are one more thing to learn, and they are Kotlin code that runs while the app builds.
- **Many modules now, or only when needed?** Many early shows the structure, but empty modules teach nothing and slow the build. Adding them when needed means every module arrives with a reason.

**In Hisaab, and why.**

- A version catalog from day one.
- `build-logic` as an included build, with four convention plugins:
  - `hisab.android.application`: settings for the app module.
  - `hisab.android.library`: settings for library modules.
  - `hisab.android.compose`: turns on Compose.
  - `hisab.android.hilt`: turns on Hilt (Topic 6).
- This week's modules: `:app` and `:core:designsystem` only.

> **Handoff fix 1: when modules are added.**
>
> The Build Plan's module table adds `:core:model` in Week 1, but `:core:designsystem` and `build-logic` in Week 2. The plan's own Week 1 section says the opposite: build the design system and the convention plugins now.
>
> **We follow the Week 1 section.** `:core:model` moves to Week 2, when the `Money` class gives it real code. The other "Week 2" rows (`:core:ui`, `:core:network`, `:core:database`, `:core:data`) have no Week 2 work, so they become "when first needed" (about Weeks 3, 4 and 8). I fix the table in step 1.
>
> **Cost:** Week 2 gets one small extra task, creating `:core:model`, about 30 minutes.

### Topic 3: Build types, flavors and variants

**The idea.** One codebase can produce several versions of the app.

- A **build type** says **how** the app is built. `debug` is for daily work: quick to build, and you can attach the debugger. `release` is for users: shrunk, optimised and signed.
- A **product flavor** says **which environment** the app is built for. We use three. **dev** talks to the server on your laptop. **staging** talks to a test server. **prod** (production) talks to the real server, with real users.
- A **variant** is one flavor plus one build type, for example `devDebug`. Gradle makes every combination unless you switch some off.

*Analogy:* the flavor is *which house*: practice, test or real. The build type is *how finished it is*: scaffolding still up (debug) or ready to move in (release).

**Why it matters.**

- You never want a test build touching real users' data, or a real build pointing at your laptop.
- You and your testers can keep every version on one phone and tell them apart.

**What teams usually do.**

- Give each flavor its own **application ID**, the app's unique ID on the phone and in the Play Store, usually by adding a suffix such as `.dev`. Android treats different IDs as different apps, which is what lets all three install side by side.
- Give each flavor its own name and icon colour, so you always know which one you opened.
- Put each flavor's server address in its build settings (`BuildConfig.BASE_URL`), not in the code.
- Switch off combinations that make no sense or are risky.

**Choices and trade-offs.**

- **How many flavors?** Two (dev and prod) is simpler. A third, staging, gives testers a safe test server to try the app on before real users see it (from Week 10). We use three.
- **Which variants to keep?** Every extra variant costs build time and is one more thing that can break. We switch off one.

**In Hisaab, and why.**

| | debug | release |
| --- | --- | --- |
| **dev** | `devDebug`: daily work | `devRelease`: try the shrunk app (Topic 5) against your laptop |
| **staging** | `stagingDebug`: debug against the test server | `stagingRelease`: for testers (Week 10) |
| **prod** | `prodDebug`: **switched off** | `prodRelease`: the Play Store build (Week 13) |

| | Dev | Staging | Prod |
| --- | --- | --- | --- |
| Application ID | `com.jeevandaka.hisab.dev` | `com.jeevandaka.hisab.staging` | `com.jeevandaka.hisab` |
| Name under the icon | Hisaab Dev | Hisaab Staging | Hisaab |
| Icon background | slate (grey-blue) | amber | indigo |
| Server address (`BASE_URL`) | `http://10.0.2.2:8080/`, which is how the emulator reaches your laptop. For a real phone, you can change it in your own `local.properties` file | `https://staging-api.example.com/` (a placeholder) | `https://api.example.com/` (a placeholder) |
| Plain, unencrypted HTTP | Allowed, because the server on your laptop has no certificate | Not allowed | Not allowed |

- `prodDebug` is off because no build that can be debugged should ever touch real users' data. Problems in production get investigated through Staging.
- The real web addresses wait for the final product name. Each one is a single line.
- Version numbers: `versionCode` 1 (the number Play uses to tell which build is newer) and `versionName` 0.1.0 (what users see). Automatic numbering arrives in Week 13.

### Topic 4: Three kinds of names, kept apart

**The idea.** An app has three kinds of names, and they don't have to match.

1. **The product name**: what users see under the icon and in the Play Store. Example: "Google Pay".
2. **The application ID**: the app's permanent unique ID. Example: `com.google.android.apps.nbu.paisa.user`. Once an app is on the Play Store, this can never change.
3. **The code names**: package names, module names, the repo name. Only developers see these.

**Why it matters.** The product name isn't final yet: "Toli" is the favourite and "Chukta" is the backup. If the name is typed in 200 places, a rename means hunting through every file and missing a few. If it lives in one place, a rename is one line.

**What teams usually do.**

- Pick a **codename**: an internal name that never changes, used for the application ID, the packages and the repo.
- Keep the product name in one place.
- Big apps work this way. Google Pay in India still ships under `…nbu.paisa.user`, left over from its old name, Tez. Facebook Messenger's ID is `com.facebook.orca`. Users only ever see an application ID in the Play Store web address.

**Choices and trade-offs.**

| Option | Good | Bad |
| --- | --- | --- |
| **Codename `hisab`** (recommended) | Already this project's name. It means "account, reckoning" in Hindi, so it still fits if the product becomes Toli or Chukta. It's spelled differently from "Hisaab", so a robot can tell the two apart | The Play Store web address will say `hisab` even if the product is called Toli |
| `hisaab` | Matches today's product name | Ties a permanent ID to a name we may drop, and the robot can no longer tell codename from product name |
| `toli` | Matches the likely final name | Decides the name before you have |
| Decide later | Nothing to decide now | Week 4's Google sign-in setup registers the application ID, so we need one soon |

**In Hisaab, and why.**

| Name | Value | Can it change later? |
| --- | --- | --- |
| Product name | "Hisaab" for now, typed **once** in `android/gradle.properties` as `brand.name=Hisaab` | Any time: one line |
| Repo | `github.com/jeevandaka/hisab` | Yes. GitHub redirects old links |
| Application ID | `com.jeevandaka.hisab`, plus `.dev` and `.staging` | Free until the first Play upload (Week 13), permanent after it |
| Kotlin packages | `com.jeevandaka.hisab…` | Possible, but it touches every file, so we never do it |
| Convention plugin IDs | `hisab.android.application` and the others | Internal only |
| Class names | No name at all: `AppTheme`, `MainApplication`, `AppIcons` | Never needs to |
| Later: Firebase and Google Cloud IDs (Week 10) | `hisab-dev`, `hisab-prod` | Permanent once created |
| Later: backend packages and settings (Week 2) | `com.jeevandaka.hisab`, `hisab.*` | Internal only |

**How the product name stays in one place.** We call this the **brand seam**: the one joint where the brand meets the code.

1. **One line.** `android/gradle.properties` says `brand.name=Hisaab`.
2. **Gradle makes two text resources from it.** `app_name` is the name under the icon, one per flavor ("Hisaab Dev", "Hisaab Staging", "Hisaab"). `brand_name` is for text inside the app.
3. **Sentences leave a blank for the name.** A sentence that mentions the product never types it. Example: `<string name="settle_no_holding">%1$s never holds your money.</string>`. The `%1$s` is the blank, and a small helper, `brandString(...)`, fills it in with the name.
4. **Brand things sit together** in one folder, `core/designsystem/brand/`: the accent colours (`BrandPalette`) and `BrandMark` (the ₹ tile plus the name). The launcher icon lives in the app module, with a different background colour per flavor.
5. **A robot checks it.** A CI check, the **brand guard**, fails the build if "Hisaab", in any mix of capital and small letters, appears anywhere under `android/` except `gradle.properties`.

The brand guard works only because the codename (`hisab`) and the product name (`Hisaab`) are spelled differently.

```mermaid
sequenceDiagram
  autonumber
  participant P as gradle.properties (one line)
  participant A as app build file
  participant D as design system build file
  participant R as Gradle builds the resources
  participant L as Phone home screen
  participant B as BrandMark on screen
  P->>A: brand.name = "Hisaab"
  A->>R: app_name = "Hisaab Dev" (dev version)
  P->>D: brand.name = "Hisaab"
  D->>R: brand_name = "Hisaab"
  R->>L: the label under the icon
  Note over L: shows "Hisaab Dev"
  R->>B: R.string.brand_name
  Note over B: shows "Hisaab" inside the app
```

**How to read it:** follow the numbers from top to bottom. The one line in `gradle.properties` flows through two build files. Gradle turns it into text, and the same name appears under the icon on your home screen and inside the app.

> **Handoff fix 4: names.**
>
> The Claude Code project is called "hisab", but the docs used "hisaab" for the repo and `com.<you>.hisaab` for the application ID.
>
> **Decided once, waiting for your OK:** the codename `hisab` for every ID, and the product name only in `brand.name`.
>
> The last cheap moment to change the application ID is before the first Play upload in Week 13. Until then, a change costs one Gradle line, plus registering the Google sign-in and Firebase apps again: about an hour.

### Topic 5: Shrinking (R8) and signing

**The idea.**

- **R8** is a tool that runs on release builds. It removes code and resources the app never uses, optimises what's left, and shortens names. The app gets smaller, faster, and harder to copy.
- **Signing** puts your digital signature on the app file, using a secret **key**. Android installs only signed apps, and an update must carry the same signature as the app already on the phone.

*Analogy:* signing is a wax seal on a letter. It proves the update really came from you.

**Why it matters.**

- R8 can break things. It may remove code that is reached in a hidden way, for example by **reflection** (code that finds a class by its name while the app runs). If R8 is turned on late, months of these problems show up at once.
- If you lose the release key, you can't update your app the normal way. If it leaks, someone else can sign fake updates. That's why the key never goes into the repo.

**What teams usually do.**

- Turn on R8 for release builds early, and build a release version in CI on every PR, so R8 problems show up one at a time.
- Keep the real key out of Git, in a password manager and in CI's secret storage.
- Use **Play App Signing**: Google keeps the final key, and you upload with a separate "upload key", which can be replaced if you lose it.

**Choices and trade-offs.**

- **R8 now or later?** Now costs a little on every PR (CI also builds the slower release version). Later means one big, painful hunt.
- **What signs release builds before Week 13?** The real key arrives with the Play setup in Week 13. Until then, release builds still need *some* signature, or they won't install.

**In Hisaab, and why.**

- R8 and resource shrinking are on for release builds from step 3, using `proguard-android-optimize.txt` (the only default rules file AGP 9 accepts).
- CI builds `prodRelease` on every PR, which proves R8 still works.
- Until Week 13, release builds are signed with the **debug key**, a throwaway key Android Studio makes for you. You can install all three apps now. Play rejects debug-signed uploads, so nothing can reach users by accident. **Trade-off:** when the real key arrives, you uninstall the release builds once and install them again.

### Topic 6: Dependency injection and Hilt

**The idea.** Most classes need other objects to do their job. A screen's ViewModel needs a repository, and a repository needs a database. **Dependency injection** (DI) means a class *receives* what it needs instead of *creating* it. **Hilt** is Google's DI library for Android. It builds the objects and hands them to whoever asks.

*Analogy:* a restaurant kitchen. The cook doesn't grow tomatoes; a supplier delivers them. Hilt is the supplier.

**Why it matters.**

- In tests, you can hand a class a fake instead of the real thing, such as a fake server, so tests run fast and offline.
- Shared objects, such as one HTTP client for the whole app, are built once and reused.
- Library modules can't see the app module's build settings (`BuildConfig`). DI is the clean way to pass those values down.

**What teams usually do.**

- Put `@HiltAndroidApp` on the `Application` class. This creates the app-wide container (the supplier's warehouse).
- Put `@AndroidEntryPoint` on an Activity so it can receive objects.
- Write a `@Module` with `@Provides` functions to tell Hilt how to build things it can't build on its own.
- Set up DI early, before many classes depend on each other.

**Choices and trade-offs.**

| Option | Good | Bad |
| --- | --- | --- |
| **Hilt** | Google's recommended DI library for Android. It checks the wiring while the app builds, so a mistake fails the build instead of crashing the app | More setup and annotations, and a slightly slower build |
| Koin | Simple, plain Kotlin | By default, a wiring mistake shows up when the app runs, not when it builds |
| By hand (pass objects yourself) | No library at all | Gets messy as the app grows |

**In Hisaab, and why.**

- Hilt, with one small, real job this week: it hands `BuildInfo` (flavor, application ID, version, server address) to `MainActivity`, and the catalog screen shows it.
- **Why now:** the wiring is proven before sign-in needs it in Week 4. It's also how the server address will reach the network module in Week 4.

### Topic 7: The design system

**The idea.** A **design system** is a shared kit of visual decisions and building blocks. It has two layers:

- **Tokens:** named design values, such as colours ("accent", "ink"), text styles ("Title", "Body"), spacing (4, 8, 16 dp), corner shapes and animation timings. A screen says "use the accent colour", never "use `#4F46E5`".
- **Components:** reusable pieces built from tokens, such as buttons, cards, chips and amount text.

In **Jetpack Compose**, the theme shares its tokens with every composable below it through **CompositionLocals**: values any composable can read without them being passed down as parameters.

*Analogy:* a paint shop's colour card. The painter asks for "Ocean Blue" by name. If the shop changes the mix, every wall painted "Ocean Blue" changes with it.

**Why it matters.**

- Every screen looks consistent without extra effort.
- A colour or font changes in one place. That's exactly what a future rebrand needs.
- Dark mode becomes "swap the set of tokens", not "fix every screen".

**What teams usually do.**

- Build on **Material 3**, Google's design system for Android, and add their own tokens on top.
- Name colours by **role** (what the colour is for), not by look: "accent", not "indigo".
- Give each component a **preview** (`@Preview`, drawn by Android Studio without running the app) in light and dark, plus a catalog screen that shows them all.
- Decide on icons and fonts once, early.

**Choices and trade-offs.**

- **Follow the wallpaper?** Android 12 and newer has **dynamic colour**: an app can take its colours from your wallpaper. **We turn it off.** Indigo is the brand, money colours must mean the same thing on every phone, and screenshots stay the same. Trade-off: the app doesn't match the wallpaper.
- **Which font?** The phone's own font, or one bundled with the app. **We bundle Inter** (version 4, the variable font). I checked: it has the ₹ sign and **tabular figures** (every digit the same width, so amounts line up in columns). Trade-off: the app grows by 877 KB, and Inter has no Hindi letters, so Hindi text (Week 25) falls back to the phone's font.
- **How do tokens reach composables?** As parameters through every function, or through CompositionLocals. **We use CompositionLocals**, the `staticCompositionLocalOf` kind, which is the cheapest to read. Theme values rarely change (light to dark), and when they do, everything below should redraw anyway.
- **Which icons?** See Handoff fix 3 below.

**In Hisaab, and why.**

- **Colours come in three layers:**
  1. `BrandPalette`: the raw indigo shades. Changing the accent means editing this one file.
  2. `AppColors`: what each colour is for (ground, surface, ink, muted, accent, outline and so on). One set for light, one for dark.
  3. A mapping from `AppColors` into Material's colour slots, its `ColorScheme`, so Material's own components (text fields, switches) match ours.
- **Money colours** (`MoneyColors`: owed, owe, pending) live **outside** Material on purpose. Nothing in Material, and no wallpaper, can repaint "you owe".
- **Type:** Inter in six styles (Display, Title, Heading, Body, Label, Caption), plus amount styles with tabular figures.
- **Shapes:** 12 dp corners (inputs, tiles), 20 dp (cards), and fully round (buttons, chips).
- **Spacing:** 4, 8, 12, 16, 20, 24 and 32 dp.
- **Motion:** set durations from 100 to 600 ms, one standard easing curve and one soft spring.
- Everything is read through one object: `AppTheme.colors`, `AppTheme.money`, `AppTheme.type` and so on.

> **Handoff fix 3: icons.**
>
> The spec says Material Symbols Rounded, while the canvas used thin 2 px line icons as stand-ins.
>
> **Recommendation: Material Symbols Rounded** (weight 400, 24 dp), downloaded as XML files **only for the icons we use**, behind one `AppIcons` object.
>
> - **Why:** they match Material's built-in icons (back arrows, date pickers), they are free to use (Apache 2.0 licence), they cover our categories (food, travel, rent), and at weight 400 their lines are close to the canvas's. Android's docs now say the old `material-icons-extended` library is no longer maintained and slows builds, and they recommend downloading the XML instead.
> - **Trade-off:** each new icon is a small manual step (download one file, add one line to `AppIcons`), and the icons look a little different from the canvas stand-ins.
> - **Seam:** if a rebrand picks a new icon style, only the icon files and `AppIcons` change.

### Topic 8: Accessibility

**The idea.** **Accessibility** (often shortened to **a11y**) means everyone can use the app, including people with low vision, colour blindness or shaky hands, and people who use **TalkBack**, Android's screen reader, which reads the screen aloud.

**Why it matters.**

- About 1 in 12 men has some colour blindness. "Red means you owe" fails them unless there are words too.
- Play's pre-launch report flags accessibility problems, and interviewers ask about accessibility.
- It's cheap when built into the components on day one, and expensive to add to 30 screens later.

**What teams usually do.**

- **Touch targets** of at least 48 × 48 dp, even when the thing looks smaller.
- **Enough contrast** between text and its background: at least 4.5:1, or 3:1 for large text. The ratio runs from 1:1 (same colour, invisible) to 21:1 (black on white). This rule comes from **WCAG**, the common accessibility standard.
- **Never colour alone.** Always add words or an icon.
- Respect the phone's **font size** setting (text sizes in `sp`) and its **"Remove animations"** setting.
- Give TalkBack good descriptions: "13200 rupees", not "rupee sign one three comma two zero zero". (Plain digits on purpose: every voice reads them right, while some read "1,00,000" digit by digit.)

**Choices and trade-offs.**

- **Enforce the rules in the components (once) or on each screen (every time)?** In the components: every screen gets them for free, and a test can check them. We do this.
- **Check by hand or by test?** Hand checks are slow and get skipped. Tests run on every PR. We use both: tests for touch size and contrast, and a short checklist on your phone.

**In Hisaab, and why.**

- Every clickable component has a 48 × 48 dp touch area. A chip can *look* 36 dp tall, because `Modifier.minimumInteractiveComponentSize()` pads its touch area to 48. A test checks every clickable component.
- `ContrastTest` checks every text and background pair, in light and dark. This makes an accent change safe: change the colour, run the test.
- `BalanceLabel` always shows words as well as colour ("you owe ₹400"), and the caller can't pass a colour at all.
- `AppMotion.reduceMotion` is true when "Remove animations" is on. Compose's own animations already follow that setting. Effects that would look broken when frozen, such as a count-up or a celebration, show their end state instead.

> **Handoff fix 2: touch targets.**
>
> The design board said 44 px, while the spec and Material say 48 dp. **We use 48 dp.** `tokens.md` already says 48; the 44 px note on the canvas is an old snapshot.

### Topic 9: CI, the robot reviewer

**The idea.** **Continuous integration** (CI) means a computer automatically builds and checks every change. We use **GitHub Actions**. A file in the repo, `.github/workflows/android.yml`, lists the steps (this list is called a **workflow**), and GitHub runs them on its own machines for every PR.

*Analogy:* airport security. Every bag goes through the scanner, every time, no matter who packed it.

**Why it matters.**

- People forget to run the tests. Robots don't.
- "It works on my machine" stops mattering, because the check runs on a clean machine.
- With branch protection, a PR with failing checks can't merge.

**What teams usually do.**

- On every PR, run: a formatting check, then **lint** (a tool that reads code without running it and flags likely mistakes), then unit tests, then build the app.
- Add CI **before** the real code, so every later change is checked.
- Cache downloads so each run stays fast.
- Save the reports when something fails, so you can see why.

**Choices and trade-offs.**

- **How many checks?** More checks catch more problems but take longer. We start with the essentials and add more in Week 12.
- **Formatting: ktlint, run by Spotless.** Spotless is a tool that runs formatters; ktlint holds the Kotlin style rules. The same Spotless will format the backend's Java code in Week 2.
- **detekt**, a deeper "code smell" checker: **not yet.** Its stable version (1.23.8, February 2025) is older than Kotlin 2.4, and version 2.0 is still an alpha (an early test version). ktlint, Android Lint and the Compose lint rules cover Week 1. We look again in Week 12.
- **The path-filter trap.** It's tempting to tell GitHub "run the Android workflow only when files in `android/` change". But if the whole workflow is skipped and its check is *required*, GitHub waits for it forever, and a docs-only PR can never merge. The fix: always start the workflow, and decide *inside* it whether to run the Android steps. A job skipped that way counts as passed.

**In Hisaab, and why.** `android.yml` runs on every PR and on every push to `main`:

1. Get the code, and set up JDK 21 and Gradle with caching.
2. Ask "did anything in `android/` change?" If not, skip the rest, which counts as passed.
3. Run the brand guard (Topic 4).
4. Run, in order: `spotlessCheck` (formatting), `lintDevDebug` (lint, including Slack's Compose lint rules), `testDevDebugUnitTest` (unit tests), `assembleDevDebug` (build Dev) and `assembleProdRelease` (build the shrunk Prod app, which proves R8 still works).
5. If something fails, upload the lint and test reports.

### Topic 10: Where the code gets built

**The idea.** To build an Android app, a computer needs three things: a **JDK** (the Java toolkit that Gradle runs on), the **Android SDK** (Android's libraries and build tools), and internet access to download libraries. Three places could build our app: **your laptop**, **GitHub Actions**, and **my cloud machine**, where I (Claude) work.

**Why it matters.** If I can't build, I can't try the code before showing it to you. Every mistake would only show up in CI, and each fix would take a full round trip.

**What teams usually do.** Developers build on their laptops, CI builds every PR on clean machines, and CI's result is the one that counts.

**Choices and trade-offs.**

| Option | Good | Bad |
| --- | --- | --- |
| **A separate cloud setup for this project** (recommended) | I can build and test before every push, and nothing depends on your laptop | Needs a one-time setup that you approve |
| Your laptop, through Remote Control | Uses your own tools | Your laptop must be on whenever I build |
| CI only | Nothing to set up | Slow: every small mistake costs a full CI run |

**What I found on 4 Dec.** My cloud machine has JDK 21 and Gradle, but **no Android SDK**. Its network also **blocks `dl.google.com`**, the address that serves the Android SDK and Google's libraries (`maven.google.com` sends its downloads there). So right now I can't download AGP, AndroidX or Compose at all. Maven Central, the main public library store, does work.

**In Hisaab, and why.**

1. A separate personal cloud environment, for example "hisab-android", that allows `dl.google.com` and `maven.google.com` and runs a setup script to install the Android SDK. **Not** your Default environment, because all your repos use that one. You'll see an approval prompt when I propose it on the first code day, and nothing changes without your OK.
2. **GitHub Actions stays the judge.** Every PR is built there anyway.
3. **Your phone runs the apps**, installed from Android Studio on your laptop.
4. Remote Control on your laptop stays the fallback.

> **Handoff fix 5: building Android in the cloud.**
>
> The handoff suggested two ways: add the JDK and the Android SDK to the project's cloud setup script, or run threads on your laptop through Remote Control. **We use a separate cloud environment for this project**, as above, and keep Remote Control as the fallback.

### Topic 11: minSdk, targetSdk and compileSdk

**The idea.** Three numbers in the build say which Android versions the app works with. Each Android version has an **API level**: Android 8.0 is API 26, and Android 17 is API 37.

- **`minSdk`** is the oldest Android version the app installs on. A lower number reaches more phones, but you must support more old behaviour.
- **`targetSdk`** is the Android version whose rules the app follows. Android keeps old apps working by giving them old behaviour until they raise this number.
- **`compileSdk`** is the version of Android's libraries we compile against. It decides which new features our code can use. It doesn't change how the app behaves.

**Why it matters.**

- `minSdk` decides who can install the app.
- Play requires a recent `targetSdk`: new apps and updates have needed 36 or higher since 31 Aug 2026.
- Libraries ask for a minimum `compileSdk`.

**What teams usually do.**

- `minSdk`: cover about 95 to 99% of phones in use.
- `targetSdk`: the newest stable version.
- `compileSdk`: the newest version, or whatever the libraries need.

**Choices and trade-offs.** `minSdk` 24 would reach about 0.4% more phones than 26. But with 26, the launcher icon can be **adaptive only** (a new logo is 3 files instead of 15 PNGs), and Java's date and time library (`java.time`) works with no extra setup.

**In Hisaab, and why.**

- `minSdk` **26** (Android 8.0): 99.0% of phones in use (October 2026 data).
- `targetSdk` **37** (Android 17): Play needs 36 or higher, and a new app should adopt the newest behaviour from the start, such as edge-to-edge screens and the predictive back gesture.
- `compileSdk` **37.1**: the November Compose libraries need it.

---

## Part 2: Build

Each step is one PR with one concern. Every PR comes with a walkthrough (what each file does, why this design, what was rejected) and green CI, and updates any doc it affects. You review each one before it merges.

| Step | PR title | What it does | What you'll see after it |
| --- | --- | --- | --- |
| 0 | Bootstrap (straight to `main`) | README, `.gitignore`, `CLAUDE.md` and today's `docs/` | The repo on GitHub with the plan in it. I show you the file list first |
| 1 | `docs: week 1 plan and decisions` | This doc; the Build Plan's module table fixed; `tokens.md` updated (dark money colours, icon choice); the handoff mismatches ticked off; `docs/adr/0001-codename-and-brand.md` (a one-page decision record); `docs/brand.md` (the rename checklist); `docs/learning-log.md`; the PR template | Your decisions recorded in the repo. Docs only |
| 2 | `build: android skeleton, version catalog and build-logic` | The Gradle wrapper; `libs.versions.toml`; the four convention plugins; empty `:app` and `:core:designsystem` modules that compile | The project builds, and an empty app installs |
| 3 | `build: dev, staging and prod flavors` | Flavors and application IDs; `brand.name` turned into `app_name` and `brand_name`; `BASE_URL`; plain HTTP in Dev only; `prodDebug` off; R8; temporary debug signing; launcher icon with a colour per flavor | Three icons on your phone: Hisaab Dev, Hisaab Staging and Hisaab |
| 4 | `ci: android workflow and formatting` | `android.yml`; Spotless with ktlint; the Compose lint rules; the brand guard; branch protection, if the repo allows it | A green tick (or a red cross) on every PR from now on |
| 5 | `feat: hilt and build info` | `MainApplication`, `MainActivity`, `BuildInfo` and its Hilt module; edge-to-edge | A plain screen that shows which version you opened and its server address |
| 6 | `feat(designsystem): tokens and theme` | `BrandPalette`, `AppColors` (light and dark), `MoneyColors`, the Material mapping, Inter and the type styles, shapes, spacing, motion, `AppIcons`, `AppTheme`; `ContrastTest` | The plain screen in our colours and font, in light and dark |
| 7 | `feat(designsystem): money components` | `InrFormatter` and its tests, `AmountText`, `BalanceLabel`, `StatusBadge` | Previews of "₹1,00,000", "you owe ₹400" and "Waiting to sync" |
| 8 | `feat(designsystem): controls and containers` | The three buttons, `ChoiceChip`, `SegmentedControl`, `SurfaceCard`, `Avatar`, `AvatarStack`, `IconTile`, `BrandMark`; `TouchTargetTest` | Previews of every control, in light and dark |
| 9 | `feat: design-system catalog` | The catalog screen, with a light and dark switch and the build info. It replaces step 5's plain screen | The whole design system on your phone |

**Why this order.** Each step stands on the one before it. The docs (step 1) come first, so the repo records the decisions before any code follows them. CI (step 4) arrives before any real code, so every later step is checked by it.

**The minimum, if the week goes badly:** steps 2, 3, 4 and 6 (skeleton, flavors, CI and theme). This is the Build Plan's "flavors + theme + CI". Step 5 is small and normally comes along. The components and the catalog (steps 7 to 9) can move to Week 3, where the first real screens need them anyway.

**The folders after this week:**

```
hisab/
├── README.md
├── CLAUDE.md
├── .github/
│   ├── pull_request_template.md
│   └── workflows/android.yml
├── docs/                          ← plan, spec, designs, week docs, decisions
└── android/
    ├── gradle.properties          ← brand.name=Hisaab (the only place the product name is typed)
    ├── settings.gradle.kts        ← includes build-logic, :app and :core:designsystem
    ├── gradle/libs.versions.toml  ← every version, once
    ├── build-logic/convention/    ← our four convention plugins
    ├── app/                       ← flavors, Hilt, MainActivity, catalog screen, launcher icon
    └── core/designsystem/         ← brand, theme, icons, components
```

### The one screen this week

The only screen is a developer tool: the **design-system catalog**. In Week 3 the real app takes over, and the catalog moves behind a Dev-only entry.

```
Design system                    [ System | Light | Dark ]   ← forces light or dark
──────────────────────────────────────────────────────────
BRAND     [₹] Hisaab        the accent shades ▇▇▇▇▇▇
COLOURS   ground · surface · ink · muted · …   (hex code + contrast)
MONEY     owed · owe · pending   (text, fill, bar)
TYPE      ₹13,200 · Goa Trip · Who owes whom · …
SPACE     4 · 8 · 12 · 16 · 20 · 24 · 32 dp, and the three corner shapes
BUTTONS   ( Settle up )  ( Paid in cash )  Remind
CHIPS     ( Food )  ( Travel )  ( Rent )
TABS      [ Equal | Exact | Percent ]
BALANCES  you owe ₹400 · you're owed ₹1,800 · ✓ settled up
STATUS    ◷ Waiting to sync
PEOPLE    (J)(R)(P)(A)
ICONS     every icon in AppIcons, and the icon tiles
CARD      a sample group card
MOTION    press-and-hold demo
BUILD     dev · com.jeevandaka.hisab.dev · 0.1.0-dev · http://10.0.2.2:8080/
```

On your phone's home screen: three icons, "Hisaab Dev" (slate), "Hisaab Staging" (amber) and "Hisaab" (indigo).

**Designs used:** `09-design-system.png` is the source for every token and component. `02-groups.png`, `03-group-detail.png` and their dark versions (`07`, `08`) show the components in use. `01-welcome.png` shows `BrandMark`.

**API contract changes: none.** Week 1 makes no calls to a server. The API contract file (`docs/api/openapi.yaml`) starts in Week 3.

---

## Part 3: Design

### 3.1 The modules

```mermaid
flowchart TB
  versions["libs.versions.toml<br/>every version, once"]
  logic["build-logic (included build)<br/>hisab.android.application, .library, .compose, .hilt"]
  props["gradle.properties<br/>brand.name = Hisaab"]

  subgraph week1["Week 1 modules"]
    app[":app<br/>plugins: application, compose, hilt<br/>flavors, Hilt, MainActivity, catalog"]
    ds[":core:designsystem<br/>plugins: library, compose<br/>brand, theme, icons, components"]
  end

  subgraph later["Added when first needed"]
    feature[":feature:* (Week 4 onwards)"]
    ui[":core:ui (Week 3)"]
    model[":core:model (Week 2)"]
  end

  versions --> logic
  logic -. configures .-> app
  logic -. configures .-> ds
  props -. "app_name, per flavor" .-> app
  props -. "brand_name" .-> ds
  app --> ds
  feature --> ui
  feature --> ds
  ui --> ds
  ui --> model
```

**How to read it:** each box is a module or a file. A solid arrow means "uses": `:app` uses `:core:designsystem`. A dotted arrow shows where the shared build settings and the product name flow in. The lower box shows modules that arrive in later weeks, so you can see where things are heading.

**The key rule:** the design system knows nothing about the app, or about expenses and groups. Its components take plain numbers (`Long` paise) and text. Components that know about an `Expense` or a `Group` will live in `:core:ui` (Week 3).

### 3.2 The components

Each one gets a preview in light and dark.

| Component | What it looks like | How you call it (a sketch) | Notes |
| --- | --- | --- | --- |
| `PrimaryButton` | Indigo pill with white text, 48 dp tall (52 dp in the large size) | `PrimaryButton(text, onClick, modifier, enabled, leadingIcon, size)` | Shrinks to 98% for 100 ms when pressed |
| `SecondaryButton` | Light pill with a thin outline, such as "Paid in cash" | Same as above | |
| `TertiaryButton` | Accent-coloured text with no box, such as "Remind" or "+ New group" | Same as above | |
| `SurfaceCard` | A flat card with 20 dp corners | `SurfaceCard(modifier, onClick = null, content)` | |
| `AmountText` | ₹ with Indian grouping (₹1,00,000) and tabular figures | `AmountText(paise: Long, style, color)` | TalkBack says "13200 rupees" |
| `BalanceLabel` | "you owe ₹400", "you're owed ₹2,350", "✓ settled up" | `BalanceLabel(paise: Long, layout)`, where layout is Inline or Stacked | Always words plus colour, and it picks both itself |
| `ChoiceChip` | A 36 dp pill. When selected: tinted fill and accent border | `ChoiceChip(label, selected, onClick, leadingIcon)` | 48 dp touch area |
| `SegmentedControl` | A pill-shaped track with a sliding thumb | `SegmentedControl(options, selectedIndex, onSelect)` | For Equal/Exact/Percent and Expenses/Balances. TalkBack says "Equal, selected, 1 of 3" |
| `StatusBadge` | An amber pill: "◷ Waiting to sync" | `StatusBadge(text, tone = Pending)` | Not clickable |
| `Avatar`, `AvatarStack` | Initials in coloured circles, overlapping in a stack | `Avatar(name, id)`, `AvatarStack(people, max = 4)` | The colour comes from the person's ID, so it's the same on every screen |
| `IconTile` | An icon in a tinted, rounded square | `IconTile(icon, tone)`, where tone is Accent or Neutral | For group and expense icons |
| `BrandMark` | The ₹ tile plus the product name | `BrandMark(size)` | Reads `brand_name`, so a rename changes it too |

### 3.3 Money on screen: why we write our own formatter

Amounts arrive as a `Long` number of **paise** (1 rupee = 100 paise), never as decimals. A `Double` can't store money exactly: in a `Double`, 0.1 + 0.2 isn't exactly 0.3. The `Money` class arrives in Week 2. This week, `InrFormatter` turns paise into text, only at the last moment, on screen:

- `₹13,200`, with no decimals when the paise part is zero, and `₹333.34` otherwise.
- Indian grouping: ₹1,00,000 (one lakh), not ₹100,000.
- A real minus sign for negative amounts: `−₹900`.

**Why not Java's built-in `NumberFormat`?** On a laptop's Java, where unit tests run, it supports only one group size, so a test would print ₹100,000 while the phone prints ₹1,00,000. A test must give the same answer as the phone, so we write our own small, fully tested function.

### 3.4 Dark mode: filling Material's colour slots

Material's ready-made components (text fields, switches, progress bars) use named colour slots, such as `primary`. We fill each slot from our tokens:

| Material slot | Light | Dark | Why |
| --- | --- | --- | --- |
| `primary` | `#4338CA` | `#A5B4FC` | Material uses `primary` for coloured *text*: text buttons, links, the cursor. Our accent `#4F46E5` on the dark background is only 2.7:1, too faint to read, so dark mode uses a light indigo |
| `primaryContainer` / `onPrimaryContainer` | `#E0E7FF` / `#3730A3` | `#2A2D5C` / `#C7D2FE` | Selected chips, icon tiles, the navigation highlight |
| `background` / `surface` | `#F5F6FA` / `#FFFFFF` | `#0D0F1A` / `#171A2B` | The page and the cards |
| `onSurface` / `onSurfaceVariant` | `#111827` / `#4B5563` | `#F3F4F6` / `#A1A7B8` | Main text and quieter text |
| `outlineVariant` | `#E5E7EB` | `#262B40` | Borders and dividers |
| `error` | Material's default | Material's default | The designs have no "danger" colour yet. Whatever we pick must look clearly different from the "you owe" colour |

- Our filled buttons don't use `primary`. `PrimaryButton` uses the accent (`#4F46E5` with white text) in both modes, exactly as the designs draw it.
- **New dark money colours**, added to `tokens.md` in step 1: pending text `#FCD34D` on `#3B2F14` (taken from the dark designs), owed fill `#15301F`, owe fill `#3A2414`, and bars `#22C55E` (owed) and `#F97316` (owe). All of them pass the contrast test.

### 3.5 LLD: how the design was reached

**LLD** (low-level design) means deciding the classes: what each one knows, what it does, and how they connect. We use the Build Plan's six steps, this time on the design system and the build.

#### Step 1: Write the use cases as plain sentences

What must the setup let someone do?

1. I install Dev, Staging and Prod on one phone and can tell them apart at a glance.
2. Each build knows its own server address.
3. A screen shows an amount like ₹13,200 that lines up with the amounts above and below it.
4. A screen says "you owe ₹900" in the owe colour, with words, in light and in dark mode.
5. A screen uses the brand's buttons, chips, tabs, badges and avatars, and each one is easy to tap.
6. With "Remove animations" on, nothing moves.
7. We rename the product by changing one line.
8. We change the accent colour in one file, and a test tells us whether text is still readable.
9. A PR that breaks the build, formatting, lint, tests or the brand rule can't merge.

#### Step 2: Nouns become classes, verbs become functions

Underline the nouns (things) and the verbs (actions) in the sentences above. Nouns are *candidates* for classes and verbs for functions. Not every noun becomes a class: some become a setting, some a parameter, and some disappear.

- **Nouns:** build, server address, amount, column, colour, words, light/dark, button, chip, tab, badge, avatar, animation, product name, accent, test, PR.
- **Verbs:** install, know, show, line up, say, tap, move, rename, change, check.

Now filter the nouns:

- "Dev, Staging, Prod" are **flavors**: Gradle settings, not Kotlin classes.
- "Server address" becomes `BuildInfo.baseUrl`, read from `BuildConfig` and handed out by Hilt.
- "Amount" stays a `Long` of paise this week (`Money` arrives in Week 2). Showing it as "₹13,200" is a function: `InrFormatter.format(paise)`.
- "Lines up" isn't a class. It's tabular figures in the amount text styles.
- "Colour" splits into three classes: `BrandPalette` (the raw indigo shades), `AppColors` (what each colour is for) and `MoneyColors` (owed, owe, pending).
- "You owe ₹900" splits in two: `BalanceStatus` (you owe, you're owed, or settled) and the `BalanceLabel` component that draws it.
- "Light/dark" is a parameter of `AppTheme`, which picks one set of `AppColors`.
- "Button, chip, tab, badge, avatar" are components: composable functions.
- "Remove animations" becomes `AppMotion.reduceMotion`.
- "Product name" becomes `brand.name`, which turns into the `app_name` and `brand_name` text resources.
- "A test tells us" becomes `ContrastTest`, built on one function, `contrastRatio(a, b)`.
- "Can't merge" becomes `android.yml` plus branch protection.

#### Step 3: For each class, what it knows and what it does

| Class | Knows (its data) | Does (its functions) | What kind of thing it is |
| --- | --- | --- | --- |
| `BrandPalette` | The indigo shades | Nothing | A Kotlin `object`: one shared set of fixed values |
| `AppColors` | About 16 colour roles | Nothing | Data that never changes once made: one light copy and one dark copy |
| `MoneyColors` | Owed, owe and pending, each with a text, fill and bar colour | Nothing | Data that never changes |
| `AppTypography` | Our six styles plus the amount styles | `toMaterial()` fills Material's 15 text slots | Data that never changes |
| `Spacing`, `AppShapes` | The spacing steps, the corner sizes | Nothing | Data that never changes |
| `AppMotion` | Durations, easing, spring, `reduceMotion` | Nothing | Data that never changes |
| `AppTheme` | The current set of tokens | Shares them with every composable below it | A composable plus an `object` you read tokens from |
| `InrFormatter` | Indian digit grouping | `format(paise)`, `spoken(paise)` | **Pure functions**: the same input always gives the same output, and nothing else changes |
| `BalanceStatus` | Nothing | `of(paise)` returns YouOwe, YouAreOwed or Settled | An enum plus a pure function |
| Components | Their parameters | Draw themselves from the tokens | Composable functions |
| `BuildInfo` | Flavor, application ID, version, server address | Nothing | Data, handed out by Hilt |

#### Step 4: How the classes connect

For every pair of classes, ask the Build Plan's four questions:

1. **Is-a or has-a?** "A car *is a* vehicle" points to inheritance. "A car *has an* engine" means one holds the other.
2. **How many?** One-to-one, one-to-many, or many-to-many.
3. **Can the part live without the whole?** If not, it's **composition**: delete the whole, and the part goes too.
4. **Who needs to know about whom?** Keep arrows one-way when you can.

| Pair | How they connect | Why |
| --- | --- | --- |
| `AppColors` → `BrandPalette` | Uses it: built from it | The accent lives in one place |
| `AppTheme` → `AppColors`, `MoneyColors`, `AppTypography`, … | Has them, and shares them through CompositionLocals | Any composable can read a token without it being passed down ten levels |
| `AppColors` → Material's `ColorScheme` | Copied into it, one way | Material's components match ours, and our tokens don't depend on Material |
| `MoneyColors` and `ColorScheme` | **No link, on purpose** | Nothing in Material, and no dynamic colour, can repaint "you owe" |
| `BalanceLabel` → `BalanceStatus`, `InrFormatter`, `MoneyColors` | Uses them | The words, the format and the colour each come from one place |
| `:app` → `:core:designsystem` | Depends on it | The design system knows nothing about the app. Feature modules (Week 3 onwards) will depend on it the same way |
| `:core:designsystem` → `:core:model` | **No link, on purpose** | Visual components take a plain `Long`. Components that know about `Expense` or `Group` go in `:core:ui` (Week 3) |
| `MainActivity` → `BuildInfo` | Handed over by Hilt | Library modules can't see the app's `BuildConfig`, so DI passes the values down |

#### Step 5: The rules, and where each one lives

A rule is safest in the one place that can't be skipped.

| Rule | Lives in | Why there |
| --- | --- | --- |
| The product name appears only in `brand.name` | The CI brand guard | A rename stays one line, and the robot catches what a reviewer would miss |
| Components never use raw colour codes | `AppColors`, plus review (Week 12 may add a lint rule) | One place to change any colour |
| Money colours never come from Material or the wallpaper | `MoneyColors`, kept separate | Their meaning stays fixed on every phone |
| Money always comes with words, never colour alone | `BalanceLabel`'s inputs: it takes paise, not a colour | A caller *can't* draw colour-only money |
| Amounts use tabular figures | The amount styles in `AppTypography`, used by `AmountText` | Columns of rupees line up |
| Money is turned into text only on screen, from `Long` paise | `InrFormatter` | No `Double` anywhere, and one format everywhere |
| Everything clickable is at least 48 × 48 dp | Each component, checked by `TouchTargetTest` | Comfortable for every finger |
| Text is at least 4.5:1 against its background | `ContrastTest` | Readable, and safe when the accent changes |
| Animations respect "Remove animations" | Compose (built in), plus `AppMotion.reduceMotion` | Accessibility |
| No debuggable build talks to production | `prodDebug` switched off in the build | Safety |
| Plain HTTP only in Dev | A network security setting that only Dev has | Security |

#### Step 6: Walk one real scenario through the design

"The Goa Trip card, in dark mode, shows that I owe ₹900." The card itself is built in Week 3, but every piece it uses is built this week.

```mermaid
sequenceDiagram
  autonumber
  participant Card as Group card (Week 3)
  participant BL as BalanceLabel
  participant BS as BalanceStatus
  participant F as InrFormatter
  participant T as AppTheme (dark)
  Card->>BL: BalanceLabel(paise = -90000, layout = Stacked)
  BL->>BS: of(-90000)
  BS-->>BL: YouOwe
  BL->>F: format(90000)
  F-->>BL: "₹900"
  BL->>T: money.owe.text
  T-->>BL: orange FB923C
  BL-->>Card: "you owe" above "₹900" (bold, tabular)
  Note over BL: TalkBack hears "you owe 900 rupees"
```

**How to read it:** time runs from top to bottom. Each vertical line is one part of the code. A solid arrow is a request ("please do this"), and a dashed arrow is the answer coming back.

1. The card passes −90000 paise (−₹900) to `BalanceLabel`. It does **not** pass a colour.
2. `BalanceStatus.of(-90000)` answers **YouOwe**.
3. `InrFormatter` turns 90000 into "₹900".
4. `BalanceLabel` asks the theme for the "owe" text colour, which is `#FB923C` (orange) in dark mode.
5. It draws "you owe" in the small Caption style above "₹900" in bold Body style with tabular figures. TalkBack says "you owe 900 rupees".

If a step feels awkward, change the design and walk it again. Two early drafts didn't survive this walk:

- **Draft 1: `BalanceLabel(text, color)`**, where the card picks the colour. Walking the scenario showed the problem: nothing stops a caller passing green for a debt, or a colour with no words. **Fix:** the label takes paise and picks the words and the colour itself.
- **Draft 2: money colours inside Material's `ColorScheme`**, with "owe" as Material's `error` and "owed" as `tertiary`. **Rejected:** Material uses `error` for form mistakes, so "you owe" would look like an error message, and dynamic colour could repaint it.

#### The final class diagram

```mermaid
classDiagram
  direction LR
  class BrandPalette {
    <<object>>
    indigo100 to indigo900
  }
  class AppColors {
    <<immutable>>
    ground
    surface
    ink
    muted
    accent
    onAccent
    accentText
    accentTint
    onAccentTint
    outline
    divider
  }
  class MaterialScheme["Material ColorScheme"]
  class MoneyColors {
    <<immutable>>
    owed
    owe
    pending
  }
  class StatusColors {
    text
    fill
    bar
  }
  class AppTypography {
    six named styles
    three amount styles
    toMaterial() Typography
  }
  class AppMotion {
    durations
    easing and spring
    reduceMotion
  }
  class AppTheme {
    <<object>>
    colors
    money
    type
    spacing
    shapes
    motion
  }
  class InrFormatter {
    <<object>>
    format(paise) String
    spoken(paise) String
  }
  class BalanceStatus {
    <<enumeration>>
    YouOwe
    YouAreOwed
    Settled
    of(paise) BalanceStatus
  }
  class AmountText {
    <<composable>>
  }
  class BalanceLabel {
    <<composable>>
  }
  class PrimaryButton {
    <<composable>>
  }

  AppColors ..> BrandPalette : built from
  AppColors ..> MaterialScheme : mapped to
  MoneyColors *-- StatusColors
  AppTheme o-- AppColors
  AppTheme o-- MoneyColors
  AppTheme o-- AppTypography
  AppTheme o-- AppMotion
  AmountText ..> InrFormatter
  AmountText ..> AppTheme
  BalanceLabel ..> BalanceStatus
  BalanceLabel ..> AmountText
  BalanceLabel ..> AppTheme
  PrimaryButton ..> AppTheme
```

**How to read it:** each box is a class, with its name on top and what it holds below. The tag in `<< >>` says what kind of thing it is: `object` is one shared instance, `immutable` is data that never changes, `composable` is a Compose function. A dotted arrow means "uses". A line with a hollow diamond means "holds": `AppTheme` holds `AppColors`. A filled diamond means "is made of": each money colour is made of a text, fill and bar colour (`StatusColors`). `MoneyColors` and Material's `ColorScheme` have no line between them, on purpose.

### 3.6 What happens when the app starts

```mermaid
sequenceDiagram
  autonumber
  participant OS as Android
  participant App as MainApplication
  participant H as Hilt container
  participant Act as MainActivity
  participant T as AppTheme
  participant S as CatalogScreen
  OS->>App: onCreate()
  Note over App,H: @HiltAndroidApp builds the container
  OS->>Act: onCreate()
  H->>Act: hands over BuildInfo (which version, server address)
  Act->>Act: enableEdgeToEdge()
  Act->>T: setContent with AppTheme (system dark mode or the catalog switch)
  T->>T: pick light or dark colours, check reduceMotion
  T->>S: share the tokens with everything below
  S->>T: read AppTheme.colors and AppTheme.money
  S-->>OS: first frame drawn
```

**How to read it:** follow the numbers. Android starts the app (1), and Hilt gets its container ready. Android then opens the screen (2), and Hilt hands it `BuildInfo` (3). The screen draws edge to edge (4) and wraps everything in `AppTheme` (5). The theme picks light or dark (6) and shares its tokens (7). The catalog reads them (8) and draws the first frame (9).

### 3.7 A pull request through CI

```mermaid
sequenceDiagram
  autonumber
  participant Dev as Claude or you
  participant GH as GitHub PR
  participant CI as android.yml
  Dev->>GH: push a branch, open a PR
  GH->>CI: pull_request event
  CI->>CI: did android/ change?
  alt android/ changed
    CI->>CI: brand guard
    CI->>CI: spotlessCheck, lintDevDebug
    CI->>CI: testDevDebugUnitTest
    CI->>CI: assembleDevDebug, assembleProdRelease (R8)
    CI-->>GH: pass or fail, with reports
  else docs only
    CI-->>GH: job skipped, which counts as passed
  end
  GH-->>Dev: merge allowed only with green CI and your review
```

**How to read it:** the box in the middle has two paths. If the PR changed anything under `android/`, the top path runs every check. If it only changed docs, the bottom path skips the checks, and GitHub counts that as passed (the path-filter trap from Topic 9, avoided). Either way, a merge needs green CI and your review.

---

## Part 4: Check

### The tests, in plain words

| Test | What it checks | Kind of test |
| --- | --- | --- |
| `InrFormatterTest` | Money turns into the right text: ₹0, ₹0.05, ₹100, ₹1,000, ₹1,00,000, ₹12,34,567.89 and −₹900. The smallest possible `Long` doesn't produce nonsense (its positive version doesn't fit in a `Long`, a classic trap). TalkBack text such as "1200 rupees" and "333 rupees 34 paise" | **Unit test**: small and fast, runs on the laptop's Java with no phone |
| `BalanceStatusTest` | +1 paisa means "you're owed", −1 means "you owe", 0 means "settled" | Unit test |
| `ContrastTest` | Every text colour is readable on its background, in light and dark: 4.5:1, or 3:1 for big text and money bars. It will flag one pair on day one: the light "owed" bar `#16A34A` on its grey track is 2.99:1, so I'll propose `#15803D` | Unit test |
| `TouchTargetTest` | Everything clickable is at least 48 × 48 dp to touch | Compose test on the laptop, using **Robolectric** (runs Android code without a phone) |
| `AmountTextSemanticsTest` | TalkBack says "13200 rupees", not "rupee sign 13 comma 200" | Compose test on the laptop |
| `ControlsSemanticsTest`, `AvatarTest` | TalkBack hears which tab or chip is selected ("1 of 3") and reads a stack of avatars as one phrase; initials and avatar colours come out right, even for an ID whose hash is negative | Compose test on the laptop, and unit tests |
| `CatalogScreenTest`, `ThemeChoiceTest`, `CatalogFormatTest` | The catalog opens and draws every component in light and dark; its switch forces dark and light; its hex codes, contrast ratios and type sizes are worked out from the real tokens, and a ratio is rounded down so a fail never shows as a pass | Compose test on the laptop, and unit tests |
| Android Lint, with the Compose lint rules | Common Compose mistakes, such as a missing `modifier` parameter or parameters in the wrong order | Code check in CI |
| Brand guard | "Hisaab" is typed only in `gradle.properties` | CI |
| R8 build | The shrunk Prod app still builds | CI |
| On your phone | Three apps side by side; light and dark; "Remove animations"; font size at 200%; TalkBack on amounts | A short checklist you do by hand |

Screenshot tests (Roborazzi) stay in Week 12, as planned.

### Done when

- [ ] Dev, Staging and Prod install side by side on your phone, and each shows its own name, icon colour and build info.
- [ ] The catalog shows every Week 1 component in light and dark, and matches `09-design-system.png`.
- [ ] CI is green on every Week 1 PR.
- [ ] A test commit with "Hisaab" typed into a Kotlin file turns CI red. (This proves the brand guard works.)
- [ ] **The rename drill:** set `brand.name=Toli`, rebuild, and watch all three app names and the `BrandMark` change. Then change it back.
- [ ] The contrast and touch-target tests pass.

### The three gates

Nothing merges until all three are done.

1. **Review.** Ask at least three questions or leave three comments on each PR.
2. **Change something yourself.** Pick one:
   - (a) Add a `danger` colour role (light and dark) and a "Couldn't sync" style for `StatusBadge`, and extend `ContrastTest` to cover it.
   - (b) I plant a bug in `InrFormatter`'s lakh grouping. You find it and fix it, starting from the failing test.
3. **Explain back.** Answer the five questions below in your own words in `docs/learning-log.md`. A shaky answer means we go over it again, not merge.

### Five explain-back questions

1. **Variants.** In your own words, what is a build type, what is a flavor and what is a variant? Which variants does our app have, why is `prodDebug` switched off, and what lets three versions sit side by side on one phone?
2. **Names.** Why do the application ID and packages say `hisab`, while users see a name that comes from one line in `gradle.properties`? If we rename to "Toli" next month, what exactly changes? What can never change after the first Play upload?
3. **Design system.** What are the three colour layers (palette, roles, Material mapping), and why have three? Why do money colours live outside Material, and why is dynamic colour off? How does a composable deep inside a screen get `AppTheme.money.owe` without it being passed down?
4. **Gradle.** What does a convention plugin give us that copy-pasting `android {}` blocks doesn't? What goes in the version catalog? Why is `build-logic` an included build and not `buildSrc`?
5. **Accessibility.** Name three accessibility rules our design system enforces on every screen. Explain how one of them works in code, for example a chip that looks 36 dp tall but has a 48 dp touch area.

---

## Part 5: Decide

### Your part this week (about 8 to 10 hours)

1. Read this doc and question anything (about 2 hours).
2. Answer the open decisions below.
3. Say "go". I then create the private repo `jeevandaka/hisab` and start with steps 0 and 1.
4. Approve the cloud environment prompt when it appears.
5. Add the new repo to this project (Project settings, then Resources).
6. Review the PRs (about 3 hours), make your Gate 2 change (1 to 2 hours), write the learning log (1 hour), and try the apps on your phone (1 hour).

### Open decisions

| # | Question | My recommendation | Why, in one line |
| --- | --- | --- | --- |
| 1 | Codename and application ID | **`hisab` and `com.jeevandaka.hisab`** | Permanent, fits any final name, and the brand guard can tell it apart from "Hisaab" |
| 2 | Indigo accent | **Keep it** | It's one file either way, and `ContrastTest` makes a later change safe |
| 3 | Repo visibility (I can only create it private) | **Make it public in Week 1** | Free branch protection and CI minutes, and recruiters can read the code. Secrets never go in Git anyway |
| 4 | Licence | **None ("all rights reserved")** | People can read the code but not reuse it. Pick MIT only if you want it to be open source |
| 5 | Gates and start date | **Gates as written, start Monday 7 Dec** | The plan's dates all assume a 7 Dec start |

### Everything decided, at a glance

| Topic | Decision |
| --- | --- |
| Repo | One monorepo, `github.com/jeevandaka/hisab`. After the first commit, every change is a PR |
| Modules this week | `:app`, `:core:designsystem` and `build-logic`. `:core:model` comes in Week 2 |
| Flavors | dev, staging and prod. `prodDebug` is switched off |
| Names | Codename `hisab` for every ID. The product name lives only in `brand.name`, guarded by CI |
| SDK levels | min 26, target 37, compile 37.1 |
| R8 | On for release builds from step 3 |
| Signing | Release builds use the debug key until Week 13 |
| Dependency injection | Hilt, whose first job is `BuildInfo` |
| Colours | Three layers. Money colours sit outside Material. Dynamic colour is off |
| Font | Inter 4, bundled with the app |
| Icons | Material Symbols Rounded, as XML, behind `AppIcons` |
| Touch targets | 48 dp |
| Formatting and lint | Spotless with ktlint, Android Lint and the Compose lint rules. detekt later |
| CI | `android.yml`, with the "did `android/` change?" check inside the workflow |
| Building in the cloud | A separate "hisab-android" environment (needs your approval). CI is the judge, and Remote Control is the fallback |

---

## Extras

### A. What a rename touches

**After Week 1:**

| Change | Where | Effort |
| --- | --- | --- |
| The name | `android/gradle.properties`, the `brand.name` line | One line |
| The logo, only if it changes | The launcher icon (3 files in `app/src/main/res`) and `BrandMark` | Small |
| The accent colour, only if it changes | `BrandPalette`, then run `ContrastTest` | One file |
| Docs | Find and replace "Hisaab" in `docs/` and `README.md` | Minutes |

**Later, as each piece arrives** (`docs/brand.md` keeps this list up to date):

| Week | What carries the name |
| --- | --- |
| 4 | The Google sign-in consent screen: the app name and logo users see when they sign in |
| 5 | Invite links: the web page, its domain and Android App Links |
| 10 | The server's domain (one `BASE_URL` line per flavor); Firebase display names (the IDs stay `hisab-*`); notification text |
| 13 | The Play listing (title, descriptions, screenshots, feature graphic), the privacy policy, the account deletion page and the developer name |
| Before launch | A trademark search (classes 9, 36 and 42, from the naming plan) |

**Never changes:** the application ID after the first Play upload, the packages and the class names. The repo name can change any time, because GitHub redirects old links.

### B. Future features: kept out of Week 1, with seams left

A **seam** is a planned joint where a future change can plug in without tearing anything apart.

| Future item | In Week 1 code? | The seam that keeps it easy | When it matters |
| --- | --- | --- | --- |
| The final product name | No | Codename IDs, `brand.name`, the brand guard and `docs/brand.md` | Before the Week 13 store listing |
| The accent colour (indigo is waiting for your OK) | No | One `BrandPalette` file plus `ContrastTest` | Any time |
| "Split right after paying": pay in your own UPI app, then split | No | Week 6's add-expense screen will accept a prefilled **draft** from any source, the same door AI quick add uses in Week 16. Also one deep-link router (Week 5) and one UPI intent builder (Week 7) | Designed in the Week 6 and Week 7 docs |
| Earning money from the app (later, if ever) | No | Week 14's feature-flag interface (Remote Config). Billing would be its own module behind an interface | After v1.0 |
| Company and legal | No | The application ID names no brand and no company. The Play developer account (personal, or an organisation with a D-U-N-S number) is chosen before Week 13, and an app can move between Play accounts and keep its application ID. Font and icon licences (OFL, Apache 2.0) are tracked for the Week 13 licences screen | Before Week 13 |
| Hindi (Week 25) | No | All visible text lives in `strings.xml` from day one, and `brand_name` is generated, so translators never see it | Week 25 |
| Shared Kotlin module (Week 25) | No | The design system doesn't depend on the domain, and `InrFormatter` is plain Kotlin | Week 25 |

### C. Versions (checked 4 Dec 2026; I check again on the first code day)

| Tool | Version | Note |
| --- | --- | --- |
| Android Studio | The latest stable | It must support AGP 9.5 |
| Android Gradle Plugin | 9.5.x | The latest stable line (October 2026). 9.6 is still a preview |
| Gradle | 9.9.3 | The latest. AGP 9.5 needs 9.6.0 or newer |
| JDK | 21 (Temurin) | Runs Gradle (AGP needs 17 or newer). Android code compiles to Java 17 bytecode |
| Kotlin | 2.4.21 | 2.5.0 came out this week. We move after its first patch release |
| KSP | 2.3.15 | Since 2.3, KSP no longer has to match the Kotlin version |
| Hilt (Dagger) | 2.61 | Supports AGP 9 since 2.58 |
| Compose BOM | 2026.11.01 | Compose 1.13 and Material 3 1.5.0. Needs Kotlin 2.2 or newer and `compileSdk` 37.1 |
| SDK levels | min 26, target 37, compile 37.1 | See Topic 11 |
| Spotless / ktlint | 8.12.0 / 1.8.0 | |
| Compose lint rules (Slack) | 1.6.1 | |
| Robolectric | 4.18.1 | For Compose tests on the laptop |
| Inter | 4.001, variable font | SIL Open Font License 1.1 |
| Material Symbols Rounded | Downloaded one icon at a time | Apache License 2.0 |

**AGP 9 changes we'll meet:** Kotlin support is built in (no separate `kotlin-android` plugin); generated text resources (`resValues`) are off by default, so we turn them on only in `:app` and `:core:designsystem`; and `proguard-android-optimize.txt` is the only default R8 rules file it accepts.

### D. Risks

| Risk | What we do |
| --- | --- |
| AGP 9, its built-in Kotlin, KSP and Hilt don't work together on day one | Dagger 2.58 and newer support AGP 9, and KSP 2.3 is no longer tied to the Kotlin version. Fallback: use the Kotlin version built into AGP 9.5 (2.2.10), which the Compose BOM still accepts |
| AGP 9.5 is tested up to API 37, while the Compose BOM wants `compileSdk` 37.1 | Try 37.1 first. If AGP refuses, use the previous Compose BOM until AGP catches up |
| Cloud threads can't build Android until the new environment is approved | CI builds every PR anyway, and Remote Control on your laptop is the fallback |
| Branch protection isn't free for a private repo | Make the repo public, or follow "PR plus green CI" by habit until then |
| The week is big | The minimum is defined (Part 2), and its steps come early |

---

## Glossary

| Word | Meaning |
| --- | --- |
| **AAB** (Android App Bundle) | The file you upload to the Play Store. Play turns it into a small APK for each phone |
| **Accessibility** (a11y) | Making the app usable by everyone, including people with low vision, colour blindness or shaky hands. "a11y" is "a", then 11 letters, then "y" |
| **Adaptive icon** | A launcher icon made of a front and a back layer, which each phone can cut into its own shape (circle, rounded square). Available from Android 8.0 |
| **ADR** (architecture decision record) | A one-page note that records one decision: the options, the choice and why |
| **AGP** (Android Gradle Plugin) | The plugin that teaches Gradle how to build Android apps |
| **Alpha** | An early test version of a tool. It may change or break |
| **API level** | The number of an Android version. Android 8.0 is API 26, and Android 17 is API 37 |
| **APK** | The app file you install on a phone |
| **Application ID** | The app's unique, permanent ID on the phone and in the Play Store, such as `com.jeevandaka.hisab` |
| **Brand guard** | Our CI check that fails if the product name is typed anywhere except `gradle.properties` |
| **Brand seam** | The one place where the product name and brand colours meet the code, so a rename touches only that place |
| **Branch** | Your own line of work in Git, kept apart from `main` until it's merged |
| **Branch protection** | A GitHub setting that blocks merges into `main` unless the rules are met (a PR, green checks) |
| **Build type** | *How* the app is built: `debug` for daily work, `release` for users |
| **`BuildConfig`** | A class Gradle writes for you, holding build settings (such as the server address) that the code can read |
| **`buildSrc`** | A special folder for shared build code. Simpler than an included build, but any change in it makes the whole build out of date |
| **CI** (continuous integration) | A robot that builds and checks every change automatically |
| **Codename** | A permanent internal name, separate from the product name. Ours is `hisab` |
| **Commit** | One saved change in Git, with a message saying what changed and why |
| **`compileSdk`** | The Android version whose libraries we compile against |
| **Component** | A reusable piece of UI, such as a button or a card, built from tokens |
| **Composable** | A Kotlin function marked `@Composable` that draws UI in Jetpack Compose |
| **Composition** (in LLD) | A "part of" link where the part can't live without the whole |
| **CompositionLocal** | A Compose way to share a value with every composable below, without passing it as a parameter |
| **Contrast ratio** | How strongly a text colour stands out from its background, from 1:1 (the same colour) to 21:1 (black on white) |
| **Convention plugin** | A small Gradle plugin we write ourselves, holding settings many modules share |
| **Conventional Commits** | A habit for commit and PR titles: a type first, such as `feat:`, `fix:` or `docs:` |
| **Debug key** | A throwaway signing key Android Studio makes on each laptop. Fine for testing; Play rejects it |
| **Dependency injection** (DI) | A class receives the objects it needs instead of creating them itself |
| **Design system** | A shared kit of design values (tokens) and building blocks (components) |
| **detekt** | A tool that finds "code smells" in Kotlin. We add it once its version 2.0 is stable |
| **dp** | Density-independent pixel: a size unit that looks the same on every screen |
| **Dynamic colour** | An Android 12+ feature where apps take their colours from the wallpaper. Off in Hisaab |
| **Edge-to-edge** | The app draws behind the status bar and the navigation bar, using the whole screen |
| **Flavor** (product flavor) | *Which environment* the app is built for: dev, staging or prod |
| **Git** | A tool that records every change to your files, so you can see the history and undo |
| **GitHub** | The website that keeps our repo online |
| **GitHub Actions** | GitHub's built-in CI, which runs our workflow on its machines |
| **Gradle** | The build tool that turns code and resources into an app |
| **Hilt** | Google's dependency injection library for Android |
| **Included build** | A small, separate Gradle project that our build uses, compiled and cached on its own. Our `build-logic` is one |
| **JDK** (Java Development Kit) | The Java toolkit. Gradle runs on it |
| **ktlint** | The set of Kotlin formatting rules we follow |
| **Lint** | A tool that reads code without running it and flags likely mistakes |
| **LLD** (low-level design) | Deciding the classes: what each knows and does, and how they connect |
| **`local.properties`** | A file on your own laptop, ignored by Git, for settings only you need |
| **`main`** | The main branch: the copy of the code that should always work |
| **Material 3** | Google's design system for Android, with ready-made components |
| **Maven Central** | The main public store of Java and Kotlin libraries |
| **`minSdk`** | The oldest Android version the app installs on |
| **Module** | A part of the app with its own build file, built separately, such as `:core:designsystem` |
| **Monorepo** | One repo that holds several projects. Ours holds Android, backend and docs |
| **Paise** | One hundredth of a rupee. We store all money as a whole number of paise, in a `Long` |
| **Predictive back** | Android's back gesture that shows a preview of where "back" will take you |
| **Preview** (`@Preview`) | A Compose function Android Studio draws without running the app |
| **Pull request** (PR) | A request to merge a branch into `main`, where it gets reviewed and checked first |
| **Pure function** | A function whose result depends only on its inputs, and which changes nothing else |
| **R8** | The tool that shrinks, optimises and scrambles names in release builds |
| **Reflection** | Code that finds and uses classes by their name while the app runs. R8 can't see this, so it may remove code that's still needed |
| **Repo** (repository) | A project folder with its full Git history |
| **Robolectric** | A library that runs Android and Compose tests on the laptop's Java, without a phone or emulator |
| **SDK** (Android SDK) | Android's libraries and build tools, needed to build an app |
| **Seam** | A planned joint where a future change plugs in without tearing things apart |
| **Signing** | Stamping the app with your key, so Android can trust that updates come from you |
| **sp** | Like dp, but for text. It also grows with the phone's font size setting |
| **Spotless** | A tool that runs code formatters such as ktlint, to check or fix formatting |
| **Staging** | A test copy of the whole system, where testers try changes before real users see them |
| **Tabular figures** | Digits that all have the same width, so numbers line up in columns |
| **TalkBack** | Android's screen reader, which reads the screen aloud |
| **`targetSdk`** | The Android version whose rules and behaviour the app follows |
| **Token** | A named design value, such as the "accent" colour or the "Body" text style |
| **Touch target** | The area you can tap, which can be bigger than what's drawn |
| **Unit test** | A small, fast test of one piece of code, run on the laptop's Java |
| **Variant** | One flavor plus one build type, such as `devDebug` |
| **Version catalog** | `libs.versions.toml`: the one list of every library and its version |
| **WCAG** | The Web Content Accessibility Guidelines, the common standard for contrast and other accessibility rules |
| **Workflow** | A GitHub Actions file that lists the CI steps |

## Sources

- [AGP 9.5.0 release notes (October 2026)](https://developer.android.com/r/tools/api-level-support) and [AGP 9.6 preview notes](https://developer.android.com/build/releases/agp-9-6-0-release-notes)
- [AGP 9.0 release notes](https://developer.android.com/build/releases/agp-9-0-0-release-notes) and [Migrate to built-in Kotlin](https://developer.android.com/build/migrate-to-built-in-kotlin)
- [Jetpack Compose November 2026 release](https://developer.android.com/blog/posts/jetpack-compose-november-2026-release)
- [Material icons in Compose](https://developer.android.com/jetpack/compose/graphics/images/material)
- [Play target API level requirements](https://developer.android.com/google/play/requirements/target-sdk)
- [Android version distribution, October 2026](https://composables.com/android-distribution-chart)
- [Hilt and AGP 9 (Dagger issue 4944)](https://github.com/google/dagger/issues/4944)
- [GitHub: about protected branches](https://docs.github.com/en/enterprise-cloud@latest/repositories/configuring-branches-and-merges-in-your-repository/managing-protected-branches/about-protected-branches) and [troubleshooting required status checks](https://docs.github.com/en/pull-requests/how-tos/merge-and-close-pull-requests/troubleshooting-required-status-checks)
- [Android animations and reduced motion](https://dev.to/eevajonnapanula/android-animations-and-reduced-motion-2em2)
- [Inter in the Google Fonts repository](https://github.com/google/fonts/tree/main/ofl/inter)
- Latest versions read from Maven Central and [services.gradle.org](https://services.gradle.org/versions/current) on 4 Dec 2026
