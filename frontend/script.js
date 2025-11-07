// API Base URL
const API_BASE_URL = 'http://localhost:8080/api';

// Navigation between sections
function showSection(sectionId) {
    const sections = document.querySelectorAll('.section');
    sections.forEach(section => {
        section.classList.remove('active');
    });
    
    document.getElementById(sectionId).classList.add('active');
    
    // Load initial data for analytics section
    if (sectionId === 'analytics') {
        loadAnalytics();
    }
}

// User Registration
document.getElementById('registrationForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    
    const userData = {
        name: document.getElementById('name').value,
        email: document.getElementById('email').value,
        phoneNumber: document.getElementById('phone').value,
        gender: document.getElementById('gender').value,
        category: document.getElementById('category').value,
        age: document.getElementById('age').value ? parseInt(document.getElementById('age').value) : null,
        address: document.getElementById('address').value
    };
    
    try {
        const response = await fetch(`${API_BASE_URL}/users/register`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(userData)
        });
        
        if (response.ok) {
            const user = await response.json();
            showMessage('registrationMessage', 
                `Registration successful! Your User ID is: ${user.id}<br>
                Your QR Code is: <strong>${user.qrCode}</strong><br>
                Please save this information for future reference.`, 
                'success');
            document.getElementById('registrationForm').reset();
        } else {
            const error = await response.text();
            showMessage('registrationMessage', `Registration failed: ${error}`, 'error');
        }
    } catch (error) {
        showMessage('registrationMessage', `Error: ${error.message}`, 'error');
    }
});

// Load User Dashboard
async function loadUserDashboard() {
    const userId = document.getElementById('userId').value;
    
    if (!userId) {
        alert('Please enter your User ID');
        return;
    }
    
    try {
        // Get user info
        const userResponse = await fetch(`${API_BASE_URL}/users/${userId}`);
        
        if (!userResponse.ok) {
            alert('User not found');
            return;
        }
        
        const user = await userResponse.json();
        
        // Display user info
        const userInfoHtml = `
            <h3>User Information</h3>
            <p><strong>Name:</strong> ${user.name}</p>
            <p><strong>Email:</strong> ${user.email}</p>
            <p><strong>Phone:</strong> ${user.phoneNumber}</p>
            <p><strong>Category:</strong> ${user.category}</p>
            <p><strong>Free Service Eligible:</strong> ${user.freeServiceEligible ? 'Yes' : 'No'}</p>
            <p><strong>Status:</strong> ${user.active ? 'Active' : 'Inactive'}</p>
        `;
        document.getElementById('userInfo').innerHTML = userInfoHtml;
        
        // Display QR Code
        const qrCodeHtml = `
            <h3>Your QR Code</h3>
            <div class="qr-code-text">${user.qrCode}</div>
            <img src="${API_BASE_URL}/users/${userId}/qrcode/image" alt="QR Code">
            <p>Show this QR code to the conductor</p>
        `;
        document.getElementById('qrCodeDisplay').innerHTML = qrCodeHtml;
        
        // Get journey history
        const journeyResponse = await fetch(`${API_BASE_URL}/journeys/user/${userId}`);
        
        if (journeyResponse.ok) {
            const journeys = await journeyResponse.json();
            
            let journeyHtml = '<h3>Journey History</h3>';
            
            if (journeys.length === 0) {
                journeyHtml += '<p>No journeys yet</p>';
            } else {
                journeys.forEach(journey => {
                    const date = new Date(journey.scanDateTime).toLocaleString();
                    journeyHtml += `
                        <div class="journey-card ${journey.isFree ? 'free' : ''}">
                            <p><strong>Date:</strong> ${date}</p>
                            <p><strong>Bus:</strong> ${journey.busNumber} (Route ${journey.routeNumber})</p>
                            <p><strong>From:</strong> ${journey.fromStop} <strong>To:</strong> ${journey.toStop}</p>
                            <p><strong>Fare:</strong> ₹${journey.fare.toFixed(2)} ${journey.isFree ? '(FREE)' : ''}</p>
                            ${journey.city ? `<p><strong>City:</strong> ${journey.city}</p>` : ''}
                        </div>
                    `;
                });
            }
            
            document.getElementById('journeyHistory').innerHTML = journeyHtml;
        }
        
    } catch (error) {
        alert(`Error: ${error.message}`);
    }
}

