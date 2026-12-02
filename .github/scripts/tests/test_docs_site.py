"""The documentation site (docs/spec/site.md).

These read the committed site: mkdocs.yml, the pages under docs/, the
reference images under docs/screenshots/, the library's Kotlin sources,
version.txt, the release-please config and the docs workflow. What a page must
show is derived from the code and the images, not from a list kept here, so a
new component or a new screenshot the site leaves out fails.
"""

import json
import re
import unittest
from pathlib import Path

import yaml

ROOT = Path(__file__).resolve().parents[3]
DOCS = ROOT / "docs"
SCREENSHOTS = DOCS / "screenshots"
SOURCES = ROOT / "coldfront-ui" / "src" / "main" / "kotlin"
GETTING_STARTED = DOCS / "getting-started.md"
ADOPTION = DOCS / "adoption"
ACCENTS = ROOT / "tokens" / "accent"

IMAGE = re.compile(r"!\[[^\]]*\]\(([^)\s]+)\)")
COMPOSABLE = re.compile(r"@Composable\s+public\s+fun\s+([A-Z]\w*)\s*\(")
ACCENT_ENTRY = re.compile(r"^\s+([A-Z]\w*)\(Accent\w+Dark, Accent\w+Light\),?$", re.MULTILINE)
ACCENT_LINE = re.compile(r"^\*\*Accent:\*\* `([a-z]+)`", re.MULTILINE)
ACCENT_MENTION = re.compile(r"ColdfrontAccent\.([A-Z]\w*)")
START, END = "x-release-please-start-version", "x-release-please-end"
# release-please's generic updater (src/updaters/generic.ts, release-please
# 17.3.0 as bundled by release-please-action v4.4.1) matches a version with
# this pattern, without the global flag: on each line it rewrites the first
# match only.
RELEASE_PLEASE_VERSION = re.compile(r"\d+\.\d+\.\d+(-[\w.]+)?(\+[-\w.]+)?")
SHELL_ASSIGNMENT = re.compile(r"^(\w+)=(\S+)$", re.MULTILINE)


def read(path):
    return path.read_text(encoding="utf-8")


def images_on(page):
    """The images a page shows, as resolved paths."""
    return {(page.parent / ref).resolve() for ref in IMAGE.findall(read(page))}


def public_composables():
    names = set()
    for source in SOURCES.rglob("*.kt"):
        names.update(COMPOSABLE.findall(read(source)))
    return names


def sections(page):
    """Each `### ` heading of a page mapped to the text below it, up to the next heading."""
    found, heading = {}, None
    for line in read(page).splitlines():
        if line.startswith("#"):
            heading = line[4:].strip() if line.startswith("### ") else None
            if heading is not None:
                found[heading] = ""
        elif heading is not None:
            found[heading] += line + "\n"
    return found


def accent_entries():
    """The entries of the ColdfrontAccent enum."""
    return set(ACCENT_ENTRY.findall(read(SOURCES / "com" / "derekwinters" / "coldfront" / "ui" / "ColdfrontAccent.kt")))


def guides():
    """Every adoption guide: the pages under docs/adoption/ but its overview."""
    return sorted(page for page in ADOPTION.glob("*.md") if page.name != "index.md")


def nav_entries(entries):
    """A nav list as (title, file-or-list) pairs."""
    return [next(iter(entry.items())) for entry in entries]


class TestTheDocsWorkflow(unittest.TestCase):
    """SITE-001, SITE-002"""

    def setUp(self):
        document = yaml.safe_load(read(ROOT / ".github" / "workflows" / "docs.yml"))
        # YAML 1.1 reads the bare key `on` as the boolean true.
        self.on = document.pop(True, document.get("on"))
        self.document = document

    def test_every_pull_request_builds_the_site_strictly(self):
        self.assertIn("pull_request", self.on)
        self.assertIsNone(self.on["pull_request"], "a paths filter would leave a required check pending")
        build = self.document["jobs"]["build"]
        self.assertNotIn("if", build)
        self.assertIn("mkdocs build --strict", [step.get("run") for step in build["steps"]])

    def test_main_publishes_to_gh_pages(self):
        self.assertEqual(self.on["push"]["branches"], ["main"])
        self.assertIn("workflow_dispatch", self.on)
        publish = self.document["jobs"]["publish"]
        self.assertEqual(publish["needs"], "build")
        self.assertIn("github.ref == 'refs/heads/main'", publish["if"])
        self.assertIn("github.event_name != 'pull_request'", publish["if"])
        runs = "\n".join(step.get("run", "") for step in publish["steps"])
        self.assertIn("mkdocs gh-deploy --strict", runs)

    def test_only_the_publish_job_writes(self):
        self.assertEqual(self.document["permissions"], {"contents": "read"})
        self.assertNotIn("permissions", self.document["jobs"]["build"])
        self.assertEqual(self.document["jobs"]["publish"]["permissions"], {"contents": "write"})


