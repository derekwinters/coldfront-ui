# coldfront-ui

The shared UI design system for the Coldfront Studio apps: one token source with two outputs, so
every app is built from the same palettes and components, choosing (or letting its user choose) a
palette and an accent from curated, contrast-checked sets.

## Outputs

- **Android library** for Jetpack Compose — Maven `com.derekwinters.coldfront:coldfront-ui`,
  Kotlin package `com.derekwinters.coldfront.ui`, entry point `ColdfrontTheme`: curated palettes,
  each identical in every app (`ColdfrontPalette`: `System`, the default, following the system
  between `Dark` and `Light`, and `Frog`, `Navy`, `Paper`, `Pink`), with an optional
  `ColdfrontAccent` (`Blue`, the default and the launcher icons' blue, `Gold`, `Green`, `Pink`,
  `Teal`, `Violet`). Published to
  GitHub Packages. It starts from the near-identical `:designsystem` modules in Simple Water and
  Interval Trainer, merged.
- **Web token package** — npm `@derekwinters/coldfront-ui`: CSS custom properties plus an ESM
  token module (`colors.css`, with `data-theme` for the palette and `data-accent`), attached to each GitHub Release
  as a tarball. It supersedes `chores-web-design-tokens`: `@derekwinters/coldfront-ui/chores`,
  `/chores/tokens.css` and `/chores/themes.json` carry design-tokens 0.4.0's names and values, but
  for the light red adjusted to 4.5:1, and their colours are deprecated in favour of the theme (TOK-066 in [`docs/spec/tokens.md`](docs/spec/tokens.md)).

Both outputs share one version, cut by release-please from Conventional Commits, and each release
publishes both ([`docs/spec/publishing.md`](docs/spec/publishing.md)).

## Getting started

Pin an exact release (replace `X.Y.Z`; the releases are listed on the
[Releases page](https://github.com/derekwinters/coldfront-ui/releases)).

### Android (Gradle)

The library is on GitHub Packages, which asks for a token on every download, even of a public
package. Declare the repository in the app's `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven {
            name = "coldfrontUi"
            url = uri("https://maven.pkg.github.com/derekwinters/coldfront-ui")
            credentials {
                username = providers.gradleProperty("gpr.user").orElse(providers.environmentVariable("GITHUB_ACTOR")).orNull
                password = providers.gradleProperty("gpr.key").orElse(providers.environmentVariable("GITHUB_TOKEN")).orNull
            }
            content { includeGroup("com.derekwinters.coldfront") }
        }
    }
}
```

and depend on it in the module:

```kotlin
dependencies {
    implementation("com.derekwinters.coldfront:coldfront-ui:X.Y.Z")
}
```

On a developer's machine, put `gpr.user` (your GitHub username) and `gpr.key` (a classic personal
access token with the `read:packages` scope) in `~/.gradle/gradle.properties`, never in the app's
repository. In the app's GitHub Actions, give the job `permissions: packages: read` and pass
`GITHUB_TOKEN: ${{ secrets.GITHUB_TOKEN }}` to the Gradle step (`GITHUB_ACTOR` is already set).

The library needs Kotlin 2.0, Compose BOM 2024.12.01, `minSdk` 26 and `compileSdk` 35 or newer
([compatibility floor](docs/spec/build.md#compatibility-floor)).

### Web (npm)

The package is not on a registry. Each release carries the tarball as an asset, which installs with
no credentials (also in a Docker build), so depend on its URL in `package.json`:

```json
"@derekwinters/coldfront-ui": "https://github.com/derekwinters/coldfront-ui/releases/download/vX.Y.Z/derekwinters-coldfront-ui-X.Y.Z.tgz"
```

Dependabot does not bump URL dependencies: upgrading is a change to the two version numbers in that
URL.

## Status

The repository foundation, the Android library build (the `:coldfront-ui` module with its 100%
coverage and screenshot gates), the token source (DTCG tokens under `tokens/`, built by Style
Dictionary into the web package and into the Kotlin the library reads), colour, typography and
the first components exist so far: the palettes and the accents, `ColdfrontTheme`,
the text and numeric roles, the six buttons, the six inputs, the screen structure and the
feedback components:

```kotlin
ColdfrontTheme {                                // the default accent; dark or light follows the system
    ListLayout(                                 // bg edge to edge, content inside the system bars
        title = "Settings",
        back = ScreenHeaderBack("Back", onClick = { /* … */ }),
    ) {
        item { StockListItem("Reminders", supportingText = "Every two hours",
            trailingContent = { Toggle(checked = reminders, onCheckedChange = { reminders = it }, contentDescription = "Reminders") }) }
    }
}