// Scan Ticket (Conductor)
async function scanTicket() {
    const scanData = {
        qrCode: document.getElementById('qrCode').value,
        busNumber: document.getElementById('busNumber').value,
        routeNumber: document.getElementById('routeNumber').value,
        fromStop: document.getElementById('fromStop').value,
        toStop: document.getElementById('toStop').value,
        fare: parseFloat(document.getElementById('fare').value),
        conductorId: document.getElementById('conductorId').value,
        city: document.getElementById('city').value
    };
    
    // Validation
    if (!scanData.qrCode || !scanData.busNumber || !scanData.routeNumber || 
        !scanData.fromStop || !scanData.toStop) {
        showMessage('scanMessage', 'Please fill all required fields', 'error');
        return;
    }
    
    try {
        const response = await fetch(`${API_BASE_URL}/journeys/scan`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(scanData)
        });
        
        if (response.ok) {
            const journey = await response.json();
            
            showMessage('scanMessage', 'Journey recorded successfully!', 'success');
            
            const scanResult = document.getElementById('scanResult');
            scanResult.className = `scan-result show ${journey.isFree ? 'free-ticket' : 'paid-ticket'}`;
            scanResult.innerHTML = `
                <h3>${journey.isFree ? '✅ FREE SERVICE' : '💰 PAID TICKET'}</h3>
                <p><strong>Passenger:</strong> ${journey.user.name}</p>
                <p><strong>Category:</strong> ${journey.user.category}</p>
                <p><strong>From:</strong> ${journey.fromStop} <strong>To:</strong> ${journey.toStop}</p>
                <p><strong>Fare:</strong> ₹${journey.fare.toFixed(2)}</p>
                <p><strong>Time:</strong> ${new Date(journey.scanDateTime).toLocaleString()}</p>
            `;
            
            // Clear form
            document.getElementById('qrCode').value = '';
            document.getElementById('qrCode').focus();
            
        } else {
            const error = await response.text();
            showMessage('scanMessage', `Scanning failed: ${error}`, 'error');
        }
    } catch (error) {
        showMessage('scanMessage', `Error: ${error.message}`, 'error');
    }
}

// Load Analytics
async function loadAnalytics() {
    try {
        // Get total beneficiaries
        const beneficiariesResponse = await fetch(`${API_BASE_URL}/users/beneficiaries/count`);
        if (beneficiariesResponse.ok) {
            const data = await beneficiariesResponse.json();
            document.getElementById('totalBeneficiaries').textContent = data.count;
        }
        
        // Get today's free journeys
        const today = new Date();
        today.setHours(0, 0, 0, 0);
        const tomorrow = new Date(today);
        tomorrow.setDate(tomorrow.getDate() + 1);
        
        const startDate = today.toISOString();
        const endDate = tomorrow.toISOString();
        
        const freeJourneysResponse = await fetch(
            `${API_BASE_URL}/journeys/analytics/free-count?start=${startDate}&end=${endDate}`
        );
        
        if (freeJourneysResponse.ok) {
            const data = await freeJourneysResponse.json();
            document.getElementById('todayFreeJourneys').textContent = data.freeJourneysCount;
        }
        
    } catch (error) {
        console.error('Error loading analytics:', error);
    }
}

// Get Analytics for Date Range
async function getAnalytics() {
    const startDate = document.getElementById('startDate').value;
    const endDate = document.getElementById('endDate').value;
    
    if (!startDate || !endDate) {
        alert('Please select both start and end dates');
        return;
    }
    
    try {
        // Get free journeys count
        const freeJourneysResponse = await fetch(
            `${API_BASE_URL}/journeys/analytics/free-count?start=${startDate}&end=${endDate}`
        );
        
        // Get all journeys in date range
        const journeysResponse = await fetch(
            `${API_BASE_URL}/journeys/date-range?start=${startDate}&end=${endDate}`
        );
        
        if (freeJourneysResponse.ok && journeysResponse.ok) {
            const freeData = await freeJourneysResponse.json();
            const journeys = await journeysResponse.json();
            
            const totalJourneys = journeys.length;
            const freeJourneys = freeData.freeJourneysCount;
            const paidJourneys = totalJourneys - freeJourneys;
            
            const analyticsHtml = `
                <h3>Analytics Results</h3>
                <div class="analytics-container">
                    <div class="analytics-card">
                        <h4>Total Journeys</h4>
                        <div class="stat-value">${totalJourneys}</div>
                    </div>
                    <div class="analytics-card">
                        <h4>Free Journeys</h4>
                        <div class="stat-value">${freeJourneys}</div>
                    </div>
                    <div class="analytics-card">
                        <h4>Paid Journeys</h4>
                        <div class="stat-value">${paidJourneys}</div>
                    </div>
                </div>
            `;
            
            document.getElementById('analyticsResult').innerHTML = analyticsHtml;
        }
        
    } catch (error) {
        alert(`Error: ${error.message}`);
    }
}

// Helper function to show messages
function showMessage(elementId, message, type) {
    const messageElement = document.getElementById(elementId);
    messageElement.innerHTML = message;
    messageElement.className = `message ${type}`;
    
    // Auto hide after 5 seconds
    setTimeout(() => {
        messageElement.className = 'message';
    }, 5000);
}

// Initialize on page load
document.addEventListener('DOMContentLoaded', () => {
    // Set default dates for analytics
    const now = new Date();
    const startOfDay = new Date(now);
    startOfDay.setHours(0, 0, 0, 0);
    
    document.getElementById('startDate').value = startOfDay.toISOString().slice(0, 16);
    document.getElementById('endDate').value = now.toISOString().slice(0, 16);
});

