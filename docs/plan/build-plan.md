# Hisaab — Production Build Plan (Android + Spring Boot + AI)

Dec 3, 2026 · @Jeevan

> Exported from claude.ai on 4 Dec 2026 ([original](https://claude.ai/artifact/KwJpRRGLNhNoUYHFMS7yb7)). This repo copy is now the source of truth; diagrams that were embedded in the original are marked as placeholders.

## Read this first: yes, we build it

Yes — start on Dec 7, 2026. Not being able to draw the class diagram means nobody has shown you the method yet, not that you can't build this. LLD is a learnable skill with steps, like DSA patterns; you're practising it separately, and the LLD section below is your reference.

**Why the class diagram felt impossible**

- **You tried to design everything at once.** Experienced engineers start from one use case ("add an expense"), find 4–5 classes, build that, then grow the design.
- **You haven't seen this domain modelled before.** After one good model of money, splits and ledgers, wallets and carts start to look familiar. That pattern memory is what made DSA click too.
- **Design improves by building.** Your Week 1 diagram will be wrong in places. By Week 11 you'll redraw it from memory — that's the normal path, not a failure.

**What "production-grade" means here: habits, not size**

| Production-grade means | It does not mean |
| --- | --- |
| Separate dev, staging and prod (Android flavors + Spring profiles) | Building every feature at once |
| Every change goes through a PR, CI and tests | Microservices or Kubernetes |
| DB migrations, crash reporting, logs and metrics | Perfect code on the first try |
| An automated, repeatable Play Store release | Copying a huge template you don't understand |
| Security basics: proper auth, no secrets in git, HTTPS | 100% test coverage |

These habits cost a few hours in Weeks 2–3. Adding them to a messy codebase later costs weeks.

**The one rule (updated 16 Dec):** I write most of the code, and you must be able to explain every line before it merges. The code comes one PR at a time, and every round passes three gates — your review, your turn (an assignment, a bug hunt or an experiment), and an explain-back answer. Details: [the Product Spec](../spec/product-spec.md).

**Timeline:** 26 weeks at 8–10 hours a week (24 build weeks + 2 buffer weeks). Since 16 Dec, the round-by-round loop adds about 4 hours a week, so a week may run longer than seven days; we look at the calendar again after Week 3.

- **Week 10 (Feb 2027):** a real full-stack app that your friends use
- **Week 15 (Mar 2027):** v1.0 live on the Play Store
- **Week 19 (Apr 2027):** AI features shipped — quick add, receipt scan, Ask Hisaab
- **Week 26 (early Jun 2027):** v2.0 with the settle agent, search and MCP; portfolio ready

## Start here

Before Week 1, read [the Product Spec](../spec/product-spec.md) — scope, screens, decisions and how each week runs. LLD practice now happens on your own, outside this plan.

- [ ] Read the Product Spec and answer its four open decisions.
- [ ] Review the key screen designs once they're drawn.
- [ ] Say "let's do week 1" to get the Week 1 doc.

## How we'll work together

Each week you ask for the week doc, read and question it, and then I write the code one small PR at a time, each with a walkthrough. Every round passes three gates before the next one starts: your review, your turn (an assignment, a bug hunt or an experiment), and an explain-back answer. The full loop, time split and rules are in [the Product Spec](../spec/product-spec.md), under "How each week runs".

## LLD from zero: the 6-step method, worked on Hisaab

Use these six steps for this project and in LLD interviews. "Design Splitwise" is one of the most common LLD and machine-coding questions, so this section doubles as interview prep.

### Step 1 — Write the use cases as plain sentences

1. A user signs in with Google.
2. A user creates a group ("Goa Trip").
3. A user invites friends, and they join the group.
4. A member adds an expense: "Rahul paid ₹1,200 for the cab, split equally between Rahul, Priya and me."
5. A member edits or deletes an expense.
6. The app shows each member's balance in the group.
7. The app suggests the fewest payments that settle everyone.
8. A member records a settlement: "I paid Rahul ₹400."
9. Members see an activity feed of changes.
10. All of this works offline and syncs later.

### Step 2 — Nouns become classes, verbs become methods

- **Nouns:** user, group, friend, expense, amount, cab, split, balance, payment, activity
- **Verbs:** sign in, create, invite, join, add, edit, delete, show balance, suggest payments, record, sync

Then filter the nouns:

- "friend" is a **User** who belongs to a group, so the link becomes **Membership**.
- "cab" is just data: the `description` field, not a class.
- "amount" becomes **Money**, a small value class, so money is never a raw `Double`.
- "split" becomes **ExpenseShare** (who owes how much) plus **SplitStrategy** (how to calculate it).
- "balance" is **calculated** from the ledger, never typed in.
- "payment" becomes **Settlement**.

### Step 3 — For each class: what it knows, what it does

| Class | Knows (fields) | Does | Kind |
| --- | --- | --- | --- |
| `User` | id, name, email, upiId | Identity only | Entity |
| `Group` | id, name, type, createdBy | `isMember(user)` | Entity |
| `Membership` | group, user, role, joinedAt | `isAdmin()` | Link entity |
| `Expense` | id, group, description, total, paidBy, category, date, shares, version | Checks the shares add up to the total | Entity |
| `ExpenseShare` | user, amount | — | Part of an Expense |
| `Money` | paise (`Long`), signed; INR only, so no currency field (Week 2) | `plus`, `minus`, `allocate(n)` | Value object |
| `SplitStrategy` | — | `split(total, participants)` | Interface |
| `EqualSplit`, `ExactSplit`, `PercentSplit` | Their inputs | Implement `split` | Strategies |
| `Settlement` | id, group, from, to, amount, method | — | Entity |
| `LedgerEntry` | txnId, user, signed amount, createdAt | Never edited | Append-only record |
| `BalanceCalculator` | — | Sums ledger entries per user | Service |
| `DebtSimplifier` | — | Suggests the fewest transfers | Service (algorithm) |

**Entity vs value object:** an entity keeps its identity when it changes — expense #123 is still #123 after an edit. A value object is defined only by its value — ₹400 is ₹400 — and never changes, so `plus` returns a new `Money`.

### Step 4 — Relationships: ask four questions for every pair

1. **Is-a or has-a?** Is-a → inheritance or an interface. Has-a → an association.
2. **How many?** One-to-one, one-to-many or many-to-many.
3. **Can the part live without the whole?** No → composition. Yes → a plain association.
4. **Who needs to know about whom?** Keep arrows one-way when you can.

| Pair | Relationship | Why |
| --- | --- | --- |
| User ↔ Group | Many-to-many through `Membership` | A user is in many groups, a group has many users, and the link has its own data (role, joinedAt) |
| Group → Expense | One-to-many | Every expense belongs to exactly one group |
| Expense → ExpenseShare | Composition | A share means nothing without its expense; delete the expense and its shares go too |
| Expense → User (paidBy) | Many-to-one | One user can pay for many expenses |
| Settlement → User | Two many-to-one links (from, to) | Every settlement has one payer and one receiver |
| Expense or Settlement → LedgerEntry | One-to-many (at least two) | Each money event writes entries that add up to zero |
| `SplitStrategy` ← `EqualSplit`, … | Interface implementation | New split types don't touch `Expense` (open/closed principle) |
| `BalanceCalculator` → `LedgerEntry` | Uses (dependency) | It reads entries but doesn't own them |

### Step 5 — Rules (invariants) and where each one lives

| Rule | Lives in | Why there |
| --- | --- | --- |
| Shares add up exactly to the total | `Expense` (its factory) | The class that owns the data guards it |
| Amounts are whole paise, never fractions | `Money` (it holds only a `Long`) | Bad money can't even be created |
| An expense total is above zero, and no share is below zero (balances can be negative) | The split strategies, then `Expense` (Week 6) | A balance of −₹400 must be possible; a −₹400 expense must not. Changed in Week 2 |
| Payer and participants are group members | `AddExpenseUseCase` | It needs a membership lookup, which `Expense` shouldn't do |
| One transaction's ledger entries sum to zero | `LedgerService` | It's the only code that writes entries |
| All balances in a group sum to zero | A test | Proof that the whole system is consistent |
| Only the creator or an admin can delete an expense | Service + API auth | It's a permission, not a money rule |

### Step 6 — Walk one scenario through the design

"Rahul paid ₹1,200 for the cab, split equally between Rahul, Priya and Jeevan":

1. The UI calls `AddExpenseUseCase` with the group, payer Rahul, total ₹1,200, the three participants and `EqualSplit`.
2. The use case checks that all three are members.
3. `EqualSplit` returns ₹400 each. For uneven amounts, `Money.allocate` gives the leftover paisa to the first participant, the same way every time.
4. `Expense.create(...)` checks that the shares add up to ₹1,200.
5. The repository saves it: Room + outbox on the phone, one DB transaction on the server.
6. The server's `LedgerService` writes Rahul +1,200, Rahul −400, Priya −400, Jeevan −400. Total: 0.
7. `BalanceCalculator` gives Rahul +800, Priya −400, Jeevan −400.
8. `DebtSimplifier` suggests Priya → Rahul ₹400 and Jeevan → Rahul ₹400.

If a step feels awkward ("who checks membership?"), change the design and walk it again. That loop is LLD.

### The class diagram (v1)

*[Diagram in the Claude Doc: Hisaab v1 class diagram · 12 domain classes]*

Expense owns its shares and uses a SplitStrategy to make them. Expenses and settlements both post ledger entries, and `BalanceCalculator` and `DebtSimplifier` work from those entries.

### Three models — don't mix them up

| Model | Example | Shaped for | Lives in |
| --- | --- | --- | --- |
| Domain model | `Expense`, `Money` | Business rules | `:core:model`, backend `domain` |
| Persistence entity | `ExpenseEntity` (Room or JPA) | The database | `:core:database`, backend `repository` |
| DTO | `ExpenseDto` | The API (JSON) | `:core:network`, backend `api` |

Mappers convert between them, so a database or API change doesn't break business rules. The cost is more classes; it's worth it here because it keeps the layers clean, and interviewers ask about it.

### Design patterns you'll use

| Pattern | Where in Hisaab |
| --- | --- |
| Strategy | Equal, exact and percent splits |
| Factory | `Expense.create(...)`; picking a `SplitStrategy` from the UI choice |
| Repository | Data access behind interfaces (Room, API) |
| Value object | `Money` |
| Observer | Room `Flow` → ViewModel → Compose |
| Outbox | Offline writes queued for sync |
| State machine | Settlement proposals: proposed → confirmed, rejected or expired |

## Architecture

The app keeps data on the phone first and syncs it to a Spring Boot backend, which owns the ledger and every cloud AI call.

### Big picture

*[Diagram in the Claude Doc: Hisaab architecture · app, backend, data stores]*

Inside the app, the UI and data layers both depend on the domain layer, never the other way round. On the server, the AI service reaches your data only through tools that call the core services.

### Android: layers and the one rule

- **UI layer:** Compose screens and ViewModels. Each ViewModel exposes one `UiState` (a `StateFlow`) and receives user events. No business logic in composables.
- **Domain layer:** models (`Money`, `Expense`), use cases (`AddExpenseUseCase`) and repository interfaces. Pure Kotlin, no Android imports.
- **Data layer:** repository implementations, Room DAOs, Retrofit APIs, DataStore, mappers and `SyncWorker`.
- **The rule:** dependencies point inward — UI → domain ← data. The domain knows nothing about Room, Retrofit or Compose.

### Android modules

| Module | Holds | Added in |
| --- | --- | --- |
| `:app` | Navigation host, Hilt setup, flavors | Week 1 |
| `:core:model` | `Money`, splits, domain models (pure Kotlin; multiplatform in Week 25) | Week 2 |
| `:core:designsystem` | Theme, colours, type, shared components | Week 1 |
| `:core:ui` | Shared UI pieces (loading, empty and error states) | When first needed (about Week 3) |
| `:core:network` | Retrofit, OkHttp, DTOs, auth interceptor | When first needed (about Week 4) |
| `:core:database` | Room database, entities, DAOs, migrations | When first needed (about Week 8) |
| `:core:data` | Repositories, mappers, sync | When first needed (about Week 3, for the fake repositories) |
| `:core:datastore` | Encrypted token and settings storage | Week 4 |
| `:core:domain` | Use cases | Week 5 |
| `:core:testing` | Fakes and test rules | Week 12 |
| `:feature:auth`, `groups`, `expenses`, `balances`, `activity` | One module per feature | Weeks 4–10 |
| `:feature:assistant`, `receipts`, `search` | AI features | Weeks 16–21 |
| `build-logic` (an included build, not a module) | Convention plugins (shared Gradle config) | Week 1 |
| `:benchmark` | Macrobenchmark and Baseline Profile | Week 14 |

Modules give faster builds and clear boundaries — a feature can't reach into another's internals. The cost is setup, so we add a module only when a feature needs one. "When first needed" rows get their real week when that week's doc is written.

### Backend: layers and packages

- **Request path:** controller (HTTP, DTOs, validation) → service (transactions, permissions) → domain (money rules, ledger posting) → repository (Spring Data JPA) → PostgreSQL.
- **Package by feature, not by layer:** `auth`, `user`, `group`, `expense`, `ledger`, `settlement`, `sync`, `notification`, `ai`, `mcp`. Each package holds its own controller, service, repository and DTOs.
- **Why by feature:** everything for one feature sits together, and splitting into services later — if ever — stays easy.

### Database (v1)

| Table | Key columns | Notes |
| --- | --- | --- |
| `users` | id, google\_sub (unique), name, email, upi\_id |  |
| `groups` | id, name, type, created\_by, version |  |
| `group_members` | group\_id, user\_id, role, joined\_at | Primary key (group\_id, user\_id) |
| `expenses` | id (from the phone), group\_id, description, amount\_paise, paid\_by, category, expense\_date, split\_type, version, deleted\_at, change\_seq | Soft delete = tombstone for sync |
| `expense_shares` | expense\_id, user\_id, amount\_paise | Primary key (expense\_id, user\_id) |
| `settlements` | id, group\_id, from\_user, to\_user, amount\_paise, method, status, version |  |
| `ledger_entries` | id, group\_id, txn\_type, txn\_id, user\_id, amount\_paise (signed), created\_at | Append-only; never updated |
| `refresh_tokens` | id, user\_id, token\_hash, expires\_at, revoked\_at | Store only the hash |
| `device_tokens` | user\_id, fcm\_token, updated\_at | For push |
| `activity` | id, group\_id, actor\_id, type, ref\_id, created\_at | Feed |

Money columns are `BIGINT` paise, never `FLOAT` or `DOUBLE`. Later tables: `ai_usage`, `settlement_proposals`, `expense_embeddings` (pgvector) and `access_tokens` (MCP).

### API (v1)

| Method and path | Purpose |
| --- | --- |
| `POST /api/v1/auth/google` | Swap a Google ID token for app tokens |
| `POST /api/v1/auth/refresh`, `POST /api/v1/auth/logout` | Rotate or revoke tokens |
| `GET /api/v1/me`, `DELETE /api/v1/me` | Profile; account deletion |
| `GET /api/v1/groups`, `POST /api/v1/groups`, `GET /api/v1/groups/{id}` | List, create, view groups |
| `POST /api/v1/groups/{id}/invites`, `POST /api/v1/invites/{code}/join` | Invite and join |
| `PUT /api/v1/groups/{id}/expenses/{expenseId}` | Create or update; safe to retry because the ID comes from the phone |
| `GET /api/v1/groups/{id}/expenses?cursor=`, `DELETE …/expenses/{expenseId}` | Paged list; soft delete |
| `GET /api/v1/groups/{id}/balances`, `GET /api/v1/groups/{id}/settle-suggestions` | Balances; fewest transfers |
| `PUT /api/v1/groups/{id}/settlements/{settlementId}` | Record a settlement |
| `GET /api/v1/sync?cursor=` | Everything changed since the cursor |
| `POST /api/v1/devices` | Register an FCM token |

Later: `/ai/quick-add/parse`, `/ai/receipts/parse`, `/ai/chat` (streamed), `/search` and the MCP endpoint.

**Why `PUT` with a phone-made ID for create:** `PUT` is idempotent by definition, so a retry after a network drop can't create a duplicate. `POST` with an `Idempotency-Key` header also works, but `PUT` is simpler for offline-first.

### Sync design

1. The phone generates a UUID and writes the row plus an outbox row to Room in one transaction.
2. `SyncWorker` sends outbox rows with `PUT` when the network is back; retries are safe.
3. The server checks `version`. A stale edit gets `409 Conflict`; the phone refetches and tells the user.
4. Every server write bumps a global `change_seq`.
5. Phones pull `GET /sync?cursor=` for changes; deleted rows come back as tombstones.
6. The server sends an FCM data message to the other members, and their phones sync.

### Repo layout (two repos, since Week 2)

```
hisab/                   # the Android app and every doc
├── android/             # Android app (multi-module Gradle build)
├── docs/                # plan, spec, designs, week docs, ADRs, learning log
└── .github/workflows/   # android.yml, later release.yml

hisab-backend/           # the Spring Boot service (its own Gradle build)
├── src/, build.gradle.kts, compose.yaml
└── .github/workflows/   # backend.yml, later the deploy
```

The plan started with one monorepo. On 16 Dec 2026, before any backend code, Jeevan chose separate repos, so that each side can be studied on its own ([ADR 0002](../adr/0002-separate-repos.md)). The trade-off: a change to both sides takes two PRs, and from Week 3 the API contract keeps the two sides in step.

## Production-grade setup

Three environments, an automated pipeline and a few guard rails make the project production-grade from Week 2. Each piece says what we do and why.

### Environments

|  | Local dev | Staging | Production |
| --- | --- | --- | --- |
| Android flavor | `dev` (debug build) | `staging` (release build, testers) | `prod` (release build, Play Store) |
| App ID | `com.<you>.hisaab.dev` | `com.<you>.hisaab.staging` | `com.<you>.hisaab` |
| Backend profile | `local` | `staging` | `prod` |
| Database | Postgres in Docker on your laptop | Staging Postgres | Prod Postgres + nightly backups |
| Firebase project | `hisaab-dev` | `hisaab-dev` | `hisaab-prod` |
| LLM (from Week 15) | Local model through Ollama | Hosted model, small budget | Hosted model, per-user budget |

Staging shares the dev Firebase project to save setup. The trade-off: staging and dev crashes mix in one dashboard, which is fine for a solo project.

### Android: build types, flavors and variants

- **Build type** = how it's built: `debug` (debuggable, no shrinking) or `release` (R8 shrinking, signed).
- **Product flavor** = which environment: `dev`, `staging` or `prod`.
- **Variant** = flavor × build type, for example `devDebug` or `prodRelease`.
- **Per flavor:** an app ID suffix (all three install side by side), app name and icon badge, `BASE_URL`, its own `google-services.json` (`app/src/dev/`, `app/src/prod/`) and the logging level.
- **Cleartext HTTP** is allowed only in `dev`, for your laptop backend, through a network security config in `src/dev/res/xml`. Staging and prod are HTTPS-only.

```kotlin
android {
    buildFeatures {
        buildConfig = true   // off by default since AGP 8
        resValues = true     // off by default since AGP 9
    }
    flavorDimensions += "env"
    productFlavors {
        create("dev") {
            dimension = "env"
            applicationIdSuffix = ".dev"
            versionNameSuffix = "-dev"
            resValue("string", "app_name", "Hisaab Dev")
            buildConfigField("String", "BASE_URL", "\"http://10.0.2.2:8080/\"")
        }
        create("staging") {
            dimension = "env"
            applicationIdSuffix = ".staging"
            versionNameSuffix = "-staging"
            resValue("string", "app_name", "Hisaab Staging")
            buildConfigField("String", "BASE_URL", "\"https://staging-api.example.com/\"")
        }
        create("prod") {
            dimension = "env"
            resValue("string", "app_name", "Hisaab")
            buildConfigField("String", "BASE_URL", "\"https://api.example.com/\"")
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
}
```

- `10.0.2.2` is how the emulator reaches your laptop; on a real phone, use your laptop's Wi-Fi IP.
- Remove `app_name` from `strings.xml`, or the build fails with a duplicate resource.
- AGP 9 compiles Kotlin itself, so don't add the `kotlin-android` plugin. To skip a variant such as `prodDebug`, use `androidComponents.beforeVariants` ([AGP 9 release notes](https://developer.android.com/build/releases/agp-9-0-0-release-notes)).

### Backend: Spring profiles and config

- `application.yml` holds shared settings; `application-local.yml`, `application-staging.yml` and `application-prod.yml` hold only the differences.
- Secrets (DB password, JWT signing key, LLM API key) come from environment variables, never git: `spring.datasource.password: ${DB_PASSWORD}`.
- Typed settings use `@ConfigurationProperties`, for example `hisab.jwt.access-ttl: 15m` — set it to `1m` in `local` to test token refresh.
- `local` runs Postgres through `compose.yaml`, which Spring Boot's Docker Compose support starts for you; Redis joins in Week 14, with rate limiting. Tests use Testcontainers with real Postgres, not H2, which behaves differently.
- Pick the Spring Boot version your Spring AI release supports: Spring AI 2.0 targets Boot 4.0 and 4.1 ([Spring AI 2.0 release post](https://spring.io/blog/2026/06/12/spring-ai-2-0-0-GA-available-now/)).

### CI/CD pipeline (GitHub Actions)

| Trigger | Android | Backend |
| --- | --- | --- |
| Pull request | ktlint, detekt, Android Lint, unit tests, `devDebug` build | Unit and integration tests (Testcontainers), build |
| Merge to `main` | `stagingRelease` build → Firebase App Distribution | Docker image → deploy to staging |
| Tag `v1.2.0` | Signed `prodRelease` AAB → Play internal track → promote to closed testing or production | Same image → prod, after a manual approval |

- **Signing:** your upload key lives in GitHub Secrets (base64 keystore + passwords). Google holds the real app signing key (Play App Signing), so a leaked upload key can be reset.
- **Versioning:** `versionCode` = the CI run number, so it always goes up; `versionName` = the git tag.
- **Upload to Play** from CI with Gradle Play Publisher (or Fastlane).
- **One workflow set per repo:** `hisab` runs the Android jobs, and `android.yml` first checks whether `android/**` changed, so docs-only PRs skip the build. `hisab-backend` runs the backend jobs on every PR.

### Quality gates

- **Android:** ktlint (formatting), detekt (code smells), Android Lint, unit tests, and screenshot tests from Week 12.
- **Backend:** Spotless with google-java-format, unit and integration tests, and an optional ArchUnit test that stops controllers from calling repositories directly.
- **Both:** branch protection on `main` (PR + green CI required), Dependabot for dependency updates, and Conventional Commits (`feat:`, `fix:`) for a readable history and changelog.

### Observability: know when it breaks

- **Android:** Firebase Crashlytics (staging and prod), minimal Analytics (screen views, key actions), Timber logs in `dev` only.
- **Backend:** Actuator health and readiness, Micrometer metrics, JSON logs with a request ID on every line, OpenTelemetry traces, and an uptime check that alerts you.
- **From Week 15:** AI metrics — tokens, cost, latency and errors per feature.

### Security and Play Store requirements

- **Sign-in:** Credential Manager "Sign in with Google" → the backend verifies the ID token → it issues its own access token (15 min) and refresh token (30 days, rotated on every use, stored hashed).
- **Token storage:** DataStore, encrypted with an AES-GCM key kept in Android Keystore. Jetpack's `EncryptedSharedPreferences` is deprecated in favour of platform APIs and the Keystore directly ([Jetpack Security release notes](https://developer.android.com/jetpack/androidx/releases/security)).
- **No secrets in the app:** LLM API keys live only on the server.
- **Transport:** HTTPS everywhere except `dev`; R8 on release builds.
- **Certificate pinning is skipped on purpose:** with auto-renewing certificates, a wrong pin can lock every user out. Banking apps often pin, so be ready to explain this trade-off.
- **Backend:** input validation, a per-user permission check on every query, and rate limits on auth and write endpoints (Bucket4j + Redis).
- **Play requirements:** a privacy policy URL, the Data safety form, and account deletion both inside the app and through a web link ([Play account deletion policy](https://support.google.com/googleplay/android-developer/answer/13327111)).
- **Production access:** personal developer accounts created after 13 Nov 2023 need a closed test with at least 12 testers opted in for 14 days in a row ([Play testing requirements](https://support.google.com/googleplay/android-developer/answer/14151465)).
- **Backups:** a nightly `pg_dump` to separate storage; test one restore.

### Feature flags and kill switches (Firebase Remote Config)

- `ai_enabled`, `receipt_scan_enabled`, `assistant_enabled` — turn AI off instantly if cost or quality goes wrong.
- `min_supported_version` — shows a force-update screen to anyone on a broken old version.
- The backend has the same switches in its config, so AI can also be turned off on the server.

## Tech stack and why

Every choice is a current default that JDs ask for, paired with the alternative you should be able to discuss in an interview.

| Area | Choice | Why | Alternative |
| --- | --- | --- | --- |
| UI | Jetpack Compose + Material 3 | Google's UI standard; what JDs ask for | XML Views (legacy maintenance only) |
| Architecture | MVVM + unidirectional data flow, clean layers | Testable; a standard interview topic | An MVI library (e.g. Orbit) if screens get complex |
| DI | Hilt | Android standard, checked at compile time | Koin (simpler, checked at runtime) |
| Async | Coroutines + Flow | Native to Kotlin; works with Room and Compose | RxJava (legacy) |
| Networking | Retrofit + OkHttp + kotlinx.serialization | Mature and the most common | Ktor client (multiplatform-friendly) |
| Local DB | Room | `Flow` support, migrations, testable | SQLDelight (multiplatform-friendly) |
| Background work | WorkManager | Survives restarts; respects network and battery | Foreground service (not needed here) |
| Navigation | Navigation 3 | Stable since Nov 2025 and built around Compose state ([Navigation 3 announcement](https://android-developers.googleblog.com/2025/11/jetpack-navigation-3-is-stable.html)) | Navigation Compose (Nav2) |
| Images | Coil | Kotlin-first, made for Compose | Glide |
| Sign-in | Credential Manager (Sign in with Google) | The current recommended API | Firebase Auth (less backend learning) |
| Android testing | JUnit, fakes or MockK, Turbine, Compose UI tests, Roborazzi | Covers logic, Flows, UI and screenshots | Espresso (View-based) |
| Performance | Baseline Profiles, Macrobenchmark, LeakCanary | Real startup and jank numbers | — |
| Backend | Java 21+ (25 is the latest LTS), Spring Boot 4.x | Keeps your Java backend option strong | Kotlin + Spring |
| Backend build | Gradle (Kotlin DSL) | Same tool as Android | Maven (equally fine) |
| Database | PostgreSQL + Flyway | Reliable; pgvector for AI later | MySQL |
| Cache and rate limits | Redis | Shared state across server instances | In-memory (breaks with more than one instance) |
| Security | Spring Security as a JWT resource server | The standard approach | — |
| API docs | springdoc-openapi | Swagger UI for free | Hand-written docs |
| Backend testing | JUnit 5, Mockito, Testcontainers | Real Postgres in tests | H2 (behaves differently; avoid) |
| Observability | Actuator, Micrometer, OpenTelemetry | Built into Spring Boot | — |
| AI | Spring AI 2.x; Ollama locally, a hosted model in staging and prod; pgvector | One API for many models, with MCP support built in | LangChain4j |
| Push | Firebase Cloud Messaging | The Android standard | — |
| CI/CD | GitHub Actions, Gradle Play Publisher, Firebase App Distribution | Automates the whole release | Bitrise, Fastlane |
| Hosting | One small VM + Docker Compose + Caddy (automatic HTTPS) | Cheap, and you learn real ops | A PaaS such as Render or Railway: easier, less learning |

## 26-week plan at a glance

*[Diagram in the Claude Doc: Hisaab roadmap · 6 phases, 5 milestones]*

Dates assume a Monday 7 Dec 2026 start, and a slipped week moves every later date by one week. Releases: v1.0 core app (week 15), v1.1 quick add and receipts (week 17), v1.2 Ask Hisaab (week 19), v2.0 agent, search and MCP (week 26).

## Weeks 1–11: foundations and core app

Each week lists what to learn, what to build, the minimum if the week goes badly, the interview question it prepares you for, and a box to tick when it's done.

### Week 1 (7 Dec) — Foundations I: repo, Android skeleton, design system

- **Learn:** build types vs flavors vs variants; the version catalog; convention plugins; modules; Compose theming (colour, type, shapes) and motion basics.
- **Build:** the GitHub monorepo (README, `.gitignore`, PR template, branch protection); the Android project with `dev`, `staging` and `prod` flavors; R8 on release; `:build-logic` convention plugins; core modules; Hilt; the Hisaab design system in Compose (theme, typography with tabular figures, money colours, buttons, cards, amount text) built from the UI designs; an `android.yml` CI workflow.
- **Minimum:** flavors + theme + CI.
- **Interview payoff:** "How do you manage build variants?"; "How do you build a design system in Compose?"

* [ ] **Done when:** three flavors install side by side, a design-system preview screen shows every component in light and dark, and CI is green.

### Week 2 (14 Dec) — Foundations II: backend skeleton and money logic

- **Learn:** Spring Boot project anatomy; profiles; Flyway; Docker Compose; Testcontainers; value objects; the Strategy pattern.
- **Build:** a Spring Boot 4 app (Java 21+, Gradle), in its own repo, `hisab-backend`, with `local`, `staging` and `prod` profiles; Postgres in Docker Compose (Redis moved to Week 14, its first user); Flyway `V1`; Actuator health; Swagger UI; `ProblemDetail` errors; request-ID logging; the first Testcontainers test; a `backend.yml` CI workflow. In `:core:model`: `Money` and the three split strategies, with tests.
- **Minimum:** the backend runs on Postgres + `Money` with tests.
- **Interview payoff:** "How do you structure a Spring Boot service?"; "Why is money a `Long`?"

* [ ] **Done when:** `/actuator/health` is UP, CI runs both test suites, and ₹100 ÷ 3 gives 3334 + 3333 + 3333 paise.

### Week 3 (21 Dec) — Foundations III: API contract, mock server and app shell

- **Learn:** OpenAPI basics; the contract-first workflow; mock servers; Navigation 3; fake repositories.
- **Build:** an `openapi.yaml` skeleton (auth, groups, expenses) with examples, in the repo the Week 3 doc picks (there are two repos from Week 2); a mock server from it; the CI check that compares the backend's live spec with the file; the app shell — bottom navigation plus Groups, Group detail, Activity and Account screens with fake data, matching the designs.
- **Minimum:** contract skeleton + navigation shell.
- **Interview payoff:** "How do frontend and backend teams stay in sync?"

* [ ] **Done when:** you can click through the main screens with fake data, and the mock server answers every endpoint in the contract.

### Week 4 (28 Dec) — Auth end to end

- **Learn:** OpenID Connect and Google ID tokens; JWT access vs refresh tokens; rotation and reuse detection; the Spring Security filter chain; OkHttp `Interceptor` vs `Authenticator`.
- **Build (backend):** `POST /auth/google` verifies the ID token and creates the user, then issues an access token (15 min) and a refresh token (30 days, hashed, rotated on use); `/auth/refresh`, `/auth/logout` and `GET /me`; a stateless security config.
- **Build (Android):** OAuth client IDs per flavor (package name + SHA-1); Credential Manager sign-in in `:feature:auth`; `:core:datastore` with Keystore-encrypted tokens; an interceptor that adds the token; an `Authenticator` that refreshes on 401 behind a lock, so parallel 401s trigger one refresh; a session `Flow` that switches between signed-in and signed-out screens.
- **Minimum:** sign-in + access token; refresh moves to next week.
- **Interview payoff:** "Explain JWT dual-token auth"; "What happens if two requests get a 401 at the same time?"

* [ ] **Done when:** sign-in works on `devDebug` against your laptop, and with 1-minute tokens in `local` the refresh happens silently.

### Week 5 (4 Jan) — Groups and members

- **Learn:** DTO vs entity vs domain model; JPA relationships; the N+1 problem and fetch joins; REST resource design; Compose `UiState` and events; Navigation 3.
- **Build:** create, list and view groups; expiring invite codes and joining; a member list with roles; only members can see a group. Android: groups list, create-group and group-detail screens, join by code (an App Links deep link as a stretch); `:core:domain` for use cases.
- **Minimum:** create a group + join by code.
- **Interview payoff:** "What is the N+1 problem?"; "How do you design REST APIs?"; "How do you manage state in Compose?"

* [ ] **Done when:** two accounts on two devices are in the same group.

### Week 6 (11 Jan) — Expenses and splits

- **Learn:** `@Transactional`; validation on the client vs the domain vs the API; soft delete; the Strategy pattern in a real flow.
- **Build:** `PUT /groups/{id}/expenses/{expenseId}` with the ID from the phone, a paged list and soft delete; the server re-checks shares (sum = total, members only). Android: an add/edit expense screen (amount, payer, participants, equal/exact/percent) using `:core:model`, and an expense list.
- **Minimum:** equal split only.
- **Interview payoff:** "Where should validation live?"; "Why PUT for create?"

* [ ] **Done when:** an expense added on phone A shows on phone B after a refresh, and bad splits are rejected on both sides.

### Week 7 (18 Jan) — Ledger, balances and settle-up

- **Learn:** double-entry (each transaction's entries sum to zero); an append-only ledger with reversal entries; derived vs stored data; greedy matching with two heaps.
- **Build:** `LedgerService` posts entries in the same DB transaction as each expense create, update or delete (an update reverses the old entries and posts new ones); settlements post entries too; `GET balances`; `GET settle-suggestions` using `DebtSimplifier`. Android: a balances screen, suggestions, recording a settlement, and a UPI deep link with "mark settled" (best effort — some UPI apps block P2P payments started from other apps).
- **Minimum:** ledger + balances; suggestions can slip a week.
- **Interview payoff:** "Design a wallet or ledger"; "Minimize cash flow among friends" (a classic DSA problem).

* [ ] **Done when:** tests prove a group's balances always sum to zero and the suggestions settle everyone in at most n − 1 transfers.

### Week 8 (25 Jan) — Offline-first

- **Learn:** single source of truth; Room relations and `Flow`; the outbox pattern; WorkManager constraints, backoff and unique work; idempotency.
- **Build:** Room tables for groups, members, expenses, shares, a balance cache and the outbox; repositories read only from Room; each write saves the row and an outbox row in one transaction; `SyncWorker` pushes the outbox with a network constraint and exponential backoff; a "pending sync" badge in the UI.
- **Minimum:** offline create; edit and delete move to next week.
- **Interview payoff:** "Design an offline-first app"; "How do you prevent duplicate writes?"

* [ ] **Done when:** you add 3 expenses in airplane mode, reconnect, and the server has exactly 3.

### Week 9 (1 Feb) — Pull sync, conflicts and push

- **Learn:** cursor-based delta sync; tombstones; optimistic locking (`@Version`); conflict strategies; FCM data messages; Room migrations.
- **Build:** a global `change_seq` on every write; `GET /sync?cursor=`; `409 Conflict` on stale versions; an FCM token registry and a data message to the other members on each change. Android: pull after push; handle 409 by refetching and showing "updated by Priya"; FCM triggers a sync; the first Room migration with a migration test.
- **Minimum:** pull sync + 409 handling; FCM can slip.
- **Interview payoff:** "How do you handle sync conflicts?"; "Push vs pull sync?"

* [ ] **Done when:** editing the same expense offline on two phones gives a predictable result, loses no data, and tells the user.

### Week 10 (8 Feb) — Feed, polish, staging and first users

- **Learn:** Paging 3 with a Room `PagingSource`; notification channels; loading, empty and error states; accessibility basics.
- **Build:** a paged activity feed; "Priya added an expense" notifications; consistent loading, empty and error states; an optional biometric app lock; Crashlytics in staging and prod; the backend on a staging VM (Docker Compose + Caddy HTTPS); a `stagingRelease` build for 5 friends through Firebase App Distribution.
- **Minimum:** staging deploy + 5 users.
- **Interview payoff:** "How does Paging 3 work?"; "How do you monitor app health in production?"

* [ ] **Done when:** 5 friends have logged a real shared expense and Crashlytics shows their sessions.

### Week 11 (15 Feb) — Buffer 1

- Finish anything that slipped.
- Redraw the class diagram and the sync flow from memory, then compare.
- Write three ADRs (short decision records): money as paise, phone-generated IDs, the append-only ledger.
- Mock interview: "Design Splitwise" in 45 minutes, out loud.

* [ ] **Done when:** you're caught up and can redraw the design without looking.

## Weeks 12–20: production hardening, v1.0 and AI v1

These weeks turn the working app into a released product, then add the first AI features.

### Week 12 (22 Feb) — Testing week

- **Learn:** the test pyramid; fakes vs mocks; coroutine test dispatchers; Turbine; Compose UI tests; screenshot tests.
- **Build:** tests for use cases, repositories (a fake API + in-memory Room) and ViewModels (Turbine); a Compose UI test for adding an expense; Roborazzi screenshots of key screens; backend integration tests for auth, the ledger and sync; `:core:testing` with shared fakes; CI must pass before any merge.
- **Minimum:** ViewModel + ledger tests.
- **Interview payoff:** "How do you test ViewModels and Flows?"

* [ ] **Done when:** auth, adding an expense, offline sync and balances are covered, and CI finishes in about 10 minutes.

### Week 13 (1 Mar) — Release pipeline and Play setup

- **Learn:** upload key vs app signing key; AAB; a versionCode strategy; Play tracks (internal, closed, open, production); CI secrets.
- **Build:** release signing from GitHub Secrets; versionCode from the CI run number; `main` → `stagingRelease` to App Distribution; a `v*` tag → signed `prodRelease` AAB → Play internal track (Gradle Play Publisher); the store listing; a privacy policy page; the Data safety form; in-app "Delete account" plus a web deletion page; a closed test with 15–20 testers.
- **Why 15–20 testers:** you need 12 who stay opted in for 14 days in a row, and testers who drop out early don't count.
- **Minimum:** a manually uploaded signed AAB + the closed test started; automate next week.
- **Interview payoff:** "Walk me through your release process."

* [ ] **Done when:** pushing a tag puts a signed AAB on the internal track with no manual steps, and the closed test is running.

### Week 14 (8 Mar) — Performance and security

- **Learn:** R8 keep rules; Baseline Profiles; Macrobenchmark; StrictMode; LeakCanary; OWASP API basics; rate limiting.
- **Build:** measure cold start with Macrobenchmark, add a Baseline Profile, measure again; LeakCanary and StrictMode in `dev`; Remote Config with `min_supported_version` and the kill switches; backend rate limits (Bucket4j + Redis) on auth and write endpoints, with Redis added to `compose.yaml` now that it has a user (Redis or Valkey, decided in the Week 14 doc); Dependabot; a nightly Postgres backup plus one test restore. Stretch: a Play Integrity check on sign-in.
- **Minimum:** the Baseline Profile + before/after numbers.
- **Interview payoff:** "How did you improve startup time?" — answered with your own numbers.

* [ ] **Done when:** the README shows before/after startup numbers and the core flows have no leaks.

### Week 15 (15 Mar) — LLM basics and the quick-add parser; v1.0 launch

- **Learn:** tokens, context window, temperature, system prompts, structured output and cost per call; Spring AI `ChatClient`; running local models with Ollama.
- **Build:** a backend `ai` package; `ChatClient` per profile (Ollama locally, a hosted model in staging and prod); `POST /ai/quick-add/parse` turns text into an `ExpenseDraft` JSON (amount, description, payer, participants matched to members, split), checked against a schema and retried or rejected if invalid; tokens and latency logged; a per-user daily token budget.
- **Release:** the 14-day closed test ends → apply for production → staged rollout of v1.0, the core app.
- **Minimum:** English inputs only.
- **Interview payoff:** "How do you get reliable JSON out of an LLM?"

* [ ] **Done when:** "1200 cab me and Priya" and Hinglish such as "kal dinner 2400, sab mein barabar" both produce valid drafts.

### Week 16 (22 Mar) — Quick add on Android, with on-device AI

- **Learn:** `SpeechRecognizer`; on-device vs cloud trade-offs; checking whether Gemini Nano is available; graceful fallback.
- **Build:** a quick-add bar (text + mic) → an editable draft card → the user confirms, so AI never saves on its own; on supported phones try Gemini Nano first, otherwise the backend; offline → the manual form; the `ai_enabled` flag hides every AI entry point.
- **Minimum:** the cloud path only.
- **Interview payoff:** "On-device vs cloud AI — how did you decide?"

* [ ] **Done when:** quick add works on your phone, airplane mode falls back to the manual form, and turning the flag off hides AI.

### Week 17 (29 Mar) — Receipt scanning; v1.1

- **Learn:** OCR vs multimodal models; prompt injection; checking AI output with plain arithmetic; privacy.
- **Build:** CameraX capture → ML Kit text recognition on the phone → OCR text to `POST /ai/receipts/parse` → a `ReceiptDraft` (items, tax, total). The OCR text is wrapped as untrusted data, and this call gets no tools. Check items + tax ≈ total and flag mismatches; the user assigns items to people, which creates an exact-split expense. Release v1.1.
- **Minimum:** total and date only, no line items.
- **Interview payoff:** "How do you defend against prompt injection?"

* [ ] **Done when:** 8 of 10 real receipts give the right total, and a receipt with an "ignore your instructions" line changes nothing.

### Week 18 (5 Apr) — Evals

- **Learn:** golden datasets; metrics (exact match on totals, field-level accuracy); regression-testing prompts; when LLM-as-judge is acceptable.
- **Build:** 40 receipts and 60 quick-add sentences (English + Hinglish) with expected outputs; an eval runner (JUnit tests tagged `eval`) that prints accuracy per prompt and model version; a manually triggered GitHub Action to run evals, which keeps cost under control; a results table in the README.
- **Minimum:** 20 receipts + the runner.
- **Interview payoff:** "How do you know your AI feature actually works?"

* [ ] **Done when:** you can state a result such as "totals correct: 37/40 with prompt v3 on model A".

### Week 19 (12 Apr) — Ask Hisaab: tool calling and streaming; v1.2

- **Learn:** tool calling and the agent loop; permission checks inside tools; chat memory; server-sent events (SSE).
- **Build:** tools `getBalances`, `getExpenses(filters)` and `getSpendSummary(groupBy)`, each scoped to the signed-in user; `ChatClient` with tools and memory; `POST /ai/chat` streamed over SSE; an Android chat screen with streaming text (OkHttp SSE), suggested questions and result cards. Release v1.2.
- **Minimum:** answers without streaming.
- **Interview payoff:** "Explain tool calling"; "How do you stream LLM output to a phone?"

* [ ] **Done when:** "How much did I spend on food in the Goa trip?" matches the balances screen to the paisa.

### Week 20 (19 Apr) — Buffer 2

- Finish anything that slipped.
- Mock HLD: "Design Hisaab's backend for 1M users" in 45 minutes, out loud — caching, read replicas, sync fan-out, AI cost.
- Update the ADRs and the README's architecture section.

* [ ] **Done when:** you're caught up and the mock is written up in your learning log.

## Weeks 21–26: agents, RAG, MCP and launch

The last stretch adds the features that make Hisaab stand out, then ships v2.0 and packages the project for interviews.

### Week 21 (26 Apr) — Semantic search with pgvector

- **Learn:** embeddings; cosine similarity; pgvector indexes; hybrid search (vectors + filters); when RAG is the wrong tool.
- **Build:** enable pgvector with a Flyway migration; embed expense descriptions and notes asynchronously after each write; `GET /search?q=` with group and date filters; a `searchExpenses` tool for Ask Hisaab; an Android search screen.
- **Minimum:** the search endpoint without the chat tool.
- **Interview payoff:** "When would you use RAG vs tool calling?"

* [ ] **Done when:** "beach shack dinner" finds the right expense even with different wording, while totals still come from SQL tools.

### Week 22 (3 May) — Settle agent with human confirmation

- **Learn:** the propose → confirm → execute pattern; state machines; audit logs; idempotent actions; spend limits.
- **Build:** a `SettlementProposal` (proposed → confirmed, rejected or expired); agent tools can only create proposals; confirming needs the user in the app (BiometricPrompt); per-user limits; an audit log of every agent action. Android: a proposals screen → confirm → UPI deep link (best effort) → mark settled.
- **Stretch:** the phone signs a server challenge with a Keystore key that requires biometric auth, so the server can verify the confirmation itself.
- **Minimum:** proposals + manual confirm.
- **Interview payoff:** "How do you make AI agents safe around money?"

* [ ] **Done when:** a test proves the LLM has no path to a confirmed settlement without the user.

### Week 23 (10 May) — MCP server

- **Learn:** MCP basics (tools, resources, transports); Spring AI's MCP server annotations such as `@McpTool`; scoped tokens.
- **Build:** an MCP server with read-only tools (balances, recent expenses, spend summary) plus `proposeSettlement`; personal access tokens with scopes, created and revoked from a "Connected apps" screen.
- **Stretch:** expose "add expense" through Android AppFunctions. It's still an experimental preview, and testing with Gemini needs a developer-preview signup ([AppFunctions overview](https://developer.android.com/ai/appfunctions)).
- **Minimum:** one read-only tool working end to end.
- **Interview payoff:** "What is MCP, and why does it matter?"

* [ ] **Done when:** an external MCP client, such as Claude Desktop, answers "What do I owe in the flat group?" through your server.

### Week 24 (17 May) — AI ops: cost, privacy and dashboards

- **Learn:** token budgets; caching; masking personal data; observability for LLM calls.
- **Build:** enforce per-user daily budgets; cache repeated questions; mask phone numbers and UPI IDs before any LLM call; a dashboard of tokens per day, cost per day, p95 latency and error rate; a kill-switch drill that turns AI off in prod through Remote Config and the backend flag.
- **Minimum:** budgets + kill switch.
- **Interview payoff:** "How do you control LLM cost and latency in production?"

* [ ] **Done when:** the dashboard is live and the kill switch disables AI within minutes.

### Week 25 (24 May) — Shared Kotlin module, Hindi and accessibility

- **Build:** move `Money`, `SplitStrategy` and `DebtSimplifier` into a Kotlin Multiplatform module (`commonMain` + tests) for the JVM plus one more target (JS or Wasm; iOS needs a Mac); Hindi strings; a TalkBack, contrast and touch-target pass; an optional Glance widget ("You owe ₹X").
- **Interview payoff:** "Have you used Kotlin Multiplatform?"

* [ ] **Done when:** the shared module's tests pass on both targets and the accessibility issues are fixed.

### Week 26 (31 May) — v2.0 launch and portfolio

- **Build:** a staged rollout of v2.0 (agent, search, MCP); the README written as a design doc (architecture, ADRs, metrics); a 2-minute demo video; a LinkedIn or blog post; resume bullets with numbers; six STAR stories from the project.
- **Metrics to collect:** active users, crash-free rate, cold-start time, eval accuracy, p95 AI latency, cost per request.

* [ ] **Done when:** the Play Store link, README and video are on your resume.

## Definition of done and learning log

A week counts as done only when all six of these are true:

- The code is on a branch and merged through a PR.
- CI is green (lint + tests).
- New logic has tests.
- It runs on your real phone in the right flavor.
- You can explain every changed file out loud.
- The learning-log entry is written.

**Learning log template** — keep it in `docs/learning-log.md`; it becomes your interview notes.

```markdown
## Week N — <title>
What I built:
Why this design:
Trade-off I accepted:
What broke and how I fixed it:
Interview question this answers, and my 60-second answer:
```

## Risks, scope cuts and buffers

The biggest risk is time, so the plan has two buffer weeks and a fixed order for what to cut.

| Risk | What we do |
| --- | --- |
| Work or interviews eat a week | Do that week's Minimum; use the buffer weeks (11 and 20); never skip the PR or tests |
| Stuck on a design for 30+ minutes | Send me your half-done attempt; I ask questions first, then show |
| Code you don't understand creeps in | Retype it and explain it back; no merge until you can |
| AI costs grow | Ollama locally, per-user budgets, the kill switch |
| Gemini Nano isn't on your phone | Cloud is the main path; on-device is a bonus |
| Not enough Play testers | Invite 15–20 friends and colleagues in Week 13 |
| Motivation dips | Real users from Week 10; demo to friends every few weeks |

**If we fall behind, cut Could first, then Should. Must stays.**

- **Must:** Weeks 1–14 (core app, production setup), the v1.0 release, quick add and Ask Hisaab
- **Should:** receipt scanning, evals, semantic search, the settle agent
- **Could:** the MCP server, AppFunctions, the shared Kotlin module, the widget

## Sources

- [Play testing requirements for new personal accounts](https://support.google.com/googleplay/android-developer/answer/14151465)
- [Play account deletion requirements](https://support.google.com/googleplay/android-developer/answer/13327111)
- [AGP 9.0 release notes](https://developer.android.com/build/releases/agp-9-0-0-release-notes)
- [Jetpack Security release notes](https://developer.android.com/jetpack/androidx/releases/security)
- [Jetpack Navigation 3 is stable](https://android-developers.googleblog.com/2025/11/jetpack-navigation-3-is-stable.html)
- [Spring AI 2.0.0 GA release post](https://spring.io/blog/2026/06/12/spring-ai-2-0-0-GA-available-now/)
- [AppFunctions overview](https://developer.android.com/ai/appfunctions)
