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
| Neutral tint (fill · on it) | `#F3F4F6` · `#374151` | Neutral icon tiles and avatars; the track behind balance bars |
| Track · thumb | `#E8EAF2` · `#FFFFFF` | Segmented control: the track, and the selected part on it |
| Outline | `#E5E7EB` | Borders of inputs, chips and outlined buttons |
| Divider | `#EEF0F4` | Thin lines between rows |

## Colour · dark

| Role | Hex |
| --- | --- |
| Ground | `#0D0F1A` |
| Surface | `#171A2B` |
| Ink | `#F3F4F6` |
| Muted | `#A1A7B8` |
| Accent text | `#A5B4FC` |
| Owed (text · fill) | `#4ADE80` · `#15301F` |
| Owe (text · fill) | `#FB923C` · `#3A2414` |
| Pending (text · fill) | `#FCD34D` · `#3B2F14` |
| Primary | `#4F46E5` |
| Primary tint (fill · on it) | `#2A2D5C` · `#C7D2FE` |
| Primary deep | `#312E81` (same as light) |
| Neutral tint (fill · on it) | `#252A3D` · `#D1D5DB` |
| Track · thumb | `#1F2337` · `#2B3045` |
| Outline · divider | `#262B40` · `#262B40` |

Dark mode keeps the same roles and never inverts meaning. The dark pending colours come from the dark canvas; the owed and owe fills were added in Week 1, and every pair is checked by `ContrastTest`.

## Money bars (balance charts)

| Role | Light | Dark |
| --- | --- | --- |
| Owed bar | `#15803D` (the canvas had `#16A34A`) | `#22C55E` |
| Owe bar | `#EA580C` (from the Balances canvas) | `#F97316` |
| Track behind the bars | `#F3F4F6` (neutral tint) | `#252A3D` (neutral tint) |

Bars need 3:1 against their track, and `ContrastTest` checks them. The canvas's light owed bar, `#16A34A`, measured 2.99:1, just short, so it became `#15803D` (4.56:1). The other bars pass as drawn.

## Avatar colours

Each person's avatar colour is picked from this list by their ID, so it's the same on every screen and phone. Keep the order (entry 2 is pink in both modes), and settle the number of colours before launch: the pick is "ID hash mod list size", so adding a colour later changes most people's colour.

| # | Light (fill · initial) | Dark (fill · initial) |
| --- | --- | --- |
| 0 grey | `#E5E7EB` · `#374151` | `#2B3045` · `#E5E7EB` |
| 1 indigo | `#E0E7FF` · `#3730A3` | `#2A2D5C` · `#C7D2FE` |
| 2 pink | `#FCE7F3` · `#9D174D` | `#4A1D33` · `#F9A8D4` |
| 3 amber | `#FEF3C7` · `#92400E` | `#3B2F14` · `#FCD34D` |

The "+3" circle at the end of a stack uses the neutral tint. In a stack, each avatar has a 2 dp ring in the colour behind it (surface on a card, ground on the page). Every pair is checked by `ContrastTest`.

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
- Screen side margins: 20 dp (`lg`) on every app screen; the Welcome screen uses 24 dp (`xl`)
- Corners: 12 dp for inputs and tiles · 18–20 dp for cards · fully round for buttons, chips and tabs
- Touch targets: **48 dp minimum** (settled in Week 1). The board says 44; the spec and Material say 48. A component may look smaller, but its touch area is padded to 48 × 48 dp.
- Icons: **Material Symbols Rounded**, weight 400, 24 dp (settled in Week 1), downloaded as XML only for the icons we use and reached through one `AppIcons` object. The canvas's 2 px stroke icons were stand-ins.

## Components (Week 1)

Sizes come from the design board. Where the board and the tokens disagree by a pixel or two, the tokens win, so screens share one scale.

| Component | Size | Colours |
| --- | --- | --- |
| Primary button | 48 dp tall (52 dp large), 20 dp side padding, Body size in SemiBold | accent · onAccent |
| Secondary button | Same, with a 1 dp border | surface · ink, `outline` border (the board drew `#D1D5DB`) |
| Tertiary button | Text only, 8 dp side padding, 48 dp touch area | accentText |
| Choice chip | Draws 36 dp, takes 48 dp; 14 dp side padding; Label style, SemiBold when selected | selected: accentTint · onAccentTint, `accentText` border (the board drew the accent, which is only 2.05:1 on the dark tint); not selected: surface · ink, `outline` border |
| Segmented control | 4 dp track padding, 40 dp options, 48 dp in all; Body size (the board says 14 px) | track; selected: thumb · ink SemiBold; others: muted |
| Surface card | 20 dp corners, 16 dp padding, flat | surface |
| Avatar | 30 dp, initial at 40% of the circle; stacks overlap by 8 dp | the avatar colours above |
| Icon tile | 48 dp (40 dp in expense rows), 12 dp corners, icon at half size | accent: accentTint · onAccentTint; neutral: neutralTint · onNeutralTint. The amber tile on the Groups screen is a per-group colour, decided in Week 3 |
| Brand mark | 32 dp tile with 10 dp corners and the ₹ sign, then the name in Bold 20 sp (40 dp tile and 24 sp in the large size) | accent · onAccent, name in ink |

Buttons, chips and the segmented control grow taller with the phone's font size instead of cutting their text.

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

- Money colours are fixed and live outside Material's colour scheme. Dynamic colour is off for the whole app, so owe and owed look the same on every phone.
- Material's `primary` is used for coloured text (text buttons, links, the cursor), so it is `#4338CA` in light and `#A5B4FC` in dark, where `#4F46E5` would be too faint. Filled buttons use the accent `#4F46E5` in both modes.
- Material 3 is the base; the theme replaces its default colours, type and shapes with these.
- Material's `outline` slot (the border of Material's own text fields) uses the muted text colour, because `#E5E7EB` is too faint to show where an input is. Our own components use the outline token above.
- In code, these roles are `AppColors` (ground, surface, ink, muted, accent, onAccent, accentText, accentTint, onAccentTint, accentDeep, onAccentDeep, neutralTint, onNeutralTint, track, thumb, outline, divider, avatars) and `MoneyColors` (owed, owe, pending, each with text, fill and bar), read as `AppTheme.colors` and `AppTheme.money`.
