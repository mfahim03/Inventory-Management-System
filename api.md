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