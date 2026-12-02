// Shared helpers for the token tests: build the tokens into a temporary directory, and read the
// DTCG source trees the way the build merges them.
import { cpSync, mkdtempSync, readFileSync, readdirSync } from "node:fs";
import { tmpdir } from "node:os";
import { join } from "node:path";
import { fileURLToPath } from "node:url";
import { build } from "../src/build.js";

export const ROOT = fileURLToPath(new URL("../", import.meta.url));
export const FIXTURE = join(ROOT, "test/fixtures/design-tokens-0.4.0");

// Builds the committed token sources (or those under `root`) into a fresh temporary directory,
// never into the repository, and returns where each output landed.
export async function buildIntoTemp({ root = ROOT } = {}) {
  const dir = mkdtempSync(join(tmpdir(), "coldfront-tokens-"));
  const outDir = join(dir, "dist");
  const kotlinFile = join(dir, "GeneratedTokens.kt");
  const themeKotlinFile = join(dir, "GeneratedThemeColors.kt");
  const choresKotlinFile = join(dir, "chores/ChoresTokens.kt");
  await build({ root, outDir, kotlinFile, themeKotlinFile, choresKotlinFile });
  return { dir, outDir, kotlinFile, themeKotlinFile, choresKotlinFile };
}

export const readText = (path) => readFileSync(path, "utf8");
export const readJson = (path) => JSON.parse(readText(path));

export function jsonFiles(dir, acc = []) {
  for (const entry of readdirSync(dir, { withFileTypes: true })) {
    const p = join(dir, entry.name);
    if (entry.isDirectory()) jsonFiles(p, acc);
    else if (entry.name.endsWith(".json")) acc.push(p);
  }
  return acc.sort();
}

function mergeDeep(target, src) {
  for (const [k, v] of Object.entries(src)) {
    if (v && typeof v === "object" && !Array.isArray(v)) {
      target[k] ??= {};
      mergeDeep(target[k], v);
    } else {
      target[k] = v;
    }
  }
  return target;
}

// One token set: every DTCG file under `dir`, merged into one tree.
export function tokenTree(dir) {
  const tree = {};
  for (const f of jsonFiles(dir)) mergeDeep(tree, readJson(f));
  return tree;
}

export const node = (tree, path) => path.split(".").reduce((acc, key) => acc?.[key], tree);

// Every token (an object with `$value`) in a tree, as [dotted path, $value].
export function leaves(tree, path = [], acc = []) {
  for (const [k, v] of Object.entries(tree)) {
    if (k.startsWith("$") || !v || typeof v !== "object") continue;
    if ("$value" in v) acc.push([[...path, k].join("."), v.$value]);
    else leaves(v, [...path, k], acc);
  }
  return acc;
}

// Parses `--name: value;` declarations, in order.
export const cssDeclarations = (css) =>
  [...css.matchAll(/^\s*--([\w-]+):\s*(.+);$/gm)].map(([, name, value]) => [name, value]);

// Resolves a value through `{alias}` references within `tree`, to the raw value at the end.
export function resolveAlias(tree, raw) {
  const m = typeof raw === "string" && raw.match(/^\{([^}]+)\}$/);
  return m ? resolveAlias(tree, node(tree, m[1]).$value) : raw;
}

// A copy of the committed token sources in a temporary root, for building variants of them.
export function copyOfSources() {
  const root = mkdtempSync(join(tmpdir(), "coldfront-src-"));
  cpSync(join(ROOT, "tokens"), join(root, "tokens"), { recursive: true });
  return root;
}

// WCAG 2 relative luminance and contrast ratio of two `#RRGGBB` colours.
const channel = (c) => (c <= 0.03928 ? c / 12.92 : ((c + 0.055) / 1.055) ** 2.4);
export function luminance(hex) {
  const [r, g, b] = [1, 3, 5].map((i) => channel(parseInt(hex.slice(i, i + 2), 16) / 255));
  return 0.2126 * r + 0.7152 * g + 0.0722 * b;
}
export function contrast(a, b) {
  const [hi, lo] = [luminance(a), luminance(b)].sort((x, y) => y - x);
  return (hi + 0.05) / (lo + 0.05);
}
