// Smart Health Companion - Mobile JavaScript Application

class MobileHealthCompanion {
    constructor() {
        this.currentLocation = null;
        this.healthData = {
            vitals: [],
            medications: [],
            activities: []
        };
        this.firstAidData = this.initializeFirstAidData();
        this.symptomDatabase = this.initializeSymptomDatabase();
        this.isOnline = navigator.onLine;
        
        this.init();
    }

    init() {
        this.initializeComponents();
        this.setupEventListeners();
        this.loadUserData();
        this.requestLocationPermission();
        this.setupServiceWorker();
        this.setupOfflineDetection();
        this.loadRecentHealthData();
        this.setupNotificationPermission();
    }

    initializeComponents() {
        // Initialize any mobile-specific components
        this.setupBottomNavigation();
        this.setupSwipeGestures();
    }

    setupEventListeners() {
        // SOS Button
        document.getElementById('sos-button').addEventListener('click', () => {
            this.openEmergencyModal();
        });

        // Quick Action Buttons
        document.getElementById('symptom-checker-mobile').addEventListener('click', () => {
            this.openModal('symptom-modal');
        });

        document.getElementById('first-aid-mobile').addEventListener('click', () => {
            this.openModal('first-aid-modal');
        });

        document.getElementById('health-tracker-mobile').addEventListener('click', () => {
            this.openModal('health-tracker-modal');
        });

        document.getElementById('nearby-healthcare-mobile').addEventListener('click', () => {
            this.openNearbyHealthcare();
        });

        // Modal Controls
        document.querySelectorAll('.close-modal').forEach(btn => {
            btn.addEventListener('click', (e) => {
                const modalId = e.target.closest('.close-modal').dataset.modal;
                this.closeModal(modalId);
            });
        });

        // First Aid Categories
        document.querySelectorAll('.first-aid-btn').forEach(btn => {
            btn.addEventListener('click', (e) => {
                const category = e.target.dataset.category;
                this.showFirstAidContent(category);
            });
        });

        // Symptom Checker
        document.getElementById('check-symptoms-mobile').addEventListener('click', () => {
            this.checkSymptomsMobile();
        });

        // Health Tracker
        document.getElementById('save-vitals-mobile').addEventListener('click', () => {
            this.saveVitalsMobile();
        });

        // Emergency Actions
        document.getElementById('call-911').addEventListener('click', () => {
            this.callEmergencyServices();
        });

        document.getElementById('alert-contacts').addEventListener('click', () => {
            this.alertEmergencyContacts();
        });

        document.getElementById('share-location').addEventListener('click', () => {
            this.shareLocation();
        });

        // Bottom Navigation
        document.querySelectorAll('.nav-item').forEach(item => {
            item.addEventListener('click', (e) => {
                const page = e.currentTarget.dataset.page;
                this.navigateToPage(page);
            });
        });

        // Touch events for better mobile interaction
        this.setupTouchEvents();
    }

    setupBottomNavigation() {
        // Handle bottom navigation active states
        const navItems = document.querySelectorAll('.nav-item');
        navItems.forEach(item => {
            item.addEventListener('click', () => {
                navItems.forEach(nav => nav.classList.remove('active'));
                item.classList.add('active');
            });
        });
    }

    setupSwipeGestures() {
        // Add swipe gesture support for modals
        let startX = 0;
        let startY = 0;

        document.addEventListener('touchstart', (e) => {
            startX = e.touches[0].clientX;
            startY = e.touches[0].clientY;
        });

        document.addEventListener('touchend', (e) => {
            const endX = e.changedTouches[0].clientX;
            const endY = e.changedTouches[0].clientY;
            const diffX = startX - endX;
            const diffY = startY - endY;

            // Swipe down to close modal
            if (Math.abs(diffY) > Math.abs(diffX) && diffY > 100) {
                const activeModal = document.querySelector('.mobile-modal.active');
                if (activeModal) {
                    this.closeModal(activeModal.id);
                }
            }
        });
    }

