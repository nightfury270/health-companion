-- Smart Health Companion Database Schema
-- MySQL Database Schema for Smart Health Companion Application

-- Create database
CREATE DATABASE IF NOT EXISTS smart_health_companion;
USE smart_health_companion;

-- Enable spatial extensions
SET sql_mode = 'STRICT_TRANS_TABLES,NO_ZERO_DATE,NO_ZERO_IN_DATE,ERROR_FOR_DIVISION_BY_ZERO';

-- Users table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(120) NOT NULL,
    first_name VARCHAR(50),
    last_name VARCHAR(50),
    phone_number VARCHAR(15),
    gender ENUM('MALE', 'FEMALE', 'OTHER') DEFAULT 'OTHER',
    age INT,
    address VARCHAR(200),
    latitude DECIMAL(10, 8),
    longitude DECIMAL(11, 8),
    status ENUM('ACTIVE', 'INACTIVE', 'SUSPENDED', 'DELETED') DEFAULT 'ACTIVE',
    email_verified BOOLEAN DEFAULT FALSE,
    phone_verified BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    last_login TIMESTAMP NULL,
    
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_status (status),
    INDEX idx_location (latitude, longitude),
    SPATIAL INDEX idx_location_spatial (POINT(longitude, latitude))
);

-- Roles table
CREATE TABLE IF NOT EXISTS roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(200),
    status ENUM('ACTIVE', 'INACTIVE') DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_name (name)
);

-- User roles junction table
CREATE TABLE IF NOT EXISTS user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

-- Health records table
CREATE TABLE IF NOT EXISTS health_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    record_type ENUM('VITAL_SIGNS', 'WEIGHT_HEIGHT', 'BLOOD_SUGAR', 'OXYGEN_SATURATION', 
                     'GENERAL_HEALTH', 'SYMPTOM_REPORT', 'MEDICATION_EFFECT', 'EXERCISE_LOG', 
                     'SLEEP_LOG', 'MOOD_LOG') NOT NULL,
    systolic_pressure DECIMAL(5,2),
    diastolic_pressure DECIMAL(5,2),
    heart_rate INT,
    temperature DECIMAL(4,2),
    weight DECIMAL(6,2),
    height DECIMAL(6,2),
    blood_sugar DECIMAL(6,2),
    oxygen_saturation DECIMAL(5,2),
    notes TEXT,
    recorded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_record_type (user_id, record_type),
    INDEX idx_recorded_at (recorded_at),
    INDEX idx_user_recorded (user_id, recorded_at)
);

-- Medications table
CREATE TABLE IF NOT EXISTS medications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    dosage VARCHAR(100) NOT NULL,
    dosage_unit ENUM('MG', 'G', 'ML', 'L', 'TABLET', 'CAPSULE', 'DROP', 'PUFF', 'PATCH', 'UNIT', 'MCG', 'IU') NOT NULL,
    frequency INT NOT NULL,
    frequency_unit ENUM('PER_DAY', 'PER_WEEK', 'PER_MONTH', 'AS_NEEDED', 'TWICE_DAILY', 
                       'THREE_TIMES_DAILY', 'FOUR_TIMES_DAILY', 'EVERY_OTHER_DAY', 'WEEKLY', 'MONTHLY') NOT NULL,
    first_dose_time TIME,
    last_dose_time TIME,
    start_date TIMESTAMP,
    end_date TIMESTAMP,
    instructions TEXT,
    prescribing_doctor VARCHAR(200),
    status ENUM('ACTIVE', 'PAUSED', 'COMPLETED', 'DISCONTINUED', 'EXPIRED') DEFAULT 'ACTIVE',
    reminder_enabled BOOLEAN DEFAULT TRUE,
    reminder_minutes_before INT DEFAULT 15,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_status (user_id, status),
    INDEX idx_reminder_enabled (reminder_enabled),
    INDEX idx_start_end_date (start_date, end_date)
);

