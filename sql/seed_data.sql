-- Smart Health Companion - Seed Data
-- Sample data for testing and demonstration

USE smart_health_companion;

-- Insert sample first aid steps
INSERT INTO first_aid_steps (category_id, step_number, title, description) VALUES 
((SELECT id FROM first_aid_categories WHERE name = 'CPR'), 1, 'Check Responsiveness', 'Tap the person and shout "Are you okay?" to see if they respond.'),
((SELECT id FROM first_aid_categories WHERE name = 'CPR'), 2, 'Call for Help', 'Call 911 or have someone else call immediately.'),
((SELECT id FROM first_aid_categories WHERE name = 'CPR'), 3, 'Position the Person', 'Place the person on their back on a firm, flat surface.'),
((SELECT id FROM first_aid_categories WHERE name = 'CPR'), 4, 'Begin Chest Compressions', 'Place the heel of one hand on the center of the chest, place the other hand on top, and interlock fingers.'),
((SELECT id FROM first_aid_categories WHERE name = 'CPR'), 5, 'Compress Chest', 'Press down hard and fast - 100-120 compressions per minute. Allow chest to return to normal position between compressions.'),
((SELECT id FROM first_aid_categories WHERE name = 'CPR'), 6, 'Continue Until Help Arrives', 'Continue compressions until emergency medical services arrive or the person becomes responsive.'),

((SELECT id FROM first_aid_categories WHERE name = 'BURNS'), 1, 'Remove Source', 'Remove the person from the source of the burn immediately.'),
((SELECT id FROM first_aid_categories WHERE name = 'BURNS'), 2, 'Cool the Burn', 'Cool the burn with cool (not cold) running water for 10-15 minutes.'),
((SELECT id FROM first_aid_categories WHERE name = 'BURNS'), 3, 'Remove Jewelry', 'Remove jewelry or clothing near the burn area (unless stuck to the skin).'),
((SELECT id FROM first_aid_categories WHERE name = 'BURNS'), 4, 'Cover the Burn', 'Cover the burn with a clean, dry cloth or bandage.'),
((SELECT id FROM first_aid_categories WHERE name = 'BURNS'), 5, 'Do Not Break Blisters', 'Do not break blisters or apply ice directly to the burn.'),

((SELECT id FROM first_aid_categories WHERE name = 'FRACTURES'), 1, 'Keep Person Still', 'Keep the person still and calm. Do not move them unless absolutely necessary.'),
((SELECT id FROM first_aid_categories WHERE name = 'FRACTURES'), 2, 'Apply Ice', 'Apply ice wrapped in a cloth to reduce swelling.'),
((SELECT id FROM first_aid_categories WHERE name = 'FRACTURES'), 3, 'Immobilize if Necessary', 'If you must splint, use something rigid like a board or rolled newspaper.'),
((SELECT id FROM first_aid_categories WHERE name = 'FRACTURES'), 4, 'Secure Splint', 'Secure the splint with bandages or cloth strips.'),
((SELECT id FROM first_aid_categories WHERE name = 'FRACTURES'), 5, 'Do Not Realign', 'Do not attempt to realign the bone.'),

((SELECT id FROM first_aid_categories WHERE name = 'BLEEDING'), 1, 'Apply Direct Pressure', 'Apply direct pressure to the wound with a clean cloth or bandage.'),
((SELECT id FROM first_aid_categories WHERE name = 'BLEEDING'), 2, 'Elevate the Area', 'Elevate the injured area above heart level if possible.'),
((SELECT id FROM first_aid_categories WHERE name = 'BLEEDING'), 3, 'Add More Cloth', 'If bleeding continues, add more cloth on top (do not remove the first layer).'),
((SELECT id FROM first_aid_categories WHERE name = 'BLEEDING'), 4, 'Apply Pressure Points', 'Apply pressure to pressure points if direct pressure fails.'),
((SELECT id FROM first_aid_categories WHERE name = 'BLEEDING'), 5, 'Keep Person Lying Down', 'Keep the person lying down and warm.'),

((SELECT id FROM first_aid_categories WHERE name = 'CHOKING'), 1, 'Ask if Choking', 'Ask "Are you choking?" If they can speak, encourage them to cough.'),
((SELECT id FROM first_aid_categories WHERE name = 'CHOKING'), 2, 'Stand Behind Person', 'Stand behind the person and wrap your arms around their waist.'),
((SELECT id FROM first_aid_categories WHERE name = 'CHOKING'), 3, 'Make a Fist', 'Make a fist with one hand and place it above the navel.'),
((SELECT id FROM first_aid_categories WHERE name = 'CHOKING'), 4, 'Grasp Fist', 'Grasp your fist with your other hand.'),
((SELECT id FROM first_aid_categories WHERE name = 'CHOKING'), 5, 'Perform Thrusts', 'Perform quick, upward thrusts into the abdomen.'),
((SELECT id FROM first_aid_categories WHERE name = 'CHOKING'), 6, 'Continue Until Expelled', 'Continue until the object is expelled or the person becomes unconscious.'),

