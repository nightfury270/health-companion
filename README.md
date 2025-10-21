# Smart Health Companion - Cross-Platform

A comprehensive health companion application that works on both Windows and macOS, providing symptom checking, first aid guidance, health tracking, and emergency features.

Visual Studio Code is recommended for the best development experience.

## 📋 Prerequisites

### Required
- **Java 17+** (recommended) or **Java 21** - Download from [Adoptium](https://adoptium.net/)
- **Maven** (for full functionality) - Download from [Apache Maven](https://maven.apache.org/download.cgi)
- **MySQL** (for database) - Download from [MySQL](https://dev.mysql.com/downloads/mysql/)

### Java Version Support
The project supports Java 17+ and Java 21. For best compatibility, use Java 17 or 21.

**For Spring Boot (Full Mode):**
```bash
# Compile with Maven
mvn clean compile

# Run the application
mvn spring-boot:run
```

### Installation by Platform

#### Windows
```bash
# Install Java
# Download from https://adoptium.net/

# Install Maven
# Download from https://maven.apache.org/download.cgi

# Install MySQL
# Download from https://dev.mysql.com/downloads/mysql/
```

#### macOS
```bash
# Install using Homebrew
brew install openjdk@17
brew install maven
brew install mysql

# Or install manually from official websites
```

#### Linux (Ubuntu/Debian)
```bash
# Install using apt
sudo apt-get update
sudo apt-get install openjdk-17-jdk
sudo apt-get install maven
sudo apt-get install mysql-server
```

## 🔧 Installation

### Automated Installation
1. Run `install-requirements.sh` (macOS/Linux)
2. Run `setup-database.sh` (macOS/Linux)
3. Start the application using Maven: `mvn spring-boot:run`

### Manual Installation
See [INSTALLATION_GUIDE.md](INSTALLATION_GUIDE.md) for detailed instructions.

## 🌐 Access URLs

- **Frontend**: http://localhost:3001
- **Backend API**: http://localhost:8080/api
- **Database Console**: http://localhost:8080/h2-console (if using H2)

### Default Login
- **Username**: admin
- **Password**: admin123

## 📱 Features

### ✅ Core Features (All Modes)
- **User Authentication**: Secure login/signup system
- **Symptom Checker**: AI-powered symptom analysis
- **Healthcare Finder**: Locate nearby medical facilities
- **Responsive Design**: Works on desktop, tablet, and mobile
- **Progressive Web App**: Installable on mobile devices

### 🔥 Full Features (Maven + MySQL)
- **Health Records**: Track vital signs, medications, and health logs
- **Emergency Alerts**: SOS system with location sharing
- **First Aid Guidance**: Offline-accessible emergency procedures
- **Medication Reminders**: Automated medication tracking
- **Data Persistence**: All data saved to MySQL database
- **Advanced Analytics**: Health trend analysis


## 🏗️ Architecture

### Full Application Stack
```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Frontend      │    │   Backend       │    │   Database      │
│   (Port 3001)   │◄──►│   (Port 8080)   │◄──►│   (MySQL)       │
│   HTML/CSS/JS   │    │   Spring Boot   │    │   Port 3306     │
└─────────────────┘    └─────────────────┘    └─────────────────┘
```


## 📁 Project Structure

```
smart-health-companion/
├── backend/                    # Spring Boot application
│   ├── src/main/java/         # Java source code
│   │   └── com/smarthealth/   # Main package
│   │       ├── controller/    # REST controllers
│   │       ├── service/       # Business logic
│   │       ├── entity/        # JPA entities
│   │       ├── repository/    # Data access
│   │       └── security/      # Security configuration
│   ├── src/main/resources/    # Configuration files
│   │   └── application.yml    # Application settings
│   └── pom.xml               # Maven dependencies
├── frontend/                  # Web application
│   ├── index.html            # Main page
│   ├── css/                  # Stylesheets
│   │   └── styles.css        # Main styles
│   ├── js/                   # JavaScript files
│   │   └── app.js            # Main application logic
│   ├── manifest.json         # PWA manifest
│   └── sw.js                 # Service worker
├── mobile/                   # Mobile-optimized PWA
│   ├── index.html            # Mobile main page
│   ├── css/                  # Mobile styles
│   └── js/                   # Mobile JavaScript
├── nginx/                    # Web server configuration
│   └── nginx-local.conf      # Local nginx config
├── sql/                      # Database scripts
│   ├── schema.sql            # Database schema
│   └── seed_data.sql         # Sample data
├── setup-database.sh         # Database setup script
├── install-requirements.sh   # Requirements installer
└── Documentation files...
```

## 🔧 Configuration

### Environment Variables
Create a `.env` file in the project root with your values:

```env
# Database
DB_USERNAME=health_user
DB_PASSWORD=health_password
DB_HOST=localhost
DB_PORT=3306
DB_NAME=smart_health_companion

# JWT
JWT_SECRET=your_secret_key_here
JWT_EXPIRATION=86400000

# Optional APIs
GOOGLE_PLACES_API_KEY=your_api_key
TWILIO_ACCOUNT_SID=your_twilio_sid
```

### Application Profiles
- **dev**: Development mode with H2 database
- **prod**: Production mode with MySQL
- **test**: Testing mode with in-memory database

## 🚀 Deployment Options

### 1. Development (Default)
```bash
mvn spring-boot:run
```
- Uses MySQL database
- Full Spring Boot backend
- All features available

### 2. Production with Nginx
1. Install Nginx
2. Configure `nginx/nginx-local.conf`
3. Start Nginx
4. Access via http://localhost

## 🛠️ Troubleshooting

### Common Issues

#### Java Version Compatibility
```
java.lang.ExceptionInInitializerError
```
**Solution**: 
- Use Java 17 or 21 (recommended)
- Ensure Java is properly installed and in PATH

#### Java Not Found
```
ERROR: Java is not installed or not in PATH
```
**Solution**: Install Java 17+ and add to PATH

#### Maven Not Found
```
WARNING: Maven not found.
```
**Solution**: Install Maven and add to PATH

#### MySQL Connection Failed
```
WARNING: Cannot connect to MySQL database.
```
**Solution**: 
- Ensure MySQL is running
- Run database setup script
- Check credentials

#### Port Already in Use
```
Address already in use: bind
```
**Solution**: Close other applications or change ports

### Debug Mode
```bash
export LOG_LEVEL=DEBUG
mvn spring-boot:run
```

## 📊 Performance

### System Requirements
- **Minimum**: 2GB RAM, 1 CPU core
- **Recommended**: 4GB RAM, 2 CPU cores
- **Storage**: 1GB free space

### Performance Tips
1. Use SSD storage for better database performance
2. Allocate sufficient heap memory for Java
3. Enable MySQL query cache
4. Use Nginx for static file serving

## 🔐 Security

### Production Security Checklist
- [ ] Change default passwords
- [ ] Enable HTTPS/SSL
- [ ] Use strong JWT secrets
- [ ] Configure firewall rules
- [ ] Enable database SSL
- [ ] Update dependencies regularly

### Security Features
- JWT-based authentication
- Password encryption
- CORS protection
- SQL injection prevention
- XSS protection

## 📈 Monitoring

### Health Checks
- Backend: http://localhost:8080/api/actuator/health
- Frontend: http://localhost:3001/health
- Database: MySQL connection test

### Logs
- Application: `backend/logs/application.log`
- Nginx: `nginx/logs/access.log`
- MySQL: MySQL error log

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Test thoroughly
5. Submit a pull request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🆘 Support

### Getting Help
1. Check the troubleshooting section
2. Review logs for error messages
3. Verify all prerequisites are installed
4. Check port availability

### Documentation
- [INSTALLATION_GUIDE.md](INSTALLATION_GUIDE.md) - Detailed installation
- [PROJECT_STRUCTURE.md](PROJECT_STRUCTURE.md) - Project structure overview

## 🎉 Success!

Once running, you'll have access to:
- ✅ Complete health companion application
- ✅ Symptom checking and analysis
- ✅ Healthcare facility finder
- ✅ Health record tracking
- ✅ Emergency features
- ✅ Mobile-responsive design
- ✅ Cross-platform compatibility

Enjoy your Smart Health Companion! 🏥✨