-- Emergency contacts table
CREATE TABLE IF NOT EXISTS emergency_contacts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    phone_number VARCHAR(20),
    email VARCHAR(100),
    address VARCHAR(200),
    relationship ENUM('SPOUSE', 'PARENT', 'CHILD', 'SIBLING', 'FAMILY', 'FRIEND', 
                     'DOCTOR', 'NURSE', 'CAREGIVER', 'NEIGHBOR', 'COLLEAGUE', 'OTHER') DEFAULT 'OTHER',
    priority ENUM('PRIMARY', 'SECONDARY', 'TERTIARY', 'NORMAL') DEFAULT 'NORMAL',
    sms_enabled BOOLEAN DEFAULT TRUE,
    email_enabled BOOLEAN DEFAULT FALSE,
    call_enabled BOOLEAN DEFAULT TRUE,
    is_active BOOLEAN DEFAULT TRUE,
    notes TEXT,
    last_notified TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_active (user_id, is_active),
    INDEX idx_priority (priority)
);

-- Symptoms table
CREATE TABLE IF NOT EXISTS symptoms (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    category VARCHAR(100),
    severity ENUM('LOW', 'MEDIUM', 'HIGH', 'CRITICAL') DEFAULT 'MEDIUM',
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_name (name),
    INDEX idx_category (category),
    INDEX idx_severity (severity)
);

-- Conditions table
CREATE TABLE IF NOT EXISTS conditions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    category VARCHAR(100),
    severity ENUM('LOW', 'MEDIUM', 'HIGH', 'CRITICAL') DEFAULT 'MEDIUM',
    recommendations TEXT,
    when_to_seek_help TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_name (name),
    INDEX idx_category (category),
    INDEX idx_severity (severity)
);

-- Symptom-condition mapping table
CREATE TABLE IF NOT EXISTS symptom_conditions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    symptom_id BIGINT NOT NULL,
    condition_id BIGINT NOT NULL,
    match_score DECIMAL(3,2) DEFAULT 0.50,
    is_primary BOOLEAN DEFAULT FALSE,
    
    FOREIGN KEY (symptom_id) REFERENCES symptoms(id) ON DELETE CASCADE,
    FOREIGN KEY (condition_id) REFERENCES conditions(id) ON DELETE CASCADE,
    UNIQUE KEY unique_symptom_condition (symptom_id, condition_id),
    INDEX idx_condition (condition_id),
    INDEX idx_match_score (match_score)
);

-- First aid categories table
CREATE TABLE IF NOT EXISTS first_aid_categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    emergency_level ENUM('LOW', 'MEDIUM', 'HIGH', 'CRITICAL') NOT NULL,
    estimated_time VARCHAR(50),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_name (name),
    INDEX idx_emergency_level (emergency_level)
);

-- First aid steps table
CREATE TABLE IF NOT EXISTS first_aid_steps (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_id BIGINT NOT NULL,
    step_number INT NOT NULL,
    title VARCHAR(200),
    description TEXT NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (category_id) REFERENCES first_aid_categories(id) ON DELETE CASCADE,
    INDEX idx_category_step (category_id, step_number)
);

-- First aid warnings table
CREATE TABLE IF NOT EXISTS first_aid_warnings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_id BIGINT NOT NULL,
    warning_text TEXT NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (category_id) REFERENCES first_aid_categories(id) ON DELETE CASCADE,
    INDEX idx_category (category_id)
);

-- Healthcare facilities table
CREATE TABLE IF NOT EXISTS healthcare_facilities (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    type ENUM('HOSPITAL', 'CLINIC', 'PHARMACY', 'DOCTOR_OFFICE', 'EMERGENCY_ROOM', 'URGENT_CARE') NOT NULL,
    address VARCHAR(500) NOT NULL,
    phone VARCHAR(20),
    email VARCHAR(100),
    website VARCHAR(200),
    latitude DECIMAL(10, 8),
    longitude DECIMAL(11, 8),
    rating DECIMAL(2,1),
    is_24_hours BOOLEAN DEFAULT FALSE,
    is_emergency BOOLEAN DEFAULT FALSE,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_type (type),
    INDEX idx_location (latitude, longitude),
    INDEX idx_emergency (is_emergency),
    INDEX idx_24_hours (is_24_hours),
    SPATIAL INDEX idx_location_spatial (POINT(longitude, latitude))
);

