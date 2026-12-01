# coldfront-ui

The shared UI design system for Derek's apps: one token source, two outputs.

- **An Android library** for Jetpack Compose — `com.derekwinters.coldfront:coldfront-ui`,
  Kotlin package `com.derekwinters.coldfront.ui`, entry point `ColdfrontTheme`. Every app gets the
  same semantic roles and components, and picks a brand preset (`interval`, `water`, `stretch`,
  `chores`, `vocabulary`) or passes its own. Published to GitHub Packages.
- **A web token package** — `@derekwinters/coldfront-ui`: CSS custom properties and an ESM token
  module, attached to each GitHub Release as a tarball.

Both outputs share one version, cut by release-please from Conventional Commits.

!!! note "Status"
    The repository foundation is in place: the release flow, this site and the pull-request
    checks. The token source, the Android library and the web package are still to come; the
    roadmap is [issue #14](https://github.com/derekwinters/coldfront-ui/issues/14) and the
    decisions of record are [issue #1](https://github.com/derekwinters/coldfront-ui/issues/1).

Behaviour is set out in the [specification](spec/README.md).
