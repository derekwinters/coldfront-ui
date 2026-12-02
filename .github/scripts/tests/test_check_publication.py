"""The checks run on the artifacts a release publishes (docs/spec/publishing.md).

check_publication.py is what stands between a build and a publication: the
pull-request dry run and the release both run it on the real staged Maven
publication and the real `npm pack` output. These tests feed it a correct
publication built here, then break one thing at a time and require that the
break is reported. A check that passes a broken artifact is the failure that
matters, so most tests are of that kind.
"""

import contextlib
import copy
import io
import json
import sys
import tempfile
import unittest
import zipfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

from check_publication import (  # noqa: E402
    aar_problems,
    build_versions,
    main,
    maven_problems,
    module_problems,
    pom_problems,
    sources_problems,
    tarball_problems,
)

VERSION = "0.1.0"
VERSIONS = {"composeBom": "2024.12.01", "kotlin": "2.0.21"}
REPO_URL = "https://github.com/derekwinters/coldfront-ui"

COMPILE = [
    ("androidx.compose.runtime", "runtime", None),
    ("androidx.compose.ui", "ui-unit", None),
    ("androidx.compose.ui", "ui-graphics", None),
    ("androidx.compose.ui", "ui-text", None),
    ("androidx.compose.foundation", "foundation", None),
    ("org.jetbrains.kotlin", "kotlin-stdlib", "2.0.21"),
]
RUNTIME = [("androidx.compose.material3", "material3", None)]


def dependency_xml(group, artifact, version, scope, extra=""):
    version_xml = f"<version>{version}</version>" if version else ""
    return (
        f"<dependency><groupId>{group}</groupId><artifactId>{artifact}</artifactId>"
        f"{version_xml}{extra}<scope>{scope}</scope></dependency>"
    )


def pom(
    *,
    group="com.derekwinters.coldfront",
    artifact="coldfront-ui",
    version=VERSION,
    packaging="aar",
    name="coldfront-ui",
    description="The shared UI design system for Derek's apps.",
    url=REPO_URL,
    licence=("MIT License", "https://opensource.org/licenses/MIT"),
    developer=("derekwinters", "Derek Winters"),
    scm=(
        "scm:git:https://github.com/derekwinters/coldfront-ui.git",
        "scm:git:ssh://git@github.com/derekwinters/coldfront-ui.git",
        REPO_URL,
    ),
    compile=COMPILE,
    runtime=RUNTIME,
    extra_dependencies=(),
    bom_version="2024.12.01",
):
    """A POM as Gradle writes it for the release publication, with each part replaceable."""
    licences = (
        f"<licenses><license><name>{licence[0]}</name><url>{licence[1]}</url></license></licenses>"
        if licence
        else ""
    )
    developers = (
        f"<developers><developer><id>{developer[0]}</id><name>{developer[1]}</name>"
        "</developer></developers>"
        if developer
        else ""
    )
    scm_xml = (
        f"<scm><connection>{scm[0]}</connection><developerConnection>{scm[1]}"
        f"</developerConnection><url>{scm[2]}</url></scm>"
        if scm
        else ""
    )
    management = (
        "<dependencyManagement><dependencies>"
        + dependency_xml("androidx.compose", "compose-bom", bom_version, "import", "<type>pom</type>")
        + "</dependencies></dependencyManagement>"
        if bom_version
        else ""
    )
    dependencies = "".join(
        [dependency_xml(g, a, v, "compile") for g, a, v in compile]
        + [dependency_xml(g, a, v, "runtime") for g, a, v in runtime]
        + [dependency_xml(*d) for d in extra_dependencies]
    )
    name_xml = f"<name>{name}</name>" if name else ""
    description_xml = f"<description>{description}</description>" if description else ""
    return (
        '<?xml version="1.0" encoding="UTF-8"?>'
        '<project xmlns="http://maven.apache.org/POM/4.0.0" '
        'xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance">'
        "<modelVersion>4.0.0</modelVersion>"
        f"<groupId>{group}</groupId><artifactId>{artifact}</artifactId>"
        f"<version>{version}</version><packaging>{packaging}</packaging>"
        f"{name_xml}{description_xml}<url>{url}</url>"
        f"{licences}{developers}{scm_xml}{management}"
        f"<dependencies>{dependencies}</dependencies></project>"
    )


