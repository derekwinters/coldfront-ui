# coldfront-ui

The shared UI design system for Derek's apps: one token source, two outputs.

- **An Android library** for Jetpack Compose — `com.derekwinters.coldfront:coldfront-ui`,
  Kotlin package `com.derekwinters.coldfront.ui`, entry point `ColdfrontTheme`. Every app gets the
  same palettes and components, identical in every app, and may choose (or let its user choose) a
  palette (following the system between dark and light by default, or frog, navy, paper, pink) and
  an accent (blue, the default, gold, green, pink, teal, violet) from curated, contrast-checked sets. Published to GitHub
  Packages.
- **A web token package** — `@derekwinters/coldfront-ui`: CSS custom properties and an ESM token
  module, attached to each GitHub Release as a tarball.

Both outputs share one version, cut by release-please from Conventional Commits, and each release
publishes both ([Publishing](spec/publishing.md)).

## Where to start

- **[Getting started](getting-started.md)** — add the library to a Gradle build, or the token
  package to a web project.
- **[Theming](theming.md)** — `ColdfrontTheme`, dark and light, choosing a palette and an accent, and reading
  the colours, type and spacing.
- **[Components](components.md)** — every component, what it is for, and how it looks, dark and
  light.
- **[Adoption guides](adoption/index.md)** — one per app: its accent, what visibly changes, which of its own files each
  part of the library replaces, what is still missing, and an order to migrate in.
- **[Specification](spec/README.md)** — the exact behaviour, one page per area, every requirement
  with an ID and the test that holds it.
- **[Decisions](decisions.md)** — where the design decisions of record are kept, and why.

## What exists

The token source and its web package; the palettes and the accents, with
`ColdfrontTheme`; the text and numeric roles with `AppText`, `NumericText` and the bundled
JetBrains Mono; and the first components — the buttons and icon buttons, the inputs, the screen
header, list row and screen layouts, and the dialog, undo bar and progress ring. The other
components are still to come; the roadmap is
[issue #14](https://github.com/derekwinters/coldfront-ui/issues/14).
