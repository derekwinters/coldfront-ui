# Adoption guides

One guide per app that uses coldfront-ui. Each is written from that app's own code as it stands
today: which accent (and palette) it chooses and what visibly changes, which of its own files and functions each part of the library
replaces, what it uses that the library does not provide yet, and an order to migrate in that
keeps the app shippable after every step. Installing is the same for every app and is not
repeated in the guides: [Getting started](../getting-started.md) has the repository, the token
and the dependency (Android), and the tarball (web).

Every app draws from the same curated palettes and accents; by default it follows the system between
Dark and Light in its accent ([Theming](../theming.md#accents)). Any app can also let its user
choose a palette (and an accent): the library draws the choice, and the app holds and saves it and
shows the picker with a `SelectField` or `RadioGroup` of `ColdfrontPalette.entries`
([Theming](../theming.md#letting-the-user-choose)). chores maps its household themes onto them.

| App | Platform | Accent | Today | Guide |
| --- | --- | --- | --- | --- |
| Simple Water | Compose | `blue` (the default) | its own `:designsystem` module | [Simple Water](simple-water.md) |
| Interval Trainer | Compose | `green` | its own `:designsystem` module | [Interval Trainer](interval-trainer.md) |
| Simple Stretch | Compose | `teal` | Material 3 directly, with a `StretchTheme` | [Simple Stretch](simple-stretch.md) |
| chores (Android) | Compose | `blue` (the default), a household's theme choosing a palette and an accent | Material 3 with `ChoresTheme` and the design-tokens Maven artifact | [chores-web-android](chores-web-android.md) |
| chores (web) | React | `blue` (the default), a household's theme choosing a palette and an accent | the design-tokens npm tarball | [chores-web-frontend](chores-web-frontend.md) |
| Vocabulary | Compose (new) | `violet` | nothing yet | [Vocabulary](vocabulary.md) |
| Road Trip | Compose | `blue` (the default), its user choosing Light, Dark or System | Material 3 with a `RoadTripTheme` of Material's baseline | [Road Trip](roadtrip-android.md) |

## What every Compose app does

The steps below are common to the six Android apps; each guide says where its app differs.

1. **Add the dependency** as [Getting started](../getting-started.md#android-gradle) shows. The
   library is built at Kotlin 2.0, Compose BOM 2024.12.01, `minSdk` 26 and `compileSdk` 35
   ([compatibility floor](../spec/build.md#compatibility-floor)); its BOM is an `api` dependency,
   so an app on an older BOM resolves the library's.
2. **Wrap the root in `ColdfrontTheme`**, with the app's accent if it chooses one, and the user's
   palette if the app offers the choice ([Theming](../theming.md)). It
   provides the colours, spacing and type, and sets Material 3 up underneath from the same roles,
   so a Material widget the app still uses keeps matching while screens move over.
3. **Move screens to the [components](../components.md)** one at a time. The library's
   components are controlled and say what they are to a screen reader: an input draws the value
   it is given and reports what the user did, and every icon-only control takes a non-blank
   description ([Components](../spec/components.md)).
4. **Delete what the library replaced**, and the app's own tests of it; keep the app's tests of
   its own screens, which now run against the library's components.

A screen's root is one of the four layouts (`ListLayout`, `GridLayout`, `FullBleedLayout`,
`FormLayout`): they paint `bg` behind the system bars and apply the system-bar insets, so an app
enables edge-to-edge and pads nothing for the bars itself.

An app with top-level destinations (chores, Simple Stretch and Road Trip) puts
`NavigationBarLayout` around its navigation host. It is a bottom bar below 600dp of its own width
and a rail down the start edge from 600dp up (a tablet, a phone on its side), with the same items
and nothing in the call to choose between them: Road Trip's adaptive navigation (its AND-004)
comes as it is, and chores and Simple Stretch, whose bars show at every width today, gain the rail
on wide screens ([COMP-231](../spec/components.md#22-navigation-bar-and-badges)).

## Gaps across the apps

What more than one app uses and the library does not provide yet. Each guide lists its own.


None at present. The last one, a coloured or outlined card and a warning surface (Simple Stretch's
warning card, chores' selected theme card, unread notification and settings banner, and Road
Trip's bingo cells, highlighted leg, offline banner and trip strip), is filled by
[`Banner`](../spec/components.md#24-banner) and the selected
[`Card`](../spec/components.md#19-divider-and-card); each guide says how.
