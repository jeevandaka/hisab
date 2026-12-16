# Brand: where the product name lives, and what a rename touches

"Hisaab" is a working name. The code uses a permanent codename, `hisab`, and types the product name in exactly one place. [ADR 0001](adr/0001-codename-and-brand.md) explains why.

## Where the brand lives

| What | Where | How to change it |
| --- | --- | --- |
| The name | `android/gradle.properties`, the `brand.name` line | Edit one line |
| The logo | The launcher icon (`android/app/src/main/res`, one background colour per flavor) and `BrandMark` in `:core:designsystem` | Replace the files |
| The accent colour | `BrandPalette` in `:core:designsystem` | Edit one file, then run `ContrastTest` |
| Docs | `docs/` and `README.md` | Find and replace |

The brand guard in CI fails a pull request that types the product name anywhere else under `android/`.

The backend, in its own repo `hisab-backend` from Week 2, never types the product name at all. Its own brand guard fails a pull request that does. When web pages need the name (Week 13), they get one setting for it, and this table gets a row.

## The rename drill

Run this once in Week 1, and again before any real rename:

1. Set `brand.name=Toli` in `android/gradle.properties`.
2. Build and install. The three app names (Toli Dev, Toli Staging, Toli) and the `BrandMark` change.
3. Change it back.

## What carries the name in later weeks

Each week that adds one of these updates this table.

| Week | What carries the name |
| --- | --- |
| 4 | The Google sign-in consent screen: the app name and logo users see when they sign in |
| 5 | Invite links: the web page, its domain and Android App Links |
| 10 | The server's domain (one `BASE_URL` line per flavor); Firebase display names (the IDs stay `hisab-*`); notification text |
| 13 | The Play listing (title, descriptions, screenshots, feature graphic), the privacy policy, the account deletion page and the developer name |
| Before launch | A trademark search |

## What never changes

The application ID after the first Play upload, the Kotlin packages and the class names. The repo name can change at any time, because GitHub redirects old links.
