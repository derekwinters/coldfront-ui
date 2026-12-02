#!/usr/bin/env python3
"""Check the artifacts a release publishes (docs/spec/publishing.md).

The pull-request dry run and the release both run this on the real staged Maven
publication and the real `npm pack` output, so a publication that would ship
the wrong coordinates, leak Material 3 into the API, drop the font or carry the
wrong files fails before anything is published.

Usage:
  check_publication.py maven <repository> <version>
      <repository> is the Maven repository the publication was staged into.
  check_publication.py npm <pack.json> <package.json> <version>
      <pack.json> is the output of `npm pack --json`.

Exits 0 and prints OK when every check passes, 1 listing every failed check on
stderr, 2 with a usage line for any other command line.
"""

from __future__ import annotations

import io
import json
import sys
import tomllib
import xml.etree.ElementTree as ElementTree
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]

GROUP = "com.derekwinters.coldfront"
ARTIFACT = "coldfront-ui"
REPO_URL = "https://github.com/derekwinters/coldfront-ui"
LICENCE = ("MIT License", "https://opensource.org/licenses/MIT")
DEVELOPER = ("derekwinters", "Derek Winters")

BOM = ("androidx.compose", "compose-bom")
KOTLIN_STDLIB = ("org.jetbrains.kotlin", "kotlin-stdlib")
# PUB-004: the library's API (compile scope) and its implementation-only dependencies (runtime).
API_DEPENDENCIES = {
    ("androidx.compose.runtime", "runtime"),
    ("androidx.compose.ui", "ui-unit"),
    ("androidx.compose.ui", "ui-graphics"),
    ("androidx.compose.ui", "ui-text"),
    ("androidx.compose.foundation", "foundation"),
    KOTLIN_STDLIB,
}
RUNTIME_DEPENDENCIES = {("androidx.compose.material3", "material3")}

# PUB-006, PUB-007
PACKAGE_PATH = "com/derekwinters/coldfront/ui/"
AAR_ENTRIES = (
    "AndroidManifest.xml",
    "R.txt",
    "classes.jar",
    "res/font/coldfront_jetbrains_mono_regular.ttf",
    "res/raw/coldfront_jetbrains_mono_ofl.txt",
)
REQUIRED_CLASSES = tuple(
    PACKAGE_PATH + name
    for name in ("ColdfrontTheme.class", "ColdfrontAccent.class", "ButtonsKt.class", "ProgressRingKt.class")
)
REQUIRED_SOURCES = (PACKAGE_PATH + "ColdfrontTheme.kt", PACKAGE_PATH + "Buttons.kt")

NPM_NAME = "@derekwinters/coldfront-ui"
NPM_ALWAYS = {"package.json", "README.md", "LICENSE"}
# PUB-013: what npm checks or runs in the app that installs the package.
NPM_INSTALL_SCRIPTS = ("preinstall", "install", "postinstall")

POM_NS = {"m": "http://maven.apache.org/POM/4.0.0"}

USAGE = (
    "usage: check_publication.py maven <repository> <version>\n"
    "       check_publication.py npm <pack.json> <package.json> <version>"
)


def coordinate(pair: tuple[str, str]) -> str:
    return f"{pair[0]}:{pair[1]}"


def build_versions(toml_text: str) -> dict[str, str]:
    """The versions the published metadata must carry, from gradle/libs.versions.toml."""
    versions = tomllib.loads(toml_text)["versions"]
    return {"composeBom": versions["composeBom"], "kotlin": versions["kotlin"]}


def _text(element, path: str) -> str:
    found = element.find(path, POM_NS)
    return (found.text or "").strip() if found is not None else ""


def _expect(problems: list[str], what: str, actual: str, expected: str) -> None:
    if actual != expected:
        problems.append(f"POM: {what} is {actual!r}, expected {expected!r}")


def _dependency_problems(dependencies: dict, versions: dict[str, str], where: str, problems: list[str]) -> None:
    for pair, expected_scope in sorted(
        [(p, "compile") for p in API_DEPENDENCIES] + [(p, "runtime") for p in RUNTIME_DEPENDENCIES]
    ):
        if pair not in dependencies:
            problems.append(f"{where}: missing dependency {coordinate(pair)} ({expected_scope})")
        elif dependencies[pair][0] != expected_scope:
            problems.append(
                f"{where}: {coordinate(pair)} is at {dependencies[pair][0]} scope, expected {expected_scope}"
            )
    for pair in sorted(set(dependencies) - API_DEPENDENCIES - RUNTIME_DEPENDENCIES):
        problems.append(f"{where}: unexpected dependency {coordinate(pair)} ({dependencies[pair][0]})")
    stdlib = dependencies.get(KOTLIN_STDLIB)
    if stdlib and stdlib[1] != versions["kotlin"]:
        problems.append(
            f"{where}: {coordinate(KOTLIN_STDLIB)} is {stdlib[1]}, expected {versions['kotlin']}, "
            "the consumers' floor"
        )


