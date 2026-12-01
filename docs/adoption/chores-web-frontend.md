# chores-web-frontend

**Brand:** `chores`

The chores web client (React, Vite, MUI) takes its CSS custom properties, its token module and its
six palettes from the design-tokens package, `@derekwinters/design-tokens` 0.4.0, installed from a
GitHub Release tarball of `chores-web-design-tokens`. coldfront-ui supersedes that package and
ships the same files under its `chores` subpath, the same apart from the generated-file banner
and the divergences TOK-066 lists (decision 23 in #1,
[Tokens §5](../spec/tokens.md#5-the-chores-brand)), so switching is a change of package and of
import paths. One thing renders differently, the light red (below); everything else is the same,
and the app's visual baselines are the check.

## What visibly changes

The light red is darker: `error` `#d32f2f` → `#cd2b2b`, in the `paper` palette of `themes.json`
(the app's default, `DEFAULT_THEME_COLORS`) and in `color.light` of the token module. design-tokens'
red reached 4.26:1 on `paper`'s background, short of the 4.5:1 text needs; `#cd2b2b` reaches 4.52:1
(4.98:1 on `surface`), with the same hue (COLOR-014). In the `paper` theme that is everything drawn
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

## Optional: the role variables

coldfront-ui also ships chores as the shared colour roles, `@derekwinters/coldfront-ui/chores/colors.css`
(`--color-bg`, `--color-accent`, …), the vocabulary every other app uses
([Theming](../theming.md#on-the-web)). The app does not need them: its runtime theme writes the
slot variables (`--bg`, `--surface`, `--primary`, …) that `chores/tokens.css` declares, and those
are what its CSS reads. Moving to the roles would also mean `applyTheme` writing the role variables
from a palette, which is a change of its own and not part of switching packages.

## Gaps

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
