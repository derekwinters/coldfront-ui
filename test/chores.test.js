// The chores brand (docs/spec/tokens.md §5): TOK-060 … TOK-067. Parity is against
// test/fixtures/design-tokens-0.4.0/, design-tokens' own build output at its v0.4.0 tag, with
// exactly TOK-066's divergences applied to it here (the fixture itself is never edited).
import { describe, it, expect, beforeAll } from "vitest";
import { cpSync, mkdtempSync, readdirSync, writeFileSync } from "node:fs";
import { tmpdir } from "node:os";
import { join } from "node:path";
import {
  FIXTURE,
  ROOT,
  buildIntoTemp,
  contrast,
  cssDeclarations,
  leaves,
  node,
  readJson,
  readText,
  tokenTree,
} from "./helpers.js";

const CHORES_SRC = join(ROOT, "tokens/brand/chores");
const ROLES = [
  "background",
  "surface",
  "surface2",
  "primary",
  "secondary",
  "accent",
  "success",
  "warning",
  "error",
];

// TOK-066: the values chores' web output takes that design-tokens 0.4.0 did not, exactly as
// docs/spec/tokens.md lists them. `path` is within the file's exports (tokens.js) or JSON.
const DIVERGENCES = [
  { file: "tokens.js", path: "color.light.error", from: "#d32f2f", to: "#cd2b2b" },
  { file: "themes.json", path: "paper.error", from: "#d32f2f", to: "#cd2b2b" },
];
const divergencesIn = (file) => DIVERGENCES.filter((d) => d.file === file);

function setPath(obj, path, value) {
  const keys = path.split(".");
  const last = keys.pop();
  keys.reduce((acc, key) => acc[key], obj)[last] = value;
}

// The fixture's text with the banner renamed and each of the file's divergences applied. Each
// divergence must name a `"key": "from"` pair that occurs exactly once in the fixture.
function expectedText(file) {
  let text = readText(join(FIXTURE, file)).replace("@derekwinters/design-tokens", "@derekwinters/coldfront-ui");
  for (const { path, from, to } of divergencesIn(file)) {
    const needle = `"${path.split(".").pop()}": "${from}"`;
    expect(text.split(needle).length - 1, `${file} ${path} occurs once in 0.4.0`).toBe(1);
    text = text.replace(needle, `"${path.split(".").pop()}": "${to}"`);
  }
  return text;
}

let out;
beforeAll(async () => {
  out = await buildIntoTemp();
});

describe("TOK-060: chores tokens.css matches design-tokens 0.4.0", () => {
  it("declares the same custom properties, in the same order, with the same values", () => {
    const ours = cssDeclarations(readText(join(out.outDir, "web/chores/tokens.css")));
    const theirs = cssDeclarations(readText(join(FIXTURE, "tokens.css")));
    expect(theirs.length).toBeGreaterThan(150);
    expect(divergencesIn("tokens.css")).toEqual([]);
    expect(ours).toEqual(theirs);
  });

  it("is the same file apart from the generator's name in the banner", () => {
    expect(readText(join(out.outDir, "web/chores/tokens.css"))).toBe(expectedText("tokens.css"));
  });
});

describe("TOK-061: chores tokens.js matches design-tokens 0.4.0 but for TOK-066", () => {
  it("exports the same values, named and default, but for the listed divergences", async () => {
    const ours = await import(join(out.outDir, "web/chores/tokens.js"));
    // A clone keeps the default export sharing its objects with the named ones.
    const expected = structuredClone({ ...(await import(join(FIXTURE, "tokens.js"))) });
    for (const { path, to } of divergencesIn("tokens.js")) setPath(expected, path, to);
    expect(Object.keys(ours).sort()).toEqual(Object.keys(expected).sort());
    for (const key of Object.keys(expected)) expect(ours[key], key).toEqual(expected[key]);
  });

  it("is the same file apart from the banner and the listed divergences", () => {
    expect(readText(join(out.outDir, "web/chores/tokens.js"))).toBe(expectedText("tokens.js"));
  });
});

describe("TOK-062: chores themes.json matches design-tokens 0.4.0 but for TOK-066", () => {
  it("is the same six palettes, in the same order, keyed by API field names", () => {
    const ours = readJson(join(out.outDir, "web/chores/themes.json"));
    const expected = readJson(join(FIXTURE, "themes.json"));
    for (const { path, to } of divergencesIn("themes.json")) setPath(expected, path, to);
    expect(Object.keys(ours)).toEqual(["dark", "light", "charcoal", "paper", "pink", "frog"]);
    expect(ours).toEqual(expected);
    expect(readText(join(out.outDir, "web/chores/themes.json"))).toBe(expectedText("themes.json"));
  });
});

