# Hisaab — UI designs

Key screens and the design system, exported from the Claude Design canvas on 4 Dec 2026. The live canvas (clickable prototype and comments): https://claude.ai/artifact/Fso2x14NbXwSsAJt9k4SW9

## Files

| File | Screen | Spec screen # | Notes |
| --- | --- | --- | --- |
| `screens/01-welcome.png` | Welcome + sign in | 1 | |
| `screens/02-groups.png` | Groups (home) | 2 | Overall card: owed ₹1,450. The Ask tab arrives in v1.2 |
| `screens/03-group-detail.png` | Group detail · Goa Trip | 5 | "Waiting to sync" chip on an offline expense |
| `screens/04-add-expense.png` | Add expense | 6 | Split picker: Equal 600 × 4 · Exact 900/500/500/500 · Percent 40/20/20/20 = 960/480/480/480 |
| `screens/05-balances.png` | Balances | 8 | Rahul +4,700 · You −900 · Aman −1,700 · Priya −2,100 (sums to 0) |
| `screens/06-settle-up.png` | Settle up | 9 | 3 payments instead of 6 debts |
| `screens/07-groups-dark.png` | Groups, dark | 2 | |
| `screens/08-group-detail-dark.png` | Group detail, dark | 5 | |
| `screens/09-design-system.png` | Design system v0.1 | — | Colours, type, components, motion |
| `screens/00-canvas-overview.png` | The whole canvas | — | |
| `tokens.md` | Design tokens for the Compose theme | — | |
| `canvas-source/` | Canvas source (`canvas.json`, `*.dc.html`) | — | Exact colours, sizes and text. Renders only inside the Claude Design viewer |

Phone screens are 390 × 844 at 1x. The sample data tells one story (the Goa Trip) on every screen, so the numbers agree across screens. The images were exported in a headless browser where the Inter web font may not have loaded, so letter shapes can differ slightly from the canvas; sizes and colours are the same.

## How to use them when building

- Match the layout, hierarchy and colour roles. Build with Material 3 components and the tokens, not a pixel copy of the HTML.
- Every money value shows a word and a sign, not colour alone.
- Screens not drawn here are designed in the stage that builds them (see the Screens table in the spec).
- If a screen and the spec disagree, ask Jeevan, then fix the losing one in the same PR.
