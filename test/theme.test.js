// The palettes, the accents and their outputs (docs/spec/color.md §2, §3, §5): COLOR-010 …
// COLOR-017, COLOR-020 … COLOR-023, COLOR-033, COLOR-035 and COLOR-040 … COLOR-044.
import { describe, it, expect, beforeAll } from "vitest";
import { readdirSync, rmSync, writeFileSync } from "node:fs";
import { join } from "node:path";
import {
  ROOT,
  buildIntoTemp,
  contrast,
  copyOfSources,
  luminance,
  cssDeclarations,
  readJson,
  readText,
} from "./helpers.js";

const THEME_DIR = join(ROOT, "tokens/theme");
const ACCENT_DIR = join(ROOT, "tokens/accent");
const ACCENTS = ["blue", "gold", "green", "pink", "teal", "violet"];
const MODES = ["dark", "light"];
// Palette order (docs/spec/color.md §3): dark, light, then the others in name order.
const PALETTES = ["dark", "light", "frog", "navy", "paper", "pink"];
const MODE_OF = { dark: "dark", light: "light", frog: "dark", navy: "dark", paper: "light", pink: "light" };
const LIGHT_PALETTES = PALETTES.filter((p) => MODE_OF[p] === "light");
const ROLES = Object.keys(readJson(join(ROOT, "tokens/shared/color-roles.json")).color).filter(
  (k) => !k.startsWith("$"),
);
const BASE_ROLES = ROLES.filter((role) => role !== "accent");
const COMMITTED_KOTLIN = join(
  ROOT,
  "coldfront-ui/src/main/kotlin/com/derekwinters/coldfront/ui/GeneratedThemeColors.kt",
);
const HEX = /^#[0-9A-F]{6}$/;

// A palette's roles but accent, as its file gives them (dark and light are the Dark and Light palettes).
const base = (palette) => {
  const { color } = readJson(join(THEME_DIR, `${palette}.json`));
  return Object.fromEntries(BASE_ROLES.map((role) => [role, color[role].$value]));
};
const accentValue = (name, mode) => readJson(join(ACCENT_DIR, `${name}.json`)).accent[name][mode].$value;
// The complete set for an accent and a palette, in vocabulary order (COLOR-032): the accent's value
// for the palette's mode.
const themeSet = (name, palette) => {
  const set = { ...base(palette), accent: accentValue(name, MODE_OF[palette]) };
  return Object.fromEntries(ROLES.map((role) => [role, set[role]]));
};
const everyAccentAndMode = ACCENTS.flatMap((name) => MODES.map((mode) => [name, mode]));
const everyAccentAndPalette = ACCENTS.flatMap((name) => PALETTES.map((palette) => [name, palette]));

// Every pairing a component draws (§5 and docs/spec/components.md), over every accent: the ink, the
// surface it sits on and the ratio it needs. Used to move a palette's colours no more than they must
// (COLOR-017); the contrast tests below hold the same pairings one by one.
function failingPairings(set, mode) {
  const failures = [];
  const need = (what, a, b, min) => contrast(a, b) < min && failures.push(`${what} ${contrast(a, b).toFixed(2)}`);
  for (const name of ACCENTS) {
    const accent = accentValue(name, mode);
    need(`on-accent on ${name}`, set["on-accent"], accent, 4.5);
    need(`${name} on bg`, accent, set.bg, 3);
    need(`${name} on chip`, accent, set.chip, 3);
  }
  for (const surface of ["bg", "chip"]) {
    need(`fg on ${surface}`, set.fg, set[surface], 4.5);
    need(`dim on ${surface}`, set.dim, set[surface], 4.5);
    need(`destructive on ${surface}`, set.destructive, set[surface], 3);
  }
  need("the destructive ink", contrast(set.fg, set.destructive) > contrast(set.bg, set.destructive) ? set.fg : set.bg, set.destructive, 4.5);
  need("recovery on chip", set.recovery, set.chip, 3);
  need("neutral on chip", set.neutral, set.chip, 3);
  if (set.chip === set.bg) failures.push("chip is bg");
  if (set.line === set.bg) failures.push("line is bg");
  return failures;
}

