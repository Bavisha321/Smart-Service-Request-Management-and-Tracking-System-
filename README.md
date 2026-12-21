
# Smart Service Request Management and Tracking System

A full-stack web application where customers raise service requests, admins assign them and workers resolve them.

## Features
- Registration and login secured with JWT
- Separate dashboards for customers, workers and admins
- Customers can create and cancel requests and give feedback
- Admins can manage users, assign requests and set priority
- Workers can update request status and resolve requests
- Request history tracking
- Profile update and password change

## Tech Stack
- **Backend:** Java, Spring Boot, Spring Security (JWT), Maven
- **Frontend:** React
- **Database:** MySQL

## Project Structure
```
backend/    Spring Boot REST API
frontend/   React app
docs/       Project documents
```

## How to Run

### Prerequisites
Java (JDK), Node.js and MySQL

### 1. Database
```sql
CREATE DATABASE service_request_db;
```

### 2. Backend (PowerShell)
```powershell
cd backend
$env:DB_PASSWORD="your_mysql_password"
$env:JWT_SECRET="a_long_random_secret_of_at_least_32_characters"
$env:ADMIN_EMAIL="admin@example.com"
$env:ADMIN_PASSWORD="choose_a_password"
.\mvnw spring-boot:run
```

### 3. Frontend (new terminal)
```powershell
cd frontend
npm install
npm start
```
Open http://localhost:3000

## Screenshots
_Add screenshots of the login page and dashboards here._

## Author
[Bavisha](https://github.com/Bavisha321)
