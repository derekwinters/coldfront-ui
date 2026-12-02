// The token source (docs/spec/tokens.md §2): TOK-030 … TOK-033.
import { describe, it, expect } from "vitest";
import { readdirSync } from "node:fs";
import { join } from "node:path";
import { ROOT, jsonFiles, leaves, node, readJson, tokenTree } from "./helpers.js";

const TOKENS = join(ROOT, "tokens");
const SHARED = join(TOKENS, "shared");
const CHORES = join(TOKENS, "chores/design-tokens");

describe("TOK-030: DTCG sources under tokens/shared, tokens/theme, tokens/accent and tokens/chores", () => {
  it("has exactly the shared tier, the theme, the accents and chores' tree", () => {
    expect(readdirSync(TOKENS).sort()).toEqual(["accent", "chores", "shared", "theme"]);
    expect(readdirSync(join(TOKENS, "chores")).sort()).toEqual(["design-tokens", "themes"]);
  });

  it("every token is DTCG: an object carrying $value, never a bare value", () => {
    const files = jsonFiles(SHARED).concat(
      jsonFiles(CHORES),
      jsonFiles(join(TOKENS, "theme")),
      jsonFiles(join(TOKENS, "accent")),
    );
    for (const file of files) {
      const walk = (n, path) => {
        for (const [k, v] of Object.entries(n)) {
          if (k.startsWith("$")) continue;
          expect(v && typeof v === "object", `${file}: ${[...path, k].join(".")}`).toBe(true);
          if (!("$value" in v)) walk(v, [...path, k]);
        }
      };
      walk(readJson(file), []);
    }
  });
});

describe("TOK-031: the shared spacing scale", () => {
  it("is xs 4, sm 8, md 12, lg 16, xl 20, xxl 24, all dimensions", () => {
    const tree = tokenTree(SHARED);
    expect(Object.fromEntries(leaves(node(tree, "spacing")))).toEqual({
      xs: 4,
      sm: 8,
      md: 12,
      lg: 16,
      xl: 20,
      xxl: 24,
    });
    for (const step of ["xs", "sm", "md", "lg", "xl", "xxl"]) {
      const token = node(tree, `spacing.${step}`);
      expect(token.$type ?? node(tree, "spacing").$type).toBe("dimension");
    }
  });
});

describe("TOK-032: the shared colour-role vocabulary", () => {
  const ROLES = [
    "bg",
    "fg",
    "dim",
    "line",
    "chip",
    "accent",
    "on-accent",
    "recovery",
    "neutral",
    "destructive",
    "ideal",
    "success",
    "warning",
    "points",
  ];
  const vocabulary = readJson(join(SHARED, "color-roles.json"));

  it("names exactly the roles of decision 7 plus on-accent, each described", () => {
    const roles = Object.keys(vocabulary.color).filter((k) => !k.startsWith("$"));
    expect(roles).toEqual(ROLES);
    for (const role of ROLES) {
      expect(vocabulary.color[role].$description, role).toMatch(/\w{3,}/);
    }
  });

  it("defines no value: values belong to the theme and the accents", () => {
    expect(leaves(vocabulary)).toEqual([]);
  });
});

describe("TOK-033: every alias resolves within its own set", () => {
  const resolve = (tree, raw, seen = new Set()) => {
    const m = typeof raw === "string" && raw.match(/^\{([^}]+)\}$/);
    if (!m) return raw;
    expect(seen.has(m[1]), `alias cycle at {${m[1]}}`).toBe(false);
    seen.add(m[1]);
    const target = node(tree, m[1]);
    expect(target?.$value, `alias {${m[1]}} must resolve`).toBeDefined();
    return resolve(tree, target.$value, seen);
  };

  it.each([
    ["shared", SHARED],
    ["chores", CHORES],
  ])("%s", (_name, dir) => {
    const tree = tokenTree(dir);
    checkAliases(tree);
  });

  // The theme and the accents: no colour aliases another, and the default names an accent group
  // with a dark and a light value (TOK-033).
  it("theme and accents", () => {
    const tree = { ...tokenTree(join(TOKENS, "theme")), ...tokenTree(join(TOKENS, "accent")) };
    const { "default-accent": defaultAccent, ...colours } = tree;
    checkAliases(colours);
    const named = defaultAccent.$value.match(/^\{(accent\.\w+)\}$/)[1];
    expect(Object.keys(node(tree, named)).filter((k) => !k.startsWith("$"))).toEqual(["dark", "light"]);
  });

  function checkAliases(tree) {
    const all = leaves(tree);
    expect(all.length).toBeGreaterThan(0);
    for (const [, value] of all) resolve(tree, value);
  }
});