def module_dependency(group, module, version=None):
    dependency = {"group": group, "module": module}
    if version:
        dependency["version"] = {"requires": version}
    return dependency


BOM_PLATFORM = {
    "group": "androidx.compose",
    "module": "compose-bom",
    "version": {"requires": "2024.12.01"},
    "attributes": {"org.gradle.category": "platform"},
    "endorseStrictVersions": True,
}


def module():
    """Gradle module metadata as AGP writes it for the release variant, with its sources variant."""
    api = [BOM_PLATFORM] + [module_dependency(g, a, v) for g, a, v in COMPILE]
    runtime = api + [module_dependency(g, a, v) for g, a, v in RUNTIME]
    return {
        "formatVersion": "1.1",
        "component": {
            "group": "com.derekwinters.coldfront",
            "module": "coldfront-ui",
            "version": VERSION,
        },
        "variants": [
            {
                "name": "releaseVariantReleaseApiPublication",
                "attributes": {"org.gradle.category": "library", "org.gradle.usage": "java-api"},
                "dependencies": copy.deepcopy(api),
            },
            {
                "name": "releaseVariantReleaseRuntimePublication",
                "attributes": {"org.gradle.category": "library", "org.gradle.usage": "java-runtime"},
                "dependencies": copy.deepcopy(runtime),
            },
            {
                "name": "releaseVariantReleaseSourcePublication",
                "attributes": {
                    "org.gradle.category": "documentation",
                    "org.gradle.docstype": "sources",
                    "org.gradle.usage": "java-runtime",
                },
            },
        ],
    }


def variant(document, usage):
    return next(
        v
        for v in document["variants"]
        if v["attributes"].get("org.gradle.category") == "library"
        and v["attributes"]["org.gradle.usage"] == usage
    )


CLASSES = [
    "com/derekwinters/coldfront/ui/ColdfrontTheme.class",
    "com/derekwinters/coldfront/ui/ColdfrontAccent.class",
    "com/derekwinters/coldfront/ui/ButtonsKt.class",
    "com/derekwinters/coldfront/ui/ProgressRingKt.class",
    "META-INF/coldfront-ui_release.kotlin_module",
]
AAR_ENTRIES = [
    "AndroidManifest.xml",
    "R.txt",
    "res/font/coldfront_jetbrains_mono_regular.ttf",
    "res/raw/coldfront_jetbrains_mono_ofl.txt",
]


def write_zip(path, entries):
    with zipfile.ZipFile(path, "w") as archive:
        for name, data in entries.items():
            archive.writestr(name, data)
    return path


def write_aar(path, *, entries=AAR_ENTRIES, classes=CLASSES, with_classes_jar=True):
    contents = {name: b"x" for name in entries}
    if with_classes_jar:
        buffer = io.BytesIO()
        with zipfile.ZipFile(buffer, "w") as jar:
            for name in classes:
                jar.writestr(name, b"\xca\xfe\xba\xbe")
        contents["classes.jar"] = buffer.getvalue()
    return write_zip(path, contents)


SOURCES = [
    "com/derekwinters/coldfront/ui/ColdfrontTheme.kt",
    "com/derekwinters/coldfront/ui/Buttons.kt",
]


def write_sources(path, entries=SOURCES):
    return write_zip(path, {name: b"package com.derekwinters.coldfront.ui" for name in entries})


class TempDirTestCase(unittest.TestCase):
    def setUp(self):
        self._tmp = tempfile.TemporaryDirectory()
        self.tmp = Path(self._tmp.name)

    def tearDown(self):
        self._tmp.cleanup()


