# ADR 0001: A permanent codename, and the product name in one place

- **Status:** Accepted (Week 1, December 2026). Proposed in `docs/weeks/week-01.md` (Topic 4), and accepted when Jeevan merged this record.

## Context

The product name isn't final. "Hisaab" is the working name, and a rename is likely before launch. Some names are permanent once used:

- The application ID can never change after the first Play upload (Week 13).
- Firebase and Google Cloud project IDs can't be renamed once created (Week 10).
- Renaming Kotlin packages touches every file.

We want to start building now and keep a later rename cheap.

## Decision

1. **Use the codename `hisab` for everything permanent or internal:** the repo (`jeevandaka/hisab`), the application ID (`com.jeevandaka.hisab`, plus `.dev` and `.staging`), Kotlin packages and namespaces, convention plugin IDs (`hisab.android.*`), and later the Firebase and Google Cloud project IDs (`hisab-dev`, `hisab-prod`) and the backend's packages and configuration prefix (`hisab.*`).
2. **Type the product name once,** in `android/gradle.properties` as `brand.name`. Gradle turns it into `app_name` (the name under the icon, one per flavor) and `brand_name` (for text inside the app). Text that mentions the product takes the name as `%1$s` and never types it.
3. **Class names carry no name at all:** `AppTheme`, `MainApplication`, `AppIcons`.
4. **A CI check, the brand guard,** fails the build if the product name appears anywhere under `android/` except `gradle.properties`.

## Consequences

- A rename is one line, plus the logo if it changes. `docs/brand.md` lists what a rename touches, and later weeks add to it.
- The brand guard works only because the codename (`hisab`) and the product name (`Hisaab`) are spelled differently.
- The Play Store web address will say `hisab`, even if the product gets another name. The last cheap moment to change the application ID is before the first Play upload in Week 13: one Gradle line, plus registering the Google sign-in and Firebase apps again.

## Alternatives considered

- **`com.jeevandaka.hisaab`:** ties a permanent ID to a name we may drop, and the brand guard could no longer tell the codename from the product name.
- **`com.jeevandaka.toli`:** decides the name before Jeevan has.
- **Deciding later:** Week 4's Google sign-in setup registers the application ID, so one is needed now.
