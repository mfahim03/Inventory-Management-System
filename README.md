# Inventory Management System

A full-stack inventory management web app. The React frontend talks to a Spring Boot REST API, which stores data in MySQL.

## Tech Stack

| Layer | Technology |
|---|---|
| Frontend | React (Vite, JavaScript), Axios, React Router |
| Backend | Java 21, Spring Boot 3.x, Spring Web, Spring Security, Spring Data JPA, Bean Validation |
| Database | MySQL 8.4 |
| Build tools | Maven (via the included `mvnw` wrapper), npm |
| Dev tools | Git, VS Code / IntelliJ IDEA, MySQL Workbench (optional) |

## Prerequisites

Install these once:

- **JDK 21** (`JAVA_HOME` must point to it)
- **Node.js LTS** (includes npm)
- **MySQL Server 8.4** (running as the Windows service `MySQL84`)
- **Git**

Check your setup:

```powershell
echo $env:JAVA_HOME
& "$env:JAVA_HOME\bin\java.exe" --version
node --version
npm --version
Get-Service MySQL84
```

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

The backend shows a login page or a 401/403 response when you open it directly. This is expected because Spring Security protects every endpoint. The frontend reaches the API through a proxy, so `/api/...` calls from React are forwarded to port 8080.

### Step 5: Stop everything

Press `Ctrl + C` in each terminal. If you want to free memory, stop MySQL too:

```powershell
Stop-Service MySQL84
```

## Project Structure

```
Inventory Management System/
├── backend/                         Spring Boot REST API
│   ├── pom.xml                      Maven dependencies
│   ├── mvnw / mvnw.cmd              Maven wrapper (no separate Maven install needed)
│   └── src/
│       ├── main/
│       │   ├── java/com/myname/backend/
│       │   │   ├── BackendApplication.java   App entry point
│       │   │   ├── config/                   Security and CORS configuration
│       │   │   ├── controller/               REST controllers (/api/...)
│       │   │   ├── model/                    JPA entities (database tables)
│       │   │   ├── repository/               Spring Data repositories
│       │   │   ├── service/                  Business logic
│       │   │   └── dto/                      Request/response objects
│       │   └── resources/
│       │       └── application.properties    Database and server settings
│       └── test/                             Tests
├── frontend/                        React app (Vite)
│   ├── package.json                 npm dependencies and scripts
│   ├── vite.config.js               Dev server and /api proxy to port 8080
│   ├── index.html
│   └── src/
│       ├── main.jsx                 React entry point
│       ├── App.jsx                  Routes
│       ├── api/                     Axios setup
│       ├── components/              Reusable UI pieces
│       └── pages/                   Login, Dashboard, Products, etc.
├── .gitignore
├── LICENSE
└── README.md
```

Folders such as `config/`, `controller/`, `model/`, `repository/`, `service/`, `dto/`, `api/`, `components/` and `pages/` are created as features are added.

## Useful Commands

| Task | Command |
|---|---|
| Run backend | `cd backend` then `.\mvnw.cmd spring-boot:run` |
| Run backend tests | `cd backend` then `.\mvnw.cmd test` |
| Build backend jar | `cd backend` then `.\mvnw.cmd clean package` |
| Run frontend | `cd frontend` then `npm run dev` |
| Build frontend for production | `cd frontend` then `npm run build` (output in `dist/`) |
| Open a MySQL prompt | `& "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe" -u root` |

## Troubleshooting

| Problem | Fix |
|---|---|
| `Connection refused` when the backend starts | MySQL isn't running. Run `Start-Service MySQL84`. |
| `Access denied for user 'root'` | The password in `application.properties` doesn't match MySQL. |
| `Unknown database 'inventory'` | Run the `CREATE DATABASE` command from the setup section. |
| `JAVA_HOME is not defined correctly` | Check `echo $env:JAVA_HOME`, fix it, then open a new terminal. |
| `Port 8080 already in use` | Close the old backend terminal, or set `server.port=8081`. |
| `Port 5173 already in use` | Close the old frontend terminal. Vite may pick another port automatically. |
| `node` or `npm` not recognized | Open a fresh PowerShell window after installing Node.js. |
| Plain `java` prints nothing | Windows Path still points to an old Oracle stub. Maven uses `JAVA_HOME`, so the project still runs. |

## Deployment Notes

When deploying, move settings into environment variables rather than committing them:

- Backend: `DB_URL`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET`, and the frontend's allowed origin for CORS
- Frontend: `VITE_API_URL` pointing at the deployed backend

The Vite dev proxy only works on your own machine, so production builds must call the backend's real URL.