class TestThePom(unittest.TestCase):
    """PUB-001, PUB-003, PUB-004"""

    def assertProblem(self, problems, *fragments):
        joined = "\n".join(problems)
        for fragment in fragments:
            self.assertIn(fragment, joined)

    def test_a_correct_pom_passes(self):
        self.assertEqual(pom_problems(pom(), VERSION, VERSIONS), [])

    def test_the_coordinates_are_required(self):
        self.assertProblem(pom_problems(pom(group="com.example"), VERSION, VERSIONS), "groupId", "com.example")
        self.assertProblem(pom_problems(pom(artifact="ui"), VERSION, VERSIONS), "artifactId")
        self.assertProblem(pom_problems(pom(version="0.0.0"), VERSION, VERSIONS), "version", "0.0.0")
        self.assertProblem(pom_problems(pom(packaging="jar"), VERSION, VERSIONS), "packaging", "jar")

    def test_the_name_description_and_url_are_required(self):
        self.assertProblem(pom_problems(pom(name=""), VERSION, VERSIONS), "name")
        self.assertProblem(pom_problems(pom(description=""), VERSION, VERSIONS), "description")
        self.assertProblem(pom_problems(pom(url="https://example.com"), VERSION, VERSIONS), "url")

    def test_the_mit_licence_is_required(self):
        self.assertProblem(pom_problems(pom(licence=None), VERSION, VERSIONS), "licen")
        self.assertProblem(
            pom_problems(pom(licence=("Apache-2.0", "https://www.apache.org/licenses/LICENSE-2.0")), VERSION, VERSIONS),
            "Apache-2.0",
        )

    def test_the_developer_is_required(self):
        self.assertProblem(pom_problems(pom(developer=None), VERSION, VERSIONS), "developer")
        self.assertProblem(pom_problems(pom(developer=("someone", "Someone")), VERSION, VERSIONS), "someone")

    def test_the_scm_is_required(self):
        self.assertProblem(pom_problems(pom(scm=None), VERSION, VERSIONS), "scm")
        self.assertProblem(
            pom_problems(pom(scm=("https://github.com/x.git", "scm:git:ssh://x", REPO_URL)), VERSION, VERSIONS),
            "connection",
        )
        self.assertProblem(
            pom_problems(pom(scm=("scm:git:https://x", "git@x", REPO_URL)), VERSION, VERSIONS),
            "developerConnection",
        )
        self.assertProblem(
            pom_problems(pom(scm=("scm:git:https://x", "scm:git:ssh://x", "https://example.com")), VERSION, VERSIONS),
            "scm url",
        )

    def test_material3_at_compile_scope_is_refused(self):
        problems = pom_problems(pom(compile=COMPILE + RUNTIME, runtime=[]), VERSION, VERSIONS)
        self.assertProblem(problems, "androidx.compose.material3:material3", "compile")

    def test_an_api_dependency_at_runtime_scope_is_refused(self):
        problems = pom_problems(pom(compile=COMPILE[1:], runtime=RUNTIME + COMPILE[:1]), VERSION, VERSIONS)
        self.assertProblem(problems, "androidx.compose.runtime:runtime", "runtime")

    def test_a_missing_dependency_is_refused(self):
        problems = pom_problems(pom(compile=COMPILE[:-2] + COMPILE[-1:]), VERSION, VERSIONS)
        self.assertProblem(problems, "missing", "androidx.compose.foundation:foundation")

    def test_a_test_dependency_is_refused(self):
        problems = pom_problems(
            pom(extra_dependencies=[("junit", "junit", "4.13.2", "test")]), VERSION, VERSIONS
        )
        self.assertProblem(problems, "unexpected", "junit:junit")

    def test_the_kotlin_standard_library_is_the_floor_version(self):
        newer = [d if d[1] != "kotlin-stdlib" else (d[0], d[1], "2.3.0") for d in COMPILE]
        self.assertProblem(pom_problems(pom(compile=newer), VERSION, VERSIONS), "kotlin-stdlib", "2.3.0", "2.0.21")

    def test_the_compose_bom_is_imported_at_the_built_version(self):
        self.assertProblem(pom_problems(pom(bom_version=None), VERSION, VERSIONS), "compose-bom")
        self.assertProblem(pom_problems(pom(bom_version="2025.01.00"), VERSION, VERSIONS), "2025.01.00", "2024.12.01")

    def test_a_pom_that_is_not_xml_is_refused(self):
        self.assertProblem(pom_problems("not xml", VERSION, VERSIONS), "POM", "XML")


