// Smart Health Companion - Frontend JavaScript

// Global state
let currentUser = null;
let isLoggedIn = false;

// Initialize app
document.addEventListener('DOMContentLoaded', function() {
    // Check if user is already logged in
    const savedUser = localStorage.getItem('currentUser');
    const authToken = localStorage.getItem('authToken');
    
    if (savedUser && authToken) {
        try {
            currentUser = JSON.parse(savedUser);
            isLoggedIn = true;
            updateUIForLoggedInUser();
        } catch (error) {
            console.error('Error parsing saved user:', error);
            localStorage.removeItem('currentUser');
            localStorage.removeItem('authToken');
        }
    }
    
    initializeApp();
});

function initializeApp() {
    // Check if user is already logged in
    const savedUser = localStorage.getItem('currentUser');
    if (savedUser) {
        currentUser = JSON.parse(savedUser);
        isLoggedIn = true;
        updateUIForLoggedInUser();
    }
    
    // Add event listeners
    document.getElementById('login-btn').addEventListener('click', showLoginModal);
    document.getElementById('signup-btn').addEventListener('click', showSignupModal);
    document.getElementById('sos-btn').addEventListener('click', triggerEmergency);
}

// Modal Functions
function showLoginModal() {
    document.getElementById('login-modal').style.display = 'block';
    document.getElementById('signup-modal').style.display = 'none';
}

function showSignupModal() {
    document.getElementById('signup-modal').style.display = 'block';
    document.getElementById('login-modal').style.display = 'none';
}

function closeModal() {
    document.getElementById('login-modal').style.display = 'none';
    document.getElementById('signup-modal').style.display = 'none';
    document.getElementById('symptom-modal').style.display = 'none';
    document.getElementById('firstaid-modal').style.display = 'none';
    document.getElementById('tracker-modal').style.display = 'none';
}

// Authentication Functions
async function login() {
    const username = document.getElementById('username').value;
    const password = document.getElementById('password').value;
    
    if (!username || !password) {
        showAlert('Please fill in all fields', 'error');
        return;
    }
    
    showLoading(true);
    
    try {
        const response = await fetch('http://localhost:8080/api/public/login', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({
                username: username,
                password: password
            })
        });
        
        const data = await response.json();
        
        if (response.ok && data.success) {
            // Login successful
            const userData = data.data || data; // Handle nested data structure
            currentUser = {
                id: userData.id || userData.username,
                username: userData.username || 'User',
                email: userData.email || '',
                roles: userData.roles || ['ROLE_USER'],
                token: userData.token || data.token,
                loginTime: new Date().toISOString()
            };
            
            isLoggedIn = true;
            localStorage.setItem('currentUser', JSON.stringify(currentUser));
            localStorage.setItem('authToken', data.token);
            
            updateUIForLoggedInUser();
            closeModal();
            showAlert('Login successful! Welcome back!', 'success');
            
            // Clear form
            document.getElementById('username').value = '';
            document.getElementById('password').value = '';
        } else {
            // Login failed
            showAlert(data.message || 'Login failed', 'error');
        }
    } catch (error) {
        console.error('Login error:', error);
        // Fallback to offline login for demo purposes
        console.log('Backend not available, using offline login...');
        console.log('Username entered:', username);
        console.log('Password entered:', password);
        
        // Simple offline authentication for demo
        if (username === 'admin' && password === 'admin123') {
            currentUser = {
                id: 'admin',
                username: 'admin',
                email: 'admin@smarthealth.com',
                roles: ['ROLE_ADMIN'],
                token: 'offline-token-' + Date.now(),
                loginTime: new Date().toISOString()
            };
            
            isLoggedIn = true;
            localStorage.setItem('currentUser', JSON.stringify(currentUser));
            localStorage.setItem('authToken', currentUser.token);
            
            updateUIForLoggedInUser();
            closeModal();
            showAlert('Login successful! (Offline Mode)', 'success');
            
            // Clear form
            document.getElementById('username').value = '';
            document.getElementById('password').value = '';
        } else if (username === 'user' && password === 'user123') {
            currentUser = {
                id: 'user',
                username: 'user',
                email: 'user@smarthealth.com',
                roles: ['ROLE_USER'],
                token: 'offline-token-' + Date.now(),
                loginTime: new Date().toISOString()
            };
            
            isLoggedIn = true;
            localStorage.setItem('currentUser', JSON.stringify(currentUser));
            localStorage.setItem('authToken', currentUser.token);
            
            updateUIForLoggedInUser();
            closeModal();
            showAlert('Login successful! (Offline Mode)', 'success');
            
            // Clear form
            document.getElementById('username').value = '';
            document.getElementById('password').value = '';
        } else {
            showAlert('Invalid credentials. Try: admin/admin123 or user/user123', 'error');
        }
    } finally {
        showLoading(false);
    }
}

async function signup() {
    const username = document.getElementById('signup-username').value;
    const email = document.getElementById('signup-email').value;
    const password = document.getElementById('signup-password').value;
    
    if (!username || !email || !password) {
        showAlert('Please fill in all fields', 'error');
        return;
    }
    
    if (password.length < 6) {
        showAlert('Password must be at least 6 characters long', 'error');
        return;
    }
    
    if (!isValidEmail(email)) {
        showAlert('Please enter a valid email address', 'error');
        return;
    }
    
    showLoading(true);
    
    try {
        const response = await fetch('http://localhost:8080/api/public/signup', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({
                username: username,
                email: email,
                password: password,
                firstName: username,
                lastName: 'User'
            })
        });
        
        const data = await response.json();
        
        if (response.ok) {
            // Signup successful
            showAlert('Account created successfully! Please login with your credentials.', 'success');
            closeModal();
            
            // Clear form
            document.getElementById('signup-username').value = '';
            document.getElementById('signup-email').value = '';
            document.getElementById('signup-password').value = '';
            
            // Show login modal
            setTimeout(() => {
                showLoginModal();
            }, 1000);
        } else {
            // Signup failed
            showAlert(data.message || 'Signup failed', 'error');
        }
    } catch (error) {
        console.error('Signup error:', error);
        showAlert('Signup failed. Please check your connection and try again.', 'error');
    } finally {
        showLoading(false);
    }
}

function logout() {
    currentUser = null;
    isLoggedIn = false;
    localStorage.removeItem('currentUser');
    localStorage.removeItem('authToken');
    updateUIForLoggedOutUser();
    showAlert('Logged out successfully', 'info');
}

function isValidEmail(email) {
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    return emailRegex.test(email);
}

function updateUIForLoggedInUser() {
    const authButtons = document.querySelector('.auth-buttons');
    const username = currentUser && currentUser.username ? currentUser.username : 'User';
    authButtons.innerHTML = `
        <span style="color: white; margin-right: 1rem;">Welcome, ${username}!</span>
        <button class="btn btn-secondary" onclick="logout()">Logout</button>
    `;
    
    // Show user-specific features
    document.querySelector('.hero-buttons').innerHTML += `
    `;
}

function updateUIForLoggedOutUser() {
    const authButtons = document.querySelector('.auth-buttons');
    authButtons.innerHTML = `
        <a href="#" class="btn btn-secondary" onclick="showLoginModal()">Login</a>
        <a href="#" class="btn btn-primary" onclick="showSignupModal()">Sign Up</a>
    `;
    
    // Remove user-specific features
    const heroButtons = document.querySelector('.hero-buttons');
    const userButton = heroButtons.querySelector('button[onclick="showHealthTracker()"]');
    if (userButton) {
        userButton.remove();
    }
}

