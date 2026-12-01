// The composite gallery script (docs/spec/repository.md §3, REPO-010 … REPO-016), moved from
// chores-web-design-tokens (#40). It pairs chores-web-frontend's visual-regression baselines with
// chores-web-android's Roborazzi images by file name and writes one self-contained HTML page.
//
// The script does its work at the top level, as a command line. `gallery()` runs it in this
// process (so Vitest measures its coverage) by importing it afresh with the given arguments;
// "the command line" also runs it as a real `node` process.
import { describe, it, expect, beforeAll, afterEach, vi } from "vitest";
import { mkdtempSync, mkdirSync, writeFileSync, readFileSync, existsSync } from "node:fs";
import { tmpdir } from "node:os";
import { join } from "node:path";
import { execFileSync, spawnSync } from "node:child_process";

const SCRIPT = new URL("../scripts/composite-gallery.mjs", import.meta.url).pathname;

// A 1x1 red PNG.
const PNG = Buffer.from(
  "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR4nGP4z8DwHwAFAAH/q842iQAAAABJRU5ErkJggg==",
  "base64"
);
const DATA_URI = `data:image/png;base64,${PNG.toString("base64")}`;

class Exit extends Error {
  constructor(code) {
    super(`exit ${code}`);
    this.code = code;
  }
}

/** Runs the script in this process with `args`; returns what it printed and its exit code. */
async function gallery(args) {
  const argv = process.argv;
  const log = vi.spyOn(console, "log").mockImplementation(() => {});
  const error = vi.spyOn(console, "error").mockImplementation(() => {});
  vi.spyOn(process, "exit").mockImplementation((code) => {
    throw new Exit(code);
  });
  process.argv = [argv[0], SCRIPT, ...args];
  vi.resetModules();
  let code = 0;
  try {
    await import(SCRIPT);
  } catch (e) {
    if (!(e instanceof Exit)) throw e;
    code = e.code;
  } finally {
    process.argv = argv;
  }
  return {
    code,
    stdout: log.mock.calls.map((c) => c.join(" ")).join("\n"),
    stderr: error.mock.calls.map((c) => c.join(" ")).join("\n"),
  };
}

afterEach(() => vi.restoreAllMocks());

function dirs() {
  const dir = mkdtempSync(join(tmpdir(), "gallery-"));
  const web = join(dir, "web");
  const android = join(dir, "android");
  mkdirSync(web);
  mkdirSync(android);
  return { dir, web, android, out: join(dir, "gallery.html") };
}

/** The page's section before "Unmatched snapshots", and the section from it on. */
function sections(html) {
  const at = html.indexOf("<h2>Unmatched snapshots</h2>");
  return [html.slice(0, at), html.slice(at)];
}

/** The `<tr>` rows of an HTML fragment's `<tbody>`. */
function rows(fragment) {
  const body = fragment.slice(fragment.indexOf("<tbody>"), fragment.indexOf("</tbody>"));
  return body.match(/<tr>.*?<\/tr>/g) ?? [];
}

// The fixture chores-web-design-tokens' own test used: two pairs, one web-only, one android-only.
let fixture;
let html;
let printed;
beforeAll(async () => {
  fixture = dirs();
  const { web, android, out } = fixture;
  writeFileSync(join(web, "pillbadge_variants_dark.png"), PNG);
  writeFileSync(join(android, "pillbadge_variants_dark.png"), PNG);
  writeFileSync(join(web, "buttons_primarysecondary_paper.png"), PNG);
  writeFileSync(join(android, "buttons_primarysecondary_paper.png"), PNG);
  writeFileSync(join(web, "modal_open_dark.png"), PNG);
  writeFileSync(join(android, "alertdialog_deleteconfirm_dark.png"), PNG);
  // Not an image: ignored on both sides (REPO-011).
  writeFileSync(join(web, "README.md"), "baselines");
  writeFileSync(join(android, "pillbadge_variants_dark.png.txt"), "notes");
  printed = await gallery(["--web", web, "--android", android, "--out", out]);
  html = readFileSync(out, "utf8");
});

