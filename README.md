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
  `chores-web-design-tokens`, whose tokens become the `chores` theme.

Both outputs share one version, cut by release-please from Conventional Commits.

## Status

The repository foundation and the Android library build exist so far: the `:coldfront-ui` module
with its 100% coverage and screenshot gates, and the first token, the spacing scale. The roadmap is [#14](https://github.com/derekwinters/coldfront-ui/issues/14)
and the design decisions of record are [#1](https://github.com/derekwinters/coldfront-ui/issues/1).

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

[MIT](LICENSE)
