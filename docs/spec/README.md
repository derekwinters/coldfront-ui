# Specification

Behaviour of coldfront-ui, one page per area. Change the specification before the code, in the
same pull request.

| Page | IDs | Covers |
| --- | --- | --- |
| [repository.md](repository.md) | REPO-001 … REPO-016 | Pull request titles and the checks that guard `main`, the 0.x release policy, the composite gallery script |
| [build.md](build.md) | BUILD-001 … BUILD-014 | The Android library build, its compatibility floor and the pull request gates |
| [tokens.md](tokens.md) | TOK-001 … TOK-084 | Design tokens: the spacing scale, the shared token source and its web and Kotlin outputs, chores' design-tokens 0.4.0 layer and its Kotlin constants |
| [color.md](color.md) | COLOR-001 … COLOR-082 | Colour roles, the curated palettes and accents, their values, contrast, `ColdfrontTheme` and its Material mapping, chores' palettes |
| [typography.md](typography.md) | TYPE-001 … TYPE-050 | The text and numeric roles, their tokens, the bundled JetBrains Mono and its licence, `AppText`, `NumericText` and the Material type mapping |
| [components.md](components.md) | COMP-001 … COMP-298 | The control tokens, the buttons and icon buttons, the inputs (toggle, steppers, choice chips, number field, duration picker, date and time pickers, slider), the screen structure (screen header, stock list item, the four screen layouts, the grid among them, pull to refresh on the list layout, and their system-bar insets), their touch targets, labels, accessibility and disabled state |
| [publishing.md](publishing.md) | PUB-001 … PUB-031 | The Maven artifact and the npm tarball a release publishes, their checks, the release run and the pull-request dry run |
| [site.md](site.md) | SITE-001 … SITE-032 | The documentation site: its build and publication, its pages, the versioned install snippets and the component gallery |

## Requirement IDs

- Every behaviour has a requirement ID: an upper-case prefix naming the page's area, a hyphen and
  a three-digit number, such as `REPO-001`. Each page states its prefix in its title.
- IDs are numbered in order within a page and are never reused. A withdrawn requirement keeps its
  number, marked withdrawn, so a reference to it still resolves to something that says what
  happened to it.
- A requirement is one sentence or a short paragraph that a test can check. Group related IDs
  under numbered sections, leaving gaps (`-001`, `-010`, `-020`) so a section can grow without
  renumbering its neighbours.
- A bold **Invariant — …** sentence marks a rule a technically-correct implementation could still
  break; treat it as a hard constraint on *how* the behaviour is built, not only what it outputs.

## Traceability

Every page ends with a **Traceability** table mapping each ID to the test that covers it, and
every test names the IDs it covers (in its class or function docstring, or in a comment). A
requirement with no test is not done; a test with no requirement is testing something nobody
specified. Visual requirements are covered by Roborazzi screenshot tests, which name their ID the
same way.
