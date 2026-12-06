# Third-party files in the design system

Files we didn't make, where they came from, and their licences. Before the first store release (Week 13), the app also needs a screen that lists these licences.

| What | Where in this module | Version | Source | Licence |
| --- | --- | --- | --- | --- |
| Inter, the variable font (`wght` 100–900, `opsz` 14–32) | `src/main/res/font/inter_variable.ttf` | 4.001 (Inter v4.1), SHA-256 `4989b125…d0ccaf` | `docs/font-files/InterVariable.ttf` at tag `v4.1` of [rsms/inter](https://github.com/rsms/inter) | SIL Open Font License 1.1: [`inter/OFL.txt`](inter/OFL.txt) |
| Material Symbols Rounded icons (weight 400, grade 0, unfilled, 24 dp) | `src/main/res/drawable/ic_*.xml` | Downloaded 6 Dec 2026 | `symbols/android/<name>/materialsymbolsrounded/<name>_24px.xml` in [google/material-design-icons](https://github.com/google/material-design-icons) | Apache License 2.0: [`material-symbols/LICENSE.txt`](material-symbols/LICENSE.txt) |

**Changes we made to the icon files:** removed `android:tint` (Compose's `Icon` tints them instead), set the fill to black, and added a one-line comment naming the icon.

**To add an icon:** download its `_24px.xml` from the Rounded folder, make the same three changes, save it as `ic_<name>.xml`, and add one line to `AppIcons`.
