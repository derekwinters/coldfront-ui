// The npm package, its release and its CI (docs/spec/tokens.md §3, §7): TOK-042, TOK-070 … TOK-074.
import { describe, it, expect } from "vitest";
import { join } from "node:path";
import { ROOT, readJson, readText } from "./helpers.js";

const pkg = readJson(join(ROOT, "package.json"));

describe("TOK-070: package.json", () => {
  it("is the public ES module @derekwinters/coldfront-ui", () => {
    expect(pkg.name).toBe("@derekwinters/coldfront-ui");
    expect(pkg.private).toBe(false);
    expect(pkg.type).toBe("module");
  });

  it("carries the version in version.txt", () => {
    expect(pkg.version).toBe(readText(join(ROOT, "version.txt")).trim());
  });
});

describe("TOK-042: the package exports", () => {
  it("exports the shared tokens at the root, chores and every brand's colours under subpaths, shipping only dist/", () => {
    expect(pkg.exports).toEqual({
      ".": "./dist/web/tokens.js",
      "./tokens.css": "./dist/web/tokens.css",
      "./chores": "./dist/web/chores/tokens.js",
      "./chores/tokens.css": "./dist/web/chores/tokens.css",
      "./chores/themes.json": "./dist/web/chores/themes.json",
      // COLOR-022
      "./chores/colors": "./dist/web/chores/colors.js",
      "./chores/colors.css": "./dist/web/chores/colors.css",
      "./interval/colors": "./dist/web/interval/colors.js",
      "./interval/colors.css": "./dist/web/interval/colors.css",
      "./stretch/colors": "./dist/web/stretch/colors.js",
      "./stretch/colors.css": "./dist/web/stretch/colors.css",
      "./vocabulary/colors": "./dist/web/vocabulary/colors.js",
      "./vocabulary/colors.css": "./dist/web/vocabulary/colors.css",
      "./water/colors": "./dist/web/water/colors.js",
      "./water/colors.css": "./dist/web/water/colors.css",
    });
    expect(pkg.main).toBe("dist/web/tokens.js");
    expect(pkg.files).toEqual(["dist"]);
  });
});

describe("TOK-071: release-please versions package.json", () => {
  it("writes the release version into $.version of package.json", () => {
    const config = readJson(join(ROOT, ".github/release-please/config.json"));
    const root = config.packages["."];
    expect(root["release-type"]).toBe("simple");
    expect(root["extra-files"]).toContainEqual({
      type: "json",
      path: "package.json",
      jsonpath: "$.version",
    });
  });
});

describe("TOK-072: the tokens workflow", () => {
  const yml = readText(join(ROOT, ".github/workflows/tokens.yml"));

  it("runs on pull requests and on main", () => {
    expect(yml).toMatch(/^on:\n {2}pull_request:\n {2}push:\n {4}branches: \[main\]/m);
  });

  it("installs, tests with coverage, builds and checks the generated Kotlin, in that order", () => {
    const steps = ["run: npm ci", "run: npm test", "run: npm run build", "git diff --exit-code"];
    const at = steps.map((s) => yml.indexOf(s));
    for (const [i, s] of steps.entries()) expect(at[i], s).toBeGreaterThan(-1);
    expect([...at].sort((a, b) => a - b)).toEqual(at);
    expect(yml).toMatch(/git status --porcelain/);
  });

  it("pins every action to a full commit SHA", () => {
    const uses = yml.match(/uses:\s*\S+/g) ?? [];
    expect(uses.length).toBeGreaterThan(0);
    for (const u of uses) expect(u).toMatch(/@[0-9a-f]{40}$/);
  });
});

describe("TOK-074: the build's Node floor binds this repository, not its consumers", () => {
  it("declares Node 22 as devEngines, failing on an older Node", () => {
    expect(pkg.devEngines).toEqual({
      runtime: { name: "node", version: ">=22", onFail: "error" },
    });
  });

  it("declares no engines, which npm would check in every app that installs the package (PUB-013)", () => {
    expect(pkg).not.toHaveProperty("engines");
  });

  it("builds the tokens on Node 22 in every workflow that builds them", () => {
    for (const workflow of ["tokens.yml", "publish.yml"]) {
      const yml = readText(join(ROOT, ".github/workflows", workflow));
      expect(yml, workflow).toMatch(/uses: actions\/setup-node@[0-9a-f]{40}.*\n\s+with:\n\s+node-version: '22'\n/);
    }
  });
});
