self.addEventListener('message', function(event) {
    console.log('Message received from main script:', event.data);
    // Do something with the data
    self.postMessage('Message processed');
});


self.addEventListener('install', event=>{
    console.log("installing");
    event.waitUntil(
        caches.open('my-cache').then(cache=>{
            return cache.addAll([
                './cache.txt'
            ])
        }
        )
    )
})
self.addEventListener('fetch', event=>{
    debugger
    event.respondWith(
        caches.match(event.request).then(res=>{
            return res || fetch(event.request)
        })
    )
})