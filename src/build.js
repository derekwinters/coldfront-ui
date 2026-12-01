// The token build (docs/spec/tokens.md): the shared tier and each brand are built on their own
// from the DTCG sources under <root>/tokens/, so one brand's names never collide with another's.
import { mkdirSync, readdirSync, readFileSync, writeFileSync } from "node:fs";
import { basename, dirname, join } from "node:path";
import StyleDictionary from "style-dictionary";
import { sharedFormats } from "./shared.js";
import { choresFormats, themesJson } from "./chores.js";
import { buildBrands } from "./brands.js";

const dirOf = (file) => `${dirname(file)}/`;

// The shared tier (§3, §4): the package root's web files and the library's Kotlin constants.
async function buildShared(root, outDir, kotlinFile) {
  const sd = new StyleDictionary({
    source: [join(root, "tokens/shared/**/*.json")],
    hooks: { formats: sharedFormats },
    log: { verbosity: "silent" },
    platforms: {
      web: {
        buildPath: `${join(outDir, "web")}/`,
        files: [
          { destination: "tokens.css", format: "coldfront/shared-css" },
          { destination: "tokens.js", format: "coldfront/shared-js" },
        ],
      },
      kotlin: {
        buildPath: dirOf(kotlinFile),
        files: [{ destination: basename(kotlinFile), format: "coldfront/shared-kotlin" }],
      },
    },
  });
  await sd.buildAllPlatforms();
}

// The chores brand (§5, §8): design-tokens 0.4.0's tree and palettes, in design-tokens' shape,
// and its Kotlin constants.
async function buildChores(root, outDir, choresKotlinFile) {
  const brand = join(root, "tokens/brand/chores");
  const webDir = join(outDir, "web/chores");
  const sd = new StyleDictionary({
    source: [join(brand, "design-tokens/**/*.json")],
    hooks: { formats: choresFormats },
    // design-tokens' web names deliberately map a token's android and web leaves to one custom
    // property and keep only the web one, which Style Dictionary reports as a name collision.
    log: { verbosity: "silent", warnings: "disabled" },
    platforms: {
      web: {
        buildPath: `${webDir}/`,
        files: [
          { destination: "tokens.css", format: "coldfront/chores-css" },
          { destination: "tokens.js", format: "coldfront/chores-js" },
        ],
      },
      kotlin: {
        buildPath: dirOf(choresKotlinFile),
        files: [{ destination: basename(choresKotlinFile), format: "coldfront/chores-kotlin" }],
      },
    },
  });
  await sd.buildAllPlatforms();

  const themesDir = join(brand, "themes");
  const palettes = {};
  for (const file of readdirSync(themesDir).filter((f) => f.endsWith(".json"))) {
    palettes[basename(file, ".json")] = JSON.parse(readFileSync(join(themesDir, file), "utf8"));
  }
  mkdirSync(webDir, { recursive: true });
  writeFileSync(join(webDir, "themes.json"), themesJson(palettes));
}

/**
 * Builds every output from the sources under `root`: the web package into `outDir`, the shared
 * Kotlin constants into `kotlinFile`, the brand colour sets into `brandKotlinFile` and chores'
 * Kotlin constants into `choresKotlinFile`.
 */
export async function build({ root, outDir, kotlinFile, brandKotlinFile, choresKotlinFile }) {
  await buildShared(root, outDir, kotlinFile);
  await buildChores(root, outDir, choresKotlinFile);
  await buildBrands(root, outDir, brandKotlinFile);
}
