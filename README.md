# TurfX – Turf Booking Management System

<p align="center">

  **A Full-Stack Sports Turf Booking Platform**

  A web-based application that allows customers to discover sports turfs, check availability, book playing slots, make online payments and manage their bookings. Includes an administrative dashboard for managing turfs, customers and bookings.

</p>

<p align="center">

  ![Java](https://img.shields.io/badge/Java-25-orange?logo=openjdk)
  ![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.2-brightgreen?logo=springboot)
  ![React](https://img.shields.io/badge/React-18-blue?logo=react)
  ![Vite](https://img.shields.io/badge/Vite-4.5.14-purple?logo=vite)
  ![MySQL](https://img.shields.io/badge/Database-MySQL%20Compatible-blue?logo=mysql)
  ![JWT](https://img.shields.io/badge/Security-JWT-black)
  ![License](https://img.shields.io/badge/License-MIT-yellow)

</p>

---

## 🌐 Live Application

| Component | URL |
|---|---|
| Frontend – Live Demo | [TurfX Application](https://turfx-eight.vercel.app/) |
| Backend – Swagger API Documentation | [Swagger UI](https://turfx-backend-0965.onrender.com/swagger-ui/index.html) |
| Backend – Health Check | [Actuator Health](https://turfx-backend-0965.onrender.com/actuator/health) |
| GitHub Repository | [TurfX Source Code](https://github.com/yhrabhishek007/TurfX) |

**Deployment Architecture:**
- Frontend: Vercel
- Backend: Render
- Database: TiDB Cloud

**Note:** The backend is hosted on Render's free tier and may take some time to respond after a period of inactivity.

---

## 📌 Project Overview

TurfX is a full-stack sports turf booking and management application developed to simplify the process of finding and booking sports facilities.

Traditionally, customers may need to contact turf owners manually to enquire about availability and reserve playing slots. TurfX provides a centralized platform where customers can browse available turfs, book slots and manage their reservations.

The application provides two primary roles:

- **Customer:** Browse turfs, register, log in, book slots, complete payments and manage bookings.
- **Administrator:** Manage sports turfs, view customer information and oversee bookings.

The application follows a REST API-based architecture, with a React frontend communicating with a Spring Boot backend.

---

## ✨ Features

### 👤 Customer Features

- Customer registration with email verification using OTP.
- Secure login using email and password.
- Login verification through OTP.
- JWT-based authentication.
- Role-based access control.
- Browse available sports turfs.
- View turf details, sports categories, locations and pricing.
- Book turf slots based on availability.
- View personal booking history.
- Cancel bookings.
- View and update customer profile information.
- Receive booking and payment notifications.
- Track unread notifications.
- Complete online payments using Razorpay.
- View payment status.

### 🛠️ Admin Features

- Secure administrator authentication.
- Admin dashboard.
- View and manage sports turfs.
- Add and update turf information.
- Manage turf availability and pricing.
- View registered customers.
- Search and filter customer records.
- View and manage booking records.
- Monitor booking and payment statuses.

### 🔐 Authentication & Security

- Spring Security integration.
- JWT-based stateless authentication.
- BCrypt password hashing.
- Role-based authorization using `ADMIN` and `CUSTOMER`.
- OTP-based email verification during registration.
- OTP-based customer login verification.
- Separate login flow for administrators.
- Protected REST API endpoints.
- Public health-check endpoint for deployment monitoring.

### 💳 Payment Management

- Razorpay payment gateway integration.
- Server-side order creation.
- Payment verification.
- Payment status management.
- Payment success notifications.
- Webhook endpoint for payment events.

### 🔔 Booking & Notification Management

- Booking creation and cancellation.
- Turf availability validation.
- Prevention of conflicting bookings through database locking.
- Automatic expiry of pending bookings.
- Scheduled booking expiry checks.
- Notifications for booking creation, cancellation, expiry and successful payments.
- Mark individual notifications as read.
- Mark all notifications as read.

### 📧 Email Integration

- Resend API integration for transactional emails.
- Registration email verification OTP.
- Login verification OTP.
- Booking confirmation emails.
- Payment confirmation emails.
- Booking cancellation emails.

---

## 🧰 Technology Stack

### Frontend

| Technology | Purpose |
|---|---|
| React | Component-based user interface |
| JavaScript | Frontend application logic |
| Vite | Development server and build tool |
| HTML5 | Application structure |
| CSS3 | Styling and responsive layouts |
| Axios | HTTP requests to backend APIs |
| React Router DOM | Client-side navigation |
| Session Storage | User session information |

### Backend

| Technology | Purpose |
|---|---|
| Java 25 | Backend programming language |
| Spring Boot 4.1.2 | Backend application framework |
| Spring Web | REST API development |
| Spring Data JPA | Database operations |
| Hibernate | ORM and entity management |
| Spring Security | Authentication and authorization |
| JWT | Token-based authentication |
| BCrypt | Password encryption / hashing |
| Maven | Dependency and build management |
| Spring Scheduler | Automatic booking expiry |
| Spring Events | Application event handling |
| Jackson | JSON processing |
| Springdoc OpenAPI | API documentation |
| Spring Boot Actuator | Application health monitoring |

### Database & Integrations

| Technology | Purpose |
|---|---|
| MySQL 8 | Relational database compatibility |
| TiDB Cloud | Hosted MySQL-compatible database |
| Razorpay | Online payment processing |
| Resend | Transactional email delivery |

### Deployment & Development Tools

| Tool | Purpose |
|---|---|
| Git & GitHub | Version control and source code hosting |
| Vercel | Frontend deployment |
| Render | Backend deployment |
| Docker | Backend containerization |
| IntelliJ IDEA / Eclipse | Java development |
| Visual Studio Code | Frontend development |
| Postman / Swagger UI | API testing |

---

## 🏗️ Application Architecture

TurfX follows a client-server architecture with separate frontend, backend and database layers.

```text
                 CUSTOMER / ADMIN
                        |
                        |
                  Web Browser
                        |
                        v
              +-------------------+
              |                   |
              |   VERCEL          |
              |   React + Vite    |
              |   Frontend        |
              |                   |
              +-------------------+
                        |
                        |
                   REST APIs
                   HTTP / JSON
                        |
                        v
              +-------------------+
              |                   |
              |   RENDER          |
              |   Spring Boot     |
              |   Backend         |
              |                   |
              +-------------------+
                        |
          +-------------+-------------+
          |             |             |
          v             v             v
      +--------+   +----------+  +----------+
      | TiDB   |   | Razorpay |  | Resend   |
      | Cloud  |   | Payments |  | Emails   |
      +--------+   +----------+  +----------+
```

### Architecture Explanation

1. The customer or administrator accesses the React application through a browser.
2. React communicates with the Spring Boot backend using Axios and REST APIs.
3. Spring Security validates authentication and authorization.
4. Spring Data JPA and Hibernate handle database operations.
5. TiDB Cloud stores application data.
6. Razorpay handles payment processing.
7. Resend handles transactional email delivery.

---

## 📂 Project Structure

The repository follows a monorepo structure, keeping the React frontend and Spring Boot backend together.

```text
TurfX/
│
├── backend/
│   │
│   ├── .mvn/
│   │
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/
│   │       │       └── turfmanagement/
│   │       │           └── turfx/
│   │       │               │
│   │       │               ├── config/
│   │       │               │   └── SecurityConfig.java
│   │       │               │
│   │       │               ├── controller/
│   │       │               │   ├── BookingController.java
│   │       │               │   ├── CustomerController.java
│   │       │               │   ├── EmailController.java
│   │       │               │   ├── NotificationController.java
│   │       │               │   ├── PaymentController.java
│   │       │               │   └── TurfController.java
│   │       │               │
│   │       │               ├── dto/
│   │       │               │
│   │       │               ├── entity/
│   │       │               │
│   │       │               ├── enums/
│   │       │               │
│   │       │               ├── event/
│   │       │               │
│   │       │               ├── exception/
│   │       │               │
│   │       │               ├── listener/
│   │       │               │
│   │       │               ├── repository/
│   │       │               │
│   │       │               ├── security/
│   │       │               │
│   │       │               ├── service/
│   │       │               │
│   │       │               └── TurfxApplication.java
│   │       │
│   │       └── resources/
│   │           └── application.properties
│   │
│   ├── .gitignore
│   ├── mvnw
│   ├── mvnw.cmd
│   └── pom.xml
│
├── frontend/
│   │
│   ├── public/
│   │
│   ├── src/
│   │   ├── components/
│   │   ├── context/
│   │   ├── pages/
│   │   │   ├── admin/
│   │   │   └── customer/
│   │   ├── services/
│   │   │   └── api.js
│   │   ├── App.jsx
│   │   ├── main.jsx
│   │   └── ...
│   │
│   ├── .env
│   ├── package.json
│   ├── package-lock.json
│   └── vite.config.js
│
├── Dockerfile
├── settings.xml
├── .gitignore
└── README.md
```

*Note: This is a representative project structure; some nested files and folders have been omitted for readability.*

---

## 🗄️ Database Design

The application uses a MySQL-compatible relational database.

The backend uses Spring Data JPA and Hibernate to map Java entities to database tables.

### Main Domain Entities

| Entity | Responsibility |
|---|---|
| Customer | Stores customer information and account details |
| Turf | Stores sports facility information, location, pricing and availability |
| Booking | Stores customer bookings and reservation details |
| EmailVerificationOtp | Stores registration verification OTP information |
| Notification | Stores customer notification records |

### Booking Status

| Status | Description |
|---|---|
| BOOKED | Booking has been created |
| CANCELLED | Booking has been cancelled |
| EXPIRED | Booking has expired |

### Payment Status

| Status | Description |
|---|---|
| PENDING | Payment is awaiting completion |
| PAID | Payment is successful |
| FAILED | Payment has failed |
| REFUNDED | Payment has been refunded |

### Supported Sports

- BADMINTON
- BASKETBALL
- CRICKET
- FOOTBALL
- TENNIS
- VOLLEYBALL

Hibernate schema management is configured using:

```properties
spring.jpa.hibernate.ddl-auto=update
```

---

## 🔐 Authentication Flow

TurfX implements a secure authentication process using Spring Security, JWT and OTP verification.

### Customer Registration

```text
Customer Registration
        |
        v
Validate Registration Data
        |
        v
Hash Password using BCrypt
        |
        v
Generate Email OTP
        |
        v
Send OTP using Resend
        |
        v
Customer Verifies OTP
        |
        v
Account Email Verified
```

### Customer Login

```text
Email + Password
        |
        v
Validate Credentials
        |
        v
Generate Login OTP
        |
        v
Verify OTP
        |
        v
Generate JWT Token
        |
        v
Access Protected APIs
```

Administrators receive their JWT after successful password authentication without the customer OTP challenge.

### Security Implementation

- Stateless session management.
- BCrypt password encoding.
- JWT authentication filter.
- Role-based method security.
- Protected API routes.
- Authorization header:

```http
Authorization: Bearer YOUR_JWT_TOKEN
```

---

## 💳 Payment Workflow

TurfX integrates Razorpay for online payments.

```text
Customer Selects Turf
        |
        v
Creates Booking
        |
        v
Booking Status: BOOKED
Payment Status: PENDING
        |
        v
Backend Creates Razorpay Order
        |
        v
Customer Completes Payment
        |
        v
Backend Verifies Payment
        |
        v
Payment Status Updated
        |
        v
Payment Success Notification
```

The application also includes webhook support for payment events.

**Development note:** Razorpay test credentials should be used for testing. Live payments require production credentials and appropriate merchant configuration.

---

## ⚙️ Getting Started – Run Locally

Follow these instructions to run TurfX on your local machine.

### Prerequisites

Install the following:

- Java JDK 25
- Maven (or use the included Maven Wrapper)
- Node.js and npm
- MySQL 8 or a compatible TiDB database
- Git
- IDE such as IntelliJ IDEA, Eclipse or VS Code

### 1. Clone the Repository

```bash
git clone https://github.com/yhrabhishek007/TurfX.git
```

Navigate into the project:

```bash
cd TurfX
```

### 2. Configure the Database

Create a database in MySQL:

```sql
CREATE DATABASE turfx_db;
```

The application uses environment variables for database configuration.

### 3. Configure Backend Environment Variables

Configure the following environment variables before starting the backend.

| Variable | Description |
|---|---|
| PORT | Backend server port |
| DB_URL | JDBC database connection URL |
| DB_USERNAME | Database username |
| DB_PASSWORD | Database password |
| JWT_SECRET | Secret used for JWT signing |
| RAZORPAY_KEY_ID | Razorpay API key ID |
| RAZORPAY_KEY_SECRET | Razorpay API secret |
| RAZORPAY_WEBHOOK_SECRET | Razorpay webhook secret |
| RESEND_API_KEY | Resend API key |
| RESEND_FROM_EMAIL | Verified or permitted sender email |

Example local configuration:

```properties
PORT=9988

DB_URL=jdbc:mysql://localhost:3306/turfx_db
DB_USERNAME=your_mysql_username
DB_PASSWORD=your_mysql_password

JWT_SECRET=your_secure_jwt_secret

RAZORPAY_KEY_ID=your_razorpay_key_id
RAZORPAY_KEY_SECRET=your_razorpay_secret
RAZORPAY_WEBHOOK_SECRET=your_webhook_secret

RESEND_API_KEY=your_resend_api_key
RESEND_FROM_EMAIL=your_sender_email
```

Do not commit actual credentials or API secrets to GitHub.

### 4. Run the Spring Boot Backend

Open a terminal:

```bash
cd backend
```

Run using the Maven Wrapper.

**Windows:**

```powershell
.\mvnw.cmd spring-boot:run
```

**Linux / macOS:**

```bash
./mvnw spring-boot:run
```

The backend will run at:

```text
http://localhost:9988
```

### 5. Run the React Frontend

Open another terminal from the project root:

```bash
cd frontend
```

Install dependencies:

```bash
npm install
```

Create a local `.env` file inside the frontend directory:

```properties
VITE_API_BASE_URL=http://localhost:9988
```

Start the development server:

```bash
npm run dev
```

The frontend will be available at the URL displayed by Vite, usually:

```text
http://localhost:5173
```

---

## 🔗 API Documentation

The backend exposes REST APIs for customer management, authentication, turf management, booking operations, payments and notifications.

Springdoc OpenAPI is integrated for API documentation.

Once the backend is running, access:

**Swagger UI**

```text
http://localhost:9988/swagger-ui/index.html
```

**OpenAPI JSON**

```text
http://localhost:9988/v3/api-docs
```

### Important API Operations

| Module | Example Endpoint | Method |
|---|---|---|
| Customer | `/customer/login` | POST |
| Customer | `/customer/registerCustomer` | POST |
| Customer | `/customer/verifyLoginOtp` | POST |
| Customer | `/customer/resendLoginOtp` | POST |
| Booking | Booking creation endpoint | POST |
| Payment | Payment order creation endpoint | POST |
| Notification | `/notification/myNotifications` | GET |
| Notification | `/notification/unreadCount` | GET |
| Notification | Notification read operations | PUT |
| Health | `/actuator/health` | GET |

See Swagger UI for the complete API endpoint list and request/response formats.

---

## ☁️ Deployment Architecture

TurfX is deployed using separate hosting platforms for the frontend and backend.

| Application Component | Hosting Platform |
|---|---|
| React Frontend | Vercel |
| Spring Boot Backend | Render |
| Database | TiDB Cloud |
| Email Service | Resend |
| Payment Gateway | Razorpay |

### Frontend – Vercel

The frontend is deployed from the GitHub repository.

Configuration:

```text
Root Directory: frontend
Framework: Vite
Build Command: npm run build
Output Directory: dist
Install Command: npm install
```

Production environment variable:

```properties
VITE_API_BASE_URL=https://turfx-backend-0965.onrender.com
```

### Backend – Render

The Spring Boot backend is deployed using Docker.

The Dockerfile builds the application using Maven and runs the generated JAR using a Java 25 runtime.

The backend uses environment variables for database, JWT, payment and email configuration.

### Database – TiDB Cloud

TiDB Cloud provides the hosted MySQL-compatible database used by the deployed backend.

### Health Monitoring

Spring Boot Actuator exposes the health endpoint:

```text
https://turfx-backend-0965.onrender.com/actuator/health
```

---

## 🧪 Testing

The application can be tested using:

- Swagger UI for REST API testing.
- Postman for API requests.
- Browser testing for frontend functionality.
- Razorpay test mode for payment testing.
- Actuator health endpoint for backend availability.

---

## 🔒 Environment & Security Notes

- Never expose database credentials.
- Never commit JWT secrets.
- Never commit Razorpay API secrets.
- Never commit Resend API keys.
- Keep frontend environment variables separate from backend secrets.
- Only expose public configuration to the React frontend.
- Configure CORS to allow the deployed frontend origin.
- Use production-grade secrets and verified email sender domains before public production use.

---

## 🚀 Future Enhancements

Potential improvements for future versions:

- Turf owner dashboard.
- Advanced turf search and filtering.
- Location-based turf discovery.
- Interactive booking calendar.
- Real-time booking availability.
- Customer reviews and ratings.
- Coupon and discount management.
- Improved analytics for administrators.
- Production email domain verification.
- Automated backend and frontend testing.
- CI/CD pipeline improvements.

---

## 👨‍💻 Developer

**Abhishek**

Full-Stack Java Developer | Spring Boot | React

Developed TurfX to gain practical experience in full-stack application development, REST API design, authentication, database integration, payment processing and cloud deployment.

### Connect

- GitHub: [yhrabhishek007](https://github.com/yhrabhishek007)

---

## 📄 License

This project is available under the MIT License.

---

<p align="center">

  **TurfX – Book Your Game. Own Your Turf.**

  Built with Java, Spring Boot, React and MySQL-compatible database technology.

</p>