    setupTouchEvents() {
        // Add haptic feedback for supported devices
        document.querySelectorAll('button').forEach(btn => {
            btn.addEventListener('touchstart', () => {
                if (navigator.vibrate) {
                    navigator.vibrate(50); // Short vibration
                }
            });
        });
    }

    // Location Services
    async requestLocationPermission() {
        if ('geolocation' in navigator) {
            try {
                const position = await this.getCurrentPosition();
                this.currentLocation = {
                    latitude: position.coords.latitude,
                    longitude: position.coords.longitude
                };
                console.log('Location obtained:', this.currentLocation);
            } catch (error) {
                console.warn('Location access denied:', error);
                this.showNotification('Location access denied. Some features may not work properly.', 'warning');
            }
        }
    }

    getCurrentPosition() {
        return new Promise((resolve, reject) => {
            navigator.geolocation.getCurrentPosition(resolve, reject, {
                enableHighAccuracy: true,
                timeout: 10000,
                maximumAge: 300000
            });
        });
    }

    // Modal Management
    openModal(modalId) {
        const modal = document.getElementById(modalId);
        if (modal) {
            modal.classList.add('active');
            document.body.style.overflow = 'hidden';
        }
    }

    closeModal(modalId) {
        const modal = document.getElementById(modalId);
        if (modal) {
            modal.classList.remove('active');
            document.body.style.overflow = 'auto';
        }
    }

    // Symptom Checker
    checkSymptomsMobile() {
        const symptoms = document.getElementById('mobile-symptom-input').value.trim().toLowerCase();
        if (!symptoms) {
            this.showNotification('Please enter your symptoms', 'error');
            return;
        }

        this.showLoading(true);
        
        try {
            const results = this.analyzeSymptoms(symptoms);
            this.displayMobileSymptomResults(results);
        } catch (error) {
            console.error('Error checking symptoms:', error);
            this.showNotification('Error checking symptoms. Please try again.', 'error');
        } finally {
            this.showLoading(false);
        }
    }

    displayMobileSymptomResults(results) {
        const container = document.getElementById('mobile-symptom-results');
        
        if (results.length === 0) {
            container.innerHTML = '<p class="no-results">No matching conditions found. Please consult a healthcare professional.</p>';
            return;
        }

        container.innerHTML = results.map(result => `
            <div class="result-item">
                <h4>${result.condition}</h4>
                <p class="symptoms">${result.symptoms.join(', ')}</p>
                <p class="recommendations">${result.recommendations}</p>
                <span class="severity ${result.severity}">${result.severity.toUpperCase()}</span>
            </div>
        `).join('');
    }

    // First Aid Guide
    showFirstAidContent(category) {
        const content = this.firstAidData[category];
        if (!content) return;

        const container = document.getElementById('mobile-first-aid-content');
        container.innerHTML = `
            <div class="first-aid-content">
                <h4>${content.title}</h4>
                <p class="emergency-level">Emergency Level: ${content.emergencyLevel}</p>
                <p class="estimated-time">Estimated Time: ${content.estimatedTime}</p>
                
                <div class="steps">
                    <h5>Steps:</h5>
                    <ol>
                        ${content.steps.map(step => `<li>${step}</li>`).join('')}
                    </ol>
                </div>
                
                ${content.warnings ? `
                    <div class="warnings">
                        <h5>Important Warnings:</h5>
                        <ul>
                            ${content.warnings.map(warning => `<li>${warning}</li>`).join('')}
                        </ul>
                    </div>
                ` : ''}
                
                ${content.whenToSeekHelp ? `
                    <div class="seek-help">
                        <h5>When to Seek Medical Help:</h5>
                        <p>${content.whenToSeekHelp}</p>
                    </div>
                ` : ''}
            </div>
        `;
    }

    // Health Tracker
    saveVitalsMobile() {
        const bp = document.getElementById('mobile-bp').value;
        const hr = parseInt(document.getElementById('mobile-hr').value);
        const temp = parseFloat(document.getElementById('mobile-temp').value);

        if (!bp || !hr || !temp) {
            this.showNotification('Please fill in all vital signs', 'error');
            return;
        }

        const vitals = {
            bloodPressure: bp,
            heartRate: hr,
            temperature: temp,
            timestamp: new Date().toISOString()
        };

        this.healthData.vitals.push(vitals);
        this.saveUserData();
        
        // Clear form
        document.getElementById('mobile-bp').value = '';
        document.getElementById('mobile-hr').value = '';
        document.getElementById('mobile-temp').value = '';

        this.showNotification('Vitals saved successfully', 'success');
        this.closeModal('health-tracker-modal');
        this.loadRecentHealthData();
    }

