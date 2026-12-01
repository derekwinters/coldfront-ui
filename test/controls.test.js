// The control tokens and their outputs (docs/spec/components.md §1): COMP-001 … COMP-003.
import { describe, it, expect, beforeAll } from "vitest";
import { join } from "node:path";
import { ROOT, buildIntoTemp, cssDeclarations, readJson, readText } from "./helpers.js";

const SOURCE = join(ROOT, "tokens/shared/controls.json");

// COMP-001's table: every control token, its DTCG type and its value.
const TOKENS = [
  ["size.touch-target", "dimension", 48],
  ["size.button.min-width", "dimension", 58],
  ["size.button.min-height", "dimension", 40],
  ["size.icon-button.status", "dimension", 38],
  ["size.icon-button.transport", "dimension", 50],
  ["size.icon-button.fab", "dimension", 56],
  ["size.stepper-button", "dimension", 26],
  ["size.toggle.width", "dimension", 44],
  ["size.toggle.height", "dimension", 24],
  ["size.toggle.knob", "dimension", 18],
  ["size.number-field.value-width", "dimension", 96],
  ["size.picker.row", "dimension", 40],
  ["size.picker.drum-width", "dimension", 48],
  ["size.icon", "dimension", 24],
  ["size.list-item.one-line", "dimension", 56],
  ["size.list-item.two-line", "dimension", 72],
  ["radius.button", "dimension", 8],
  ["radius.fab", "dimension", 16],
  ["radius.chip", "dimension", 8],
  ["radius.field", "dimension", 8],
  ["border.dashed.width", "dimension", 2],
  ["border.dashed.dash", "dimension", 4],
  ["border.dashed.gap", "dimension", 2],
  ["opacity.disabled", "number", 0.38],
  ["opacity.picker-distant", "number", 0.3],
];

// The token at a dotted path, with the $type it inherits from its nearest group.
function lookup(tree, path) {
  let node = tree;
  let type;
  for (const key of path.split(".")) {
    type = node.$type ?? type;
    node = node[key];
  }
  return { type: node.$type ?? type, value: node.$value };
}

function leaves(tree, prefix = []) {
  return Object.entries(tree)
    .filter(([k]) => !k.startsWith("$"))
    .flatMap(([k, v]) => ("$value" in v ? [[...prefix, k].join(".")] : leaves(v, [...prefix, k])));
}

let out;
beforeAll(async () => {
  out = await buildIntoTemp();
});

describe("COMP-001: tokens/shared/controls.json", () => {
  it("defines exactly the control tokens, with their types and values", () => {
    const tokens = readJson(SOURCE);
    expect(leaves(tokens)).toEqual(TOKENS.map(([path]) => path));
    for (const [path, type, value] of TOKENS) {
      expect(lookup(tokens, path), path).toEqual({ type, value });
    }
  });

  it("draws the status icon button smaller than the touch target and every other control at least as large", () => {
    const tokens = readJson(SOURCE);
    const target = lookup(tokens, "size.touch-target").value;
    expect(lookup(tokens, "size.icon-button.status").value).toBeLessThan(target);
    expect(lookup(tokens, "size.icon-button.transport").value).toBeGreaterThanOrEqual(target);
    expect(lookup(tokens, "size.icon-button.fab").value).toBeGreaterThanOrEqual(target);
  });

  it("draws the stepper button and the toggle smaller than the touch target, the knob inside its track", () => {
    const tokens = readJson(SOURCE);
    const target = lookup(tokens, "size.touch-target").value;
    for (const path of ["size.stepper-button", "size.toggle.width", "size.toggle.height"]) {
      expect(lookup(tokens, path).value, path).toBeLessThan(target);
    }
    expect(lookup(tokens, "size.toggle.knob").value).toBeLessThan(lookup(tokens, "size.toggle.height").value);
    expect(lookup(tokens, "size.picker.drum-width").value).toBeGreaterThanOrEqual(target);
  });

  it("makes a list row at least the touch target high, and a two-line row taller than a one-line row", () => {
    const tokens = readJson(SOURCE);
    const oneLine = lookup(tokens, "size.list-item.one-line").value;
    expect(oneLine).toBeGreaterThanOrEqual(lookup(tokens, "size.touch-target").value);
    expect(lookup(tokens, "size.list-item.two-line").value).toBeGreaterThan(oneLine);
  });
});

