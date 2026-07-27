# MentorBridge — The Nexus

A full-stack mentorship and knowledge-sharing platform connecting students, seniors, alumni, and industry mentors.

---

## Features

### For Students
- **Query Feed** — Ask questions publicly or target specific roles (seniors, alumni, mentors)
- **Networking** — Connect with seniors, alumni, and industry mentors
- **Resume Management** — Upload and get feedback on your resume
- **Leaderboard** — See top contributors in the community
- **Reputation System** — Earn points by helping others

### For Seniors, Alumni & Mentors
- **Answer Queries** — Help students and earn reputation points
- **Assigned Queries** — Receive targeted questions from students
- **Mentee Management** — Track and manage your mentee connections
- **Profile Showcase** — Display your expertise, company, and achievements

### For Administrators
- **Admin Panel** — Comprehensive dashboard with platform statistics
- **User Management** — View, lock, enable/disable user accounts
- **Feedback Management** — View and respond to user feedback
- **Query Oversight** — Monitor all queries and community activity

### Core Systems
- **Authentication** — Email/password with OTP verification, OAuth2 (Google, GitHub)
- **Notifications** — Real-time updates for query responses, assignments, and activity
- **Feedback System** — Users submit feedback, admins respond directly
- **Multi-role Support** — Student, Senior Student, Alumni, Mentor, Admin

---

## Tech Stack

### Backend
- **Java 17** with **Spring Boot 3.2.4**
- **Spring Security** — JWT authentication, OAuth2, role-based access control
- **Spring Data MongoDB** — MongoDB integration
- **MongoDB Atlas** — Cloud-hosted NoSQL database
- **Lombok** — Reduce boilerplate
- **JavaMail** — OTP email verification

### Frontend
- **React 18** with **Vite**
- **React Router v6** — Client-side routing
- **Tailwind CSS** — Utility-first styling
- **Framer Motion** — Smooth animations
- **Lucide React** — Icon library
- **Axios** — HTTP client

---

## Project Structure

```
MentorBridge/
├── backEnd/                          # Spring Boot backend
│   ├── src/main/java/com/myanatomy/sandboxpro/
│   │   ├── config/                   # Security, CORS, Admin initializer
│   │   ├── controller/               # REST API endpoints
│   │   ├── dto/                      # Data transfer objects
│   │   ├── exception/                # Global exception handling
│   │   ├── model/                    # JPA entities
│   │   ├── repository/               # Spring Data repositories
│   │   ├── security/                 # JWT, OAuth2, UserDetailsService
│   │   └── service/                  # Business logic
│   ├── src/main/resources/
│   │   ├── application-example.properties  # Template (copy to application.properties)
│   │   └── application.properties    # Your secrets (git-ignored)
│   └── pom.xml                       # Maven dependencies
│
├── frontEnd/                         # React frontend
│   ├── public/                       # Static assets
│   ├── src/
│   │   ├── assets/                   # Images
│   │   ├── components/common/        # Reusable components (Layout, ProtectedRoute)
│   │   ├── context/                  # React contexts (Auth, History)
│   │   ├── pages/                    # Page components
│   │   ├── services/                 # API clients
│   │   ├── App.jsx                   # Root component with routes
│   │   ├── index.css                 # Tailwind imports + global styles
│   │   └── main.jsx                  # React entry point
│   ├── index.html                    # HTML template
│   ├── package.json                  # npm dependencies
│   └── vite.config.js                # Vite configuration
│
├── .gitignore                        # Git ignore rules
└── README.md                         # This file
```

---

## Getting Started

