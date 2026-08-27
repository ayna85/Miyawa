// Miyawa Service Worker for offline PWA caching on GitHub Pages
const CACHE_NAME = 'miyawa-cache-v4';
const BASE_PATH = '/Miyawa/';

self.addEventListener('install', (event) => {
  // Activate immediately without blocking
  self.skipWaiting();
});

self.addEventListener('activate', (event) => {
  event.waitUntil(
    caches.keys().then((keys) => {
      return Promise.all(
        keys.map((key) => {
          if (key !== CACHE_NAME) {
            console.log('Cleaning old cache:', key);
            return caches.delete(key);
          }
        })
      );
    }).then(() => self.clients.claim())
  );
});

self.addEventListener('fetch', (event) => {
  // Only intercept GET requests
  if (event.request.method !== 'GET') return;

  const url = new URL(event.request.url);
  // Don't intercept chrome-extension or external analytics/firebase requests
  if (!url.protocol.startsWith('http')) return;
  if (url.origin !== self.location.origin) return;

  // Network-first with cache fallback strategy
  event.respondWith(
    fetch(event.request)
      .then((networkResponse) => {
        if (networkResponse && networkResponse.status === 200 && networkResponse.type === 'basic') {
          const responseToCache = networkResponse.clone();
          caches.open(CACHE_NAME).then((cache) => {
            cache.put(event.request, responseToCache).catch(() => {});
          });
        }
        return networkResponse;
      })
      .catch(async () => {
        const cached = await caches.match(event.request);
        if (cached) return cached;
        // If requesting HTML page and offline, try matching base index
        if (event.request.headers.get('accept')?.includes('text/html')) {
          const fallback = await caches.match(BASE_PATH) || await caches.match(BASE_PATH + 'index.html');
          if (fallback) return fallback;
        }
        return new Response('Offline mode: resource not cached yet.', {
          status: 503,
          statusText: 'Service Unavailable',
          headers: new Headers({ 'Content-Type': 'text/plain' })
        });
      })
  );
});