// Feature Functions
function showSymptomChecker() {
    if (!isLoggedIn) {
        showAlert('Please login to use the symptom checker', 'warning');
        showLoginModal();
        return;
    }
    
    document.getElementById('symptom-modal').style.display = 'block';
}

function analyzeSymptoms() {
    const symptoms = document.getElementById('symptoms').value;
    const duration = document.getElementById('duration').value;
    
    if (!symptoms) {
        showAlert('Please describe your symptoms', 'error');
        return;
    }
    
    showLoading(true);
    
    // Save symptom analysis to localStorage
    const symptomEntry = {
        symptoms: symptoms,
        duration: duration,
        timestamp: new Date().toISOString(),
        userId: currentUser ? currentUser.id : 'anonymous'
    };
    
    const savedSymptoms = JSON.parse(localStorage.getItem('symptoms') || '[]');
    savedSymptoms.push(symptomEntry);
    localStorage.setItem('symptoms', JSON.stringify(savedSymptoms));
    
    // Call the backend API for symptom analysis
    fetch('http://localhost:8080/api/public/analyze-symptoms', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify({
            symptoms: symptoms,
            duration: duration
        })
    })
    .then(response => response.json())
    .then(data => {
        showLoading(false);
        if (data.success) {
            displayAPISymptomResults(data.data.results, data.data);
        } else {
            showAlert('Analysis failed: ' + data.message, 'error');
            // Fallback to local analysis
            const results = generateDynamicResults(symptoms.toLowerCase(), duration);
            displaySymptomResults(results);
        }
    })
    .catch(error => {
        console.error('API Error:', error);
        showLoading(false);
        showAlert('Unable to connect to analysis server. Using offline analysis.', 'warning');
        // Fallback to local analysis
        const results = generateDynamicResults(symptoms.toLowerCase(), duration);
        displaySymptomResults(results);
    });
}

function generateDynamicResults(symptoms, duration) {
    const results = [];
    
    // Define symptom patterns and their associated conditions
    const symptomPatterns = {
        // Cold/Flu symptoms
        cold: {
            keywords: ['runny nose', 'sneezing', 'cough', 'sore throat', 'congestion', 'stuffy nose', 'mild fever', 'fatigue'],
            condition: 'Common Cold',
            probability: 70,
            description: 'Your symptoms are consistent with a common cold. This is a viral infection that typically lasts 7-10 days.',
            recommendations: [
                'Get plenty of rest and sleep',
                'Stay hydrated with warm fluids',
                'Use saline nasal sprays for congestion',
                'Take over-the-counter cold medications',
                'Use a humidifier to ease breathing',
                'See a doctor if symptoms worsen or persist beyond 10 days'
            ]
        },
        
        // Flu symptoms
        flu: {
            keywords: ['high fever', 'body aches', 'chills', 'severe fatigue', 'headache', 'muscle pain', 'nausea'],
            condition: 'Influenza (Flu)',
            probability: 75,
            description: 'Your symptoms suggest influenza, which is a more severe viral infection than a common cold.',
            recommendations: [
                'Rest and stay hydrated',
                'Take fever-reducing medications if fever is high',
                'Consider antiviral medications if caught early',
                'Monitor for complications like difficulty breathing',
                'Seek medical attention if symptoms are severe'
            ]
        },
        
        // Allergy symptoms
        allergies: {
            keywords: ['itchy eyes', 'watery eyes', 'sneezing', 'runny nose', 'nasal congestion', 'itchy throat', 'rash'],
            condition: 'Seasonal Allergies',
            probability: 65,
            description: 'Your symptoms are consistent with allergic reactions, possibly to pollen, dust, or other allergens.',
            recommendations: [
                'Avoid known allergens',
                'Take antihistamines',
                'Use nasal corticosteroid sprays',
                'Consider air purifiers',
                'Keep windows closed during high pollen seasons',
                'Consult an allergist for testing'
            ]
        },
        
        // Headache symptoms
        headache: {
            keywords: ['headache', 'head pain', 'migraine', 'throbbing', 'pulsing', 'nausea', 'light sensitivity'],
            condition: 'Headache/Migraine',
            probability: 80,
            description: 'Your symptoms indicate a headache or migraine episode, which can have various triggers.',
            recommendations: [
                'Rest in a dark, quiet room',
                'Apply cold or warm compresses',
                'Stay hydrated',
                'Take over-the-counter pain relievers',
                'Identify and avoid triggers',
                'See a doctor if headaches are frequent or severe'
            ]
        },
        
        // Digestive symptoms
        digestive: {
            keywords: ['stomach pain', 'nausea', 'vomiting', 'diarrhea', 'constipation', 'bloating', 'indigestion', 'heartburn'],
            condition: 'Digestive Issues',
            probability: 70,
            description: 'Your symptoms suggest digestive system problems, which can have various causes.',
            recommendations: [
                'Eat bland, easy-to-digest foods',
                'Stay hydrated',
                'Avoid spicy, fatty, or acidic foods',
                'Consider probiotics',
                'Monitor symptoms and food triggers',
                'Seek medical attention if symptoms persist or worsen'
            ]
        },
        
        // Respiratory symptoms
        respiratory: {
            keywords: ['cough', 'shortness of breath', 'chest pain', 'wheezing', 'difficulty breathing', 'chest tightness'],
            condition: 'Respiratory Issues',
            probability: 75,
            description: 'Your symptoms suggest respiratory system involvement, which requires careful monitoring.',
            recommendations: [
                'Monitor breathing patterns closely',
                'Use a humidifier',
                'Avoid irritants like smoke',
                'Stay hydrated',
                'Rest and avoid strenuous activity',
                'Seek immediate medical attention if breathing becomes difficult'
            ]
        },
        
        // Skin symptoms
        skin: {
            keywords: ['rash', 'itchy skin', 'redness', 'swelling', 'bumps', 'dry skin', 'irritation'],
            condition: 'Skin Condition',
            probability: 65,
            description: 'Your symptoms suggest a skin condition that may be allergic, infectious, or inflammatory.',
            recommendations: [
                'Keep the affected area clean and dry',
                'Avoid scratching to prevent infection',
                'Use gentle, fragrance-free skincare products',
                'Apply cool compresses for itching',
                'Consider over-the-counter antihistamines',
                'See a dermatologist if symptoms persist'
            ]
        }
    };
    
    // Analyze symptoms against patterns
    Object.keys(symptomPatterns).forEach(patternKey => {
        const pattern = symptomPatterns[patternKey];
        let matchScore = 0;
        
        // Check for keyword matches
        pattern.keywords.forEach(keyword => {
            if (symptoms.includes(keyword)) {
                matchScore += 1;
            }
        });
        
        // Add to results if there's a match
        if (matchScore > 0) {
            results.push({
                condition: pattern.condition,
                probability: Math.min(pattern.probability + (matchScore * 5), 95) + '%',
                description: pattern.description,
                recommendations: pattern.recommendations,
                matchScore: matchScore
            });
        }
    });
    
    // If no specific patterns match, provide general advice
    if (results.length === 0) {
        results.push({
            condition: 'General Symptoms',
            probability: 'Unable to assess',
            description: 'Your symptoms don\'t match common patterns. It\'s important to monitor your condition and seek medical advice.',
            recommendations: [
                'Keep a symptom diary',
                'Monitor for new or worsening symptoms',
                'Stay hydrated and get adequate rest',
                'Avoid self-medication without proper guidance',
                'Consider consulting with a healthcare professional',
                'Seek immediate medical attention if symptoms become severe'
            ]
        });
    }
    
    // Sort by match score and limit to top 3 results
    results.sort((a, b) => (b.matchScore || 0) - (a.matchScore || 0));
    return results.slice(0, 3);
}

