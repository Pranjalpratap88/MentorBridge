# MentorBridge - Setup Guide

## Prerequisites

### Required Software
- **Java Development Kit (JDK)**: 17 or higher
- **Node.js**: 18.x or higher
- **MySQL**: 8.0 or higher
- **Maven**: 3.8+ (or use Maven Wrapper)
- **Git**: Latest version

### Recommended Tools
- **IntelliJ IDEA** (for backend) or **VS Code**
- **Postman** (for API testing)
- **MySQL Workbench** (for database management)

---

## 🚀 Quick Start

### 1. Clone the Repository

```bash
git clone https://github.com/YOUR_USERNAME/MentorBridge.git
cd MentorBridge
```

### 2. Database Setup

#### Create Database
```sql
CREATE DATABASE sandboxpro_db;
USE sandboxpro_db;
```

#### Run Migration Scripts (in order)
```bash
# Navigate to backend folder
cd backEnd

# Run migrations (Spring Boot will auto-create tables on first run)
# Or manually run SQL scripts if needed
```

### 3. Backend Setup

#### Configure Application Properties
```bash
cd backEnd/src/main/resources
cp application.properties.template application.properties
```

#### Edit `application.properties`
```properties
# Database
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD

# JWT Secret (generate a strong key)
jwt.secret=YOUR_SUPER_SECRET_KEY

# Email (Gmail App Password)
spring.mail.username=your.email@gmail.com
spring.mail.password=YOUR_APP_PASSWORD
```

#### Build and Run Backend
```bash
# Using Maven Wrapper (recommended)
./mvnw clean install
./mvnw spring-boot:run

# OR using installed Maven
mvn clean install
mvn spring-boot:run
```

Backend will start at: **http://localhost:8080**

### 4. Frontend Setup

#### Install Dependencies
```bash
cd frontEnd
npm install
```

#### Run Development Server
```bash
npm run dev
```

Frontend will start at: **http://localhost:5173** or **http://localhost:5174**

---

## 📋 Configuration Details

### Backend Configuration

#### Database Configuration
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/sandboxpro_db
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD
```

#### JWT Configuration
Generate a secure secret key:
```bash
# Using OpenSSL
openssl rand -base64 64

# Or use online generator
https://www.allkeysgenerator.com/Random/Security-Encryption-Key-Generator.aspx
```

#### Email Configuration (Gmail)
1. Enable 2-Step Verification in your Google Account
2. Generate App Password: https://myaccount.google.com/apppasswords
3. Use the generated 16-character password in `application.properties`

```properties
spring.mail.username=your.email@gmail.com
spring.mail.password=xxxx xxxx xxxx xxxx  # Remove spaces
```

### Frontend Configuration

Create `.env.local` (optional):
```bash
VITE_API_URL=http://localhost:8080/api
```

---

## 🗄️ Database Setup

### Initial Data

#### 1. Create Admin User (Optional)
The application auto-creates an admin user on first startup:
- **Email**: `admin@mentorbridge.com`
- **Password**: `Admin@123`
- **Role**: `ADMIN`

#### 2. Initialize Mentor Levels
The application auto-initializes 15 mentor levels on startup.

#### 3. Load College Data
College data is automatically loaded from `datasets/data/` folder.

---

## 🧪 Testing

### Backend Tests
```bash
cd backEnd
./mvnw test
```

### Frontend Tests
```bash
cd frontEnd
npm run test
```

### Test Users
After running the application, you can create test users:

**Student:**
- Email: `student@test.com`
- Password: `Test@123`

**Senior Student:**
- Email: `senior@test.com`
- Password: `Test@123`

**Alumni:**
- Email: `alumni@test.com`
- Password: `Test@123`

---

## 📁 Project Structure

```
MentorBridge/
├── backEnd/                    # Spring Boot Backend
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/           # Java source code
│   │   │   └── resources/      # Configuration files
│   │   └── test/               # Test files
│   ├── uploads/                # User uploaded files
│   └── pom.xml                 # Maven configuration
├── frontEnd/                   # React Frontend
│   ├── src/
│   │   ├── components/         # React components
│   │   ├── pages/              # Page components
│   │   ├── services/           # API services
│   │   ├── context/            # React context
│   │   └── styles/             # CSS files
│   ├── public/                 # Static assets
│   └── package.json            # NPM configuration
├── datasets/                   # College data
│   └── data/                   # JSON data files
├── .gitignore                  # Git ignore rules
└── README.md                   # Project documentation
```

---

## 🔧 Troubleshooting

### Backend Issues

#### Port Already in Use
```bash
# Change port in application.properties
server.port=8081
```

#### Database Connection Failed
- Check MySQL is running: `sudo systemctl status mysql`
- Verify database exists: `SHOW DATABASES;`
- Check credentials in `application.properties`

#### Email Not Sending
- Verify Gmail App Password is correct
- Check Gmail security settings
- Enable "Less secure app access" if needed

### Frontend Issues

#### Port Already in Use
```bash
# Frontend will auto-use next available port (5174, 5175, etc.)
# Or specify in vite.config.js
```

#### API Connection Failed
- Verify backend is running on port 8080
- Check CORS configuration in backend
- Verify API URL in frontend service files

---

## 🚀 Deployment

### Backend Deployment

#### Build JAR
```bash
cd backEnd
./mvnw clean package
```

JAR file: `backEnd/target/sandboxpro-0.0.1-SNAPSHOT.jar`

#### Run JAR
```bash
java -jar target/sandboxpro-0.0.1-SNAPSHOT.jar
```

### Frontend Deployment

#### Build for Production
```bash
cd frontEnd
npm run build
```

Build output: `frontEnd/dist/`

#### Deploy to Hosting
- **Vercel**: Connect GitHub repo
- **Netlify**: Connect GitHub repo
- **AWS S3 + CloudFront**: Upload dist folder
- **Heroku**: Use buildpack

---

## 🔐 Security Considerations

### Before Deployment

1. **Change Default Credentials**
   - Update admin password
   - Use strong JWT secret
   - Rotate database password

2. **Environment Variables**
   - Never commit `.env` files
   - Use environment-specific configs
   - Store secrets in vault

3. **CORS Configuration**
   - Update `cors.allowed-origins` for production domain
   - Remove localhost URLs

4. **Database**
   - Use SSL connection in production
   - Enable query logging only in development
   - Regular backups

5. **File Uploads**
   - Validate file types
   - Scan for malware
   - Use cloud storage (AWS S3, Cloudinary)

---

## 📚 Additional Resources

- **Spring Boot Docs**: https://spring.io/projects/spring-boot
- **React Docs**: https://react.dev/
- **Vite Docs**: https://vitejs.dev/
- **MySQL Docs**: https://dev.mysql.com/doc/

---

## 🤝 Contributing

1. Fork the repository
2. Create feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit changes (`git commit -m 'Add AmazingFeature'`)
4. Push to branch (`git push origin feature/AmazingFeature`)
5. Open Pull Request

---

## 📄 License

This project is licensed under the MIT License.

---

## 👥 Support

For issues and questions:
- Open an issue on GitHub
- Contact: support@mentorbridge.com

---

**Last Updated**: January 2026  
**Version**: 2.0