def pom_problems(text: str, version: str, versions: dict[str, str]) -> list[str]:
    """PUB-001, PUB-003, PUB-004"""
    try:
        project = ElementTree.fromstring(text)
    except ElementTree.ParseError as error:
        return [f"POM: not valid XML ({error})"]

    problems: list[str] = []
    _expect(problems, "groupId", _text(project, "m:groupId"), GROUP)
    _expect(problems, "artifactId", _text(project, "m:artifactId"), ARTIFACT)
    _expect(problems, "version", _text(project, "m:version"), version)
    _expect(problems, "packaging", _text(project, "m:packaging"), "aar")
    for field in ("name", "description"):
        if not _text(project, f"m:{field}"):
            problems.append(f"POM: no {field}")
    _expect(problems, "url", _text(project, "m:url"), REPO_URL)

    licences = project.findall("m:licenses/m:license", POM_NS)
    if not licences:
        problems.append("POM: no licence")
    for licence in licences:
        actual = (_text(licence, "m:name"), _text(licence, "m:url"))
        if actual != LICENCE:
            problems.append(f"POM: licence {actual[0]!r} ({actual[1]}), expected {LICENCE[0]!r} ({LICENCE[1]})")

    developers = [(_text(d, "m:id"), _text(d, "m:name")) for d in project.findall("m:developers/m:developer", POM_NS)]
    if developers != [DEVELOPER]:
        problems.append(f"POM: developer is {developers}, expected {[DEVELOPER]}")

    scm = project.find("m:scm", POM_NS)
    if scm is None:
        problems.append("POM: no scm")
    else:
        for field in ("connection", "developerConnection"):
            if not _text(scm, f"m:{field}").startswith("scm:git:"):
                problems.append(f"POM: scm {field} {_text(scm, f'm:{field}')!r} is not an scm:git: URL")
        _expect(problems, "scm url", _text(scm, "m:url"), REPO_URL)

    dependencies = {
        (_text(d, "m:groupId"), _text(d, "m:artifactId")): (_text(d, "m:scope") or "compile", _text(d, "m:version"))
        for d in project.findall("m:dependencies/m:dependency", POM_NS)
    }
    _dependency_problems(dependencies, versions, "POM", problems)

    managed = {
        (_text(d, "m:groupId"), _text(d, "m:artifactId")): (_text(d, "m:version"), _text(d, "m:type"), _text(d, "m:scope"))
        for d in project.findall("m:dependencyManagement/m:dependencies/m:dependency", POM_NS)
    }
    expected_bom = (versions["composeBom"], "pom", "import")
    if managed.get(BOM) != expected_bom:
        problems.append(
            f"POM: {coordinate(BOM)} is imported as {managed.get(BOM)}, expected {expected_bom} "
            "in dependencyManagement"
        )
    return problems


def module_problems(text: str, version: str, versions: dict[str, str]) -> list[str]:
    """PUB-001, PUB-005"""
    try:
        document = json.loads(text)
    except json.JSONDecodeError as error:
        return [f"module: not valid JSON ({error})"]

    problems: list[str] = []
    component = document.get("component", {})
    actual = (component.get("group"), component.get("module"), component.get("version"))
    if actual != (GROUP, ARTIFACT, version):
        problems.append(f"module: component is {actual}, expected {(GROUP, ARTIFACT, version)}")

    expected = {
        "java-api": API_DEPENDENCIES,
        "java-runtime": API_DEPENDENCIES | RUNTIME_DEPENDENCIES,
    }
    for usage, wanted in expected.items():
        variants = [
            v
            for v in document.get("variants", [])
            if v.get("attributes", {}).get("org.gradle.category") == "library"
            and v.get("attributes", {}).get("org.gradle.usage") == usage
        ]
        if not variants:
            problems.append(f"module: no {usage} library variant")
            continue
        dependencies = variants[0].get("dependencies", [])
        platforms = {
            (d["group"], d["module"]): d.get("version", {}).get("requires")
            for d in dependencies
            if d.get("attributes", {}).get("org.gradle.category") == "platform"
        }
        if platforms.get(BOM) != versions["composeBom"]:
            problems.append(
                f"module: {usage} has platform {coordinate(BOM)} at {platforms.get(BOM)}, "
                f"expected {versions['composeBom']}"
            )
        libraries = {
            (d["group"], d["module"])
            for d in dependencies
            if d.get("attributes", {}).get("org.gradle.category") != "platform"
        }
        for pair in sorted(wanted - libraries):
            problems.append(f"module: {usage} is missing {coordinate(pair)}")
        for pair in sorted(libraries - wanted):
            problems.append(f"module: {usage} must not depend on {coordinate(pair)}")
    return problems


def _zip_names(path: Path, label: str) -> tuple[zipfile.ZipFile | None, list[str]]:
    try:
        archive = zipfile.ZipFile(path)
    except zipfile.BadZipFile:
        return None, [f"{label}: {path.name} is not a zip archive"]
    return archive, []


def _is_test_class(name: str) -> bool:
    simple = name.rsplit("/", 1)[-1].split("$", 1)[0].removesuffix(".class")
    return name.endswith(".class") and (simple.endswith("Test") or "TestSupport" in simple)


