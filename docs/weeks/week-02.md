# Week 2 — The backend skeleton and the money rules

**Version 2** · written Wed 16 Dec 2026, revised the same day after Jeevan's feedback · planned from Mon 14 Dec 2026; with the new way of working it likely runs 8 to 10 days (decision 9 in Part 5)
**Status:** waiting for Jeevan to read and question it. **No code until he asks for it.** Until he says otherwise, the open decisions in Part 5 follow the recommendations.
**The model for this doc:** `docs/weeks/week-01.md`, plus a new Part 0 that comes first.

## Start here

> **What changed in version 2, after your feedback**
>
> - **The picture first.** A new Part 0 lists what this week must do (the functional requirements) and draws the expected flows, before any learning.
> - **Two repos.** The backend gets its own repo, `hisab-backend`. `hisab` keeps the Android app and every doc (Topic 14, Plan update 4).
> - **One PR at a time.** I open the next PR only when you've finished the current round (Part 0.3, Plan update 5).
> - **Your turn, in every round.** Two PRs of your own, three bug hunts and three short experiments (Part 2), with a new Topic 15 on how to find and fix a bug.
> - The gates follow the rounds (Part 4), and Part 5 has three new decisions.

### This week in one picture

Week 1 built the foundation of the house: the app's skeleton, its look and its checks. Week 2 does two separate things.

**1. The kitchen behind the restaurant: the backend.** The phone app is the dining room, the part people see. The **backend** is the kitchen: a program on an always-on computer that keeps the one shared record of every group's money, so that Rahul's phone, Priya's phone and yours all agree. This week we build an empty kitchen with its safety kit, and no dishes yet:

- **Its own address:** the backend lives in its own repo, `hisab-backend`, next to the app's repo, `hisab`.
- **The building:** Spring Boot, the Java framework the backend runs on.
- **The store room:** PostgreSQL, the database, running in Docker on your laptop.
- **A logbook of every change to the store room's shelves:** Flyway migrations.
- **An "Open" sign:** a health check that says whether the backend is OK.
- **One standard complaint form:** every error comes back in the same shape, called Problem Details.
- **A number on every order ticket:** a request ID on every log line, so one request's story can be found among thousands of lines.
- **A menu board:** Swagger UI, a web page that lists the backend's addresses.
- **An inspector at the kitchen door:** the backend repo's own CI check, `backend`, like Week 1's `android` check in `hisab`.

**2. The cashier's rules: money logic, in the app.** How to hold money exactly, and how to split a bill so that not one paisa goes missing. This is the `Money` class and three ways to split a bill (equal, exact and percent), in a new pure Kotlin module, `:core:model`.

The two halves don't touch yet. They meet in Week 6, when the server checks the splits that the phone sends.

### By the end of the week you will have

1. A new repo, `hisab-backend`, with a Spring Boot 4.2 app, written in Java 25, that starts on your laptop with one command and brings its own PostgreSQL in Docker.
2. Three sets of settings, called **profiles**: `local`, `staging` and `prod`.
3. `/actuator/health` answering `UP`, with the database checked.
4. Errors in one standard shape, each carrying a request ID that also appears in the logs.
5. Swagger UI on your laptop.
6. Tests that start a real PostgreSQL in Docker, and the backend repo's own CI check, `backend`.
7. `:core:model` with `Money` and the equal, exact and percent splits, plus tests that prove ₹100 ÷ 3 is 3334 + 3333 + 3333 paise.
8. Two PRs of your own merged, three bugs found and fixed, and three experiments done.

No screen changes this week. There are no endpoints for groups or expenses yet: the API contract starts in Week 3, and the first real endpoint (sign-in) comes in Week 4.

### How to read this doc

| Part | What's in it | Time |
| --- | --- | --- |
| Start here | The goal and the map | 5 min |
| **Part 0: The picture first** | What the week must do, the expected flows, and how each round runs | 15 min |
| **Part 1: Learn** | 15 short topics. Topics 1 to 10 are the backend, 11 to 13 are money, 14 is the two repos, 15 is finding bugs | 100 to 120 min |
| **Part 2: Build** | The 9 rounds: one PR each, then your turn | 15 min |
| Part 3: Design | How the design was reached, with diagrams | 30 min |
| Part 4: Check | Tests, "done when", the gates, five questions | 10 min |
| **Part 5: Decide** | What I need from you | 5 min |
| Extras A to C, Glossary | Reference: versions, future seams, risks, a word list | When needed |

- Every topic in Part 1 has the same five parts: **the idea**, **why it matters**, **what teams usually do**, **choices and trade-offs**, and **what we do in Hisaab, and why**.
- Spring Boot, databases and Docker are newer to you than Android, so Topics 1 to 9 explain more than Week 1 did.
- Five boxes marked **Plan update** show where this doc changes the Build Plan, and why. They follow my recommendations until you say otherwise, and this doc's pull request updates the Build Plan to match.
- If a word is new, look it up in the **Glossary** at the end.

---

## Part 0: The picture first

Before any learning, here is what we're building and how it should behave. Keep this part open while you read the rest: every topic, round and test points back to it.

### 0.1 What this week must do

A **functional requirement** says what the system must do, written so that you can check it. A **non-functional requirement** says how well it must do it: exact, safe, tested. Each one has a number, so the rounds, the PRs and the tests can point at it.

**The money rules, in the app's `:core:model`**

| ID | It must… | An example you can check | Round |
| --- | --- | --- | --- |
| FR-1 | Hold every amount as a whole number of paise, above or below zero | ₹2,499.50 is 249950 paise; "you owe ₹400" is −40000 paise | 2 |
| FR-2 | Add and subtract exactly, and stop with an error rather than give a wrong number | ₹0.10 + ₹0.20 is exactly ₹0.30; the biggest possible amount plus 1 paisa is an error | 2 |
| FR-3 | Split a total equally, with shares that add up to exactly the total, and the extra paise going to the first people in the list | ₹100 between 3 people: 3334, 3333 and 3333 paise | 2, 3 |
| FR-4 | Split by exact amounts, and say how much is left to assign, or how much too much | ₹2,500 as ₹1,000 + ₹1,450: "₹50 left to assign" | 3 |
| FR-5 | Split by percent, to two decimal places, only when the percents add up to exactly 100% | ₹3,000 at 50%, 30% and 20%: ₹1,500, ₹900 and ₹600; percents that add up to 99.5%: "0.5% left" | 2 (your PR), 3 |
| FR-6 | Refuse a split that can't be right, with a reason the screen can show | A total of ₹0; nobody chosen; Rahul listed twice; a share below zero | 3 |

**The backend, in `hisab-backend`**

| ID | It must… | An example you can check | Round |
| --- | --- | --- | --- |
| FR-7 | Start with one command on your laptop, bringing its own database | `./gradlew bootRun` ends with "Started BackendApplication" | 4, 6 |
| FR-8 | Change the database only through numbered migration files, and refuse to start if one that has run was edited | `flyway_schema_history` shows version 1; an edited `V1` stops the start | 6 |
| FR-9 | Answer "are you alive?" and "are you ready?" so that the right action follows | With the database stopped, readiness is `DOWN` and liveness is still `UP` | 7 |
| FR-10 | Say which build is running | `/actuator/info` shows the version | 7 |
| FR-11 | Return every error in one standard shape, with no internals | `GET /api/v1/nope` gives a 404 in Problem Details; a crash gives a plain 500 | 8 |
| FR-12 | Give each request an ID that goes back to the caller and appears on every log line | The same ID in the `X-Request-Id` header, the error body and the log | 8 |
| FR-13 | List its addresses on a web page, on laptops and staging but not in production | `/swagger-ui.html` opens on your laptop, and is off with the `prod` settings | 7 |

**How well: the non-functional requirements**

| ID | It must be… | How we know |
| --- | --- | --- |
| NFR-1 | Exact: no floating point anywhere near money | `Money` takes and gives no `Double`; review |
| NFR-2 | Tested: every rule above has a test, and every PR runs them | The CI check in each repo |
| NFR-3 | Safe: no secrets in git, no internals in errors, no personal data in logs | Servers read secrets from the environment; a test for the 500; review |
| NFR-4 | The same everywhere: one PostgreSQL 18 image on your laptop, in the tests and on the servers | `compose.yaml` and the tests name the same image |
| NFR-5 | Quick to check: the money rules test in seconds, on plain Java | `:core:model` has no Android in it |

**Not this week:** sign-in, groups, expenses and every screen (Weeks 3 to 6), the API contract (Week 3), the server checking splits (Week 6) and Redis (Week 14).

### 0.2 The expected flows

**Flow 1: splitting a bill.** What the money code must do with any split, before a single class is designed.

```mermaid
flowchart TD
  start["A total, and a split:<br/>equal, exact or percent"] --> basic{"Total above 0?<br/>At least one person?<br/>Nobody listed twice?"}
  basic -- no --> invalid["Invalid, with the reason<br/>that the screen shows"]
  basic -- yes --> kind{"Which split?"}
  kind -- equal --> eq["Money.allocate(number of people)"]
  kind -- exact --> ex{"No amount below 0,<br/>and they add up<br/>to the total?"}
  kind -- percent --> pc{"No percent below 0,<br/>and they add up<br/>to 100%?"}
  ex -- no --> invalid
  pc -- no --> invalid
  ex -- yes --> ok["Ok: one share per person,<br/>adding up to exactly the total"]
  pc -- yes --> al["Money.allocate(percents)"]
  eq --> ok
  al --> ok
```

**How to read it:** start at the top and follow the arrows. A diamond is a question, and its arrows are the answers. Every path ends in one of two boxes, Ok or Invalid. There's no third ending: a user's mistake never crashes the app (FR-6).

**Flow 2: the backend, seen from outside.** What you'll do and see at the end of the week, before we look inside.

```mermaid
sequenceDiagram
  autonumber
  actor You
  participant B as Backend
  participant P as PostgreSQL, in Docker
  You->>B: ./gradlew bootRun
  B->>P: start it, then bring its tables up to date (V1)
  B-->>You: Started, on port 8080
  You->>B: GET /actuator/health
  B->>P: are you there?
  B-->>You: 200, UP
  You->>B: GET /api/v1/nope
  B-->>You: 404 in Problem Details, with requestId 9d3f…
  Note over B: the log line for this request also says 9d3f…
```

**How to read it:** time runs from top to bottom, and each vertical line is one part. You start the backend (1), it starts its own database and brings it up to date (2), and it says it's ready (3). A health check asks the database too (4 to 6). A wrong address gets an error in the standard shape, with an ID (7, 8), and the same ID is in the log. Part 3 opens each of these boxes.

### 0.3 How this week runs: one PR at a time

The week is nine **rounds**. A round is one PR from me, then your turn. I open the next PR only when you say the round is done, so there is only ever one PR of mine to study.

```mermaid
flowchart TD
  open["1. I open one PR:<br/>what it must do, a picture, a walkthrough"] --> review["2. You review it:<br/>at least 3 questions or comments"]
  review --> change{"Anything to change?"}
  change -- yes --> update["I answer, and update the PR"]
  update --> review
  change -- no --> merge["3. You merge it"]
  merge --> turn["4. Your turn:<br/>an assignment, a bug hunt or an experiment"]
  turn --> question["5. You answer the round's question<br/>in the learning log, if it has one"]
  question --> done["6. You tell me 'done'"]
  done --> open
```

**How to read it:** start at the top. The small loop (review, then update) repeats until you're happy with the PR. The arrow from the bottom goes back to the top: that's the next round. Nothing new opens while a round is still going.

Your turn is one of three kinds:

| Kind | What you do | How long | This week |
| --- | --- | --- | --- |
| **Assignment** | Write real code yourself, with tests, in a PR of your own. I review it like a senior teammate, and you merge it | 1 to 1.5 hours | Round 2: `Money.allocate(ratios)`. Round 7: the schema version in `/actuator/info` |
| **Bug hunt** | I open a practice PR that looks like a teammate's change and hides one real bug. You find the root cause, push a fix with a test onto its branch, and write down the cause. It's never merged | About 45 minutes | Rounds 3, 6 and 8 |
| **Experiment** | Try one thing on your laptop, and write two lines about what you saw in the learning log. No PR | 10 to 20 minutes | Rounds 1, 4 and 5 |

> **Plan update 5: one PR at a time, with your turn in every round.**
>
> The Product Spec's weekly loop has three gates a week: your review, one change you make by hand, and five answers. On 16 Dec you asked for one PR at a time, for assignments and bug fixing, and for the picture first.
>
> - Every week doc now starts with Part 0: the requirements and the expected flows.
> - I open the next PR only when you've finished the current round. So PRs can never stack, the trap we hit in Week 1.
> - Every round ends with your turn. Week 1's single "change it yourself" becomes one task per round.
> - Each of the five questions belongs to a round, and you answer it when that round is done.
> - **Cost:** about 4 more hours of your time a week, so a week can run longer than seven days (decision 9 in Part 5).
>
> This doc's pull request updates the Product Spec's "How each week runs", the Build Plan and `CLAUDE.md` to match.

---

## Part 1: Learn

### Topic 1: What a backend does, and Spring Boot

**The idea.** Shared money can't live only on phones. If Rahul adds an expense on his phone, Priya's phone must see it too, so one always-on program must keep the shared record. That program is the **backend** (also called the server). Phones talk to it over the internet using **HTTP**: the phone sends a **request** ("save this expense"), and the backend sends back a **response** with a **status code** (200 means OK, 404 means "not found") and a body, usually in **JSON**. You know this from the phone side, through Retrofit. This week we build the other side.

**Spring Boot** is the most widely used framework for writing backends in Java. **Spring** (the Spring Framework) is a big toolbox. Spring Boot sets that toolbox up for you, with sensible defaults, so a working backend takes minutes instead of days.

*Analogy:* Spring is a huge hardware store. Spring Boot is a furnished flat: the furniture is already in place, and you move only what you don't like.

Spring Boot rests on four ideas:

1. **The container.** Spring builds your objects and hands them to whoever needs them. This is dependency injection, the same idea as Hilt. Spring calls these objects **beans**, and the place that holds them the **application context**, or simply the container.

   | What you know from Hilt | Spring's version | What it means |
   | --- | --- | --- |
   | The component (the warehouse of objects) | The application context | Builds and holds the objects |
   | `@Inject constructor` on a class | `@Component` (or `@Service`, `@Repository`, `@RestController`) on the class | "You may build this class and hand it to whoever asks" |
   | A `@Module` with `@Provides` functions | A `@Configuration` class with `@Bean` methods | "Here's how to build something you can't build on your own" |
   | `@Singleton` | The default | Spring makes one shared object of each bean unless told otherwise |
   | A wiring mistake fails the **build** | A wiring mistake fails at **startup** | Spring wires everything when the app starts, not while it compiles |
   | Nothing like it | **Auto-configuration** (idea 3) | Spring Boot creates beans for you when it sees a library |

2. **Starters.** A **starter** is one dependency that brings a matching set of libraries for one job. `spring-boot-starter-webmvc` brings Spring's web part, a web server and JSON support. Versions come from Spring Boot's **BOM** (bill of materials), a list of library versions that are known to work together, exactly like the Compose BOM in Week 1.

3. **Auto-configuration.** When Spring Boot sees a library, it creates the beans that library needs, with sensible settings. It sees the PostgreSQL driver and a database address, so it creates a **connection pool** (a set of open database connections that requests borrow and give back). It sees Flyway, so it runs the database migrations at startup (Topic 5). You change the result with a setting, or by declaring your own bean, which always wins. It can feel like magic, but you can always ask why: starting the app with `--debug` prints a report of what was set up and why.

4. **A server inside the app.** **Tomcat**, a web server, runs inside our backend. `./gradlew bootJar` makes one file, a **fat jar**, that holds our code, every library and Tomcat. You start it with `java -jar`. Nothing else needs installing on the server.

**How one request travels.** Tomcat receives the request. **Filters** run first: small pieces of code that see every request, such as our request-ID filter (Topic 8) and, from Week 4, the sign-in checks. Then the **DispatcherServlet**, Spring's front desk for web requests, finds the method that handles this address and calls it. Whatever that method returns is turned into JSON by **Jackson**, the JSON library. If anything throws an exception, Spring's error handling turns it into an error response (Topic 7). Part 3 draws this journey.

**Why it matters.**

