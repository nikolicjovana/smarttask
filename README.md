# SmartTask Manager

A full-stack task management application built with Java 21, Quarkus, MongoDB, and Angular.

## Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Tech Stack](#tech-stack)
- [Prerequisites](#prerequisites)
- [Getting Started](#getting-started)
  - [Local Development](#local-development)
  - [Docker Deployment](#docker-deployment)
- [API Documentation](#api-documentation)
- [Project Structure](#project-structure)
- [Features](#features)
- [Testing](#testing)
- [Configuration](#configuration)
- [Troubleshooting](#troubleshooting)

## Overview

SmartTask Manager is a production-ready task management system that demonstrates:
- Modern Quarkus backend with MongoDB persistence
- Clean REST API design with OpenAPI/Swagger documentation
- Angular frontend with JWT authentication
- Docker containerization for easy deployment
- Comprehensive testing setup

## Architecture

The application consists of two independent, containerized services:

1. **Backend Service (Quarkus)**
   - RESTful API endpoints for tasks and user management
   - MongoDB integration for data persistence
   - JWT-based authentication
   - OpenAPI/Swagger documentation

2. **Frontend Application (Angular)**
   - Responsive user interface
   - JWT authentication integration
   - Task CRUD operations
   - Real-time UI updates

## Tech Stack

### Backend
- **Java 21** - Programming language
- **Quarkus 3.6.0** - Supersonic Subatomic Java framework
- **MongoDB** - NoSQL database
- **MongoDB Panache** - Active Record pattern for MongoDB
- **SmallRye JWT** - JWT authentication
- **RESTEasy Reactive** - REST framework
- **OpenAPI/Swagger** - API documentation

### Frontend
- **Angular 17** - Frontend framework
- **TypeScript** - Programming language
- **RxJS** - Reactive programming
- **Bootstrap-inspired CSS** - Styling

### Infrastructure
- **Docker** - Containerization
- **Docker Compose** - Multi-container orchestration
- **Nginx** - Web server for frontend (production)

## Prerequisites

Before you begin, ensure you have the following installed:

- **Java 21** or higher
- **Maven 3.9+**
- **Node.js 20+** and **npm**
- **Angular CLI 17+** (`npm install -g @angular/cli`)
- **Docker** and **Docker Compose** (for containerized deployment)
- **MongoDB** (for local development without Docker)

## Getting Started

### Local Development

#### 1. Start MongoDB

If you're not using Docker, start MongoDB locally:

```bash
# On macOS/Linux
mongod

# On Windows
# Start MongoDB service or run mongod.exe
```

#### 2. Backend Setup

```bash
cd smarttask-backend

# Generate JWT keys (required for authentication)
# On Linux/Mac:
./generate-jwt-keys.sh

# On Windows:
generate-jwt-keys.bat

# Note: If you don't have OpenSSL, you can skip this step for now,
# but JWT authentication will not work until keys are generated.

# Build the project
mvn clean install

# Run the application
mvn quarkus:dev
```

The backend will be available at:
- **API**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/q/swagger-ui
- **Health Check**: http://localhost:8080/q/health

#### 3. Frontend Setup

```bash
cd smarttask-frontend

# Install dependencies
npm install

# Start the development server
npm start
```

The frontend will be available at:
- **Application**: http://localhost:4200

### Docker Deployment

#### Quick Start

```bash
# From the project root directory
docker-compose up --build
```

This will start:
- **MongoDB** on port 27017
- **Backend** on port 8080 (JWT keys are auto-generated during build)
- **Frontend** on port 8081

Access the application:
- **Frontend**: http://localhost:8081
- **Backend API**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/q/swagger-ui

**Note**: When using Docker, JWT keys are automatically generated during the backend build process, so no manual key generation is needed!

#### Individual Services

```bash
# Start only MongoDB
docker-compose up mongodb

# Start backend and MongoDB
docker-compose up mongodb backend

# Start all services
docker-compose up
```

#### Stop Services

```bash
docker-compose down

# Remove volumes (clears database)
docker-compose down -v
```

## API Documentation

### Authentication Endpoints

#### Register User
```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "johndoe",
  "email": "john@example.com",
  "password": "password123",
  "firstName": "John",
  "lastName": "Doe"
}
```

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "johndoe",
  "password": "password123"
}
```

Response:
```json
{
  "token": "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "johndoe",
  "userId": "507f1f77bcf86cd799439011"
}
```

### Task Endpoints

All task endpoints require JWT authentication. Include the token in the Authorization header:
```http
Authorization: Bearer <your-jwt-token>
```

#### Get All Tasks
```http
GET /api/tasks
GET /api/tasks?completed=true
GET /api/tasks?category=Work
```

#### Get Task by ID
```http
GET /api/tasks/{id}
```

#### Create Task
```http
POST /api/tasks
Content-Type: application/json

{
  "title": "Complete project documentation",
  "description": "Write comprehensive README",
  "dueDate": "2024-12-31",
  "category": "Work",
  "completed": false
}
```

#### Update Task
```http
PUT /api/tasks/{id}
Content-Type: application/json

{
  "title": "Updated task title",
  "description": "Updated description",
  "dueDate": "2024-12-31",
  "category": "Personal",
  "completed": true
}
```

#### Delete Task
```http
DELETE /api/tasks/{id}
```

### Swagger UI

Interactive API documentation is available at:
- **Local**: http://localhost:8080/q/swagger-ui
- **Docker**: http://localhost:8080/q/swagger-ui

## Project Structure

```
smarttask/
├── smarttask-backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/smarttask/
│   │   │   │   ├── entity/          # MongoDB entities
│   │   │   │   ├── dto/             # Data Transfer Objects
│   │   │   │   ├── service/         # Business logic
│   │   │   │   ├── resource/        # REST endpoints
│   │   │   │   └── security/        # Security configuration
│   │   │   └── resources/
│   │   │       └── application.properties
│   │   └── test/                    # Tests
│   ├── Dockerfile
│   └── pom.xml
│
├── smarttask-frontend/
│   ├── src/
│   │   ├── app/
│   │   │   ├── components/          # Angular components
│   │   │   ├── services/            # API services
│   │   │   ├── guards/              # Route guards
│   │   │   └── interceptors/        # HTTP interceptors
│   │   ├── index.html
│   │   └── styles.css
│   ├── Dockerfile
│   ├── nginx.conf
│   └── package.json
│
└── docker-compose.yml
```

## Testing

### Backend Tests

```bash
cd smarttask-backend

# Run all tests
mvn test

# Run with coverage
mvn test jacoco:report
```

### Frontend Tests

```bash
cd smarttask-frontend

# Run unit tests
npm test
```

## Configuration

### Backend Configuration

Edit `smarttask-backend/src/main/resources/application.properties`:

```properties
# MongoDB Configuration
quarkus.mongodb.connection-string=mongodb://localhost:27017
quarkus.mongodb.database=smarttask

# HTTP Server
quarkus.http.port=8080

# CORS
quarkus.http.cors.origins=http://localhost:4200,http://localhost:8081

# JWT Configuration
# After generating JWT keys, uncomment and configure:
# smallrye.jwt.sign.key.location=classpath:/privateKey.pem
# mp.jwt.verify.publickey.location=classpath:/publicKey.pem
```

**Important**: Before running the backend, generate JWT keys:
```bash
# Linux/Mac
./generate-jwt-keys.sh

# Windows
generate-jwt-keys.bat
```

This creates RSA key pairs needed for JWT token signing and verification.

### Frontend Configuration

Edit `smarttask-frontend/src/app/services/*.service.ts` to change API URLs:

```typescript
private apiUrl = 'http://localhost:8080/api';
```

### Docker Environment Variables

Edit `docker-compose.yml` to customize:
- MongoDB connection string
- Port mappings
- Environment variables

## Security

- **JWT Authentication**: All task endpoints are protected with JWT tokens
- **Password Hashing**: BCrypt is used for password storage
- **CORS**: Configured to allow requests from frontend origins
- **Input Validation**: Request validation on all endpoints

### JWT Key Setup

Before using authentication, generate JWT keys:

```bash
cd smarttask-backend

# Linux/Mac
./generate-jwt-keys.sh

# Windows (requires OpenSSL)
generate-jwt-keys.bat
```

This generates:
- `src/main/resources/privateKey.pem` - For signing JWT tokens
- `src/main/resources/publicKey.pem` - For verifying JWT tokens

**Note**: For production deployment, ensure:
- Use strong, unique JWT keys (regenerate for production)
- Enable HTTPS
- Configure proper CORS origins
- Use environment variables for sensitive data
- Implement rate limiting
- Add request validation
- Store keys securely (e.g., AWS Secrets Manager, HashiCorp Vault)

## Troubleshooting

### Backend Issues

**MongoDB Connection Error**
```
Error: Unable to connect to MongoDB
```
Solution: Ensure MongoDB is running and the connection string is correct.

**Port Already in Use**
```
Address already in use: bind
```
Solution: Change the port in `application.properties` or stop the conflicting service.

**JWT Signing Error**
```
Error: JWT signing failed
```
Solution: Generate JWT keys using `generate-jwt-keys.sh` (Linux/Mac) or `generate-jwt-keys.bat` (Windows). Ensure OpenSSL is installed.

### Frontend Issues

**CORS Errors**
```
Access to XMLHttpRequest has been blocked by CORS policy
```
Solution: Verify CORS configuration in `application.properties` includes your frontend URL.

**API Connection Failed**
```
Http failure response
```
Solution: Ensure the backend is running and the API URL in services is correct.

### Docker Issues

**Container Won't Start**
```bash
# Check logs
docker-compose logs backend
docker-compose logs frontend
docker-compose logs mongodb

# Rebuild containers
docker-compose up --build --force-recreate
```

**Database Connection Issues**
```bash
# Ensure MongoDB is healthy
docker-compose ps

# Check MongoDB logs
docker-compose logs mongodb
```

