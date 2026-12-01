// The shared typography tokens and their outputs (docs/spec/typography.md §1): TYPE-001 … TYPE-004.
import { describe, it, expect, beforeAll } from "vitest";
import { existsSync } from "node:fs";
import { join } from "node:path";
import { ROOT, buildIntoTemp, cssDeclarations, readJson, readText, resolveAlias } from "./helpers.js";

const SOURCE = join(ROOT, "tokens/shared/typography.json");

// The table of TYPE-001: size, line height, weight and letter spacing per role.
const ROLES = {
  title: { size: 20, "line-height": 28, weight: 700, "letter-spacing": 0 },
  body: { size: 16, "line-height": 24, weight: 400, "letter-spacing": 0 },
  "body-strong": { size: 16, "line-height": 24, weight: 700, "letter-spacing": 0 },
  meta: { size: 13, "line-height": 18, weight: 400, "letter-spacing": 0 },
  section: { size: 13, "line-height": 18, weight: 700, "letter-spacing": 1 },
  "numeric-large": { size: 64, "line-height": 72, weight: 400, "letter-spacing": 0 },
  "numeric-stat": { size: 20, "line-height": 28, weight: 400, "letter-spacing": 0 },
  "numeric-inline": { size: 16, "line-height": 24, weight: 400, "letter-spacing": 0 },
};
const FAMILY = ["JetBrains Mono", "ui-monospace", "monospace"];

const upperSnake = (s) => s.replace(/[.-]/g, "_").toUpperCase();

let out;
beforeAll(async () => {
  out = await buildIntoTemp();
});

describe("TYPE-001: tokens/shared/typography.json", () => {
  it("exists in the shared tier", () => {
    expect(existsSync(SOURCE)).toBe(true);
  });

  it("defines the two weights and the numeric family", () => {
    const tokens = readJson(SOURCE);
    expect(tokens.font.weight.regular).toMatchObject({ $type: "fontWeight", $value: 400 });
    expect(tokens.font.weight.bold).toMatchObject({ $type: "fontWeight", $value: 700 });
    expect(tokens.font.family.numeric).toMatchObject({ $type: "fontFamily", $value: FAMILY });
  });

  it("gives exactly the eight roles their size, line height, weight and letter spacing", () => {
    const tokens = readJson(SOURCE);
    const roles = Object.keys(tokens.typography).filter((k) => !k.startsWith("$"));
    expect(roles).toEqual(Object.keys(ROLES));
    for (const [role, expected] of Object.entries(ROLES)) {
      const group = tokens.typography[role];
      const actual = Object.fromEntries(
        Object.keys(expected).map((p) => [p, resolveAlias(tokens, group[p].$value)]),
      );
      expect(actual, role).toEqual(expected);
    }
  });

  it("types sizes, line heights and letter spacing as dimensions, and aliases the weights", () => {
    const tokens = readJson(SOURCE);
    for (const role of Object.keys(ROLES)) {
      const group = tokens.typography[role];
      for (const p of ["size", "line-height", "letter-spacing"]) {
        expect(group[p].$type ?? group.$type ?? tokens.typography.$type, `${role}.${p}`).toBe("dimension");
      }
      expect(group.weight.$type, `${role}.weight`).toBe("fontWeight");
      expect(group.weight.$value, `${role}.weight`).toMatch(/^\{font\.weight\.(regular|bold)\}$/);
    }
  });
});

describe("TYPE-002: dist/web/tokens.css", () => {
  it("declares every typography token: px dimensions, numeric weights, a quoted family list", () => {
    const declared = Object.fromEntries(cssDeclarations(readText(join(out.outDir, "web/tokens.css"))));
    expect(declared["font-weight-regular"]).toBe("400");
    expect(declared["font-weight-bold"]).toBe("700");
    expect(declared["font-family-numeric"]).toBe('"JetBrains Mono", ui-monospace, monospace');
    for (const [role, values] of Object.entries(ROLES)) {
      expect(declared[`typography-${role}-size`], role).toBe(`${values.size}px`);
      expect(declared[`typography-${role}-line-height`], role).toBe(`${values["line-height"]}px`);
      expect(declared[`typography-${role}-weight`], role).toBe(`${values.weight}`);
      expect(declared[`typography-${role}-letter-spacing`], role).toBe(`${values["letter-spacing"]}px`);
    }
  });
});

describe("TYPE-003: dist/web/tokens.js", () => {
  it("exports font and typography as plain values, named and default", async () => {
    const mod = await import(join(out.outDir, "web/tokens.js"));
    expect(mod.typography).toEqual(ROLES);
    expect(mod.font).toEqual({ weight: { regular: 400, bold: 700 }, family: { numeric: FAMILY } });
    expect(mod.default.typography).toEqual(ROLES);
    expect(mod.default.font).toEqual(mod.font);
  });
});

describe("TYPE-004: the generated Kotlin", () => {
  it("holds a constant per numeric typography token", () => {
    const kt = readText(out.kotlinFile);
    expect(kt).toContain("internal const val FONT_WEIGHT_REGULAR: Int = 400\n");
    expect(kt).toContain("internal const val FONT_WEIGHT_BOLD: Int = 700\n");
    for (const [role, values] of Object.entries(ROLES)) {
      for (const [property, value] of Object.entries(values)) {
        expect(kt).toContain(`internal const val TYPOGRAPHY_${upperSnake(role)}_${upperSnake(property)}: Int = ${value}\n`);
      }
    }
  });

  it("leaves the font family out: Android's face is the bundled resource", () => {
    expect(readText(out.kotlinFile)).not.toMatch(/FAMILY/);
  });
});