- Most Java backend jobs ask for Spring Boot, and many Android teams work next to a Spring backend. If you know its parts, you can find your way around any Spring codebase.
- It handles the plumbing (HTTP, JSON, database connections, settings), so our own code can be about money rules.
- Interviewers ask: "How do you structure a Spring Boot service?" This week gives you a real answer.

**What teams usually do.**

- Start from **Spring Initializr** (start.spring.io), which writes the first build file for you.
- Keep `main` tiny: one class with `@SpringBootApplication`, which turns on the container, the scanning for `@Component` classes and auto-configuration.
- Use **constructor injection**: a class asks for what it needs in its constructor, as with Hilt. Older code puts `@Autowired` on fields, which hides dependencies and makes tests harder.
- Read the auto-configuration report when something appears (or doesn't) and nobody knows why.

**Choices and trade-offs.**

| Option | Good | Bad |
| --- | --- | --- |
| **Spring Boot, in Java** (the Build Plan's choice) | The biggest ecosystem and the most job posts; almost every problem has a documented answer | Heavier than the others; auto-configuration can feel like magic |
| Ktor, in Kotlin | Light, and the same language as the app | You wire much more by hand, and far fewer job posts ask for it |
| Quarkus or Micronaut | Fast startup, and wiring checked at build time, like Hilt | Smaller communities and job markets in India |

- **Spring MVC or WebFlux?** Spring has two web stacks. **Spring MVC** gives each request its own thread: simple to write, read and debug. **WebFlux** is "reactive": a few threads juggle many requests, which scales further but is much harder to learn and debug. Our app's traffic is tiny, so we use MVC.
- **Gradle or Maven?** Both build Java projects. We use Gradle, with Kotlin build scripts, the tool you know from Android.

**In Hisaab, and why.**

- Spring Boot **4.2** (released 19 Nov 2026). It's the newest line, and Spring AI 2.1, which we need in Week 15, is built on it.
- **Java 25**, the newest long-term support (**LTS**) version. Spring Boot 4.2 works with Java 17 to 27.
- Spring MVC, a Gradle build with its own wrapper in its own repo, `hisab-backend` (Topic 14), and the base package `com.jeevandaka.hisab`.
- The main class is called `BackendApplication`. Class names carry no product name, like `MainApplication` on Android (ADR 0001).

> **Reading old tutorials safely.**
>
> Most Spring Boot tutorials online are for older versions, and Spring Boot 4 (November 2025) renamed and split many things. If a tutorial shows the left column, we use the right one.
>
> | A tutorial shows | We use | Changed in |
> | --- | --- | --- |
> | `spring-boot-starter-web` | `spring-boot-starter-webmvc` | Spring Boot 4 |
> | Only `flyway-core` | `spring-boot-starter-flyway`. Without the starter, Flyway quietly doesn't run | Spring Boot 4 |
> | `com.fasterxml.jackson…` imports | Jackson 3: `tools.jackson…` | Spring Boot 4 |
> | `javax.servlet…`, `javax.persistence…` | `jakarta.servlet…`, `jakarta.persistence…` | Spring Boot 3 (2022) |
> | `RestTemplate` for calling other servers | `RestClient` (`RestTemplate` is deprecated as of Spring 7.1) | Spring Boot 4.2 |
> | `@Autowired` on a field | A constructor that takes the dependency | Long-standing advice |
> | `org.testcontainers:postgresql` | `org.testcontainers:testcontainers-postgresql` | Testcontainers 2 |

> **Java, for a Kotlin developer.**
>
> - A Java **record** is a Kotlin `data class`: `record Share(String userId, long paise) {}` gets a constructor, `equals`, `hashCode` and `toString`, and its fields can't change.
> - A `final` field is a `val`. Inside a method, `var` lets Java work out the type, but the variable can be reassigned, so it's closer to Kotlin's `var`.
> - Java has no null safety built in. Spring 7 marks its own code with **JSpecify** annotations: `@NullMarked` means "nothing is null unless marked `@Nullable`", and IntelliJ warns when you break that. We mark our packages the same way, so our Java reads like Kotlin.
> - `static` methods and fields instead of a `companion object`.
> - `list.stream().map(…).filter(…).toList()` instead of `list.map { … }.filter { … }`.
> - **Checked exceptions:** some Java methods force you to `catch` an exception or declare `throws`. Kotlin has no such rule.
> - Java 21 and newer versions also have sealed interfaces and `switch` with patterns, so the server's split check in Week 6 can look much like this week's Kotlin.

### Topic 2: Inside the backend: packages by feature, layers inside each

**The idea.** There are two common ways to arrange a backend's folders (Java calls them **packages**):

- **By layer:** one folder for all controllers, one for all services, one for all repositories.
- **By feature:** one folder per feature (`group`, `expense`, `ledger`), each holding its own controller, service, repository and JSON classes.

Inside each feature, the code still has **layers**, each with one job:

| Layer | Its job | In a restaurant |
| --- | --- | --- |
| **Controller** | Receives HTTP requests, checks the input is well formed, turns JSON into objects and back | The waiter: takes the order and checks it's readable |
| **Service** | Runs the steps of one action, inside a database transaction, and checks permissions ("is this user in the group?") | The head chef: decides and coordinates |
| **Domain** | The business rules ("shares add up to the total") | The recipe |
| **Repository** | Reads and writes the database | The store-room keeper |

The rule: requests flow controller, then service, then domain and repository. A controller never talks to a repository directly.

*Analogy:* a kitchen arranged by tool (all knives in one drawer, for every dish) against a kitchen with one station per dish (the pizza station has its own knife, oven and dough). To change the pizza, you go to one station.

**Why it matters.**

- A change to expenses touches one folder, not five.
- Java's default visibility (no `public`, called *package-private*) keeps a feature's insides hidden from the other features.
- If we ever split the backend into separate services (we won't), each feature folder is already a clean piece.

**What teams usually do.**

- Package by feature, plus one shared package for pieces every feature uses.
- Keep controllers thin. The real work lives in services and domain classes.
- Keep three models apart, as the Build Plan says: the **domain model** (business rules), the **entity** (shaped for the database) and the **DTO** (data transfer object, shaped like the JSON). Small mapper functions convert between them.

**Choices and trade-offs.**

- **By layer** is what most beginner tutorials show, and it's easy for the first few classes. It turns into three huge drawers as the app grows.
- **By feature** takes a moment more thought at the start and stays tidy.
- **Separate services (microservices)** split each feature into its own program. That's far too early for one developer and a few hundred users, and the Build Plan rules it out.
- **A tool to check the boundaries:** Spring Modulith or an ArchUnit test can fail the build when one feature reaches into another, or when a controller calls a repository. Useful once those classes exist. Not this week.

**In Hisaab, and why.** By feature. This week there are no features yet, only the shared package `common`, for the request IDs and errors that every feature will use:

```
com.jeevandaka.hisab
├── BackendApplication.java     ← starts everything
├── common/                     ← used by every feature (this week)
├── auth/, user/                ← Week 4: sign-in, tokens, profile
├── group/                      ← Week 5
├── expense/                    ← Week 6
└── ledger/, settlement/, sync/ ← Weeks 7 to 9
```

From Week 5 onwards, a feature folder looks like this:

```
group/
├── GroupController.java   ← HTTP in and out
├── GroupService.java      ← steps, transactions and permissions
├── Group.java             ← the domain model and its rules
├── GroupRepository.java   ← the database
└── GroupDto.java          ← the JSON shape
```

### Topic 3: Settings and profiles

**The idea.** The same backend must run in three places: your laptop, the staging server (Week 10) and the production server. Each place needs different settings: a different database, different logging and different secrets.

- **`application.yml`** holds the settings shared by every place. **YAML** is a settings format where indentation shows what belongs to what.
- A **profile** is a named set of extra settings, in its own file: `application-local.yml`, `application-staging.yml`, `application-prod.yml`. When the backend starts with the `prod` profile, Spring reads the shared file first, then the prod file on top.
- **Environment variables** are named settings that the operating system hands a program when it starts. They beat the YAML files, and they're where server secrets (passwords, keys) live, outside git.

*Analogy:* profiles are the backend's **flavors**, with one big difference. Android flavors are chosen when the app is **built**, so Week 1 produces three different APKs. Profiles are chosen when the backend **starts**, so one jar behaves three ways.

**Why it matters.**

- Your laptop must never point at real users' data.
- Secrets must never be in git (CLAUDE.md: "No secrets in the repo").
- Staging is a rehearsal for production. It should differ from production only where it must, or the rehearsal proves nothing.

**What teams usually do.**

- Follow the **twelve-factor app** rules, a well-known list for cloud apps: settings that change between places come from the environment; the same build goes to staging and then to production.
- Put only the differences in each profile file.
- **Fail fast:** if a required setting is missing, the app refuses to start, instead of starting half-broken.
- Group their own settings in typed classes (`@ConfigurationProperties`), for example `hisab.jwt.access-ttl: 15m` in Week 4.

**Choices and trade-offs.**

- **`.properties` or `.yml` files?** Both work. YAML is easier to read for nested settings, but a wrong indent breaks it. We use YAML, like `compose.yaml` and the GitHub workflows.
- **What happens when no profile is chosen?** Either nothing (you must always choose one) or a default. A default of `local` lets `./gradlew bootRun` and IntelliJ's Run button just work. It can't silently run like that on a server: the `local` settings have no database address on a server (Topic 4), so the backend refuses to start there.
- **How do servers get their secrets?** Environment variables now, which are simple and standard. A secrets manager (a locked store such as a cloud vault) is more secure, but it's a whole service to learn. Our server in Week 10 is one small VM, so environment variables are enough.

**In Hisaab, and why.**

| Setting | `local` (your laptop) | `staging` (from Week 10) | `prod` |
| --- | --- | --- | --- |
| How it's chosen | The default when nothing is chosen | `SPRING_PROFILES_ACTIVE=staging` | `SPRING_PROFILES_ACTIVE=prod` |
| Database address and password | From Docker Compose, automatically (Topic 4) | Environment variables `DB_URL`, `DB_USERNAME` and `DB_PASSWORD` | The same three |
| Logs | Readable text; our own code at `DEBUG` | JSON, at `INFO` | JSON, at `INFO` |
| Health details | Shown | Hidden | Hidden |
| Swagger UI | On, and it also lists the health endpoints | On | Off |

- Staging and prod differ in one line: Swagger UI.
- If `DB_URL` is missing on a server, the backend stops at startup with "Could not resolve placeholder 'DB_URL'". That's fail-fast.
- The backend listens on port 8080. The Dev app's `BASE_URL` from Week 1 already points at port 8080 on your laptop.

### Topic 4: Docker and Docker Compose

**The idea.** **Docker** runs a program inside a **container**: a sealed box holding the program and everything it needs, which behaves the same on every computer.

| Docker word | What it is | The Android cousin |
| --- | --- | --- |
| **Image** | A packed program plus everything it needs, such as `postgres:18` | An APK |
| **Container** | A running copy of an image | The installed app, running |
| **Docker Hub** | The public store of images | The Play Store |
| **Volume** | Storage that keeps a container's data, even when the container is deleted | The app's data folder, except it survives an uninstall |
| **Port mapping** | Connects a port inside the box to a port on your laptop, such as 5432 to 5432 | No real cousin |

**Docker Compose** starts several containers from one file, `compose.yaml`, with their settings, volumes and ports. "Docker Desktop" is the app that runs Docker on Windows and Mac.

**Why it matters.**

- No installing PostgreSQL by hand, and no old installation left over when we upgrade.
- You, CI, my cloud machine and (from Week 10) the server all run exactly the same database version.
- Deleting everything and starting fresh takes seconds.

**What teams usually do.**

- Keep a `compose.yaml` in the repo for the services a developer needs locally.
- Pin the major version (`postgres:18`, not `postgres:latest`), so a new major version never arrives by surprise.
- Keep data in a named volume, so it survives restarts.
- Open the database's port only on your own laptop (`127.0.0.1`), never to the whole café Wi-Fi.
- Never put a real secret in a compose file. A password for a throwaway database on your laptop protects nothing real, so it's fine in git. Real passwords are server-only.

**Choices and trade-offs.**

- **Install PostgreSQL directly, or run it in Docker?** Direct is one less tool, but versions drift between machines and old installations linger. Docker costs one install (Docker Desktop) and some memory. We use Docker, and Testcontainers needs it anyway (Topic 9).
- **Docker Desktop or another engine?** Docker Desktop is the most common and is free for personal projects. Rancher Desktop, Podman, OrbStack (Mac) and Colima are alternatives. Anything that runs `docker` and `docker compose` works.
- **Who starts the containers?** You, by typing `docker compose up`, or Spring Boot. Spring Boot's **Docker Compose support** runs `docker compose up` when the backend starts, waits until the database answers, and wires its address and password into the app for you. When the backend stops, it runs `docker compose stop`, which keeps the data. You can still run the containers by hand.

**In Hisaab, and why.**

- `compose.yaml`, at the top of the `hisab-backend` repo, has one service: `postgres:18`, with its port open only on `127.0.0.1`. If something on your laptop already uses port 5432, we change one number.
- The data lives in a named volume mounted at `/var/lib/postgresql`. **Careful with old tutorials:** from PostgreSQL 18, the official image keeps its data in `/var/lib/postgresql/18/docker`, and tutorials that mount `/var/lib/postgresql/data` no longer work as expected.
- The same image runs everywhere: on your laptop, in the tests and, from Week 10, on the server. The Debian-based image, not the small Alpine one, because Alpine's text-sorting rules differ slightly and could make a query sort differently on one machine.
- Spring Boot starts the container for you on `./gradlew bootRun`. That support is a **development-only** dependency: it never goes into the jar that runs on a server.
- To wipe the local database and start fresh: `docker compose down -v` in the `hisab-backend` folder. The `-v` deletes the volume, so use it only when you mean it.

> **Plan update 1: Redis waits for Week 14.**
>
> The Build Plan's Week 2 starts "Postgres and Redis in Docker Compose". Nothing uses Redis until Week 14, when the backend limits how often someone can call sign-in and the write endpoints (rate limiting).
>
> **Recommendation: add Redis in Week 14, with its first user.**
>
> - **Why:** an unused service costs laptop memory and test time and teaches nothing. Worse, once Redis is on the classpath, Spring Boot adds it to the health check, so `/actuator/health` would turn `DOWN` whenever Redis isn't running, for a service nothing uses.
> - **Cost:** in Week 14, one more service in `compose.yaml` and one starter. About 30 minutes.
> - Week 14 also decides between Redis and **Valkey** (a fully open-source fork of Redis), because Redis changed its licence in 2024 and again in 2025.
> - The plan's file name `docker-compose.yml` becomes `compose.yaml`, the name Docker now prefers.

### Topic 5: The database and its migrations (Flyway)

**The idea.** **PostgreSQL** (often "Postgres") stores data in **tables**: rows and columns, like a spreadsheet with strict rules. The **schema** is the shape of the database: which tables exist, their columns and their rules. As the app grows, the schema changes: new tables, new columns.

A **migration** is a numbered SQL file that makes one change to the schema, such as `V2__create_users.sql`. **Flyway** runs every migration that hasn't run yet, in order, when the backend starts. It writes each one into its own table, `flyway_schema_history`, with a **checksum** (a short fingerprint of the file's content).

*Analogy:* a renovation logbook for a house. Entry 1, entry 2, entry 3. Every copy of the house (your laptop, CI, staging, production) reads the logbook and does the entries it hasn't done yet. Nobody rewrites an old entry. To change something, you add a new entry.

**Why it matters.**

- Every database ends up with exactly the same shape, in the same order, with no "works on my database".
- Each schema change is a reviewed file in git, with its history.
- On real user data, a bad change is very expensive to undo. Migrations make every change deliberate.

**What teams usually do.**

- **Never edit a migration after it has run anywhere.** Flyway compares checksums on every start and refuses to start if an old file has changed. (Bug hunt 2, in Part 2, lets you meet this for real.)
- Keep one change per migration, and fix a mistake with a new migration ("roll forward"). Flyway's free edition has no "undo".
- Test migrations against the real database engine (Topic 9).
- Later, for big changes on a live app, "expand, then contract": add the new column, move the data, and remove the old column only in a later release, because old app versions are still out there.

**Choices and trade-offs.**

| Option | Good | Bad |
| --- | --- | --- |
| **Flyway** (we choose) | Plain SQL, so you learn real Postgres; simple numbered files; built into Spring Boot | The free edition has no undo (we roll forward anyway) |
| Liquibase | Changes written in XML, YAML or SQL; can generate rollbacks; works across many databases | More concepts to learn, for no gain on one database |
| Hibernate's `ddl-auto=update` (the schema is guessed from Java classes) | Zero files to write | Fine for a demo, dangerous for real data: no history, no review, and it can't rename a column safely. Never in this project |

- **Which PostgreSQL version?** 19 came out on 19 Nov 2026, four weeks ago. 18 has a year of fixes, and every tool we use (Flyway, Testcontainers, and pgvector in Week 21) supports it. A database's `.0` release is best left to settle. **We use 18**, and upgrading to 19 later is a useful exercise in itself (decision 2 in Part 5).
- **A Postgres strength worth knowing:** Postgres can undo a half-done schema change (**transactional DDL**). If a migration fails halfway, nothing of it remains. MySQL can't do this.

**In Hisaab, and why.**

- Flyway, with migrations in `src/main/resources/db/migration/` in `hisab-backend`, named `V<number>__<what it does>.sql`, with two underscores.
- Money columns are always `BIGINT` paise, never `FLOAT` or `DOUBLE` (Build Plan).
- Flyway's `clean` command, which deletes everything, stays switched off everywhere. That's already Spring Boot's default.
- No code of ours reads the database yet. Flyway and the health check use it through the connection pool (HikariCP). **JPA**, the standard way to map Java classes to tables, arrives in Week 4 with the first table, `users`.

> **Plan update 2: `V1` creates no tables.**
>
> The plan says "Flyway `V1`" without saying what's in it. The plan's tables each belong to a later week: `users` and `refresh_tokens` to Week 4, `groups` to Week 5, `expenses` to Week 6, and so on.
>
> **Recommendation: `V1__init.sql` only marks the starting point.** It holds one harmless line that leaves a note on the schema, so anyone who opens the database in a tool sees how it's managed:
>
> ```sql
> -- V1: the starting point. Flyway records it in flyway_schema_history.
> -- Tables arrive with their features: users and refresh tokens in Week 4.
> COMMENT ON SCHEMA public IS 'hisab: managed by Flyway. Change it only with a new migration file.';
> ```
>
> - **Why:** "Build nothing before its week" (CLAUDE.md). Each table gets designed in its own week's doc, with its own LLD, instead of being guessed now.
> - **What you still learn this week:** how Flyway finds, runs, records and checks a migration, which is the whole skill. The `users` table becomes your first real migration, `V2`, in Week 4.
> - **The alternative:** create `users` now from the Build Plan's table. It gives the test a real table to look at, but Week 4's design would likely change it at once.

### Topic 6: Health checks (Actuator)

**The idea.** A **health check** is an address that answers "are you OK?": `GET /actuator/health` returns `{"status":"UP"}`, or `DOWN` with status code 503. **Actuator** is the Spring Boot add-on that provides it, along with other endpoints for running the app, such as `info`.

*Analogy:* a shop's "Open" sign, plus a quick check that the lights and the till work before the sign is turned.

**Why it matters.** Machines ask this address all day. From Week 10, Docker on the server uses it to decide whether to restart the backend, and an uptime monitor uses it to wake you up when the backend is down.

**What teams usually do.** They answer two different questions, because the right reaction differs:

- **Liveness: "Is the process alive and not stuck?"** If not, restart it.
- **Readiness: "Can it serve requests right now?"** If not, stop sending it traffic for a while, but don't restart it.

The classic mistake is putting the database into the liveness check. When the database has a hiccup, every backend reports "not alive", and every backend gets restarted, again and again, while the real problem is elsewhere. That's a restart storm. So the database goes into readiness only.

Teams also expose only the endpoints they need over HTTP (usually `health` and `info`), and hide the details on servers, because details reveal internals such as the database type and disk size.

**Choices and trade-offs.**

- **Which endpoints?** All of them is handy on a laptop and dangerous on the internet (some show settings or let you change log levels). We expose `health` and `info`.
- **Show details?** Always on your laptop, where they help. Never on servers.
- **Our own checks?** You can add a custom health indicator for anything the app depends on. Not needed yet.

**In Hisaab, and why.**

| Address | It answers | Includes the database? | Who asks |
| --- | --- | --- | --- |
| `/actuator/health` | Everything together | Yes | You, and an uptime monitor (Week 10) |
| `/actuator/health/liveness` | "Is the process alive and not stuck?" | **No** | Docker's restart rule (Week 10) |
| `/actuator/health/readiness` | "Can it serve requests right now?" | Yes | Whatever sends traffic to the backend |
| `/actuator/info` | The running build's name and version | — | You, when asking "which version is on staging?" |

`/actuator/info` is the backend's version of Week 1's `BuildInfo`.

### Topic 7: One shape for errors (Problem Details)

**The idea.** When something goes wrong, the API answers with an error status code (400 for a bad request, 404 for "not found", 409 for a conflict, 500 for a bug on the server) and a body that explains it. **Problem Details** is an internet standard (RFC 9457, from 2023) for the shape of that body. Its content type is `application/problem+json`:

```json
{
  "type": "about:blank",
  "title": "Not Found",
  "status": 404,
  "detail": "…",
  "instance": "/api/v1/nope",
  "requestId": "9d3f2c1e-5b7a-4c1e-9a0f-2f6e8d1b4c3a"
}
```

| Field | What it means |
| --- | --- |
| `type` | A web address (URI) that names the *kind* of problem. The app's code checks this field. `about:blank` means "nothing more than the status code says" |
| `title` | A short human summary of that kind of problem |
| `status` | The status code again, in the body |
| `detail` | What went wrong this time, for a human |
| `instance` | Which request it was about (here, the address) |
| `requestId` | Our own extra field: the ID that finds this request in the logs (Topic 8) |

*Analogy:* a standard complaint form. Every department fills in the same boxes, so whoever reads it always knows where to look.

**Why it matters.**

- The app handles every error in one place. From Week 4, its network layer turns any problem into a message on screen.
- A stack trace or an SQL error in a response tells an attacker your table names and library versions. A standard handler makes sure that never leaks.
- Support can ask for the request ID instead of "what did you do?".

**What teams usually do.**

- One global handler, a class marked `@RestControllerAdvice`, turns every exception into a problem.
- An unexpected error becomes a plain 500 saying "Something went wrong". The full error goes to the log, with the request ID, and never to the client.
- The app's code checks `type`, never the human text, which may change.
- The API contract lists every problem type each endpoint can return. For us, that's Week 3.

Here is what a problem with its own type will look like in Week 9, when two people edit the same expense:

```json
{
  "type": "https://…/problems/version-conflict",
  "title": "This expense was changed by someone else",
  "status": 409,
  "detail": "Priya edited this expense after you opened it.",
  "instance": "/api/v1/groups/…/expenses/…",
  "requestId": "…"
}
```

**Choices and trade-offs.**

- **Spring Boot's old default error body** (`timestamp`, `status`, `error`, `path`) is Spring's own shape, which no other tool knows. **Problem Details** is a standard that many tools and libraries understand. **Our own invented shape** would be reinventing the standard. We use Problem Details.
- **Where does the request ID go?** In a response header only, or also in the body. We put it in both: the header for tools, the body so that the app's error screen can show it easily.

**In Hisaab, and why.**

- All of Spring's own errors (unknown address, wrong method, unreadable JSON) come back as problems.
- One class, `ProblemDetailsHandler`, adds the `requestId` to every problem, and catches every unexpected error as a plain 500 with no internals.
- This week every problem uses `type: about:blank`. Our own type addresses, such as `…/problems/version-conflict`, are named in the API contract in Week 3.
- **Known gap:** errors raised before Spring's front desk, such as sign-in failures in Week 4, take a different path. Week 4 makes them use this shape too.

### Topic 8: Logs you can follow (request IDs and JSON logs)

**The idea.** A **log** is the backend's diary: each line says what happened, when, and in which part of the code. When many requests run at the same time, their lines get mixed together. A **request ID** is a random label given to each request and printed on every log line about it. With it, you can pull one request's whole story out of thousands of lines.

**MDC** (Mapped Diagnostic Context) is the logging library's notebook for the current request. Put `requestId` into it once, at the start of the request, and every log line written during that request prints it.

**Structured logs** write each line as JSON, with named fields, instead of free text, so that log tools can search them: "every line where `requestId` is 9d3f…".

*Analogy:* a courier's tracking number. Every scan of your parcel, in every city, is logged under the same number, so one search shows the parcel's whole journey.

**Why it matters.**

- "The app said 'Something went wrong' at 9:41" is impossible to debug without it.
- The phone receives the same ID, so a bug report can include it.

**What teams usually do.**

- Accept an incoming ID header (`X-Request-Id`, a common convention) if one is sent, or create a new one. Send it back in the response.
- Put the ID into MDC, and **always remove it when the request ends**. Servers reuse threads, so a leftover ID would wrongly appear on the next request's lines.
- Write JSON logs on servers and readable text on laptops.
- Never log secrets or personal data: no tokens, no passwords, no full email addresses or UPI IDs.
- Later, as systems grow: **distributed tracing** (OpenTelemetry), where a `traceparent` header carries a trace ID across several services.

**Choices and trade-offs.**

- **Our own small filter, or full tracing now?** Our own filter is about 40 lines that you can explain line by line. Tracing (Micrometer Tracing with OpenTelemetry) is the standard for many services, but it brings more moving parts than one backend needs today. A trace ID can sit next to our request ID later.
- **Trust the phone's ID?** Only if it looks safe: letters, digits and dashes, 64 characters at most. Otherwise someone could send an "ID" with a line break in it and write fake lines into our logs. That attack is called **log injection**.

**In Hisaab, and why.**

- `RequestIdFilter` runs **first** for every request. It takes `X-Request-Id` if it looks safe, or makes a new random ID (a **UUID**). It puts the ID into MDC and into the response header, and it clears MDC when the request ends, even if the request failed.
- Logs are readable text on your laptop and JSON on servers. JSON uses **ECS** (Elastic Common Schema), a common shape for log lines that Spring Boot can write without any extra library.

On your laptop a line looks roughly like this:

```
10:15:02.123 INFO  [9d3f2c1e-…] c.j.h.common.ProblemDetailsHandler : 404 for GET /api/v1/nope
```

On a server, the same line becomes JSON, roughly like this (shortened):

```json
{"@timestamp":"2026-12-20T04:45:02.123Z", "message":"404 for GET /api/v1/nope", "requestId":"9d3f2c1e-…", …}
```

- From Week 4, the app's network layer sends its own `X-Request-Id` with every call, so one ID connects the phone's log and the server's.

### Topic 9: Testing the backend (Testcontainers)

**The idea.** A backend is tested at three sizes:

| Kind | What runs | How fast | Example this week |
| --- | --- | --- | --- |
| **Unit test** | One class, no Spring | Milliseconds | The request-ID filter, with fake requests |
| **Slice test** | One layer of Spring, such as only the web part (with **MockMvc**, a tool that sends fake requests without a real server) | About a second | Errors become Problem Details |
| **Integration test** | The whole backend with a real database | A few seconds | The backend starts on PostgreSQL 18 and reports `UP` |

**Testcontainers** is a library that starts a real PostgreSQL in Docker for the tests, and throws it away when they finish.

*Analogy:* testing a car's brakes on a real road against testing them on a drawing of the road.

**Why it matters.** Bugs hide where parts meet: SQL that a test database accepts but PostgreSQL rejects, a migration with a typo, a setting that only breaks at startup. Only a test with the real database finds these.

**What teams usually do.**

- Many unit tests, fewer slice tests, a few integration tests. This shape is the **test pyramid**, and Week 12 goes deeper.
- Use the same database engine and version in tests as in production.
- Start one database container for the whole test run, not one per test, so the tests stay fast.
- Run every test in CI on every pull request.

**Choices and trade-offs.**

| Option | Good | Bad |
| --- | --- | --- |
| **H2**, an in-memory Java database | Very fast, needs nothing installed | A different database: different SQL, types and behaviour, so green tests can hide real bugs. The Build Plan says to avoid it |
| PostgreSQL binaries started without Docker | Real Postgres, no Docker | Less common, and a different setup from your laptop and the server |
| **Testcontainers** (we choose) | Real PostgreSQL 18, the same image as everywhere else | Needs Docker, and adds a few seconds to the test run |

Docker is available everywhere our tests run: on your laptop (Docker Desktop), on GitHub's CI machines, and on my cloud machine, which I checked on 16 Dec.

**In Hisaab, and why.**

- Testcontainers with `postgres:18`. Spring Boot's **service connection** support wires the test database's address into the backend automatically, so tests need no database settings.
- **JUnit 6** for writing tests and **AssertJ** for readable checks (`assertThat(status).isEqualTo("UP")`).
- The full list of this week's tests is in Part 4.

### Topic 10: API docs with Swagger UI (springdoc)

**The idea.** **OpenAPI** is a standard file format that describes an API: every address, what it takes, what it returns and which errors it can give. **Swagger UI** is a web page that shows an OpenAPI description and lets you try each call. **springdoc-openapi** reads our Spring code and produces both: the description at `/v3/api-docs` and the page at `/swagger-ui.html`.

**Why it matters.** It's a clickable menu of the backend. More importantly, in Week 3 a CI check compares this live description with our contract file, `openapi.yaml`, so the code and the contract can never drift apart. Now that there are two repos, Week 3 also decides where that file lives (Topic 14).

**What teams usually do.** Either **contract-first** (write the OpenAPI file first, then the code: our way, from Week 3) or **code-first** (write the code, then generate the description from it). Many teams combine them, as we will: the contract file is the truth, and the generated description is how CI checks the code against it. Swagger UI is usually off in production.

**Choices and trade-offs.** springdoc is the standard tool for Spring Boot. Hand-written docs drift from the code within weeks. The cost of springdoc is one library and a few settings.

**In Hisaab, and why.** springdoc 3.3, which is built for Spring Boot 4.2. Swagger UI is on in `local` and `staging` and off in `prod`. On your laptop it also lists the Actuator endpoints, so this week the page isn't empty: you can press "Try it out" on `/actuator/health`.

### Topic 11: Money as a value object

**The idea.** The Build Plan's LLD splits objects into two kinds:

- An **entity** keeps its identity when it changes. Expense #123 is still #123 after you edit its amount.
- A **value object** is defined only by its value, and never changes. ₹400 is ₹400. Adding ₹100 doesn't change that ₹400; it gives you a new value, ₹500.

`Money` is a value object. It holds an amount in **paise** (1 rupee = 100 paise) as a whole number, and it knows how to add, subtract and split itself.

**Why it matters.** Money must be exact, and decimal numbers in computers are not.

| Way to hold money | Good | Bad |
| --- | --- | --- |
| `Double` rupees (`333.34`) | Easy to type | Not exact. In a `Double`, `0.1 + 0.2` is `0.30000000000000004`, and `1.10 + 2.20` is `3.3000000000000003`. Sums drift, and comparisons with `==` fail |
| `BigDecimal` rupees | Exact, with any number of decimals; banks often use it | Slow and wordy. `1.0` and `1.00` aren't `equals`. You must choose a rounding mode for every division |
| **`Long` paise** (`33334`) | Exact, fast and simple. Razorpay's API takes amounts "in the smallest currency sub-unit" (₹299 is sent as `29900`), and Stripe's works the same way | Every screen must turn paise into "₹333.34" (Week 1's `InrFormatter` does that), and multiplying can overflow, so we check |

A `Long` holds up to 9,223,372,036,854,775,807 paise, about ₹92 quadrillion, far more than all the money in the world. Adding two amounts can't realistically overflow. Multiplying can (a percent split multiplies the total by up to 10,000), so `Money` uses **exact arithmetic**: Java's `Math.addExact` and `Math.multiplyExact` stop with an error instead of silently wrapping round to a wrong number, which is what a plain `Long` does.

**What teams usually do.**

- Store money as a whole number of the smallest unit, everywhere: in code, in the database (`BIGINT`) and in the API.
- Wrap it in a small type, so that a plain number can't be mistaken for money.
- Make it **immutable**: `plus` returns a new `Money`.
- Turn it into text only at the last moment, on screen.

**Choices and trade-offs.**

- **A Kotlin `value class` or a `data class`?** A **value class** is a wrapper that the compiler treats as its own type but that is usually just the bare `Long` when the app runs:

  ```kotlin
  @JvmInline
  value class Money(val paise: Long) : Comparable<Money> {
      operator fun plus(other: Money) = Money(Math.addExact(paise, other.paise))
      operator fun minus(other: Money) = Money(Math.subtractExact(paise, other.paise))
      // allocate(…) is in Topic 12
  }
  ```

  You can't pass a `Money` where a `UserId` is wanted, or a plain `Long` of rupees where `Money` is wanted, and it costs nothing at run time. **Trade-offs:** inside a `List`, each one is wrapped in a small object (called **boxing**), which is fine for us. Java code sees odd, mangled names for functions that take a value class, which would matter only if the backend ever used this module (Extras B). A `data class` has neither problem, but it's a real object every time, for no extra safety.
- **Can `Money` be negative?** It must: a balance of "you owe ₹400" is −40000 paise, and every ledger entry is signed. So `Money` allows any whole number of paise. The rules about signs ("an expense total is above zero", "no share is below zero") live where they apply: in the splits now, and in `Expense` from Week 6.
- **Does `Money` know its currency?** See Plan update 3.

**In Hisaab, and why.**

- `Money` is a value class over `Long` paise, in `:core:model`, with `plus`, `minus`, `unaryMinus`, comparisons, `ZERO`, `ofRupees(…)` and the two `allocate` functions (Topic 12).
- It has no function that takes or returns a `Double`.
- It doesn't format itself. On screen, `InrFormatter.format(money.paise)` does that, in the design system, which still knows nothing about `:core:model` (Week 1, Part 3).
- **Why a new module, `:core:model`?** It's **pure Kotlin**: no Android imports at all. So its tests run on plain Java in a second, the domain can't depend on the UI or the database (the Build Plan's "one rule"), and in Week 25 it can become a shared module for other platforms.

> **Plan update 3: `Money` can be negative, and has no currency field.**
>
> The Build Plan's LLD says that `Money` knows its paise and its currency, and that "amounts are never negative or fractional paise" is a rule that lives in `Money`.
>
> - **Negative:** walking the balances scenario shows that Priya's balance of −₹400 must be a `Money`. **Fix:** `Money` is signed. "Never a fraction of a paisa" stays in `Money` (it holds only a `Long`). "A total is above zero, a share is never below zero" moves to the splits, and to `Expense` in Week 6.
> - **Currency:** several currencies are a non-goal in the Product Spec (INR only). **Recommendation: no currency field.** A field nobody reads is a field nobody tests. If currencies ever arrive, adding one is a deliberate change that touches the database and the API anyway.
>
> This doc's pull request updates the two rows in the Build Plan's LLD tables.

### Topic 12: Splitting money exactly

**The idea.** ₹100 split between three people is ₹33.333…, and a paisa can't be split. The obvious fixes break the money:

- **Round each share:** 3333 + 3333 + 3333 = 9999 paise. One paisa vanished.
- **Round each share up:** 3334 × 3 = 10002 paise. Two paise appeared from nowhere.

Either way, the group's balances no longer add up to zero, and the ledger's central promise (CLAUDE.md: "Every group's balances sum to zero") is broken by a rounding error.

The fix is to **allocate**: give everyone the rounded-down share, then hand out the leftover paise one at a time, to the first people in the list. ₹100 ÷ 3: everyone gets 3333, that's 9999, and 1 paisa is left over, so the first person gets it: **3334 + 3333 + 3333 = 10000**. The shares always add up to exactly the total.

| Total | People | Shares (paise) |
| --- | --- | --- |
| ₹100 (10000) | 3 | 3334, 3333, 3333 |
| ₹1,000.01 (100001) | 4 | 25001, 25000, 25000, 25000 |
| 5 paise | 3 | 2, 2, 1 |
| 2 paise | 3 | 1, 1, 0 |

*Analogy:* sharing 10 sweets between 3 children. Everyone gets 3, and the one sweet left over goes to whoever is first in the queue. The queue is always in the same order, so there are no arguments.

**Why it matters.** This is exactly where real money apps break, and "Design Splitwise" is one of the most common LLD interview questions.

**What teams usually do.**

- Use an "allocate" function (Martin Fowler's well-known Money pattern has one) instead of rounding each share.
- Make it **deterministic**: the same input gives the same output every time, on every device.

**Choices and trade-offs.**

- **Who gets the leftover paisa?**

  | Option | Good | Bad |
  | --- | --- | --- |
  | **The first people in the list** (CLAUDE.md's rule) | Simple, easy to explain and to test | For percent splits, it can go to someone who asked for slightly less (example below) |
  | At random | Fair on average | Different on every phone; impossible to test |
  | The person with the biggest leftover fraction (the "largest remainder" method) | Fairest, by a paisa | Harder to explain, and the rule differs between split types |
  | Always the payer | Simple | Odd when the payer isn't splitting |

  We keep one rule everywhere: the first people in the list. "In the same order every time" means the list's order matters. In Week 6, the add-expense screen lists people in the group's member order, so the same people get the extra paisa every time, even after an edit.

- **How to hold percentages?** Not as decimals, for the same reason as money. We use **basis points**: one hundredth of a percent. 100% is 10,000 basis points, 33.33% is 3333 and 12.5% is 1250, all whole numbers. A percent split must add up to exactly 10,000.

- **How a percent split allocates:** each share is the total × its basis points ÷ 10,000, rounded down, and then the leftover paise go to the first people. Example: ₹10 (1000 paise) at 33.33%, 33.33% and 33.34% gives 333, 333 and 333 (999 in all), and the leftover paisa goes to the first person: **334, 333, 333**. The largest-remainder method would give it to the third person, who asked for 33.34%. That's the trade-off we accept for one rule everywhere.

- **The zero trap:** a person at 0% must never receive a leftover paisa. So leftovers go to the first people *whose part isn't zero*. Part 3 shows how walking a scenario found this.

- **Exact splits** don't allocate at all: the person types each amount, and they must add up exactly. If they don't, the result says by how much ("₹50 left to assign"), so the screen can show it while you type.

**In Hisaab, and why.**

- `Money.allocate(parts)` for equal splits, and `Money.allocate(ratios)` for percent splits (and for any split by weights later). You write the second one yourself, in round 2.
- Both refuse a negative amount, zero parts or ratios that are all zero. Those are bugs in the calling code, not user mistakes (Topic 13).
- The tests prove the shares always add up, over 10,000 random cases (Part 4).

### Topic 13: The Strategy pattern, sealed types and results

**The idea.** The **Strategy pattern** puts each way of doing a job (each *algorithm*) in its own class, behind one shared interface. The caller picks one, then uses it without caring which one it is.

*Analogy:* paying at a shop with cash, card or UPI. The cashier says "₹500, please". How the money moves depends on the method you picked, but the cashier's steps stay the same.

Our three splits are three strategies: `EqualSplit`, `ExactSplit` and `PercentSplit`, behind `SplitStrategy`. The Equal, Exact and Percent tabs on the add-expense screen (Week 6) pick one.

In Kotlin, a **sealed interface** says "these are all the kinds there will ever be". A `when` over a sealed type must handle every kind, or the code doesn't compile. That matters here, because the split type will be saved in the database (`split_type`) and sent in the API, so every part of the system must know every kind.

**Why it matters.** Each split is small and tested on its own. A fourth split can be added without touching the other three (the **open/closed principle**: open to new kinds, closed to changes in the old ones). And Strategy is one of the design patterns interviewers ask about most.

**What teams usually do.**

- Put each strategy's own inputs inside it. Equal needs only the people. Exact needs an amount per person. Percent needs a percent per person. Then one method fits all three: `split(total)`.
- Use **exceptions for bugs and result types for expected outcomes**:

  | | An exception (`throw`) | A result type (`SplitResult`) |
  | --- | --- | --- |
  | Best for | Bugs: "this should never happen" | Normal outcomes, such as a person typing amounts that don't add up yet |
  | The caller | Can forget to catch it, and the app crashes | Must look at the result; `when` makes it handle both cases |
  | Cost | Nothing extra to write | One more small type |

  While you type an exact split, "doesn't add up yet" is the normal state, not a crash. So `split` returns `SplitResult.Ok(shares)` or `SplitResult.Invalid(problem)`, and the problem says exactly what's wrong ("₹50 left to assign"). A call that's a bug, such as splitting into zero parts, still throws.

**Choices and trade-offs.**

| Option | Good | Bad |
| --- | --- | --- |
| One function with a `when` over an enum `SplitType` | The shortest | Grows into one long function, with every split's inputs mixed together |
| An open `interface` | Anyone, anywhere, can add a kind | The compiler can't tell us when we forget to handle a new kind |
| **A sealed interface, with each kind holding its own inputs** (we choose) | Each split is small and tested alone, and the compiler knows every kind | A new kind must be added in this module, which is the right place for money rules anyway |
| Plain functions, `(Money) -> List<Share>` | The lightest | No name or data to save or show, and nowhere for the checks |

**In Hisaab, and why.**

```kotlin
sealed interface SplitStrategy {
    fun split(total: Money): SplitResult
}

data class EqualSplit(val participants: List<UserId>) : SplitStrategy
data class ExactSplit(val shares: List<Share>) : SplitStrategy
data class PercentSplit(val percents: List<PercentShare>) : SplitStrategy

sealed interface SplitResult {
    data class Ok(val shares: List<Share>) : SplitResult
    data class Invalid(val problem: SplitProblem) : SplitResult
}
```

This is a sketch: the bodies and the exact names come in the pull request. Every split checks the same basic rules first (the total is above zero, there's at least one person, nobody is listed twice), then its own: no share or percent below zero, and amounts or percents that add up exactly. Part 3 shows how this design was reached, including two drafts that didn't survive.

### Topic 14: Two repos, two checks, and where things run

**The idea.** A **monorepo** keeps several projects in one repo. **Separate repos** (sometimes called a **polyrepo**) give each project its own. Week 1 planned one repo, with the backend arriving as a `backend/` folder. You've now chosen two: the app stays in `hisab`, and the backend gets its own repo, `hisab-backend`.

*Analogy:* one big house for the whole family, or two flats in the same building. In the house, everything is under one roof, but every visitor walks through every room. Each flat has its own door and keys, and visiting the other means a walk down the corridor.

**Why it matters.** Where code lives decides how a change travels: how many PRs it takes, which checks run, where the docs live, and how the app and the backend keep agreeing with each other.

**What teams usually do.**

- A few very large companies keep almost everything in one huge monorepo, with special tools that build only what changed.
- Many product companies keep the Android app, the iOS app and the backend in separate repos, each owned by its own team, with its own CI and its own release rhythm.
- With separate repos, the **API contract** is the agreement between them. It carries a version, and each side's CI checks itself against it.
- Shared docs live in one agreed home, and each repo's README links to it.

**Choices and trade-offs.**

| | One repo (Week 1's plan) | Two repos (your choice) |
| --- | --- | --- |
| A change to both sides | One PR | Two PRs, merged in order: the contract first, then each side |
| CI | Each workflow first asks "did my folder change?" | Each repo builds only itself, so the backend needs no folder check |
| Studying the code | Everything in one place, in one long list of PRs | Each repo is smaller, and each list of PRs tells one story |
| Keeping both sides in step | Automatic: one commit holds one version of both | Takes care: the contract carries a version, and each side says which one it speaks |
| For a recruiter | One repo to show | A clean Android repo, with a backend repo next to it |

**In Hisaab, and why.**

- **`jeevandaka/hisab`:** the Android app and every doc: the plan, the spec, the designs, the week docs (backend weeks too), the decision records and the learning log. It keeps its name, so no link breaks.
- **`jeevandaka/hisab-backend`:** the backend, with its files at the top of the repo (`build.gradle.kts`, `compose.yaml`, `src/`), its own CI, a short README and `CLAUDE.md` that point to the docs in `hisab`, a copy of the PR template, and its own brand guard.
- **Why two:** you asked for it on 16 Dec, so that each side can be studied on its own, one PR at a time. It's also how many teams you'll join are set up.
- **The bridge between them:** from Week 3, the API contract. Week 3 decides where it lives and how each repo checks itself against it. One catch to know now: both repos are private, so one repo's CI can read the other only with a token, kept as a GitHub secret.
- **Where things run during the week:**

  | Place | What it needs | Notes |
  | --- | --- | --- |
  | Your laptop | Docker Desktop, JDK 25 and an editor | **IntelliJ IDEA**'s free tier is enough: it has basic Spring support and database tools. Android Studio can open the backend, but it has no Spring support |
  | GitHub Actions | Nothing: Docker and Java are there | The judge for every pull request, as in Week 1 |
  | My cloud machine | Docker, Maven Central and Docker Hub | **Checked on 16 Dec:** Docker runs, a PostgreSQL 18 image downloads and starts, and JDK 25 installs. So I can run the backend and all its tests, Testcontainers included, before every push |

- **Each repo has its own check.**
  - In `hisab-backend`, a new workflow, `backend.yml`, runs on every pull request and every push to `main`: (1) the **brand guard**, which fails if the product name appears in the backend's code, because the backend never types it (Extras B); (2) JDK 25 and Gradle, with caching; (3) `spotlessCheck` (formatting, with google-java-format), `test` (every test, Testcontainers included) and `bootJar` (the runnable jar); (4) if something fails, it uploads the test reports. There's no "did my folder change?" step: every file in that repo is the backend.
  - In `hisab`, `android.yml` also runs `:core:model`'s tests. A pure Kotlin module names its test task `test`, not `testDebugUnitTest`, so CI must ask for it. The PR picks the safest way, so that future pure Kotlin modules can't be forgotten.

> **Plan update 4: two repos instead of one.**
>
> The Build Plan, the Product Spec and Week 1 planned one repo with `android/`, `backend/` and `docs/`. On 16 Dec you chose to give the backend its own repo.
>
> - `hisab` keeps the app and every doc. `hisab-backend` is new, and you create it (Part 5).
> - **What changes:** the backend's CI needs no folder check; the backend repo gets its own README, `CLAUDE.md`, PR template and brand guard; a change to both sides takes two PRs, contract first.
> - **What it costs:** keeping the two sides in step takes care from Week 3, when the contract arrives.
> - This doc's pull request updates the Build Plan, the Product Spec, `CLAUDE.md` and the README, and adds the decision record `docs/adr/0002-separate-repos.md`.

### Topic 15: Finding and fixing a bug

**The idea.** A **bug** is a gap between what the code should do and what it does. Changing lines until it seems to work is slow, and often hides the bug instead of fixing it. Good developers follow the same few steps every time:

```mermaid
flowchart TD
  see["1. Notice it:<br/>a red check, a report"] --> repro["2. Reproduce it,<br/>every time"]
  repro --> test["3. Write a test<br/>that fails"]
  test --> narrow["4. Narrow it down:<br/>error, diff, logs, debugger"]
  narrow --> cause["5. Find the root cause:<br/>ask why until it stops"]
  cause --> fix["6. Fix the cause"]
  fix --> keep["7. The test passes:<br/>keep it forever"]
```

**How to read it:** top to bottom, one step after another. The failing test (3) comes before any fix: it proves you understand the bug, and it tells you when the bug is gone.

- **Reproduce:** make it happen on purpose, every time. "It failed once" isn't enough to work with.
- **Narrow it down:** read the error message and the **stack trace** (the list of calls that led to the error) from the first line that's in our code. Look at what changed recently (`git log`, `git diff`). Add a log line, or stop the code at a **breakpoint** in the debugger and look at the values. If it "used to work", `git bisect` finds the commit that broke it by halving the history again and again.
- **Find the root cause:** keep asking "why?". "The shares add up to ₹9.99." Why? "Each share was rounded down." Why? "The code no longer calls `allocate`." That last answer is the cause. Teams call this the **five whys**.
- **Fix the cause, not the symptom:** adding the missing paisa to the last share would make the test pass, and hide the real bug for the next input.
- **Keep the test:** a **regression test** stops a fixed bug from coming back.

*Analogy:* a good doctor. Notice the symptom, run a test that shows it, find the cause, treat the cause and not just the fever, and check again afterwards.

**Why it matters.** Most of a developer's time goes into reading and fixing code, not writing new code. "Tell me about a hard bug you fixed" is a classic interview question, and these steps are the shape of a good answer.

**What teams usually do.**

- A bug arrives as a ticket (a GitHub **Issue**, or a Jira ticket) with the steps to reproduce it, what was expected and what happened instead. Or a reviewer catches it before it merges, which is far cheaper.
- The fix is its own small PR, whose description names the root cause, with a regression test.
- After a serious bug on a live app, a short write-up called a **postmortem** asks what let it through. It's **blameless**: about the process, not the person.

**Choices and trade-offs.**

| Tool | Good for | Its limit |
| --- | --- | --- |
| A test | Showing the bug, and proving it stays fixed | You first need a guess about where the bug is |
| The debugger (IntelliJ or Android Studio) | Seeing every value at one moment | Only on your laptop, one moment at a time |
| Log lines | Following a story over time, on a server too | You see only what someone chose to log |
| `git diff` and `git bisect` | "It worked yesterday" | They find *when* it broke, not *why* |

**In Hisaab, and why.**

- Three bug hunts this week (Part 2). Each is a practice PR that hides one real bug, the way a teammate's change might. Two show up as a red check, and one only when you run the code.
- Follow the steps above: reproduce it, write the failing test first, find the root cause, fix it, and write the cause in a comment on the PR.
- The backend has a debugger too: IntelliJ's **Debug** button runs it with breakpoints, the same way Android Studio does for the app.
- Each bug hunt has three hints, from gentle to strong. Try for 30 minutes before you open one. Getting stuck is part of the practice, not a failure.

---

## Part 2: Build, one round at a time

Each round is one PR from me, then your turn (Part 0.3). I open the next PR only when you tell me the round is done. Every PR targets `main` in its own repo, and every PR description starts with what it must do (the numbers from Part 0.1) and a small picture of its flow, before the walkthrough: what each file does, why this design, and which alternatives were rejected.

| Round | Repo | My PR | Your turn |
| --- | --- | --- | --- |
| 0 | `hisab` | `docs: week 2 plan and decisions` (**this one**) | Read, question and decide (Part 5), and create the backend repo |
| 1 | `hisab` | `build: pure kotlin module core:model` | Experiment: break the wall |
| 2 | `hisab` | `feat(model): money` | **Assignment:** `Money.allocate(ratios)`, in your own PR |
| 3 | `hisab` | `feat(model): split strategies` | **Bug hunt 1:** the lost paisa |
| 4 | `hisab-backend` | `build: backend skeleton` | Experiment: which setting wins? |
| 5 | `hisab-backend` | `ci: backend workflow` | Experiment: your first red check |
| 6 | `hisab-backend` | `feat: postgres, flyway and the first testcontainers test` | **Bug hunt 2:** green check, broken laptop |
| 7 | `hisab-backend` | `feat: health, info and swagger ui` | **Assignment:** the schema version in `/actuator/info`, in your own PR |
| 8 | `hisab-backend` | `feat: problem details and request ids` | **Bug hunt 3:** errors lost their shape |

**Why this order.** The money rounds (1 to 3) come first: small, pure logic in a repo you know, while the backend repo gets set up. On the backend, the skeleton (4) and its CI (5) come before any real code, so every later round is checked, as in Week 1. The database (6) comes before health (7), because the health check reports on the database. Your two assignments sit where the next round builds on them: round 3's percent split uses your `allocate(ratios)`.

**The minimum, if the week goes badly:** rounds 1, 2, 4, 5 and 6, with their turns. That's the Build Plan's "the backend runs on Postgres + `Money` with tests". Rounds 3, 7 and 8 can move to Week 3.

### The rounds in detail

#### Round 1 · `hisab` · `build: pure kotlin module core:model`

- **What it adds:** a new convention plugin, `hisab.jvm.library`; the `:core:model` module with its first test; JUnit 6 for its tests; `android.yml` runs them.
- **Must do:** NFR-5. **You'll see:** CI runs `:core:model`'s first test, in a second or two.
- **Your turn, an experiment: break the wall (10 minutes).** Add `import android.util.Log` to any file in `:core:model` and run `./gradlew :core:model:test`. Read the error, then undo the change. In the learning log, write two lines: what failed, and why we *want* this module to fail that way.

#### Round 2 · `hisab` · `feat(model): money`

- **What it adds:** `Money`, a value class over `Long` paise, with `plus`, `minus`, `unaryMinus`, comparisons, `ZERO`, `ofRupees(…)` and `allocate(parts)`, with its tests.
- **Must do:** FR-1, FR-2 and FR-3. **You'll see:** a test proving ₹100 ÷ 3 = 3334 + 3333 + 3333 paise.
- **Your turn, an assignment: `Money.allocate(ratios)`, in your own PR (1 to 1.5 hours).** Round 3's percent split needs it, so round 3 builds on your code.
  - **The function:** `fun allocate(ratios: List<Int>): List<Money>`. Each share is the total × its ratio ÷ the sum of all the ratios, rounded down. Then the leftover paise go one each to the first people whose ratio isn't zero (Topic 12).
  - **It refuses, with `require(…)`:** an amount below zero, an empty list, a ratio below zero, and ratios that are all zero. It multiplies with `Math.multiplyExact`, so a huge amount fails loudly instead of wrapping round.
  - **Write these tests first**, as one parameterized test, and watch them fail:

    | Amount (paise) | Ratios | Expected shares (paise) |
    | --- | --- | --- |
    | 1000 | 3333, 3333, 3334 | 334, 333, 333 |
    | 1000 | 0, 3333, 3333, 3334 | 0, 334, 333, 333 |
    | 300000 | 5000, 3000, 2000 | 150000, 90000, 60000 |
    | 1 | 1, 1 | 1, 0 |
    | 1000 | 0, 0 | refused |
    | −1000 | 1, 1 | refused |
    | `Long.MAX_VALUE` | 2, 1 | refused: overflow |

  - **Done when:** your branch, your PR with the template filled in, a green check, my review comments answered, and you merge it.
- **Then answer:** question 1 (Money) in the learning log.

#### Round 3 · `hisab` · `feat(model): split strategies`

- **What it adds:** `UserId`, `Share`, `PercentShare`, the sealed `SplitStrategy` with `EqualSplit`, `ExactSplit` and `PercentSplit`, `SplitResult` and `SplitProblem`; table tests, and 10,000 random cases.
- **Must do:** FR-3, FR-4, FR-5 and FR-6. **You'll see:** "₹50 left to assign" proven by a test, and your `allocate(ratios)` working inside `PercentSplit`.
- **Your turn, bug hunt 1: the lost paisa (about 45 minutes).** I open a practice PR, `refactor(model): simpler percent maths`, and its `android` check is red. Find out why, push a fix with a test that would have caught it onto the PR's branch, and write the root cause in a comment.

  <details><summary>Hint 1 (gentle)</summary>

  Open the failed check and read the failing test's message. Which rule broke, and for which input?

  </details>
  <details><summary>Hint 2</summary>

  Run that test on your laptop and add up the shares. Then read the PR's diff: what does the "simpler maths" no longer call?

  </details>
  <details><summary>Hint 3 (strong)</summary>

  Rounding each share on its own loses the leftover paise (Topic 12).

  </details>

- **A stretch, only if you want more:** a fourth split, "by shares" (Rahul and Priya 2 shares each, Jeevan 1), on a branch of your own. It's about 20 lines on top of your `allocate(ratios)`, and it shows the Strategy pattern letting you add a split without touching the other three. Version 1.0 doesn't ship it, so it stays on the branch.
- **Then answer:** question 2 (Splits).

#### Round 4 · `hisab-backend` · `build: backend skeleton`

- **What it adds:** the Gradle wrapper and version catalog, Java 25, Spring Boot 4.2 and Spotless with google-java-format; `BackendApplication`; the shared and per-profile settings files; the repo's README ("Run the backend"), a short `CLAUDE.md` that points to the rules in `hisab`, `.gitignore`, `.gitattributes` and the PR template.
- **Must do:** FR-7, without the database yet. **You'll see:** `./gradlew bootRun` starts an empty backend on port 8080.
- **Your turn, an experiment: which setting wins? (15 minutes).** Start the backend with `SERVER_PORT=9090 ./gradlew bootRun` (in PowerShell: `$env:SERVER_PORT=9090; ./gradlew bootRun`) and check which port it uses. Then add `server.port: 9091` to `application-local.yml`, and start it with and without the variable. In the learning log, write which one won, and why (Topic 3).
- **Then answer:** question 3 (Spring Boot).

#### Round 5 · `hisab-backend` · `ci: backend workflow`

- **What it adds:** `backend.yml`, with the brand guard, JDK 25 and Gradle with caching, `spotlessCheck`, `test` and `bootJar`, and the test reports when something fails; the brand guard script for this repo.
- **Must do:** NFR-2. **You'll see:** a `backend` check on every PR in `hisab-backend`.
- **Your turn, an experiment: your first red check (20 minutes).** On a new branch, break the formatting of one line in `BackendApplication.java` (an extra space is enough), push it and open a draft PR. Watch `backend` fail at `spotlessCheck`, and read its log. Run `./gradlew spotlessApply`, push again and watch it turn green. Then close the PR and delete the branch.

#### Round 6 · `hisab-backend` · `feat: postgres, flyway and the first testcontainers test`

- **What it adds:** `compose.yaml` with PostgreSQL 18; the JDBC and Flyway starters; Spring Boot's Docker Compose support (development only); `V1__init.sql`; the staging and prod database settings, read from environment variables; the first Testcontainers test.
- **Must do:** FR-7, FR-8 and NFR-4. **You'll see:** `bootRun` starts PostgreSQL too, and `flyway_schema_history` shows version 1 (open it in IntelliJ's **Database** tool window).
- **Your turn, bug hunt 2: green check, broken laptop (about 45 minutes).** First run `main`'s backend once, so that your local database has run `V1`. Then I open a practice PR, `docs: clearer schema comment`, and its `backend` check is green. Try it as its "How to try it" says, and the backend won't start on your laptop. Find out why CI is green while your laptop fails, and fix it the right way.

  <details><summary>Hint 1 (gentle)</summary>

  Read the first error line of the startup log, slowly, word by word.

  </details>
  <details><summary>Hint 2</summary>

  What does Flyway keep for each migration that has run (Topic 5)? Where does CI's database come from, and where does yours?

  </details>
  <details><summary>Hint 3 (strong)</summary>

  A migration that has run anywhere is never edited. Where does a change to the database go instead?

  </details>

- **A stretch:** a step in `backend.yml` that fails when a PR edits a migration file that already exists, so CI catches this next time.
- **Then answer:** question 4 (Database).

#### Round 7 · `hisab-backend` · `feat: health, info and swagger ui`

- **What it adds:** Actuator with health (liveness and readiness) and info; springdoc's Swagger UI; the per-profile differences, with a test that starts the `prod` settings.
- **Must do:** FR-9, FR-10 and FR-13. **You'll see:** `/actuator/health` says `UP`, and Swagger UI opens.
- **Your turn, an assignment: the schema version in `/actuator/info`, in your own PR (1 to 1.5 hours).** "Which migration has run on staging?" is a real question on a real team. Write your first Spring bean: an `InfoContributor` that adds `"database": {"schemaVersion": "1"}` to `/actuator/info`.
  - There are two ways to get the number: ask Flyway's own bean (`flyway.info().current()`), or read the `flyway_schema_history` table with `JdbcClient`. Pick one, and say why in your PR.
  - Ask for what you need in the constructor (constructor injection, Topic 1).
  - Add a test that starts the backend with Testcontainers and checks the new field.
  - Also do the health drill from Part 4.

#### Round 8 · `hisab-backend` · `feat: problem details and request ids`

- **What it adds:** `RequestIdFilter`, `ProblemDetailsHandler`, the log formats (text locally, JSON on servers), and their tests.
- **Must do:** FR-11 and FR-12. **You'll see:** a wrong address returns Problem Details with a request ID, and that ID is in the log.
- **Your turn, bug hunt 3: errors lost their shape (about 45 minutes).** I open a practice PR, `refactor: one shared package for web classes`, and its `backend` check is red: the error tests no longer get Problem Details back. Find out why Spring no longer uses our handler, and fix it.

  <details><summary>Hint 1 (gentle)</summary>

  The handler class still exists, and it still compiles. So does Spring know about it?

  </details>
  <details><summary>Hint 2</summary>

  How does Spring find the classes it builds (Topic 1)? Where does it start looking?

  </details>
  <details><summary>Hint 3 (strong)</summary>

  Compare the handler's package with `BackendApplication`'s package.

  </details>

- **Then answer:** question 5 (Production habits).

**How a bug hunt runs.** The practice PR is labelled `practice` and is never merged, so `main` never holds a planted bug. Its description reads like a teammate's: what the change does and how to try it, with no clue about the bug. You fix it on the PR's own branch, so the fix shows up right there in the PR. When you're done, ask me to review your fix. Then I close the PR and delete its branch.

### The two repos after this week

```
hisab/                              ← the app and every doc
├── .github/workflows/android.yml   ← also runs :core:model's tests
├── docs/                           ← this doc, the Build Plan, ADR 0002
└── android/
    ├── build-logic/convention/     ← + hisab.jvm.library
    └── core/model/                 ← new: Money and the splits, pure Kotlin

hisab-backend/                      ← new repo: the backend
├── .github/workflows/backend.yml   ← its own check
├── .github/pull_request_template.md
├── scripts/brand-guard.sh          ← the backend never types the product name
├── README.md, CLAUDE.md            ← both point to the docs in hisab
├── build.gradle.kts, settings.gradle.kts
├── gradle/libs.versions.toml       ← the versions Spring Boot's BOM doesn't pick
├── compose.yaml                    ← PostgreSQL 18 for your laptop
└── src/
    ├── main/java/com/jeevandaka/hisab/
    │   ├── BackendApplication.java
    │   └── common/                 ← request IDs and errors, for every feature
    ├── main/resources/
    │   ├── application.yml         ← plus application-local, -staging and -prod
    │   └── db/migration/V1__init.sql
    └── test/java/…                 ← unit, slice and Testcontainers tests
```

### What you'll see this week

There's no new screen. You'll see the backend in a terminal and a browser:

```
$ cd hisab-backend
$ ./gradlew bootRun
… Started BackendApplication in 3.4 seconds

$ curl -s localhost:8080/actuator/health
{"status":"UP","components":{"db":{"status":"UP", …}, …}}

$ curl -i localhost:8080/api/v1/nope
HTTP/1.1 404
X-Request-Id: 9d3f2c1e-5b7a-4c1e-9a0f-2f6e8d1b4c3a
Content-Type: application/problem+json

{"type":"about:blank","title":"Not Found","status":404,"detail":"…",
 "instance":"/api/v1/nope","requestId":"9d3f2c1e-5b7a-4c1e-9a0f-2f6e8d1b4c3a"}
```

And in a browser, `http://localhost:8080/swagger-ui.html`.

**Designs used:** none. Nothing on screen changes this week.

**API contract changes:** none. The contract starts in Week 3. This week's addresses come from Actuator and springdoc, not from our own code.

---

## Part 3: Design

### 3.1 The backend's parts

```mermaid
flowchart LR
  phone["Phone app<br/>(from Week 4)"]
  you["You: browser or curl"]
  subgraph backend["Backend: one jar"]
    tomcat["Tomcat<br/>port 8080"]
    filter["RequestIdFilter<br/>runs first"]
    front["DispatcherServlet<br/>Spring's front desk"]
    act["Actuator<br/>health and info"]
    docs["springdoc<br/>Swagger UI"]
    errors["ProblemDetailsHandler"]
    later["Feature controllers<br/>(from Week 4)"]
    pool["Connection pool<br/>HikariCP"]
    flyway["Flyway<br/>runs at startup"]
  end
  db[("PostgreSQL 18<br/>in Docker")]
  logs["Logs<br/>text locally, JSON on servers"]
  phone --> tomcat
  you --> tomcat
  tomcat --> filter --> front
  front --> act
  front --> docs
  front -.-> later
  front -- "on any error" --> errors
  act --> pool
  flyway --> pool
  pool --> db
  backend -. "every line carries the request ID" .-> logs
```

**How to read it:** a request comes in from the left. Tomcat hands it to our filter first, then to Spring's front desk, which sends it to Actuator, to Swagger UI or (from Week 4) to a feature. Any error goes to `ProblemDetailsHandler`. The database sits on the right, reached only through the connection pool. The dotted box arrow means every part writes logs, and every log line carries the request ID.

**The key rule:** nothing reaches the database except through the pool, and from Week 4 only repositories use the pool. Controllers never touch it.

### 3.2 What happens when you run `bootRun`

```mermaid
sequenceDiagram
  autonumber
  participant You
  participant G as Gradle bootRun
  participant B as Spring Boot
  participant D as Docker Compose
  participant P as PostgreSQL 18
  participant F as Flyway
  participant T as Tomcat
  You->>G: ./gradlew bootRun
  G->>B: start BackendApplication, no profile chosen, so local
  B->>B: read application.yml, then application-local.yml
  B->>D: docker compose up, using compose.yaml
  D->>P: start the container (or reuse the running one)
  B->>P: wait until port 5432 answers
  B->>B: build the beans (auto-configuration)
  B->>F: migrate
  F->>P: run V1 if it has not run yet, record it with its checksum
  B->>T: start on port 8080
  T-->>You: Started BackendApplication
```

**How to read it:** time runs from top to bottom, and each vertical line is one part. Gradle starts Spring Boot (1, 2), which reads its settings (3). Docker Compose starts PostgreSQL (4, 5), and Spring Boot waits for it (6). Then the beans are built (7), Flyway brings the schema up to date (8, 9), and Tomcat opens port 8080 (10, 11). If any step fails, the backend stops with an error, and nothing half-started is left serving requests.

### 3.3 One request, when it goes wrong

```mermaid
sequenceDiagram
  autonumber
  participant C as curl, or the phone from Week 4
  participant R as RequestIdFilter
  participant D as DispatcherServlet
  participant H as ProblemDetailsHandler
  participant L as Log
  C->>R: GET /api/v1/nope (through Tomcat)
  R->>R: no safe X-Request-Id, so make a new one
  R->>L: put requestId 9d3f… into MDC
  R->>R: add X-Request-Id to the response
  R->>D: pass the request on
  D->>D: no endpoint has this address
  D->>H: NoResourceFoundException
  H->>L: one line, tagged 9d3f…
  H-->>D: ProblemDetail 404, with requestId
  D-->>R: the response
  R->>R: clear MDC, even after an error
  R-->>C: 404, application/problem+json
```

**How to read it:** a solid arrow is a call, and a dashed arrow is the answer coming back. The filter gives the request its ID before anything else happens (2 to 4), so every log line has it, including lines written by Spring itself. The error handler builds the problem from the same ID (8, 9). At the very end, the filter clears the ID (11), so the next request on this thread doesn't inherit it.

### 3.4 LLD: the backend pieces, and how they were reached

**Step 1: the use cases.** What must this week's backend let someone do? These are Part 0's FR-7 to FR-13, told as small stories.

1. I run one command and get a working backend with its database.
2. Docker or a monitor asks "are you alive?" and "are you ready?", and gets answers that lead to the right action.
3. Any error reaches the phone in one shape, without internals.
4. Every log line of one request carries the same ID, and the phone receives that ID.
5. The same jar behaves correctly on my laptop, on staging and in production.
6. Every database gets the same shape, in the same order.

**Steps 2 and 3: the classes.** Most of this week's backend is settings and libraries, not our own classes. That's normal for a skeleton. Only two pieces of behaviour are ours:

| Piece | Knows | Does | What kind of thing it is |
| --- | --- | --- | --- |
| `BackendApplication` | Nothing | Starts Spring | The main class |
| `RequestIdFilter` | The header name `X-Request-Id`, the MDC key `requestId`, what a safe ID looks like | Picks or makes the ID, puts it in MDC and the response, clears MDC | A filter (`OncePerRequestFilter`, which Spring guarantees runs once per request) |
| `ProblemDetailsHandler` | Nothing | Turns any exception into a `ProblemDetail` with the `requestId`; hides internals on a 500 | A `@RestControllerAdvice` built on Spring's `ResponseEntityExceptionHandler` |
| Settings files, `compose.yaml`, `V1__init.sql` | The differences per profile, the database, the schema | — | Files, not classes |
| Actuator, Flyway, springdoc, HikariCP | — | Health, migrations, API docs, connections | Libraries, set up by auto-configuration |

**Step 4: how they connect.** The filter and the handler never call each other. They share the ID through **MDC**, the logging notebook for the current request: the filter writes it, and the handler reads it. That keeps the handler simple, and it means any other code that logs gets the ID for free.

**Step 5: the rules, and where each one lives.**

| Rule | Lives in | Why there |
| --- | --- | --- |
| Every log line of a request carries its ID | `RequestIdFilter`, which runs first, plus MDC | One place that can't be skipped |
| No internals ever reach a client | `ProblemDetailsHandler`'s catch-all for unexpected errors | Every error passes through it |
| An outside ID is used only if it looks safe | `RequestIdFilter` | Stops log injection at the door |
| The schema changes only through migrations | Flyway, which checks every checksum at startup | The robot catches an edited migration |
| No secrets in git | `application-staging.yml` and `application-prod.yml` read `${DB_PASSWORD}` and friends from the environment | Servers fail at startup if a secret is missing |
| Liveness never depends on the database | The health group settings | Prevents restart storms |
| Swagger UI is off in production | `application-prod.yml`, checked by a test | A test catches it if someone switches it back on |

**Step 6: walking the scenarios.** Walking use cases 2 to 4 through early drafts changed the design three times:

- **Draft 1: each controller adds the request ID to its own logs.** Walking use case 4 showed two holes: someone forgets it in one controller, and errors that happen before any controller (an unknown address) get no ID at all. **Fix:** one filter, first in line, for every request.
- **Draft 2: the error handler copies the exception's message into `detail`.** Walking use case 3 with a database error showed that the message can contain table and column names. **Fix:** an unexpected error says only "Something went wrong" and gives the request ID; the full error goes to the log.
- **Draft 3: one health address that includes the database, used for everything.** Walking use case 2 with a short database outage showed every backend being restarted in a loop. **Fix:** separate liveness (no database) and readiness (with the database).

```mermaid
classDiagram
  direction LR
  class OncePerRequestFilter {
    <<Spring>>
  }
  class RequestIdFilter {
    header X-Request-Id
    mdcKey requestId
    doFilterInternal(request, response, chain)
  }
  class ResponseEntityExceptionHandler {
    <<Spring>>
  }
  class ProblemDetailsHandler {
    <<RestControllerAdvice>>
    handleUnexpected(exception) ProblemDetail
  }
  class MDC {
    <<SLF4J>>
    put(key, value)
    get(key)
    remove(key)
  }
  class ProblemDetail {
    <<Spring>>
    type
    title
    status
    detail
    instance
    properties
  }
  OncePerRequestFilter <|-- RequestIdFilter
  ResponseEntityExceptionHandler <|-- ProblemDetailsHandler
  RequestIdFilter ..> MDC : writes the ID
  ProblemDetailsHandler ..> MDC : reads the ID
  ProblemDetailsHandler ..> ProblemDetail : builds
```

**How to read it:** each box is a class, with its name on top and what it holds or does below. A line with a hollow triangle means "is a kind of": `RequestIdFilter` is a kind of Spring's `OncePerRequestFilter`. A dotted arrow means "uses". The tag in `<< >>` says where the class comes from: `Spring` and `SLF4J` (the logging library) are libraries; ours are the two classes without a library tag. The filter and the handler have no line between them: they share the ID only through MDC.

### 3.5 The Android modules after this week

```mermaid
flowchart TB
  versions["libs.versions.toml<br/>every version, once"]
  logic["build-logic<br/>hisab.android.application, .library, .compose, .hilt<br/>+ hisab.jvm.library (new)"]
  subgraph built["Modules"]
    app[":app"]
    ds[":core:designsystem"]
    model[":core:model (new)<br/>pure Kotlin: Money and the splits"]
  end
  versions --> logic
  logic -. configures .-> app
  logic -. configures .-> ds
  logic -. configures .-> model
  app --> ds
  app -. "uses it from Week 3" .-> model
```

**How to read it:** a solid arrow means "uses": `:app` uses `:core:designsystem`. A dotted arrow from `build-logic` shows where the shared build settings come from. The dotted arrow from `:app` to `:core:model` is a link that starts in Week 3, when screens first show money.

**The key rules:**

- `:core:model` depends on nothing: no Android, no other module. That's what "pure Kotlin" means, and its convention plugin doesn't even add Android to it.
- `:core:designsystem` and `:core:model` still don't know each other (Week 1, Part 3). A screen passes `money.paise` to the design system's components.

### 3.6 LLD: money and splits, how the design was reached

This is the classic "Design Splitwise" core, so it gets the full six steps from the Build Plan.

#### Step 1: Write the use cases as plain sentences

These are Part 0's FR-1 to FR-6, told as small stories.

1. Split ₹1,200 equally between Rahul, Priya and me: ₹400 each.
2. Split ₹100 equally between three people: 3334, 3333 and 3333 paise, and the same people get the extra paisa every time.
3. Split ₹2,500 exactly: Rahul ₹1,000 and Priya ₹1,500.
4. Split ₹3,000 by percent: 50%, 30% and 20%.
5. While I type, the screen shows "₹50 left to assign" or "the percents add up to 99.5%", and Save stays off.
6. A balance can be negative ("you owe ₹400"), using the same money type.
7. A total of zero, nobody to split with, a person listed twice, or a negative share is refused, with a reason.
8. No sum ever goes wrong silently, however big the numbers.

#### Step 2: Nouns become classes, verbs become functions

- **Nouns:** amount, total, share, person, split (equal, exact, percent), percent, leftover paisa, reason, balance.
- **Verbs:** split, add up, allocate, refuse, show what's left.

Now filter the nouns:

- "Amount", "total" and "balance" are all **`Money`**. One type, signed (use case 6).
- "Person" becomes **`UserId`**, a small value class. There's no `User` class yet (Week 4), and splitting needs only the ID.
- "Share" becomes **`Share`**: a person and an amount. The Build Plan calls it `ExpenseShare`; it's the same thing, and it joins `Expense` in Week 6.
- "Percent" becomes **basis points**, an `Int`, inside **`PercentShare`**: a person and their basis points.
- "Split (equal, exact, percent)" becomes the **`SplitStrategy`** sealed interface with three strategies.
- "Leftover paisa" isn't a class. It's a rule inside `Money.allocate`.
- "Refuse, with a reason" becomes **`SplitResult.Invalid`** holding a **`SplitProblem`**. "₹50 left to assign" is `SplitProblem.AmountsDontAddUp(left = ₹50)`.
- "Show what's left" is the screen's job (Week 6), using that problem's numbers.

#### Step 3: For each class, what it knows and what it does

| Class | Knows (its data) | Does (its functions) | What kind of thing it is |
| --- | --- | --- | --- |
| `Money` | `paise: Long` | `plus`, `minus`, `unaryMinus`, `compareTo`, `allocate(parts)`, `allocate(ratios)` | A value object: a value class |
| `UserId` | `value: String` | Nothing | A value object: a value class |
| `Share` | `userId`, `amount: Money` | Nothing | A value object: a data class |
| `PercentShare` | `userId`, `basisPoints: Int` | Nothing | A value object: a data class |
| `SplitStrategy` | Nothing | `split(total): SplitResult` | A sealed interface |
| `EqualSplit` | `participants: List<UserId>` | `split` | A strategy |
| `ExactSplit` | `shares: List<Share>` | `split` | A strategy |
| `PercentSplit` | `percents: List<PercentShare>` | `split` | A strategy |
| `SplitResult` | `Ok(shares)` or `Invalid(problem)` | Nothing | A sealed result type |
| `SplitProblem` | One of: `NoParticipants`, `RepeatedParticipant(userId)`, `TotalNotPositive`, `NegativeShare(userId)`, `AmountsDontAddUp(left: Money)`, `PercentsDontAddUp(leftBasisPoints: Int)` | Nothing | A sealed type: every reason a split can be refused |

`left` is positive when there's still money to assign, and negative when the shares come to more than the total.

#### Step 4: How the classes connect

| Pair | How they connect | Why |
| --- | --- | --- |
| `EqualSplit`, `ExactSplit`, `PercentSplit` → `SplitStrategy` | Each **is a** `SplitStrategy` | The screen holds "a strategy" and calls `split` without knowing which |
| `SplitStrategy` → `SplitResult` | Returns one | A user mistake is a normal outcome, not a crash |
| `SplitResult.Ok` → `Share` | Holds many: **composition** | These shares mean nothing without the result that made them |
| `ExactSplit` → `Share`, `PercentSplit` → `PercentShare` | Holds its own inputs | Each strategy carries what only it needs, so `split(total)` fits all three |
| `EqualSplit`, `PercentSplit` → `Money.allocate` | Uses it | The leftover rule lives in exactly one place |
| `Share` → `UserId`, `Money` | Has one of each | A share is "who" plus "how much" |
| `:core:model` → anything else | **Nothing, on purpose** | The domain knows nothing about Android, the UI or the database |

#### Step 5: The rules, and where each one lives

| Rule | Lives in | Why there |
| --- | --- | --- |
| Money is a whole number of paise, never a fraction and never a `Double` | `Money`, which holds only a `Long` | Bad money can't even be created |
| No sum or product silently wraps round | `Money`, through exact arithmetic | An overflow stops loudly instead of giving a wrong number |
| Shares add up to exactly the total | Each strategy, checked by the random tests | The ledger's "balances sum to zero" depends on it |
| Leftover paise go one each to the first people whose part isn't zero, in list order | `Money.allocate` | One rule, in one place, for every split |
| The total is above zero, there's at least one person, and nobody is listed twice | Every strategy, through one shared check | The same basic rules for every split |
| No share and no percent is below zero | `ExactSplit` and `PercentSplit` (equal shares can't be negative) | Each strategy checks its own inputs |
| Percents add up to exactly 10,000 basis points | `PercentSplit` | Only it has percents |
| User mistakes are results; bugs are exceptions | `SplitResult` for the first; `require(…)` for the second | The screen can show "₹50 left" while you type; a bug still fails loudly |
| Money becomes text only on screen | `InrFormatter` in the design system; `Money` has no `format` | One format everywhere, at the very edge |

#### Step 6: Walk real scenarios through the design

**Scenario A: "₹100 for chai, split equally between Rahul, Priya and Jeevan."**

```mermaid
sequenceDiagram
  autonumber
  participant UI as Add-expense screen (Week 6)
  participant S as EqualSplit
  participant M as Money
  UI->>S: EqualSplit(Rahul, Priya, Jeevan).split(10000 paise)
  S->>S: total above 0, three people, nobody twice
  S->>M: allocate(3)
  M->>M: 10000 / 3 is 3333 each, with 1 paisa left over
  M-->>S: 3334, 3333, 3333
  S-->>UI: Ok(Rahul 3334, Priya 3333, Jeevan 3333)
  Note over UI: shows 33.34, 33.33 and 33.33 rupees
```

**How to read it:** the screen hands the strategy the total in paise (1). The strategy checks the basic rules (2), then asks `Money` to allocate (3). `Money` rounds every share down and gives the one leftover paisa to the first person (4, 5). The strategy pairs the amounts with the people, in the same order (6).

**Scenario B: "₹2,500 for the hotel. Rahul ₹1,000, Priya ₹1,450", typed exactly.**

```mermaid
sequenceDiagram
  autonumber
  participant UI as Add-expense screen (Week 6)
  participant S as ExactSplit
  UI->>S: ExactSplit(Rahul 100000, Priya 145000).split(250000)
  S->>S: basic rules pass, no share below zero
  S->>S: the shares add up to 245000
  S-->>UI: Invalid(AmountsDontAddUp, left 5000 paise)
  Note over UI: shows 50 rupees left to assign, and Save stays off
```

**How to read it:** nothing crashes. The strategy finds the shares 5000 paise short (3) and says so (4), and the screen turns that number into words. When Priya's share becomes ₹1,500, the same call returns `Ok`.

If a step feels awkward, change the design and walk it again. Four drafts didn't survive:

- **Draft 1: `Money(val rupees: Double)`.** Scenario A gave 33.333333333333336 rupees, three times. **Rejected:** decimals can't hold money exactly (Topic 11).
- **Draft 2: round each share to the nearest paisa.** Scenario A gave 3333 × 3 = 9999: one paisa vanished, and the group's balances stopped adding up to zero. **Fix:** allocate (Topic 12).
- **Draft 3: `interface SplitStrategy { fun split(total: Money, people: List<UserId>): List<Share> }`, throwing an exception when amounts don't add up.** Scenario B showed two problems. An exact split needs an amount per person, which this signature has nowhere to put. And "doesn't add up yet" is the normal state while typing, so the screen would be catching exceptions on every key press. **Fix:** each strategy holds its own inputs, and `split(total)` returns a result.
- **Draft 4: leftover paise go to the first people in the list, whoever they are.** Walking a percent split of ₹10 with a person at 0% first in the list (0%, 33.33%, 33.33%, 33.34%) gave that person a paisa: 1, 333, 333, 333. Someone who isn't paying for anything was charged. **Fix:** leftovers go only to people whose part isn't zero. A leftover is always smaller than the number of those people, so one paisa each is always enough.

#### The final class diagram

```mermaid
classDiagram
  direction TB
  class Money {
    <<value class>>
    paise Long
    plus(other) Money
    minus(other) Money
    allocate(parts) List~Money~
    allocate(ratios) List~Money~
  }
  class UserId {
    <<value class>>
    value String
  }
  class Share {
    userId UserId
    amount Money
  }
  class PercentShare {
    userId UserId
    basisPoints Int
  }
  class SplitStrategy {
    <<sealed interface>>
    split(total) SplitResult
  }
  class EqualSplit {
    participants List~UserId~
  }
  class ExactSplit {
    shares List~Share~
  }
  class PercentSplit {
    percents List~PercentShare~
  }
  class SplitResult {
    <<sealed interface>>
  }
  class Ok {
    shares List~Share~
  }
  class Invalid {
    problem SplitProblem
  }
  class SplitProblem {
    <<sealed interface>>
    NoParticipants
    RepeatedParticipant
    TotalNotPositive
    NegativeShare
    AmountsDontAddUp
    PercentsDontAddUp
  }
  SplitStrategy <|.. EqualSplit
  SplitStrategy <|.. ExactSplit
  SplitStrategy <|.. PercentSplit
  SplitResult <|.. Ok
  SplitResult <|.. Invalid
  SplitStrategy ..> SplitResult : returns
  EqualSplit ..> Money : allocate(parts)
  PercentSplit ..> Money : allocate(ratios)
  ExactSplit *-- Share
  PercentSplit *-- PercentShare
  Ok *-- Share
  Invalid --> SplitProblem
  Share --> UserId
  Share --> Money
  PercentShare --> UserId
```

**How to read it:** a dotted line with a hollow triangle means "is a kind of": `EqualSplit` is a kind of `SplitStrategy`. A filled diamond means "is made of": an `ExactSplit` is made of its shares. A plain arrow means "has one". A dotted arrow means "uses": `EqualSplit` uses `Money.allocate`. `List~Money~` is how the diagram writes `List<Money>`. The tag in `<< >>` says what kind of thing it is; the four classes without a tag are data classes.

### 3.7 A pull request in each repo

```mermaid
sequenceDiagram
  autonumber
  participant Dev as Claude or you
  participant H as PR in hisab
  participant A as android.yml
  participant K as PR in hisab-backend
  participant B as backend.yml
  Dev->>H: push a branch, open a PR
  H->>A: pull_request event
  A->>A: did android/ change?
  A-->>H: every Android check, or skip, which counts as passed
  Dev->>K: push a branch, open a PR
  K->>B: pull_request event
  B-->>K: brand guard, format, tests with Docker, the jar
  Note over H,K: each repo merges on its own, with a green check and your review
```

**How to read it:** two separate stories, one per repo. In `hisab`, `android.yml` first asks whether `android/` changed (3). A docs-only PR, such as this one, skips the build, which counts as passed. In `hisab-backend`, every file is backend code, so `backend.yml` always runs everything (5 to 7). A change to both sides takes two PRs, one in each repo, with the contract first (from Week 3).

---

## Part 4: Check

### The tests, in plain words

The first four rows live in `hisab` (in `:core:model`), and the next four in `hisab-backend`.

| Test | What it checks | Kind of test |
| --- | --- | --- |
| `MoneyTest` | Adding, subtracting, comparing; `ofRupees(100)` is 10000 paise; an overflow stops with an error instead of wrapping round (`Long.MAX_VALUE` plus one paisa) | Unit test, plain Kotlin |
| `MoneyAllocateTest` | ₹100 ÷ 3 = 3334 + 3333 + 3333; 2 paise ÷ 3 = 1 + 1 + 0; splitting into zero parts or splitting a negative amount throws. By ratios, including the 0% trap from Draft 4: your tests, from your round 2 PR | Unit test, with table-style tests (JUnit's **parameterized tests**: one test, many rows of inputs and answers) |
| `EqualSplitTest`, `ExactSplitTest`, `PercentSplitTest` | Each use case from Part 3.6, and each `SplitProblem`, including "₹50 left" and "too much by ₹10" | Unit tests |
| `SplitPropertyTest` | 10,000 random totals and groups, with a fixed seed so a failure can be repeated: shares always add up to the total, no share is ever negative, equal shares differ by at most one paisa, and the extra paise always sit at the front | A **property test**: it checks a rule over many random inputs instead of a few hand-picked ones |
| `RequestIdFilterTest` | A safe incoming ID is kept; one with a line break, or one that's too long, is replaced; the response always has `X-Request-Id`; MDC is empty after the request, even when the request fails | Unit test with fake requests |
| `ProblemDetailsHandlerTest` | 404, 400 and 500 come back as `application/problem+json` with a `requestId`; a 500 never shows the exception's message | Slice test (MockMvc), with a small controller that exists only in the test and throws on purpose |
| `BackendApplicationTests` | The backend starts on a real PostgreSQL 18; Flyway applied version 1; `/actuator/health` is `UP` with the database `UP`; the liveness and readiness addresses answer; `/actuator/info` shows the version (and, after your round 7 PR, the schema version); Swagger UI opens | Integration test with Testcontainers |
| `ProdProfileTest` | With the `prod` settings, Swagger UI and the API description are off, and health shows no details | Integration test with Testcontainers |
| Formatting | Java follows google-java-format, and Kotlin follows ktlint | CI (Spotless) |
| Brand guard | "Hisaab" is typed only in `android/gradle.properties` in `hisab`, and nowhere in `hisab-backend`'s code | CI, in each repo |
| Bug hunt fixes | Each fix comes with a regression test that fails before the fix and passes after it | You, in rounds 3, 6 and 8 |
| By hand | The health drill below; the Flyway lesson comes with bug hunt 2 | You, once |

### Done when

- [ ] `./gradlew bootRun` in `hisab-backend` starts PostgreSQL in Docker and the backend, and `http://localhost:8080/actuator/health` shows `UP`, with `db` `UP`.
- [ ] `http://localhost:8080/swagger-ui.html` opens on your laptop.
- [ ] `curl -i http://localhost:8080/api/v1/nope` returns a 404 Problem Details body with a `requestId`. The same ID is in the `X-Request-Id` header and in the log line.
- [ ] The tests prove ₹100 ÷ 3 = 3334 + 3333 + 3333 paise, and that shares always add up, over 10,000 random cases.
- [ ] Each repo's check is green on every Week 2 PR: `android` in `hisab` (with `:core:model`), and `backend` in `hisab-backend`. A docs-only PR in `hisab` skips the Android build and still passes.
- [ ] **Bug hunt 2 is done:** you've watched Flyway refuse an edited migration, and fixed it the right way.
- [ ] **The health drill:** while the backend runs, stop the PostgreSQL container (in Docker Desktop, or with `docker compose stop` in `hisab-backend`). `/actuator/health/readiness` turns `DOWN`, and `/actuator/health/liveness` stays `UP`. Start it again, and readiness comes back.
- [ ] All nine rounds are done: your two PRs merged, the three bug hunts fixed and closed, and the three experiments written up in the learning log.

### The gates, round by round

Week 1 had three gates for the whole week. With one PR at a time, they move into each round (Part 0.3):

1. **Review, before you merge.** Ask at least three questions or leave three comments on each of my PRs. I answer them, and change the PR where you're right, before you merge it.
2. **Your turn, before the next round.** The round's assignment, bug hunt or experiment (Part 2). This replaces Week 1's single "change it yourself": you now do one in every round.
3. **Explain back, as you go.** Each of the five questions below belongs to a round. Answer it in your own words in `docs/learning-log.md` when that round is done. A shaky answer means we go over that part again before the next round starts.

### Five explain-back questions

1. **Money** (after round 2). Why is money a `Long` of paise, and not a `Double` or a `BigDecimal`? What does `Money.allocate` do with ₹100 ÷ 3, why does the extra paisa go to the first person, and what would go wrong with plain rounding? Why can a `Money` be negative?
2. **Splits** (after round 3). How does the Strategy pattern show up in our split code? Why is `SplitStrategy` a *sealed* interface, and why does `split` return a `SplitResult` instead of throwing an exception when the amounts don't add up?
3. **Spring Boot** (after round 4). What happens between typing `./gradlew bootRun` and seeing "Started BackendApplication"? Explain starters, auto-configuration and the container in your own words, and compare the container with Hilt.
4. **Database** (after round 6). Why do we change the database only through Flyway migrations? What happens if you edit `V1` after it has run, and why is that good? Why do our tests use Testcontainers with a real PostgreSQL instead of H2?
5. **Production habits** (after round 8). What does each profile change, and where do the staging and production passwords come from? Follow one failed request: where does its request ID come from, where does it appear, and what does the phone receive? Why doesn't the liveness check include the database?

---

## Part 5: Decide

### Your part this week (about 13 hours)

1. Read this doc and question anything (about 2.5 hours).
2. Answer the open decisions below, or say "go with the recommendations".
3. **Create the backend repo** (5 minutes):
   - Open [New repository](https://github.com/new) on GitHub. Owner `jeevandaka`, name `hisab-backend`, **Private**, and tick **Add a README**, so that `main` exists for the first PR. Leave the `.gitignore` and the licence empty: round 4 adds them.
   - If the Claude GitHub App has access to selected repositories only, add `hisab-backend` in its settings on GitHub.
   - Tell me, and I add it to the project, so that every thread can work in it.
4. **Set up your laptop for the backend** (about 30 to 45 minutes):
   - **Docker Desktop**, from docker.com. It's free for personal projects. On Windows, let it use WSL 2 when it asks; virtualisation must be switched on in the BIOS. Check it works with `docker run --rm hello-world`.
   - **IntelliJ IDEA.** The free tier is enough. You'll open the `hisab-backend` folder in it, the same way you open `android/` in Android Studio.
   - **JDK 25.** IntelliJ downloads it for you. In **File → Project Structure**, open the SDK list, choose **Download JDK**, then version 25 from Eclipse Temurin.
5. Say "go". I open round 1's PR, and we go round by round (Part 2).

| Your time | Hours |
| --- | --- |
| Read and question this doc | 2.5 |
| Create the repo, and set up your laptop | 0.75 |
| Review eight PRs | 3 |
| Your two PRs | 2.5 |
| Three bug hunts | 2.25 |
| Three experiments, and the health drill | 1 |
| Five questions | 1 |
| **In all** | **about 13, so this week likely runs 8 to 10 days** |

### Open decisions

| # | Question | My recommendation | Why, in one line |
| --- | --- | --- | --- |
| 1 | Java version for the backend | **Java 25** | The newest LTS; Spring Boot 4.2 supports it, so nothing needs upgrading before v2.0 |
| 2 | PostgreSQL version | **18** | 19 is four weeks old; 18 has a year of fixes, and every tool we use supports it |
| 3 | Redis now, as the plan says, or in Week 14 (Plan update 1) | **Week 14** | Nothing uses it until rate limits; until then it only slows tests and can turn health `DOWN` |
| 4 | What `V1` creates (Plan update 2) | **No tables: only the starting point** | Each table arrives with its own feature and design, starting with `users` in Week 4 |
| 5 | A currency field in `Money` (Plan update 3) | **No: INR only** | Several currencies are a non-goal, and a field nobody reads is a field nobody tests |
| 6 | Test library for `:core:model` | **JUnit 6**, like the backend | Table-style tests suit money; the Android UI tests stay on JUnit 4, which Robolectric needs |
| 7 | The backend repo's name, and what stays in `hisab` (Plan update 4) | **`hisab-backend`; `hisab` keeps the app and every doc** | No renames, so no link breaks, and the plan and the week docs keep one home |
| 8 | How bug hunts arrive | **As practice PRs, labelled `practice` and never merged** | Like catching a teammate's bug in review, and `main` never holds a planted bug |
| 9 | Pace: the new loop adds about 4 hours a week (Plan update 5) | **Let a week run longer when its tasks need it, and look at the calendar again after Week 3** | Learning is the point; cutting your tasks to keep the dates would undo what you asked for |

### Everything decided, at a glance

| Topic | Decision |
| --- | --- |
| Repos | `hisab`: the Android app and every doc. `hisab-backend`: the backend, with its own CI, README, `CLAUDE.md`, PR template and brand guard |
| Way of working | Part 0 first (requirements and flows); one PR at a time; every round ends with your turn; the five questions answered round by round |
| Bug hunts | Practice PRs labelled `practice`, never merged; you fix the root cause on the PR's branch, with a regression test |
| Backend | Java 25, Spring Boot 4.2, Spring MVC, Gradle with Kotlin build scripts, in its own repo |
| Packages | By feature, under `com.jeevandaka.hisab`; `common` for pieces every feature uses. Main class `BackendApplication` |
| Profiles | `local` (the default), `staging`, `prod`. Staging differs from prod only in Swagger UI |
| Secrets | Environment variables on servers; never in git. The local database's password is a throwaway |
| Database | PostgreSQL 18, the same Debian-based image on your laptop, in tests and on the server |
| Local services | `compose.yaml` in `hisab-backend`, started for you by Spring Boot's Docker Compose support (development only) |
| Migrations | Flyway, plain SQL, never edited after running; `V1` marks the start; `clean` stays off |
| Data access | Only the connection pool this week. JPA arrives with the first entity in Week 4 |
| Health | Actuator `health` and `info` only; liveness without the database, readiness with it; details on your laptop only |
| Errors | Problem Details for every error, with a `requestId`; no internals on a 500; our own `type` addresses come with the contract in Week 3 |
| Logs | A request ID on every line, from `RequestIdFilter`; readable text locally, JSON (ECS) on servers; no secrets or personal data |
| API docs | springdoc and Swagger UI, on in `local` and `staging`, off in `prod` |
| Backend tests | JUnit 6, AssertJ, MockMvc, Testcontainers with PostgreSQL 18; no H2 |
| Formatting | Spotless with google-java-format (Java) and ktlint (Kotlin build scripts) |
| Java style | No Lombok: records cover most of it, and you must be able to read every line. Packages marked `@NullMarked` |
| CI | `backend.yml` in `hisab-backend`, on every PR and every push to `main`, with its own brand guard; `android.yml` in `hisab` also runs `:core:model`'s tests |
| Redis | Week 14, with rate limiting |
| `:core:model` | Pure Kotlin, through a new `hisab.jvm.library` convention plugin; depends on nothing; JUnit 6 |
| Money | A value class over `Long` paise; signed; exact arithmetic; no currency field; formatted only on screen |
| Splits | A sealed `SplitStrategy` with `EqualSplit`, `ExactSplit` and `PercentSplit`; percents in basis points; leftover paise to the first people whose part isn't zero; user mistakes as `SplitResult.Invalid`, bugs as exceptions |

---

## Extras

### A. Versions (checked 16 Dec 2026; I check again on the first code day)

| Tool | Version | Note |
| --- | --- | --- |
| JDK for the backend | 25 (Eclipse Temurin) | The newest LTS. Spring Boot 4.2 works with Java 17 to 27 |
| Spring Boot | 4.2.0 (19 Nov 2026) | Free fixes until about December 2027. Its BOM picks Spring Framework 7.1, Tomcat 11, Jackson 3.1, Flyway 12.11, Testcontainers 2.0.5, JUnit 6.1.3 and the PostgreSQL driver 42.7.14. If 4.2.1 is out by the code day, we take it |
| Gradle (backend) | 9.9.4 | The backend's own wrapper. The Android build moves from 9.9.3 at its next upgrade |
| PostgreSQL | 18 (`postgres:18`, 18.7 today) | 19.0 came out on 19 Nov 2026 |
| springdoc-openapi | 3.3.0 (12 Dec 2026) | Built against Spring Boot 4.2.0 |
| Spotless | 8.12.0 | The same as the Android build |
| google-java-format | The newest that Spotless supports | 2.0.0 came out on 30 Oct 2026; I check that Spotless handles it |
| Docker | Docker Desktop, the latest | Spring Boot needs Docker Compose 2.2 or newer |
| IntelliJ IDEA | 2026.3, free tier | Basic Spring support and database tools are free since the unified release |
| Kotlin (`:core:model`) | 2.4.21, as in Week 1 | 2.5.0 is out; we still wait for its first patch release |
| JUnit (`:core:model`) | 6.1.3 | The same as the backend |

**Spring Boot 4 changes we'll meet:** new starter names (`spring-boot-starter-webmvc`), Flyway's own starter, a test starter per feature (`spring-boot-starter-webmvc-test` and friends), and Jackson 3. The box at the end of Topic 1 lists them.

### B. Future features: kept out of Week 2, with seams left

A **seam** is a planned joint where a future change can plug in without tearing anything apart.

| Future item | In Week 2? | The seam that keeps it easy | When |
| --- | --- | --- | --- |
| Sign-in and security | No | `common` is ready for shared pieces, and `RequestIdFilter` runs before Spring Security's filters will, so sign-in errors get IDs too | Week 4 |
| JPA and the first table | No | The connection pool and Flyway work; `users` becomes `V2` | Week 4 |
| The API contract, its CI check, and where it lives now that there are two repos | No | springdoc already publishes the live description at `/v3/api-docs` | Week 3 |
| Request IDs from the phone | No | The backend accepts a safe `X-Request-Id`; the app's network layer sends one | Week 4 |
| The server checking splits | No | Two options, decided in the Week 6 doc: a small Java copy of the rules, with one shared table of test cases that both test suites read, or the backend reusing `:core:model` as a library (Kotlin runs on the JVM; value classes would need a little care from Java). With two repos, reusing it means publishing it as a package, for example to GitHub Packages | Week 6 |
| Redis and rate limits | No | One more service in `compose.yaml` and one starter; Redis or Valkey decided then | Week 14 |
| Tracing (OpenTelemetry) | No | A trace ID can sit next to the request ID in MDC | With monitoring, from Week 10 |
| A Docker image and the staging server | No | `bootJar` already makes one runnable file; the `staging` profile reads everything from the environment | Week 10 |
| The product name on the server | No | The backend never types it, and its own brand guard checks that. Web pages that need the name (Week 13) get one setting for it | Week 13 |
| A shared Kotlin module for other platforms | No | `:core:model` is pure Kotlin. Only the JVM's `Math.addExact` family would need swapping | Week 25 |

### C. Risks

| Risk | What we do |
| --- | --- |
| Spring Boot's auto-configuration hides what's happening | Every PR walkthrough names the auto-configuration at work, and `--debug` prints why each piece was set up |
| Docker is new on your laptop, and Windows needs WSL 2 | The setup in Part 5 comes first; Docker Compose and Testcontainers use the same Docker, so one working install covers both |
| The week has two tracks, and the new loop makes it longer | The minimum is defined (Part 2): rounds 3, 7 and 8 can move to Week 3. Decision 9 covers the calendar |
| The two repos drift apart | From Week 3 the API contract is the bridge, and each side's CI checks itself against it; each repo's README links to the other; the week docs cover both |
| A bug hunt takes far longer than planned | Three hints, from gentle to strong: after 30 minutes, open the next one; after an hour, ask me. Getting stuck is part of the practice |
| Waiting for you between rounds slows the week | That's the trade you chose: one PR at a time, so each one is understood. Rounds are small, so a round can fit into an evening |
| Spring Boot 4.2.0 is a `.0` release | We take the newest patch on the code day, and Testcontainers tests catch startup problems early |
| google-java-format 2.0 is very new | It only formats code; if Spotless doesn't support it yet, we use the newest 1.x |
| A pure Kotlin module next to AGP 9's built-in Kotlin | Declaring the Kotlin JVM plugin once at the top of the build keeps one Kotlin version, which Android's migration guide describes. CI proves it on the first PR |
| Two JUnit versions in the Android build (4 for UI tests, 6 for `:core:model`) | Each module chooses its own; the convention plugin keeps that in one place |
| Old tutorials mislead you | The "Reading old tutorials safely" box in Topic 1 |

---

## Glossary

| Word | Meaning |
| --- | --- |
| **Actuator** | Spring Boot's add-on for endpoints that help run the app, such as health and info |
| **Allocate** | Split an amount into parts that add up exactly, giving the leftover paise to the first people |
| **Application context** | Spring's container: the store of the objects (beans) it builds and hands out. Like Hilt's component |
| **AssertJ** | A Java library for readable test checks, such as `assertThat(x).isEqualTo(y)` |
| **Assignment** (in this plan) | A small piece of real code that you write yourself, with tests, in a PR of your own |
| **Auto-configuration** | Spring Boot creating beans for you when it sees a library and the settings it needs |
| **Backend** | The program on an always-on computer that phones talk to and that keeps the shared data. Also called the server |
| **Basis point** | One hundredth of a percent. 100% is 10,000 basis points, and 33.33% is 3333 |
| **Bean** | An object that Spring builds and manages |
| **BOM** (bill of materials) | A list of library versions that work together, such as Spring Boot's or Compose's |
| **Boxing** | Wrapping a simple value, such as a `Long`, in a small object. A value class is boxed when it's put in a list |
| **Breakpoint** | A line where the debugger pauses the running code, so you can look at every value |
| **Bug hunt** (in this plan) | A practice PR that hides one real bug, for you to find and fix |
| **Checked exception** | In Java, an exception that the compiler forces you to catch or declare. Kotlin has none |
| **Checksum** | A short fingerprint of a file's content. Flyway keeps one per migration to spot edits |
| **Code-first** | Writing the code first and generating the API description from it |
| **Component scan** | Spring searching our code for classes marked `@Component` (or `@Service`, `@RestController`, …), to build them as beans |
| **Composition** (in LLD) | A "made of" link where the part can't live without the whole |
| **Connection pool** | A set of open database connections that requests borrow and give back, because opening a new one each time is slow. Ours is HikariCP |
| **Constructor injection** | A class receives what it needs through its constructor. The recommended kind of dependency injection |
| **Container** (Docker) | A running copy of an image, sealed off from the rest of the computer. Not the same as Spring's container |
| **Contract-first** | Writing the API description (the OpenAPI file) before the code. Our way, from Week 3 |
| **Controller** | The class that receives one feature's HTTP requests and returns its responses |
| **DispatcherServlet** | Spring's front desk for web requests: it sends each request to the method that handles it |
| **Docker** | A tool that runs programs in containers, the same way on every computer |
| **Docker Compose** | A tool that starts several containers from one file, `compose.yaml` |
| **Docker Hub** | The public store of Docker images |
| **Domain model** | The classes that hold the business rules, such as `Money` and the splits |
| **Draft PR** | A PR marked "not ready yet". It can't be merged until someone marks it ready |
| **DTO** (data transfer object) | A class shaped like the JSON that the API sends or receives |
| **ECS** (Elastic Common Schema) | A common shape for JSON log lines. Spring Boot can write it with no extra library |
| **Endpoint** | One address of the API, such as `GET /actuator/health` |
| **Entity** | An object whose identity stays the same when its data changes, such as expense #123. Also, a class shaped like a database row |
| **Environment variable** | A named setting that the operating system hands a program when it starts. Where server secrets live |
| **Exact arithmetic** | Maths that stops with an error instead of silently wrapping round when a number gets too big, such as `Math.addExact` |
| **Experiment** (in this plan) | A 10 to 20 minute try-it-yourself task, with no PR |
| **Fat jar** | One file with our code, every library and Tomcat, started with `java -jar` |
| **Filter** | Code that sees every request before (and after) Spring's front desk does |
| **Five whys** | Asking "why?" again and again, to get from what you see (the symptom) to the root cause |
| **Flyway** | The tool that runs our database migrations in order and records them |
| **Functional requirement** (FR) | Something the system must do, written so that you can check it, such as "₹100 ÷ 3 = 3334 + 3333 + 3333 paise" |
| **git bisect** | A git command that finds the commit that broke something, by halving the history again and again |
| **H2** | A small in-memory Java database, often used in tests. It behaves differently from PostgreSQL, so we avoid it |
| **Health check** | An address that says whether the app is OK |
| **HikariCP** | The connection pool that Spring Boot uses by default |
| **HTTP** | The way phones and servers talk on the web: a request goes out, a response comes back |
| **Image** (Docker) | A packed program with everything it needs, such as `postgres:18`. Like an APK |
| **Immutable** | Can't be changed after it's made. Changing it means making a new one |
| **Integration test** | A test of several parts working together. Here, the whole backend with a real database |
| **Issue** (GitHub) | A ticket in a repo: a bug report, a task or an idea |
| **Jackson** | The library that turns Java objects into JSON and back |
| **JDBC** | Java's basic way of talking to a database |
| **JPA** | A Java standard (used through Hibernate) for mapping classes to tables. It arrives in Week 4 |
| **JSON** | The text format that phones and servers exchange, such as `{"status":"UP"}` |
| **JSpecify** | A set of annotations, such as `@NullMarked` and `@Nullable`, that bring Kotlin-like null rules to Java |
| **Liveness** | The question "is the process alive and not stuck?". If not, restart it |
| **Log injection** | Tricking a server into writing fake log lines, for example with a line break hidden in a request ID |
| **LTS** (long-term support) | A version that gets fixes for many years. Java 21 and Java 25 are LTS versions |
| **MDC** (Mapped Diagnostic Context) | The logging library's notebook for the current request. Values in it appear on every log line |
| **Migration** | A numbered SQL file that makes one change to the database's shape |
| **MockMvc** | A Spring test tool that sends fake requests to the web layer without starting a real server |
| **Monorepo** | One repo that holds several projects. Week 1 planned one; from Week 2 we use two repos |
| **Non-functional requirement** (NFR) | How well the system must work: exact, safe, tested, quick to check |
| **Open/closed principle** | Code should be open to new kinds (a new split) without changes to the old ones |
| **OpenAPI** | A standard file format that describes an API: its addresses, inputs, outputs and errors |
| **Overflow** | A number getting too big for its type and wrapping round to a wrong value |
| **Package by feature** | One folder per feature (group, expense), each holding its own controller, service and repository |
| **Package-private** | Java's default visibility: visible only inside the same package |
| **Parameterized test** | One test that runs over many rows of inputs and expected answers |
| **Polyrepo** | Separate repos, one per project, such as `hisab` and `hisab-backend` |
| **PostgreSQL** (Postgres) | The database we use |
| **Postmortem** | A short, blameless write-up after a serious bug: what happened, and what let it through |
| **Practice PR** | A PR labelled `practice` that's never merged. Bug hunts use them |
| **Problem Details** | The standard JSON shape for API errors, from RFC 9457 |
| **Profile** | A named set of settings (`local`, `staging`, `prod`) chosen when the backend starts |
| **Property test** | A test that checks a rule ("shares always add up") over thousands of random inputs |
| **Readiness** | The question "can the app serve requests right now?". If not, send traffic elsewhere for a while |
| **Record** | Java's version of a Kotlin `data class` |
| **Regression test** | A test that stops a fixed bug from coming back |
| **Repository** | The class that reads and writes one kind of data in the database |
| **Reproduce** | Make a bug happen on purpose, every time |
| **Request ID** | A random label for one request, printed on every log line about it and sent back to the caller |
| **Response** | What the backend sends back: a status code, headers and usually a JSON body |
| **Result type** | A return value that says "it worked, here's the answer" or "it didn't, here's why", instead of throwing |
| **RFC** | A numbered internet standard, written by the IETF |
| **Root cause** | The real reason for a bug, found by asking "why?" until the answers stop |
| **Round** (in this plan) | One PR from me, then your turn |
| **Schema** | The shape of the database: its tables, columns and rules |
| **Sealed interface** | An interface whose kinds are all known to the compiler, so a `when` must handle every kind |
| **Service** | The class that runs one feature's steps, with transactions and permission checks |
| **Service connection** | Spring Boot wiring a container's address and password (from Docker Compose or Testcontainers) into the app automatically |
| **Slice test** | A test that starts only one layer of Spring, such as the web layer |
| **Spring Boot** | The framework that sets Spring up with sensible defaults |
| **Spring Framework** | The big Java toolbox underneath Spring Boot |
| **Spring MVC** | Spring's web part, which gives each request its own thread |
| **springdoc** | The library that produces the OpenAPI description and Swagger UI from our Spring code |
| **Stack trace** | The list of calls that led to an error, printed with it. Read it from the first line that's in our code |
| **Starter** | One dependency that brings a matching set of libraries for one job |
| **Status code** | The number in a response that says how it went: 200 OK, 404 not found, 409 conflict, 500 a bug on the server, 503 not available |
| **Strategy pattern** | Several interchangeable ways of doing a job, behind one interface; the caller picks one |
| **Structured logs** | Log lines written as JSON with named fields, instead of free text |
| **Swagger UI** | A web page that shows an OpenAPI description and lets you try each call |
| **Test pyramid** | Many small tests, fewer middle-sized ones, a few big ones |
| **Testcontainers** | A library that starts real services, such as PostgreSQL, in Docker for tests |
| **Tomcat** | The web server inside our backend |
| **Transactional DDL** | PostgreSQL can undo a half-done schema change, so a failed migration leaves nothing behind |
| **Twelve-factor app** | A well-known list of rules for cloud apps, such as "settings that change between places come from the environment" |
| **UUID** | A random 128-bit ID, written like `9d3f2c1e-5b7a-4c1e-9a0f-2f6e8d1b4c3a`. Two are practically never the same |
| **Value class** | A Kotlin wrapper that the compiler treats as its own type, but that is usually just the wrapped value at run time |
| **Value object** | An object defined only by its value, which never changes, such as ₹400 |
| **Volume** (Docker) | Storage that keeps a container's data when the container is removed |
| **WebFlux** | Spring's other web part, where a few threads juggle many requests. Harder to learn; we don't use it |
| **YAML** | The settings format of `application.yml` and `compose.yaml`, where indentation shows structure |

## Sources

- [Spring Boot 4.2 system requirements (Java 17 to 27, Gradle 8.14+ and 9.x)](https://docs.spring.io/spring-boot/4.2-SNAPSHOT/system-requirements.html)
- [Spring Boot 4.2 release date and support dates](https://endoflife.ai/spring-boot/4.2)
- [Modularizing Spring Boot (the Spring Boot 4 starters, Flyway's starter, test starters)](https://spring.io/blog/2025/10/28/modularizing-spring-boot)
- [Spring AI 2.1.0-RC1, built on Spring Boot 4.2](https://spring.io/blog/2026/10/23/spring-ai-2-1-0-RC1-available-now/)
- [Spring Boot's Docker Compose support and Testcontainers at development time](https://docs.spring.io/spring-boot/4.1.2/reference/features/dev-services.html)
- [PostgreSQL 19 released, 19 Nov 2026](https://postgresql.org/about/news/postgresql-19-released-3449)
- [PostgreSQL 18+ Docker images keep data in a new folder (docker-library/postgres PR 1259)](https://github.com/docker-library/postgres/pull/1259)
- [RFC 9457: Problem Details for HTTP APIs](https://www.rfc-editor.org/rfc/rfc9457.html)
- [Razorpay Orders API: amounts in the smallest currency sub-unit](https://razorpay.com/docs/api/orders/create)
- [IntelliJ IDEA's unified release: what's free](https://blog.jetbrains.com/idea/2025/12/intellij-idea-unified-release/)
- [Migrate to built-in Kotlin (AGP 9), on aligning the Kotlin version across modules](https://developer.android.com/build/migrate-to-built-in-kotlin)
- [springdoc-openapi](https://github.com/springdoc/springdoc-openapi)
- Martin Fowler, *Patterns of Enterprise Application Architecture* (2002): the Money pattern and its `allocate`.
- Versions read from Maven Central, plugins.gradle.org and services.gradle.org on 16 Dec 2026, and a PostgreSQL 18 image (the Alpine variant) pulled and started on 16 Dec 2026: version 18.7.