### Prerequisites
- **Java 17+** — [Download](https://adoptium.net/)
- **Maven 3.8+** — [Download](https://maven.apache.org/download.cgi)
- **Node.js 18+** — [Download](https://nodejs.org/)
- **MongoDB Atlas Account** — [Sign up free](https://www.mongodb.com/cloud/atlas/register)

### 1. Clone the repository
```bash
git clone <your-repo-url>
cd MentorBridge
```

### 2. Database setup (MongoDB Atlas)

1. **Create a free MongoDB Atlas cluster:**
   - Go to [MongoDB Atlas](https://www.mongodb.com/cloud/atlas/register)
   - Create a new project (e.g., "MentorBridge")
   - Build a free M0 cluster (512MB storage)
   - Choose your preferred cloud provider and region

2. **Configure database access:**
   - Click "Database Access" → Add Database User
   - Create a username and strong password (save these!)
   - Grant "Read and write to any database" privilege

3. **Configure network access:**
   - Click "Network Access" → Add IP Address
   - For development: Click "Allow Access from Anywhere" (0.0.0.0/0)
   - For production: Add your server's specific IP address

4. **Get connection string:**
   - Click "Database" → "Connect" → "Connect your application"
   - Select "Java" driver version 4.3 or later
   - Copy the connection string (format: `mongodb+srv://...`)
   - You'll use this in step 3

### 3. Backend configuration
```bash
cd backEnd/src/main/resources
cp application.properties.template application.properties
```

Edit `application.properties` and fill in:
- **MongoDB URI** — Paste your MongoDB Atlas connection string
  - Replace `<username>` with your database user
  - Replace `<password>` with your database password
  - Replace `<database>` with `mentorbridge_db`
- **JWT secret** — Generate a strong random string (min 256-bit)
  ```bash
  # Generate using OpenSSL:
  openssl rand -base64 64
  ```
- **Gmail SMTP** — Use an [App Password](https://support.google.com/accounts/answer/185833)
  - Enable 2FA on your Google Account
  - Generate an App Password for "Mail"
  - Use the 16-character password (remove spaces)

### 4. Start the backend
```bash
cd backEnd
mvn clean install
mvn spring-boot:run
```

Backend runs on `http://localhost:8080`

On first startup, an admin user is auto-created:
- **Username:** `admin`
- **Password:** `Admin@123`
- **Email:** `admin@mentorbridge.com`

### 5. Start the frontend
```bash
cd frontEnd
npm install
npm run dev
```

Frontend runs on `http://localhost:5173`

---

## Default Admin Credentials

| Field | Value |
|---|---|
| Username | `admin` |
| Password | `Admin@123` |
| Email | `admin@mentorbridge.com` |

**⚠️ Change the admin password immediately in production!**

---

## API Endpoints

### Authentication
- `POST /api/auth/register` — Register new user
- `POST /api/auth/login` — Login with username/email + password
- `POST /api/auth/verify-email` — Verify email with OTP
- `POST /api/auth/forgot-password` — Request password reset OTP
- `POST /api/auth/reset-password` — Reset password with OTP

### Users
- `GET /api/users/profile` — Get current user profile
- `PUT /api/users/profile` — Update profile
- `GET /api/users/leaderboard` — Get top users by reputation
- `GET /api/users/role/{role}` — Get users by role
- `GET /api/users/network` — Get network connections
- `GET /api/users/experts` — Search experts for private queries
- `GET /api/users/dashboard-stats` — Get user dashboard stats

### Queries
- `POST /api/queries` — Create a query
- `GET /api/queries` — Get all public queries
- `GET /api/queries/popular` — Get popular queries
- `GET /api/queries/unresolved` — Get unresolved queries
- `GET /api/queries/my` — Get current user's queries
- `GET /api/queries/role/{role}` — Get queries for specific role
- `GET /api/queries/{id}` — Get query with responses
- `POST /api/queries/{id}/responses` — Submit a response
- `PUT /api/queries/responses/{id}/best` — Mark response as best answer

### Notifications
- `GET /api/notifications` — Get all notifications
- `GET /api/notifications/unread` — Get unread notifications
- `GET /api/notifications/unread-count` — Get unread count
- `PUT /api/notifications/{id}/read` — Mark as read
- `PUT /api/notifications/read-all` — Mark all as read

### Feedback
- `POST /api/feedback` — Submit feedback (any user)
- `GET /api/feedback/my` — Get own feedback (any user)
- `GET /api/feedback` — Get all feedback (admin only)
- `GET /api/feedback/unreviewed` — Get unreviewed feedback (admin only)
- `POST /api/feedback/{id}/respond` — Respond to feedback (admin only)

### Admin
- `GET /api/users/admin/all` — Get all users
- `GET /api/users/admin/stats` — Get platform statistics
- `PUT /api/users/admin/{id}/toggle-lock` — Lock/unlock user
- `PUT /api/users/admin/{id}/toggle-enable` — Enable/disable user

---

## User Roles

| Role | Description | Capabilities |
|---|---|---|
| **STUDENT** | Current student (not final year) | Ask queries, view leaderboard, connect with mentors |
| **SENIOR_STUDENT** | Final year student | Answer queries, guide juniors, earn reputation |
| **ALUMNI** | Graduate working in industry | Mentor students, answer queries, share experience |
| **MENTOR** | Industry professional | Provide expert guidance, review resumes |
| **ADMIN** | System administrator | Manage users, view feedback, platform oversight |

---

## Development

### Backend
```bash
cd backEnd
mvn clean compile          # Compile
mvn spring-boot:run        # Run dev server
mvn clean package          # Build JAR
```

### Frontend
```bash
cd frontEnd
npm run dev                # Dev server with hot reload
npm run build              # Production build
npm run preview            # Preview production build
```

---

## Environment Variables

### Backend (`application.properties`)
```properties
# MongoDB Atlas
spring.data.mongodb.uri=mongodb+srv://USERNAME:PASSWORD@CLUSTER.mongodb.net/DATABASE?retryWrites=true&w=majority
spring.data.mongodb.database=mentorbridge_db

# JWT
app.jwt-secret=YOUR_256_BIT_SECRET_KEY_GENERATE_USING_OPENSSL_RAND_BASE64_64

# Email (Gmail App Password)
spring.mail.username=YOUR_EMAIL@gmail.com
spring.mail.password=YOUR_16_CHARACTER_APP_PASSWORD

# Frontend URL
app.frontend.url=http://localhost:3000

# CORS
app.cors.allowed-origins=http://localhost:3000,http://localhost:5173
```

**Important Configuration Notes:**

1. **MongoDB Connection String Format:**
   ```
   mongodb+srv://<username>:<password>@<cluster>.mongodb.net/<database>?retryWrites=true&w=majority
   ```
   - Replace `<username>` with your MongoDB Atlas database user
   - Replace `<password>` with your database password (URL-encode special characters!)
   - Replace `<cluster>` with your cluster name (e.g., `cluster0.abc123`)
   - Replace `<database>` with `mentorbridge_db`

2. **Password Encoding:**
   If your MongoDB password contains special characters (@, #, $, etc.), URL-encode them:
   - `@` → `%40`
   - `#` → `%23`
   - `$` → `%24`
   - `:` → `%3A`
   - `/` → `%2F`
   - `?` → `%3F`

3. **JWT Secret Generation:**
   ```bash
   # Linux/Mac/Git Bash:
   openssl rand -base64 64
   
   # PowerShell:
   [Convert]::ToBase64String((1..64 | ForEach-Object { Get-Random -Maximum 256 }))
   ```

4. **Gmail App Password Setup:**
   - Go to [Google Account Security](https://myaccount.google.com/security)
   - Enable 2-Factor Authentication
   - Go to "App passwords"
   - Generate password for "Mail"
   - Use the 16-character password WITHOUT spaces

---

## Security Notes

- **Never commit `application.properties`** — Contains sensitive credentials (git-ignored automatically)
- **MongoDB Atlas Security:**
  - Use strong passwords for database users
  - Restrict IP whitelist to specific addresses in production
  - Enable audit logging for sensitive operations
  - Regularly rotate database passwords
- **JWT Secret:**
  - Generate a cryptographically strong secret (minimum 256-bit)
  - Never reuse secrets across environments
  - Rotate secrets periodically
- **Email Security:**
  - Use Gmail **App Passwords**, never your actual password
  - Enable 2-Factor Authentication on your Google Account
  - Revoke unused App Passwords
- **Admin Account:**
  - Change default admin password (`Admin@123`) immediately after first login
  - Use a strong, unique password
  - Store admin credentials securely
- **Production Checklist:**
  - Use HTTPS (SSL/TLS) for all traffic
  - Set `logging.level.org.springframework.data.mongodb=INFO` (disable DEBUG)
  - Enable MongoDB Atlas encryption at rest
  - Use environment-specific connection strings
  - Enable rate limiting on APIs
  - Implement CSRF protection
  - Regular security audits

---

## Troubleshooting

### Backend won't start

**MongoDB Connection Issues:**
- **Error: "SSL handshake error" or "Connection timeout"**
  - Check MongoDB Atlas Network Access whitelist includes your IP
  - Verify cluster is running (not paused)
  - Test connection using MongoDB Compass
  
- **Error: "Authentication failed"**
  - Verify database username and password are correct
  - Check for special characters in password (URL-encode them!)
  - Ensure database user has "Read and write" permissions

- **Error: "UnknownHostException"**
  - Check MongoDB connection string format
  - Verify cluster URL is correct
  - Check DNS resolution (try pinging the cluster)

**General Issues:**
- **Port 8080 in use:** Change `server.port` in application.properties or kill the process
  ```bash
  # Windows
  netstat -ano | findstr :8080
  taskkill /PID <PID> /F
  
  # Linux/Mac
  lsof -i :8080
  kill -9 <PID>
  ```

- **application.properties not found:**
  - Ensure you copied from `application.properties.template`
  - Check file is in `backEnd/src/main/resources/`

### Frontend won't connect to backend

- **CORS error:**
  - Add your frontend URL to `app.cors.allowed-origins` in application.properties
  - Clear browser cache and reload
  
- **401 Unauthorized:**
  - Check JWT token is being sent in `Authorization: Bearer <token>` header
  - Verify token hasn't expired
  - Check JWT secret matches backend configuration

- **Network error:**
  - Verify backend is running on `http://localhost:8080`
  - Check browser console for detailed error messages
  - Test API directly: `curl http://localhost:8080/api/auth/test`

### MongoDB Atlas Issues

- **Cluster paused:**
  - Free M0 clusters pause after 60 days of inactivity
  - Resume cluster from MongoDB Atlas dashboard

- **IP whitelist outdated:**
  - Your public IP may have changed
  - Update Network Access in MongoDB Atlas
  - For development: Use 0.0.0.0/0 (not secure for production!)

- **Connection string format:**
  - Ensure using SRV format: `mongodb+srv://...`
  - Include `?retryWrites=true&w=majority` parameters
  - Replace `<password>` placeholder with actual password

### Admin can't log in

- **Check admin was created:** Look for log message on backend startup:
  ```
  Admin user created successfully!
  Username: admin
  Password: Admin@123
  ```

- **Verify in database:** Use MongoDB Compass to check `users` collection

- **Wrong password:** Default is `Admin@123` (case-sensitive, includes special character)

### Back button not working

- Clear browser cache: Ctrl+Shift+Delete → Clear cached files
- Check browser console (F12) for JavaScript errors
- Verify `HistoryProvider` wraps routes in `App.jsx`
- Try hard refresh: Ctrl+F5 (Windows) or Cmd+Shift+R (Mac)

### Email not sending

- **Gmail blocks access:**
  - Ensure using App Password, not regular password
  - Enable 2-Factor Authentication first
  - Check "Less secure app access" is enabled (deprecated, use App Passwords instead)

- **SMTP connection error:**
  - Verify port 587 is not blocked by firewall
  - Check Gmail SMTP settings are correct
  - Test with a different email provider if needed

---

## License

MIT License — see LICENSE file for details.

---

## Contributors

Built with ❤️ by the MentorBridge team.

---

## Support

For issues, questions, or feature requests, use the in-app Feedback system or open a GitHub issue.
