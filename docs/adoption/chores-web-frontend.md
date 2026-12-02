# chores-web-frontend

**Accent:** `blue`

The chores web client (React, Vite, MUI) takes its CSS custom properties, its token module and its
six palettes from the design-tokens package, `@derekwinters/design-tokens` 0.4.0, installed from a
GitHub Release tarball of `chores-web-design-tokens`. coldfront-ui supersedes that package and
ships the same files under its `chores` subpath, the same apart from the generated-file banner
and the divergences TOK-066 lists (decision 23 in #1,
[Tokens §5](../spec/tokens.md#5-chores-design-tokens-040-layer)), so switching is a change of package and of
import paths. One thing renders differently, the light red (below); everything else is the same,
and the app's visual baselines are the check.

That switch is the first of two steps. Since #72 every app draws the same theme, chores included,
and the colours under the `chores` subpath are deprecated: they are design-tokens 0.4.0's palettes,
kept only so the package switch changes nothing, and a later release removes them
([Tokens §5](../spec/tokens.md#5-chores-design-tokens-040-layer)). The second step moves the app's
colour onto the shared theme ([below](#the-shared-theme)).

## What visibly changes in the package switch

The light red is darker: `error` `#d32f2f` → `#cd2b2b`, in the `paper` palette of `themes.json`
(the app's default, `DEFAULT_THEME_COLORS`) and in `color.light` of the token module. design-tokens'
red reached 4.26:1 on `paper`'s background, short of the 4.5:1 text needs; `#cd2b2b` reaches 4.52:1
(4.98:1 on `surface`), with the same hue (decision 76 in #1). In the `paper` theme that is everything drawn
in `var(--error)` or `rgba(var(--error-rgb), …)`: the chore list's "due" badge and delete links,
form and action-panel error messages and their borders, error toasts, and the delete actions in
user management and theme settings, and export/import's error notices. The dark theme, `tokens.css` (the dark set) and the other five
palettes do not change.

The backend's own copy of the palettes (`app/data/themes.json`) is what `/theme` serves a household,
so a household on `paper` sees the new red only once that copy is updated to coldfront-ui's
`themes.json` too.

The web package carries tokens only, no components (decision 3 in #1): the app keeps its own React
components and MUI.

## Change the dependency

Replace the design-tokens entry in `package.json` with the coldfront-ui tarball URL that
[Getting started](../getting-started.md#web-npm) shows. The package name changes too, from
`@derekwinters/design-tokens` to `@derekwinters/coldfront-ui`, so remove the old entry rather than
editing its URL, and let `npm install` rewrite `package-lock.json`. The tarball installs with no
credentials, in the `Dockerfile`'s `npm install` as in CI's `npm ci`.

## Change the imports

Every import of the old package becomes the same file under `@derekwinters/coldfront-ui/chores`:

| design-tokens 0.4.0 | coldfront-ui |
| --- | --- |
| `@derekwinters/design-tokens` (`{ color }`) | `@derekwinters/coldfront-ui/chores` |
| `@derekwinters/design-tokens/tokens.css` | `@derekwinters/coldfront-ui/chores/tokens.css` |
| `@derekwinters/design-tokens/themes.json` | `@derekwinters/coldfront-ui/chores/themes.json` |

The package root, `@derekwinters/coldfront-ui`, is the shared tokens every app uses, not chores';
the `/chores` is needed on every import.

The files that import it:

- `src/index.css` — `@import "@derekwinters/design-tokens/tokens.css"`.
- `src/utils/theme.js` — `color` and `themes` (the `paper` default, and the light or dark text set
  `applyTheme` picks by the background's brightness).
- `src/components/MUIDatePicker.jsx` — `color` as `tokenColor`, the date picker's fallbacks.
- `.storybook/preview.js` — `themes`, for the stories' theme switcher.
- `src/__tests__/designTokens.test.js` — imports `themes` and `color`, and asserts the package name
  in two places: that `index.css` imports `@derekwinters/design-tokens/tokens.css`, and that
  `MUIDatePicker.jsx` mentions `@derekwinters/design-tokens`. Change those expectations to the new
  paths in the same change: the test still guards that the token layer comes from the package.

Comments name the old package too (`stylelint.config.mjs`, `NotificationBell.css` and `.jsx`,
`pages/Notifications.css`, the stories, `docs/visual-regression.md`); they are worth updating so
the next reader finds the right repository.

## The shared theme

The app's colours become the library's palettes, `@derekwinters/coldfront-ui/colors.css`
(`--color-bg`, `--color-fg`, `--color-accent`, …), with `data-theme` choosing the palette and
`data-accent` the accent on `<html>` ([Theming](../theming.md#on-the-web)). chores' own accent is
`blue`, the default (the launcher icon's blue, close to chores' dark primary `#3574B3`), so the app
sets no `data-accent` unless a household chooses another.

Today `applyTheme` (`src/utils/theme.js`) writes nine slot variables (`--bg`, `--surface`,
`--primary`, …) from the household's palette and picks the text set by the background's
brightness. With the library each of chores' six themes is a library palette and an accent
([Colour §8](../spec/color.md#8-chores-palettes)):

| chores theme | `data-theme` | `data-accent` |
| --- | --- | --- |
| `dark` | `navy` | none (`blue`, the default) |
| `light` | `light` | none |
| `paper` (the default, `DEFAULT_THEME_COLORS`) | `paper` | `gold` |
| `pink` | `pink` | `pink` |
| `frog` | `frog` | `green` |
| `charcoal` | `dark` (or none) | none |

`applyTheme(colors)` becomes setting those two attributes from the theme's `id`, and the text set
by brightness goes: each palette carries its own `fg` and `dim`. What visibly changes: the four
palettes keep their character in their surfaces but move as far as the contrast rules need
([Colour §7](../spec/color.md#7-values)): `frog`'s page goes from `#1B4D2E` to a near-black green
`#07140C` with `#183A22` cards; `paper`'s page is its white `#FBF9F5` with `#F5F0E9` cards (its
cream `#F0EDE6` becomes the line colour); `dark` keeps its navy as it is, and `pink` its white and
pinks. `light` and `charcoal` become the library's Light (`#FAFAFA`, `#ECECEC`) and Dark
(`#121212`, `#262626`). In every palette the text and status colours are the library's for its
mode (`charcoal`'s grey success, warning and error, and `pink`'s and `frog`'s light reds, go), and
the dark blue is `#5B9FE0` rather than `#3574B3`, with dark text on it. The app's CSS reads the
slot names, so this step maps them onto the roles — `--bg` → `--color-bg`, `--surface` →
`--color-chip`, `--surface2` → `--color-line`, `--primary` → `--color-accent`, `--secondary` →
`--color-neutral`, `--accent` → `--color-recovery`, `--error` → `--color-destructive`, `--text` →
`--color-fg`, `--text-muted` → `--color-dim` (decision 28's mapping) — either by renaming them in
the stylesheets or by aliasing each slot to its role on `:root`.

## Gaps

- **Households' own themes.** The theme editor (`ThemeSettings.jsx`) saves palettes of any nine
  colours, which the curated palettes have no place for. Which palette and accent a saved custom
  theme maps to (the nearest by its background and primary is one answer), or whether the editor
  becomes a palette and accent picker, is a decision for chores' owner, with the backend's `/theme`
  API that stores them.
- **The `-rgb` triplets.** `applyTheme` keeps `--error-rgb`, `--success-rgb`, `--accent-rgb` and
  `--warning-rgb` for `rgba(var(--*-rgb), alpha)`; `colors.css` declares hex values only, so the
  app keeps computing those triplets from the role values.

- **Node 20, on 0.1.0 only.** The app builds on Node 20 (`engines`, the `Dockerfile`'s
  `node:20-alpine`, CI's `20.x`). coldfront-ui 0.1.0's `package.json` declares
  `"engines": { "node": ">=22" }`, the token build's requirement, and npm prints an `EBADENGINE`
  warning for it on Node 20 (it fails only with `engine-strict`, which the app does not set). Later
  releases declare no `engines` (PUB-013): the package is plain ES modules, CSS and JSON, and the
  build's Node floor is `devEngines`, which npm never checks in an app that installs the package.
  Install a release after 0.1.0 and the warning is gone.

## Migration order

1. In one pull request: change the dependency, the five files' imports and the test's
   expectations, and run the unit tests, `npm run lint:css` and `npm run build`.
2. Run the visual regression (`npm run visual`). Only baselines that draw the `paper` palette's
   red should differ, by the darker red above; re-record those. Any other difference is a parity
   bug to report against coldfront-ui, not a baseline to re-record.
3. Update the comments and `docs/visual-regression.md`.
4. Point the composite gallery job at coldfront-ui (below).
5. **The shared theme** ([above](#the-shared-theme)): import `colors.css`, map the slot variables
   onto the roles, and make `applyTheme` set `data-theme` and `data-accent` from the theme's `id` by
   the table above. Re-record the visual baselines and look at every change: this is the step where the
   app's look changes.

## The composite gallery job

`test.yml`'s `composite-gallery` job downloads `scripts/composite-gallery.mjs` from
`chores-web-design-tokens`' `main` branch. coldfront-ui now holds that script, at the same path and
with the same behaviour ([Repository §3](../spec/repository.md#3-the-composite-gallery-script)):
the same arguments, the same page and the same output line. It is one file that needs only Node, so
the job keeps downloading it with `curl`; only the URL changes, from a branch to a release tag:

```sh
curl -fsSL -o /tmp/composite-gallery.mjs \
  https://raw.githubusercontent.com/derekwinters/coldfront-ui/vX.Y.Z/scripts/composite-gallery.mjs
```

Use the tag of the coldfront-ui release that `package.json` installs, so the gallery script and the
tokens move together, and a change to the script reaches the app only when it moves that pin. The
tag needs a release that contains the script: the first release made after it landed, not `v0.1.0`.
The `node … --web .visual-baselines --android … --out gallery/index.html` step and the artifact
upload stay as they are. The script is not in the npm tarball, which carries tokens only.

This step does not depend on the others: the job can switch before or after the package does.
