# Vocabulary

**Brand:** `vocabulary`

Vocabulary is a new app: its repository holds no code yet, so there is nothing to migrate and this
guide is a setup from scratch. Starting on coldfront-ui means the app never grows a theme or
components of its own: it picks the `vocabulary` brand and builds its screens from the library.

## The build

Start the app at the library's [compatibility floor](../spec/build.md#compatibility-floor), the
generation the other Compose apps are on: Kotlin 2.0.21 with the Compose compiler plugin, Compose
BOM 2024.12.01, `minSdk` 26, `compileSdk` 35, JDK 17. Then add the repository, the token and the
dependency as [Getting started](../getting-started.md#android-gradle) shows.

Beside the library, the app module needs `androidx.activity:activity-compose` for `setContent` and
`enableEdgeToEdge`, and, for icons on icon buttons, `androidx.compose.material:material-icons-core`
(Simple Water and Interval Trainer use it the same way: icon data, not Material components). The
library brings the Compose BOM, runtime, the `ui` modules its API names and Foundation. It does not
bring Material 3 to the app, and the app does not need it: Material 3 is an implementation detail
of the library (decision 9 in #1), and a screen built from the library's components uses none.

## The theme

```kotlin
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            ColdfrontTheme(ColdfrontBrand.Vocabulary) {
                AppNavHost()
            }
        }
    }
}
```

`ColdfrontTheme(ColdfrontBrand.Vocabulary)` follows the system's dark setting, and the brand has a
dark and a light set. `enableEdgeToEdge()` with no arguments picks the bar icons from the system
setting too, so they match. Read colours, spacing and type inside it through `ColdfrontTheme`
([Theming](../theming.md)); never a literal colour, `dp` or `sp`.

## Screens

Each screen's root is one of the three layouts, which paint `bg` behind the system bars and keep
content inside them ([Components](../components.md#screen-structure)):

- a list of like items, browsed and acted on one at a time — `ListLayout`, with `StockListItem`
  rows and a `FabIconButton` in its `bottomSlot`;
- a form with one primary action — `FormLayout`;
- one focal element, such as a card being studied — `FullBleedLayout`.

```kotlin
ListLayout(
    title = "Words",
    action = ScreenHeaderAction.Icon(Icons.Filled.Settings, "Settings", onClick = openSettings),
    bottomSlot = { FabIconButton(Icons.Filled.Add, "Add a word", onClick = addWord) },
) {
    items(words) { word -> StockListItem(headline = word.text, supportingText = word.meaning) }
}
```

Words go in `AppText` with a [text role](../theming.md#typography), and counts and scores in
`NumericText`. The inputs, buttons and dialog are in the [gallery](../components.md).

## Gaps

- **The brand is a placeholder.** The `vocabulary` preset is shared neutrals with a violet accent
  and a coral recovery colour (decisions 10 and 31 in #1), until the app has a brand of its own.
  Changing it later changes `tokens/brand/vocabulary/` in coldfront-ui, not the app.
- **Free text.** The library's only field is `NumberField`, which keeps digits. If the app needs
  the user to type words, it has no library component for that yet.
- **Anything else the app turns out to need** that the [gallery](../components.md) lacks — a
  checkbox, a card, a progress bar, bottom navigation — belongs in coldfront-ui first, as an issue
  there, rather than as a local component the app would later have to migrate off.

## Migration order

There is nothing to migrate. In order of setup:

1. The Gradle build at the floor, with the repository and token from Getting started.
2. `MainActivity` with `enableEdgeToEdge()` and `ColdfrontTheme(ColdfrontBrand.Vocabulary)`.
3. Screens from the layouts and components, with screenshot tests of the app's own screens in
   light and dark.
