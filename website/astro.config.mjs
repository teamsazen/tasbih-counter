import { defineConfig } from 'astro/config';

// `site` feeds canonical URLs, the sitemap and social preview links.
export default defineConfig({
  site: 'https://tasbihcounter.teamsazen.com',
  output: 'static',
  trailingSlash: 'never',
  build: { format: 'file', inlineStylesheets: 'always' },
  prefetch: { prefetchAll: true, defaultStrategy: 'hover' },
  devToolbar: { enabled: false },
});
