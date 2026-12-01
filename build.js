// `npm run build`: the web package into dist/, and the shared Kotlin constants, the brand colour
// sets and chores' constants into the Android library (docs/spec/tokens.md, TOK-050, TOK-080;
// docs/spec/color.md, COLOR-023).
// The build itself is src/build.js.
import { fileURLToPath } from "node:url";
import { build } from "./src/build.js";

const root = fileURLToPath(new URL(".", import.meta.url));
await build({
  root,
  outDir: `${root}dist`,
  kotlinFile: `${root}coldfront-ui/src/main/kotlin/com/derekwinters/coldfront/ui/GeneratedTokens.kt`,
  brandKotlinFile: `${root}coldfront-ui/src/main/kotlin/com/derekwinters/coldfront/ui/GeneratedBrandColors.kt`,
  choresKotlinFile: `${root}coldfront-ui/src/main/kotlin/com/derekwinters/coldfront/ui/chores/ChoresTokens.kt`,
});
console.log("coldfront-ui tokens built: dist/web/, GeneratedTokens.kt, GeneratedBrandColors.kt and ChoresTokens.kt");
