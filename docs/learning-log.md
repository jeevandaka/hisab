# Learning log

Jeevan's own answers to each week's five explain-back questions (gate 3) and, from Week 2, a line for each of his turns (gate 2). Answer in your own words, without the week doc open. A shaky answer means we go over that part again before the next round.

## Week 1: Setting up the project

**Gate 2, the change I made myself:** _which option, and a link to the PR_

### 1. Variants

In your own words, what is a build type, what is a flavor and what is a variant? Which variants does our app have, why is `prodDebug` switched off, and what lets three versions sit side by side on one phone?

> _Your answer_

### 2. Names

Why do the application ID and packages say `hisab`, while users see a name that comes from one line in `gradle.properties`? If we rename to "Toli" next month, what exactly changes? What can never change after the first Play upload?

> _Your answer_

### 3. Design system

What are the three colour layers (palette, roles, Material mapping), and why have three? Why do money colours live outside Material, and why is dynamic colour off? How does a composable deep inside a screen get `AppTheme.money.owe` without it being passed down?

> _Your answer_

### 4. Gradle

What does a convention plugin give us that copy-pasting `android {}` blocks doesn't? What goes in the version catalog? Why is `build-logic` an included build and not `buildSrc`?

> _Your answer_

### 5. Accessibility

Name three accessibility rules our design system enforces on every screen. Explain how one of them works in code, for example a chip that looks 36 dp tall but has a 48 dp touch area.

> _Your answer_

## Week 2: The backend skeleton and the money rules

### Your turn, round by round

| Round | Your turn | Your PR, or what you saw (two lines) |
| --- | --- | --- |
| 1 | Experiment: break the wall | _what failed, and why we want it to_ |
| 2 | Assignment: `Money.allocate(ratios)` | _a link to your PR_ |
| 3 | Bug hunt 1: the lost paisa | _the root cause, and your fix_ |
| 4 | Experiment: which setting wins? | _which one won, and why_ |
| 5 | Experiment: your first red check | _what failed, and how you fixed it_ |
| 6 | Bug hunt 2: green check, broken laptop | _the root cause, and your fix_ |
| 7 | Assignment: the schema version in `/actuator/info` | _a link to your PR, and which way you picked_ |
| 8 | Bug hunt 3: errors lost their shape | _the root cause, and your fix_ |

### 1. Money (after round 2)

Why is money a `Long` of paise, and not a `Double` or a `BigDecimal`? What does `Money.allocate` do with ₹100 ÷ 3, why does the extra paisa go to the first person, and what would go wrong with plain rounding? Why can a `Money` be negative?

> _Your answer_

### 2. Splits (after round 3)

How does the Strategy pattern show up in our split code? Why is `SplitStrategy` a *sealed* interface, and why does `split` return a `SplitResult` instead of throwing an exception when the amounts don't add up?

> _Your answer_

### 3. Spring Boot (after round 4)

What happens between typing `./gradlew bootRun` and seeing "Started BackendApplication"? Explain starters, auto-configuration and the container in your own words, and compare the container with Hilt.

> _Your answer_

### 4. Database (after round 6)

Why do we change the database only through Flyway migrations? What happens if you edit `V1` after it has run, and why is that good? Why do our tests use Testcontainers with a real PostgreSQL instead of H2?

> _Your answer_

### 5. Production habits (after round 8)

What does each profile change, and where do the staging and production passwords come from? Follow one failed request: where does its request ID come from, where does it appear, and what does the phone receive? Why doesn't the liveness check include the database?

> _Your answer_
