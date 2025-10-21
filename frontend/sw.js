// Service Worker for Smart Health Companion
// Provides offline functionality and caching

const CACHE_NAME = 'smart-health-companion-v1';
const OFFLINE_URL = '/offline.html';

// Files to cache for offline functionality
const CACHE_FILES = [
    '/',
    '/index.html',
    '/css/styles.css',
    '/css/material-components-web.min.css',
    '/js/app.js',
    '/js/material-components-web.min.js',
    '/manifest.json',
    '/offline.html',
    // First aid data and symptom database (critical for offline use)
    '/data/first-aid.json',
    '/data/symptoms.json'
];

// Install event - cache essential files
self.addEventListener('install', (event) => {
    console.log('Service Worker installing...');
    
    event.waitUntil(
        caches.open(CACHE_NAME)
            .then((cache) => {
                console.log('Caching essential files...');
                return cache.addAll(CACHE_FILES);
            })
            .then(() => {
                console.log('Service Worker installed successfully');
                return self.skipWaiting();
            })
            .catch((error) => {
                console.error('Service Worker installation failed:', error);
            })
    );
});

// Activate event - clean up old caches
self.addEventListener('activate', (event) => {
    console.log('Service Worker activating...');
    
    event.waitUntil(
        caches.keys()
            .then((cacheNames) => {
                return Promise.all(
                    cacheNames.map((cacheName) => {
                        if (cacheName !== CACHE_NAME) {
                            console.log('Deleting old cache:', cacheName);
                            return caches.delete(cacheName);
                        }
                    })
                );
            })
            .then(() => {
                console.log('Service Worker activated');
                return self.clients.claim();
            })
    );
});

// Fetch event - handle network requests
self.addEventListener('fetch', (event) => {
    const request = event.request;
    const url = new URL(request.url);

    // Skip non-GET requests
    if (request.method !== 'GET') {
        return;
    }

    // Handle different types of requests
    if (request.destination === 'document') {
        // Handle page requests
        event.respondWith(handlePageRequest(request));
    } else if (request.destination === 'script' || 
               request.destination === 'style' || 
               request.destination === 'image') {
        // Handle static assets
        event.respondWith(handleStaticAsset(request));
    } else if (url.pathname.startsWith('/api/')) {
        // Handle API requests
        event.respondWith(handleApiRequest(request));
    } else {
        // Handle other requests
        event.respondWith(handleOtherRequest(request));
    }
});

// Handle page requests with offline fallback
async function handlePageRequest(request) {
    try {
        const networkResponse = await fetch(request);
        
        // If online, cache the response and return it
        if (networkResponse.ok) {
            const cache = await caches.open(CACHE_NAME);
            cache.put(request, networkResponse.clone());
            return networkResponse;
        }
        
        throw new Error('Network response not ok');
    } catch (error) {
        console.log('Network failed for page request, trying cache:', request.url);
        
        // Try to serve from cache
        const cachedResponse = await caches.match(request);
        if (cachedResponse) {
            return cachedResponse;
        }
        
        // If no cache available, serve offline page
        return caches.match(OFFLINE_URL);
    }
}

// Handle static assets with cache-first strategy
async function handleStaticAsset(request) {
    const cachedResponse = await caches.match(request);
    
    if (cachedResponse) {
        return cachedResponse;
    }
    
    try {
        const networkResponse = await fetch(request);
        
        if (networkResponse.ok) {
            const cache = await caches.open(CACHE_NAME);
            cache.put(request, networkResponse.clone());
        }
        
        return networkResponse;
    } catch (error) {
        console.log('Failed to fetch static asset:', request.url);
        return new Response('Asset not available offline', { status: 404 });
    }
}

// Handle API requests with network-first strategy
async function handleApiRequest(request) {
    try {
        const networkResponse = await fetch(request);
        
        // Cache successful API responses
        if (networkResponse.ok) {
            const cache = await caches.open(CACHE_NAME);
            cache.put(request, networkResponse.clone());
        }
        
        return networkResponse;
    } catch (error) {
        console.log('Network failed for API request, trying cache:', request.url);
        
        // Try to serve from cache for offline functionality
        const cachedResponse = await caches.match(request);
        if (cachedResponse) {
            return cachedResponse;
        }
        
        // Return offline response for critical health data
        return createOfflineApiResponse(request);
    }
}