class TestTheModuleMetadata(unittest.TestCase):
    """PUB-001, PUB-005"""

    def problems(self, document):
        return "\n".join(module_problems(json.dumps(document), VERSION, VERSIONS))

    def test_correct_metadata_passes(self):
        self.assertEqual(module_problems(json.dumps(module()), VERSION, VERSIONS), [])

    def test_the_component_coordinates_are_required(self):
        document = module()
        document["component"]["version"] = "0.0.0"
        self.assertIn("0.0.0", self.problems(document))
        document = module()
        document["component"]["group"] = "com.example"
        self.assertIn("com.example", self.problems(document))

    def test_material3_in_the_api_variant_is_refused(self):
        document = module()
        variant(document, "java-api")["dependencies"].append(
            module_dependency("androidx.compose.material3", "material3")
        )
        problems = self.problems(document)
        self.assertIn("java-api", problems)
        self.assertIn("androidx.compose.material3:material3", problems)

    def test_material3_missing_from_the_runtime_variant_is_refused(self):
        document = module()
        runtime = variant(document, "java-runtime")
        runtime["dependencies"] = [d for d in runtime["dependencies"] if d["module"] != "material3"]
        problems = self.problems(document)
        self.assertIn("java-runtime", problems)
        self.assertIn("material3", problems)

    def test_the_bom_must_be_a_platform_at_the_built_version(self):
        document = module()
        api = variant(document, "java-api")
        api["dependencies"] = [d for d in api["dependencies"] if d["module"] != "compose-bom"]
        self.assertIn("compose-bom", self.problems(document))
        document = module()
        variant(document, "java-runtime")["dependencies"][0]["version"] = {"requires": "2025.01.00"}
        self.assertIn("2025.01.00", self.problems(document))

    def test_a_missing_variant_is_refused(self):
        document = module()
        document["variants"] = [v for v in document["variants"] if v["attributes"]["org.gradle.usage"] != "java-api"
                                or v["attributes"]["org.gradle.category"] != "library"]
        self.assertIn("no java-api library variant", self.problems(document))

    def test_a_variant_with_no_dependencies_is_refused(self):
        document = module()
        del variant(document, "java-runtime")["dependencies"]
        self.assertIn("missing", self.problems(document))

    def test_metadata_that_is_not_json_is_refused(self):
        self.assertIn("JSON", "\n".join(module_problems("{", VERSION, VERSIONS)))


class TestTheAar(TempDirTestCase):
    """PUB-006"""

    def test_a_correct_aar_passes(self):
        self.assertEqual(aar_problems(write_aar(self.tmp / "a.aar")), [])

    def test_each_required_entry_is_required(self):
        for missing in AAR_ENTRIES:
            entries = [e for e in AAR_ENTRIES if e != missing]
            problems = "\n".join(aar_problems(write_aar(self.tmp / "a.aar", entries=entries)))
            self.assertIn(missing, problems)

    def test_the_classes_jar_is_required(self):
        problems = "\n".join(aar_problems(write_aar(self.tmp / "a.aar", with_classes_jar=False)))
        self.assertIn("classes.jar", problems)

    def test_the_library_classes_are_required(self):
        for missing in CLASSES[:4]:
            classes = [c for c in CLASSES if c != missing]
            problems = "\n".join(aar_problems(write_aar(self.tmp / "a.aar", classes=classes)))
            self.assertIn(missing, problems)

    def test_a_test_class_is_refused(self):
        for test_class in (
            "com/derekwinters/coldfront/ui/ButtonsTest.class",
            "com/derekwinters/coldfront/ui/ButtonsTest$1.class",
            "com/derekwinters/coldfront/ui/ControlTestSupportKt.class",
        ):
            problems = "\n".join(aar_problems(write_aar(self.tmp / "a.aar", classes=CLASSES + [test_class])))
            self.assertIn(test_class, problems)

    def test_a_file_that_is_not_a_zip_is_refused(self):
        path = self.tmp / "a.aar"
        path.write_bytes(b"not a zip")
        self.assertIn("not a zip", "\n".join(aar_problems(path)))


