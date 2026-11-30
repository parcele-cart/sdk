import { defineConfig } from 'vitest/config';

// Cenários contra a API (ver ../scenarios/README.md): um arquivo, em sequência.
export default defineConfig({
  test: {
    include: ['scenarios/**/*.e2e.ts'],
    testTimeout: 60_000,
    hookTimeout: 120_000,
    fileParallelism: false,
    reporters: ['verbose'],
  },
});
