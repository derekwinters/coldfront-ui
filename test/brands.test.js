// The brand colour sets and their outputs (docs/spec/color.md §2, §3, §5): COLOR-010 … COLOR-013,
// COLOR-020 … COLOR-023 and COLOR-040 … COLOR-043.
import { describe, it, expect, beforeAll } from "vitest";
import { existsSync, readdirSync, rmSync, writeFileSync } from "node:fs";
import { join } from "node:path";
import {
  ROOT,
  buildIntoTemp,
  copyOfSources,
  cssDeclarations,
  readJson,
  readText,
  resolveAlias,
  tokenTree,
} from "./helpers.js";

const BRAND_DIR = join(ROOT, "tokens/brand");
const BRANDS = ["chores", "interval", "stretch", "vocabulary", "water"];
const MODES = ["dark", "light"];
const ROLES = Object.keys(readJson(join(ROOT, "tokens/shared/color-roles.json")).color).filter(
  (k) => !k.startsWith("$"),
);
const COMMITTED_KOTLIN = join(
  ROOT,
  "coldfront-ui/src/main/kotlin/com/derekwinters/coldfront/ui/GeneratedBrandColors.kt",
);

// One brand's set for one mode, aliases resolved: { role: "#RRGGBB" }.
function resolvedSet(brand, mode) {
  const legacy = join(BRAND_DIR, brand, "design-tokens");
  const tree = existsSync(legacy) ? tokenTree(legacy) : {};
  const set = readJson(join(BRAND_DIR, brand, `${mode}.json`));
  const merged = { ...tree, color: { ...(tree.color ?? {}), ...set.color } };
  return Object.fromEntries(ROLES.map((role) => [role, resolveAlias(merged, set.color[role].$value)]));
}

// WCAG 2 relative luminance and contrast ratio.
const channel = (c) => (c <= 0.03928 ? c / 12.92 : ((c + 0.055) / 1.055) ** 2.4);
function luminance(hex) {
  const [r, g, b] = [1, 3, 5].map((i) => channel(parseInt(hex.slice(i, i + 2), 16) / 255));
  return 0.2126 * r + 0.7152 * g + 0.0722 * b;
}
function contrast(a, b) {
  const [hi, lo] = [luminance(a), luminance(b)].sort((x, y) => y - x);
  return (hi + 0.05) / (lo + 0.05);
}

const everySet = BRANDS.flatMap((brand) => MODES.map((mode) => [brand, mode]));

