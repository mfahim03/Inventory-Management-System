# Inventory Management System

A full-stack inventory management web app with department-based, role-based access. A React frontend talks to a Spring Boot REST API secured with JWT, and data is stored in MySQL.

## Features

- **Authentication:** register, log in and log out, using JWT tokens and BCrypt-hashed passwords
- **Roles:** `ADMIN`, `HOD` (Head of Department) and `STAFF`, enforced on both the API and the UI
- **Departments:** admins create departments and appoint a Head of Department (HOD) for each
- **Teams:** an HOD adds staff to their department and decides which products each person is responsible for
- **User management (admin):** create users, change roles, enable or disable accounts, delete users
- **Products:** add, edit, delete and view products with SKU, category, department, price, quantity and reorder level
- **Stock control:** add or remove stock per product, with quantity never going below zero
- **Low-stock warnings:** `LOW` and `OUT` badges when quantity reaches the reorder level
- **Search, filter and pagination:** search by name, SKU, category or department; filter low stock; 10/25/50 rows per page
- **Reports (admin and HOD):** daily, weekly, monthly and yearly charts of stock in vs stock out, most active products, staff activity, and current low-stock items, with a print/PDF option
- **Dashboard:** product count, units in stock, low or out-of-stock count, and stock value or "products you manage" depending on role

## Roles and Permissions

| Action | ADMIN | HOD | STAFF |
|---|:---:|:---:|:---:|
| Log in, view dashboard | ✅ | ✅ | ✅ |
| View products in their own department | ✅ (all departments) | ✅ | ✅ |
| Add or remove stock | ✅ (any product) | ✅ (own department) | ✅ (only products assigned to them) |
| Add, edit, delete products | ✅ | ❌ | ❌ |
| Create departments, appoint HOD | ✅ | ❌ | ❌ |
| Add staff to their department, assign products to them | ❌ | ✅ | ❌ |
| Manage users (create, role, enable, delete) | ✅ | ❌ | ❌ |
| View reports (daily/weekly/monthly/yearly) | ✅ (all or one department) | ✅ (own department) | ❌ |

New accounts created through the public Register page are always `STAFF`, with no department. An HOD must add them to a department before they can see or manage any products. Only an admin can turn a `STAFF` account into an `HOD`, and only by assigning them as head of a department (Departments page), not from the Users page.

## Tech Stack

| Layer | Technology |
|---|---|
| Frontend | React (Vite, JavaScript), Axios, React Router, Recharts |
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

### 4. Allow the HOD role (one-time, existing databases only)