ColdfrontTheme(accent = ColdfrontAccent.Green) {
    AppText("Today", role = TextRole.Title)
    NumericText("1,470", NumericRole.Large)     // JetBrains Mono, tabular figures
    PrimaryButton("Log 250 ml", onClick = { /* … */ })
    StatusIconButton(icon, contentDescription = "Settings", onClick = { /* … */ })
    Toggle(checked = reminders, onCheckedChange = { reminders = it }, contentDescription = "Reminders")
    NumberField(value = weight, onValueChange = { weight = it }, contentDescription = "Weight", suffix = "kg")
    ProgressRing(fraction = total / goal, outerFraction = ideal / goal) {   // the ring, and the ideal outside it
        NumericText("1,470", NumericRole.Large)
    }
    UndoBar("Removed 250 ml", actionLabel = "Undo", onAction = { /* … */ })   // in ListLayout's bottomSlot
    if (confirming) AlertDialog(                // cancel left, the affirmative right; never closes itself
        title = "Delete preset?", text = "This can't be undone.",
        confirmText = "Delete", isConfirmDestructive = true, cancelText = "Cancel",
        onConfirm = { /* … */ }, onDismissRequest = { confirming = false },
    )
}
```

On the web, `@derekwinters/coldfront-ui/colors.css` declares `--color-<role>` (Dark on `:root`,
another palette with `data-theme="<palette>"`, an accent with `data-accent="<name>"`) and `/colors`
exports the same as JavaScript. The roles, every palette's and every accent's values are in [`docs/spec/color.md`](docs/spec/color.md), and the
type roles (also on the web as `--typography-<role>-<property>`) in
[`docs/spec/typography.md`](docs/spec/typography.md). `PrimaryButton`, `SecondaryButton`,
`DestructiveButton`, `StatusIconButton`, `TransportIconButton` and `FabIconButton`, the inputs
`Toggle`, `CountStepper`, `ValueStepper`, `ChoiceChips`, `NumberField` and
`DurationScrollPicker`, the screen structure (`ScreenHeader`, `StockListItem` and the
`ListLayout`, `FullBleedLayout` and `FormLayout` screen layouts, which inset their content by the
system bars) and the feedback components (`AlertDialog`, `UndoBar` and `ProgressRing`), with their 48dp touch targets and the control tokens (`--size-*`, `--radius-*`, `--border-*`, `--opacity-*`),
are in [`docs/spec/components.md`](docs/spec/components.md). JetBrains Mono is bundled in the library under
the [SIL Open Font License 1.1](coldfront-ui/src/main/res/raw/coldfront_jetbrains_mono_ofl.txt). The roadmap is [#14](https://github.com/derekwinters/coldfront-ui/issues/14)
and the design decisions of record are [#1](https://github.com/derekwinters/coldfront-ui/issues/1).

## Building the tokens

```sh
npm ci
npm test         # the token specification, at 100% coverage
npm run build    # dist/ (the web package) and the library's GeneratedTokens.kt
```

## Documentation

The site — getting started, theming, the component gallery in dark and light, the
specification and the decisions — is built with MkDocs from `docs/` and published to
[GitHub Pages](https://derekwinters.github.io/coldfront-ui/). The specification, with a
requirement ID for every behaviour, is in [`docs/spec/`](docs/spec/README.md).

```sh
python3 -m pip install -r requirements-docs.txt
mkdocs build --strict
```

## Contributing

Pull requests are squash-merged, and the title must be a Conventional Commit — it is the commit
release-please reads. See [`CLAUDE.md`](CLAUDE.md) for the rules.

## License

[MIT](LICENSE). The bundled JetBrains Mono font is under the
[SIL Open Font License 1.1](coldfront-ui/src/main/res/raw/coldfront_jetbrains_mono_ofl.txt).
