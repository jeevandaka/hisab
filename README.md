# hisab

The code for **Hisaab** (a working name), an Android app that splits group expenses, keeps exact balances and suggests the fewest payments to settle up. It is built week by week as a portfolio project: an Android app (Kotlin, Jetpack Compose), a Spring Boot backend, and AI features later.

`hisab` is the project's permanent codename: the repo, the app ID and the code packages use it. The name people see in the app may change before launch, so it is kept in one place.

## Status

Week 1 (6 to 13 Dec 2026): setting up the repo, the Android project, the design system and the automatic checks. The plan: [`docs/weeks/week-01.md`](docs/weeks/week-01.md).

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

## How changes get in

After this first commit, every change goes through a pull request that needs green checks and a review. Commit titles follow [Conventional Commits](https://www.conventionalcommits.org/): `feat:`, `fix:`, `build:`, `ci:`, `docs:`.