    // Emergency Functions
    openEmergencyModal() {
        this.openModal('emergency-modal');
    }

    callEmergencyServices() {
        window.open('tel:911', '_self');
    }

    async alertEmergencyContacts() {
        try {
            await this.sendEmergencyAlert();
            this.showNotification('Emergency contacts have been alerted', 'success');
        } catch (error) {
            console.error('Failed to alert contacts:', error);
            this.showNotification('Failed to alert contacts', 'error');
        }
    }

    shareLocation() {
        if (!this.currentLocation) {
            this.showNotification('Location not available', 'error');
            return;
        }

        const message = `Emergency: I need help at this location: ${this.currentLocation.latitude}, ${this.currentLocation.longitude}`;
        
        if (navigator.share) {
            navigator.share({
                title: 'Emergency Location',
                text: message,
                url: `https://maps.google.com/?q=${this.currentLocation.latitude},${this.currentLocation.longitude}`
            });
        } else {
            // Fallback for devices that don't support Web Share API
            navigator.clipboard.writeText(message).then(() => {
                this.showNotification('Location copied to clipboard', 'success');
            });
        }
    }

    async sendEmergencyAlert() {
        const alertData = {
            location: this.currentLocation,
            timestamp: new Date().toISOString(),
            message: 'Emergency SOS alert from mobile app'
        };
        
        console.log('Emergency alert sent:', alertData);
        
        // In real implementation, this would send to emergency services API
        await new Promise(resolve => setTimeout(resolve, 1000));
    }

    // Navigation
    navigateToPage(page) {
        // Handle bottom navigation page switching
        switch (page) {
            case 'home':
                this.showHomePage();
                break;
            case 'health':
                this.showHealthPage();
                break;
            case 'emergency':
                this.openEmergencyModal();
                break;
            case 'profile':
                this.showProfilePage();
                break;
        }
    }

    showHomePage() {
        // Show home content
        document.querySelector('.mobile-main').style.display = 'block';
    }

    showHealthPage() {
        // Show health tracking content
        this.openModal('health-tracker-modal');
    }

    showProfilePage() {
        // Show profile/settings
        this.showNotification('Profile page would open here', 'info');
    }

    // Data Management
    loadRecentHealthData() {
        // Load and display recent health records
        const container = document.getElementById('recent-records-list');
        
        if (this.healthData.vitals.length > 0) {
            const latestVitals = this.healthData.vitals[this.healthData.vitals.length - 1];
            container.innerHTML = `
                <div class="record-item">
                    <div class="record-info">
                        <h4>Latest Vitals</h4>
                        <p>${new Date(latestVitals.timestamp).toLocaleDateString()}</p>
                    </div>
                    <div class="record-value">
                        BP: ${latestVitals.bloodPressure}
                    </div>
                </div>
            `;
        } else {
            container.innerHTML = '<p class="no-data">No recent health records</p>';
        }
    }

    saveUserData() {
        localStorage.setItem('mobileHealthCompanion', JSON.stringify(this.healthData));
    }

    loadUserData() {
        const saved = localStorage.getItem('mobileHealthCompanion');
        if (saved) {
            this.healthData = JSON.parse(saved);
        }
    }

    // Offline Detection
    setupOfflineDetection() {
        window.addEventListener('online', () => {
            this.isOnline = true;
            this.showNotification('Connection restored', 'success');
            document.getElementById('offline-indicator').classList.remove('active');
        });

        window.addEventListener('offline', () => {
            this.isOnline = false;
            this.showNotification('You are offline. Some features may not work.', 'warning');
            document.getElementById('offline-indicator').classList.add('active');
        });

        // Initial check
        if (!this.isOnline) {
            document.getElementById('offline-indicator').classList.add('active');
        }
    }