describe("COLOR-010: every brand has a dark and a light set of exactly the shared roles", () => {
  it("has the five brands", () => {
    expect(readdirSync(BRAND_DIR).sort()).toEqual(BRANDS);
  });

  it.each(everySet)("%s %s defines every role, and only the roles, as #RRGGBB", (brand, mode) => {
    const set = readJson(join(BRAND_DIR, brand, `${mode}.json`));
    expect(Object.keys(set.color).filter((k) => !k.startsWith("$"))).toEqual(ROLES);
    for (const [role, value] of Object.entries(resolvedSet(brand, mode))) {
      expect(value, `${brand} ${mode} ${role}`).toMatch(/^#[0-9A-Fa-f]{6}$/);
    }
  });
});

describe("COLOR-011: a set that breaks the vocabulary fails the build", () => {
  const brokenBuild = (brand, mode, edit) => {
    const root = copyOfSources();
    const file = join(root, "tokens/brand", brand, `${mode}.json`);
    const set = readJson(file);
    edit(set.color);
    writeFileSync(file, JSON.stringify(set));
    return buildIntoTemp({ root });
  };

  it("names the brand, mode and role left out", async () => {
    await expect(brokenBuild("water", "dark", (c) => delete c.ideal)).rejects.toThrow(
      /water dark.*missing.*ideal/,
    );
  });

  it("names a role the vocabulary does not have", async () => {
    await expect(
      brokenBuild("interval", "light", (c) => (c.glow = { $value: "#123456" })),
    ).rejects.toThrow(/interval light.*unknown.*glow/);
  });

  it("names a value that is not #RRGGBB", async () => {
    await expect(brokenBuild("stretch", "dark", (c) => (c.fg = { $value: "#fff" }))).rejects.toThrow(
      /stretch dark.*fg.*#RRGGBB/,
    );
  });

  it("fails when a brand has no set for a mode", async () => {
    const root = copyOfSources();
    rmSync(join(root, "tokens/brand/vocabulary/light.json"));
    await expect(buildIntoTemp({ root })).rejects.toThrow(/vocabulary.*light\.json/);
  });
});

describe("COLOR-012: each brand carries its source app's values", () => {
  // Only the values each app ships; derived values are listed on the spec page, not held here.
  const SHARED_DARK = {
    bg: "#121212",
    fg: "#F5F5F5",
    dim: "#9AA0A6",
    line: "#3C3C3C",
    chip: "#262626",
    recovery: "#F5C518",
    neutral: "#8A93A3",
  };
  const APP_VALUES = {
    interval: {
      dark: { ...SHARED_DARK, accent: "#2ECC71", "on-accent": "#121212" },
    },
    water: {
      dark: { ...SHARED_DARK, accent: "#1361A7", "on-accent": "#F5F5F5", ideal: "#818589" },
    },
    stretch: {
      dark: {
        bg: "#141218",
        fg: "#E6E0E9",
        dim: "#CAC4D0",
        line: "#49454F",
        chip: "#2B2930",
        accent: "#7FD8C1",
        "on-accent": "#381E72",
        recovery: "#F0BD8B",
        neutral: "#B1CCC4",
        destructive: "#F2B8B5",
        ideal: "#938F99",
      },
      light: {
        bg: "#FEF7FF",
        fg: "#1D1B20",
        dim: "#49454F",
        line: "#CAC4D0",
        chip: "#ECE6F0",
        accent: "#2E7D6B",
        "on-accent": "#FFFFFF",
        recovery: "#8A5A2B",
        neutral: "#4A635D",
        destructive: "#B3261E",
        ideal: "#79747E",
      },
    },
  };

  it.each(Object.entries(APP_VALUES).flatMap(([b, modes]) => Object.keys(modes).map((m) => [b, m])))(
    "%s %s",
    (brand, mode) => {
      const set = resolvedSet(brand, mode);
      for (const [role, value] of Object.entries(APP_VALUES[brand][mode])) {
        expect(set[role].toUpperCase(), `${brand} ${mode} ${role}`).toBe(value);
      }
    },
  );
});

describe("COLOR-014: an app value that fails §5 is adjusted, keeping its hue", () => {
  // [brand, mode, role, the app's value, the adjusted value]
  const ADJUSTED = [
    ["interval", "dark", "destructive", "#E53935", "#E53D39"],
    ["water", "dark", "destructive", "#E53935", "#E53D39"],
    ["chores", "light", "destructive", "#D32F2F", "#CD2B2B"],
  ];
  // HSL hue in degrees and lightness in [0, 1].
  function hueAndLightness(hex) {
    const [r, g, b] = [1, 3, 5].map((i) => parseInt(hex.slice(i, i + 2), 16) / 255);
    const max = Math.max(r, g, b);
    const min = Math.min(r, g, b);
    const d = max - min;
    const h = max === r ? ((g - b) / d) % 6 : max === g ? (b - r) / d + 2 : (r - g) / d + 4;
    return { hue: (h * 60 + 360) % 360, lightness: (max + min) / 2 };
  }

  it.each(ADJUSTED)("%s %s %s", (brand, mode, role, app, adjusted) => {
    expect(resolvedSet(brand, mode)[role].toUpperCase()).toBe(adjusted);
    const before = hueAndLightness(app);
    const after = hueAndLightness(adjusted);
    expect(Math.abs(after.hue - before.hue), "the hue is kept").toBeLessThan(1);
    expect(Math.abs(after.lightness - before.lightness), "only the lightness moves, and little").toBeLessThan(0.02);
  });
});

describe("COLOR-013: the chores sets alias chores' own semantic tokens", () => {
  const MAPPING = {
    bg: "background",
    fg: "text",
    dim: "text-muted",
    line: "surface2",
    chip: "surface",
    accent: "primary",
    "on-accent": "on-primary",
    recovery: "accent",
    neutral: "secondary",
    destructive: "error",
    ideal: "text-muted",
    success: "success",
    warning: "warning",
    points: "points",
  };

  // The one raw value: design-tokens' light `error` fails COLOR-043, and chores' semantic tokens
  // are held to design-tokens 0.4.0 (TOK-060 … TOK-062), so the adjusted value (COLOR-014) is
  // written in the role set instead.
  const RAW = { light: { destructive: "#CD2B2B" } };

  it.each(MODES)("%s", (mode) => {
    const set = readJson(join(BRAND_DIR, "chores", `${mode}.json`));
    for (const role of ROLES) {
      expect(set.color[role].$value, role).toBe(RAW[mode]?.[role] ?? `{color.${mode}.${MAPPING[role]}}`);
    }
  });
});

describe("the built brand outputs", () => {
  let out;
  beforeAll(async () => {
    out = await buildIntoTemp();
  });

  describe("COLOR-020: dist/web/<brand>/colors.css", () => {
    it.each(BRANDS)("%s: dark on :root, light under [data-theme=light]", (brand) => {
      const css = readText(join(out.outDir, "web", brand, "colors.css"));
      expect(css).toMatch(/^\/\* Generated by @derekwinters\/coldfront-ui — do not edit by hand\. \*\//);
      const [, darkBlock, lightBlock] = css.match(/:root \{([^}]*)\}\s*\[data-theme="light"\] \{([^}]*)\}/);
      for (const [mode, block] of [
        ["dark", darkBlock],
        ["light", lightBlock],
      ]) {
        const set = resolvedSet(brand, mode);
        expect(cssDeclarations(block)).toEqual(ROLES.map((r) => [`color-${r}`, set[r]]));
      }
    });
  });

  describe("COLOR-021: dist/web/<brand>/colors.js", () => {
    it.each(BRANDS)("%s exports dark and light, named and default", async (brand) => {
      const mod = await import(join(out.outDir, "web", brand, "colors.js"));
      const dark = resolvedSet(brand, "dark");
      const light = resolvedSet(brand, "light");
      expect(mod.dark).toEqual(dark);
      expect(mod.light).toEqual(light);
      expect(mod.default).toEqual({ dark, light });
      expect(Object.keys(mod).sort()).toEqual(["dark", "default", "light"]);
    });
  });

  describe("COLOR-023: the generated brand Kotlin", () => {
    it("declares one internal ColdfrontColors per brand and mode, in name order", () => {
      const kt = readText(out.brandKotlinFile);
      const names = [...kt.matchAll(/^internal val (\w+): ColdfrontColors = ColdfrontColors\($/gm)].map(
        (m) => m[1],
      );
      expect(names).toEqual([
        "ChoresDark",
        "ChoresLight",
        "IntervalDark",
        "IntervalLight",
        "StretchDark",
        "StretchLight",
        "VocabularyDark",
        "VocabularyLight",
        "WaterDark",
        "WaterLight",
      ]);
    });

    it("builds each with every role as a named argument, an opaque Color", () => {
      const kt = readText(out.brandKotlinFile);
      expect(kt).toMatch(
        /^\/\/ Generated by @derekwinters\/coldfront-ui from tokens\/brand\/ — do not edit by hand\.\n/,
      );
      expect(kt).toContain("package com.derekwinters.coldfront.ui\n\nimport androidx.compose.ui.graphics.Color\n");
      const water = resolvedSet("water", "dark");
      const args = ROLES.map(
        (r) =>
          `    ${r.replace(/-(\w)/g, (_, c) => c.toUpperCase())} = Color(0xFF${water[r].slice(1).toUpperCase()}),`,
      );
      expect(kt).toContain(
        ["internal val WaterDark: ColdfrontColors = ColdfrontColors(", ...args, ")"].join("\n"),
      );
      expect(kt).toContain("    onAccent = Color(0xFFF5F5F5),\n");
      expect(kt).toContain("    bg = Color(0xFF080C14),\n"); // chores' lower-case hex, upper-cased
    });

    it("is committed and current", () => {
      expect(readText(COMMITTED_KOTLIN), "run `npm run build` and commit GeneratedBrandColors.kt").toBe(
        readText(out.brandKotlinFile),
      );
    });
  });
});

describe("contrast, every brand and mode", () => {
  describe("COLOR-040: fg on bg is at least 4.5:1", () => {
    it.each(everySet)("%s %s", (brand, mode) => {
      const s = resolvedSet(brand, mode);
      expect(contrast(s.fg, s.bg)).toBeGreaterThanOrEqual(4.5);
    });
  });

  describe("COLOR-041: on-accent on accent is at least 4.5:1", () => {
    it.each(everySet)("%s %s", (brand, mode) => {
      const s = resolvedSet(brand, mode);
      expect(contrast(s["on-accent"], s.accent)).toBeGreaterThanOrEqual(4.5);
    });
  });

  describe("COLOR-042: dim on bg is at least 3:1", () => {
    it.each(everySet)("%s %s", (brand, mode) => {
      const s = resolvedSet(brand, mode);
      expect(contrast(s.dim, s.bg)).toBeGreaterThanOrEqual(3);
    });
  });

  describe("COLOR-043: the better of fg and bg on destructive is at least 4.5:1", () => {
    it.each(everySet)("%s %s", (brand, mode) => {
      const s = resolvedSet(brand, mode);
      expect(Math.max(contrast(s.fg, s.destructive), contrast(s.bg, s.destructive))).toBeGreaterThanOrEqual(4.5);
    });
  });
});
