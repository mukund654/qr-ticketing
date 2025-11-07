# QR Ticketing Application

A Spring Boot application for paperless bus ticketing using QR codes. This system replaces traditional paper tickets with digital QR codes, tracking beneficiaries (especially women with free bus services) through QR code scanning.

## Features

- **Unique QR Code Generation**: Each user gets a unique QR code (like UPI ID) for identification
- **Paperless Ticketing**: No paper tickets needed - just scan the QR code
- **Free Service Tracking**: Automatically identifies and tracks women eligible for free bus services
- **Journey History**: Complete journey tracking with date, time, route, and fare details
- **Beneficiary Analytics**: Track number of beneficiaries using free services
- **Multiple Categories**: Support for different user categories (FREE_WOMEN_PASS, STUDENT, SENIOR_CITIZEN, etc.)

## Technology Stack

- **Backend**: Spring Boot 3.2.0
- **Language**: Java 17
- **Database**: MySQL
- **ORM**: Spring Data JPA (Hibernate)
- **QR Code Library**: ZXing (Zebra Crossing)
- **Build Tool**: Maven

## Prerequisites

- Java 17 or higher
- MySQL 8.0 or higher
- Maven 3.6 or higher

## Setup Instructions

### 1. Clone the Repository

```bash
cd qr-ticketing-app
```

### 2. Setup MySQL Database

Create a MySQL database:

```sql
CREATE DATABASE qr_ticketing_db;
```

Or the application will create it automatically when you run it (due to `createDatabaseIfNotExist=true` in configuration).

### 3. Configure Database

Update `src/main/resources/application.properties` with your MySQL credentials:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/qr_ticketing_db?createDatabaseIfNotExist=true
spring.datasource.username=your_mysql_username
spring.datasource.password=your_mysql_password
```

### 4. Build the Application

```bash
mvn clean install
```

### 5. Run the Application

```bash
mvn spring-boot:run
```

Or run the JAR file:

```bash
java -jar target/qr-ticketing-app-1.0.0.jar
```

The application will start on `http://localhost:8080`

### 6. Run the Frontend

Open `frontend/index.html` in your browser:

**Option 1: Direct File Open**
```bash
# Simply double-click frontend/index.html or open it in browser
```

**Option 2: Using Live Server (Recommended)**
If you have VS Code with Live Server extension:
- Right-click on `frontend/index.html`
- Select "Open with Live Server"

**Option 3: Using Python HTTP Server**
```bash
cd frontend
python -m http.server 3000
```
Then open `http://localhost:3000` in your browser

## Frontend Features

The web application includes:

1. **User Registration Page** - Register new users and get unique QR codes
2. **User Dashboard** - View QR code, user details, and journey history
3. **Conductor Scan** - Interface for conductors to scan QR codes and record journeys
4. **Analytics Dashboard** - View statistics about beneficiaries and free journeys

## API Documentation

### User APIs

#### 1. Register New User

**Endpoint**: `POST /api/users/register`

**Request Body**:
```json
{
  "name": "Priya Sharma",
  "email": "priya@example.com",
  "phoneNumber": "9876543210",
  "gender": "FEMALE",
  "category": "FREE_WOMEN_PASS",
  "address": "123 Main Street, Delhi",
  "age": 28
}
```

**Response**: Returns user object with generated QR code
```json
{
  "id": 1,
  "name": "Priya Sharma",
  "email": "priya@example.com",
  "phoneNumber": "9876543210",
  "qrCode": "TICKET-3210-A1B2C3D4",
  "gender": "FEMALE",
  "category": "FREE_WOMEN_PASS",
  "freeServiceEligible": true,
  "active": true,
  "registrationDate": "2025-11-07T12:00:00"
}
```

#### 2. Get User by QR Code

**Endpoint**: `GET /api/users/qrcode/{qrCode}`

**Example**: `GET /api/users/qrcode/TICKET-3210-A1B2C3D4`

#### 3. Get User QR Code Image

**Endpoint**: `GET /api/users/{id}/qrcode/image`

**Example**: `GET /api/users/1/qrcode/image`

**Response**: PNG image of the QR code

#### 4. Get User by ID

**Endpoint**: `GET /api/users/{id}`

**Example**: `GET /api/users/1`

#### 5. Get Users by Category

**Endpoint**: `GET /api/users/category/{category}`

**Example**: `GET /api/users/category/FREE_WOMEN_PASS`

**Categories**:
- `FREE_WOMEN_PASS`
- `STUDENT`
- `SENIOR_CITIZEN`
- `REGULAR`
- `MONTHLY_PASS`
- `DISABLED`

