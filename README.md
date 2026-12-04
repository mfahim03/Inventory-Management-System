# Inventory Management System

A full-stack inventory management web app with role-based access. A React frontend talks to a Spring Boot REST API secured with JWT, and data is stored in MySQL.

## Features

- **Authentication:** register, log in and log out, using JWT tokens and BCrypt-hashed passwords
- **Role-based access:** two roles, `ADMIN` and `STAFF`, enforced on both the API and the UI
- **User management (admin):** create users, change roles, enable or disable accounts, delete users
- **Products:** add, edit, delete and view products with SKU, category, price, quantity and reorder level
- **Stock control:** add or remove stock per product, with quantity never going below zero
- **Low-stock warnings:** `LOW` and `OUT` badges when quantity reaches the reorder level
- **Search, filter and pagination:** search by name, SKU or category, filter low stock, 10/25/50 rows per page
- **Dashboard:** product count, units in stock, low or out-of-stock count, and total stock value

## Roles and Permissions

| Action | ADMIN | STAFF |
|---|:---:|:---:|
| Log in, view dashboard | ✅ | ✅ |
| View products, search, filter | ✅ | ✅ |
| Add or remove stock | ✅ | ✅ |
| Add, edit, delete products | ✅ | ❌ |
| Manage users | ✅ | ❌ |

New accounts created through the public Register page are always `STAFF`. Only an admin can create another admin or promote a user.

## Tech Stack

| Layer | Technology |
|---|---|
| Frontend | React (Vite, JavaScript), Axios, React Router |
| Backend | Java 21, Spring Boot 4, Spring Web, Spring Security, Spring Data JPA (Hibernate), Bean Validation |
| Authentication | JWT (JJWT 0.12.6), BCrypt |
| Database | MySQL 8.4 |
| Build tools | Maven (included `mvnw` wrapper), npm |

## Prerequisites

Install these once:

- **JDK 21** (`JAVA_HOME` must point to it)
- **Node.js LTS** (includes npm)
- **MySQL Server 8.4**, running as the Windows service `MySQL84`
- **Git**

Check your setup in PowerShell:

```powershell
echo $env:JAVA_HOME
& "$env:JAVA_HOME\bin\java.exe" --version
node --version
npm --version
Get-Service MySQL84
```

## One-Time Setup

### 1. Create the database

```powershell
& "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe" -u root -e "CREATE DATABASE IF NOT EXISTS inventory;"
```

Tables are created automatically by Hibernate the first time the backend starts.

### 2. Configure the backend

The committed file `backend/src/main/resources/application.properties` holds only non-secret settings. It reads the secrets from variables with **no default values**, so the app refuses to start if they are missing:

```properties
spring.config.import=optional:classpath:application-local.properties
spring.application.name=backend

# Database
spring.datasource.url=jdbc:mysql://localhost:3306/inventory
spring.datasource.username=root
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# Auth settings
app.jwt.expiration-ms=86400000
app.cors.allowed-origins=${CORS_ORIGINS:http://localhost:5173}
app.jwt.secret=${JWT_SECRET}
app.admin.username=${ADMIN_USERNAME}
app.admin.password=${ADMIN_PASSWORD}
```

Create your own **`backend/src/main/resources/application-local.properties`** with your real values. This file is git-ignored and must never be committed:

```properties
spring.datasource.password=YOUR_MYSQL_PASSWORD
app.jwt.secret=A_LONG_RANDOM_STRING_OF_AT_LEAST_32_CHARACTERS
app.admin.username=YOUR_ADMIN_USERNAME
app.admin.password=YOUR_ADMIN_PASSWORD
```

Generate a random JWT secret in PowerShell:

```powershell
[Convert]::ToBase64String((1..48 | ForEach-Object { Get-Random -Maximum 256 }))
```

On first startup, if the database has no admin yet, the app creates one from `app.admin.username` and `app.admin.password`. Changing these later has no effect once an admin exists.

### 3. Install frontend dependencies

```powershell
cd frontend
npm install
```

### 4. Optional: load sample data

To fill the products table with sample products, run your seed SQL (an `INSERT` into `inventory.products`) in MySQL Workbench or the `mysql` command line after the backend has started once and created the tables.