((SELECT id FROM first_aid_categories WHERE name = 'STROKE'), 1, 'Remember F.A.S.T.', 'Face drooping, Arm weakness, Speech difficulty, Time to call 911.'),
((SELECT id FROM first_aid_categories WHERE name = 'STROKE'), 2, 'Check Face', 'Ask the person to smile - does one side droop?'),
((SELECT id FROM first_aid_categories WHERE name = 'STROKE'), 3, 'Check Arms', 'Ask them to raise both arms - does one arm drift downward?'),
((SELECT id FROM first_aid_categories WHERE name = 'STROKE'), 4, 'Check Speech', 'Ask them to repeat a simple sentence - is speech slurred or strange?'),
((SELECT id FROM first_aid_categories WHERE name = 'STROKE'), 5, 'Call 911', 'If any of these signs are present, call 911 immediately.'),
((SELECT id FROM first_aid_categories WHERE name = 'STROKE'), 6, 'Note Time', 'Note the time when symptoms first appeared.'),
((SELECT id FROM first_aid_categories WHERE name = 'STROKE'), 7, 'Keep Calm', 'Keep the person calm and comfortable.');

-- Insert first aid warnings
INSERT INTO first_aid_warnings (category_id, warning_text) VALUES 
((SELECT id FROM first_aid_categories WHERE name = 'CPR'), 'Only perform CPR if you are trained.'),
((SELECT id FROM first_aid_categories WHERE name = 'CPR'), 'Do not perform on a person with a pulse.'),
((SELECT id FROM first_aid_categories WHERE name = 'CPR'), 'Use an AED if available.'),

((SELECT id FROM first_aid_categories WHERE name = 'BURNS'), 'Do not use ice, butter, or oil on burns.'),
((SELECT id FROM first_aid_categories WHERE name = 'BURNS'), 'Do not break blisters.'),
((SELECT id FROM first_aid_categories WHERE name = 'BURNS'), 'Seek medical help for burns larger than 3 inches.'),

((SELECT id FROM first_aid_categories WHERE name = 'FRACTURES'), 'Do not move the person if you suspect spinal injury.'),
((SELECT id FROM first_aid_categories WHERE name = 'FRACTURES'), 'Do not attempt to realign bones.'),
((SELECT id FROM first_aid_categories WHERE name = 'FRACTURES'), 'Do not apply heat to the injury.'),

((SELECT id FROM first_aid_categories WHERE name = 'BLEEDING'), 'Do not remove objects embedded in the wound.'),
((SELECT id FROM first_aid_categories WHERE name = 'BLEEDING'), 'Do not use a tourniquet unless you are trained.'),
((SELECT id FROM first_aid_categories WHERE name = 'BLEEDING'), 'Do not remove blood-soaked bandages.'),

((SELECT id FROM first_aid_categories WHERE name = 'CHOKING'), 'Only perform if the person cannot speak or breathe.'),
((SELECT id FROM first_aid_categories WHERE name = 'CHOKING'), 'Do not perform on pregnant women or very obese people.'),
((SELECT id FROM first_aid_categories WHERE name = 'CHOKING'), 'Use chest thrusts for pregnant women or very obese people.'),

((SELECT id FROM first_aid_categories WHERE name = 'STROKE'), 'Time is critical - call 911 immediately.'),
((SELECT id FROM first_aid_categories WHERE name = 'STROKE'), 'Do not give the person anything to eat or drink.'),
((SELECT id FROM first_aid_categories WHERE name = 'STROKE'), 'Do not let them drive to the hospital.');

-- Insert symptom-condition mappings
INSERT INTO symptom_conditions (symptom_id, condition_id, match_score, is_primary) VALUES 
-- Common Cold symptoms
((SELECT id FROM symptoms WHERE name = 'Cough'), (SELECT id FROM conditions WHERE name = 'Common Cold'), 0.80, true),
((SELECT id FROM symptoms WHERE name = 'Fever'), (SELECT id FROM conditions WHERE name = 'Common Cold'), 0.60, false),
((SELECT id FROM symptoms WHERE name = 'Fatigue'), (SELECT id FROM conditions WHERE name = 'Common Cold'), 0.70, false),

