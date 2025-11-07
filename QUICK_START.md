# Quick Start Guide

## 🚀 Getting Started in 5 Minutes

### Step 1: Setup MySQL Database
```sql
CREATE DATABASE qr_ticketing_db;
```

### Step 2: Update Database Configuration
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.username=your_mysql_username
spring.datasource.password=your_mysql_password
```

### Step 3: Start Backend
```bash
cd qr-ticketing-app
mvn spring-boot:run
```

Backend will run on: `http://localhost:8080`

### Step 4: Open Frontend
Open `frontend/index.html` in your web browser or use:
```bash
cd frontend
python -m http.server 3000
```
Then open: `http://localhost:3000`

---

## 📱 How to Use

### For Users (Register and Get QR Code)

1. **Click "User Registration"** in the navigation
2. Fill in your details:
   - Name, Email, Phone Number
   - Gender and Category (e.g., "Free Women Pass")
   - Age and Address
3. **Click "Register"**
4. **Save your User ID and QR Code** shown in the success message

### For Users (View Your QR Code)

1. **Click "My Dashboard"**
2. Enter your **User ID**
3. **Click "Load"**
4. You'll see:
   - Your personal information
   - Your QR code (show this to conductor)
   - Your journey history

### For Conductors (Scan Tickets)

1. **Click "Conductor Scan"**
2. Enter the passenger's **QR Code** (from their dashboard or physical QR)
3. Fill in journey details:
   - Bus Number (e.g., DL-1234)
   - Route Number (e.g., 105)
   - From Stop and To Stop
   - Fare amount
   - Your Conductor ID
   - City name
4. **Click "Scan & Record"**
5. The system will show if it's a **FREE** or **PAID** ticket

### For Administrators (View Analytics)

1. **Click "Analytics"**
2. View:
   - Total beneficiaries registered
   - Free journeys today
3. Select custom date range and **Click "Get Analytics"**

---

## 🧪 Test Scenario

### Test 1: Register a Woman with Free Pass
```
Name: Priya Sharma
Email: priya@example.com
Phone: 9876543210
Gender: FEMALE
Category: FREE_WOMEN_PASS
Age: 28
```

After registration, note the **User ID** (e.g., 1) and **QR Code** (e.g., TICKET-3210-A1B2C3D4)

### Test 2: View Dashboard
- Go to "My Dashboard"
- Enter User ID: 1
- See QR code and user info

### Test 3: Scan Ticket
- Go to "Conductor Scan"
- Enter QR Code: TICKET-3210-A1B2C3D4
- Fill journey details:
  - Bus: DL-1234
  - Route: 105
  - From: Connaught Place
  - To: Chandni Chowk
  - Fare: 25.00
- Click "Scan & Record"
- System shows: **✅ FREE SERVICE** (because she has free pass)

### Test 4: Check Analytics
- Go to "Analytics"
- See beneficiary count increased
- See free journeys recorded

---

## 🔧 Troubleshooting

### Backend Won't Start
- Check if MySQL is running
- Verify database credentials in `application.properties`
- Ensure port 8080 is not in use

### Frontend Can't Connect to Backend
- Ensure backend is running on `http://localhost:8080`
- Check browser console for CORS errors
- Try refreshing the page

### QR Code Not Showing
- Ensure user is registered successfully
- Check if User ID is correct
- Backend must be running to generate QR images

---

## 📊 Key Concepts

### QR Code Format
`TICKET-{last4digits}-{UUID}`

Example: `TICKET-3210-A1B2C3D4`

### Free Service Eligibility
Women with **FREE_WOMEN_PASS** category are automatically marked as eligible for free bus services. When their QR code is scanned, fare is set to ₹0.00.

### Journey Tracking
Every scan creates a journey record with:
- Date and time
- Bus and route information
- Passenger details
- Fare (free or paid)

This data helps government track beneficiaries and optimize bus services.

---

## 🎯 Next Steps

1. Add more users with different categories
2. Record multiple journeys
3. Analyze the data in Analytics dashboard
4. Export data for reports (future feature)
5. Add mobile QR scanner app (future feature)

---

Need help? Check the main [README.md](README.md) for complete API documentation.