## How to Run (Every Time You Reopen the Project)

You need three things running: MySQL, the backend, and the frontend. The backend and frontend each need their own terminal window.

### Step 1: Make sure MySQL is running

```powershell
Get-Service MySQL84
```

If the status is **Stopped**, start it in an admin PowerShell:

```powershell
Start-Service MySQL84
```

### Step 2: Start the backend (terminal 1)

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Wait until you see `Started BackendApplication in X seconds`.

### Step 3: Start the frontend (terminal 2)

```powershell
cd frontend
npm run dev
```

### Step 4: Open the app

| What | Address |
|---|---|
| Frontend (React app) | http://localhost:5173 |
| Backend (API) | http://localhost:8080 |

Log in with the admin username and password from your `application-local.properties`. Opening the backend address directly in a browser shows an error or 401, which is expected because every endpoint is protected. In development the frontend reaches the API through the Vite proxy, which forwards `/api` to port 8080.

### Step 5: Stop everything

Press `Ctrl + C` in each terminal. To free memory you can stop MySQL too:

```powershell
Stop-Service MySQL84
```

## Quick Test Checklist

1. Log in as admin. You should see the **Users** link and an `ADMIN` badge.
2. Register a new account in a private window. It should be `STAFF` with no Users link.
3. As `STAFF`, open `/users`. You should see "Access denied".
4. As admin, add a product with quantity 5 and reorder level 10. It should show `LOW`.
5. Use the `+` and `-` buttons to change stock. Removing more than is in stock should show an error.
6. As `STAFF`, confirm there are no Add, Edit or Delete buttons on Products.

## API Overview

All endpoints are under `/api`. Protected endpoints need the header `Authorization: Bearer <token>`.

| Method | Endpoint | Access |
|---|---|---|
| POST | `/auth/login` | Public |
| POST | `/auth/register` | Public (creates `STAFF`) |
| GET | `/auth/me` | Any logged-in user |
| GET | `/users` | ADMIN |
| POST | `/users` | ADMIN |
| PUT | `/users/{id}` | ADMIN (role, enabled) |
| DELETE | `/users/{id}` | ADMIN |
| GET | `/products`, `/products/{id}` | ADMIN, STAFF |
| PATCH | `/products/{id}/stock` | ADMIN, STAFF |
| POST | `/products` | ADMIN |
| PUT | `/products/{id}` | ADMIN |
| DELETE | `/products/{id}` | ADMIN |

Error responses use the shape `{ "message": "..." }`. A missing or invalid token returns `401`, and a valid token without the required role returns `403`.

## Project Structure

```
Inventory Management System/
├── backend/                              Spring Boot REST API
│   ├── pom.xml                           Maven dependencies
│   ├── mvnw / mvnw.cmd                   Maven wrapper (no separate Maven install needed)
│   └── src/main/
│       ├── java/com/myname/backend/
│       │   ├── BackendApplication.java
│       │   ├── config/
│       │   │   ├── SecurityConfig.java       URL rules, CORS, JWT filter, password encoder
│       │   │   └── DataInitializer.java      Creates the first admin account
│       │   ├── controller/
│       │   │   ├── AuthController.java       Login, register, current user
│       │   │   ├── UserController.java       Admin user management
│       │   │   └── ProductController.java    Products and stock adjustment
│       │   ├── dto/                          Request and response objects
│       │   ├── exception/
│       │   │   └── GlobalExceptionHandler.java   Consistent JSON error messages
│       │   ├── model/                        Role, User, Product (database tables)
│       │   ├── repository/                   UserRepository, ProductRepository
│       │   ├── security/
│       │   │   ├── JwtService.java           Creates and reads tokens
│       │   │   ├── JwtAuthFilter.java        Checks the token on every request
│       │   │   └── CustomUserDetailsService.java
│       │   └── service/
│       │       └── ProductService.java       Product and stock business logic
│       └── resources/
│           ├── application.properties            Committed, no secrets
│           └── application-local.properties      Your secrets (git-ignored)
├── frontend/                             React app (Vite)
│   ├── package.json
│   ├── vite.config.js                    Dev server and /api proxy to port 8080
│   └── src/
│       ├── main.jsx                      Entry point (router and auth provider)
│       ├── App.jsx                       Routes
│       ├── index.css                     Styles
│       ├── api/axios.js                  Axios setup, token header, error helper
│       ├── auth/
│       │   ├── AuthContext.jsx           Login state and session restore
│       │   └── ProtectedRoute.jsx        Blocks pages by login and role
│       ├── components/
│       │   ├── Layout.jsx                Navbar and page frame
│       │   ├── ProductForm.jsx           Add and edit product form
│       │   └── StockAdjuster.jsx         +/- stock control
│       └── pages/
│           ├── Login.jsx
│           ├── Register.jsx
│           ├── Dashboard.jsx
│           ├── Products.jsx
│           └── Users.jsx
├── .gitignore
├── LICENSE
└── README.md
```

