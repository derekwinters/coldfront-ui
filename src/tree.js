// Walking a resolved Style Dictionary token tree.

// Calls fn(path, value) for every token (an object carrying $value) in the tree, in source order.
export function walkLeaves(tree, fn, path = []) {
  // Style Dictionary hands formats a tree of groups and tokens only: every entry is an object.
  for (const [key, val] of Object.entries(tree)) {
    if ("$value" in val) fn([...path, key], val.$value);
    else walkLeaves(val, fn, [...path, key]);
  }
}