-- Emergency alerts table
CREATE TABLE IF NOT EXISTS emergency_alerts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    alert_type ENUM('SOS', 'FALL_DETECTED', 'MEDICAL_EMERGENCY', 'PANIC_BUTTON', 'AUTOMATIC') NOT NULL,
    latitude DECIMAL(10, 8),
    longitude DECIMAL(11, 8),
    message TEXT,
    status ENUM('PENDING', 'SENT', 'DELIVERED', 'FAILED') DEFAULT 'PENDING',
    sent_to_contacts TEXT, -- JSON array of contact IDs
    sent_to_emergency_services BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_status (user_id, status),
    INDEX idx_alert_type (alert_type),
    INDEX idx_created_at (created_at),
    SPATIAL INDEX idx_location_spatial (POINT(longitude, latitude))
);

-- Medication reminders table
CREATE TABLE IF NOT EXISTS medication_reminders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    medication_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    reminder_time TIME NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    last_sent TIMESTAMP NULL,
    next_reminder TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (medication_id) REFERENCES medications(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_medication (medication_id),
    INDEX idx_user_active (user_id, is_active),
    INDEX idx_next_reminder (next_reminder)
);

-- User sessions table (for JWT token management)
CREATE TABLE IF NOT EXISTS user_sessions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    token_hash VARCHAR(255) NOT NULL,
    expires_at TIMESTAMP NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_active (user_id, is_active),
    INDEX idx_expires_at (expires_at),
    INDEX idx_token_hash (token_hash)
);

-- System configuration table
CREATE TABLE IF NOT EXISTS system_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    config_key VARCHAR(100) NOT NULL UNIQUE,
    config_value TEXT,
    description TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_key (config_key)
);

-- Audit log table
CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(100),
    entity_id BIGINT,
    old_values JSON,
    new_values JSON,
    ip_address VARCHAR(45),
    user_agent TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_user_action (user_id, action),
    INDEX idx_entity (entity_type, entity_id),
    INDEX idx_created_at (created_at)
);

-- Insert default roles
INSERT INTO roles (name, description) VALUES 
('ROLE_ADMIN', 'System Administrator with full access'),
('ROLE_USER', 'Regular user with standard access'),
('ROLE_DOCTOR', 'Medical professional with enhanced access'),
('ROLE_NURSE', 'Nursing staff with patient care access')
ON DUPLICATE KEY UPDATE description = VALUES(description);

-- Insert default first aid categories
INSERT INTO first_aid_categories (name, description, emergency_level, estimated_time) VALUES 
('CPR', 'Cardiopulmonary Resuscitation', 'CRITICAL', 'Until help arrives'),
('BURNS', 'Burn Treatment', 'HIGH', '15-30 minutes'),
('FRACTURES', 'Fracture Treatment', 'HIGH', 'Until medical help arrives'),
('BLEEDING', 'Bleeding Control', 'HIGH', 'Until bleeding stops'),
('CHOKING', 'Choking Treatment (Heimlich Maneuver)', 'CRITICAL', 'Until object expelled'),
('STROKE', 'Stroke Recognition and Response', 'CRITICAL', 'Immediate action required'),
('HEART_ATTACK', 'Heart Attack Response', 'CRITICAL', 'Immediate action required'),
('SEIZURE', 'Seizure Response', 'HIGH', 'Until seizure ends'),
('ALLERGIC_REACTION', 'Allergic Reaction Treatment', 'HIGH', 'Until symptoms subside'),
('POISONING', 'Poisoning Response', 'HIGH', 'Until help arrives')
ON DUPLICATE KEY UPDATE description = VALUES(description);

