// The token build's test suite, which is the token specification (docs/spec/tokens.md).
// TOK-073: the build code under src/ is held to 100% coverage; Vitest fails below it. The
// composite gallery script under scripts/ (docs/spec/repository.md §3) is held to the same.
import { defineConfig } from "vitest/config";

export default defineConfig({
  test: {
    include: ["test/**/*.test.js"],
    // Each test file builds the tokens into its own temporary directory.
    testTimeout: 30000,
    coverage: {
      provider: "v8",
      include: ["src/**/*.js", "scripts/**/*.mjs"],
      reporter: ["text", "html"],
      thresholds: {
        lines: 100,
        statements: 100,
        functions: 100,
        branches: 100,
      },
    },
  },
});
