# Learning log

Jeevan's own answers to each week's five explain-back questions (gate 3). Answer in your own words, without the week doc open. A shaky answer means we go over that part again before the week's work merges.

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
