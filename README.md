# Expense Tracker System

A full-stack web application built with **Spring Boot** and **React**. The project focuses on REST API development, JWT-based authentication, database persistence, input validation, exception handling, and automated testing.

## Tech Stack

- **Backend:** Java 21, Spring Boot, Spring Security, Spring Data JPA

- **Frontend:** React, Vite, Axios, Bootstrap, Recharts

- **Database:** MySQL

- **Authentication:** JWT, BCrypt

- **API Documentation:** Swagger UI
  
- **Testing:** JUnit, Mockito, AssertJ, MockMvc

- **Build Tool:** Maven

- **Deployment:** Docker, Render, Aiven, Vercel

## Features

- User registration with input validation
- User login using email and password
- JWT-based authentication for protected endpoints
- BCrypt password hashing
- Persistent authentication across browser refreshes using local storage
- Automatic JWT attachment to API requests using an Axios interceptor
- Centralized handling of unauthorized responses
- User profile retrieval and authenticated navbar
- Global and controller-level exception handling
- Database persistence using MySQL
- Unit, controller, and integration tests
- Interactive API documentation using Swagger UI
- Dockerized backend for deployment
- frontend is mobile responsive
- role-based access control
- ADMIN Role has access to administrative endpoints, including viewing and managing users
- Uses JWT claims to identify user roles
- Category management with CRUD operations (create, view, update, and delete categories)
- User-specific categories with ownership-based access control
- Global categories can be managed by admin only
- Expense pagination to retrieve records in manageable pages.
- Expense filtering by category and date range.
- Sorting expenses by supported fields in ascending or descending order.
- Support for combining multiple filters with pagination and sorting.
- Validation of filter parameters and date ranges.
- User-specific expense retrieval with ownership-based access control.
- Budget management with create, view, update, and delete operations.
- Monthly budgets assigned to individual expense categories.
- Monthly category-wise budget summary showing budget amount, total expenses, and remaining budget.
- Budget usage percentage and over-budget status for each category.
- Visual indicators to highlight categories that exceed their allocated budgets.
- Budget warnings in expense creation and update responses when monthly category spending exceeds the defined budget.
- Non-blocking frontend notifications to inform users when a category budget is exceeded.
- Expense dashboard providing an overview of spending patterns.
- Monthly expense bar chart with a selectable month range.
- Category-wise expense pie chart for a selected date range.
- Current month's total expense and transaction count.
- Dynamic colors for different expense categories.
- Date range filtering for category-wise expense analysis.
- Loading indicators and error handling for dashboard data.

## Project Structure

```text
expense-tracker-system/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   └── resources/
│   │   └── test/
│   ├── Dockerfile
│   ├── compose.yaml
│   └── pom.xml
│
└── frontend/
    ├── src/
    │   ├── components/
    │   ├── context/
    │   ├── pages/
    │   └── services/
    └── package.json
```

## API Endpoints

| Method | Endpoint | Access |Description |
|---|---|---|---|
| POST | `/api/v1/user/register` | Public | Register a new user |
| POST | `/api/v1/user/login` | Public |Authenticate user and obtain JWT |
| GET | `/api/v1/user/me` | Protected |Retrieve authenticated user details  |

Protected endpoints require a valid JWT in the `Authorization` header:

### Authorization API Endpoints

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| GET | `/api/v1/user/profile` | USER, ADMIN | Access user profile |
| GET | `/api/v1/admin/users` | ADMIN | Retrieve all users |
| DELETE | `/api/v1/admin/users/{id}` | ADMIN | Delete a user by ID |

### Category API Endpoints

| **Method** | **Endpoint**                  | **Access** | **Description**          |
| ---------- | ----------------------------- | ---------- | ------------------------ |
| POST       | `/api/v1/category`            | USER       | Create a new category    |
| GET        | `/api/v1/category`            | USER       | Retrieve all categories  |
| PUT        | `/api/v1/category/{id}`       | USER       | Update a category        |
| DELETE     | `/api/v1/category/{id}`      | USER       | Delete a category        |

### Expense API Endpoints

| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/api/v1/expenses/` | USER | Retrieve expenses with pagination, filtering, and sorting |
| POST | `/api/v1/expenses/` | USER | Create a new expense |
| PUT | `/api/v1/expenses/{id}` | USER | Update an expense |
| DELETE | `/api/v1/expenses/{id}` | USER | Delete an expense |

### Budget API Endpoints

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/v1/budgets` | USER | Create a budget for a category |
| GET | `/api/v1/budgets` | USER | Retrieve budgets |
| PATCH | `/api/v1/budgets/{id}` | USER | Update a budget |
| DELETE | `/api/v1/budgets/{id}` | USER | Delete a budget |
| GET | `/api/v1/budgets/summary` | USER | Retrieve monthly category-wise budget and expense summaries |