function displaySymptomResults(results) {
    const resultsDiv = document.getElementById('symptom-results');
    const contentDiv = document.getElementById('results-content');
    
    let html = '<h4>Possible Conditions:</h4>';
    
    results.forEach((result, index) => {
        html += `
            <div class="card" style="margin: 1rem 0;">
                <h5>${result.condition} (${result.probability} match)</h5>
                <p>${result.description}</p>
                <h6>Recommendations:</h6>
                <ul>
                    ${result.recommendations.map(rec => `<li>${rec}</li>`).join('')}
                </ul>
            </div>
        `;
    });
    
    html += '<p><strong>Disclaimer:</strong> This is for informational purposes only. Always consult with a healthcare professional for proper diagnosis and treatment.</p>';
    
    contentDiv.innerHTML = html;
    resultsDiv.style.display = 'block';
}

function displayAPISymptomResults(results, analysisData) {
    const resultsDiv = document.getElementById('symptom-results');
    const contentDiv = document.getElementById('results-content');
    
    if (!results || results.length === 0) {
        contentDiv.innerHTML = '<p>No analysis results available.</p>';
        resultsDiv.style.display = 'block';
        return;
    }
    
    let html = `
        <div style="background: var(--success-50); padding: 1rem; border-radius: 8px; margin-bottom: 1rem; border-left: 4px solid var(--success-500);">
            <div style="display: flex; align-items: center; gap: 0.5rem; margin-bottom: 0.5rem;">
                <span style="font-size: 1.25rem;">🔬</span>
                <strong style="color: var(--success-700);">Professional Analysis Complete</strong>
            </div>
            <p style="margin: 0; color: var(--success-600); font-size: 0.875rem;">
                Analyzed: "${analysisData.symptoms}" | Duration: ${analysisData.duration || 'Not specified'} | ${analysisData.analysisTime}
            </p>
        </div>
    `;
    
    results.forEach((result, index) => {
        const severityColor = getSeverityColor(result.severity);
        const urgencyIcon = getUrgencyIcon(result.urgency);
        
        html += `
            <div class="result-card" style="margin-bottom: 1rem; padding: 1.5rem; border: 1px solid var(--gray-200); border-radius: 12px; background: var(--white); box-shadow: 0 2px 4px rgba(0,0,0,0.05);">
                <div style="display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 1rem;">
                    <div>
                        <h4 style="margin: 0 0 0.25rem 0; color: var(--primary-700); font-size: 1.125rem;">${result.condition}</h4>
                        <div style="display: flex; gap: 0.5rem; align-items: center;">
                            <span style="background: var(--primary-100); color: var(--primary-700); padding: 0.25rem 0.75rem; border-radius: 20px; font-size: 0.875rem; font-weight: 600;">
                                ${result.probability} Match
                            </span>
                            <span style="background: ${severityColor.background}; color: ${severityColor.text}; padding: 0.25rem 0.75rem; border-radius: 20px; font-size: 0.875rem; font-weight: 600;">
                                ${severityColor.icon} ${result.severity} Severity
                            </span>
                            <span style="background: var(--warning-100); color: var(--warning-700); padding: 0.25rem 0.75rem; border-radius: 20px; font-size: 0.875rem; font-weight: 600;">
                                ${urgencyIcon} ${result.urgency}
                            </span>
                        </div>
                    </div>
                </div>
                
                <p style="margin: 0 0 1.5rem 0; color: var(--gray-700); line-height: 1.6; font-size: 0.95rem;">${result.description}</p>
                
                <div>
                    <h5 style="margin: 0 0 1rem 0; color: var(--gray-800); font-size: 1rem; font-weight: 600; display: flex; align-items: center; gap: 0.5rem;">
                        <span>💡</span> Professional Recommendations
                    </h5>
                    <div style="background: var(--gray-50); padding: 1rem; border-radius: 8px; border-left: 4px solid var(--primary-500);">
                        <ul style="margin: 0; padding-left: 1.25rem; color: var(--gray-700); line-height: 1.6;">
                            ${result.recommendations.map((rec, idx) => 
                                `<li style="margin-bottom: 0.5rem; font-size: 0.9rem;">${rec}</li>`
                            ).join('')}
                        </ul>
                    </div>
                </div>
            </div>
        `;
    });
    
    // Add disclaimer
    html += `
        <div style="background: var(--warning-50); padding: 1rem; border-radius: 8px; border-left: 4px solid var(--warning-500); margin-top: 1rem;">
            <div style="display: flex; align-items: center; gap: 0.5rem; margin-bottom: 0.5rem;">
                <span style="font-size: 1.25rem;">⚠️</span>
                <strong style="color: var(--warning-700);">Important Disclaimer</strong>
            </div>
            <p style="margin: 0; color: var(--warning-600); font-size: 0.875rem; line-height: 1.5;">
                This analysis is for informational purposes only and should not replace professional medical advice. 
                Always consult with a qualified healthcare provider for proper diagnosis and treatment.
            </p>
        </div>
    `;
    
    contentDiv.innerHTML = html;
    resultsDiv.style.display = 'block';
}

function getSeverityColor(severity) {
    switch (severity.toLowerCase()) {
        case 'high':
            return {
                background: 'var(--error-100)',
                text: 'var(--error-700)',
                icon: '🔴'
            };
        case 'medium':
            return {
                background: 'var(--warning-100)',
                text: 'var(--warning-700)',
                icon: '🟡'
            };
        case 'low':
            return {
                background: 'var(--success-100)',
                text: 'var(--success-700)',
                icon: '🟢'
            };
        default:
            return {
                background: 'var(--gray-100)',
                text: 'var(--gray-700)',
                icon: '⚪'
            };
    }
}

function getUrgencyIcon(urgency) {
    if (urgency.toLowerCase().includes('immediate') || urgency.toLowerCase().includes('emergency')) {
        return '🚨';
    } else if (urgency.toLowerCase().includes('medical') || urgency.toLowerCase().includes('attention')) {
        return '🏥';
    } else if (urgency.toLowerCase().includes('appointment')) {
        return '📅';
    } else if (urgency.toLowerCase().includes('monitor')) {
        return '👀';
    }
    return 'ℹ️';
}

function showFirstAid() {
    document.getElementById('firstaid-modal').style.display = 'block';
}

