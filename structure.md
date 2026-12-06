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
│       │   │   ├── DepartmentController.java Admin: departments and heads
│       │   │   ├── TeamController.java       HOD: team members and product assignments
│       │   │   ├── ProductController.java    Products and stock adjustment
│       │   │   └── ReportController.java     Stock reports for charts
│       │   ├── dto/                          Request and response objects
│       │   ├── model/                        Role, User, Department, Product, StockMovement
│       │   ├── repository/                   Spring Data repositories
│       │   ├── security/
│       │   │   ├── JwtService.java           Creates and reads tokens
│       │   │   ├── JwtAuthFilter.java        Checks the token on every request
│       │   │   └── CustomUserDetailsService.java
│       │   └── service/
│       │       ├── UserService.java          User management + role-change side effects
│       │       ├── DepartmentService.java    Departments and head assignment
│       │       ├── TeamService.java          HOD team and responsibility rules
│       │       ├── ProductService.java       Product visibility and stock permission rules
│       │       └── ReportService.java        Builds the chart data from stock movements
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
│       │   ├── Layout.jsx                Navbar (links change by role) and page frame
│       │   ├── ProductForm.jsx           Add and edit product form, with department picker
│       │   └── StockAdjuster.jsx         +/- stock control
│       └── pages/
│           ├── Login.jsx
│           ├── Register.jsx
│           ├── Dashboard.jsx
│           ├── Products.jsx
│           ├── Users.jsx                 Admin: user accounts
│           ├── Departments.jsx           Admin: departments and heads
│           ├── Team.jsx                  HOD: team and product assignments
│           └── Reports.jsx               Admin/HOD: charts and stock report
├── database/
│   ├── 1-allow-hod-role.sql              One-time fix for older databases
│   ├── 2-departments.sql                 Five starting departments + category mapping
│   └── 3-sample-stock-history.sql        Optional demo data for the report charts
├── .gitignore
├── LICENSE
└── README.md
```