describe("COMP-002: the web output", () => {
  it("declares a custom property per control token, a dimension in px and the opacity as a number", () => {
    const css = cssDeclarations(readText(join(out.outDir, "web/tokens.css")));
    for (const [path, type, value] of TOKENS) {
      const name = path.replace(/\./g, "-");
      expect(css, name).toContainEqual([name, type === "dimension" ? `${value}px` : `${value}`]);
    }
  });

  it("exports size, radius, border and opacity as plain values", async () => {
    const mod = await import(join(out.outDir, "web/tokens.js"));
    expect(mod.size).toEqual({
      "touch-target": 48,
      button: { "min-width": 58, "min-height": 40 },
      "icon-button": { status: 38, transport: 50, fab: 56 },
      "stepper-button": 26,
      toggle: { width: 44, height: 24, knob: 18 },
      "number-field": { "value-width": 96 },
      picker: { row: 40, "drum-width": 48 },
      icon: 24,
      "list-item": { "one-line": 56, "two-line": 72 } });
    expect(mod.radius).toEqual({ button: 8, fab: 16, chip: 8, field: 8 });
    expect(mod.border).toEqual({ dashed: { width: 2, dash: 4, gap: 2 } });
    expect(mod.opacity).toEqual({ disabled: 0.38, "picker-distant": 0.3 });
    expect(mod.default.opacity).toEqual({ disabled: 0.38, "picker-distant": 0.3 });
  });
});

describe("COMP-003: the Kotlin output", () => {
  it("holds an internal constant per control token, the opacity as a Float", () => {
    const kt = readText(out.kotlinFile);
    for (const line of [
      "internal const val SIZE_TOUCH_TARGET: Int = 48",
      "internal const val SIZE_BUTTON_MIN_WIDTH: Int = 58",
      "internal const val SIZE_BUTTON_MIN_HEIGHT: Int = 40",
      "internal const val SIZE_ICON_BUTTON_STATUS: Int = 38",
      "internal const val SIZE_ICON_BUTTON_TRANSPORT: Int = 50",
      "internal const val SIZE_ICON_BUTTON_FAB: Int = 56",
      "internal const val SIZE_STEPPER_BUTTON: Int = 26",
      "internal const val SIZE_TOGGLE_WIDTH: Int = 44",
      "internal const val SIZE_TOGGLE_HEIGHT: Int = 24",
      "internal const val SIZE_TOGGLE_KNOB: Int = 18",
      "internal const val SIZE_NUMBER_FIELD_VALUE_WIDTH: Int = 96",
      "internal const val SIZE_PICKER_ROW: Int = 40",
      "internal const val SIZE_PICKER_DRUM_WIDTH: Int = 48",
      "internal const val SIZE_ICON: Int = 24",
      "internal const val SIZE_LIST_ITEM_ONE_LINE: Int = 56",
      "internal const val SIZE_LIST_ITEM_TWO_LINE: Int = 72",
      "internal const val RADIUS_BUTTON: Int = 8",
      "internal const val RADIUS_FAB: Int = 16",
      "internal const val RADIUS_CHIP: Int = 8",
      "internal const val RADIUS_FIELD: Int = 8",
      "internal const val BORDER_DASHED_WIDTH: Int = 2",
      "internal const val BORDER_DASHED_DASH: Int = 4",
      "internal const val BORDER_DASHED_GAP: Int = 2",
      "internal const val OPACITY_DISABLED: Float = 0.38f",
      "internal const val OPACITY_PICKER_DISTANT: Float = 0.3f",
    ]) {
      expect(kt).toContain(`${line}\n`);
    }
  });
});
