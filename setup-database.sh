#!/bin/bash
# Smart Health Companion - Database Setup Script
# Works on both macOS and Linux

echo "================================================"
echo "Smart Health Companion - Database Setup"
echo "================================================"
echo

# Check if MySQL is installed
if ! command -v mysql &> /dev/null; then
    echo "ERROR: MySQL is not installed or not in PATH"
    echo "Please install MySQL:"
    echo "  macOS: brew install mysql"
    echo "  Ubuntu/Debian: sudo apt-get install mysql-server"
    echo "  CentOS/RHEL: sudo yum install mysql-server"
    echo "Make sure to add MySQL to your system PATH"
    exit 1
fi

echo "MySQL found. Setting up database..."
echo

# Create database and user
echo "Creating database and user..."
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS smart_health_companion;"
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS smart_health_companion_dev;"
mysql -u root -p -e "CREATE USER IF NOT EXISTS 'health_user'@'localhost' IDENTIFIED BY 'health_password';"
mysql -u root -p -e "GRANT ALL PRIVILEGES ON smart_health_companion.* TO 'health_user'@'localhost';"
mysql -u root -p -e "GRANT ALL PRIVILEGES ON smart_health_companion_dev.* TO 'health_user'@'localhost';"
mysql -u root -p -e "FLUSH PRIVILEGES;"

echo
echo "Running database schema..."
mysql -u health_user -phealth_password smart_health_companion < sql/schema.sql
mysql -u health_user -phealth_password smart_health_companion_dev < sql/schema.sql

echo
echo "Running seed data..."
mysql -u health_user -phealth_password smart_health_companion < sql/seed_data.sql
mysql -u health_user -phealth_password smart_health_companion_dev < sql/seed_data.sql

echo
echo "================================================"
echo "✅ Database setup completed successfully!"
echo "================================================"
echo
echo "Database: smart_health_companion"
echo "User: health_user"
echo "Password: health_password"
echo
echo "You can now start the application using ./start.sh"
echo