class TestTheSourcesJar(TempDirTestCase):
    """PUB-007"""

    def test_a_correct_sources_jar_passes(self):
        self.assertEqual(sources_problems(write_sources(self.tmp / "s.jar")), [])

    def test_the_kotlin_sources_are_required(self):
        problems = "\n".join(sources_problems(write_sources(self.tmp / "s.jar", SOURCES[1:])))
        self.assertIn("ColdfrontTheme.kt", problems)

    def test_a_file_that_is_not_a_zip_is_refused(self):
        path = self.tmp / "s.jar"
        path.write_bytes(b"nope")
        self.assertIn("not a zip", "\n".join(sources_problems(path)))


def stage_repository(root, version=VERSION, *, skip=(), extra=()):
    """A Maven repository as `publishReleasePublicationToStagingRepository` leaves it."""
    directory = root / "com" / "derekwinters" / "coldfront" / "coldfront-ui" / version
    directory.mkdir(parents=True)
    (directory.parent / "maven-metadata.xml").write_text("<metadata/>")
    base = f"coldfront-ui-{version}"
    files = {
        f"{base}.pom": lambda p: p.write_text(pom(version=version)),
        f"{base}.module": lambda p: p.write_text(json.dumps(module() | {"component": module()["component"] | {"version": version}})),
        f"{base}.aar": lambda p: write_aar(p),
        f"{base}-sources.jar": lambda p: write_sources(p),
    }
    for name, write in files.items():
        if name in skip:
            continue
        write(directory / name)
        for checksum in ("md5", "sha1", "sha256", "sha512"):
            (directory / f"{name}.{checksum}").write_text("0")
    for name in extra:
        (directory / name).write_bytes(b"x")
    return directory


class TestTheMavenRepository(TempDirTestCase):
    """PUB-001, PUB-002"""

    def test_a_correct_publication_passes(self):
        stage_repository(self.tmp)
        self.assertEqual(maven_problems(self.tmp, VERSION, VERSIONS), [])

    def test_the_version_directory_is_required(self):
        stage_repository(self.tmp, "0.0.0")
        problems = "\n".join(maven_problems(self.tmp, VERSION, VERSIONS))
        self.assertIn("com/derekwinters/coldfront/coldfront-ui/0.1.0", problems)

    def test_each_artifact_is_required(self):
        for missing in ("pom", "module", "aar"):
            with self.subTest(missing=missing), tempfile.TemporaryDirectory() as tmp:
                stage_repository(Path(tmp), skip=(f"coldfront-ui-{VERSION}.{missing}",))
                self.assertIn(f"coldfront-ui-{VERSION}.{missing}", "\n".join(maven_problems(Path(tmp), VERSION, VERSIONS)))
        stage_repository(self.tmp, skip=(f"coldfront-ui-{VERSION}-sources.jar",))
        self.assertIn("-sources.jar", "\n".join(maven_problems(self.tmp, VERSION, VERSIONS)))

    def test_an_extra_artifact_is_refused(self):
        stage_repository(self.tmp, extra=(f"coldfront-ui-{VERSION}-debug.aar",))
        self.assertIn("-debug.aar", "\n".join(maven_problems(self.tmp, VERSION, VERSIONS)))

    def test_the_contents_of_each_artifact_are_checked(self):
        directory = stage_repository(self.tmp)
        (directory / f"coldfront-ui-{VERSION}.pom").write_text(pom(packaging="jar"))
        write_aar(directory / f"coldfront-ui-{VERSION}.aar", classes=[])
        write_sources(directory / f"coldfront-ui-{VERSION}-sources.jar", [])
        (directory / f"coldfront-ui-{VERSION}.module").write_text("{")
        problems = "\n".join(maven_problems(self.tmp, VERSION, VERSIONS))
        for fragment in ("packaging", "ColdfrontTheme.class", "ColdfrontTheme.kt", "JSON"):
            self.assertIn(fragment, problems)