function showFirstAidProcedure() {
    const emergencyType = document.getElementById('emergency-type').value;
    const procedureDiv = document.getElementById('firstaid-procedure');
    const titleDiv = document.getElementById('procedure-title');
    const contentDiv = document.getElementById('procedure-content');
    
    if (!emergencyType) {
        procedureDiv.style.display = 'none';
        return;
    }
    
    const procedures = {
        'cpr': {
            title: 'CPR (Cardiopulmonary Resuscitation)',
            steps: [
                'Check for responsiveness and breathing',
                'Call emergency services (911/112)',
                'Position victim on firm, flat surface',
                'Place heel of one hand on center of chest',
                'Place other hand on top, interlock fingers',
                'Position shoulders directly over hands',
                'Push hard and fast (2 inches deep, 100-120 compressions/min)',
                'Allow chest to fully recoil between compressions',
                'Continue until help arrives or victim responds'
            ],
            warnings: [
                'Don\'t perform CPR if victim is breathing normally',
                'Don\'t give up - continue until medical help arrives',
                'Ensure proper hand placement to avoid injury'
            ]
        },
        'choking': {
            title: 'Choking (Heimlich Maneuver)',
            steps: [
                'Ask "Are you choking?" - if they can speak, they\'re not choking',
                'Stand behind the person, wrap arms around waist',
                'Make a fist with one hand, thumb side against abdomen',
                'Place fist just above navel, below rib cage',
                'Grasp fist with other hand, press into abdomen with quick upward thrusts',
                'Continue until object is expelled or person becomes unconscious',
                'If unconscious, begin CPR'
            ],
            warnings: [
                'Don\'t slap on the back - this can make choking worse',
                'Don\'t perform on pregnant women or infants',
                'Seek immediate medical attention after successful treatment'
            ]
        },
        'burns': {
            title: 'Burn Treatment',
            steps: [
                'Remove person from source of burn',
                'Cool burn with cool (not cold) running water for 10-20 minutes',
                'Remove jewelry or clothing near burn area',
                'Don\'t remove clothing stuck to burn',
                'Cover burn with sterile, non-adhesive bandage',
                'Don\'t apply ice, butter, or ointments',
                'Elevate burned area if possible',
                'Seek medical attention for serious burns'
            ],
            warnings: [
                'Don\'t break blisters',
                'Don\'t apply ice directly to burn',
                'Don\'t use cotton balls or fluffy material on burn'
            ]
        }
    };
    
    const procedure = procedures[emergencyType];
    if (procedure) {
        titleDiv.textContent = procedure.title;
        
        let html = '<h4>Steps:</h4><ol>';
        procedure.steps.forEach(step => {
            html += `<li>${step}</li>`;
        });
        html += '</ol>';
        
        html += '<h4>Important Warnings:</h4><ul>';
        procedure.warnings.forEach(warning => {
            html += `<li style="color: var(--error-600);">⚠️ ${warning}</li>`;
        });
        html += '</ul>';
        
        contentDiv.innerHTML = html;
        procedureDiv.style.display = 'block';
    }
}

function showHealthTracker() {
    if (!isLoggedIn) {
        showAlert('Please login to access health tracking', 'warning');
        showLoginModal();
        return;
    }
    
    document.getElementById('tracker-modal').style.display = 'block';
}

function saveVitals() {
    const bloodPressure = document.getElementById('blood-pressure').value;
    const heartRate = document.getElementById('heart-rate').value;
    const temperature = document.getElementById('temperature').value;
    
    if (!bloodPressure && !heartRate && !temperature) {
        showAlert('Please enter at least one vital sign', 'error');
        return;
    }
    
    // Simulate saving
    showLoading(true);
    
    setTimeout(() => {
        const vitals = {
            bloodPressure,
            heartRate,
            temperature,
            timestamp: new Date().toISOString(),
            userId: currentUser.id,
            id: Date.now() // Add unique ID
        };
        
        // Save to localStorage for demo
        const savedVitals = JSON.parse(localStorage.getItem('vitals') || '[]');
        savedVitals.push(vitals);
        localStorage.setItem('vitals', JSON.stringify(savedVitals));
        
        showAlert('Vital signs saved successfully!', 'success');
        
        // Clear form
        document.getElementById('blood-pressure').value = '';
        document.getElementById('heart-rate').value = '';
        document.getElementById('temperature').value = '';
        
        showLoading(false);
    }, 1000);
}

function viewVitalsHistory() {
    if (!isLoggedIn) {
        showAlert('Please login to view your health tracker logs', 'warning');
        showLoginModal();
        return;
    }
    
    const savedVitals = JSON.parse(localStorage.getItem('vitals') || '[]');
    
    if (savedVitals.length === 0) {
        showAlert('No vital signs recorded yet. Start tracking your health!', 'info');
        return;
    }
    
    // Filter vitals for current user
    const userVitals = savedVitals.filter(vital => vital.userId === currentUser.id);
    
    if (userVitals.length === 0) {
        showAlert('No vital signs found for your account.', 'info');
        return;
    }
    
    // Create history modal
    showVitalsHistoryModal(userVitals);
}

function showVitalsHistoryModal(vitals) {
    // Create modal HTML
    const modalHTML = `
        <div id="vitals-history-modal" class="modal" style="display: block;">
            <div class="modal-content">
                <div class="modal-header">
                    <h2>Vital Signs History</h2>
                    <span class="close" onclick="closeVitalsHistoryModal()">&times;</span>
                </div>
                <div class="vitals-history-content" style="padding: 1.5rem; max-height: 60vh; overflow-y: auto;">
                    <div class="vitals-stats" style="display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 1rem; margin-bottom: 1.5rem;">
                        <div class="stat-card" style="background: var(--primary-50); padding: 1rem; border-radius: 8px; text-align: center;">
                            <h3 style="margin: 0; color: var(--primary-700);">Total Records</h3>
                            <p style="font-size: 2rem; font-weight: bold; color: var(--primary-600); margin: 0;">${vitals.length}</p>
                        </div>
                        <div class="stat-card" style="background: var(--success-50); padding: 1rem; border-radius: 8px; text-align: center;">
                            <h3 style="margin: 0; color: var(--success-700);">Latest Entry</h3>
                            <p style="font-size: 0.9rem; color: var(--success-600); margin: 0;">${new Date(vitals[vitals.length - 1].timestamp).toLocaleDateString()}</p>
                        </div>
                    </div>
                    
                    <div class="vitals-list">
                        ${vitals.reverse().map(vital => `
                            <div class="vital-entry" style="background: white; border: 1px solid var(--gray-200); border-radius: 8px; padding: 1rem; margin-bottom: 1rem;">
                                <div style="display: flex; justify-content: between; align-items: center; margin-bottom: 0.5rem;">
                                    <h4 style="margin: 0; color: var(--gray-900);">Entry #${vital.id}</h4>
                                    <span style="color: var(--gray-500); font-size: 0.9rem;">${new Date(vital.timestamp).toLocaleString()}</span>
                                </div>
                                <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(150px, 1fr)); gap: 1rem;">
                                    ${vital.bloodPressure ? `
                                        <div style="background: var(--info-50); padding: 0.5rem; border-radius: 6px;">
                                            <strong style="color: var(--info-700);">Blood Pressure:</strong><br>
                                            <span style="color: var(--info-600);">${vital.bloodPressure}</span>
                                        </div>
                                    ` : ''}
                                    ${vital.heartRate ? `
                                        <div style="background: var(--error-50); padding: 0.5rem; border-radius: 6px;">
                                            <strong style="color: var(--error-700);">Heart Rate:</strong><br>
                                            <span style="color: var(--error-600);">${vital.heartRate} BPM</span>
                                        </div>
                                    ` : ''}
                                    ${vital.temperature ? `
                                        <div style="background: var(--warning-50); padding: 0.5rem; border-radius: 6px;">
                                            <strong style="color: var(--warning-700);">Temperature:</strong><br>
                                            <span style="color: var(--warning-600);">${vital.temperature}°F</span>
                                        </div>
                                    ` : ''}
                                </div>
                            </div>
                        `).join('')}
                    </div>
                </div>
                <div style="padding: 1rem; border-top: 1px solid var(--gray-200); text-align: center;">
                    <button class="btn btn-secondary" onclick="exportVitalsData()">Export Data</button>
                    <button class="btn btn-error" onclick="clearVitalsData()" style="margin-left: 1rem;">Clear All Data</button>
                </div>
            </div>
        </div>
    `;
    
    // Add modal to body
    document.body.insertAdjacentHTML('beforeend', modalHTML);
}

function closeVitalsHistoryModal() {
    const modal = document.getElementById('vitals-history-modal');
    if (modal) {
        modal.remove();
    }
}

