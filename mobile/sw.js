// Service Worker for Mobile Smart Health Companion
// Enhanced offline functionality for mobile devices

const CACHE_NAME = 'smart-health-companion-mobile-v1';
const OFFLINE_URL = '/mobile/offline.html';

// Files to cache for offline functionality
const CACHE_FILES = [
    '/mobile/',
    '/mobile/index.html',
    '/mobile/css/mobile-styles.css',
    '/mobile/js/mobile-app.js',
    '/mobile/manifest.json',
    '/mobile/offline.html',
    // Critical offline data
    '/mobile/data/first-aid.json',
    '/mobile/data/symptoms.json',
    '/mobile/data/emergency-contacts.json',
    // Icons and assets
    '/mobile/icons/icon-192x192.png',
    '/mobile/icons/icon-512x512.png',
    '/mobile/icons/sos-icon-96x96.png'
];

// Install event - cache essential files
self.addEventListener('install', (event) => {
    console.log('Mobile Service Worker installing...');
    
    event.waitUntil(
        caches.open(CACHE_NAME)
            .then((cache) => {
                console.log('Caching mobile essential files...');
                return cache.addAll(CACHE_FILES);
            })
            .then(() => {
                console.log('Mobile Service Worker installed successfully');
                return self.skipWaiting();
            })
            .catch((error) => {
                console.error('Mobile Service Worker installation failed:', error);
            })
    );
});

// Activate event - clean up old caches
self.addEventListener('activate', (event) => {
    console.log('Mobile Service Worker activating...');
    
    event.waitUntil(
        caches.keys()
            .then((cacheNames) => {
                return Promise.all(
                    cacheNames.map((cacheName) => {
                        if (cacheName !== CACHE_NAME) {
                            console.log('Deleting old mobile cache:', cacheName);
                            return caches.delete(cacheName);
                        }
                    })
                );
            })
            .then(() => {
                console.log('Mobile Service Worker activated');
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
        event.respondWith(handlePageRequest(request));
    } else if (request.destination === 'script' || 
               request.destination === 'style' || 
               request.destination === 'image') {
        event.respondWith(handleStaticAsset(request));
    } else if (url.pathname.startsWith('/api/')) {
        event.respondWith(handleApiRequest(request));
    } else {
        event.respondWith(handleOtherRequest(request));
    }
});

// Handle page requests with offline fallback
async function handlePageRequest(request) {
    try {
        const networkResponse = await fetch(request);
        
        if (networkResponse.ok) {
            const cache = await caches.open(CACHE_NAME);
            cache.put(request, networkResponse.clone());
            return networkResponse;
        }
        
        throw new Error('Network response not ok');
    } catch (error) {
        console.log('Network failed for page request, trying cache:', request.url);
        
        const cachedResponse = await caches.match(request);
        if (cachedResponse) {
            return cachedResponse;
        }
        
        // Serve offline page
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
        
        if (networkResponse.ok) {
            const cache = await caches.open(CACHE_NAME);
            cache.put(request, networkResponse.clone());
        }
        
        return networkResponse;
    } catch (error) {
        console.log('Network failed for API request, trying cache:', request.url);
        
        const cachedResponse = await caches.match(request);
        if (cachedResponse) {
            return cachedResponse;
        }
        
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
        },
        {
            condition: 'Migraine',
            symptoms: ['severe headache', 'nausea', 'sensitivity to light'],
            recommendations: 'Rest in a dark, quiet room, consider pain medication',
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
        },
        bleeding: {
            title: 'Bleeding Control',
            steps: [
                'Apply direct pressure',
                'Elevate the area',
                'Add more cloth if needed',
                'Seek medical help if severe'
            ]
        }
    };
}

// Background sync for mobile
self.addEventListener('sync', (event) => {
    if (event.tag === 'health-data-sync') {
        event.waitUntil(syncHealthData());
    }
});

// Push notification handling for mobile
self.addEventListener('push', (event) => {
    const options = {
        body: event.data ? event.data.text() : 'Health reminder',
        icon: '/mobile/icons/icon-192x192.png',
        badge: '/mobile/icons/icon-72x72.png',
        vibrate: [100, 50, 100],
        data: {
            dateOfArrival: Date.now(),
            primaryKey: 1
        },
        actions: [
            {
                action: 'explore',
                title: 'View Details',
                icon: '/mobile/icons/icon-72x72.png'
            },
            {
                action: 'close',
                title: 'Close',
                icon: '/mobile/icons/icon-72x72.png'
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
            clients.openWindow('/mobile/')
        );
    }
});

// Sync health data when connection is restored
async function syncHealthData() {
    try {
        const pendingData = await getPendingHealthData();
        
        if (pendingData.length > 0) {
            await fetch('/api/health-data/sync', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ data: pendingData })
            });
            
            await clearPendingHealthData();
            console.log('Mobile health data synced successfully');
        }
    } catch (error) {
        console.error('Mobile health data sync failed:', error);
    }
}

// Helper functions for IndexedDB operations
async function getPendingHealthData() {
    return [];
}

async function clearPendingHealthData() {
    return;
}
