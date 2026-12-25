const RELEASES = 'https://github.com/teamsazen/tasbih-counter/releases';
const LATEST = 'https://api.github.com/repos/teamsazen/tasbih-counter/releases/latest';

/** The newest APK, or the release page when GitHub does not answer. */
async function newestApk() {
  try {
    const response = await fetch(LATEST, {
      headers: { 'User-Agent': 'tasbih-counter', Accept: 'application/vnd.github+json' },
      cf: { cacheTtlByStatus: { '200-299': 600, '300-599': 0 }, cacheEverything: true },
    });
    const { assets } = await response.json();
    return assets.map(asset => asset.browser_download_url)
      .find(url => url.startsWith(`${RELEASES}/download/`) && url.endsWith('.apk')) ?? `${RELEASES}/latest`;
  } catch {
    return `${RELEASES}/latest`;
  }
}

export default {
  async fetch(request, env) {
    if (new URL(request.url).pathname !== '/download') return env.ASSETS.fetch(request);
    return new Response(null, { status: 302, headers: { Location: await newestApk(), 'Cache-Control': 'no-store' } });
  },
};
