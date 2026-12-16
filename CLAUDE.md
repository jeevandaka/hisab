# Hisaab — guide for Claude Code

Hisaab is an Android app (Kotlin + Jetpack Compose) with a Spring Boot backend and AI features. It splits group expenses, keeps exact balances and suggests the fewest payments to settle up. It is Jeevan's portfolio project for Android roles, so it is built production-grade, and he must be able to explain every part in an interview.

"Hisaab" is a working product name and may change before launch. The code uses the permanent codename `hisab` (repo, app ID, packages), and the product name is typed only in `android/gradle.properties`. See `docs/adr/0001-codename-and-brand.md` and `docs/brand.md`.

## How we work (read this first)

- **Design first, one week at a time.** Build nothing before its week, even if it would be quick.
- **The weekly loop** (changed 16 Dec 2026 at Jeevan's request; `docs/weeks/week-02.md`, Part 0.3):
  1. Jeevan says "let's do week N".
  2. Write `docs/weeks/week-NN.md` first. Cover what the "Week N — <title>" template in `docs/plan/build-plan.md` asks for (goal, feature spec, screens, contract changes, LLD with Mermaid class and sequence diagrams, tasks, tests, five explain-back questions), but write it so a fresher or junior developer can follow it, in this order (`docs/weeks/week-02.md` is the model):
     0. **The picture first:** the week's functional and non-functional requirements as numbered, checkable rows (FR-1, NFR-1, …), the expected flows as Mermaid diagrams, and how the rounds run. Before any learning.
     1. **Learn:** one topic per idea. Each topic has the idea, why it matters, what teams usually do, the choices and trade-offs in simple words, and what we do in Hisaab and why.
     2. **Build:** the work as rounds. Each round is one PR (with its repo, the requirements it covers and "what you'll see after it") plus **his turn**: an assignment (real code in his own PR, which Claude reviews), a bug hunt (a practice PR labelled `practice` that hides one real bug and is never merged) or a short experiment. Bug hunts get three hints, from gentle to strong.
     3. **Design:** the LLD, showing how the design was reached, with Mermaid diagrams. Every diagram gets a "how to read it" line.
     4. **Check:** tests in plain words, "done when", the gates and the five explain-back questions, each tied to a round.
     5. **Decide:** open decisions as a table with a one-line why, plus "everything decided, at a glance".
     6. **Glossary** of every new term.
  3. Stop. He reads and questions it. **No code until he asks for it.**
  4. Then go **one PR at a time**: open a round's PR only after he says the previous round is done. Each PR is small, one concern, targets `main` of its repo, and its description starts with the requirements it covers and a small picture of its flow, then the walkthrough: what each file does, why this design, which alternatives were rejected.
  5. The gates, per round: (1) he reviews the PR before he merges it; (2) he does the round's turn before the next round; (3) he answers the round's explain-back question in `docs/learning-log.md`. A shaky answer means revisit before the next round.
- **Explain in easy English that a fresher can follow.** Short sentences, everyday words, an analogy where it helps, and every new term explained the first time it appears. Always give the why and the trade-off, not just the what. He has built Android apps but has never planned or set up a project from scratch; Spring Boot, LLD and AI are newer to him, so explain those more fully.
- **He practises LLD separately.** In week docs, show how a design was reached (use cases → classes → relationships → rules), not only the final diagram.
- **Be honest about gaps.** If something is uncertain, version-dependent or a guess, say so and check current docs.

## Status (16 Dec 2026)

- Stage 0 (product and design) is done: Build Plan, Product Spec and key UI designs.
- Week 1 — Setting up the project (`docs/weeks/week-01.md`): merged into `main` by 15 Dec 2026, in nine PRs.
- **Now: Week 2 — The backend skeleton and the money rules** (`docs/weeks/week-02.md`, version 2): a Spring Boot 4.2 backend in a new repo, `jeevandaka/hisab-backend`, with PostgreSQL, Flyway, health, Problem Details, request IDs, Testcontainers and its own CI check; `Money` and the equal, exact and percent splits in `:core:model`. Revised Wed 16 Dec 2026 after Jeevan's feedback (two repos, one PR at a time, his turn in every round, the picture first). Waiting for his questions. No code until he asks.
- The code arrives one round at a time, in the order of Part 2 of the week doc. Every PR targets `main` of its repo.

## Where things are

| Path | What |
| --- | --- |
| `docs/plan/build-plan.md` | Roadmap, architecture, production setup, tech stack, 26-week plan, definition of done |
| `docs/spec/product-spec.md` | Scope, features, screens, journeys, look and feel, setup decisions, stages, weekly process |
| `docs/design/` | Screen images (`screens/`), design tokens (`tokens.md`), canvas source |
| `docs/HANDOFF.md` | How the plan was made: decisions and why, open items, links to the originals |
| `docs/weeks/` | One doc per week, created when that week starts |
| `docs/brand.md` | Where the product name lives, and what a rename touches |
| API contract (`openapi.yaml`) | From Week 3. Now that there are two repos, the Week 3 doc decides which repo holds it |
| `docs/adr/` | One-page decision records |
| `docs/learning-log.md` | Jeevan's explain-back answers, and notes from his turns |
| `android/` | The Android app: `:app`, `:core:*`, and `build-logic` for the convention plugins |
| [`jeevandaka/hisab-backend`](https://github.com/jeevandaka/hisab-backend) | The Spring Boot backend, in its own repo (from Week 2; `docs/adr/0002-separate-repos.md`). Its README and `CLAUDE.md` point back here |

This repo is the home of every doc, backend weeks included. The plan, spec and designs were made in claude.ai. **The files in this repo are the source of truth from now on**: when a decision changes, update the doc in the same PR.

## Rules that never bend

- **Money is `Long` paise**, never floating point. Format only at the UI edge.
- **Splits are exact.** Shares always add up to the total. `Money.allocate` gives leftover paise to the first participants, in the same order every time: ₹100 ÷ 3 = 3334 + 3333 + 3333.
- **The ledger is append-only double-entry.** An edit or delete posts reversing entries plus new ones; ledger rows are never updated or deleted. Every group's balances sum to zero.
- **Settle-up suggestions** use greedy matching with heaps: at most n − 1 payments. Not always the true minimum (that problem is NP-hard); say so where it matters.
- **Offline-first Android.** Room is the source of truth. The UI reads Room; writes go to Room plus an outbox that WorkManager syncs.
- **Sync.** The client creates UUIDs; writes are idempotent `PUT`s; every server write bumps a global `change_seq`; pull sync uses it as a cursor; a stale `version` gets `409 Conflict`.
- **Contract first.** Change the API contract (`openapi.yaml`) in a PR before either side's code. Errors use Problem Details (`type`, `title`, `status`, `detail`).
- **AI drafts, the user confirms.** AI never saves an expense or moves money on its own.
- **No secrets in the repo.** Keys go in local properties or CI secrets.
- **Logic ships with tests**, and CI must be green.

## Architecture in one screen

- **Repos (two, since Week 2; ADR 0002):** `jeevandaka/hisab` holds `android/` (multi-module Gradle), `docs/` and `.github/workflows/` (`android.yml`, later `release.yml`). `jeevandaka/hisab-backend` holds the backend: its own Gradle build at the top of the repo and `.github/workflows/backend.yml`. A change to both sides takes two PRs, contract first.
- **Android:** MVVM with one-way data flow. UI (Compose + a ViewModel exposing one `UiState` `StateFlow`) → domain (pure Kotlin: `Money`, use cases, repository interfaces) ← data (Room, Retrofit, DataStore, `SyncWorker`). Dependencies point inward. Hilt for DI. Modules: `:app`, `:core:*`, `:feature:*`, plus `build-logic` (an included build with the convention plugins). See the modules table in the Build Plan.
- **Environments:** flavors `dev` (debug, `.dev` app ID, local backend), `staging` (testers), `prod` (Play Store); backend profiles `local`, `staging`, `prod`.
- **Backend:** Java 21+, Spring Boot 4.x, packages by feature (`auth`, `group`, `expense`, `ledger`, `settlement`, `sync`, `ai`, …): controller → service → domain → repository → PostgreSQL (Flyway). Redis for rate limits. Testcontainers in tests.
- **AI (from Week 15):** Spring AI 2.x; Ollama locally, a hosted model in staging and prod; Gemini Nano on the phone where available; pgvector for search.

Versions move fast (AGP 9, Navigation 3, Spring Boot 4, Spring AI 2). Check current docs before pinning a version, and record it in the week doc.

## Design system (summary)

Indigo accent `#4F46E5`; Inter with tabular figures for amounts; money colours that always come with words (owed `#166534`, owe `#C2410C`, pending `#92400E`); dark mode from day one; motion of 100–600 ms that respects the system "Remove animations" setting. Full tokens: `docs/design/tokens.md`. Look at the matching image in `docs/design/screens/` before building a screen.

## Open decisions (ask, don't assume)

1. The final product name, before the Week 13 store listing. Until then it is "Hisaab", typed once (see `docs/brand.md`).
2. The indigo accent: kept for now. It lives in one file (`BrandPalette`) either way.

Settled in Week 1 (see `docs/weeks/week-01.md`): the codename `hisab` for the repo, app ID and packages, and the five mismatches listed in `docs/HANDOFF.md`. Settled on 16 Dec 2026 (see `docs/weeks/week-02.md`): separate repos for the app and the backend, and the round-by-round weekly loop above.