#### 6. Get Beneficiary Count

**Endpoint**: `GET /api/users/beneficiaries/count`

**Response**:
```json
{
  "count": 1523
}
```

#### 7. Deactivate User

**Endpoint**: `PUT /api/users/{id}/deactivate`

**Example**: `PUT /api/users/1/deactivate`

#### 8. Update User

**Endpoint**: `PUT /api/users/{id}?name=NewName&address=NewAddress&age=30`

### Journey/Ticket APIs

#### 1. Scan QR Code and Record Journey

**Endpoint**: `POST /api/journeys/scan`

**Request Body**:
```json
{
  "qrCode": "TICKET-3210-A1B2C3D4",
  "busNumber": "DL-1234",
  "routeNumber": "105",
  "fromStop": "Connaught Place",
  "toStop": "Chandni Chowk",
  "fare": 25.0,
  "conductorId": "COND001",
  "city": "Delhi"
}
```

**Response**: Returns journey details
```json
{
  "id": 1,
  "user": { ... },
  "busNumber": "DL-1234",
  "routeNumber": "105",
  "fromStop": "Connaught Place",
  "toStop": "Chandni Chowk",
  "scanDateTime": "2025-11-07T14:30:00",
  "fare": 0.0,
  "isFree": true,
  "conductorId": "COND001",
  "city": "Delhi"
}
```

*Note: If user is eligible for free service, `fare` will be 0.0 and `isFree` will be true*

#### 2. Get User Journeys

**Endpoint**: `GET /api/journeys/user/{userId}`

**Example**: `GET /api/journeys/user/1`

#### 3. Get Journeys by Bus

**Endpoint**: `GET /api/journeys/bus/{busNumber}`

**Example**: `GET /api/journeys/bus/DL-1234`

#### 4. Get All Free Journeys

**Endpoint**: `GET /api/journeys/free`

#### 5. Get User Journeys in Date Range

**Endpoint**: `GET /api/journeys/user/{userId}/date-range?start=2025-11-01T00:00:00&end=2025-11-07T23:59:59`

**Parameters**:
- `start`: Start date-time (ISO format)
- `end`: End date-time (ISO format)

#### 6. Get All Journeys in Date Range

**Endpoint**: `GET /api/journeys/date-range?start=2025-11-01T00:00:00&end=2025-11-07T23:59:59`

#### 7. Get Free Journeys Count (Analytics)

**Endpoint**: `GET /api/journeys/analytics/free-count?start=2025-11-01T00:00:00&end=2025-11-07T23:59:59`

**Response**:
```json
{
  "freeJourneysCount": 4567
}
```

## How It Works

### User Registration Flow

1. User registers with personal details
2. System generates a unique QR code (format: `TICKET-{last4digits}-{UUID}`)
3. If user is female and category is `FREE_WOMEN_PASS`, they're marked as eligible for free service
4. User can download/print their QR code

### Journey Recording Flow

1. Conductor scans user's QR code on bus
2. System validates user and checks eligibility
3. If user is eligible for free service, fare is set to 0.0
4. Journey details are recorded in database
5. Data can be used for analytics and tracking beneficiaries

## Database Schema

### Users Table
- `id` (Primary Key)
- `name`
- `email` (Unique)
- `phone_number` (Unique)
- `qr_code` (Unique)
- `gender`
- `category`
- `registration_date`
- `active`
- `address`
- `age`
- `free_service_eligible`

### Journeys Table
- `id` (Primary Key)
- `user_id` (Foreign Key)
- `bus_number`
- `route_number`
- `from_stop`
- `to_stop`
- `scan_date_time`
- `fare`
- `is_free`
- `conductor_id`
- `city`

## Testing with Postman

1. Import the API endpoints into Postman
2. Register a new user
3. Get the QR code for the user
4. Scan the QR code by calling the journey scan endpoint
5. Check journey history and analytics

## Benefits

- **Environmental**: Eliminates paper waste
- **Efficient**: Faster ticket processing through QR scanning
- **Data-Driven**: Real-time tracking of beneficiaries and journeys
- **Transparent**: Complete audit trail of all journeys
- **Cost-Effective**: Reduces operational costs of paper ticket printing

## Future Enhancements

- Mobile app for users to view their QR code and journey history
- Conductor app for easy QR scanning
- Real-time analytics dashboard
- Integration with payment gateways for non-free passengers
- OTP-based verification
- Geolocation tracking

## License

This project is open source and available under the MIT License.

## Support

For issues or questions, please create an issue in the repository.

