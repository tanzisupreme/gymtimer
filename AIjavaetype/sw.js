const V="redline-v1",F=["./", "index.html", "css/style.css", "js/utils.js", "js/state.js", "js/audio.js", "js/ui.js", "js/session.js", "js/actions.js", "js/main.js", "manifest.webmanifest", "icon.svg"];
self.addEventListener("install",e=>e.waitUntil(caches.open(V).then(c=>c.addAll(F))));
self.addEventListener("activate",e=>e.waitUntil(caches.keys().then(k=>Promise.all(k.filter(x=>x!==V).map(x=>caches.delete(x))))));
self.addEventListener("fetch",e=>{if(e.request.method!=="GET")return;e.respondWith(caches.match(e.request).then(r=>r||fetch(e.request)))});