// HSL hue in degrees, saturation and lightness in [0, 1], and back to #RRGGBB.
function hsl(hex) {
  const [r, g, b] = [1, 3, 5].map((i) => parseInt(hex.slice(i, i + 2), 16) / 255);
  const max = Math.max(r, g, b);
  const min = Math.min(r, g, b);
  const d = max - min;
  const h = d === 0 ? 0 : max === r ? ((g - b) / d) % 6 : max === g ? (b - r) / d + 2 : (r - g) / d + 4;
  const l = (max + min) / 2;
  return { hue: (h * 60 + 360) % 360, saturation: d === 0 ? 0 : d / (1 - Math.abs(2 * l - 1)), lightness: l };
}
function hslToHex({ hue, saturation }, l) {
  const c = (1 - Math.abs(2 * l - 1)) * saturation;
  const x = c * (1 - Math.abs(((hue / 60) % 2) - 1));
  const m = l - c / 2;
  const i = Math.floor(hue / 60) % 6;
  const [r, g, b] = [[c, x, 0], [x, c, 0], [0, c, x], [0, x, c], [x, 0, c], [c, 0, x]][i];
  return `#${[r, g, b].map((v) => Math.round((v + m) * 255).toString(16).padStart(2, "0")).join("")}`.toUpperCase();
}
// `value` is `source`, or `source` with its hue and saturation kept and its lightness moved, and no
// smaller move (in steps of 0.005) already passes `passes`.
function expectLeastMove(source, value, passes) {
  if (value === source) return expect(passes(source), `${source} fails as it is`).toBe(true);
  expect(passes(source), `${source} passes as it is, so it must not move`).toBe(false);
  expect(passes(value), `${value} does not pass`).toBe(true);
  const [from, to] = [hsl(source), hsl(value)];
  expect(Math.abs(to.hue - from.hue), "the hue is kept").toBeLessThan(1);
  expect(Math.abs(to.saturation - from.saturation), "the saturation is kept").toBeLessThan(0.01);
  const moved = Math.abs(to.lightness - from.lightness);
  const direction = Math.sign(to.lightness - from.lightness);
  for (let step = 0.005; step < moved - 0.005; step += 0.005) {
    expect(passes(hslToHex(from, from.lightness + direction * step)), `a move of ${step} already passes`).toBe(false);
  }
}

describe("COLOR-010: the palettes, the accents and the default", () => {
  it("has one file per palette and the default accent, and nothing else", () => {
    expect(readdirSync(THEME_DIR).sort()).toEqual(
      [...PALETTES.map((p) => `${p}.json`), "default-accent.json"].sort(),
    );
  });

  it.each(PALETTES)("the %s palette defines every role but accent, each an upper-case #RRGGBB", (palette) => {
    const { color } = readJson(join(THEME_DIR, `${palette}.json`));
    expect(Object.keys(color).filter((k) => !k.startsWith("$"))).toEqual(BASE_ROLES);
    for (const role of BASE_ROLES) expect(color[role].$value, `${palette} ${role}`).toMatch(HEX);
  });

  it("has the six accents, one file each", () => {
    expect(readdirSync(ACCENT_DIR).sort()).toEqual(ACCENTS.map((name) => `${name}.json`));
  });

  it.each(ACCENTS)("%s defines accent.<name>.dark and .light, each an upper-case #RRGGBB", (name) => {
    const { accent } = readJson(join(ACCENT_DIR, `${name}.json`));
    expect(Object.keys(accent)).toEqual([name]);
    expect(Object.keys(accent[name]).filter((k) => !k.startsWith("$"))).toEqual(MODES);
    for (const mode of MODES) expect(accent[name][mode].$value, `${name} ${mode}`).toMatch(HEX);
  });

  it("names the default accent with one alias", () => {
    expect(readJson(join(THEME_DIR, "default-accent.json"))["default-accent"].$value).toBe("{accent.blue}");
  });
});

