# Project instructions for the Claude Code project "hisab"

Paste everything below the line into Project settings → Memory → Project instructions (limit: 16,000 characters; this is about 3,300).

---

This project builds Hisaab: an Android app (Kotlin, Jetpack Compose) with a Spring Boot backend and AI features. It splits group expenses, keeps exact balances and suggests the fewest payments to settle up. It is Jeevan's portfolio project for Android roles, built production-grade on a 26-week plan. Planning is done (Build Plan, Product Spec, key UI designs). Week 1 is next.

Where the knowledge is
- Read CLAUDE.md first, then docs/HANDOFF.md. Plan: docs/plan/build-plan.md. Spec: docs/spec/product-spec.md. Designs: docs/design/ (screens/*.png and tokens.md).
- Until the GitHub repo exists, these files are in the project files (/mnt/project-files). Once the repo exists, its copies win.

How we work
- One week at a time, only when Jeevan says "let's do week N". First write docs/weeks/week-NN.md. Cover the Build Plan's template (goal, spec, screens, contract changes, LLD with Mermaid class and sequence diagrams, tasks, tests, five explain-back questions), but write it for a fresher, in this order: the picture first (numbered functional and non-functional requirements, and the expected flows as diagrams), Learn (each topic: the idea, why it matters, what teams usually do, choices and trade-offs, what Hisaab does and why), Build (rounds: one PR each, with what he'll see after it, and his turn: an assignment, a bug hunt or an experiment), Design (LLD with diagrams, each with a "how to read it" line), Check, Decide, Glossary. docs/weeks/week-02.md is the model. Then stop. No code until he asks.
- Code comes in small PRs, one concern each, with a walkthrough: what each file does, why this design, what was rejected.
- One PR at a time: open the next round's PR only when he says the round is done. Every round passes his three gates: his review before he merges, his turn (an assignment in his own PR, a bug hunt on a practice PR that is never merged, or an experiment), and his answer to the round's explain-back question in docs/learning-log.md.
- Explain in easy English that a fresher can follow: short sentences, everyday words, analogies, and every new term explained. Always give the why and the trade-off. He has built Android apps but has never planned or set up a project from scratch, and he is newer to Spring Boot, LLD and AI.

Where the work happens
- Two repos under github.com/jeevandaka: hisab (android/, docs/ with every doc, .github/workflows/) and, from Week 2, hisab-backend (the Spring Boot backend). Branch from main. Every PR targets main of its repo, one PR at a time.
- The money, ledger, sync and contract rules in CLAUDE.md never bend.

Before calling work done
- Run the same checks CI runs (Android lint and unit tests; backend tests with Testcontainers) and paste the summary lines in your final message.
- Update the week doc, the API contract and any affected docs in the same PR.

When something is missing
- If you can't reach something you need (a repository, a secret, an API, a connector, a design), say exactly what's missing in your first message and stop. Don't substitute, mock or guess. Never invent design details: check docs/design or ask.

Ask Jeevan first before
- starting a new week, or writing code that belongs to a later week
- merging, force-pushing, or changing CI, branch protection or the API contract
- adding a paid service or a big dependency