PACKAGE = {
    "name": "@derekwinters/coldfront-ui",
    "version": VERSION,
    "main": "dist/web/tokens.js",
    "exports": {
        ".": "./dist/web/tokens.js",
        "./tokens.css": "./dist/web/tokens.css",
        "./chores/themes.json": "./dist/web/chores/themes.json",
    },
    "files": ["dist"],
}


def pack(files=None, **overrides):
    """`npm pack --json` output for one tarball."""
    if files is None:
        files = [
            "LICENSE",
            "README.md",
            "package.json",
            "dist/web/tokens.js",
            "dist/web/tokens.css",
            "dist/web/chores/themes.json",
            "dist/web/chores/tokens.js",
        ]
    entry = {
        "id": f"@derekwinters/coldfront-ui@{VERSION}",
        "name": "@derekwinters/coldfront-ui",
        "version": VERSION,
        "filename": f"derekwinters-coldfront-ui-{VERSION}.tgz",
        "files": [{"path": f, "size": 1, "mode": 420} for f in files],
    }
    entry.update(overrides)
    return [entry]


class TestTheTarball(unittest.TestCase):
    """PUB-010, PUB-011, PUB-013"""

    def problems(self, packed, package=PACKAGE, version=VERSION):
        return "\n".join(tarball_problems(packed, package, version))

    def test_a_correct_tarball_passes(self):
        self.assertEqual(tarball_problems(pack(), PACKAGE, VERSION), [])

    def test_exactly_one_tarball_is_expected(self):
        self.assertIn("one tarball", self.problems(pack() + pack()))
        self.assertIn("one tarball", self.problems([]))

    def test_the_name_version_and_filename_are_checked(self):
        self.assertIn("@derekwinters/design-tokens", self.problems(pack(name="@derekwinters/design-tokens")))
        self.assertIn("0.0.0", self.problems(pack(version="0.0.0")))
        self.assertIn("coldfront-ui.tgz", self.problems(pack(filename="coldfront-ui.tgz")))

    def test_the_version_must_be_the_release_version(self):
        self.assertIn("0.2.0", self.problems(pack(), version="0.2.0"))

    def test_every_exported_file_is_required(self):
        for missing in ("dist/web/tokens.css", "dist/web/chores/themes.json", "dist/web/tokens.js"):
            files = [f["path"] for f in pack()[0]["files"] if f["path"] != missing]
            self.assertIn(missing, self.problems(pack(files)))

    def test_the_package_json_readme_and_licence_are_required(self):
        for missing in ("LICENSE", "README.md", "package.json"):
            files = [f["path"] for f in pack()[0]["files"] if f["path"] != missing]
            self.assertIn(missing, self.problems(pack(files)))

    def test_a_file_outside_dist_is_refused(self):
        files = [f["path"] for f in pack()[0]["files"]] + ["tokens/shared/spacing.json", "src/build.js"]
        problems = self.problems(pack(files))
        self.assertIn("tokens/shared/spacing.json", problems)
        self.assertIn("src/build.js", problems)

    def test_engines_are_refused_because_npm_checks_them_in_every_consumer(self):
        """PUB-013"""
        problems = self.problems(pack(), package={**PACKAGE, "engines": {"node": ">=22"}})
        self.assertIn("engines", problems)

    def test_an_install_lifecycle_script_is_refused(self):
        """PUB-013"""
        for script in ("preinstall", "install", "postinstall"):
            package = {**PACKAGE, "scripts": {"build": "node build.js", script: "node build.js"}}
            self.assertIn(script, self.problems(pack(), package=package))

    def test_the_build_floor_as_dev_engines_and_build_scripts_pass(self):
        """PUB-013: devEngines and the repository's own scripts are not checked in a consumer."""
        package = {
            **PACKAGE,
            "devEngines": {"runtime": {"name": "node", "version": ">=22", "onFail": "error"}},
            "scripts": {"build": "node build.js", "test": "vitest run --coverage", "prepack": "npm run build"},
        }
        self.assertEqual(tarball_problems(pack(), package, VERSION), [])


