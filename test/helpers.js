// Shared helpers for the token tests: build the tokens into a temporary directory, and read the
// DTCG source trees the way the build merges them.
import { mkdtempSync, readFileSync, readdirSync } from "node:fs";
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
  await build({ root, outDir, kotlinFile });
  return { dir, outDir, kotlinFile };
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
