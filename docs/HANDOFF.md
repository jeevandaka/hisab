# Hisaab — handoff from the claude.ai planning chat

This file carries the planning chat (2–4 Dec 2026, in claude.ai) into Claude Code. Read it once. `CLAUDE.md` holds the rules for every session.

## How we got here

1. **2 Dec:** Jeevan asked for one complete project (Android + Spring Boot + LLM/AI learning) that would get him hired for Android roles. The pick: **Hisaab**, an AI group-expense and settle-up app.
2. **3 Dec:** He couldn't yet draw the LLD or class diagram himself. We kept the project and changed the way of working: he practises LLD separately; Claude writes the code; he owns it through three gates.
3. **3 Dec:** Design first. We wrote the Build Plan and the Product Spec, then drew the key screens on a Claude Design canvas.
4. **4 Dec:** The plan moves into the Claude Code project "hisab". Week 1 is next.

## What was decided, and why

| Topic | Decision | Why |
| --- | --- | --- |
| Project | Hisaab: Android app + Spring Boot backend + AI features | One product that covers offline-first Android, a money-correct backend and practical LLM features, and ships to real users |
| Way of working | Design first; Claude writes the code; three gates before merge | Interviews test Jeevan, not Claude; the gates make the code his |
| LLD | Jeevan practises it separately; each week doc shows the design and how it was reached | Worked examples plus practice build the skill |
| Weekly docs | Only on request: "let's do week N" → week doc → questions → code | Keeps each step small and understood |
| UI design tool | Claude Design canvas (chosen 3 Dec) | Fastest; the Figma connector can only read designs, not draw screens |
| Accent colour | Indigo `#4F46E5` (in the designs; waiting for his OK) | Teal looked too close to the "owed" green, orange to the "owe" coral |
| Group avatars | Line icons, not emoji | Emoji look different on each phone brand and Android version |
| Releases | v1.0 week 15 · v1.1 week 17 · v1.2 week 19 · v2.0 week 26 | Core app first; AI once the core is reliable |
| Money | `Long` paise; leftover paise to the first participants, same order every time | Exact maths, no rounding bugs |
| Ledger | Append-only double-entry | Balances are provable and every edit is audited |
| Settle-up | Greedy matching with heaps, at most n − 1 payments | The exact minimum is NP-hard; greedy is good and easy to explain |
| Sync | Room as source of truth, WorkManager outbox, client UUIDs, idempotent `PUT`, `change_seq` cursor, `409` on stale versions, FCM nudges | Works offline, no duplicates, battery-friendly |
| API | Contract-first OpenAPI in `docs/api/openapi.yaml`, a mock server (for example Prism), a CI check against springdoc's live spec | Android and backend build in parallel without guessing |
| Token storage | DataStore + an AES-GCM key in Android Keystore | Jetpack's `EncryptedSharedPreferences` is deprecated |
| Play Store | Closed test with 12 testers for 14 days before production; account deletion in the app and on the web | Play rules for new personal developer accounts |

Full reasoning for each sits in the Build Plan and the Product Spec.

## Open decisions

- [x] UI design tool: Claude Design canvas
- [ ] Keep the name "Hisaab" and the indigo accent?
- [ ] Weekly gates OK as written?
- [ ] Start Week 1 on Mon 7 Dec 2026?

## Small mismatches (settled in Week 1)

Found while packing this handoff, and settled in `docs/weeks/week-01.md`:

1. **Module timing.** ~~The Build Plan's modules table adds `:core:designsystem` and `:build-logic` in Week 2, but its Week 1 section builds them in Week 1.~~ **Settled:** Week 1 builds `:app`, `:core:designsystem` and `build-logic`; `:core:model` moves to Week 2. The table is fixed.
2. **Touch targets.** ~~The design board says 44 px; the spec and Material say 48 dp.~~ **Settled:** 48 dp, checked by a test.
3. **Icons.** ~~Material Symbols Rounded in the spec, 2 px stroke stand-ins on the canvas.~~ **Settled:** Material Symbols Rounded, as XML behind one `AppIcons` object.
4. **Names.** ~~"hisab" for the project, "hisaab" in the docs.~~ **Settled:** the codename `hisab` for the repo, app ID (`com.jeevandaka.hisab`) and packages; the product name is typed once in `android/gradle.properties`. See `docs/adr/0001-codename-and-brand.md`.
5. **Building Android in the cloud.** ~~Cloud threads need a JDK and the Android SDK.~~ **Settled:** a separate cloud environment for this project that can reach Google's download hosts; GitHub Actions stays the judge for every PR, and Remote Control is the fallback.

## The originals in claude.ai

These stay in Jeevan's claude.ai artifacts (private until he shares them). From here on, update the repo copies; the claude.ai versions are a snapshot from 4 Dec 2026.

- Build Plan: https://claude.ai/artifact/KwJpRRGLNhNoUYHFMS7yb7
- Product Spec: https://claude.ai/artifact/2CFcnDKJrJribRyhLX5puQ
- Design canvas (clickable prototype, comments): https://claude.ai/artifact/Fso2x14NbXwSsAJt9k4SW9

The Markdown exports keep all text, tables and lists. The five embedded diagrams (class diagram, architecture, roadmap, app map, contract-first loop) appear as placeholders. Open the originals to see them, or redraw one in Mermaid when a week needs it. `docs/spec/product-spec.pdf` is a full-fidelity copy of the spec, diagrams included.

## Prompts to continue

- Start: "Read CLAUDE.md and docs/HANDOFF.md, then let's do week 1."
- Settle decisions: "Keep Hisaab and indigo; the gates are fine; start 7 Dec." (or your changes)
- Change the design: "Change the accent to #… in docs/design/tokens.md and note the decision in HANDOFF.md."