-- Insert default symptoms
INSERT INTO symptoms (name, description, category, severity) VALUES 
('Fever', 'Elevated body temperature above normal', 'General', 'MEDIUM'),
('Cough', 'Involuntary expulsion of air from lungs', 'Respiratory', 'LOW'),
('Headache', 'Pain in the head or neck area', 'Neurological', 'MEDIUM'),
('Nausea', 'Feeling of sickness with inclination to vomit', 'Digestive', 'MEDIUM'),
('Chest Pain', 'Pain in the chest area', 'Cardiovascular', 'HIGH'),
('Shortness of Breath', 'Difficulty breathing or breathlessness', 'Respiratory', 'HIGH'),
('Dizziness', 'Feeling of lightheadedness or unsteadiness', 'Neurological', 'MEDIUM'),
('Fatigue', 'Extreme tiredness or lack of energy', 'General', 'LOW'),
('Abdominal Pain', 'Pain in the abdomen or stomach area', 'Digestive', 'MEDIUM'),
('Rash', 'Change in skin appearance or texture', 'Dermatological', 'LOW')
ON DUPLICATE KEY UPDATE description = VALUES(description);

-- Insert default conditions
INSERT INTO conditions (name, description, category, severity, recommendations, when_to_seek_help) VALUES 
('Common Cold', 'Viral infection of the upper respiratory tract', 'Respiratory', 'LOW', 'Rest, stay hydrated, use over-the-counter cold remedies', 'If symptoms worsen or persist for more than 10 days'),
('Flu (Influenza)', 'Viral infection affecting the respiratory system', 'Respiratory', 'MEDIUM', 'Rest, stay hydrated, consider antiviral medication if caught early', 'If symptoms are severe or if you are in a high-risk group'),
('Migraine', 'Severe headache often accompanied by nausea and sensitivity to light', 'Neurological', 'MEDIUM', 'Rest in a dark, quiet room, consider pain medication', 'If headache is sudden and severe, or if accompanied by other symptoms'),
('Hypertension', 'High blood pressure', 'Cardiovascular', 'HIGH', 'Monitor blood pressure, maintain healthy lifestyle, take prescribed medication', 'If blood pressure is consistently high or if experiencing symptoms'),
('Diabetes', 'Condition affecting blood sugar levels', 'Endocrine', 'HIGH', 'Monitor blood sugar, follow diabetic diet, take medication as prescribed', 'If blood sugar levels are consistently abnormal'),
('Anxiety', 'Mental health condition characterized by excessive worry', 'Mental Health', 'MEDIUM', 'Practice relaxation techniques, consider therapy or medication', 'If anxiety is severe or interfering with daily life'),
('Depression', 'Mental health condition characterized by persistent sadness', 'Mental Health', 'HIGH', 'Seek professional help, maintain social connections, consider therapy', 'If experiencing thoughts of self-harm or suicide')
ON DUPLICATE KEY UPDATE description = VALUES(description);

-- Insert system configuration
INSERT INTO system_config (config_key, config_value, description) VALUES 
('EMERGENCY_PHONE_NUMBER', '911', 'Default emergency phone number'),
('SMS_PROVIDER', 'TWILIO', 'SMS service provider'),
('EMAIL_PROVIDER', 'SMTP', 'Email service provider'),
('GOOGLE_PLACES_API_KEY', '', 'Google Places API key for location services'),
('MAX_EMERGENCY_CONTACTS', '5', 'Maximum number of emergency contacts per user'),
('MEDICATION_REMINDER_ADVANCE_MINUTES', '15', 'Minutes to remind before medication time'),
('HEALTH_RECORD_RETENTION_DAYS', '3650', 'Days to retain health records (10 years)'),
('AUDIT_LOG_RETENTION_DAYS', '365', 'Days to retain audit logs (1 year)')
ON DUPLICATE KEY UPDATE config_value = VALUES(config_value);

-- Create views for common queries
CREATE OR REPLACE VIEW user_health_summary AS
SELECT 
    u.id as user_id,
    u.username,
    u.email,
    u.first_name,
    u.last_name,
    COUNT(hr.id) as total_health_records,
    MAX(hr.recorded_at) as last_health_record,
    COUNT(DISTINCT m.id) as active_medications,
    COUNT(DISTINCT ec.id) as emergency_contacts