describe("COLOR-011: a source that breaks the rules fails the build", () => {
  const editedBuild = (file, edit) => {
    const root = copyOfSources();
    const path = join(root, "tokens", file);
    const json = readJson(path);
    edit(json);
    writeFileSync(path, JSON.stringify(json));
    return buildIntoTemp({ root });
  };

  it("names the palette and the role a palette leaves out", async () => {
    await expect(editedBuild("theme/dark.json", (j) => delete j.color.ideal)).rejects.toThrow(
      /theme dark.*missing.*ideal/,
    );
    await expect(editedBuild("theme/frog.json", (j) => delete j.color.line)).rejects.toThrow(
      /theme frog.*missing.*line/,
    );
  });

  it("names a role the vocabulary does not have", async () => {
    await expect(
      editedBuild("theme/light.json", (j) => (j.color.glow = { $value: "#123456" })),
    ).rejects.toThrow(/theme light.*unknown.*glow/);
  });

  it("refuses an accent in a theme set: the accent comes from tokens/accent/", async () => {
    await expect(
      editedBuild("theme/dark.json", (j) => (j.color.accent = { $value: "#123456" })),
    ).rejects.toThrow(/theme dark.*accent.*tokens\/accent/);
  });

  it("names a theme value that is not #RRGGBB", async () => {
    await expect(editedBuild("theme/dark.json", (j) => (j.color.fg = { $value: "#fff" }))).rejects.toThrow(
      /theme dark.*fg.*#RRGGBB/,
    );
    await expect(editedBuild("theme/paper.json", (j) => (j.color.chip = { $value: "cream" }))).rejects.toThrow(
      /theme paper.*chip.*#RRGGBB/,
    );
  });

  it.each(MODES)("fails when the %s palette is missing", async (mode) => {
    const root = copyOfSources();
    rmSync(join(root, `tokens/theme/${mode}.json`));
    await expect(buildIntoTemp({ root })).rejects.toThrow(new RegExp(`theme.*${mode}\\.json`));
  });

  it("names an accent whose group is not named after its file", async () => {
    await expect(
      editedBuild("accent/teal.json", (j) => {
        j.accent.aqua = j.accent.teal;
        delete j.accent.teal;
      }),
    ).rejects.toThrow(/accent teal.*accent\.teal/);
  });

  it("names an accent that leaves a mode out", async () => {
    await expect(editedBuild("accent/pink.json", (j) => delete j.accent.pink.light)).rejects.toThrow(
      /accent pink light/,
    );
  });

  it("names an accent value that is not #RRGGBB", async () => {
    await expect(
      editedBuild("accent/violet.json", (j) => (j.accent.violet.dark.$value = "violet")),
    ).rejects.toThrow(/accent violet dark.*#RRGGBB/);
  });

  it("names a default that is not an accent", async () => {
    await expect(
      editedBuild("theme/default-accent.json", (j) => (j["default-accent"].$value = "{accent.mauve}")),
    ).rejects.toThrow(/default-accent.*\{accent\.mauve\}/);
  });
});

describe("COLOR-012: the theme sets are the neutral sets the dark-only apps share", () => {
  // Interval Trainer's and Simple Water's DesignSystemColors.Default, as they ship them, and the
  // light mirror this library derived for them (docs/spec/color.md §7).
  const EXPECTED = {
    dark: {
      bg: "#121212",
      fg: "#F5F5F5",
      dim: "#9AA0A6",
      line: "#3C3C3C",
      chip: "#262626",
      "on-accent": "#121212",
      recovery: "#F5C518",
      neutral: "#8A93A3",
      destructive: "#E53D39",
      ideal: "#818589",
      success: "#4CAF50",
      warning: "#FFA726",
      points: "#C9A84C",
    },
    light: {
      bg: "#FAFAFA",
      fg: "#121212",
      dim: "#5F6368",
      line: "#D6D6D6",
      chip: "#ECECEC",
      "on-accent": "#FAFAFA",
      recovery: "#A78300",
      neutral: "#6B7482",
      destructive: "#C62828",
      ideal: "#6E7276",
      success: "#2E7D32",
      warning: "#B26A00",
      points: "#8B6914",
    },
  };

  it.each(MODES)("%s", (mode) => {
    expect(base(mode)).toEqual(EXPECTED[mode]);
  });

  it.each(PALETTES)("on-accent is %s's bg: every accent carries the palette's own background as ink", (palette) => {
    expect(base(palette)["on-accent"]).toBe(base(palette).bg);
  });
});

describe("COLOR-015: the curated palettes", () => {
  // The surfaces of the palettes made from chores' (docs/spec/color.md §7); every other role is
  // Dark's or Light's (COLOR-017).
  const SURFACES = {
    frog: { bg: "#07140C", chip: "#183A22", line: "#3D8B52" },
    navy: { bg: "#080C14", chip: "#16202E", line: "#1E2D40" },
    paper: { bg: "#FBF9F5", chip: "#F5F0E9", line: "#F0EDE6" },
    pink: { bg: "#FFFFFF", chip: "#FFF0F5", line: "#FFE0EA" },
  };

  it.each(Object.keys(SURFACES))("%s", (palette) => {
    const mode = MODE_OF[palette];
    const { bg, chip, line } = SURFACES[palette];
    expect(base(palette)).toEqual({ ...base(mode), bg, chip, line, "on-accent": bg });
  });
});

describe("COLOR-016: a palette is dark when its bg's luminance is below 0.5", () => {
  it.each(PALETTES)("%s", (palette) => {
    expect(luminance(base(palette).bg) < 0.5 ? "dark" : "light").toBe(MODE_OF[palette]);
  });
});

describe("COLOR-017: a palette starts from chores' and moves only where a pairing fails", () => {
  // [palette, the chores palette it starts from]
  const SOURCES = [
    ["frog", "frog"],
    ["navy", "dark"],
    ["paper", "paper"],
    ["pink", "pink"],
  ];
  const chores = (name) => readJson(join(ROOT, "tokens/chores/themes", `${name}.json`));

  describe.each(SOURCES)("%s from chores' %s", (palette, source) => {
    const mode = MODE_OF[palette];
    const set = () => base(palette);
    // Its three surfaces, from the mode's extreme inwards.
    const ordered = ["background", "surface", "surface2"]
      .map((slot) => chores(source)[slot].toUpperCase())
      .sort((a, b) => (mode === "dark" ? luminance(a) - luminance(b) : luminance(b) - luminance(a)));

    it.each([["bg", 0], ["chip", 1], ["line", 2]])("%s is surface %i, moved no more than it must", (role, i) => {
      const passes = (value) => {
        const trial = { ...set(), [role]: value };
        if (role === "bg") trial["on-accent"] = value;
        return failingPairings(trial, mode).length === 0;
      };
      expectLeastMove(ordered[i], set()[role], passes);
    });

    it.each(BASE_ROLES.filter((r) => !["bg", "chip", "line", "on-accent"].includes(r)))(
      "%s is the mode's own, moved no more than it must",
      (role) => {
        const passes = (value) => failingPairings({ ...set(), [role]: value }, mode).length === 0;
        expectLeastMove(base(mode)[role], set()[role], passes);
      },
    );
  });

  it.each(PALETTES)("%s passes every pairing with every accent", (palette) => {
    expect(failingPairings(base(palette), MODE_OF[palette])).toEqual([]);
  });
});

describe("COLOR-033: a dark palette's bg is darker than its fg, a light one's lighter", () => {
  it.each(PALETTES)("%s", (palette) => {
    const { bg, fg } = base(palette);
    if (MODE_OF[palette] === "dark") expect(luminance(bg)).toBeLessThan(luminance(fg));
    else expect(luminance(bg)).toBeGreaterThan(luminance(fg));
  });
});

describe("COLOR-013: the curated accents", () => {
  const EXPECTED = {
    blue: { dark: "#5B9FE0", light: "#1361A7" },
    gold: { dark: "#9D7717", light: "#8B6914" },
    green: { dark: "#2ECC71", light: "#1B7F44" },
    pink: { dark: "#E9208D", light: "#DB1581" },
    teal: { dark: "#7FD8C1", light: "#2E7D6B" },
    violet: { dark: "#9B8AFB", light: "#5B3FD0" },
  };

  it.each(everyAccentAndMode)("%s %s", (name, mode) => {
    expect(accentValue(name, mode)).toBe(EXPECTED[name][mode]);
  });
});

describe("COLOR-014: an accent keeps its app's hue and moves only its lightness", () => {
  // [accent, mode, the app colour it starts from]
  const SOURCES = [
    ["blue", "dark", "#5B9FE0"], // the launcher icon's night blue
    ["blue", "light", "#1361A7"], // the launcher icon's blue, Simple Water's accent
    ["gold", "dark", "#8B6914"], // chores' light primary
    ["gold", "light", "#8B6914"],
    ["green", "dark", "#2ECC71"], // Interval Trainer's work green
    ["green", "light", "#1B7F44"], // its derived light value
    ["pink", "dark", "#E91E8C"], // chores' pink palette primary
    ["pink", "light", "#E91E8C"],
    ["teal", "dark", "#7FD8C1"], // Simple Stretch's primary
    ["teal", "light", "#2E7D6B"],
    ["violet", "dark", "#9B8AFB"], // Vocabulary's placeholder
    ["violet", "light", "#5B3FD0"],
  ];
  // HSL hue in degrees, saturation and lightness in [0, 1].
  function hsl(hex) {
    const [r, g, b] = [1, 3, 5].map((i) => parseInt(hex.slice(i, i + 2), 16) / 255);
    const max = Math.max(r, g, b);
    const min = Math.min(r, g, b);
    const d = max - min;
    const h = max === r ? ((g - b) / d) % 6 : max === g ? (b - r) / d + 2 : (r - g) / d + 4;
    const l = (max + min) / 2;
    return { hue: (h * 60 + 360) % 360, saturation: d / (1 - Math.abs(2 * l - 1)), lightness: l };
  }
  const passes = (hex, mode) => {
    const s = { ...base(mode), accent: hex };
    return (
      contrast(s["on-accent"], hex) >= 4.5 && contrast(hex, s.bg) >= 3 && contrast(hex, s.chip) >= 3
    );
  };

  it.each(SOURCES)("%s %s from %s", (name, mode, source) => {
    const value = accentValue(name, mode);
    if (value === source) return expect(passes(source, mode)).toBe(true);
    // Adjusted: the app's colour failed, the hue and the saturation are kept, and no smaller
    // lightness move (in steps of 0.005) passes.
    expect(passes(source, mode), `${source} passes as it is`).toBe(false);
    const [from, to] = [hsl(source), hsl(value)];
    expect(Math.abs(to.hue - from.hue), "the hue is kept").toBeLessThan(1);
    expect(Math.abs(to.saturation - from.saturation), "the saturation is kept").toBeLessThan(0.01);
    const moved = Math.abs(to.lightness - from.lightness);
    const direction = Math.sign(to.lightness - from.lightness);
    const toHex = (l) => {
      const c = (1 - Math.abs(2 * l - 1)) * from.saturation;
      const x = c * (1 - Math.abs(((from.hue / 60) % 2) - 1));
      const m = l - c / 2;
      const i = Math.floor(from.hue / 60);
      const [r, g, b] = [[c, x, 0], [x, c, 0], [0, c, x], [0, x, c], [x, 0, c], [c, 0, x]][i];
      return `#${[r, g, b].map((v) => Math.round((v + m) * 255).toString(16).padStart(2, "0")).join("")}`;
    };
    for (let step = 0.005; step < moved - 0.005; step += 0.005) {
      expect(passes(toHex(from.lightness + direction * step), mode), `a move of ${step} already passes`).toBe(
        false,
      );
    }
  });
});

describe("the built theme outputs", () => {
  let out;
  beforeAll(async () => {
    out = await buildIntoTemp();
  });

  describe("COLOR-020: dist/web/colors.css", () => {
    let css;
    beforeAll(() => {
      css = readText(join(out.outDir, "web/colors.css"));
    });
    const block = (selector) => {
      const escaped = selector.replace(/[[\]"]/g, (c) => `\\${c}`);
      const match = css.match(new RegExp(`^${escaped} \\{([^}]*)\\}`, "m"));
      expect(match, selector).not.toBeNull();
      return cssDeclarations(match[1]);
    };

    it("carries the banner", () => {
      expect(css).toMatch(/^\/\* Generated by @derekwinters\/coldfront-ui — do not edit by hand\. \*\//);
    });

    const lightSelector = (name) =>
      LIGHT_PALETTES.map((p) => `[data-theme="${p}"][data-accent="${name}"]`).join(", ");

    it("declares Dark with the default accent on :root and [data-theme=dark]", () => {
      expect(block(':root, [data-theme="dark"]')).toEqual(
        ROLES.map((r) => [`color-${r}`, themeSet("blue", "dark")[r]]),
      );
    });

    it.each(PALETTES.slice(1))("declares %s with the default accent in its mode under [data-theme]", (palette) => {
      expect(block(`[data-theme="${palette}"]`)).toEqual(
        ROLES.map((r) => [`color-${r}`, themeSet("blue", palette)[r]]),
      );
    });

    it.each(ACCENTS)("[data-accent=%s] sets only --color-accent, dark, and light in every light palette", (name) => {
      expect(block(`[data-accent="${name}"]`)).toEqual([["color-accent", accentValue(name, "dark")]]);
      expect(block(lightSelector(name))).toEqual([["color-accent", accentValue(name, "light")]]);
    });

    it("puts the accents after the palettes, in name order, so they win over them", () => {
      const selectors = [...css.matchAll(/^([:[][^{}\n]*) \{$/gm)].map((m) => m[1]);
      expect(selectors).toEqual([
        ':root, [data-theme="dark"]',
        ...PALETTES.slice(1).map((p) => `[data-theme="${p}"]`),
        ...ACCENTS.flatMap((n) => [`[data-accent="${n}"]`, lightSelector(n)]),
      ]);
    });
  });

  describe("COLOR-021: dist/web/colors.js", () => {
    it("exports the two complete sets, every palette, every accent and the default's name, named and default", async () => {
      const mod = await import(join(out.outDir, "web/colors.js"));
      const dark = themeSet("blue", "dark");
      const light = themeSet("blue", "light");
      const themes = Object.fromEntries(
        PALETTES.map((p) => [p, { mode: MODE_OF[p], colors: themeSet("blue", p) }]),
      );
      expect(mod.themes).toEqual(themes);
      expect(Object.keys(mod.themes)).toEqual(PALETTES);
      for (const p of PALETTES) expect(Object.keys(mod.themes[p].colors)).toEqual(ROLES);
      const accents = Object.fromEntries(
        ACCENTS.map((n) => [n, { dark: accentValue(n, "dark"), light: accentValue(n, "light") }]),
      );
      expect(mod.dark).toEqual(dark);
      expect(Object.keys(mod.dark)).toEqual(ROLES);
      expect(mod.light).toEqual(light);
      expect(mod.accents).toEqual(accents);
      expect(Object.keys(mod.accents)).toEqual(ACCENTS);
      expect(mod.defaultAccent).toBe("blue");
      expect(mod.default).toEqual({ dark, light, themes, accents, defaultAccent: "blue" });
      expect(Object.keys(mod).sort()).toEqual(["accents", "dark", "default", "defaultAccent", "light", "themes"]);
    });
  });

  describe("COLOR-023: the generated theme Kotlin", () => {
    const camel = (r) => r.replace(/-(\w)/g, (_, c) => c.toUpperCase());
    const kotlinColor = (hex) => `Color(0xFF${hex.slice(1)})`;

    it("carries the banner and the package", () => {
      const kt = readText(out.themeKotlinFile);
      expect(kt).toMatch(/^\/\/ Generated by @derekwinters\/coldfront-ui from tokens\/theme\/ and tokens\/accent\/ — do not edit by hand\.\n/);
      expect(kt).toContain("package com.derekwinters.coldfront.ui\n\nimport androidx.compose.ui.graphics.Color\n");
    });

    it.each(PALETTES)("declares the %s palette with every role, the accent the default's in its mode", (palette) => {
      const set = themeSet("blue", palette);
      const name = `Theme${palette[0].toUpperCase()}${palette.slice(1)}`;
      expect(readText(out.themeKotlinFile)).toContain(
        [
          `internal val ${name}: ColdfrontColors = ColdfrontColors(`,
          ...ROLES.map((r) => `    ${camel(r)} = ${kotlinColor(set[r])},`),
          ")",
        ].join("\n"),
      );
    });

    it("declares the palettes in palette order", () => {
      const names = [...readText(out.themeKotlinFile).matchAll(/^internal val Theme(\w+): ColdfrontColors/gm)].map(
        (m) => m[1].toLowerCase(),
      );
      expect(names).toEqual(PALETTES);
    });

    it("declares one Color per accent and mode, in name order, and the default's entry name", () => {
      const kt = readText(out.themeKotlinFile);
      const vals = [...kt.matchAll(/^internal val (Accent\w+): Color = (Color\(0xFF[0-9A-F]{6}\))$/gm)].map(
        (m) => [m[1], m[2]],
      );
      expect(vals).toEqual(
        ACCENTS.flatMap((n) =>
          MODES.map((mode) => [
            `Accent${n[0].toUpperCase()}${n.slice(1)}${mode[0].toUpperCase()}${mode.slice(1)}`,
            kotlinColor(accentValue(n, mode)),
          ]),
        ),
      );
      expect(kt).toContain('internal const val DEFAULT_ACCENT: String = "Blue"\n');
    });

    it("is committed and current", () => {
      expect(readText(COMMITTED_KOTLIN), "run `npm run build` and commit GeneratedThemeColors.kt").toBe(
        readText(out.themeKotlinFile),
      );
    });
  });
});

describe("COLOR-030: ColdfrontAccent has one entry per accent file", () => {
  it("lists exactly the accents, in name order", () => {
    const kt = readText(
      join(ROOT, "coldfront-ui/src/main/kotlin/com/derekwinters/coldfront/ui/ColdfrontAccent.kt"),
    );
    const entries = [...kt.matchAll(/^ {4}([A-Z]\w*)\(Accent(\w+)Dark, Accent(\w+)Light\),?$/gm)];
    expect(entries.map((m) => m[1])).toEqual(ACCENTS.map((n) => n[0].toUpperCase() + n.slice(1)));
    for (const [, entry, dark, light] of entries) expect([dark, light]).toEqual([entry, entry]);
  });
});

describe("COLOR-035: ColdfrontPalette has System, then one entry per palette file", () => {
  it("lists System, Dark, Light, then the others in name order, each mapped to its own set", () => {
    const kt = readText(
      join(ROOT, "coldfront-ui/src/main/kotlin/com/derekwinters/coldfront/ui/ColdfrontPalette.kt"),
    );
    const entries = [...kt.matchAll(/^ {4}([A-Z]\w*)\("[^"]+"\),?$/gm)].map((m) => m[1]);
    const names = PALETTES.map((p) => p[0].toUpperCase() + p.slice(1));
    expect(entries).toEqual(["System", ...names]);
    for (const name of names) expect(kt).toMatch(new RegExp(`^ {12}${name} -> Theme${name}$`, "m"));
  });
});

describe("contrast, every accent in every palette", () => {
  describe("COLOR-040: fg on bg is at least 4.5:1", () => {
    it.each(everyAccentAndPalette)("%s %s", (name, palette) => {
      const s = themeSet(name, palette);
      expect(contrast(s.fg, s.bg)).toBeGreaterThanOrEqual(4.5);
    });
  });

  describe("COLOR-041: on-accent on accent is at least 4.5:1", () => {
    it.each(everyAccentAndPalette)("%s %s", (name, palette) => {
      const s = themeSet(name, palette);
      expect(contrast(s["on-accent"], s.accent)).toBeGreaterThanOrEqual(4.5);
    });
  });

  describe("COLOR-042: dim on bg is at least 3:1", () => {
    it.each(everyAccentAndPalette)("%s %s", (name, palette) => {
      const s = themeSet(name, palette);
      expect(contrast(s.dim, s.bg)).toBeGreaterThanOrEqual(3);
    });
  });

  describe("COLOR-043: the better of fg and bg on destructive is at least 4.5:1", () => {
    it.each(everyAccentAndPalette)("%s %s", (name, palette) => {
      const s = themeSet(name, palette);
      expect(Math.max(contrast(s.fg, s.destructive), contrast(s.bg, s.destructive))).toBeGreaterThanOrEqual(4.5);
    });
  });

  describe("COLOR-044: accent, drawn as a shape, is at least 3:1 on bg and on chip", () => {
    it.each(everyAccentAndPalette)("%s %s", (name, palette) => {
      const s = themeSet(name, palette);
      expect(contrast(s.accent, s.bg)).toBeGreaterThanOrEqual(3);
      expect(contrast(s.accent, s.chip)).toBeGreaterThanOrEqual(3);
    });
  });
});