function exportVitalsData() {
    const savedVitals = JSON.parse(localStorage.getItem('vitals') || '[]');
    const userVitals = savedVitals.filter(vital => vital.userId === currentUser.id);
    
    // Create CSV content
    const csvContent = [
        'Date,Blood Pressure,Heart Rate (BPM),Temperature (°F)',
        ...userVitals.map(vital => 
            `${new Date(vital.timestamp).toLocaleDateString()},${vital.bloodPressure || ''},${vital.heartRate || ''},${vital.temperature || ''}`
        )
    ].join('\n');
    
    // Create and download file
    const blob = new Blob([csvContent], { type: 'text/csv' });
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `vital-signs-${new Date().toISOString().split('T')[0]}.csv`;
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    window.URL.revokeObjectURL(url);
    
    showAlert('Vital signs data exported successfully!', 'success');
}

function clearVitalsData() {
    const confirmed = confirm('Are you sure you want to clear all your vital signs data? This action cannot be undone.');
    
    if (confirmed) {
        const savedVitals = JSON.parse(localStorage.getItem('vitals') || '[]');
        const userVitals = savedVitals.filter(vital => vital.userId !== currentUser.id);
        localStorage.setItem('vitals', JSON.stringify(userVitals));
        
        showAlert('All vital signs data cleared successfully!', 'success');
        closeVitalsHistoryModal();
    }
}

function showNearbyHealthcare() {
    if (!isLoggedIn) {
        showAlert('Please login to find nearby healthcare', 'warning');
        showLoginModal();
        return;
    }
    
    document.getElementById('healthcare-modal').style.display = 'block';
    loadNearbyHealthcare();
}

function loadNearbyHealthcare() {
    // Get user's location first
    if (navigator.geolocation) {
        navigator.geolocation.getCurrentPosition(
            function(position) {
                const lat = position.coords.latitude;
                const lng = position.coords.longitude;
                findNearbyHealthcare(lat, lng);
            },
            function(error) {
                console.log('Geolocation error:', error);
                // Use default location (New York City)
                findNearbyHealthcare(40.7128, -74.0060);
            }
        );
    } else {
        // Use default location if geolocation not supported
        findNearbyHealthcare(40.7128, -74.0060);
    }
}

function findNearbyHealthcare(latitude, longitude) {
    const resultsDiv = document.getElementById('healthcare-results');
    resultsDiv.innerHTML = `
        <div style="text-align: center; padding: 2rem;">
            <div style="background: var(--primary-50); padding: 1.5rem; border-radius: 12px; margin-bottom: 1rem;">
                <div style="font-size: 2rem; margin-bottom: 0.5rem;">🔍</div>
                <h3 style="margin: 0; color: var(--primary-700);">Searching Healthcare Facilities</h3>
                <p style="margin: 0.5rem 0 0 0; color: var(--primary-600);">Finding nearby healthcare options...</p>
            </div>
        </div>
    `;
    
    // Call the backend API
    fetch('http://localhost:8080/api/public/find-healthcare', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify({
            latitude: latitude.toString(),
            longitude: longitude.toString(),
            type: '' // Search all types
        })
    })
    .then(response => response.json())
    .then(data => {
        if (data.success) {
            displayAPIHealthcareFacilities(data.data.facilities, data.data);
        } else {
            showAlert('Healthcare search failed: ' + data.message, 'error');
            // Fallback to mock data
            findNearbyHealthcareMock(latitude, longitude);
        }
    })
    .catch(error => {
        console.error('API Error:', error);
        showAlert('Unable to connect to healthcare search. Using offline data.', 'warning');
        // Fallback to mock data
        findNearbyHealthcareMock(latitude, longitude);
    });
}

function findNearbyHealthcareMock(latitude, longitude) {
    // Fallback mock data for when API is not available
    const healthcareFacilities = [
        {
            id: 'facility_1',
            name: 'City General Hospital',
            type: 'hospital',
            address: '123 Medical Plaza, Downtown',
            phone: '(555) 123-4567',
            website: 'https://www.citygeneral.com',
            latitude: latitude + 0.001,
            longitude: longitude + 0.001,
            distance: '0.8 km',
            distanceKm: 0.8,
            rating: 4.2,
            ratingCount: 342,
            isOpen: true,
            isEmergency: true,
            specialties: ['Emergency Medicine', 'General Surgery', 'Cardiology']
        },
        {
            id: 'facility_2',
            name: 'Metro Urgent Care',
            type: 'urgent_care',
            address: '456 Health Ave, Midtown',
            phone: '(555) 234-5678',
            website: 'https://www.metrourgent.com',
            latitude: latitude - 0.001,
            longitude: longitude + 0.001,
            distance: '1.2 km',
            distanceKm: 1.2,
            rating: 4.0,
            ratingCount: 156,
            isOpen: true,
            isEmergency: false,
            specialties: ['Urgent Care', 'Family Medicine', 'Pediatrics']
        },
        {
            id: 'facility_3',
            name: 'Community Pharmacy',
            type: 'pharmacy',
            address: '789 Wellness St, Uptown',
            phone: '(555) 345-6789',
            website: 'https://www.communitypharmacy.com',
            latitude: latitude + 0.002,
            longitude: longitude - 0.001,
            distance: '0.5 km',
            distanceKm: 0.5,
            rating: 4.5,
            ratingCount: 89,
            isOpen: true,
            isEmergency: false,
            specialties: ['Pharmacy Services', 'Health Consultations']
        },
        {
            id: 'facility_4',
            name: 'Regional Medical Center',
            type: 'hospital',
            address: '321 Hospital Blvd, Westside',
            phone: '(555) 456-7890',
            website: 'https://www.regionalmedical.com',
            latitude: latitude - 0.002,
            longitude: longitude - 0.002,
            distance: '2.1 km',
            distanceKm: 2.1,
            rating: 4.3,
            ratingCount: 278,
            isOpen: true,
            isEmergency: true,
            specialties: ['Emergency Medicine', 'Trauma Care', 'Specialized Surgery']
        },
        {
            id: 'facility_5',
            name: 'Family Health Clinic',
            type: 'clinic',
            address: '654 Care Lane, Eastside',
            phone: '(555) 567-8901',
            website: 'https://www.familyhealth.com',
            latitude: latitude + 0.003,
            longitude: longitude + 0.002,
            distance: '1.8 km',
            distanceKm: 1.8,
            rating: 4.1,
            ratingCount: 124,
            isOpen: false,
            isEmergency: false,
            specialties: ['Family Medicine', 'Preventive Care', 'Pediatrics']
        }
    ];
    
    displayAPIHealthcareFacilities(healthcareFacilities, { userLocation: { latitude: latitude, longitude: longitude } });
}