FROM users u
LEFT JOIN health_records hr ON u.id = hr.user_id
LEFT JOIN medications m ON u.id = m.user_id AND m.status = 'ACTIVE'
LEFT JOIN emergency_contacts ec ON u.id = ec.user_id AND ec.is_active = true
WHERE u.status = 'ACTIVE'
GROUP BY u.id, u.username, u.email, u.first_name, u.last_name;

-- Create stored procedures for common operations
DELIMITER //

CREATE PROCEDURE GetUserHealthTrends(IN user_id BIGINT, IN days_back INT)
BEGIN
    SELECT 
        DATE(recorded_at) as record_date,
        record_type,
        AVG(systolic_pressure) as avg_systolic,
        AVG(diastolic_pressure) as avg_diastolic,
        AVG(heart_rate) as avg_heart_rate,
        AVG(temperature) as avg_temperature,
        AVG(weight) as avg_weight,
        AVG(blood_sugar) as avg_blood_sugar
    FROM health_records 
    WHERE user_id = user_id 
    AND recorded_at >= DATE_SUB(NOW(), INTERVAL days_back DAY)
    GROUP BY DATE(recorded_at), record_type
    ORDER BY record_date DESC;
END //

CREATE PROCEDURE GetNearbyHealthcareFacilities(IN lat DECIMAL(10,8), IN lng DECIMAL(11,8), IN radius_km DECIMAL(5,2))
BEGIN
    SELECT 
        *,
        (6371 * acos(cos(radians(lat)) * cos(radians(latitude)) * 
        cos(radians(longitude) - radians(lng)) + 
        sin(radians(lat)) * sin(radians(latitude)))) AS distance
    FROM healthcare_facilities 
    WHERE is_active = true
    AND (6371 * acos(cos(radians(lat)) * cos(radians(latitude)) * 
        cos(radians(longitude) - radians(lng)) + 
        sin(radians(lat)) * sin(radians(latitude)))) <= radius_km
    ORDER BY distance;
END //

CREATE PROCEDURE CleanupExpiredSessions()
BEGIN
    DELETE FROM user_sessions 
    WHERE expires_at < NOW() OR is_active = false;
END //

DELIMITER ;

-- Create triggers for automatic timestamp updates
DELIMITER //

CREATE TRIGGER tr_users_updated_at 
BEFORE UPDATE ON users 
FOR EACH ROW 
BEGIN 
    SET NEW.updated_at = CURRENT_TIMESTAMP; 
END //

CREATE TRIGGER tr_health_records_updated_at 
BEFORE UPDATE ON health_records 
FOR EACH ROW 
BEGIN 
    SET NEW.updated_at = CURRENT_TIMESTAMP; 
END //

CREATE TRIGGER tr_medications_updated_at 
BEFORE UPDATE ON medications 
FOR EACH ROW 
BEGIN 
    SET NEW.updated_at = CURRENT_TIMESTAMP; 
END //

CREATE TRIGGER tr_emergency_contacts_updated_at 
BEFORE UPDATE ON emergency_contacts 
FOR EACH ROW 
BEGIN 
    SET NEW.updated_at = CURRENT_TIMESTAMP; 
END //

DELIMITER ;

-- Create indexes for performance optimization
CREATE INDEX idx_health_records_user_recorded ON health_records(user_id, recorded_at DESC);
CREATE INDEX idx_medications_user_status ON medications(user_id, status);
CREATE INDEX idx_emergency_alerts_user_created ON emergency_alerts(user_id, created_at DESC);
CREATE INDEX idx_medication_reminders_next ON medication_reminders(next_reminder) WHERE is_active = true;

-- Grant permissions (adjust as needed for your environment)
-- GRANT SELECT, INSERT, UPDATE, DELETE ON smart_health_companion.* TO 'health_app_user'@'localhost';
-- FLUSH PRIVILEGES;

COMMIT;