If your `users` table was created before the HOD feature existed, its `role` column only allows `ADMIN` and `STAFF`. Run this once so `HOD` can be stored (a brand-new database doesn't need this step, since Hibernate creates the column correctly from the start):

```powershell
& "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe" -u root -e "ALTER TABLE inventory.users MODIFY role VARCHAR(20) NOT NULL;"
```

### 5. Create the departments

Start the backend once so Hibernate creates the `departments`, `stock_movements` and `product_managers` tables, then run:

```sql
INSERT IGNORE INTO inventory.departments (name, description) VALUES
    ('Information Technology', 'Computers, peripherals and electronics'),
    ('Administration',        'Office supplies and stationery'),
    ('Facilities',            'Furniture and fittings'),
    ('Housekeeping',          'Cleaning supplies'),
    ('Logistics',             'Packaging and shipping materials');
```

More departments can be added later from the **Departments** page as an admin, so these five are just a starting point.

### 6. Optional: load sample data

To fill the products table with sample products, run your seed SQL (an `INSERT` into `inventory.products`) in MySQL Workbench or the `mysql` command line after the backend has started once and created the tables. If you use the 50-product sample set, this assigns each one to a matching department:

```sql
UPDATE inventory.products p
JOIN inventory.departments d
  ON d.name = CASE p.category
        WHEN 'Electronics'     THEN 'Information Technology'
        WHEN 'Office Supplies' THEN 'Administration'
        WHEN 'Furniture'       THEN 'Facilities'
        WHEN 'Cleaning'        THEN 'Housekeeping'
        WHEN 'Packaging'       THEN 'Logistics'
      END
SET p.department_id = d.id;
```

To see the report charts with some history right away, run `database/3-sample-stock-history.sql` after creating a few staff accounts. It inserts sample stock movements spread across the last year; it doesn't change any product's current quantity, and can be removed with `DELETE FROM inventory.stock_movements;`.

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

1. Log in as admin. You should see **Departments**, **Users** and **Reports** in the navbar.
2. On **Departments**, pick a head for one department and save. That person's role becomes `HOD`.
3. Register two staff accounts in private windows (they start with no department).
4. Log in as the HOD, open **My Team**, add both staff members, then **Assign products** to one of them.
5. Log in as that staff member: they should see only their department's products, with +/− buttons only on assigned ones, and "View only" elsewhere.
6. Log in as the other staff member (no products assigned): all rows should say "View only".
7. As the HOD or admin, open **Reports** and switch between Daily, Weekly, Monthly and Yearly.
8. As admin, confirm the API blocks an unassigned staff member from adjusting stock directly (see API Overview below for the request).

## API Overview

All endpoints are under `/api`. Protected endpoints need the header `Authorization: Bearer <token>`. Some endpoints also apply finer rules inside the service layer (for example, which specific products a user may see or adjust), not just the role check in the table.

| Method | Endpoint | Access |
|---|---|---|
| POST | `/auth/login` | Public |
| POST | `/auth/register` | Public (creates `STAFF`, no department) |
| GET | `/auth/me` | Any logged-in user |
| GET, POST | `/users` | ADMIN |
| PUT, DELETE | `/users/{id}` | ADMIN |
| GET, POST | `/departments` | ADMIN |
| PUT | `/departments/{id}/head` | ADMIN |
| GET | `/team` | HOD (own department) |
| POST | `/team/members` | HOD (add staff to own department) |
| DELETE | `/team/members/{userId}` | HOD |
| PUT | `/team/members/{userId}/products` | HOD (assign product responsibilities) |
| GET | `/products`, `/products/{id}` | ADMIN (all), HOD/STAFF (own department only) |
| PATCH | `/products/{id}/stock` | ADMIN (any), HOD (own department), STAFF (only assigned products) |
| POST, PUT, DELETE | `/products` | ADMIN |
| GET | `/reports/stock?period=daily\|weekly\|monthly\|yearly&departmentId=` | ADMIN, HOD (own department; `departmentId` is ignored for HOD) |

Error responses use the shape `{ "message": "..." }`. A missing or invalid token returns `401`. A valid token without the required role, or an attempt to act on a product outside the caller's department, returns `403`.

## Project Structure

```
See the [project structure](./PROJECTSTRUCTURE.md)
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
| `Data truncated for column 'role'` or can't save a user as `HOD` | Run the `ALTER TABLE ... MODIFY role VARCHAR(20)` statement from setup step 4. |
| `Connection refused` when the backend starts | MySQL isn't running. Run `Start-Service MySQL84`. |
| `Access denied for user 'root'` | `spring.datasource.password` doesn't match your MySQL password. |
| `Unknown database 'inventory'` | Run the `CREATE DATABASE` command from the setup section. |
| `JAVA_HOME is not defined correctly` | Check `echo $env:JAVA_HOME`, fix it, then open a new terminal. |
| `Port 8080 already in use` | Close the old backend terminal, or set `server.port=8081`. |
| `Failed to resolve import "react-router-dom"` or `"recharts"` | Run `npm install axios react-router-dom recharts` inside `frontend`. |
| `node` or `npm` not recognized | Open a fresh PowerShell window after installing Node.js. |
| Can't log in as admin after changing the admin password setting | The admin is only created when no admin exists. Change the password in the database, or delete the admin row and restart. |
| A staff member sees no products at all | They haven't been added to a department yet. Ask their HOD to add them on the My Team page. |
| A staff member sees products but no +/- buttons | They're in the department but haven't been assigned those specific products. An HOD assigns them on My Team > Assign products. |
| Reports show no data | No stock movements have been recorded yet in that period. Use the +/- buttons on Products, or load the optional sample history (setup step 6). |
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
- Delete any sample or test accounts, and remove sample products and sample stock history if they aren't wanted.
- Run the `database/` scripts (in order) against the production database once, the same way you did locally.
- Consider managing the database structure with migrations (for example Flyway) instead of `ddl-auto=update`.

## Security Notes

- Passwords are hashed with BCrypt and never returned by the API.
- The JWT is stored in the browser's `localStorage`, which is common for this setup but exposed if the site has a cross-site scripting bug. Never render untrusted HTML.
- Role changes and disabled accounts take effect immediately, because the user is loaded from the database on every request.
- Admins can't demote, disable or delete their own account, which prevents locking yourself out.
- Product visibility and stock-adjustment permissions are enforced on the server (not just hidden in the UI), so a disabled button can't be bypassed by calling the API directly.

## License

Add your chosen license here (for example MIT).