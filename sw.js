// Saha Asistanı - service worker
// Strateji: ONCE AG, sadece ag yoksa (cevrimdisiyken) onbellekten sun.
// Bu sayede her deploy guncellemesi telefonda hemen gorunur - eski,
// onbellege takili kalmis bir surumde sikisip kalinmaz. Cevrimdisiyken
// de en son basariyla yuklenen surum onbellekten acilir.
//
// CACHE_NAME her onemli degisiklikte artirilir ki eski onbellek otomatik
// temizlensin ve telefonlar temiz bir baslangic yapsin.

const CACHE_NAME = 'saha-asistani-v50';
const APP_SHELL = [
  './',
  './index.html',
  './manifest.json',
  './icon-192.png',
  './icon-512.png',
];

self.addEventListener('install', function (event) {
  event.waitUntil(
    caches.open(CACHE_NAME)
      .then(function (cache) { return cache.addAll(APP_SHELL); })
      .catch(function (err) { console.error('SW cache hatasi', err); })
  );
  self.skipWaiting();
});

self.addEventListener('activate', function (event) {
  event.waitUntil(
    caches.keys().then(function (names) {
      return Promise.all(
        names.filter(function (n) { return n !== CACHE_NAME; })
          .map(function (n) { return caches.delete(n); })
      );
    })
  );
  self.clients.claim();
});

self.addEventListener('fetch', function (event) {
  if (event.request.method !== 'GET') return;
  event.respondWith(
    // no-cache: tarayicinin HTTP onbellegi (GitHub Pages ~10 dk) eski surumu vermesin, her acilista sunucuya sorulsun
    fetch(event.request, { cache: 'no-cache' })
      .then(function (response) {
        var copy = response.clone();
        caches.open(CACHE_NAME).then(function (cache) { cache.put(event.request, copy); });
        return response;
      })
      .catch(function () {
        return caches.match(event.request).then(function (cached) {
          return cached || caches.match('./index.html');
        });
      })
  );
});