-- Flu symptoms
((SELECT id FROM symptoms WHERE name = 'Fever'), (SELECT id FROM conditions WHERE name = 'Flu (Influenza)'), 0.90, true),
((SELECT id FROM symptoms WHERE name = 'Cough'), (SELECT id FROM conditions WHERE name = 'Flu (Influenza)'), 0.80, true),
((SELECT id FROM symptoms WHERE name = 'Fatigue'), (SELECT id FROM conditions WHERE name = 'Flu (Influenza)'), 0.85, true),
((SELECT id FROM symptoms WHERE name = 'Headache'), (SELECT id FROM conditions WHERE name = 'Flu (Influenza)'), 0.70, false),

-- Migraine symptoms
((SELECT id FROM symptoms WHERE name = 'Headache'), (SELECT id FROM conditions WHERE name = 'Migraine'), 0.95, true),
((SELECT id FROM symptoms WHERE name = 'Nausea'), (SELECT id FROM conditions WHERE name = 'Migraine'), 0.80, true),
((SELECT id FROM symptoms WHERE name = 'Dizziness'), (SELECT id FROM conditions WHERE name = 'Migraine'), 0.60, false),

-- Hypertension symptoms
((SELECT id FROM symptoms WHERE name = 'Headache'), (SELECT id FROM conditions WHERE name = 'Hypertension'), 0.60, false),
((SELECT id FROM symptoms WHERE name = 'Dizziness'), (SELECT id FROM conditions WHERE name = 'Hypertension'), 0.70, false),

-- Chest pain conditions
((SELECT id FROM symptoms WHERE name = 'Chest Pain'), (SELECT id FROM conditions WHERE name = 'Hypertension'), 0.70, false),
((SELECT id FROM symptoms WHERE name = 'Shortness of Breath'), (SELECT id FROM conditions WHERE name = 'Hypertension'), 0.60, false),

-- Anxiety symptoms
((SELECT id FROM symptoms WHERE name = 'Dizziness'), (SELECT id FROM conditions WHERE name = 'Anxiety'), 0.70, false),
((SELECT id FROM symptoms WHERE name = 'Fatigue'), (SELECT id FROM conditions WHERE name = 'Anxiety'), 0.60, false),

-- Depression symptoms
((SELECT id FROM symptoms WHERE name = 'Fatigue'), (SELECT id FROM conditions WHERE name = 'Depression'), 0.80, true),
((SELECT id FROM symptoms WHERE name = 'Headache'), (SELECT id FROM conditions WHERE name = 'Depression'), 0.50, false);

-- Insert sample healthcare facilities
INSERT INTO healthcare_facilities (name, type, address, phone, email, website, latitude, longitude, rating, is_24_hours, is_emergency) VALUES 
('City General Hospital', 'HOSPITAL', '123 Main Street, City, State 12345', '(555) 123-4567', 'info@citygeneral.com', 'https://citygeneral.com', 40.7128, -74.0060, 4.2, true, true),
('Downtown Medical Center', 'HOSPITAL', '456 Oak Avenue, City, State 12345', '(555) 234-5678', 'contact@downtownmedical.com', 'https://downtownmedical.com', 40.7589, -73.9851, 4.5, true, true),
('Family Care Clinic', 'CLINIC', '789 Pine Street, City, State 12345', '(555) 345-6789', 'appointments@familycare.com', 'https://familycare.com', 40.7505, -73.9934, 4.0, false, false),
('Emergency Care Plus', 'URGENT_CARE', '321 Elm Street, City, State 12345', '(555) 456-7890', 'info@emergencycare.com', 'https://emergencycare.com', 40.7614, -73.9776, 4.3, true, true),
('Health Plus Pharmacy', 'PHARMACY', '654 Maple Avenue, City, State 12345', '(555) 567-8901', 'pharmacy@healthplus.com', 'https://healthplus.com', 40.7282, -74.0776, 4.1, false, false),
('Dr. Smith Family Practice', 'DOCTOR_OFFICE', '987 Cedar Lane, City, State 12345', '(555) 678-9012', 'dr.smith@familymed.com', 'https://drfamilymed.com', 40.6892, -74.0445, 4.7, false, false),
('Pediatric Associates', 'DOCTOR_OFFICE', '147 Birch Street, City, State 12345', '(555) 789-0123', 'info@pediatricassociates.com', 'https://pediatricassociates.com', 40.7831, -73.9712, 4.4, false, false),
('Cardiology Center', 'DOCTOR_OFFICE', '258 Spruce Drive, City, State 12345', '(555) 890-1234', 'appointments@cardiologycenter.com', 'https://cardiologycenter.com', 40.7505, -73.9934, 4.6, false, false),
('Mental Health Clinic', 'CLINIC', '369 Willow Way, City, State 12345', '(555) 901-2345', 'support@mentalhealthclinic.com', 'https://mentalhealthclinic.com', 40.7589, -73.9851, 4.2, false, false),
('Dental Care Center', 'DOCTOR_OFFICE', '741 Poplar Place, City, State 12345', '(555) 012-3456', 'smile@dentalcare.com', 'https://dentalcare.com', 40.7614, -73.9776, 4.3, false, false);