describe("the script file (REPO-010)", () => {
  const source = readFileSync(SCRIPT, "utf8");

  it("is a node command line", () => {
    expect(source.startsWith("#!/usr/bin/env node\n")).toBe(true);
  });

  it("imports only Node's built-in modules, so one downloaded file runs with no install", () => {
    const specifiers = [...source.matchAll(/\bfrom\s+["']([^"']+)["']|\bimport\s*\(\s*["']([^"']+)["']/g)].map(
      (m) => m[1] ?? m[2]
    );
    expect(specifiers.length).toBeGreaterThan(0);
    for (const s of specifiers) expect(s).toMatch(/^node:/);
  });
});

describe("pairing (REPO-011)", () => {
  it("makes one row per shared file name: the name, then the web image, then the Android image", () => {
    const paired = rows(sections(html)[0]);
    expect(paired).toEqual([
      `<tr><th>buttons_primarysecondary_paper</th><td><img src="${DATA_URI}" alt="" loading="lazy"></td><td><img src="${DATA_URI}" alt="" loading="lazy"></td></tr>`,
      `<tr><th>pillbadge_variants_dark</th><td><img src="${DATA_URI}" alt="" loading="lazy"></td><td><img src="${DATA_URI}" alt="" loading="lazy"></td></tr>`,
    ]);
  });

  it("puts each platform's own image in its column", async () => {
    const { web, android, out } = dirs();
    const other = Buffer.concat([PNG, Buffer.from("android")]);
    writeFileSync(join(web, "chip_on_dark.png"), PNG);
    writeFileSync(join(android, "chip_on_dark.png"), other);
    await gallery(["--web", web, "--android", android, "--out", out]);
    const [row] = rows(sections(readFileSync(out, "utf8"))[0]);
    const cells = [...row.matchAll(/src="([^"]+)"/g)].map((m) => m[1]);
    expect(cells).toEqual([DATA_URI, `data:image/png;base64,${other.toString("base64")}`]);
  });

  it("ignores files that are not .png", () => {
    expect(html).not.toContain("README");
    expect(html).not.toContain(".png.txt");
  });
});

describe("unmatched snapshots (REPO-012)", () => {
  it("lists web-only then android-only snapshots instead of dropping them", () => {
    expect(rows(sections(html)[1])).toEqual([
      `<tr><th>modal_open_dark</th><td><img src="${DATA_URI}" alt="" loading="lazy"></td><td class="missing">no android golden</td></tr>`,
      `<tr><th>alertdialog_deleteconfirm_dark</th><td class="missing">no web baseline</td><td><img src="${DATA_URI}" alt="" loading="lazy"></td></tr>`,
    ]);
  });

  it("says there is full parity when every snapshot is paired", async () => {
    const { web, android, out } = dirs();
    writeFileSync(join(web, "a_b_dark.png"), PNG);
    writeFileSync(join(android, "a_b_dark.png"), PNG);
    await gallery(["--web", web, "--android", android, "--out", out]);
    expect(rows(sections(readFileSync(out, "utf8"))[1])).toEqual([
      '<tr><td colspan="3">none — full parity</td></tr>',
    ]);
  });
});

describe("a self-contained page (REPO-013)", () => {
  it("is one HTML document with every image inlined as a data URI", () => {
    expect(html.startsWith("<!doctype html>\n<html")).toBe(true);
    expect(html).toContain("</html>");
    expect(html.match(/data:image\/png;base64,/g)).toHaveLength(6);
  });

  it("names no image file", () => {
    expect(html).not.toMatch(/src="(?!data:)/);
  });

  it("escapes & and < in names", async () => {
    const { web, android, out } = dirs();
    writeFileSync(join(web, "a&b<c_dark.png"), PNG);
    writeFileSync(join(android, "a&b<c_dark.png"), PNG);
    await gallery(["--web", web, "--android", android, "--out", out]);
    const page = readFileSync(out, "utf8");
    expect(page).toContain("<th>a&amp;b&lt;c_dark</th>");
    expect(page).not.toContain("a&b<c");
  });
});

describe("the counts (REPO-014)", () => {
  it("are on the page", () => {
    expect(html).toContain("<strong>2 paired</strong> · 1 web-only · 1 android-only");
  });

  it("are printed with the file written", () => {
    expect(printed).toEqual({
      code: 0,
      stdout: `gallery: 2 paired, 1 web-only, 1 android-only → ${fixture.out}`,
      stderr: "",
    });
  });
});

describe("missing directories (REPO-015)", () => {
  it("count as empty, and the output's directory is created", async () => {
    const { dir, web } = dirs();
    writeFileSync(join(web, "only_web_dark.png"), PNG);
    const out = join(dir, "nested", "deeper", "index.html");
    const run = await gallery(["--web", web, "--android", join(dir, "absent"), "--out", out]);
    expect(run.code).toBe(0);
    expect(existsSync(out)).toBe(true);
    expect(run.stdout).toBe(`gallery: 0 paired, 1 web-only, 0 android-only → ${out}`);
    expect(rows(sections(readFileSync(out, "utf8"))[0])).toEqual([]);
  });
});

describe("the command line (REPO-016)", () => {
  for (const name of ["web", "android", "out"]) {
    it(`exits 2 naming --${name} when it is missing, and writes nothing`, async () => {
      const { web, android, out } = dirs();
      const given = { web, android, out };
      delete given[name];
      const args = Object.entries(given).flatMap(([k, v]) => [`--${k}`, v]);
      const run = await gallery(args);
      expect(run).toEqual({ code: 2, stdout: "", stderr: `missing --${name} <value>` });
      expect(existsSync(out)).toBe(false);
    });
  }

  it("exits 2 when a flag has no value after it", async () => {
    const { web, android } = dirs();
    const run = await gallery(["--web", web, "--android", android, "--out"]);
    expect(run).toEqual({ code: 2, stdout: "", stderr: "missing --out <value>" });
  });

  it("runs as a node process", () => {
    const { web, android, out } = dirs();
    writeFileSync(join(web, "x_y_dark.png"), PNG);
    writeFileSync(join(android, "x_y_dark.png"), PNG);
    const stdout = execFileSync("node", [SCRIPT, "--web", web, "--android", android, "--out", out], {
      encoding: "utf8",
    });
    expect(stdout).toBe(`gallery: 1 paired, 0 web-only, 0 android-only → ${out}\n`);
    expect(readFileSync(out, "utf8")).toContain("<th>x_y_dark</th>");
  });

  it("exits 2 as a node process when an argument is missing", () => {
    const { web, out } = dirs();
    const run = spawnSync("node", [SCRIPT, "--web", web, "--out", out], { encoding: "utf8" });
    expect(run.status).toBe(2);
    expect(run.stderr).toBe("missing --android <value>\n");
    expect(existsSync(out)).toBe(false);
  });
});
