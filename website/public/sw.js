// Keeps the counter working without a connection.
const CACHE = 'tasbih-1';

self.addEventListener('install', event => {
  event.waitUntil(caches.open(CACHE).then(cache => cache.add('/')).then(() => self.skipWaiting()));
});

self.addEventListener('activate', event => {
  event.waitUntil(
    caches.keys()
      .then(names => Promise.all(names.filter(name => name !== CACHE).map(name => caches.delete(name))))
      .then(() => self.clients.claim()),
  );
});

// The page sends what it had already loaded before this worker was there.
self.addEventListener('message', event => {
  event.waitUntil(caches.open(CACHE).then(cache => Promise.allSettled(event.data.map(async url => {
    if (!(await cache.match(url))) await cache.add(url);
  }))));
});

const keep = async (request, response) => {
  if (response.ok && response.type === 'basic') await (await caches.open(CACHE)).put(request, response.clone());
  return response;
};

self.addEventListener('fetch', event => {
  const { request } = event;
  const url = new URL(request.url);
  if (request.method !== 'GET' || url.origin !== location.origin || url.pathname === '/download') return;
  // Files with their fingerprint in the name never change. Pages are fetched fresh when they can be.
  const fixed = /^\/(_astro|fonts|sounds)\//.test(url.pathname);
  event.respondWith(fixed
    ? caches.match(request).then(hit => hit ?? fetch(request).then(response => keep(request, response)))
    : fetch(request).then(response => keep(request, response)).catch(async () =>
        (await caches.match(request)) ?? (request.mode === 'navigate' ? caches.match('/') : undefined) ?? Response.error()));
});
