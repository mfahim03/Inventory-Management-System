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