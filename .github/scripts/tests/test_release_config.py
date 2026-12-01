"""The pre-1.0 release policy in the release-please config (docs/spec/repository.md §2).

Decision 5 in #1: the library starts at 0.x. release-please releases a package
with no prior release (manifest still at 0.0.0) at 1.0.0 unless the package
sets `initial-version`, and after that a breaking change would jump to 1.0.0
unless `bump-minor-pre-major` holds it at a minor bump. These tests read the
committed config and manifest, so a change that would ship 1.0.0 fails here.
"""

import json
import unittest
from pathlib import Path

RELEASE_PLEASE = Path(__file__).resolve().parents[2] / "release-please"


def load(name):
    return json.loads((RELEASE_PLEASE / name).read_text(encoding="utf-8"))


class TestThePreOnePointZeroPolicy(unittest.TestCase):
    """REPO-005"""

    def setUp(self):
        self.manifest = load("manifest.json")
        self.package = load("config.json")["packages"]["."]

    def test_the_first_release_is_0_1_0(self):
        self.assertEqual(self.package.get("initial-version"), "0.1.0")

    def test_a_breaking_change_before_1_0_bumps_the_minor(self):
        self.assertIs(self.package.get("bump-minor-pre-major"), True)

    def test_a_feature_before_1_0_bumps_the_minor_not_the_patch(self):
        self.assertIs(self.package.get("bump-patch-for-minor-pre-major"), False)

    def test_the_manifest_holds_the_one_root_package(self):
        self.assertEqual(list(self.manifest), ["."])

    def test_the_manifest_stays_below_1_0(self):
        # 0.0.0 is release-please's "never released", so initial-version
        # applies; after the first release the manifest carries the real 0.x.
        version = self.manifest["."]
        self.assertEqual(version.split(".")[0], "0", f"{version} is past the pre-1.0 policy")

    def test_the_web_package_version_follows_the_release(self):
        self.assertIn(
            {"type": "json", "path": "package.json", "jsonpath": "$.version"},
            self.package.get("extra-files", []),
        )


if __name__ == "__main__":
    unittest.main()