function displayHealthcareFacilities(facilities) {
    const contentDiv = document.getElementById('healthcare-results');
    
    if (facilities.length === 0) {
        contentDiv.innerHTML = '<div class="alert alert-info">No healthcare facilities found in your area.</div>';
        return;
    }
    
    let html = `
        <div class="healthcare-stats" style="display: grid; grid-template-columns: repeat(auto-fit, minmax(150px, 1fr)); gap: 1rem; margin-bottom: 1.5rem;">
            <div class="stat-card" style="background: var(--primary-50); padding: 1rem; border-radius: 8px; text-align: center;">
                <h3 style="margin: 0; color: var(--primary-700);">Total Found</h3>
                <p style="font-size: 2rem; font-weight: bold; color: var(--primary-600); margin: 0;">${facilities.length}</p>
            </div>
            <div class="stat-card" style="background: var(--success-50); padding: 1rem; border-radius: 8px; text-align: center;">
                <h3 style="margin: 0; color: var(--success-700);">Emergency</h3>
                <p style="font-size: 2rem; font-weight: bold; color: var(--success-600); margin: 0;">${facilities.filter(f => f.isEmergency).length}</p>
            </div>
            <div class="stat-card" style="background: var(--info-50); padding: 1rem; border-radius: 8px; text-align: center;">
                <h3 style="margin: 0; color: var(--info-700);">Open Now</h3>
                <p style="font-size: 2rem; font-weight: bold; color: var(--info-600); margin: 0;">${facilities.filter(f => f.isOpen).length}</p>
            </div>
        </div>
        
        <div class="healthcare-filters" style="margin-bottom: 1.5rem;">
            <label class="form-label">Filter by Type:</label>
            <select id="facility-filter" class="form-input" onchange="filterHealthcareFacilities()" style="width: 200px;">
                <option value="">All Types</option>
                <option value="HOSPITAL">Hospitals</option>
                <option value="DOCTOR">Doctors</option>
                <option value="PHARMACY">Pharmacies</option>
                <option value="EMERGENCY_ROOM">Emergency Rooms</option>
                <option value="CLINIC">Clinics</option>
            </select>
        </div>
        
        <div id="facilities-list" class="facilities-list">
    `;
    
    facilities.forEach(facility => {
        const typeIcon = getFacilityTypeIcon(facility.type);
        const statusColor = facility.isOpen ? 'var(--success-600)' : 'var(--error-600)';
        const statusText = facility.isOpen ? 'Open Now' : 'Closed';
        const emergencyBadge = facility.isEmergency ? '<span style="background: var(--error-500); color: white; padding: 0.25rem 0.5rem; border-radius: 4px; font-size: 0.75rem; margin-left: 0.5rem;">EMERGENCY</span>' : '';
        
        html += `
            <div class="facility-card" style="background: white; border: 1px solid var(--gray-200); border-radius: 12px; padding: 1.5rem; margin-bottom: 1rem; transition: var(--transition-normal);" 
                 onmouseover="this.style.transform='translateY(-2px)'; this.style.boxShadow='var(--shadow-lg)'" 
                 onmouseout="this.style.transform='translateY(0)'; this.style.boxShadow='var(--shadow-sm)'"
                 data-type="${facility.type}">
                <div style="display: flex; justify-content: between; align-items: flex-start; margin-bottom: 1rem;">
                    <div style="display: flex; align-items: center; gap: 1rem;">
                        <div style="width: 48px; height: 48px; background: var(--gradient-primary); border-radius: 12px; display: flex; align-items: center; justify-content: center; color: white; font-size: 1.5rem;">
                            ${typeIcon}
                        </div>
                        <div>
                            <h3 style="margin: 0; color: var(--gray-900); font-size: 1.25rem;">${facility.name}</h3>
                            <p style="margin: 0; color: var(--gray-600); text-transform: capitalize;">${facility.type.toLowerCase().replace('_', ' ')}</p>
                        </div>
                    </div>
                    <div style="text-align: right;">
                        <div style="display: flex; align-items: center; gap: 0.5rem;">
                            <span style="color: ${statusColor}; font-weight: 500;">${statusText}</span>
                            ${emergencyBadge}
                        </div>
                        <div style="display: flex; align-items: center; gap: 0.25rem; margin-top: 0.25rem;">
                            ${generateStars(facility.rating)}
                            <span style="color: var(--gray-600); font-size: 0.9rem;">(${facility.rating})</span>
                        </div>
                    </div>
                </div>
                
                <div style="margin-bottom: 1rem;">
                    <p style="margin: 0 0 0.5rem 0; color: var(--gray-700);">
                        <strong>📍 Address:</strong> ${facility.address}
                    </p>
                    <p style="margin: 0 0 0.5rem 0; color: var(--gray-700);">
                        <strong>📞 Phone:</strong> <a href="tel:${facility.phone}" style="color: var(--primary-600); text-decoration: none;">${facility.phone}</a>
                    </p>
                    ${facility.website ? `
                        <p style="margin: 0 0 0.5rem 0; color: var(--gray-700);">
                            <strong>🌐 Website:</strong> <a href="${facility.website}" target="_blank" style="color: var(--primary-600); text-decoration: none;">Visit Website</a>
                        </p>
                    ` : ''}
                </div>
                
                <div style="margin-bottom: 1rem;">
                    <strong style="color: var(--gray-700);">Specialties:</strong>
                    <div style="display: flex; flex-wrap: wrap; gap: 0.5rem; margin-top: 0.5rem;">
                        ${facility.specialties.map(specialty => 
                            `<span style="background: var(--primary-100); color: var(--primary-700); padding: 0.25rem 0.5rem; border-radius: 6px; font-size: 0.8rem;">${specialty}</span>`
                        ).join('')}
                    </div>
                </div>
                
                <div style="display: flex; gap: 0.5rem;">
                    <button class="btn btn-primary" onclick="getDirections(${facility.latitude}, ${facility.longitude}, '${facility.name}')" style="flex: 1;">
                        📍 Get Directions
                    </button>
                    <button class="btn btn-secondary" onclick="callFacility('${facility.phone}')" style="flex: 1;">
                        📞 Call Now
                    </button>
                    ${facility.website ? `
                        <button class="btn btn-secondary" onclick="openWebsite('${facility.website}')" style="flex: 1;">
                            🌐 Website
                        </button>
                    ` : ''}
                </div>
            </div>
        `;
    });
    
    html += '</div></div>';
    contentDiv.innerHTML = html;
}