class TestTheNav(unittest.TestCase):
    """SITE-010, SITE-011, SITE-040"""

    def setUp(self):
        self.nav = nav_entries(yaml.safe_load(read(ROOT / "mkdocs.yml"))["nav"])

    def test_the_pages_are_in_order(self):
        self.assertEqual(
            [(title, page if isinstance(page, str) else "section") for title, page in self.nav],
            [
                ("Home", "index.md"),
                ("Getting started", "getting-started.md"),
                ("Theming", "theming.md"),
                ("Components", "components.md"),
                ("Adoption", "section"),
                ("Specification", "section"),
                ("Decisions", "decisions.md"),
            ],
        )

    def test_every_page_in_the_nav_exists(self):
        pages = [page for _, page in self.nav if isinstance(page, str)]
        for section in ("Adoption", "Specification"):
            pages += [page for _, page in nav_entries(dict(self.nav)[section])]
        for page in pages:
            self.assertTrue((DOCS / page).is_file(), page)

    def test_the_specification_section_holds_every_spec_page(self):
        section = [page for _, page in nav_entries(dict(self.nav)["Specification"])]
        self.assertEqual(section[0], "spec/README.md")
        self.assertEqual(
            sorted(section),
            sorted(f"spec/{page.name}" for page in (DOCS / "spec").glob("*.md")),
        )


class TestTheDecisionsPage(unittest.TestCase):
    """SITE-012"""

    def test_it_links_to_issue_1(self):
        self.assertIn(
            "](https://github.com/derekwinters/coldfront-ui/issues/1)",
            read(DOCS / "decisions.md"),
        )


def resolve_shell_variables(text):
    """The text with each `$name` or `${name}` assigned on a line of its own (`name=value`) expanded."""
    for name, value in SHELL_ASSIGNMENT.findall(text):
        text = re.sub(r"\$(\{" + name + r"\}|" + name + r"\b)", value, text)
    return text


def marked_lines(text):
    """Each line between an x-release-please-start-version and an x-release-please-end marker, with its number."""
    inside = False
    for number, line in enumerate(text.splitlines(), start=1):
        if START in line:
            inside = True
        elif END in line:
            inside = False
        elif inside:
            yield number, line


class TestGettingStarted(unittest.TestCase):
    """SITE-020, SITE-021, SITE-022"""

    MAVEN = re.compile(r"com\.derekwinters\.coldfront:coldfront-ui:(\d+\.\d+\.\d+)")
    TARBALL = re.compile(
        r"https://github\.com/derekwinters/coldfront-ui/releases/download/"
        r"v(\d+\.\d+\.\d+)/derekwinters-coldfront-ui-(\d+\.\d+\.\d+)\.tgz"
    )

    def setUp(self):
        self.page = read(GETTING_STARTED)
        self.resolved = resolve_shell_variables(self.page)
        self.version = read(ROOT / "version.txt").strip()

    def test_it_shows_the_github_packages_repository_and_its_token(self):
        self.assertIn("https://maven.pkg.github.com/derekwinters/coldfront-ui", self.page)
        self.assertIn("read:packages", self.page)

    def test_the_maven_dependency_is_the_released_version(self):
        versions = self.MAVEN.findall(self.page)
        self.assertTrue(versions, "no Maven dependency on the page")
        self.assertEqual(set(versions), {self.version})

    def test_the_tarball_url_is_the_released_version(self):
        versions = self.TARBALL.findall(self.resolved)
        self.assertTrue(versions, "no npm tarball URL on the page")
        self.assertEqual({v for pair in versions for v in pair}, {self.version})

    def test_the_tag_and_the_tarball_name_the_same_version(self):
        for tag, file_name in self.TARBALL.findall(self.resolved):
            self.assertEqual(tag, file_name, f"the tag v{tag} downloads the tarball of {file_name}")

    def test_release_please_rewrites_the_page(self):
        package = json.loads(read(ROOT / ".github" / "release-please" / "config.json"))["packages"]["."]
        self.assertIn({"type": "generic", "path": "docs/getting-started.md"}, package["extra-files"])

    def test_every_version_on_the_page_is_inside_a_marked_block(self):
        inside, blocks = False, 0
        for number, line in enumerate(self.page.splitlines(), start=1):
            if START in line:
                inside, blocks = True, blocks + 1
            elif END in line:
                inside = False
            elif self.version in line:
                self.assertTrue(inside, f"line {number} holds the version outside a marked block")
        self.assertFalse(inside, "a marked block is not closed")
        self.assertGreater(blocks, 0)

    def test_no_marked_line_holds_more_than_one_version(self):
        for number, line in marked_lines(self.page):
            versions = [match.group(0) for match in RELEASE_PLEASE_VERSION.finditer(line)]
            self.assertLessEqual(
                len(versions), 1, f"line {number} holds {versions}: release-please rewrites only the first"
            )


