# coldfront-ui

The shared UI design system for the Coldfront Studio apps: one token source with two outputs, so
every app is built from the same semantic roles and components while keeping its own brand.

## Planned outputs

- **Android library** for Jetpack Compose — Maven `com.derekwinters.coldfront:coldfront-ui`,
  Kotlin package `com.derekwinters.coldfront.ui`, entry point `ColdfrontTheme`, with a brand preset
  per app (`interval`, `water`, `stretch`, `chores`, `vocabulary`), dark and light. Published to
  GitHub Packages. It starts from the near-identical `:designsystem` modules in Simple Water and
  Interval Trainer, merged.
- **Web token package** — npm `@derekwinters/coldfront-ui`: CSS custom properties plus an ESM
  token module, attached to each GitHub Release as a tarball. It supersedes
  `chores-web-design-tokens`, whose tokens become the `chores` brand: `@derekwinters/coldfront-ui/chores`,
  `/chores/tokens.css` and `/chores/themes.json` carry exactly design-tokens 0.4.0's values and names.

Both outputs share one version, cut by release-please from Conventional Commits.

## Status

The repository foundation, the Android library build (the `:coldfront-ui` module with its 100%
coverage and screenshot gates), the token source (DTCG tokens under `tokens/`, built by Style
Dictionary into the web package and into the Kotlin the library reads), colour, typography and
the first components exist so far: every brand's dark and light colour roles, `ColdfrontTheme`,
the text and numeric roles, the six buttons, the six inputs, the screen structure and the
feedback components:

```kotlin
ColdfrontTheme(ColdfrontBrand.Water) {          // dark or light follows the system
    ListLayout(                                 // bg edge to edge, content inside the system bars
        title = "Settings",
        back = ScreenHeaderBack("Back", onClick = { /* … */ }),
    ) {
        item { StockListItem("Reminders", supportingText = "Every two hours",
            trailingContent = { Toggle(checked = reminders, onCheckedChange = { reminders = it }, contentDescription = "Reminders") }) }
    }
}

ColdfrontTheme(ColdfrontBrand.Water) {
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

On the web, `@derekwinters/coldfront-ui/<brand>/colors.css` declares `--color-<role>` (dark on
`:root`, light under `[data-theme="light"]`) and `/<brand>/colors` exports the same as JavaScript.
The roles and every brand's values are in [`docs/spec/color.md`](docs/spec/color.md), and the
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

The site is built with MkDocs from `docs/` and published to GitHub Pages. The specification, with
a requirement ID for every behaviour, is in [`docs/spec/`](docs/spec/README.md).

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
