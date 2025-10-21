#!/bin/bash
# Smart Health Companion - Requirements Installer
# Works on both macOS and Linux

echo "================================================"
echo "Smart Health Companion - Requirements Installer"
echo "================================================"
echo

echo "This script will help you install the required software"
echo "for running Smart Health Companion without Docker."
echo

echo "Required Software:"
echo "1. Java 17 or higher"
echo "2. Maven (for full backend functionality)"
echo "3. MySQL (for database)"
echo "4. Nginx (optional, for production)"
echo

read -p "Do you want to proceed with installation? (y/n): " choice
if [[ ! "$choice" =~ ^[Yy]$ ]]; then
    echo "Installation cancelled."
    exit 0
fi

echo
echo "================================================"
echo "Checking current installations..."
echo "================================================"

# Check Java
echo "Checking Java..."
if command -v java &> /dev/null; then
    echo "✅ Java is already installed"
    java -version
else
    echo "❌ Java not found"
    echo
    echo "Please install Java 17+ from: https://adoptium.net/"
    echo "Or use your package manager:"
    echo "  macOS: brew install openjdk@17"
    echo "  Ubuntu/Debian: sudo apt-get install openjdk-17-jdk"
    echo "  CentOS/RHEL: sudo yum install java-17-openjdk-devel"
    echo
fi

echo

# Check Maven
echo "Checking Maven..."
if command -v mvn &> /dev/null; then
    echo "✅ Maven is already installed"
    mvn -version
else
    echo "❌ Maven not found"
    echo
    echo "Please install Maven:"
    echo "  macOS: brew install maven"
    echo "  Ubuntu/Debian: sudo apt-get install maven"
    echo "  CentOS/RHEL: sudo yum install maven"
    echo
fi

echo

# Check MySQL
echo "Checking MySQL..."
if command -v mysql &> /dev/null; then
    echo "✅ MySQL is already installed"
    mysql --version
else
    echo "❌ MySQL not found"
    echo
    echo "Please install MySQL:"
    echo "  macOS: brew install mysql"
    echo "  Ubuntu/Debian: sudo apt-get install mysql-server"
    echo "  CentOS/RHEL: sudo yum install mysql-server"
    echo
fi

echo

# Check Nginx
echo "Checking Nginx..."
if command -v nginx &> /dev/null; then
    echo "✅ Nginx is already installed"
    nginx -v
else
    echo "❌ Nginx not found (optional)"
    echo
    echo "Nginx is optional for production deployment"
    echo "Install from: http://nginx.org/en/download.html"
    echo "Or use your package manager:"
    echo "  macOS: brew install nginx"
    echo "  Ubuntu/Debian: sudo apt-get install nginx"
    echo "  CentOS/RHEL: sudo yum install nginx"
    echo
fi

echo
echo "================================================"
echo "Installation Check Complete"
echo "================================================"
echo

echo "Next steps:"
echo "1. Install any missing software listed above"
echo "2. Run ./setup-database.sh to set up the database"
echo "3. Run ./start.sh to start the application"
echo

echo "For detailed installation instructions, see:"
echo "- README.md"
echo "- INSTALLATION_GUIDE.md"
echo