class TestBuildVersions(unittest.TestCase):
    """PUB-004: the expected versions come from the version catalogue."""

    def test_reads_the_compose_bom_and_kotlin_versions(self):
        text = '[versions]\nagp = "8.7.3"\nkotlin = "2.0.21"\ncomposeBom = "2024.12.01"\n'
        self.assertEqual(build_versions(text), {"composeBom": "2024.12.01", "kotlin": "2.0.21"})

    def test_the_repository_catalogue_is_readable(self):
        catalogue = Path(__file__).resolve().parents[3] / "gradle" / "libs.versions.toml"
        versions = build_versions(catalogue.read_text(encoding="utf-8"))
        self.assertEqual(set(versions), {"composeBom", "kotlin"})


class TestTheCommandLine(TempDirTestCase):
    """PUB-031"""

    def run_main(self, argv):
        out, err = io.StringIO(), io.StringIO()
        with contextlib.redirect_stdout(out), contextlib.redirect_stderr(err):
            code = main(["check_publication.py", *argv], root=self.root)
        return code, out.getvalue(), err.getvalue()

    def setUp(self):
        super().setUp()
        self.root = self.tmp / "checkout"
        (self.root / "gradle").mkdir(parents=True)
        (self.root / "gradle" / "libs.versions.toml").write_text(
            '[versions]\nkotlin = "2.0.21"\ncomposeBom = "2024.12.01"\n'
        )

    def test_a_correct_maven_publication_prints_ok(self):
        stage_repository(self.tmp / "repo")
        code, out, err = self.run_main(["maven", str(self.tmp / "repo"), VERSION])
        self.assertEqual((code, err), (0, ""))
        self.assertIn("OK", out)
        self.assertIn(f"com.derekwinters.coldfront:coldfront-ui:{VERSION}", out)

    def test_a_broken_maven_publication_exits_1_listing_every_problem(self):
        directory = stage_repository(self.tmp / "repo")
        (directory / f"coldfront-ui-{VERSION}.pom").write_text(pom(packaging="jar", url="https://x"))
        code, out, err = self.run_main(["maven", str(self.tmp / "repo"), VERSION])
        self.assertEqual((code, out), (1, ""))
        self.assertIn("packaging", err)
        self.assertIn("url", err)

    def test_a_correct_tarball_prints_ok(self):
        (self.tmp / "pack.json").write_text(json.dumps(pack()))
        (self.tmp / "package.json").write_text(json.dumps(PACKAGE))
        code, out, err = self.run_main(["npm", str(self.tmp / "pack.json"), str(self.tmp / "package.json"), VERSION])
        self.assertEqual((code, err), (0, ""))
        self.assertIn(f"derekwinters-coldfront-ui-{VERSION}.tgz", out)

    def test_a_broken_tarball_exits_1(self):
        (self.tmp / "pack.json").write_text(json.dumps(pack(version="0.0.0")))
        (self.tmp / "package.json").write_text(json.dumps(PACKAGE))
        code, out, err = self.run_main(["npm", str(self.tmp / "pack.json"), str(self.tmp / "package.json"), VERSION])
        self.assertEqual((code, out), (1, ""))
        self.assertIn("0.0.0", err)

    def test_any_other_command_line_exits_2_with_usage(self):
        for argv in ([], ["maven"], ["maven", "repo"], ["npm", "a", "b"], ["pypi", "a", "b"], ["maven", "a", "b", "c"]):
            code, out, err = self.run_main(argv)
            self.assertEqual((code, out), (2, ""), argv)
            self.assertIn("usage", err)


if __name__ == "__main__":
    unittest.main()