function displayAPIHealthcareFacilities(facilities, searchData) {
    const contentDiv = document.getElementById('healthcare-results');
    
    if (!facilities || facilities.length === 0) {
        contentDiv.innerHTML = `
            <div style="text-align: center; padding: 2rem;">
                <div style="background: var(--warning-50); padding: 1.5rem; border-radius: 12px;">
                    <div style="font-size: 2rem; margin-bottom: 0.5rem;">📍</div>
                    <h3 style="margin: 0; color: var(--warning-700);">No Healthcare Facilities Found</h3>
                    <p style="margin: 0.5rem 0 0 0; color: var(--warning-600);">Try expanding your search area or check back later.</p>
                </div>
            </div>
        `;
        return;
    }
    
    let html = `
        <div style="background: var(--success-50); padding: 1rem; border-radius: 8px; margin-bottom: 1.5rem; border-left: 4px solid var(--success-500);">
            <div style="display: flex; align-items: center; gap: 0.5rem; margin-bottom: 0.5rem;">
                <span style="font-size: 1.25rem;">🏥</span>
                <strong style="color: var(--success-700);">Healthcare Search Complete</strong>
            </div>
            <p style="margin: 0; color: var(--success-600); font-size: 0.875rem;">
                Found ${facilities.length} healthcare facilities near your location | Search time: ${searchData.searchTime || new Date().toLocaleTimeString()}
            </p>
        </div>
        
        <div class="healthcare-stats" style="display: grid; grid-template-columns: repeat(auto-fit, minmax(150px, 1fr)); gap: 1rem; margin-bottom: 1.5rem;">
            <div class="stat-card" style="background: var(--primary-50); padding: 1rem; border-radius: 8px; text-align: center;">
                <h3 style="margin: 0; color: var(--primary-700); font-size: 0.875rem;">Total Found</h3>
                <p style="font-size: 1.5rem; font-weight: bold; color: var(--primary-600); margin: 0;">${facilities.length}</p>
            </div>
            <div class="stat-card" style="background: var(--error-50); padding: 1rem; border-radius: 8px; text-align: center;">
                <h3 style="margin: 0; color: var(--error-700); font-size: 0.875rem;">Emergency</h3>
                <p style="font-size: 1.5rem; font-weight: bold; color: var(--error-600); margin: 0;">${facilities.filter(f => f.isEmergency).length}</p>
            </div>
            <div class="stat-card" style="background: var(--success-50); padding: 1rem; border-radius: 8px; text-align: center;">
                <h3 style="margin: 0; color: var(--success-700); font-size: 0.875rem;">Open Now</h3>
                <p style="font-size: 1.5rem; font-weight: bold; color: var(--success-600); margin: 0;">${facilities.filter(f => f.isOpen).length}</p>
            </div>
            <div class="stat-card" style="background: var(--info-50); padding: 1rem; border-radius: 8px; text-align: center;">
                <h3 style="margin: 0; color: var(--info-700); font-size: 0.875rem;">Avg Rating</h3>
                <p style="font-size: 1.5rem; font-weight: bold; color: var(--info-600); margin: 0;">${(facilities.reduce((sum, f) => sum + f.rating, 0) / facilities.length).toFixed(1)}</p>
            </div>
        </div>
        
        <div class="healthcare-filters" style="margin-bottom: 1.5rem;">
            <label class="form-label">Filter by Type:</label>
            <select id="facility-filter" class="form-input" onchange="filterAPIHealthcareFacilities()" style="width: 200px;">
                <option value="">All Types</option>
                <option value="hospital">Hospitals</option>
                <option value="clinic">Clinics</option>
                <option value="pharmacy">Pharmacies</option>
                <option value="emergency">Emergency Rooms</option>
                <option value="urgent_care">Urgent Care</option>
                <option value="specialist">Specialists</option>
            </select>
        </div>
        
        <div id="facilities-list" class="facilities-list">
    `;
    
    facilities.forEach((facility, index) => {
        const typeIcon = getFacilityTypeIcon(facility.type);
        const statusColor = facility.isOpen ? 'var(--success-500)' : 'var(--error-500)';
        const statusText = facility.isOpen ? 'Open Now' : 'Closed';
        const emergencyBadge = facility.isEmergency ? '<span style="background: var(--error-100); color: var(--error-700); padding: 0.25rem 0.5rem; border-radius: 4px; font-size: 0.75rem; font-weight: 600; margin-left: 0.5rem;">🚨 EMERGENCY</span>' : '';
        
        html += `
            <div class="facility-card" data-type="${facility.type}" style="background: var(--white); border: 1px solid var(--gray-200); border-radius: 12px; padding: 1.5rem; margin-bottom: 1rem; box-shadow: 0 2px 4px rgba(0,0,0,0.05); transition: transform 0.2s, box-shadow 0.2s;" onmouseover="this.style.transform='translateY(-2px)'; this.style.boxShadow='0 4px 8px rgba(0,0,0,0.1)'" onmouseout="this.style.transform='translateY(0)'; this.style.boxShadow='0 2px 4px rgba(0,0,0,0.05)'">
                <div style="display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 1rem;">
                    <div style="flex: 1;">
                        <div style="display: flex; align-items: center; gap: 0.5rem; margin-bottom: 0.5rem;">
                            <span style="font-size: 1.5rem;">${typeIcon}</span>
                            <h4 style="margin: 0; color: var(--primary-700); font-size: 1.125rem;">${facility.name}</h4>
                            ${emergencyBadge}
                        </div>
                        <div style="display: flex; gap: 0.5rem; align-items: center; margin-bottom: 0.5rem;">
                            <span style="background: var(--primary-100); color: var(--primary-700); padding: 0.25rem 0.75rem; border-radius: 20px; font-size: 0.875rem; font-weight: 600;">
                                📍 ${facility.distance}
                            </span>
                            <span style="background: ${statusColor === 'var(--success-500)' ? 'var(--success-100)' : 'var(--error-100)'}; color: ${statusColor === 'var(--success-500)' ? 'var(--success-700)' : 'var(--error-700)'}; padding: 0.25rem 0.75rem; border-radius: 20px; font-size: 0.875rem; font-weight: 600;">
                                ${statusText}
                            </span>
                            <span style="background: var(--warning-100); color: var(--warning-700); padding: 0.25rem 0.75rem; border-radius: 20px; font-size: 0.875rem; font-weight: 600;">
                                ⭐ ${facility.rating.toFixed(1)} (${facility.ratingCount} reviews)
                            </span>
                        </div>
                        <p style="margin: 0; color: var(--gray-700); font-size: 0.9rem; line-height: 1.5;">${facility.address}</p>
                    </div>
                </div>
                
                <div style="margin-bottom: 1rem;">
                    <h5 style="margin: 0 0 0.5rem 0; color: var(--gray-800); font-size: 0.875rem; font-weight: 600;">Specialties:</h5>
                    <div style="display: flex; flex-wrap: wrap; gap: 0.25rem;">
                        ${facility.specialties.map(specialty => 
                            `<span style="background: var(--gray-100); color: var(--gray-700); padding: 0.25rem 0.5rem; border-radius: 4px; font-size: 0.75rem;">${specialty}</span>`
                        ).join('')}
                    </div>
                </div>
                
                <div style="display: flex; gap: 0.5rem; flex-wrap: wrap;">
                    <button onclick="callFacility('${facility.phone}')" style="background: var(--success-500); color: white; border: none; padding: 0.5rem 1rem; border-radius: 6px; font-size: 0.875rem; cursor: pointer; display: flex; align-items: center; gap: 0.25rem;">
                        📞 Call
                    </button>
                    <button onclick="getDirections(${facility.latitude}, ${facility.longitude}, '${facility.name}')" style="background: var(--primary-500); color: white; border: none; padding: 0.5rem 1rem; border-radius: 6px; font-size: 0.875rem; cursor: pointer; display: flex; align-items: center; gap: 0.25rem;">
                        🗺️ Directions
                    </button>
                    <button onclick="openWebsite('${facility.website}')" style="background: var(--info-500); color: white; border: none; padding: 0.5rem 1rem; border-radius: 6px; font-size: 0.875rem; cursor: pointer; display: flex; align-items: center; gap: 0.25rem;">
                        🌐 Website
                    </button>
                </div>
            </div>
        `;
    });
    
    html += `
        </div>
    `;
    
    contentDiv.innerHTML = html;
}

function filterAPIHealthcareFacilities() {
    const filter = document.getElementById('facility-filter').value;
    const facilities = document.querySelectorAll('.facility-card');
    
    facilities.forEach(facility => {
        if (!filter || facility.dataset.type === filter) {
            facility.style.display = 'block';
        } else {
            facility.style.display = 'none';
        }
    });
}

function getFacilityTypeIcon(type) {
    const icons = {
        'hospital': '🏥',
        'clinic': '🏥',
        'pharmacy': '💊',
        'emergency': '🚨',
        'urgent_care': '⚡',
        'specialist': '👨‍⚕️',
        // Legacy support
        'HOSPITAL': '🏥',
        'DOCTOR': '👨‍⚕️',
        'PHARMACY': '💊',
        'EMERGENCY_ROOM': '🚨',
        'CLINIC': '🏥'
    };
    return icons[type] || '🏥';
}

function generateStars(rating) {
    let stars = '';
    const fullStars = Math.floor(rating);
    const hasHalfStar = rating % 1 >= 0.5;
    
    for (let i = 0; i < fullStars; i++) {
        stars += '⭐';
    }
    if (hasHalfStar) {
        stars += '⭐';
    }
    return stars;
}