### Report API Endpoints

| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/api/v1/report/monthly` | USER | Retrieve monthly expense summaries for a selected date range |
| GET | `/api/v1/report/category` | USER | Retrieve category-wise expense summaries for a selected date range |

**Authorization:** JWT-based authentication with role-based access control.

```http
Authorization: Bearer <your-jwt-token>
```
**Supported Query Parameters:**

| Parameter | Description | Example |
|---|---|---|
| `page` | Page number (zero-based) | `page=0` |
| `size` | Number of expenses per page | `size=10` |
| `sort` | Field and sorting direction | `sort=expenseDate,desc` |
| `categoryId` | Filter expenses by category ID | `categoryId=2` |
| `from` | Filter expenses from a specific date | `from=2026-11-01` |
| `to` | Filter expenses up to a specific date | `to=2026-11-29` |

**Example API Requests:**

Retrieve expenses with pagination:

```http
GET /api/v1/expenses/?page=0&size=10
```

## API Documentation

Swagger UI provides interactive documentation for viewing and testing the REST APIs.

Start the backend and visit:

`https://expense-tracker-system-test.onrender.com/swagger-ui/index.html#/`

## Authentication Flow

1. The user submits login credentials.
2. Spring Security authenticates the credentials.
3. The backend generates and returns a signed JWT.
4. The frontend stores the token in local storage.
5. Axios attaches the token to subsequent API requests.
6. The backend validates the token and authenticates requests to protected endpoints.
7. If an unauthorized response indicates an invalid or expired session, the frontend clears the authentication state and logs the user out.

### Authorization Flow

1. JWT authentication filter validates the token and extracts the user's identity and role.
2. Spring Security checks whether the user has the required role to access the requested endpoint.
3. Access is granted if the user is authorized; otherwise:
   - **401 Unauthorized:** Authentication is missing or invalid.
   - **403 Forbidden:** Authenticated user does not have the required role.

## Budget Management

The application allows users to manage monthly budgets for their expense categories.

- Create, view, update, and delete category-specific budgets.
- Assign a budget amount to a category for a particular month and year.
- Prevent duplicate budgets for the same user, category, month, and year.
- View monthly category-wise budget summaries.
- Track total spending against the allocated budget.
- Calculate remaining budget and budget usage percentage.
- Highlight categories where spending exceeds the allocated budget.
- Display categories with expenses but no assigned budget.

### Budget Warnings

The application checks monthly category spending whenever an expense is created or updated.

If the total spending for a category exceeds its allocated monthly budget, the expense response includes a budget warning containing:

- Category name
- Allocated budget amount
- Total amount spent
- Amount by which the budget has been exceeded

The warning is informational and does not prevent the expense from being created or updated.

## Testing

- **Unit tests:** JUnit, Mockito, and AssertJ
- **Controller tests:** MockMvc
- **Integration tests:** Spring Boot and H2
- Registration success and duplicate-email scenarios
- Request validation and exception handling
- Authentication and JWT-related test cases

## Getting Started

### Prerequisites

- Java
- Maven
- Node.js and npm
- MySQL

### 1. Configure the Backend

Configure the MySQL connection and required environment variables. Keep database credentials and JWT secrets outside the source code.

### 2. Run the Backend

```bash
cd backend
mvn spring-boot:run
```

### 3. Run the Frontend

```bash
cd frontend
npm install
npm run dev
```

## Docker

The backend includes a Dockerfile to build and run the Spring Boot application in a container.

From the backend directory, build the application image:

```bash
mvn clean package
docker compose up --build
```
## Deployment

## Frontend Deployment (Vercel)

The frontend is deployed on Vercel.

**Live URL:** https://expense-tracker-system-henna.vercel.app/

The backend is deployed on Render using docker.

**Backend URL:** https://expense-tracker-system-test.onrender.com

## Project Status

## Project Status

**In Development** — The application currently supports authentication, role-based authorization, category management, expense management with pagination and filtering, monthly budget management with category-wise spending summaries and budget warnings, and an expense dashboard with visual expense reports.

Additional features and improvements are being developed incrementally.
## 🌐 Live Demo

**[Expense Tracker – Open Application](https://expense-tracker-system-henna.vercel.app/)**
