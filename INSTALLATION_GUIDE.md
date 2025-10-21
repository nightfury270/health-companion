# Smart Health Companion - Installation Guide (Cross-Platform)

This guide will help you set up and run the Smart Health Companion application on both Windows and macOS without Docker.

## 📋 Prerequisites

### Required Software

1. **Java 17 or higher**
   - Download from: https://adoptium.net/
   - Install and add to system PATH
   - Verify: `java -version`

2. **Maven (for full backend functionality)**
   - Download from: https://maven.apache.org/download.cgi
   - Extract to `C:\Program Files\Apache\maven`
   - Add `C:\Program Files\Apache\maven\bin` to PATH
   - Verify: `mvn -version`

3. **MySQL (for database)**
   - Download from: https://dev.mysql.com/downloads/mysql/
   - Install with root password
   - Add MySQL to system PATH
   - Verify: `mysql --version`

### Optional Software

4. **Nginx (for production deployment)**
   - Download from: http://nginx.org/en/download.html
   - Extract and configure
   - Verify: `nginx -v`

## 🚀 Quick Installation

### Option 1: Universal Setup (Recommended)

1. **Run the installer:**
   ```bash
   # macOS/Linux
   ./install-requirements.sh
   
   # Windows (if you have Git Bash or WSL)
   ./install-requirements.sh
   ```

2. **Set up the database:**
   ```bash
   # macOS/Linux
   ./setup-database.sh
   
   # Windows (if you have Git Bash or WSL)
   ./setup-database.sh
   ```

3. **Start the application:**
   ```bash
   # Start Spring Boot application
   mvn spring-boot:run
   ```

### Option 2: Manual Setup

Follow the detailed steps below for manual installation.

## 📊 Database Setup

### Step 1: Install MySQL

1. Download MySQL from the official website
2. Run the installer and follow the setup wizard
3. Set a strong root password
4. Make sure to add MySQL to your system PATH

### Step 2: Create Database and User

1. Open Terminal (macOS/Linux) or Command Prompt (Windows)
2. Navigate to your project directory
3. Run the database setup script:
   ```bash
   # macOS/Linux
   ./setup-database.sh
   
   # Windows (if you have Git Bash or WSL)
   ./setup-database.sh
   ```

This will:
- Create databases: `smart_health_companion` and `smart_health_companion_dev`
- Create user: `health_user` with password `health_password`
- Run schema and seed data scripts

### Step 3: Verify Database Setup

Connect to MySQL and verify:
```sql
mysql -u health_user -phealth_password
SHOW DATABASES;
USE smart_health_companion;
SHOW TABLES;
```

## 🔧 Application Configuration

### Environment Variables

Create a `.env` file in the project root (copy from `env.example`):

```env
# Database Configuration
DB_USERNAME=health_user
DB_PASSWORD=health_password
DB_HOST=localhost
DB_PORT=3306
DB_NAME=smart_health_companion

# JWT Configuration
JWT_SECRET=your_very_long_and_secure_jwt_secret_key_at_least_256_bits
JWT_EXPIRATION=86400000

# Optional: External APIs
GOOGLE_PLACES_API_KEY=your_google_places_api_key_here
TWILIO_ACCOUNT_SID=your_twilio_account_sid
TWILIO_AUTH_TOKEN=your_twilio_auth_token
```

## 🚀 Running the Application

### Start the Application

Run the Spring Boot application:

```bash
mvn spring-boot:run
```

This will:
- Start Spring Boot backend on port 8080
- Connect to MySQL database
- Provide all features

## 🌐 Accessing the Application

### URLs

- **Frontend**: http://localhost:3001
- **Backend API**: http://localhost:8080/api
- **Database Console**: http://localhost:8080/h2-console (if using H2)

### Default Credentials

- **Username**: admin
- **Password**: admin123

## 🔧 Production Deployment

### Using Nginx (Recommended)

1. **Install Nginx:**
   - Download from http://nginx.org/en/download.html
   - Extract to `C:\nginx`

2. **Configure Nginx:**
   - Copy `nginx/nginx-local.conf` to `C:\nginx\conf\nginx.conf`
   - Update paths in the configuration file

3. **Start Nginx:**
   ```bash
   C:\nginx\nginx.exe
   ```

4. **Access the application:**
   - http://localhost (via Nginx)
   - http://localhost:3001 (direct frontend)
   - http://localhost:8080 (direct backend)

### SSL Configuration (Optional)

For HTTPS in production:

1. Obtain SSL certificates
2. Update nginx configuration with SSL settings
3. Configure Spring Boot for HTTPS

## 🛠️ Troubleshooting

### Common Issues

#### Java Not Found
```
ERROR: Java is not installed or not in PATH
```
**Solution:** Install Java 17+ and add to PATH

#### Maven Not Found
```
WARNING: Maven not found. Using simple server mode.
```
**Solution:** Install Maven and add to PATH, or use simple mode

#### MySQL Connection Failed
```
WARNING: Cannot connect to MySQL database.
```
**Solution:** 
- Ensure MySQL is running
- Run `setup-database.bat`
- Check credentials in `.env` file

#### Port Already in Use
```
Address already in use: bind
```
**Solution:**
- Close other applications using ports 8080/3001
- Or modify port configuration

### Logs and Debugging

#### Application Logs
- Spring Boot: `backend/logs/application.log`
- Nginx: `nginx/logs/access.log` and `nginx/logs/error.log`

#### Database Logs
- MySQL: Check MySQL error log (usually in MySQL data directory)

#### Debug Mode
Set environment variable for debug logging:
```bash
set LOG_LEVEL=DEBUG
mvn spring-boot:run
```

## 📁 Project Structure

```
smart-health-companion/
├── backend/                 # Spring Boot application
│   ├── src/main/java/      # Java source code
│   ├── src/main/resources/ # Configuration files
│   └── pom.xml            # Maven dependencies
├── frontend/               # Web application
│   ├── index.html         # Main page
│   ├── css/               # Stylesheets
│   └── js/                # JavaScript files
├── mobile/                # Mobile-optimized PWA
├── sql/                   # Database scripts
│   ├── schema.sql         # Database schema
│   └── seed_data.sql      # Sample data
├── nginx/                 # Web server configuration
├── setup-database.sh      # Database setup
├── install-requirements.sh # Requirements installer
└── .env                   # Environment variables
```

## 🔐 Security Considerations

### Production Security

1. **Change default passwords:**
   - Database passwords
   - JWT secret key
   - Admin user password

2. **Enable HTTPS:**
   - Obtain SSL certificates
   - Configure nginx for HTTPS
   - Update Spring Boot configuration

3. **Database security:**
   - Use strong passwords
   - Limit database user privileges
   - Enable SSL connections

4. **Application security:**
   - Keep dependencies updated
   - Use environment variables for secrets
   - Enable security headers

## 📞 Support

### Getting Help

1. **Check logs** for error messages
2. **Verify prerequisites** are installed correctly
3. **Check port availability** (8080, 3001, 3306)
4. **Review configuration** files

### Common Commands

```bash
# Check Java version
java -version

# Check Maven version
mvn -version

# Check MySQL status
mysql -u root -p -e "SELECT 1;"

# Check port usage
netstat -an | findstr :8080
netstat -an | findstr :3001

# Kill processes on ports
netstat -aon | findstr :8080
taskkill /f /pid <PID>
```

## 🎉 Success!

Once everything is running, you should see:

- ✅ Backend server running on port 8080
- ✅ Frontend server running on port 3001
- ✅ Database connected and initialized
- ✅ Application accessible at http://localhost:3001

Enjoy your Smart Health Companion! 🏥✨
