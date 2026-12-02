# Getting started

Every release publishes both outputs under one version: the Android library to GitHub Packages and
the web token package as a tarball on the GitHub Release. The snippets below name the latest
release; the [Releases page](https://github.com/derekwinters/coldfront-ui/releases) lists every
release and its changelog. Pin an exact version: the library is still 0.x, so a minor release can
break the API ([Repository](spec/repository.md#2-versions-before-10)).

## Android (Gradle)

### Requirements

The library is built against Kotlin 2.0, Compose BOM 2024.12.01, `minSdk` 26 and `compileSdk` 35.
An app at that generation or newer can use it; the
[compatibility floor](spec/build.md#compatibility-floor) has the detail.

### The repository

GitHub Packages asks for credentials on every download, even of a public package. Declare the
repository in the app's `settings.gradle.kts`:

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

`content { includeGroup(…) }` sends only this library's requests to GitHub Packages, so the other
dependencies never wait on it.

### The token

The token needs the `read:packages` scope and nothing else.

- **On a developer's machine**, create a classic personal access token with `read:packages` and
  put it, with your GitHub username, in `~/.gradle/gradle.properties` — never in the app's
  repository:

    ```properties
    gpr.user=<your GitHub username>
    gpr.key=<the token>
    ```

- **In the app's GitHub Actions**, the job's own `GITHUB_TOKEN` is enough. Give the job
  `packages: read` and pass the token to the Gradle step (`GITHUB_ACTOR` is already set):

    ```yaml
    jobs:
      build:
        permissions:
          contents: read
          packages: read
        steps:
          # … checkout, JDK, Android SDK …
          - run: ./gradlew assembleDebug
            env:
              GITHUB_TOKEN: ${{ secrets.GITHUB_TOKEN }}
    ```

### The dependency

In the module that uses it:

<!-- x-release-please-start-version -->
```kotlin
dependencies {
    implementation("com.derekwinters.coldfront:coldfront-ui:0.5.0")
}
```
<!-- x-release-please-end -->

The library brings the Compose BOM, `runtime`, the `ui` modules its API names and Foundation
with it; Material 3 is used inside it and is not part of its API. Then wrap the app in `ColdfrontTheme` —
[Theming](theming.md) shows how — and build screens from the [components](components.md).

## Web (npm)

The package is not on a registry. Each release carries the tarball as an asset, which installs with
no credentials, in a Docker build too. Install it from its URL, which npm records in
`package.json`'s `dependencies`:

<!-- x-release-please-start-version -->
```sh
version=0.5.0
npm install "https://github.com/derekwinters/coldfront-ui/releases/download/v${version}/derekwinters-coldfront-ui-${version}.tgz"
```
<!-- x-release-please-end -->

The version appears twice in that URL, in the release tag and in the file name, and the two must
match. Dependabot does not bump URL dependencies: to upgrade, run the command again with the new
version.

Then import the theme's colours and the shared tokens, as CSS custom properties or as JavaScript:

```css
@import "@derekwinters/coldfront-ui/tokens.css";        /* spacing, type and control tokens */
@import "@derekwinters/coldfront-ui/colors.css";        /* --color-<role>, dark by default */
```

```js
import { dark, light, themes, accents, defaultAccent } from "@derekwinters/coldfront-ui/colors";
```

The Dark palette is on `:root`; set `data-theme="<palette>"` on the root element to switch to
another (`light`, `frog`, `navy`, `paper` or `pink`), and `data-accent="<name>"` on the same element
to choose an accent ([Theming](theming.md#on-the-web)). chores keeps the names and palettes of its
last design-tokens release at
`@derekwinters/coldfront-ui/chores`, `/chores/tokens.css` and `/chores/themes.json`, so
chores-web-frontend switches by changing its import paths; the one value that differs is the light
red, adjusted to 4.5:1. Their colours are deprecated: every app's colours are the theme's
([Tokens](spec/tokens.md#5-chores-design-tokens-040-layer), TOK-066).