-- Insert sample users (for testing - passwords should be properly hashed in production)
INSERT INTO users (username, email, password, first_name, last_name, phone_number, gender, age, address, latitude, longitude, email_verified, phone_verified) VALUES 
('admin', 'admin@smarthealth.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iYqiSfFjqK8h8YVz8YVz8YVz8YVz8', 'Admin', 'User', '(555) 000-0000', 'OTHER', 30, '123 Admin Street, City, State 12345', 40.7128, -74.0060, true, true),
('john_doe', 'john.doe@email.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iYqiSfFjqK8h8YVz8YVz8YVz8YVz8', 'John', 'Doe', '(555) 111-1111', 'MALE', 35, '456 Main Street, City, State 12345', 40.7589, -73.9851, true, true),
('jane_smith', 'jane.smith@email.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iYqiSfFjqK8h8YVz8YVz8YVz8YVz8', 'Jane', 'Smith', '(555) 222-2222', 'FEMALE', 28, '789 Oak Avenue, City, State 12345', 40.7505, -73.9934, true, false),
('dr_wilson', 'dr.wilson@medical.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iYqiSfFjqK8h8YVz8YVz8YVz8YVz8', 'Dr. Michael', 'Wilson', '(555) 333-3333', 'MALE', 45, '321 Pine Street, City, State 12345', 40.7614, -73.9776, true, true),
('nurse_johnson', 'nurse.johnson@medical.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iYqiSfFjqK8h8YVz8YVz8YVz8YVz8', 'Sarah', 'Johnson', '(555) 444-4444', 'FEMALE', 32, '654 Elm Street, City, State 12345', 40.7282, -74.0776, true, true);

-- Assign roles to users
INSERT INTO user_roles (user_id, role_id) VALUES 
((SELECT id FROM users WHERE username = 'admin'), (SELECT id FROM roles WHERE name = 'ROLE_ADMIN')),
((SELECT id FROM users WHERE username = 'john_doe'), (SELECT id FROM roles WHERE name = 'ROLE_USER')),
((SELECT id FROM users WHERE username = 'jane_smith'), (SELECT id FROM roles WHERE name = 'ROLE_USER')),
((SELECT id FROM users WHERE username = 'dr_wilson'), (SELECT id FROM roles WHERE name = 'ROLE_DOCTOR')),
((SELECT id FROM users WHERE username = 'nurse_johnson'), (SELECT id FROM roles WHERE name = 'ROLE_NURSE'));

-- Insert sample health records
INSERT INTO health_records (user_id, record_type, systolic_pressure, diastolic_pressure, heart_rate, temperature, weight, height, blood_sugar, oxygen_saturation, notes, recorded_at) VALUES 
((SELECT id FROM users WHERE username = 'john_doe'), 'VITAL_SIGNS', 120, 80, 72, 98.6, NULL, NULL, NULL, NULL, 'Regular checkup - all vitals normal', NOW() - INTERVAL 1 DAY),
((SELECT id FROM users WHERE username = 'john_doe'), 'WEIGHT_HEIGHT', NULL, NULL, NULL, NULL, 180.5, 72.0, NULL, NULL, 'Monthly weight check', NOW() - INTERVAL 7 DAY),
((SELECT id FROM users WHERE username = 'jane_smith'), 'VITAL_SIGNS', 118, 78, 68, 98.2, NULL, NULL, NULL, NULL, 'Feeling good today', NOW() - INTERVAL 2 DAY),
((SELECT id FROM users WHERE username = 'jane_smith'), 'BLOOD_SUGAR', NULL, NULL, NULL, NULL, NULL, NULL, 95.0, NULL, 'Fasting blood sugar - normal', NOW() - INTERVAL 3 DAY),
((SELECT id FROM users WHERE username = 'john_doe'), 'VITAL_SIGNS', 125, 82, 75, 98.8, NULL, NULL, NULL, NULL, 'Slightly elevated after exercise', NOW() - INTERVAL 1 HOUR);

