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
  ["size.picker.word-drum-width", "dimension", 72],
  ["size.icon", "dimension", 24],
  ["size.list-item.one-line", "dimension", 56],
  ["size.list-item.two-line", "dimension", 72],
  ["size.dialog.min-width", "dimension", 280],
  ["size.dialog.max-width", "dimension", 560],
  ["size.progress-ring.diameter", "dimension", 220],
  ["size.progress-ring.outer-gap", "dimension", 4],
  ["size.progress-ring.tick-length", "dimension", 4],
  ["size.checkbox", "dimension", 18],
  ["size.radio-button.diameter", "dimension", 20],
  ["size.radio-button.dot", "dimension", 8],
  ["size.progress-bar.height", "dimension", 4],
  ["size.loading-spinner.diameter", "dimension", 40],
  ["size.menu.min-width", "dimension", 112],
  ["size.menu.max-width", "dimension", 280],
  ["size.menu.margin", "dimension", 48],
  ["size.navigation-bar.height", "dimension", 80],
  ["size.navigation-bar.indicator-width", "dimension", 64],
  ["size.navigation-bar.indicator-height", "dimension", 32],
  ["size.navigation-rail.breakpoint", "dimension", 600],
  ["size.navigation-rail.width", "dimension", 80],
  ["size.navigation-rail.item-height", "dimension", 64],
  ["size.tab.indicator-height", "dimension", 3],
  ["size.tab.indicator-min-width", "dimension", 24],
  ["size.slider.track-height", "dimension", 4],
  ["size.slider.thumb", "dimension", 20],
  ["size.pull-refresh.indicator", "dimension", 48],
  ["size.pull-refresh.threshold", "dimension", 80],
  ["size.badge.dot", "dimension", 6],
  ["size.badge.count", "dimension", 18],
  ["radius.button", "dimension", 8],
  ["radius.fab", "dimension", 16],
  ["radius.chip", "dimension", 8],
  ["radius.field", "dimension", 8],
  ["radius.dialog", "dimension", 28],
  ["radius.undo-bar", "dimension", 8],
  ["radius.checkbox", "dimension", 2],
  ["radius.card", "dimension", 12],
  ["radius.menu", "dimension", 4],
  ["border.dashed.width", "dimension", 2],
  ["border.dashed.dash", "dimension", 4],
  ["border.dashed.gap", "dimension", 2],
  ["border.progress-ring.width", "dimension", 12],
  ["border.progress-ring.outer-width", "dimension", 4],
  ["border.progress-ring.tick-width", "dimension", 2],
  ["border.selection.width", "dimension", 2],
  ["border.divider.width", "dimension", 1],
  ["border.loading-spinner.width", "dimension", 4],
  ["border.menu.width", "dimension", 1],
  ["border.badge.width", "dimension", 2],
  ["border.pull-refresh.width", "dimension", 1],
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
    expect(lookup(tokens, "size.picker.word-drum-width").value).toBeGreaterThan(lookup(tokens, "size.picker.drum-width").value);
  });

  it("draws the checkbox and the radio button smaller than the touch target, the dot inside its circle", () => {
    const tokens = readJson(SOURCE);
    const target = lookup(tokens, "size.touch-target").value;
    for (const path of ["size.checkbox", "size.radio-button.diameter"]) {
      expect(lookup(tokens, path).value, path).toBeLessThan(target);
    }
    const diameter = lookup(tokens, "size.radio-button.diameter").value;
    expect(lookup(tokens, "size.radio-button.dot").value).toBeLessThan(diameter);
    expect(lookup(tokens, "border.selection.width").value * 2).toBeLessThan(lookup(tokens, "size.checkbox").value);
    expect(lookup(tokens, "radius.checkbox").value * 2).toBeLessThan(lookup(tokens, "size.checkbox").value);
  });

  it("makes a list row at least the touch target high, and a two-line row taller than a one-line row", () => {
    const tokens = readJson(SOURCE);
    const oneLine = lookup(tokens, "size.list-item.one-line").value;
    expect(oneLine).toBeGreaterThanOrEqual(lookup(tokens, "size.touch-target").value);
    expect(lookup(tokens, "size.list-item.two-line").value).toBeGreaterThan(oneLine);
  });
  it("keeps the dialog's minimum width below its maximum, and the outer ring's stroke inside the ring's", () => {
    const tokens = readJson(SOURCE);
    expect(lookup(tokens, "size.dialog.min-width").value).toBeLessThan(lookup(tokens, "size.dialog.max-width").value);
    expect(lookup(tokens, "border.progress-ring.outer-width").value).toBeLessThan(lookup(tokens, "border.progress-ring.width").value);
    expect(lookup(tokens, "border.progress-ring.width").value * 2).toBeLessThan(lookup(tokens, "size.progress-ring.diameter").value);
  });

  it("leaves the loading spinner a clear centre inside its stroke", () => {
    const tokens = readJson(SOURCE);
    expect(lookup(tokens, "border.loading-spinner.width").value * 2).toBeLessThan(lookup(tokens, "size.loading-spinner.diameter").value);
  });

  it("keeps the menu's minimum width below its maximum, and its margin at least a touch target", () => {
    const tokens = readJson(SOURCE);
    expect(lookup(tokens, "size.menu.min-width").value).toBeLessThan(lookup(tokens, "size.menu.max-width").value);
    expect(lookup(tokens, "size.menu.margin").value).toBeGreaterThanOrEqual(lookup(tokens, "size.touch-target").value);
    expect(lookup(tokens, "radius.menu").value * 2).toBeLessThan(lookup(tokens, "size.touch-target").value);
  });

  it("fits the navigation bar's indicator and its icon inside the bar, the bar at least a touch target high", () => {
    const tokens = readJson(SOURCE);
    const height = lookup(tokens, "size.navigation-bar.height").value;
    const indicatorHeight = lookup(tokens, "size.navigation-bar.indicator-height").value;
    expect(height).toBeGreaterThanOrEqual(lookup(tokens, "size.touch-target").value);
    expect(indicatorHeight).toBeLessThan(height);
    expect(lookup(tokens, "size.icon").value).toBeLessThan(indicatorHeight);
    expect(lookup(tokens, "size.icon").value).toBeLessThan(lookup(tokens, "size.navigation-bar.indicator-width").value);
  });

  it("fits the bar's indicator and label in a rail item at least a touch target each way, and five items in a phone on its side", () => {
    const tokens = readJson(SOURCE);
    const width = lookup(tokens, "size.navigation-rail.width").value;
    const itemHeight = lookup(tokens, "size.navigation-rail.item-height").value;
    const target = lookup(tokens, "size.touch-target").value;
    expect(width).toBeGreaterThanOrEqual(target);
    expect(itemHeight).toBeGreaterThanOrEqual(target);
    expect(lookup(tokens, "size.navigation-bar.indicator-width").value).toBeLessThan(width);
    expect(lookup(tokens, "size.navigation-bar.indicator-height").value).toBeLessThan(itemHeight);
    // Five items, four gaps and the top and bottom gaps of spacing.xs (4) within 360dp.
    expect(5 * itemHeight + 6 * 4).toBeLessThanOrEqual(360);
    // A rail and the narrowest screen beside it (a phone's 360dp) fit within the breakpoint.
    expect(lookup(tokens, "size.navigation-rail.breakpoint").value).toBeGreaterThanOrEqual(width + 360);
  });

  it("draws the tab indicator thinner than a row of tabs and narrower than a touch target", () => {
    const tokens = readJson(SOURCE);
    const target = lookup(tokens, "size.touch-target").value;
    // The row is a touch target high (COMP-260); the indicator sits at its bottom edge.
    expect(lookup(tokens, "size.tab.indicator-height").value * 4).toBeLessThan(target);
    expect(lookup(tokens, "size.tab.indicator-height").value).toBeGreaterThan(lookup(tokens, "border.divider.width").value);
    expect(lookup(tokens, "size.tab.indicator-min-width").value).toBeLessThan(target);
  });

  it("draws the slider's thumb under a touch target and its track thinner than the thumb", () => {
    const tokens = readJson(SOURCE);
    const thumb = lookup(tokens, "size.slider.thumb").value;
    // The slider is a touch target high (COMP-280); the thumb sits inside it, over the track.
    expect(thumb).toBeLessThan(lookup(tokens, "size.touch-target").value);
    expect(lookup(tokens, "size.slider.track-height").value).toBeLessThan(thumb);
  });

  it("fits the loading spinner in the pull-to-refresh disc inset spacing.xs, and the whole disc within the threshold", () => {
    const tokens = readJson(SOURCE);
    const disc = lookup(tokens, "size.pull-refresh.indicator").value;
    // The disc holds the spinner inset spacing.xs (4) all round (COMP-293).
    expect(disc).toBe(lookup(tokens, "size.loading-spinner.diameter").value + 2 * 4);
    // A full pull shows the whole disc below the list's top, where it rests while refreshing.
    expect(lookup(tokens, "size.pull-refresh.threshold").value).toBeGreaterThanOrEqual(disc);
    expect(lookup(tokens, "border.pull-refresh.width").value * 2).toBeLessThan(disc);
  });

  it("draws the badge's dot smaller than its count, and both smaller than the icon they sit on", () => {
    const tokens = readJson(SOURCE);
    const icon = lookup(tokens, "size.icon").value;
    expect(lookup(tokens, "size.badge.dot").value).toBeLessThan(lookup(tokens, "size.badge.count").value);
    expect(lookup(tokens, "size.badge.count").value).toBeLessThan(icon);
    expect(lookup(tokens, "border.badge.width").value * 2).toBeLessThan(lookup(tokens, "size.badge.dot").value);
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
      picker: { row: 40, "drum-width": 48, "word-drum-width": 72 },
      icon: 24,
      "list-item": { "one-line": 56, "two-line": 72 },
      dialog: { "min-width": 280, "max-width": 560 },
      "progress-ring": { diameter: 220, "outer-gap": 4, "tick-length": 4 },
      checkbox: 18,
      "radio-button": { diameter: 20, dot: 8 },
      "progress-bar": { height: 4 },
      "loading-spinner": { diameter: 40 },
      menu: { "min-width": 112, "max-width": 280, margin: 48 },
      "navigation-bar": { height: 80, "indicator-width": 64, "indicator-height": 32 },
      "navigation-rail": { breakpoint: 600, width: 80, "item-height": 64 },
      tab: { "indicator-height": 3, "indicator-min-width": 24 },
      slider: { "track-height": 4, thumb: 20 },
      "pull-refresh": { indicator: 48, threshold: 80 },
      badge: { dot: 6, count: 18 } });
    expect(mod.radius).toEqual({ button: 8, fab: 16, chip: 8, field: 8, dialog: 28, "undo-bar": 8, checkbox: 2, card: 12, menu: 4 });
    expect(mod.border).toEqual({
      dashed: { width: 2, dash: 4, gap: 2 },
      "progress-ring": { width: 12, "outer-width": 4, "tick-width": 2 },
      selection: { width: 2 },
      divider: { width: 1 },
      "loading-spinner": { width: 4 },
      menu: { width: 1 },
      badge: { width: 2 },
      "pull-refresh": { width: 1 } });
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
      "internal const val SIZE_PICKER_WORD_DRUM_WIDTH: Int = 72",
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
      "internal const val SIZE_CHECKBOX: Int = 18",
      "internal const val SIZE_RADIO_BUTTON_DIAMETER: Int = 20",
      "internal const val SIZE_RADIO_BUTTON_DOT: Int = 8",
      "internal const val RADIUS_CHECKBOX: Int = 2",
      "internal const val BORDER_SELECTION_WIDTH: Int = 2",
      "internal const val RADIUS_CARD: Int = 12",
      "internal const val BORDER_DIVIDER_WIDTH: Int = 1",
      "internal const val SIZE_PROGRESS_BAR_HEIGHT: Int = 4",
      "internal const val SIZE_LOADING_SPINNER_DIAMETER: Int = 40",
      "internal const val BORDER_LOADING_SPINNER_WIDTH: Int = 4",
      "internal const val SIZE_MENU_MIN_WIDTH: Int = 112",
      "internal const val SIZE_MENU_MAX_WIDTH: Int = 280",
      "internal const val SIZE_MENU_MARGIN: Int = 48",
      "internal const val RADIUS_MENU: Int = 4",
      "internal const val BORDER_MENU_WIDTH: Int = 1",
      "internal const val SIZE_NAVIGATION_BAR_HEIGHT: Int = 80",
      "internal const val SIZE_NAVIGATION_BAR_INDICATOR_WIDTH: Int = 64",
      "internal const val SIZE_NAVIGATION_BAR_INDICATOR_HEIGHT: Int = 32",
      "internal const val SIZE_NAVIGATION_RAIL_BREAKPOINT: Int = 600",
      "internal const val SIZE_NAVIGATION_RAIL_WIDTH: Int = 80",
      "internal const val SIZE_NAVIGATION_RAIL_ITEM_HEIGHT: Int = 64",
      "internal const val SIZE_TAB_INDICATOR_HEIGHT: Int = 3",
      "internal const val SIZE_TAB_INDICATOR_MIN_WIDTH: Int = 24",
      "internal const val SIZE_SLIDER_TRACK_HEIGHT: Int = 4",
      "internal const val SIZE_SLIDER_THUMB: Int = 20",
      "internal const val SIZE_BADGE_DOT: Int = 6",
      "internal const val SIZE_BADGE_COUNT: Int = 18",
      "internal const val BORDER_BADGE_WIDTH: Int = 2",
      "internal const val SIZE_PULL_REFRESH_INDICATOR: Int = 48",
      "internal const val SIZE_PULL_REFRESH_THRESHOLD: Int = 80",
      "internal const val BORDER_PULL_REFRESH_WIDTH: Int = 1",
      "internal const val OPACITY_DISABLED: Float = 0.38f",
      "internal const val OPACITY_PICKER_DISTANT: Float = 0.3f",
    ]) {
      expect(kt).toContain(`${line}\n`);
    }
  });
});