describe("TOK-066: chores' divergences from design-tokens 0.4.0", () => {
  it("lists only real changes: each was 0.4.0's value and is coldfront-ui's", async () => {
    const theirs = {
      "tokens.js": { ...(await import(join(FIXTURE, "tokens.js"))) },
      "themes.json": readJson(join(FIXTURE, "themes.json")),
    };
    const ours = {
      "tokens.js": { ...(await import(join(out.outDir, "web/chores/tokens.js"))) },
      "themes.json": readJson(join(out.outDir, "web/chores/themes.json")),
    };
    for (const { file, path, from, to } of DIVERGENCES) {
      expect(from, `${file} ${path}`).not.toBe(to);
      expect(node(theirs[file], path), `${file} ${path} in 0.4.0`).toBe(from);
      expect(node(ours[file], path), `${file} ${path} in coldfront-ui`).toBe(to);
    }
  });

  it("is the adjusted light error, made in chores' tree: its light error and its paper palette", () => {
    const tree = tokenTree(join(CHORES_SRC, "design-tokens"));
    expect(node(tree, "color.light.error").$value).toBe("{base.color.red-700}");
    expect(node(tree, "base.color.red-700").$value).toBe("#cd2b2b");
    expect(readJson(join(CHORES_SRC, "themes/paper.json")).error).toBe("#cd2b2b");
  });
});

describe("TOK-067: chores' error reaches 4.5:1 on its background and surface on the web", () => {
  it.each(["dark", "light"])("tokens.js color.%s", async (mode) => {
    const { color } = await import(join(out.outDir, "web/chores/tokens.js"));
    const set = color[mode];
    expect(contrast(set.error, set.background), "on background").toBeGreaterThanOrEqual(4.5);
    expect(contrast(set.error, set.surface), "on surface").toBeGreaterThanOrEqual(4.5);
  });

  it.each(["dark", "light", "charcoal", "paper"])("themes.json %s", (name) => {
    const palette = readJson(join(out.outDir, "web/chores/themes.json"))[name];
    expect(contrast(palette.error, palette.bg), "on bg").toBeGreaterThanOrEqual(4.5);
    expect(contrast(palette.error, palette.surface), "on surface").toBeGreaterThanOrEqual(4.5);
  });
});

describe("TOK-063: chores palette sources", () => {
  const themesDir = join(CHORES_SRC, "themes");

  it.each(readdirSync(themesDir))("%s defines exactly the nine runtime roles", (file) => {
    expect(Object.keys(readJson(join(themesDir, file))).sort()).toEqual([...ROLES].sort());
  });

  it("emits a palette beyond the six built-ins after them, in name order", async () => {
    const root = mkdtempSync(join(tmpdir(), "coldfront-src-"));
    cpSync(join(ROOT, "tokens"), join(root, "tokens"), { recursive: true });
    const palette = Object.fromEntries(ROLES.map((r) => [r, "#123456"]));
    writeFileSync(join(root, "tokens/brand/chores/themes/zebra.json"), JSON.stringify(palette));
    writeFileSync(join(root, "tokens/brand/chores/themes/aqua.json"), JSON.stringify(palette));
    const built = await buildIntoTemp({ root });
    const themes = readJson(join(built.outDir, "web/chores/themes.json"));
    expect(Object.keys(themes)).toEqual([
      "dark",
      "light",
      "charcoal",
      "paper",
      "pink",
      "frog",
      "aqua",
      "zebra",
    ]);
    const { background, ...rest } = palette;
    expect(themes.aqua).toEqual({ bg: background, ...rest });
  });
});

describe("TOK-064: chores component tokens alias foundation tokens", () => {
  it("uses a raw value only on design-tokens' documented exception list", () => {
    const RAW_ALLOWED = new Set([
      "component.chore-row.padding-inner-with-bar",
      "component.pill-badge.padding-x",
      "component.modal.padding",
      "component.form-field.padding-y",
      "component.card.elevation-resting",
      "component.card.elevation-stat",
      "component.card.elevation-selected",
      "component.toast.elevation",
      "component.notification.banner.elevation",
    ]);
    const tree = tokenTree(join(CHORES_SRC, "design-tokens"));
    const components = leaves(node(tree, "component"), ["component"]);
    expect(components.length).toBeGreaterThan(40);
    for (const [path, value] of components) {
      const isAlias = typeof value === "string" && /^\{[^}]+\}$/.test(value);
      expect(isAlias || RAW_ALLOWED.has(path), `${path} must alias a foundation token`).toBe(true);
    }
  });
});

describe("TOK-065: design-tokens' decisions of record still hold", () => {
  const tree = tokenTree(join(CHORES_SRC, "design-tokens"));

  it("has no border colour and no info slot", () => {
    for (const path of ["color.border", "color.dark.border", "color.light.border", "border.default"]) {
      expect(node(tree, path), path).toBeUndefined();
    }
    for (const path of ["color.info", "color.dark.info", "color.light.info"]) {
      expect(node(tree, path), path).toBeUndefined();
    }
  });

  it("keeps points the same in the light and dark sets", () => {
    expect(node(tree, "color.dark.points").$value).toBe(node(tree, "color.light.points").$value);
  });
});
