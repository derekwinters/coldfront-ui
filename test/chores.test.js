// The chores brand (docs/spec/tokens.md §5): TOK-060 … TOK-065. Parity is against
// test/fixtures/design-tokens-0.4.0/, design-tokens' own build output at its v0.4.0 tag.
import { describe, it, expect, beforeAll } from "vitest";
import { cpSync, mkdtempSync, readdirSync, writeFileSync } from "node:fs";
import { tmpdir } from "node:os";
import { join } from "node:path";
import {
  FIXTURE,
  ROOT,
  buildIntoTemp,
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

let out;
beforeAll(async () => {
  out = await buildIntoTemp();
});

describe("TOK-060: chores tokens.css matches design-tokens 0.4.0", () => {
  it("declares the same custom properties, in the same order, with the same values", () => {
    const ours = cssDeclarations(readText(join(out.outDir, "web/chores/tokens.css")));
    const theirs = cssDeclarations(readText(join(FIXTURE, "tokens.css")));
    expect(theirs.length).toBeGreaterThan(150);
    expect(ours).toEqual(theirs);
  });

  it("is the same file apart from the generator's name in the banner", () => {
    const ours = readText(join(out.outDir, "web/chores/tokens.css"));
    const theirs = readText(join(FIXTURE, "tokens.css"));
    expect(ours).toBe(theirs.replace("@derekwinters/design-tokens", "@derekwinters/coldfront-ui"));
  });
});

describe("TOK-061: chores tokens.js matches design-tokens 0.4.0", () => {
  it("exports the same values, named and default", async () => {
    const ours = await import(join(out.outDir, "web/chores/tokens.js"));
    const theirs = await import(join(FIXTURE, "tokens.js"));
    expect(Object.keys(ours).sort()).toEqual(Object.keys(theirs).sort());
    for (const key of Object.keys(theirs)) expect(ours[key], key).toEqual(theirs[key]);
  });

  it("is the same file apart from the generator's name in the banner", () => {
    const ours = readText(join(out.outDir, "web/chores/tokens.js"));
    const theirs = readText(join(FIXTURE, "tokens.js"));
    expect(ours).toBe(theirs.replace("@derekwinters/design-tokens", "@derekwinters/coldfront-ui"));
  });
});

describe("TOK-062: chores themes.json matches design-tokens 0.4.0", () => {
  it("is the same six palettes, in the same order, keyed by API field names", () => {
    const ours = readJson(join(out.outDir, "web/chores/themes.json"));
    const theirs = readJson(join(FIXTURE, "themes.json"));
    expect(Object.keys(ours)).toEqual(["dark", "light", "charcoal", "paper", "pink", "frog"]);
    expect(ours).toEqual(theirs);
    expect(readText(join(out.outDir, "web/chores/themes.json"))).toBe(readText(join(FIXTURE, "themes.json")));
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
