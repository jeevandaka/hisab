# hisab

The code for **Hisaab** (a working name), an Android app that splits group expenses, keeps exact balances and suggests the fewest payments to settle up. It is built week by week as a portfolio project: an Android app (Kotlin, Jetpack Compose), a Spring Boot backend, and AI features later.

`hisab` is the project's permanent codename: the repo, the app ID and the code packages use it. The name people see in the app may change before launch, so it is kept in one place.

## Status

Week 1 (6 to 15 Dec 2026), done: the repo, the Android project, the design system and the automatic checks. The plan: [`docs/weeks/week-01.md`](docs/weeks/week-01.md).

Week 2 (from 16 Dec 2026): the backend skeleton (Spring Boot, PostgreSQL, health checks, one shape for errors) and the money rules (`Money` and the three ways to split a bill). The plan: [`docs/weeks/week-02.md`](docs/weeks/week-02.md).

The backend lives in its own repo, [`hisab-backend`](https://github.com/jeevandaka/hisab-backend), from Week 2. This repo holds the Android app and every doc, backend weeks included ([ADR 0002](docs/adr/0002-separate-repos.md)).

## Where things are

| Path | What |
| --- | --- |
| `CLAUDE.md` | How we work: the weekly loop, the rules and where things are |
| `docs/plan/build-plan.md` | The roadmap, the architecture and the 26-week plan |
| `docs/spec/product-spec.md` | What the app does: features, screens and journeys |
| `docs/design/` | The screen designs and the design tokens |
| `docs/weeks/` | One plan per week, written before the code |
| `docs/brand.md` | Where the product name lives, and what a rename touches |
| `docs/adr/` | One-page records of the big decisions |
| `docs/HANDOFF.md` | How the plan was made, and the decisions behind it |
| `docs/learning-log.md` | Explain-back answers, and notes from each week's tasks |
| [`hisab-backend`](https://github.com/jeevandaka/hisab-backend) | The Spring Boot backend, in its own repo |

## Run the app on your phone

The app comes in three versions that install side by side: **Hisaab Dev**, **Hisaab Staging** and **Hisaab**. Each is a separate app on the phone, with its own icon colour (slate, amber, indigo).

**You need:**

- Android Studio, the latest stable version. It brings the Android SDK and a JDK. If the first sync says the Android Gradle Plugin is too new, update Android Studio.
- An Android phone with Android 8.0 or newer, and a USB cable.

**Steps:**

1. **Get the code.** In Android Studio choose **File → New → Project from Version Control** and paste `https://github.com/jeevandaka/hisab.git`. Or run `git clone https://github.com/jeevandaka/hisab.git`.
2. **Open the `android/` folder**, not the repo's top folder: **File → Open**, then pick `hisab/android`. Wait for the Gradle sync to finish. The first sync downloads a lot and can take several minutes. If Android Studio offers to install missing SDK packages (such as SDK Platform 37.1), accept.
3. **Turn on USB debugging on your phone.** Open **Settings → About phone** and tap **Build number** seven times. Then open **Settings → System → Developer options** and turn on **USB debugging**. Connect the phone, and tap **Allow** when it asks about this computer.
4. **Pick a version to install.** Open **View → Tool Windows → Build Variants** and set `:app` to one of: `devDebug` (daily work), `devRelease`, `stagingDebug`, `stagingRelease` or `prodRelease`. There is no `prodDebug`, on purpose.
5. **Run it.** Pick your phone in the device list at the top, and press **Run** (the green ▶ button).
6. **Install another version** by picking another variant and pressing **Run** again. It appears as a separate app next to the first.

**From the command line instead** (in the `android/` folder; on Windows use `gradlew.bat`):

```
./gradlew installDevDebug        # Hisaab Dev
./gradlew installStagingRelease  # Hisaab Staging
./gradlew installProdRelease     # Hisaab
```

The command line needs JDK 17 or newer (Android Studio's own JDK works) and the SDK location in `android/local.properties`. Android Studio writes that file the first time it opens the project.

**Or install the copy that GitHub built.** Every green run of the `android` check keeps the Dev app for 7 days. Open the run (from the repo's **Actions** tab, or a pull request's **Checks** tab), go to its **Summary** page, download `hisab-dev-debug-apk` under **Artifacts**, unzip it, and copy the `.apk` to your phone. Opening it there asks you to allow installs from that app (for example Files) once.

**If something goes wrong:**

- *"SDK location not found":* open the project once in Android Studio, or create `android/local.properties` with one line: `sdk.dir=` followed by your SDK folder.
- *`INSTALL_FAILED_UPDATE_INCOMPATIBLE`:* an older copy of that app was signed with a different key. Uninstall it from the phone, then install again.
- *The phone doesn't show up:* unplug and plug it in again, and check that the phone asked you to allow USB debugging.

## How changes get in

After this first commit, every change goes through a pull request that needs green checks and a review. Commit titles follow [Conventional Commits](https://www.conventionalcommits.org/): `feat:`, `fix:`, `build:`, `ci:`, `docs:`.