class TestTheGallery(unittest.TestCase):
    """SITE-030, SITE-031"""

    def setUp(self):
        self.page = DOCS / "components.md"
        self.sections = sections(self.page)

    def test_the_sources_hold_composables(self):
        # Guards the pattern: a pattern that matched nothing would pass every check below.
        self.assertIn("PrimaryButton", public_composables())

    def test_every_public_composable_has_a_section(self):
        missing = sorted(name for name in public_composables() if f"`{name}`" not in self.sections)
        self.assertEqual(missing, [])

    def test_every_section_links_to_its_specification(self):
        for name in public_composables():
            self.assertRegex(self.sections.get(f"`{name}`", ""), r"\]\(spec/\w+\.md#", name)

    def test_it_shows_every_component_screenshot(self):
        expected = set((SCREENSHOTS / "components").rglob("*.png"))
        self.assertTrue(expected)
        self.assertEqual(sorted(expected - images_on(self.page)), [])


class TestTheAdoptionGuides(unittest.TestCase):
    """SITE-040, SITE-041, SITE-042, SITE-043"""

    def setUp(self):
        self.guides = guides()

    def test_the_sources_hold_accents_and_the_site_holds_guides(self):
        # Guards the patterns: a pattern that matched nothing would pass every check below.
        self.assertIn("Blue", accent_entries())
        self.assertTrue(self.guides)

    def test_the_section_holds_the_overview_then_every_guide(self):
        nav = dict(nav_entries(yaml.safe_load(read(ROOT / "mkdocs.yml"))["nav"]))
        section = [page for _, page in nav_entries(nav["Adoption"])]
        self.assertEqual(section[0], "adoption/index.md")
        self.assertEqual(sorted(section[1:]), [f"adoption/{page.name}" for page in self.guides])

    def test_the_overview_links_to_every_guide(self):
        overview = read(ADOPTION / "index.md")
        for page in self.guides:
            self.assertIn(f"]({page.name})", overview, page.name)

    def test_each_guide_names_one_accent_that_exists(self):
        files = {path.stem for path in ACCENTS.glob("*.json")}
        for page in self.guides:
            named = ACCENT_LINE.findall(read(page))
            self.assertEqual(len(named), 1, f"{page.name}: one **Accent:** line")
            self.assertIn(named[0], files, page.name)
            self.assertIn(named[0].capitalize(), accent_entries(), page.name)

    def test_every_accent_a_guide_mentions_exists(self):
        for page in self.guides:
            unknown = set(ACCENT_MENTION.findall(read(page))) - accent_entries() - {"Default"}
            self.assertEqual(sorted(unknown), [], page.name)

    def test_no_guide_names_a_brand_preset(self):
        for page in self.guides:
            self.assertNotIn("ColdfrontBrand", read(page), page.name)
            self.assertNotRegex(read(page), r"^\*\*Brand:\*\*", page.name)

    def test_each_guide_points_to_getting_started_and_names_no_version(self):
        for page in self.guides:
            text = read(page)
            self.assertIn("](../getting-started.md", text, page.name)
            self.assertNotRegex(text, TestGettingStarted.MAVEN, page.name)
            self.assertNotRegex(text, TestGettingStarted.TARBALL, page.name)

    def test_each_guide_lists_its_gaps_and_a_migration_order(self):
        for page in self.guides:
            headings = read(page).splitlines()
            self.assertIn("## Gaps", headings, page.name)
            self.assertIn("## Migration order", headings, page.name)


class TestEveryScreenshotIsShown(unittest.TestCase):
    """SITE-032"""

    def test_every_image_is_on_some_page(self):
        shown = set()
        for page in DOCS.rglob("*.md"):
            shown |= images_on(page)
        expected = set(SCREENSHOTS.rglob("*.png"))
        self.assertTrue(expected)
        self.assertEqual(sorted(str(p.relative_to(ROOT)) for p in expected - shown), [])


if __name__ == "__main__":
    unittest.main()