    // Service Worker
    setupServiceWorker() {
        if ('serviceWorker' in navigator) {
            navigator.serviceWorker.register('/mobile/sw.js')
                .then(registration => {
                    console.log('Mobile Service Worker registered:', registration);
                })
                .catch(error => {
                    console.log('Mobile Service Worker registration failed:', error);
                });
        }
    }

    // Notification Permission
    async setupNotificationPermission() {
        if ('Notification' in window && Notification.permission === 'default') {
            try {
                await Notification.requestPermission();
            } catch (error) {
                console.log('Notification permission denied:', error);
            }
        }
    }

    // Utility Methods
    showLoading(show) {
        const overlay = document.getElementById('loading-overlay');
        if (show) {
            overlay.classList.add('active');
        } else {
            overlay.classList.remove('active');
        }
    }

    showNotification(message, type = 'info') {
        // Create notification element
        const notification = document.createElement('div');
        notification.className = `mobile-notification notification-${type}`;
        notification.textContent = message;
        
        // Style the notification
        Object.assign(notification.style, {
            position: 'fixed',
            top: '80px',
            left: '16px',
            right: '16px',
            padding: '12px 16px',
            borderRadius: '8px',
            color: 'white',
            fontWeight: '500',
            zIndex: '10000',
            boxShadow: '0 4px 12px rgba(0, 0, 0, 0.15)',
            transform: 'translateY(-100%)',
            transition: 'transform 0.3s ease'
        });

        // Set background color based on type
        const colors = {
            success: '#4CAF50',
            error: '#f44336',
            warning: '#FF9800',
            info: '#2196F3'
        };
        notification.style.backgroundColor = colors[type] || colors.info;

        document.body.appendChild(notification);

        // Animate in
        setTimeout(() => {
            notification.style.transform = 'translateY(0)';
        }, 100);

        // Remove after 4 seconds
        setTimeout(() => {
            notification.style.transform = 'translateY(-100%)';
            setTimeout(() => {
                if (document.body.contains(notification)) {
                    document.body.removeChild(notification);
                }
            }, 300);
        }, 4000);
    }

    // Data Initialization (same as main app)
    initializeSymptomDatabase() {
        return [
            {
                condition: 'Common Cold',
                symptoms: ['runny nose', 'sneezing', 'cough', 'sore throat', 'fatigue'],
                recommendations: 'Rest, stay hydrated, use over-the-counter cold remedies',
                severity: 'low'
            },
            {
                condition: 'Flu (Influenza)',
                symptoms: ['fever', 'chills', 'body aches', 'fatigue', 'headache', 'cough'],
                recommendations: 'Rest, stay hydrated, consider antiviral medication if caught early',
                severity: 'medium'
            },
            {
                condition: 'Migraine',
                symptoms: ['severe headache', 'nausea', 'sensitivity to light', 'sensitivity to sound'],
                recommendations: 'Rest in a dark, quiet room, consider pain medication',
                severity: 'medium'
            }
        ];
    }