// Handle other requests
async function handleOtherRequest(request) {
    try {
        return await fetch(request);
    } catch (error) {
        const cachedResponse = await caches.match(request);
        return cachedResponse || new Response('Resource not available offline', { status: 404 });
    }
}

// Create offline API response for critical health features
function createOfflineApiResponse(request) {
    const url = new URL(request.url);
    
    // Provide offline responses for critical health features
    if (url.pathname.includes('/symptoms')) {
        return new Response(JSON.stringify({
            status: 'offline',
            message: 'Symptom checker available offline with limited functionality',
            data: getOfflineSymptomData()
        }), {
            status: 200,
            headers: { 'Content-Type': 'application/json' }
        });
    }
    
    if (url.pathname.includes('/first-aid')) {
        return new Response(JSON.stringify({
            status: 'offline',
            message: 'First aid guide available offline',
            data: getOfflineFirstAidData()
        }), {
            status: 200,
            headers: { 'Content-Type': 'application/json' }
        });
    }
    
    if (url.pathname.includes('/emergency')) {
        return new Response(JSON.stringify({
            status: 'offline',
            message: 'Emergency features require network connection',
            data: { emergencyNumber: '911' }
        }), {
            status: 503,
            headers: { 'Content-Type': 'application/json' }
        });
    }
    
    return new Response(JSON.stringify({
        status: 'offline',
        message: 'This feature requires network connection'
    }), {
        status: 503,
        headers: { 'Content-Type': 'application/json' }
    });
}

// Offline symptom data
function getOfflineSymptomData() {
    return [
        {
            condition: 'Common Cold',
            symptoms: ['runny nose', 'sneezing', 'cough', 'sore throat'],
            recommendations: 'Rest, stay hydrated, use over-the-counter cold remedies',
            severity: 'low'
        },
        {
            condition: 'Flu',
            symptoms: ['fever', 'chills', 'body aches', 'fatigue'],
            recommendations: 'Rest, stay hydrated, consider antiviral medication',
            severity: 'medium'
        }
    ];
}

// Offline first aid data
function getOfflineFirstAidData() {
    return {
        cpr: {
            title: 'CPR',
            steps: [
                'Check responsiveness',
                'Call 911',
                'Begin chest compressions',
                'Continue until help arrives'
            ]
        },
        burns: {
            title: 'Burn Treatment',
            steps: [
                'Cool with running water',
                'Remove jewelry',
                'Cover with clean cloth',
                'Seek medical help if severe'
            ]
        }
    };
}

// Background sync for when connection is restored
self.addEventListener('sync', (event) => {
    if (event.tag === 'health-data-sync') {
        event.waitUntil(syncHealthData());
    }
});

// Sync health data when connection is restored
async function syncHealthData() {
    try {
        // Get pending health data from IndexedDB
        const pendingData = await getPendingHealthData();
        
        if (pendingData.length > 0) {
            // Send to server
            await fetch('/api/health-data/sync', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ data: pendingData })
            });
            
            // Clear pending data
            await clearPendingHealthData();
            
            console.log('Health data synced successfully');
        }
    } catch (error) {
        console.error('Health data sync failed:', error);
    }
}

// Push notification handling
self.addEventListener('push', (event) => {
    const options = {
        body: event.data ? event.data.text() : 'Health reminder',
        icon: '/icons/icon-192x192.png',
        badge: '/icons/icon-72x72.png',
        vibrate: [100, 50, 100],
        data: {
            dateOfArrival: Date.now(),
            primaryKey: 1
        },
        actions: [
            {
                action: 'explore',
                title: 'View Details',
                icon: '/icons/icon-72x72.png'
            },
            {
                action: 'close',
                title: 'Close',
                icon: '/icons/icon-72x72.png'
            }
        ]
    };
    
    event.waitUntil(
        self.registration.showNotification('Smart Health Companion', options)
    );
});

// Notification click handling
self.addEventListener('notificationclick', (event) => {
    event.notification.close();
    
    if (event.action === 'explore') {
        event.waitUntil(
            clients.openWindow('/')
        );
    }
});

// Helper functions for IndexedDB operations
async function getPendingHealthData() {
    // Implementation would use IndexedDB to get pending data
    return [];
}

async function clearPendingHealthData() {
    // Implementation would clear pending data from IndexedDB
    return;
}
