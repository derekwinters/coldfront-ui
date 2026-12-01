# Adoption guides

One guide per app that uses coldfront-ui. Each is written from that app's own code as it stands
today: which brand it takes, which of its own files and functions each part of the library
replaces, what it uses that the library does not provide yet, and an order to migrate in that
keeps the app shippable after every step. Installing is the same for every app and is not
repeated in the guides: [Getting started](../getting-started.md) has the repository, the token
and the dependency (Android), and the tarball (web).

| App | Platform | Brand | Today | Guide |
| --- | --- | --- | --- | --- |
| Simple Water | Compose | `water` | its own `:designsystem` module | [Simple Water](simple-water.md) |
| Interval Trainer | Compose | `interval` | its own `:designsystem` module | [Interval Trainer](interval-trainer.md) |
| Simple Stretch | Compose | `stretch` | Material 3 directly, with a `StretchTheme` | [Simple Stretch](simple-stretch.md) |
| chores (Android) | Compose | `chores` | Material 3 with `ChoresTheme` and the design-tokens Maven artifact | [chores-web-android](chores-web-android.md) |
| chores (web) | React | `chores` | the design-tokens npm tarball | [chores-web-frontend](chores-web-frontend.md) |
| Vocabulary | Compose (new) | `vocabulary` | nothing yet | [Vocabulary](vocabulary.md) |

## What every Compose app does

The steps below are common to the five Android apps; each guide says where its app differs.

1. **Add the dependency** as [Getting started](../getting-started.md#android-gradle) shows. The
   library is built at Kotlin 2.0, Compose BOM 2024.12.01, `minSdk` 26 and `compileSdk` 35
   ([compatibility floor](../spec/build.md#compatibility-floor)); its BOM is an `api` dependency,
   so an app on an older BOM resolves the library's.
2. **Wrap the root in `ColdfrontTheme`** with the app's brand ([Theming](../theming.md)). It
   provides the colours, spacing and type, and sets Material 3 up underneath from the same roles,
   so a Material widget the app still uses keeps matching while screens move over.
3. **Move screens to the [components](../components.md)** one at a time. The library's
   components are controlled and say what they are to a screen reader: an input draws the value
   it is given and reports what the user did, and every icon-only control takes a non-blank
   description ([Components](../spec/components.md)).
4. **Delete what the library replaced**, and the app's own tests of it; keep the app's tests of
   its own screens, which now run against the library's components.

A screen's root is one of the three layouts (`ListLayout`, `FullBleedLayout`, `FormLayout`): they
paint `bg` behind the system bars and apply the system-bar insets, so an app enables
edge-to-edge and pads nothing for the bars itself.

## Gaps across the apps

What more than one app uses and the library does not provide yet. Each guide lists its own.

- **A free-text field.** `NumberField` keeps digits only. Interval Trainer's preset name, and
  Stretch's and chores' text fields, have no library component.
- **A checkbox, radio button, date or time picker, menu, card, divider, bottom navigation bar or
  progress bar/spinner.** Stretch and chores-web-android draw these from Material 3, which the
  library keeps out of its API.
- **A borderless text button.** The library's text buttons are `PrimaryButton` (filled),
  `SecondaryButton` (dashed outline) and `DestructiveButton`; Material's `TextButton`, used
  throughout Stretch and chores-web-android, has no direct counterpart.
- **A field inside a dialog draws no box**, since both fill with `chip`
  ([#31](https://github.com/derekwinters/coldfront-ui/issues/31)). Simple Water's settings and
  custom-amount dialogs hold `NumberField`s.
- **The destructive button's contrast** is below 4.5:1 in some presets
  ([#30](https://github.com/derekwinters/coldfront-ui/issues/30)).
