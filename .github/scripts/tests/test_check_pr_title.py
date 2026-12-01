"""Conventional Commits validation for pull request titles (docs/spec/repository.md).

The squash-merge title becomes the one commit release-please parses, so an
unparseable title is not a style problem: it silently produces no release
entry. These tests are the definition of what is parseable.
"""

import contextlib
import io
import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

from check_pr_title import VALID_TYPES, check, main  # noqa: E402


class TestAcceptedTitles(unittest.TestCase):
    """REPO-001"""

    def test_a_plain_type_and_description(self):
        self.assertIsNone(check("feat: add the button component"))

    def test_every_valid_type_is_accepted(self):
        self.assertEqual(
            set(VALID_TYPES),
            {"feat", "fix", "chore", "ci", "docs", "build", "refactor", "test", "perf", "revert"},
        )
        for kind in VALID_TYPES:
            self.assertIsNone(check(f"{kind}: something happened"), kind)

    def test_a_scope_is_allowed(self):
        self.assertIsNone(check("fix(tokens): correct the dark accent"))

    def test_a_scope_may_contain_dashes_and_dots(self):
        self.assertIsNone(check("ci(pr-title.lint): tighten the pattern"))

    def test_a_breaking_change_marker_is_allowed(self):
        self.assertIsNone(check("feat!: rename the chip role"))

    def test_a_breaking_change_marker_with_a_scope_is_allowed(self):
        self.assertIsNone(check("feat(theme)!: drop the legacy preset"))

    def test_a_release_please_title_is_accepted(self):
        self.assertIsNone(check("chore(main): release 0.1.0"))


class TestRejectedTitles(unittest.TestCase):
    """REPO-002"""

    def test_no_type_at_all(self):
        self.assertIsNotNone(check("Fix login bug"))

    def test_an_unknown_type(self):
        self.assertIsNotNone(check("update: change the docs"))

    def test_a_missing_description(self):
        self.assertIsNotNone(check("feat:"))

    def test_a_description_of_only_spaces(self):
        self.assertIsNotNone(check("feat:    "))

    def test_a_missing_colon(self):
        self.assertIsNotNone(check("feat add the button"))

    def test_an_empty_scope(self):
        self.assertIsNotNone(check("feat(): add the button"))

    def test_an_empty_title(self):
        self.assertIsNotNone(check(""))

    def test_a_blank_title(self):
        self.assertIsNotNone(check("   "))

    def test_a_type_is_case_sensitive(self):
        self.assertIsNotNone(check("Feat: add the button"))


class TestTheMessage(unittest.TestCase):
    """REPO-003"""

    def test_the_failure_names_the_offending_title(self):
        self.assertIn("Fix login bug", check("Fix login bug"))

    def test_the_failure_lists_the_valid_types(self):
        message = check("Fix login bug")
        for kind in VALID_TYPES:
            self.assertIn(kind, message)

    def test_an_unknown_type_is_told_what_is_wrong_with_it(self):
        self.assertIn("'update' is not a valid", check("update: change the docs"))

    def test_an_empty_title_is_told_it_is_empty(self):
        self.assertIn("empty", check(""))

    def test_a_missing_description_is_told_so(self):
        self.assertIn("no description", check("feat:"))


class TestTheCommandLine(unittest.TestCase):
    """REPO-004"""

    def run_main(self, argv):
        out, err = io.StringIO(), io.StringIO()
        with contextlib.redirect_stdout(out), contextlib.redirect_stderr(err):
            code = main(argv)
        return code, out.getvalue(), err.getvalue()

    def test_a_valid_title_exits_zero_and_says_ok(self):
        code, out, err = self.run_main(["check_pr_title.py", "feat: add tokens"])
        self.assertEqual(code, 0)
        self.assertIn("OK: feat: add tokens", out)
        self.assertEqual(err, "")

    def test_an_invalid_title_exits_one_with_the_reason_on_stderr(self):
        code, out, err = self.run_main(["check_pr_title.py", "Add tokens"])
        self.assertEqual(code, 1)
        self.assertEqual(out, "")
        self.assertIn("not a Conventional Commit", err)

    def test_no_argument_is_a_usage_error(self):
        code, _, err = self.run_main(["check_pr_title.py"])
        self.assertEqual(code, 2)
        self.assertIn("usage", err)

    def test_two_arguments_is_a_usage_error(self):
        code, _, err = self.run_main(["check_pr_title.py", "feat: a", "extra"])
        self.assertEqual(code, 2)
        self.assertIn("usage", err)


if __name__ == "__main__":
    unittest.main()
