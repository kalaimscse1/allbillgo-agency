const CACHE_NAME = 'allbillgo-agency-v9';
const API_CACHE_NAME = 'allbillgo-api-v2';
const APP_SCOPE = new URL('./', self.registration.scope);
const APP_SHELL = [
  './',
  './index.html',
  './manifest.json',
  './icons/icon.png',
  './allbillgo_logo.png',
  './composeApp.js'
];

self.addEventListener('install', (event) => {
  event.waitUntil((async () => {
    const cache = await caches.open(CACHE_NAME);

    for (const asset of APP_SHELL) {
      const url = new URL(asset, APP_SCOPE);
      const response = await fetch(url, { cache: 'reload' });
      if (!response.ok) {
        throw new Error(`[SW] Failed to precache ${url}: ${response.status}`);
      }
      await cache.put(url, response.clone());

      if (asset === './composeApp.js') {
        await precacheWasmAssets(cache, await response.text());
      }
    }

    await self.skipWaiting();
  })());
});

async function precacheWasmAssets(cache, bundleText) {
  const wasmFiles = new Set(bundleText.match(/[a-f0-9]{20,}\.wasm/gi) || []);
  const appWasmMatch = bundleText.match(/wasmFilePath\s*=\s*["']\.\/([^"']+\.wasm)["']/i);
  if (appWasmMatch) wasmFiles.add(appWasmMatch[1]);

  for (const file of wasmFiles) {
    const url = new URL(file, APP_SCOPE);
    const response = await fetch(url, { cache: 'reload' });
    if (response.ok) {
      await cache.put(url, response.clone());
    } else {
      console.warn('[SW] WASM asset was not precached:', url.href, response.status);
    }
  }
}

self.addEventListener('activate', (event) => {
  event.waitUntil((async () => {
    const cacheNames = await caches.keys();
    await Promise.all(
      cacheNames
        .filter((name) => name !== CACHE_NAME && name !== API_CACHE_NAME)
        .map((name) => caches.delete(name))
    );
    await self.clients.claim();
  })());
});

self.addEventListener('fetch', (event) => {
  const { request } = event;
  const url = new URL(request.url);

  if (request.method !== 'GET') {
    return;
  }

  if (url.pathname.includes('/api/')) {
    event.respondWith(handleApiRequest(request));
    return;
  }

  if (url.origin !== self.location.origin) {
    return;
  }

  event.respondWith(handleStaticRequest(request));
});

async function handleApiRequest(request) {
  const cache = await caches.open(API_CACHE_NAME);

  try {
    const networkResponse = await fetch(request);
    if (networkResponse.ok) {
      try {
        await cache.put(request, networkResponse.clone());
      } catch (error) {
        console.warn('[SW] Could not cache API response:', request.url, error);
      }
    }
    return networkResponse;
  } catch (error) {
    console.info('[SW] Network unavailable; checking cached API response:', request.url);
    const cachedResponse = await cache.match(request);
    if (cachedResponse) {
      const headers = new Headers(cachedResponse.headers);
      headers.set('X-Served-By', 'service-worker');
      headers.set('X-Cache-Status', 'STALE');
      return new Response(cachedResponse.body, {
        status: cachedResponse.status,
        statusText: cachedResponse.statusText,
        headers,
      });
    }

    return new Response(
      JSON.stringify({
        error: 'OFFLINE',
        message: 'You are offline. No cached response is available.'
      }),
      {
        status: 503,
        headers: { 'Content-Type': 'application/json' }
      }
    );
  }
}

async function handleStaticRequest(request) {
  const cache = await caches.open(CACHE_NAME);
  const cachedResponse = await cache.match(request);
  if (cachedResponse) {
    return cachedResponse;
  }

  try {
    const networkResponse = await fetch(request);
    if (networkResponse.ok) {
      await cache.put(request, networkResponse.clone());
    }
    return networkResponse;
  } catch (error) {
    if (request.mode === 'navigate') {
      const offlinePage = await cache.match(new URL('./index.html', APP_SCOPE));
      if (offlinePage) return offlinePage;
    }
    throw error;
  }
}

self.addEventListener('sync', (event) => {
  if (event.tag === 'sync-mutations') {
    event.waitUntil(syncMutations());
  }
});

async function syncMutations() {
  console.info('[SW] Background mutation sync requires an application sync handler.');
}

self.addEventListener('push', (event) => {
  if (!event.data) return;

  const data = event.data.json();
  event.waitUntil(
    self.registration.showNotification(data.title, {
      body: data.body,
      icon: new URL('./icons/icon.png', APP_SCOPE).href,
      data: { url: data.url || APP_SCOPE.href },
      actions: [
        { action: 'open', title: 'Open' },
        { action: 'dismiss', title: 'Dismiss' }
      ]
    })
  );
});

self.addEventListener('notificationclick', (event) => {
  event.notification.close();
  if (event.action === 'dismiss') return;

  const targetUrl = new URL(event.notification.data.url, APP_SCOPE).href;
  event.waitUntil(
    self.clients.matchAll({ type: 'window', includeUncontrolled: true }).then((clientList) => {
      for (const client of clientList) {
        if (client.url === targetUrl && 'focus' in client) {
          return client.focus();
        }
      }
      return self.clients.openWindow(targetUrl);
    })
  );
});