def aar_problems(path: Path) -> list[str]:
    """PUB-006"""
    archive, problems = _zip_names(path, "AAR")
    if archive is None:
        return problems
    with archive:
        names = set(archive.namelist())
        problems += [f"AAR: missing {entry}" for entry in AAR_ENTRIES if entry not in names]
        if "classes.jar" not in names:
            return problems
        with zipfile.ZipFile(io.BytesIO(archive.read("classes.jar"))) as classes:
            class_names = set(classes.namelist())
    problems += [f"AAR: classes.jar is missing {name}" for name in REQUIRED_CLASSES if name not in class_names]
    problems += [f"AAR: classes.jar holds the test class {name}" for name in sorted(class_names) if _is_test_class(name)]
    return problems


def sources_problems(path: Path) -> list[str]:
    """PUB-007"""
    archive, problems = _zip_names(path, "sources jar")
    if archive is None:
        return problems
    with archive:
        names = set(archive.namelist())
    return [f"sources jar: missing {name}" for name in REQUIRED_SOURCES if name not in names]


def maven_problems(repository: Path, version: str, versions: dict[str, str]) -> list[str]:
    """PUB-001, PUB-002: the staged publication, every artifact in it and nothing else."""
    relative = f"{GROUP.replace('.', '/')}/{ARTIFACT}/{version}"
    directory = repository / relative
    if not directory.is_dir():
        return [f"Maven: no publication at {relative} in {repository}"]

    base = f"{ARTIFACT}-{version}"
    checks = {
        f"{base}.pom": lambda p: pom_problems(p.read_text(encoding="utf-8"), version, versions),
        f"{base}.module": lambda p: module_problems(p.read_text(encoding="utf-8"), version, versions),
        f"{base}.aar": aar_problems,
        f"{base}-sources.jar": sources_problems,
    }
    problems: list[str] = []
    for name, check in checks.items():
        path = directory / name
        if path.is_file():
            problems += check(path)
        else:
            problems.append(f"Maven: missing {name}")

    checksums = (".md5", ".sha1", ".sha256", ".sha512")
    for path in sorted(directory.iterdir()):
        artifact = path.name
        for suffix in checksums:
            artifact = artifact.removesuffix(suffix)
        if artifact not in checks:
            problems.append(f"Maven: unexpected file {path.name}")
    return problems


def tarball_problems(packed: list, package: dict, version: str) -> list[str]:
    """PUB-010, PUB-011, PUB-013: `npm pack --json` output against package.json and the release version."""
    if len(packed) != 1:
        return [f"npm: expected one tarball, `npm pack` made {len(packed)}"]
    tarball = packed[0]
    problems: list[str] = []
    expected = {
        "name": NPM_NAME,
        "version": version,
        "filename": f"{NPM_NAME.lstrip('@').replace('/', '-')}-{version}.tgz",
    }
    for field, wanted in expected.items():
        if tarball.get(field) != wanted:
            problems.append(f"npm: {field} is {tarball.get(field)!r}, expected {wanted!r}")

    files = {entry["path"] for entry in tarball.get("files", [])}
    required = set(NPM_ALWAYS) | {package["main"]} | {t.removeprefix("./") for t in package["exports"].values()}
    problems += [f"npm: the tarball is missing {path}" for path in sorted(required - files)]
    problems += [
        f"npm: the tarball holds {path}, outside dist/"
        for path in sorted(files)
        if path not in NPM_ALWAYS and not path.startswith("dist/")
    ]
    if "engines" in package:
        problems.append(
            f"npm: package.json declares engines {package['engines']!r}, which npm checks in every app "
            "that installs it; the build's Node floor belongs in devEngines"
        )
    scripts = package.get("scripts", {})
    problems += [
        f"npm: package.json has a {script} script, which runs in every app that installs it"
        for script in NPM_INSTALL_SCRIPTS
        if script in scripts
    ]
    return problems


def main(argv: list[str], root: Path = ROOT) -> int:
    command = argv[1:]
    if len(command) == 3 and command[0] == "maven":
        repository, version = Path(command[1]), command[2]
        versions = build_versions((root / "gradle" / "libs.versions.toml").read_text(encoding="utf-8"))
        problems = maven_problems(repository, version, versions)
        ok = f"OK: {GROUP}:{ARTIFACT}:{version}"
    elif len(command) == 4 and command[0] == "npm":
        packed = json.loads(Path(command[1]).read_text(encoding="utf-8"))
        package = json.loads(Path(command[2]).read_text(encoding="utf-8"))
        version = command[3]
        problems = tarball_problems(packed, package, version)
        ok = f"OK: {packed[0]['filename']}" if not problems else ""
    else:
        print(USAGE, file=sys.stderr)
        return 2

    if problems:
        for problem in problems:
            print(problem, file=sys.stderr)
        return 1
    print(ok)
    return 0


if __name__ == "__main__":
    raise SystemExit(main(sys.argv))
