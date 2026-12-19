// Service Worker for 100% Offline PWA Caching
const CACHE_NAME = 'hobo-tracking-v8';
const ASSETS = [
  './',
  './index.html',
  './manifest.json',
  './icons/icon.svg',
  './css/fonts.css',
  './css/style.css',
  './js/config.js',
  './js/model.js',
  './js/calculation.js',
  './js/storage.js',
  './js/controller.js',
  './js/app.js',
  './fonts/be-vietnam-pro-400-latin.woff2',
  './fonts/be-vietnam-pro-400-vietnamese.woff2',
  './fonts/be-vietnam-pro-500-latin.woff2',
  './fonts/be-vietnam-pro-500-vietnamese.woff2',
  './fonts/be-vietnam-pro-600-latin.woff2',
  './fonts/be-vietnam-pro-600-vietnamese.woff2',
  './fonts/be-vietnam-pro-700-latin.woff2',
  './fonts/be-vietnam-pro-700-vietnamese.woff2',
  './fonts/be-vietnam-pro-800-latin.woff2',
  './fonts/be-vietnam-pro-800-vietnamese.woff2',
  './fonts/be-vietnam-pro-900-latin.woff2',
  './fonts/be-vietnam-pro-900-vietnamese.woff2'
];

self.addEventListener('install', (e) => {
  e.waitUntil(
    caches.open(CACHE_NAME).then((cache) => cache.addAll(ASSETS))
  );
  self.skipWaiting();
});

self.addEventListener('activate', (e) => {
  e.waitUntil(
    caches.keys().then((keys) =>
      Promise.all(keys.map((k) => k !== CACHE_NAME && caches.delete(k)))
    )
  );
  self.clients.claim();
});

self.addEventListener('fetch', (e) => {
  e.respondWith(
    caches.match(e.request).then((res) => res || fetch(e.request).catch(() => caches.match('./index.html')))
  );
});
