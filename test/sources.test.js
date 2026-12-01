// The token source (docs/spec/tokens.md §2): TOK-030 … TOK-033.
import { describe, it, expect } from "vitest";
import { readdirSync } from "node:fs";
import { join } from "node:path";
import { ROOT, jsonFiles, leaves, node, readJson, tokenTree } from "./helpers.js";

const TOKENS = join(ROOT, "tokens");
const SHARED = join(TOKENS, "shared");
const CHORES = join(TOKENS, "brand/chores/design-tokens");

describe("TOK-030: DTCG sources under tokens/shared and tokens/brand/<brand>", () => {
  it("has exactly the shared tier and the brand folders", () => {
    expect(readdirSync(TOKENS).sort()).toEqual(["brand", "shared"]);
    expect(readdirSync(join(TOKENS, "brand"))).toEqual(["chores"]);
  });

  it("every token is DTCG: an object carrying $value, never a bare value", () => {
    for (const file of jsonFiles(join(TOKENS, "shared")).concat(jsonFiles(CHORES))) {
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
    "recovery",
    "neutral",
    "destructive",
    "ideal",
    "success",
    "warning",
    "points",
  ];
  const vocabulary = readJson(join(SHARED, "color-roles.json"));

  it("names exactly the roles of decision 7, each described", () => {
    const roles = Object.keys(vocabulary.color).filter((k) => !k.startsWith("$"));
    expect(roles).toEqual(ROLES);
    for (const role of ROLES) {
      expect(vocabulary.color[role].$description, role).toMatch(/\w{3,}/);
    }
  });

  it("defines no value: values belong to brands", () => {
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
    const all = leaves(tree);
    expect(all.length).toBeGreaterThan(0);
    for (const [, value] of all) resolve(tree, value);
  });
});