    initializeFirstAidData() {
        return {
            cpr: {
                title: 'Cardiopulmonary Resuscitation (CPR)',
                emergencyLevel: 'Critical',
                estimatedTime: 'Until help arrives',
                steps: [
                    'Check if the person is responsive',
                    'Call 911 or have someone call for you',
                    'Position the person on their back on a firm surface',
                    'Place the heel of one hand on the center of the chest',
                    'Place the other hand on top and interlock fingers',
                    'Press down hard and fast - 100-120 compressions per minute',
                    'Allow chest to return to normal position between compressions',
                    'Continue until help arrives or person becomes responsive'
                ],
                warnings: [
                    'Only perform CPR if you are trained',
                    'Do not perform on a person with a pulse',
                    'Use an AED if available'
                ],
                whenToSeekHelp: 'Immediately call 911 and begin CPR if the person is unresponsive'
            },
            burns: {
                title: 'Burn Treatment',
                emergencyLevel: 'High',
                estimatedTime: '15-30 minutes',
                steps: [
                    'Remove the person from the source of the burn',
                    'Cool the burn with cool (not cold) running water for 10-15 minutes',
                    'Remove jewelry or clothing near the burn area (unless stuck to skin)',
                    'Cover the burn with a clean, dry cloth or bandage',
                    'Do not break blisters or apply ice directly',
                    'Elevate the burned area if possible'
                ],
                warnings: [
                    'Do not use ice, butter, or oil on burns',
                    'Do not break blisters',
                    'Seek medical help for burns larger than 3 inches'
                ],
                whenToSeekHelp: 'For burns larger than 3 inches, on face/hands/genitals, or if caused by chemicals/electricity'
            },
            bleeding: {
                title: 'Bleeding Control',
                emergencyLevel: 'High',
                estimatedTime: 'Until bleeding stops or help arrives',
                steps: [
                    'Apply direct pressure to the wound with a clean cloth or bandage',
                    'Elevate the injured area above heart level if possible',
                    'If bleeding continues, add more cloth on top (do not remove the first layer)',
                    'Apply pressure to pressure points if direct pressure fails',
                    'Keep the person lying down and warm'
                ],
                warnings: [
                    'Do not remove objects embedded in the wound',
                    'Do not use a tourniquet unless you are trained',
                    'Do not remove blood-soaked bandages'
                ],
                whenToSeekHelp: 'Immediately if bleeding is severe, spurting, or does not stop with direct pressure'
            },
            choking: {
                title: 'Choking Treatment (Heimlich Maneuver)',
                emergencyLevel: 'Critical',
                estimatedTime: 'Until object is expelled or help arrives',
                steps: [
                    'Ask "Are you choking?" If they can speak, encourage them to cough',
                    'Stand behind the person and wrap your arms around their waist',
                    'Make a fist with one hand and place it above the navel',
                    'Grasp your fist with your other hand',
                    'Perform quick, upward thrusts into the abdomen',
                    'Continue until the object is expelled or the person becomes unconscious'
                ],
                warnings: [
                    'Only perform if the person cannot speak or breathe',
                    'Do not perform on pregnant women or very obese people',
                    'Use chest thrusts for pregnant women or very obese people'
                ],
                whenToSeekHelp: 'Immediately if the person becomes unconscious or if Heimlich maneuver fails'
            }
        };
    }

    analyzeSymptoms(symptoms) {
        const results = [];
        const symptomWords = symptoms.split(/\s+/);
        
        for (const condition of this.symptomDatabase) {
            let matchScore = 0;
            for (const word of symptomWords) {
                if (condition.symptoms.some(symptom => 
                    symptom.toLowerCase().includes(word) || word.includes(symptom.toLowerCase())
                )) {
                    matchScore++;
                }
            }
            
            if (matchScore > 0) {
                results.push({
                    ...condition,
                    matchScore: matchScore / condition.symptoms.length
                });
            }
        }
        
        return results.sort((a, b) => b.matchScore - a.matchScore).slice(0, 3);
    }
}

// Initialize the mobile application when DOM is loaded
document.addEventListener('DOMContentLoaded', () => {
    window.mobileApp = new MobileHealthCompanion();
});

// Handle app installation prompt
let deferredPrompt;
window.addEventListener('beforeinstallprompt', (e) => {
    e.preventDefault();
    deferredPrompt = e;
    
    // Show install button or banner
    const installBanner = document.createElement('div');
    installBanner.className = 'install-banner';
    installBanner.innerHTML = `
        <div class="install-content">
            <span>Install Smart Health Companion for quick access</span>
            <button id="install-btn">Install</button>
        </div>
    `;
    
    document.body.appendChild(installBanner);
    
    document.getElementById('install-btn').addEventListener('click', async () => {
        if (deferredPrompt) {
            deferredPrompt.prompt();
            const { outcome } = await deferredPrompt.userChoice;
            console.log(`User response to the install prompt: ${outcome}`);
            deferredPrompt = null;
        }
        document.body.removeChild(installBanner);
    });
});

// Handle app installed
window.addEventListener('appinstalled', (evt) => {
    console.log('Smart Health Companion was installed');
});