-- Insert sample medications
INSERT INTO medications (user_id, name, description, dosage, dosage_unit, frequency, frequency_unit, first_dose_time, start_date, end_date, instructions, prescribing_doctor, reminder_enabled) VALUES 
((SELECT id FROM users WHERE username = 'john_doe'), 'Lisinopril', 'ACE inhibitor for blood pressure', '10', 'MG', 1, 'PER_DAY', '08:00:00', NOW() - INTERVAL 30 DAY, NULL, 'Take with food in the morning', 'Dr. Smith', true),
((SELECT id FROM users WHERE username = 'jane_smith'), 'Metformin', 'Diabetes medication', '500', 'MG', 2, 'PER_DAY', '08:00:00', NOW() - INTERVAL 45 DAY, NULL, 'Take with breakfast and dinner', 'Dr. Johnson', true),
((SELECT id FROM users WHERE username = 'john_doe'), 'Aspirin', 'Low-dose aspirin for heart health', '81', 'MG', 1, 'PER_DAY', '09:00:00', NOW() - INTERVAL 60 DAY, NULL, 'Take with food to prevent stomach upset', 'Dr. Smith', true),
((SELECT id FROM users WHERE username = 'jane_smith'), 'Multivitamin', 'Daily multivitamin supplement', '1', 'TABLET', 1, 'PER_DAY', '07:00:00', NOW() - INTERVAL 90 DAY, NULL, 'Take with breakfast', 'Dr. Johnson', true);

-- Insert sample emergency contacts
INSERT INTO emergency_contacts (user_id, name, phone_number, email, address, relationship, priority, sms_enabled, email_enabled, call_enabled) VALUES 
((SELECT id FROM users WHERE username = 'john_doe'), 'Mary Doe', '(555) 111-2222', 'mary.doe@email.com', '456 Main Street, City, State 12345', 'SPOUSE', 'PRIMARY', true, true, true),
((SELECT id FROM users WHERE username = 'john_doe'), 'Robert Doe', '(555) 111-3333', 'robert.doe@email.com', '789 Oak Avenue, City, State 12345', 'PARENT', 'SECONDARY', true, false, true),
((SELECT id FROM users WHERE username = 'jane_smith'), 'Tom Smith', '(555) 222-3333', 'tom.smith@email.com', '789 Oak Avenue, City, State 12345', 'SPOUSE', 'PRIMARY', true, true, true),
((SELECT id FROM users WHERE username = 'jane_smith'), 'Dr. Sarah Wilson', '(555) 333-4444', 'sarah.wilson@medical.com', '321 Pine Street, City, State 12345', 'DOCTOR', 'PRIMARY', true, true, true);

-- Insert sample medication reminders
INSERT INTO medication_reminders (medication_id, user_id, reminder_time, next_reminder, is_active) VALUES 
((SELECT id FROM medications WHERE name = 'Lisinopril'), (SELECT id FROM users WHERE username = 'john_doe'), '08:00:00', NOW() + INTERVAL 1 DAY, true),
((SELECT id FROM medications WHERE name = 'Metformin'), (SELECT id FROM users WHERE username = 'jane_smith'), '08:00:00', NOW() + INTERVAL 1 DAY, true),
((SELECT id FROM medications WHERE name = 'Aspirin'), (SELECT id FROM users WHERE username = 'john_doe'), '09:00:00', NOW() + INTERVAL 1 DAY, true),
((SELECT id FROM medications WHERE name = 'Multivitamin'), (SELECT id FROM users WHERE username = 'jane_smith'), '07:00:00', NOW() + INTERVAL 1 DAY, true);

-- Insert sample emergency alerts (for testing)
INSERT INTO emergency_alerts (user_id, alert_type, latitude, longitude, message, status, sent_to_emergency_services) VALUES 
((SELECT id FROM users WHERE username = 'john_doe'), 'SOS', 40.7128, -74.0060, 'Emergency SOS alert - need immediate assistance', 'DELIVERED', true),
((SELECT id FROM users WHERE username = 'jane_smith'), 'MEDICAL_EMERGENCY', 40.7589, -73.9851, 'Medical emergency - chest pain', 'SENT', true);

-- Update system configuration with sample API keys (replace with real keys in production)
UPDATE system_config SET config_value = 'your_google_places_api_key_here' WHERE config_key = 'GOOGLE_PLACES_API_KEY';

COMMIT;
