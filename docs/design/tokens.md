# Hisaab design tokens (v0.1)

Taken from the design system board (`screens/09-design-system.png`). Week 1 turns these into the Compose theme.

## Colour · light

| Role | Hex | Used for |
| --- | --- | --- |
| Primary | `#4F46E5` | Buttons, links, selection |
| Primary deep | `#312E81` | Overall balance card |
| Primary tint | `#E0E7FF` | Selected states, icon tiles |
| Ink | `#111827` | Main text |
| Muted | `#4B5563` | Secondary text (7.6:1 contrast) |
| Ground | `#F5F6FA` | App background |
| Surface | `#FFFFFF` | Cards, sheets, navigation |
| Owed (text · fill) | `#166534` · `#DCFCE7` | "you're owed", "gets back" |
| Owe, coral (text · fill) | `#C2410C` · `#FFEDD5` | "you owe", "owes" |
| Pending (text · fill) | `#92400E` · `#FEF3C7` | "Waiting to sync" |

## Colour · dark

| Role | Hex |
| --- | --- |
| Ground | `#0D0F1A` |
| Surface | `#171A2B` |
| Ink | `#F3F4F6` |
| Muted | `#A1A7B8` |
| Accent text | `#A5B4FC` |
| Owed | `#4ADE80` |
| Owe | `#FB923C` |
| Primary | `#4F46E5` |

Dark mode keeps the same roles and never inverts meaning. Pending in dark isn't defined yet: pick it in Week 1 and add it here.

## Type · Inter

| Style | Size / line height (sp) | Weight | Example |
| --- | --- | --- | --- |
| Display | 40 / 48 | Bold, tabular figures | ₹13,200 |
| Title | 24 / 30 | Bold | Goa Trip |
| Heading | 17 / 24 | Semibold | Who owes whom |
| Body | 15 / 22 | Regular | Dinner at the shack |
| Label | 13 / 18 | Medium | Paid by you |
| Caption | 12 / 16 | Medium | you owe |

Every amount uses tabular figures (in Compose: `fontFeatureSettings = "tnum"`), so columns of rupees line up.

## Shape, spacing and touch

- Spacing scale (dp): 4 · 8 · 12 · 16 · 20 · 24 · 32
- Corners: 12 dp for inputs and tiles · 18–20 dp for cards · fully round for buttons, chips and tabs
- Touch targets: **48 dp minimum.** The board says 44; the spec and Material say 48, so use 48.
- Icons: the canvas uses 2 px rounded strokes as stand-ins; the spec says Material Symbols Rounded. Decide in Week 1.

## Motion

| Where | What moves | Timing |
| --- | --- | --- |
| Open a group | The card expands into the group header (shared element) | 300 ms |
| Add an expense | The new row slides in; the balance counts to its new value | 250 ms + 400 ms |
| Change split type | Shares re-flow with a soft spring | spring |
| Everyone settled | A check-mark celebration, once | 600 ms |
| Synced | The "Waiting to sync" badge fades out | 150 ms |
| Tap a button | Presses to 98% scale; light haptic on save | 100 ms |
| AI answer | Text streams in; result cards fade up | 200 ms each |

Rules: motion explains a change and never decorates; nothing blocks input; the system "Remove animations" setting turns it all off.

## Notes for the Compose theme

- Money colours are fixed and live outside Material's colour scheme. Dynamic colour stays off for them, so owe and owed look the same on every phone.
- Material 3 is the base; the theme replaces its default colours, type and shapes with these.
