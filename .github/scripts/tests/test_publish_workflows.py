"""The publishing workflows (docs/spec/publishing.md §3 and §4).

These read the committed workflow files. They hold the shape a correct
release depends on and that no pull-request run can exercise: that publishing
is chained from release-please's own output (a release made with
GITHUB_TOKEN triggers no other workflow), that only the release run holds a
write token, that the version is checked against the tag first, and that
every publish step comes after the checks on the same artifacts.
"""

import re
import unittest
from pathlib import Path

import yaml

WORKFLOWS = Path(__file__).resolve().parents[2] / "workflows"
SHA_PIN = re.compile(r"^[^@\s]+@[0-9a-f]{40}$")
DRY_RUN_GUARD = "inputs.tag != ''"


def load(name):
    document = yaml.safe_load((WORKFLOWS / name).read_text(encoding="utf-8"))
    # YAML 1.1 reads the bare key `on` as the boolean true.
    document["on"] = document.pop(True, document.get("on"))
    return document


def steps_of(job):
    return job["steps"]


def step_named(job, name):
    matches = [s for s in steps_of(job) if s.get("name") == name]
    if len(matches) != 1:
        raise AssertionError(f"expected one step named {name!r}, found {len(matches)}")
    return matches[0]


def index_of(job, name):
    return steps_of(job).index(step_named(job, name))


def all_uses(document):
    for job in document["jobs"].values():
        if "uses" in job:
            yield job["uses"]
        for step in job.get("steps", []):
            if "uses" in step:
                yield step["uses"]


class PublishWorkflowTestCase(unittest.TestCase):
    def setUp(self):
        self.publish = load("publish.yml")


class TestTheReusableWorkflow(PublishWorkflowTestCase):
    """PUB-020, PUB-030: one workflow serves the dry run and the release."""

    def test_it_is_called_with_an_optional_tag(self):
        tag = self.publish["on"]["workflow_call"]["inputs"]["tag"]
        self.assertEqual(tag["type"], "string")
        self.assertIs(tag.get("required", False), False)
        self.assertEqual(tag.get("default", ""), "")

    def test_it_is_only_called(self):
        self.assertEqual(set(self.publish["on"]), {"workflow_call"})

    def test_it_grants_itself_no_permissions(self):
        # The caller decides: read-only for a pull request, write for a release.
        self.assertNotIn("permissions", self.publish)
        for name, job in self.publish["jobs"].items():
            self.assertNotIn("permissions", job, name)

    def test_every_job_checks_out_the_tag(self):
        for name, job in self.publish["jobs"].items():
            checkout = steps_of(job)[0]
            self.assertTrue(checkout["uses"].startswith("actions/checkout@"), name)
            self.assertEqual(checkout["with"]["ref"], "${{ inputs.tag }}", name)

    def test_every_action_is_pinned_to_a_commit(self):
        uses = list(all_uses(self.publish))
        self.assertTrue(uses)
        for use in uses:
            self.assertRegex(use, SHA_PIN)


class TestTheMavenJob(PublishWorkflowTestCase):
    """PUB-021, PUB-022, PUB-024"""

    def setUp(self):
        super().setUp()
        self.job = self.publish["jobs"]["maven"]

    def test_the_version_is_checked_against_the_tag_first(self):
        step = step_named(self.job, "Require version.txt to match the tag")
        self.assertEqual(step["if"], DRY_RUN_GUARD)
        self.assertIn("version.txt", step["run"])
        self.assertLess(index_of(self.job, "Require version.txt to match the tag"),
                        index_of(self.job, "Stage the Maven publication"))

    def test_the_publication_is_staged_then_checked(self):
        stage = step_named(self.job, "Stage the Maven publication")
        self.assertIn(":coldfront-ui:publishReleasePublicationToStagingRepository", stage["run"])
        check = step_named(self.job, "Check the Maven publication")
        self.assertIn(".github/scripts/check_publication.py maven coldfront-ui/build/staging-repo", check["run"])
        self.assertIn("version.txt", check["run"])
        self.assertLess(index_of(self.job, "Stage the Maven publication"),
                        index_of(self.job, "Check the Maven publication"))

    def test_it_publishes_to_github_packages_only_on_a_release_after_the_checks(self):
        publish = step_named(self.job, "Publish to GitHub Packages")
        self.assertEqual(publish["if"], DRY_RUN_GUARD)
        self.assertIn(":coldfront-ui:publishReleasePublicationToGitHubPackagesRepository", publish["run"])
        self.assertEqual(publish["env"]["ORG_GRADLE_PROJECT_GitHubPackagesUsername"], "${{ github.actor }}")
        self.assertEqual(publish["env"]["ORG_GRADLE_PROJECT_GitHubPackagesPassword"], "${{ github.token }}")
        self.assertEqual(index_of(self.job, "Publish to GitHub Packages"), len(steps_of(self.job)) - 1)
        self.assertGreater(index_of(self.job, "Publish to GitHub Packages"),
                           index_of(self.job, "Check the Maven publication"))

    def test_no_other_step_publishes(self):
        for step in steps_of(self.job):
            if step.get("name") != "Publish to GitHub Packages":
                self.assertNotIn("GitHubPackages", step.get("run", ""), step.get("name"))