## Useful Commands

| Task | Command |
|---|---|
| Run backend | `cd backend` then `.\mvnw.cmd spring-boot:run` |
| Clean rebuild and run | `cd backend` then `.\mvnw.cmd clean spring-boot:run` |
| Build backend jar | `cd backend` then `.\mvnw.cmd clean package` |
| Run frontend | `cd frontend` then `npm run dev` |
| Build frontend for production | `cd frontend` then `npm run build` (output in `dist/`) |
| Open a MySQL prompt | `& "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe" -u root` |

## Troubleshooting

| Problem | Fix |
|---|---|
| `Could not resolve placeholder 'app.admin.username'` (or `JWT_SECRET`) | A secret is missing. Add it to `application-local.properties` with the exact key name shown in the setup section. |
| `Connection refused` when the backend starts | MySQL isn't running. Run `Start-Service MySQL84`. |
| `Access denied for user 'root'` | `spring.datasource.password` doesn't match your MySQL password. |
| `Unknown database 'inventory'` | Run the `CREATE DATABASE` command from the setup section. |
| `JAVA_HOME is not defined correctly` | Check `echo $env:JAVA_HOME`, fix it, then open a new terminal. |
| `Port 8080 already in use` | Close the old backend terminal, or set `server.port=8081`. |
| `Failed to resolve import "react-router-dom"` | Run `npm install axios react-router-dom` inside `frontend`. |
| `node` or `npm` not recognized | Open a fresh PowerShell window after installing Node.js. |
| Can't log in as admin after changing the admin password setting | The admin is only created when no admin exists. Change the password in the database, or delete the admin row and restart. |
| Plain `java` prints nothing in a terminal | Windows Path points to an old Oracle stub. Maven uses `JAVA_HOME`, so the project still runs. |
| Usernames with capital letters can't log in | Usernames are stored in lowercase. Use lowercase in the database. |

Editors may show "unknown property" warnings for the `app.*` settings. These are custom settings and the warnings are harmless.

## Deployment Notes

Do not commit secrets. On a hosting platform, set these as **environment variables** instead of using `application-local.properties`:

| Variable | Purpose |
|---|---|
| `JWT_SECRET` | Token signing key, at least 32 random characters. Use a different one from development. |
| `ADMIN_USERNAME`, `ADMIN_PASSWORD` | First admin account, created only if no admin exists |
| `CORS_ORIGINS` | The deployed frontend's address, e.g. `https://your-app.example.com` |
| Database URL, user and password | Point `spring.datasource.*` at the hosted MySQL (read them from environment variables too) |

For the frontend, set `VITE_API_URL` to the deployed backend's address. The Vite proxy only works on your own machine, so production builds must call the backend directly.

Before going live:

- Use strong, unique values for every secret above, and never reuse development values.
- Serve both frontend and backend over HTTPS.
- Delete any sample or test accounts, and remove sample products if they aren't wanted.
- Consider managing the database structure with migrations (for example Flyway) instead of `ddl-auto=update`.

## Security Notes

- Passwords are hashed with BCrypt and never returned by the API.
- The JWT is stored in the browser's `localStorage`, which is common for this setup but exposed if the site has a cross-site scripting bug. Never render untrusted HTML.
- Role changes and disabled accounts take effect immediately, because the user is loaded from the database on every request.
- Admins can't demote, disable or delete their own account, which prevents locking yourself out.

## License

Add your chosen license here (for example MIT).