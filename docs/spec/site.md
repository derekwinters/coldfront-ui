# Documentation site (`SITE`)

The MkDocs site under `docs/`, built with the Material theme and published to GitHub Pages
(decision 14 in #1). It is where an app's developer starts: what the library is, how to install a
release, how to theme an app, what every component looks like in the shared theme and its accents, and why things are
the way they are, and, for each app that adopts it, what to change. The specification pages are
part of it; the other pages explain and link to them rather than restating them.

---

## Invariants

> **Invariant — the gallery is checked against the code and the images, not against a list.**
> Which components the gallery must show is read from the library's sources, and which images it
> must show from `docs/screenshots/`. A new component or a new reference image that the site does
> not show fails a test; nobody has to remember to add it to a checklist.

> **Invariant — the install snippets carry the released version, kept current by
> release-please.** The getting-started page names an exact version, never a placeholder, and that
> version is the one in `version.txt`. release-please rewrites it in the release pull request, the
> same way it writes `package.json`, so the page is never edited by hand for a release.

> **Invariant — the site restates no requirement.** The overview, getting-started, theming,
> gallery, adoption and decisions pages explain and link; a behaviour is specified once, on its
> specification page, and the decisions of record stay in issue #1.

> **Invariant — an adoption guide describes the app as its code is, and the library as it is.**
> Every file, function and dependency a guide names is one found in that app's repository, and
> every library API it names exists. What the app uses that the library does not provide is listed
> as a gap, never written as though the library had it; where the code did not settle a question,
> the guide says so rather than guessing. A guide carries no version: installing is Getting
> started's, so a release never has to rewrite a guide.

## 1. Build and publication

- **SITE-001** `docs.yml` builds the site with `mkdocs build --strict` on every pull request, with
  no paths filter, so a broken link, a missing anchor or a page left out of the nav fails before
  merge.
- **SITE-002** On a push to `main` (and on `workflow_dispatch` from `main`) `docs.yml` builds the
  site again and publishes it to the `gh-pages` branch with `mkdocs gh-deploy --strict`; only that
  job may write contents. Serving GitHub Pages from `gh-pages` is a repository setting (#18).

## 2. The pages

- **SITE-010** The nav is, in this order: Home (`index.md`), Getting started
  (`getting-started.md`), Theming (`theming.md`), Components (`components.md`), the Adoption
  section (SITE-040), the Specification section (`spec/README.md` first, then every specification
  page), and Decisions (`decisions.md`).
- **SITE-011** Every specification page under `docs/spec/` is in the Specification section of the
  nav.
- **SITE-012** The decisions page links to issue #1, the decisions of record.

## 3. Getting started

- **SITE-020** The getting-started page shows the Gradle repository (GitHub Packages, with a
  `read:packages` token), the Maven dependency `com.derekwinters.coldfront:coldfront-ui:<version>`
  and the npm tarball URL
  `https://github.com/derekwinters/coldfront-ui/releases/download/v<version>/derekwinters-coldfront-ui-<version>.tgz`,
  and every `<version>` on it is the version in `version.txt`. The npm snippet is a shell command
  that sets `version=<version>` on a line of its own and names it twice in the URL, as `${version}`;
  read with that variable expanded, the tag and the file name name the same version.
- **SITE-021** release-please lists `docs/getting-started.md` as a `generic` extra file, and every
  line of the page that holds the version lies between an `x-release-please-start-version` and an
  `x-release-please-end` marker, so a release rewrites it.
- **SITE-022** No line between an `x-release-please-start-version` and an `x-release-please-end`
  marker holds more than one version. release-please's `generic` updater rewrites only the first
  version on a line (release-please 17.3.0, which release-please-action v4.4.1 bundles), so a
  second version on the same line would keep the old release's number — a tarball URL naming the
  new tag and the old file, which does not exist.

  > Invariant: every version a release must rewrite stands alone on its line; never put two on one
  > line, even when they are always equal.

## 4. The component gallery

- **SITE-030** The components page has a section headed with the name, in code, of every public
  `@Composable` function in `coldfront-ui/src/main/kotlin/` (`` ### `PrimaryButton` ``), and each
  links to its specification.
- **SITE-031** The components page shows every image under `docs/screenshots/components/`: every
  sheet, in every mode (and accent) recorded.
- **SITE-032** Every image under `docs/screenshots/` is shown on at least one page of the site.

## 5. Adoption guides

One page per app that consumes the library, under `docs/adoption/`: which accent it chooses and what visibly changes, which of
its own files and functions each part of the library replaces, what it uses that the library does
not provide yet, and an order to migrate in.

- **SITE-040** The Adoption section of the nav holds `adoption/index.md` first, then every other
  page under `docs/adoption/`, and the overview links to every guide.
- **SITE-041** Each guide (every page under `docs/adoption/` but `index.md`) names its accent on a
  line starting `**Accent:**`, as one `` `<accent>` `` that has a file under `tokens/accent/` and an
  entry of `ColdfrontAccent`. Every `ColdfrontAccent.<Name>` a guide mentions is an entry of
  `ColdfrontAccent` (or `Default`), and no guide names a brand preset (`ColdfrontBrand`, a
  `**Brand:**` line), which no longer exist. A new consuming app needs a guide.
- **SITE-042** Each guide links to Getting started (`../getting-started.md`) and holds no version of
  the library: no `com.derekwinters.coldfront:coldfront-ui:<version>` coordinate and no release
  tarball URL.
- **SITE-043** Each guide has a `## Gaps` section and a `## Migration order` section.

---

## Traceability

| ID | Test |
| --- | --- |
| SITE-001 | `.github/scripts/tests/test_docs_site.py::TestTheDocsWorkflow` |
| SITE-002 | `.github/scripts/tests/test_docs_site.py::TestTheDocsWorkflow` |
| SITE-010 | `.github/scripts/tests/test_docs_site.py::TestTheNav` |
| SITE-011 | `.github/scripts/tests/test_docs_site.py::TestTheNav` |
| SITE-012 | `.github/scripts/tests/test_docs_site.py::TestTheDecisionsPage` |
| SITE-020 | `.github/scripts/tests/test_docs_site.py::TestGettingStarted` |
| SITE-021 | `.github/scripts/tests/test_docs_site.py::TestGettingStarted` |
| SITE-022 | `.github/scripts/tests/test_docs_site.py::TestGettingStarted` |
| SITE-030 | `.github/scripts/tests/test_docs_site.py::TestTheGallery` |
| SITE-031 | `.github/scripts/tests/test_docs_site.py::TestTheGallery` |
| SITE-032 | `.github/scripts/tests/test_docs_site.py::TestEveryScreenshotIsShown` |
| SITE-040 | `.github/scripts/tests/test_docs_site.py::TestTheAdoptionGuides` |
| SITE-041 | `.github/scripts/tests/test_docs_site.py::TestTheAdoptionGuides` |
| SITE-042 | `.github/scripts/tests/test_docs_site.py::TestTheAdoptionGuides` |
| SITE-043 | `.github/scripts/tests/test_docs_site.py::TestTheAdoptionGuides` |