class TestTheNpmJob(PublishWorkflowTestCase):
    """PUB-012, PUB-021, PUB-023, PUB-024"""

    def setUp(self):
        super().setUp()
        self.job = self.publish["jobs"]["npm"]

    def test_the_version_is_checked_against_the_tag_first(self):
        step = step_named(self.job, "Require version.txt to match the tag")
        self.assertEqual(step["if"], DRY_RUN_GUARD)
        self.assertIn("version.txt", step["run"])
        self.assertLess(index_of(self.job, "Require version.txt to match the tag"),
                        index_of(self.job, "Pack the npm tarball"))

    def test_the_tarball_is_packed_then_checked(self):
        packed = step_named(self.job, "Pack the npm tarball")
        self.assertIn("npm pack --json", packed["run"])
        check = step_named(self.job, "Check the npm tarball")
        self.assertIn(".github/scripts/check_publication.py npm", check["run"])
        self.assertIn("version.txt", check["run"])
        self.assertLess(index_of(self.job, "Pack the npm tarball"), index_of(self.job, "Check the npm tarball"))

    def test_it_attaches_the_tarball_to_the_release_only_on_a_release_after_the_checks(self):
        upload = step_named(self.job, "Attach the tarball to the release")
        self.assertEqual(upload["if"], DRY_RUN_GUARD)
        self.assertRegex(upload["run"], r"gh release upload \S+ \S+\.tgz --clobber")
        self.assertEqual(upload["env"]["GH_TOKEN"], "${{ github.token }}")
        self.assertEqual(index_of(self.job, "Attach the tarball to the release"), len(steps_of(self.job)) - 1)

    def test_it_never_publishes_to_a_registry(self):
        for step in steps_of(self.job):
            self.assertNotIn("npm publish", step.get("run", ""), step.get("name"))


class TestTheReleaseRun(unittest.TestCase):
    """PUB-020"""

    def setUp(self):
        self.workflow = load("release-please.yml")
        self.jobs = self.workflow["jobs"]

    def test_the_workflow_token_is_read_only_by_default(self):
        self.assertEqual(self.workflow["permissions"], {"contents": "read"})

    def test_release_please_keeps_its_own_permissions(self):
        self.assertEqual(
            self.jobs["release-please"]["permissions"],
            {"contents": "write", "pull-requests": "write"},
        )

    def test_publishing_is_chained_from_release_created(self):
        publish = self.jobs["publish"]
        self.assertEqual(publish["needs"], "release-please")
        self.assertEqual(publish["if"], "needs.release-please.outputs.release_created == 'true'")
        self.assertEqual(publish["uses"], "./.github/workflows/publish.yml")
        self.assertEqual(publish["with"], {"tag": "${{ needs.release-please.outputs.tag_name }}"})

    def test_only_the_publish_job_can_write_packages(self):
        self.assertEqual(self.jobs["publish"]["permissions"], {"contents": "write", "packages": "write"})
        self.assertNotIn("packages", self.jobs["release-please"]["permissions"])

    def test_release_please_exposes_the_outputs_publishing_reads(self):
        outputs = self.jobs["release-please"]["outputs"]
        self.assertEqual(outputs["release_created"], "${{ steps.release.outputs.release_created }}")
        self.assertEqual(outputs["tag_name"], "${{ steps.release.outputs.tag_name }}")


class TestTheDryRun(unittest.TestCase):
    """PUB-030"""

    def setUp(self):
        self.workflow = load("publish-check.yml")

    def test_it_runs_on_every_pull_request(self):
        # No paths filter: a required check that a filter skips stays pending forever.
        self.assertEqual(self.workflow["on"], {"pull_request": None})

    def test_it_holds_a_read_only_token(self):
        self.assertEqual(self.workflow["permissions"], {"contents": "read"})
        for job in self.workflow["jobs"].values():
            self.assertNotIn("permissions", job)

    def test_it_calls_the_publish_workflow_with_no_tag(self):
        (job,) = self.workflow["jobs"].values()
        self.assertEqual(job["uses"], "./.github/workflows/publish.yml")
        self.assertNotIn("with", job)


if __name__ == "__main__":
    unittest.main()