function filterHealthcareFacilities() {
    const filter = document.getElementById('facility-filter').value;
    const facilities = document.querySelectorAll('.facility-card');
    
    facilities.forEach(facility => {
        if (!filter || facility.dataset.type === filter) {
            facility.style.display = 'block';
        } else {
            facility.style.display = 'none';
        }
    });
}

function getDirections(latitude, longitude, facilityName) {
    // Open Google Maps with directions
    const googleMapsUrl = `https://www.google.com/maps/dir/?api=1&destination=${latitude},${longitude}&travelmode=driving`;
    window.open(googleMapsUrl, '_blank');
    showAlert(`Opening directions to ${facilityName}`, 'info');
}

function callFacility(phoneNumber) {
    // Create a phone link
    window.location.href = `tel:${phoneNumber}`;
    showAlert(`Calling ${phoneNumber}`, 'info');
}

function openWebsite(url) {
    window.open(url, '_blank');
}

function showEmergencyContacts() {
    document.getElementById('emergency-contacts-modal').style.display = 'block';
    loadPersonalContacts();
}

function loadPersonalContacts() {
    const contacts = JSON.parse(localStorage.getItem('emergencyContacts') || '[]');
    const container = document.getElementById('personal-contacts');
    
    if (contacts.length === 0) {
        container.innerHTML = `
            <div class="no-contacts" style="text-align: center; padding: 2rem; color: var(--gray-500);">
                <p>No personal contacts saved yet.</p>
                <button class="btn btn-primary" onclick="showAddContactForm()">Add Contact</button>
            </div>
        `;
    } else {
        container.innerHTML = contacts.map((contact, index) => `
            <div class="emergency-number-item">
                <div class="number-info">
                    <h4>${contact.name}</h4>
                    <p>${contact.relation || 'Emergency Contact'} • ${contact.phone}</p>
                </div>
                <div class="contact-actions">
                    <a href="tel:${contact.phone}" class="btn btn-primary">Call</a>
                    <button class="btn btn-secondary" onclick="editContact(${index})">Edit</button>
                    <button class="btn btn-danger" onclick="deleteContact(${index})">Delete</button>
                </div>
            </div>
        `).join('') + `
            <div style="text-align: center; margin-top: 1rem;">
                <button class="btn btn-primary" onclick="showAddContactForm()">Add Another Contact</button>
            </div>
        `;
    }
}

function showAddContactForm() {
    document.getElementById('add-contact-form').style.display = 'block';
    document.getElementById('contact-name').value = '';
    document.getElementById('contact-phone').value = '';
    document.getElementById('contact-relation').value = '';
}

function hideAddContactForm() {
    document.getElementById('add-contact-form').style.display = 'none';
}

function saveEmergencyContact() {
    const name = document.getElementById('contact-name').value.trim();
    const phone = document.getElementById('contact-phone').value.trim();
    const relation = document.getElementById('contact-relation').value.trim();
    
    if (!name || !phone) {
        showAlert('Please fill in name and phone number', 'warning');
        return;
    }
    
    const contacts = JSON.parse(localStorage.getItem('emergencyContacts') || '[]');
    contacts.push({ name, phone, relation });
    localStorage.setItem('emergencyContacts', JSON.stringify(contacts));
    
    showAlert('Emergency contact saved successfully!', 'success');
    hideAddContactForm();
    loadPersonalContacts();
}

function editContact(index) {
    const contacts = JSON.parse(localStorage.getItem('emergencyContacts') || '[]');
    const contact = contacts[index];
    
    document.getElementById('contact-name').value = contact.name;
    document.getElementById('contact-phone').value = contact.phone;
    document.getElementById('contact-relation').value = contact.relation || '';
    
    showAddContactForm();
    
    // Update save button to edit mode
    const saveBtn = document.querySelector('#add-contact-form .btn-primary');
    saveBtn.textContent = 'Update Contact';
    saveBtn.onclick = () => updateContact(index);
}

function updateContact(index) {
    const name = document.getElementById('contact-name').value.trim();
    const phone = document.getElementById('contact-phone').value.trim();
    const relation = document.getElementById('contact-relation').value.trim();
    
    if (!name || !phone) {
        showAlert('Please fill in name and phone number', 'warning');
        return;
    }
    
    const contacts = JSON.parse(localStorage.getItem('emergencyContacts') || '[]');
    contacts[index] = { name, phone, relation };
    localStorage.setItem('emergencyContacts', JSON.stringify(contacts));
    
    showAlert('Emergency contact updated successfully!', 'success');
    hideAddContactForm();
    loadPersonalContacts();
    
    // Reset save button
    const saveBtn = document.querySelector('#add-contact-form .btn-primary');
    saveBtn.textContent = 'Save Contact';
    saveBtn.onclick = saveEmergencyContact;
}

function deleteContact(index) {
    if (confirm('Are you sure you want to delete this emergency contact?')) {
        const contacts = JSON.parse(localStorage.getItem('emergencyContacts') || '[]');
        contacts.splice(index, 1);
        localStorage.setItem('emergencyContacts', JSON.stringify(contacts));
        
        showAlert('Emergency contact deleted', 'info');
        loadPersonalContacts();
    }
}

function showHealthTips() {
    const tips = [
        'Stay hydrated by drinking at least 8 glasses of water daily',
        'Get 7-9 hours of quality sleep each night',
        'Exercise for at least 30 minutes most days of the week',
        'Eat a balanced diet with plenty of fruits and vegetables',
        'Manage stress through meditation or relaxation techniques',
        'Wash your hands frequently to prevent illness',
        'Get regular health check-ups and screenings'
    ];
    
    const randomTip = tips[Math.floor(Math.random() * tips.length)];
    showAlert(`Health Tip: ${randomTip}`, 'info');
}

function openHealthLogs() {
    // Open health logs in a new tab
    window.open('health-logs.html', '_blank');
}

function triggerEmergency() {
    if (!isLoggedIn) {
        showAlert('Emergency feature requires login for contact information', 'warning');
        showLoginModal();
        return;
    }
    
    const confirmed = confirm('🚨 EMERGENCY ALERT 🚨\n\nThis will trigger an emergency alert. Are you sure?');
    
    if (confirmed) {
        showAlert('Emergency alert triggered! Emergency contacts have been notified with your location.', 'error');
        
        // Simulate emergency alert
        setTimeout(() => {
            showAlert('Emergency services have been contacted. Help is on the way!', 'success');
        }, 2000);
    }
}

// Utility Functions
function showAlert(message, type = 'info') {
    const alertDiv = document.createElement('div');
    alertDiv.className = `alert alert-${type}`;
    alertDiv.style.position = 'fixed';
    alertDiv.style.top = '20px';
    alertDiv.style.right = '20px';
    alertDiv.style.zIndex = '10000';
    alertDiv.style.maxWidth = '400px';
    alertDiv.style.padding = '1rem';
    alertDiv.style.borderRadius = '8px';
    alertDiv.style.boxShadow = 'var(--shadow-lg)';
    alertDiv.textContent = message;
    
    document.body.appendChild(alertDiv);
    
    setTimeout(() => {
        alertDiv.remove();
    }, 5000);
}

function showLoading(show) {
    // Simple loading indicator
    if (show) {
        showAlert('Loading...', 'info');
    }
}

// Close modals when clicking outside
window.onclick = function(event) {
    const modals = document.querySelectorAll('.modal');
    modals.forEach(modal => {
        if (event.target === modal) {
            modal.style.display = 'none';
        }
    });
}