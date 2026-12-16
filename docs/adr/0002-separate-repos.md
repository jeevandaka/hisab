# ADR 0002: The Android app and the backend in separate repos

- **Status:** Accepted in principle (Week 2, 16 December 2026), at Jeevan's request. Proposed in `docs/weeks/week-02.md` (Topic 14, Plan update 4), and accepted when this record merges.

## Context

The Build Plan, the Product Spec and Week 1 planned one repo (a monorepo), `jeevandaka/hisab`, with `android/`, `docs/` and, from Week 2, `backend/`. Week 1 built the Android half that way.

Before any backend code existed, Jeevan asked to keep the Android app and the backend in separate repos, and to get one PR at a time, so that each side can be studied on its own.

## Decision

1. **`jeevandaka/hisab` stays as it is:** the Android app (`android/`) and every doc (the plan, the spec, the designs, the week docs for every week, the decision records and the learning log). It keeps its name, so no link breaks.
2. **A new repo, `jeevandaka/hisab-backend`,** holds the Spring Boot backend, with its files at the top of the repo (`build.gradle.kts`, `compose.yaml`, `src/`). It has its own CI workflow (`backend.yml`), a short README and `CLAUDE.md` that point to the docs in `hisab`, a copy of the PR template, and its own brand guard: the backend never types the product name.
3. **Each repo has its own check:** `android` in `hisab`, `backend` in `hisab-backend`. The backend's workflow runs on every PR, with no "did my folder change?" step.
4. **A change to both sides takes two PRs,** one per repo, with the API contract changed first (from Week 3).

## Consequences

- Each repo is smaller, and each list of PRs tells one story. Many product teams work this way.
- The two sides no longer share one commit, so keeping them in step takes care. From Week 3, the API contract is the bridge between them. The Week 3 doc decides where the contract lives and how each repo checks itself against it.
- Both repos are private, so one repo's CI can read the other only with a token kept as a GitHub secret.
- If the backend ever reuses `:core:model` (an option for Week 6), it must be published as a package, for example to GitHub Packages, instead of being included as a folder.
- Week 1's `android.yml` keeps its folder check, so docs-only PRs in `hisab` skip the Android build.

## Alternatives considered

- **One monorepo, as planned:** one PR can change both sides, and one commit holds one version of both. Rejected at Jeevan's request: he wants to study each side on its own.
- **Rename `hisab` to `hisab-android`:** a clearer name, but every link, note and setting that names `hisab` would need changing, for little gain. GitHub would redirect old links, so this stays possible later.
- **A third repo for the docs:** a neutral home, but one more repo to keep in step, and the docs would no longer sit next to the app they mostly describe.
