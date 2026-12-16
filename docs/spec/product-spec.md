# Hisaab — Product Spec and Delivery Playbook

3 Dec 2026 · @Jeevan

> Exported from claude.ai on 4 Dec 2026 ([original](https://claude.ai/artifact/2CFcnDKJrJribRyhLX5puQ)). This repo copy is now the source of truth; diagrams that were embedded in the original are marked as placeholders.

## In one page

Hisaab is an Android app that splits shared expenses for friends, flatmates and trip groups. It works offline, keeps exact balances in paise, suggests the fewest payments to settle up, and uses AI to save typing — the AI drafts, you confirm.

| Topic | Answer |
| --- | --- |
| **Problem** | Shared costs get messy: who paid, who owes what, and how to settle without ten transfers. |
| **Users** | Trip groups, flatmates, couples and lunch groups in India who settle over UPI or cash. |
| **Core promise** | Add an expense in seconds, always know who owes whom, settle in the fewest payments. |
| **AI promise** | Say "1200 cab, me and Priya", scan a receipt, or ask "how much did I spend on food?" |
| **Platforms** | Android phone app + Spring Boot backend. No iOS or web in scope. |
| **Releases** | v1.0 core app (week 15) · v1.1 quick add + receipts (week 17) · v1.2 Ask Hisaab (week 19) · v2.0 settle agent, search, MCP (week 26) |

## Scope: goals, non-goals and releases

v1.0 is a complete, reliable expense splitter; AI arrives in v1.1 and v1.2, and the stand-out features in v2.0.

**Goals**

- A new user creates a group, adds an expense and sees who owes whom in under a minute.
- Balances are always exact: every group's balances sum to zero, to the paisa.
- The app works offline and syncs without duplicates.
- AI saves typing but never saves or moves money without the user's confirmation.
- The project shows production habits: environments, CI/CD, tests, monitoring and a real Play Store release.

**Non-goals, on purpose**

- **Moving real money.** Settle-up opens the user's UPI app or records cash. Holding users' money needs regulatory approval, and the learning goals don't need it.
- **Several currencies.** INR only; conversion adds work that teaches little here.
- **iOS and web apps.** The shared Kotlin module in Week 25 keeps that door open.
- **Bank linking or SMS reading.** Privacy risk, strict Play rules on SMS access, and heavy setup.
- **Ads, subscriptions or in-app payments.**

**What each release contains**

| Release | Week | Contains | Done when |
| --- | --- | --- | --- |
| v1.0 | 15 | Sign-in, groups, invites, expenses (equal, exact, percent), balances, settle-up suggestions, settlements, activity feed, offline sync, notifications, account deletion | Live on the Play Store after a 12-tester closed test |
| v1.1 | 17 | Quick add by text or voice (on-device when possible), receipt scan | 8 of 10 test receipts parse correctly |
| v1.2 | 19 | Ask Hisaab chat with tool calling and streaming | Answers match the balances screen exactly |
| v2.0 | 26 | Smart search, settle agent with confirmation and limits, MCP server, Hindi, accessibility pass | Launched, with a README and a demo video |

## Features

22 features: 14 make up v1.0, the AI features land in v1.1 and v1.2, and the stand-out ones in v2.0. If we fall behind, Could goes first, then Should.

| Feature | What it does | Priority | Release |
| --- | --- | --- | --- |
| Sign in with Google | One-tap sign-in, no passwords | Must | v1.0 |
| Groups | Create a trip, home, couple or other group with a name and icon | Must | v1.0 |
| Invite and join | Share a link, code or QR; friends join in one tap | Must | v1.0 |
| Add expense | Amount, description, who paid, who shares; split equal, exact or percent | Must | v1.0 |
| Edit and delete | Fix mistakes; history shows who changed what | Must | v1.0 |
| Balances | Per group and overall: "you owe ₹X", "you're owed ₹Y" | Must | v1.0 |
| Settle-up suggestions | The fewest payments that clear the group | Must | v1.0 |
| Record a settlement | Cash or UPI; the UPI link opens the user's UPI app | Must | v1.0 |
| Activity feed | Who added, edited or settled what, newest first | Must | v1.0 |
| Offline mode | Add and edit without internet; syncs later, no duplicates | Must | v1.0 |
| Account deletion | In the app and on the web (a Play requirement) | Must | v1.0 |
| Push notifications | "Priya added ₹1,200 · Cab" | Should | v1.0 |
| Categories | Food, travel, rent and more, for summaries | Should | v1.0 |
| App lock | Optional fingerprint or face lock | Could | v1.0 |
| Quick add | "1200 cab me and Priya" becomes a draft you confirm | Must | v1.1 |
| Receipt scan | Photo → items and total → assign items to people | Should | v1.1 |
| Ask Hisaab | Chat that answers questions about your spending | Must | v1.2 |
| Smart search | Find expenses by meaning, not exact words | Should | v2.0 |
| Settle agent | "Settle the Goa trip" → proposed payments you confirm | Should | v2.0 |
| Hindi + accessibility | Hindi text; TalkBack, contrast, touch targets | Should | v2.0 |
| MCP server | Outside AI assistants read your balances with a token you control | Could | v2.0 |
| Home-screen widget | "You owe ₹X" at a glance | Could | v2.0 |

## App map

*[Diagram in the Claude Doc: Hisaab app map · v1.0 screens]*

Group detail is the hub: adding, settling and reading expenses all start there. An invite link opens a join screen that lands in the group; Ask Hisaab joins the tabs in v1.2.

## Key user journeys

These six journeys drive the screen designs and the order we build in.

**1. First-time user — target: first expense in under 60 seconds**

1. Open the app → welcome screen → "Continue with Google".
2. The empty Groups screen offers "Create your first group".
3. Name it ("Goa Trip"), pick a type and an icon.
4. Share the invite link on WhatsApp.
5. Tap + → add the first expense → see "You're owed ₹800".

**2. Joining from an invite**

1. Tap the invite link → the app opens a "Join Goa Trip?" screen showing the group and its members.
2. Sign in if needed → Join → land in the group.
3. No app installed? The link opens a small web page with a Play Store button and the invite code.

**3. Adding an expense — the most-used flow**

1. Tap + inside a group.
2. Enter the amount and description. "Paid by" defaults to you; participants default to everyone.
3. Pick the split: equal (default), exact or percent. Each share updates live, and Save stays disabled until it adds up.
4. Save → the expense appears instantly (saved on the phone first) and syncs in the background.

**4. Settling up**

1. Open Balances → Settle up → see the suggested payments.
2. Tap "Pay ₹400 to Rahul" → the UPI app opens with the amount filled, or choose "Paid in cash".
3. Confirm → the settlement is recorded and balances update for everyone.

**5. AI quick add (v1.1)**

1. Tap the mic or type "1200 cab me and Priya".
2. A draft appears: ₹1,200 · Cab · paid by you · split with Priya.
3. Edit if needed → confirm → saved like any other expense.

**6. Ask Hisaab (v1.2)**

1. Ask "How much did I spend on food in Goa?"
2. The answer streams in, with a small card listing the matching expenses.

## Screens

17 screens in total; 11 ship in v1.0. Stage 1 builds a clickable shell with fake data, and each screen becomes real in the stage shown.

| # | Screen | Purpose | Key parts | Empty or error state | Stage |
| --- | --- | --- | --- | --- | --- |
| 1 | Welcome + sign in | First impression and sign-in | Illustration, three value lines, Google button | Sign-in failed → message + retry | 2 |
| 2 | Groups (home) | All groups at a glance | Overall balance card, group cards with balances, + button | No groups → "Create your first group" | 3 |
| 3 | Create or edit group | Start a group | Name, type chips, icon picker | Empty name → inline error | 3 |
| 4 | Invite and join | Bring friends in | Share link, code and QR; join screen with a group preview | Expired invite → explain and ask for a new one | 3 |
| 5 | Group detail | The hub of a group | Header with your balance, Expenses and Balances tabs, members | No expenses → "Add the first expense" | 3–5 |
| 6 | Add or edit expense | Record spending | Amount pad, description, paid by, participants, split picker with live shares | Doesn't add up → Save disabled + hint | 4 |
| 7 | Expense detail | One expense in full | Shares per person, who added or edited, edit and delete | Deleted → "removed by Priya" note | 4 |
| 8 | Balances | Who owes whom | Member balances, Settle up button | All settled → small celebration | 5 |
| 9 | Settle up | Clear the debts | Suggested payments, Pay via UPI, Paid in cash | No UPI app → cash option | 5 |
| 10 | Activity | Recent changes everywhere | Paged feed grouped by day | Nothing yet → short explainer | 7 |
| 11 | Account and settings | Profile and controls | UPI ID, notifications, app lock, delete account, sign out | — | 2, 8 |
| 12 | Quick add sheet | AI draft from text or voice | Input with mic, draft card, confirm | AI off or offline → manual form | 9 |
| 13 | Receipt scan | Photo to items | Camera, detected items, assign to people | Unreadable → retake or enter manually | 10 |
| 14 | Ask Hisaab | Questions about your money | Streaming answers, suggested questions, result cards | Offline → "needs internet" | 11 |
| 15 | Search | Find by meaning | Search box, results list | No results → suggestions | 12 |
| 16 | Settle proposals | The agent's suggested payments | Proposal cards, confirm with fingerprint | Expired → refresh | 13 |
| 17 | Connected apps | Tokens for outside AI apps | Token list, create, revoke | None yet → explainer | 14 |

## Look and feel

Simple, friendly and fast: one clear action per screen, big readable amounts, and motion that shows what changed.

**Design principles**

1. **Money first:** the balance is the biggest thing on every money screen.
2. **One main action per screen:** Add expense on a group, Settle up on Balances.
3. **Colour has meaning:** green = you're owed, coral = you owe, grey = settled — always with words too, never colour alone.
4. **Instant feel:** save on the phone first, animate in, sync quietly.
5. **Delight in small doses:** a short celebration when a group is fully settled, not confetti everywhere.

**Visual system**

| Element | Direction | Why |
| --- | --- | --- |
| Base | Material 3 with a custom Hisaab theme | Familiar patterns and built-in accessibility, without the stock look |
| Brand colour | One accent (indigo #4F46E5 in the designs; teal or orange still possible) | A calm, trustworthy feel for money |
| Money colours | Fixed green and coral; dynamic colour off | Owe and owed must look the same on every phone |
| Type | One sans-serif family with tabular figures for amounts | Amounts line up in lists |
| Shape and spacing | Rounded cards (16–24 dp corners), 8 dp spacing grid | Modern, friendly, easy to scan |
| Icons | Material Symbols Rounded | Matches Material 3 |
| Empty states | Small illustrations with one next step | Empty screens teach what to do |
| Dark mode | Supported from day 1 | Expected, and cheap to do early |

**Motion: what moves, and why**

| Where | Animation | Why |
| --- | --- | --- |
| Opening a group | The group card expands into the group header (shared element) | Shows where you came from |
| Adding an expense | The new row slides in; the balance counts to its new value | Confirms what changed |
| Split picker | Shares re-flow with a spring when the split type changes | Makes the maths visible |
| All settled | A short check-mark celebration | Rewards the goal moment |
| Offline items | A small "pending sync" badge that fades when synced | Honest about offline state |
| AI answers | Text streams in; result cards fade up | Feels fast while the model works |
| Save and settle | A light haptic tap | Physical confirmation |

Most transitions take 150–300 ms, nothing blocks input, and all motion respects the system "remove animations" setting.

**Accessibility:** 48 dp touch targets, text contrast of at least 4.5:1, a TalkBack label on every icon button, amounts read aloud correctly ("400 rupees"), and layouts that survive 200% font size.

**How the UI designs get made — your choice**

- **Option A, Claude Design canvas (chosen):** I draw the screens here as editable artboards in light and dark; you comment on them and can export images or a PDF. Fastest.
- **Option B, Figma:** you design in Figma and connect the Figma connector, so I can read your frames and build from them. Going by its tools, it reads designs and draws FigJam diagrams; it can't draw app screens itself. Slower, but you'd learn Figma.
- **Either way, Stage 0 covers** the design tokens (colour, type, spacing), six key screens (Welcome, Groups, Group detail, Add expense, Balances, Settle up) and the motion notes. Every other screen is designed in the stage that builds it.

Decided 3 Dec: Option A. [Hisaab — Key Screens and Design System](https://claude.ai/artifact/Fso2x14NbXwSsAJt9k4SW9) holds the six key screens, two dark-mode screens and the design system.

## Setup decisions

These 15 choices are fixed before Week 1, each with the reason and the cost you accept. Each big one later gets a one-page ADR in the repo.

| Decision | Choice | Why | Trade-off |
| --- | --- | --- | --- |
| App platform | Native Android (Kotlin + Compose) | Matches the Android roles you're targeting; deepest learning | No iOS; the shared Kotlin module in Week 25 keeps that door open |
| Cross-platform frameworks | Not used (no Flutter or React Native) | Android interviews test native skills | Slower if iOS were ever needed |
| Backend | Java + Spring Boot 4 | Keeps your Java backend option strong; very common in Indian backend jobs | Two languages to maintain (Kotlin + Java) |
| Repos | Two, changed 16 Dec 2026 ([ADR 0002](../adr/0002-separate-repos.md)): `hisab` for the Android app and every doc, `hisab-backend` for the backend | Each side can be studied on its own, one PR at a time | A change to both sides takes two PRs; the API contract keeps them in step |
| Sign-in | Google sign-in → our own JWTs (access + refresh) | No passwords to store; teaches real token design | Users need a Google account |
| Data on the phone | Offline-first; Room is the source of truth | Works on bad networks; a core interview topic | Sync and conflicts are harder |
| Money | `Long` paise, never floating point | Exact maths, no rounding bugs | Format for display everywhere |
| Ledger | Append-only double-entry records | Balances are provable and every edit is audited | More rows than storing balances |
| API style | REST + JSON, versioned `/api/v1`, contract-first (OpenAPI) | Most common; the contract keeps both sides in sync | Less flexible than GraphQL for custom screens |
| Live updates | FCM push nudges + pull sync, no WebSocket | Battery-friendly and simpler | Updates arrive in seconds, not instantly |
| Hosting | One small VM, Docker Compose, Caddy | Cheap, and teaches real ops | You patch and monitor the VM yourself |
| Cloud AI | Spring AI; local model in dev, hosted model in staging and prod | The provider changes by config | Local models are weaker at tool calling |
| On-device AI | Gemini Nano where available, cloud fallback | Privacy and offline use on supported phones | Most phones need the fallback |
| Design system | Material 3 + custom theme | Accessible defaults, faster to build | Extra work to avoid a stock look |
| App services | Firebase: Crashlytics, Analytics, Remote Config, FCM | One SDK family with a free tier | Tied to Google for these pieces |

## Build stages: the order and why

16 stages, each building on the last, so the app always runs. The weeks match the roadmap in [Build Plan](../plan/build-plan.md).

| Stage | Weeks | What ships | Needs first | Why here |
| --- | --- | --- | --- | --- |
| 0 · Product and design | Now (3–6 Dec) | This spec, the key UI designs, the decisions | — | Decide what to build before building |
| 1 · Foundations | 1–3 | Repo; Android skeleton with flavors; design system in Compose; backend skeleton; CI; money and split logic; API contract + mock server; clickable app shell with fake data | 0 | Everything later plugs into this |
| 2 · Sign-in | 4 | Google sign-in, tokens, session, basic profile | 1 | Every API call needs a user |
| 3 · Groups | 5 | Create, invite, join, members, group detail | 2 | Expenses live inside groups |
| 4 · Expenses | 6 | Add, edit, delete, splits, expense detail | 3 | The core action |
| 5 · Balances and settle-up | 7 | Ledger, balances, suggestions, settlements, UPI link | 4 | Needs expenses to balance |
| 6 · Offline and sync | 8–9 | Room as the source of truth, outbox, pull sync, conflicts | 4, 5 | Learned best once the online flow works; costs a small refactor |
| 7 · Activity and notifications | 10–11 | Feed, push, polish, first 5 users | 6 | Needs sync events to show and push |
| 8 · Hardening and v1.0 | 12–15 | Tests, release pipeline, performance, security, Play launch | 7 | Launch only what's solid |
| 9 · AI quick add | 15–16 | Text or voice → draft, on-device first | 8 | Builds on the add-expense form |
| 10 · Receipts and evals | 17–18 | Receipt scan, eval set | 9 | Reuses the AI pipeline |
| 11 · Ask Hisaab | 19–20 | Chat with tools and streaming | 10 | Needs trusted data and the AI layer |
| 12 · Smart search | 21 | Embeddings, pgvector search | 11 | Adds a tool to the chat |
| 13 · Settle agent | 22 | Proposals, biometric confirm, limits | 11, 12 | The most sensitive AI feature goes last |
| 14 · MCP server | 23 | Outside AI apps read your data with tokens | 11 | Reuses the same tools |
| 15 · v2.0 and portfolio | 24–26 | AI ops, shared Kotlin module, Hindi, accessibility, launch, README, video | 14 | Wrap up and show it |

**What changed from the original Weeks 1–3:** the LLD exercises moved out to your own practice. The foundation weeks now also build the design system, the API contract with a mock server, and a clickable app shell, so you see the whole app early.

## Frontend and backend in sync: contract first

For every feature we write the API contract before any code, so Android and backend can be built at the same time without guessing. The contract is one OpenAPI file listing every endpoint, request, response and error, with examples. With two repos (from Week 2), the contract is the bridge between them; the Week 3 doc decides which repo holds it.

*[Diagram in the Claude Doc: Contract-first loop · one feature]*

If integration shows the contract was wrong, the fix starts in the contract, never in just one side's code.

**Rules that keep the two sides in sync**

- **One source of truth:** one `openapi.yaml` file, in the repo that Week 3 picks now that the app and the backend live in separate repos. It changes only through a PR, before either side's code changes.
- **Android builds against a mock:** a mock server (for example Prism) serves the contract's examples, so screens work before the backend exists. Tests use OkHttp's MockWebServer.
- **The backend proves it matches:** springdoc publishes the live API description, and a CI check compares it with `openapi.yaml`; any difference fails the build.
- **Every error has one shape:** Problem Details (`type`, `title`, `status`, `detail`), so the app handles errors in one place.
- **Breaking changes need a new version:** removing or renaming a field means `/api/v2` or a deprecation period, because old app versions stay installed for months.
- **When it's written:** a skeleton contract in Stage 1, then each week's doc adds that stage's endpoints — after the screens are designed, before any code.

**Why this order:** the screens decide what data is needed, the contract fixes its shape, and then both sides build in parallel without blocking each other.

## How each week runs

I write most of the code; you make sure you can own it. Interviews test you, not me, so every round passes your gates before the next one starts. (Changed 16 Dec 2026 at your request: the picture first, one PR at a time, and your turn in every round. [Week 2's doc](../weeks/week-02.md), Part 0, shows it.)

**The weekly loop**

1. **You say "let's do week N".** I write the week doc. It starts with the picture: what the week must do, as numbered functional and non-functional requirements, and the expected flows as diagrams. Then come the learning topics, the rounds, the LLD (class and sequence diagrams), the tests and five explain-back questions.
2. **You read and question it** until the what and the why are clear. No code yet.
3. **One round at a time.** A round is one small PR from me, with the requirements it covers, a picture of its flow and a walkthrough: what each file does, why this design, which alternatives were rejected. I open the next PR only when you say the round is done.
4. **Gate 1 — review:** you review the PR like a teammate, with at least three questions or comments, before you merge it.
5. **Gate 2 — your turn:** every round ends with a task: an **assignment** (real code in your own PR, which I review), a **bug hunt** (a practice PR that hides one real bug: you find the root cause and fix it with a test, and it's never merged) or a short **experiment**. It proves you can work in the code without me.
6. **Gate 3 — explain back:** each of the week's five questions belongs to a round. You answer it in your own words in the learning log when that round is done. A shaky answer means we revisit before the next round.
7. **Demo:** CI green in each repo, the app running on your phone (or the backend on your laptop), the week's box ticked.

**Your time (about 11–14 hours a week, so a week may run longer than seven days)**

| Activity | Hours |
| --- | --- |
| Read and question the week doc | 2–2.5 |
| Review PRs and walkthroughs | 3 |
| Your turns: assignments, bug hunts and experiments | 4–6 |
| Explain-back answers and learning log | 1 |
| Test on your phone or laptop, and demo | 1 |

**What I won't do:** merge code you haven't reviewed, skip tests to go faster, or change the contract without updating the docs.

## Documents: what gets written and when

Three documents come before Week 1 (the Build Plan, this spec and the key UI designs). After that there is one doc per week, plus files that live in the repo.

| Document | When | What it holds | Where |
| --- | --- | --- | --- |
| [Build Plan](../plan/build-plan.md) | Done | Roadmap, architecture, production setup, tech stack | Repo: `docs/plan/build-plan.md` |
| Product Spec (this doc) | Now, Stage 0 | Scope, features, flows, screens, look and feel, decisions, stages, process | Repo: `docs/spec/product-spec.md` |
| UI designs | Stage 0 for the key screens, then each stage | Screens in light and dark, components, motion notes | [Claude Design canvas](https://claude.ai/artifact/Fso2x14NbXwSsAJt9k4SW9) · Repo: `docs/design/` |
| API contract | Skeleton in Stage 1, grows each stage | `openapi.yaml`: endpoints, schemas, errors, examples | One of the two repos, decided in Week 3 |
| Week N doc | When you say "let's do week N" | Goal, spec, screens, contract changes, LLD, tasks, tests, explain-back questions | One doc per week |
| ADRs | When a big decision is made | Context, decision, alternatives, consequences — one page each | Repo: `docs/adr/` |
| Learning log | Every week | In your words: what, why, trade-off, interview answer | Repo: `docs/learning-log.md` |
| README | Grows; final in Week 26 | Overview, architecture, setup, metrics | Repo root |

## Open decisions for you

The key screens are drawn. Answer the three open items below, and Stage 0 is done. Then say "let's do week 1".

- [x] **UI design tool:** Claude Design canvas, chosen 3 Dec.
- [ ] **Name and accent colour:** keep "Hisaab"? The designs use indigo: teal was too close to the green for money you get back, orange to the coral for money you owe. OK?
- [x] **Weekly gates:** changed 16 Dec at your request: the picture first, one PR at a time, and your turn (an assignment, a bug hunt or an experiment) in every round. See "How each week runs".
- [ ] **Start date:** Week 1 on 7 Dec 2026, or later?
