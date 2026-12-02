# Decisions

The design decisions of record are kept in one place,
[issue #1](https://github.com/derekwinters/coldfront-ui/issues/1), numbered, one line each: the
decision, then why. They are not copied here, so there is only one list to keep current and to
argue with.

Read it before making a design decision. A new decision is added there, in the pull request's
`Deviations and Decisions` section too, and the specification pages refer back to it by number
("decision 8 in #1"). A decision is overturned in a follow-up issue, which changes the
specification first.

What it covers, broadly:

- **Scope and packaging** — why one repository with two outputs, why the web gets tokens and not
  components, the names, one version for both, and why the npm package is a release tarball rather
  than a registry package.
- **Design** — one shared role vocabulary and one theme for every app (a brand per app at
  first, replaced by the shared theme with an optional accent in #72), dark by default with light
  first-class, and Material 3 kept as an implementation detail.
- **Tooling** — ai-sdlc, Roborazzi screenshots, the 100% coverage gate and this site.
- **One section per area as it was built** — the Android build, the tokens, colour, typography,
  releases, and each group of components: every place the library chose differently from the apps
  it was merged from, and why.

The roadmap that decides what is built next is
[issue #14](https://github.com/derekwinters/coldfront-ui/issues/14).
