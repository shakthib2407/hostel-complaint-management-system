-- ============================================================================
-- SMART HOSTEL COMPLAINT MANAGEMENT SYSTEM
-- Sample Seed Data for Development, Testing, and Evaluation
-- Database: hostelcomplaintdb
-- ============================================================================

USE hostelcomplaintdb;

-- ----------------------------------------------------------------------------
-- 1. Departments
-- ----------------------------------------------------------------------------
INSERT INTO departments (name, head_name, contact_phone, description) VALUES
('Electrical Maintenance', 'K. Murugan', '+91 98765 43210', 'Handles power, switches, lights, fans, and wiring'),
('Plumbing & Water Works', 'S. Velu', '+91 98765 43211', 'Handles taps, washbasins, drainage, and water supply'),
('Housekeeping & Cleaning', 'M. Saravanan', '+91 98765 43212', 'Handles room, washroom, and corridor hygiene'),
('IT & Internet Infrastructure', 'R. Karthik', '+91 98765 43213', 'Handles hostel Wi-Fi, LAN routers, and network connectivity'),
('Hostel Mess & Catering', 'Chef D. Thomas', '+91 98765 43214', 'Handles dining hall food quality, hygiene, and timing'),
('Carpentry & Room Maintenance', 'P. Anthony', '+91 98765 43215', 'Handles doors, windows, beds, cupboards, and civil repairs'),
('Campus Security', 'Capt. V. Sundaram', '+91 98765 43216', 'Handles gates, locks, security personnel, and unauthorized access'),
('General Hostel Office', 'Admin Office', '+91 98765 43217', 'Handles administrative and general resident queries');

-- ----------------------------------------------------------------------------
-- 2. Categories
-- ----------------------------------------------------------------------------
INSERT INTO categories (name, default_department_id, description) VALUES
('Electrical', 1, 'Electrical appliances, lights, fans, switches, wiring faults'),
('Plumbing', 2, 'Water supply, leakages, taps, washbasins, clogged drains'),
('Cleaning', 3, 'Corridor cleaning, room sanitation, garbage disposal, washrooms'),
('Internet', 4, 'Wi-Fi connectivity, login portal, slow speed, signal drops'),
('Food', 5, 'Mess food quality, cleanliness, dining facilities, meal service'),
('Room Maintenance', 6, 'Furniture, cupboards, locks, doors, windows, civil issues'),
('Security', 7, 'Hostel perimeter, unauthorized entry, guards, safety concerns'),
('Other', 8, 'Miscellaneous hostel grievances and student requests');

-- ----------------------------------------------------------------------------
-- 3. Users (Initial Administrator and Sample Students)
-- Passwords:
-- admin@hostel.edu   -> admin123
-- aarav@student.edu  -> student123
-- priya@student.edu  -> student123
-- ----------------------------------------------------------------------------
INSERT INTO users (id, name, email, password_hash, role, student_id, room_number, hostel_block, phone_number) VALUES
(1, 'Chief Warden Dr. R. Raman', 'admin@hostel.edu', '10000:QZMkZqWd6fYxpWqH/FuQbw==:rANKFEE46RO+r8MvtXIzSQzLJ1Y8BEkrjUUg1YM58SY=', 'ADMIN', NULL, 'Admin Office', 'Main Admin Block', '+91 98765 00001'),
(2, 'Aarav Verma', 'aarav@student.edu', '10000:DcFbrUzRrKvhK9LYUuLNDw==:tOJrljSV3AL8EqhCwHwafJ3myqGtfeCyj1xlqiVsMDc=', 'STUDENT', 'STU202601', '304', 'Block A', '+91 91234 56780'),
(3, 'Priya Sharma', 'priya@student.edu', '10000:DcFbrUzRrKvhK9LYUuLNDw==:tOJrljSV3AL8EqhCwHwafJ3myqGtfeCyj1xlqiVsMDc=', 'STUDENT', 'STU202602', '215', 'Block B', '+91 91234 56781');

-- ----------------------------------------------------------------------------
-- 4. Sample Complaints Demonstrating Full Lifecycle
-- ----------------------------------------------------------------------------
INSERT INTO complaints (
    id, complaint_code, student_id, title, description, 
    predicted_category, predicted_confidence, final_category, 
    priority, status, assigned_department, assigned_staff, 
    administrator_remarks, resolution_details, created_at, updated_at, resolved_at
) VALUES
(
    1, 'HMC-2026-0001', 2, 'Ceiling fan is making abnormal grinding noise and running very slow',
    'The ceiling fan in room 304 makes a heavy grinding noise whenever turned on and is running extremely slow. Power switch seems okay.',
    'Electrical', 0.9420, 'Electrical',
    'MEDIUM', 'IN_PROGRESS', 'Electrical Maintenance', 'Technician Rajesh',
    'Assigned technician Rajesh to replace fan capacitor and inspect ball bearings.', NULL,
    DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY), NULL
),
(
    2, 'HMC-2026-0002', 2, 'Severe water leakage from bathroom tap causing flooding',
    'Water is continuously leaking from the bathroom tap. Tap knob is loose and cannot be tightened. Floor is getting flooded.',
    'Plumbing', 0.9650, 'Plumbing',
    'HIGH', 'RESOLVED', 'Plumbing & Water Works', 'Plumber Suresh',
    'Plumbing team sent on priority.', 'Replaced worn-out brass washer and seal ring. Leakage completely stopped.',
    DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY)
),
(
    3, 'HMC-2026-0003', 3, 'Hostel Wi-Fi not connecting in 2nd floor rooms',
    'I cannot connect to the hostel Wi-Fi network. The signal is very weak and keeps showing authentication error or disconnecting.',
    'Internet', 0.9580, 'Internet',
    'MEDIUM', 'ASSIGNED', 'IT & Internet Infrastructure', 'Network Eng. Vignesh',
    'Access point on 2nd floor Block B scheduled for firmware reboot and channel reconfiguration.', NULL,
    DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY), NULL
),
(
    4, 'HMC-2026-0004', 3, 'Mess dinner food was served cold and dal was stale',
    'The food served for dinner yesterday was completely cold and the dal had an unpleasant sour smell. Food quality needs inspection.',
    'Food', 0.9230, 'Food',
    'MEDIUM', 'SUBMITTED', NULL, NULL,
    NULL, NULL,
    DATE_SUB(NOW(), INTERVAL 12 HOUR), DATE_SUB(NOW(), INTERVAL 12 HOUR), NULL
),
(
    5, 'HMC-2026-0005', 2, 'Study table cupboard hinge is broken and door detached',
    'The wooden cupboard hinge has completely detached from the study table in room 304. Screws are loose and door cannot close.',
    'Room Maintenance', 0.9120, 'Room Maintenance',
    'LOW', 'UNDER_REVIEW', 'Carpentry & Room Maintenance', NULL,
    'Carpentry team requested to schedule batch repair on Saturday.', NULL,
    DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 6 HOUR), NULL
);

-- ----------------------------------------------------------------------------
-- 5. Status History Audit Trail
-- ----------------------------------------------------------------------------
INSERT INTO complaintstatushistory (complaint_id, previous_status, new_status, remarks, updated_by, created_at) VALUES
(1, NULL, 'SUBMITTED', 'Complaint registered by student', 2, DATE_SUB(NOW(), INTERVAL 3 DAY)),
(1, 'SUBMITTED', 'UNDER_REVIEW', 'Reviewed by Warden Dr. Raman', 1, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(1, 'UNDER_REVIEW', 'ASSIGNED', 'Assigned to Electrical Maintenance', 1, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(1, 'ASSIGNED', 'IN_PROGRESS', 'Technician Rajesh dispatched with replacement parts', 1, DATE_SUB(NOW(), INTERVAL 1 DAY)),

(2, NULL, 'SUBMITTED', 'Complaint registered by student', 2, DATE_SUB(NOW(), INTERVAL 5 DAY)),
(2, 'SUBMITTED', 'ASSIGNED', 'Emergency ticket assigned to Plumbing team', 1, DATE_SUB(NOW(), INTERVAL 4 DAY)),
(2, 'ASSIGNED', 'IN_PROGRESS', 'Plumber Suresh on site', 1, DATE_SUB(NOW(), INTERVAL 3 DAY)),
(2, 'IN_PROGRESS', 'RESOLVED', 'Replaced washer. Issue verified resolved.', 1, DATE_SUB(NOW(), INTERVAL 2 DAY)),

(3, NULL, 'SUBMITTED', 'Complaint registered by student', 3, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(3, 'SUBMITTED', 'ASSIGNED', 'Forwarded to IT & Network Support team', 1, DATE_SUB(NOW(), INTERVAL 1 DAY)),

(4, NULL, 'SUBMITTED', 'Complaint submitted by student', 3, DATE_SUB(NOW(), INTERVAL 12 HOUR)),

(5, NULL, 'SUBMITTED', 'Complaint submitted by student', 2, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(5, 'SUBMITTED', 'UNDER_REVIEW', 'Initial review completed, pending carpenter visit', 1, DATE_SUB(NOW(), INTERVAL 6 HOUR));

-- ----------------------------------------------------------------------------
-- 6. In-App Notifications
-- ----------------------------------------------------------------------------
INSERT INTO notifications (user_id, complaint_id, message, is_read, created_at) VALUES
(2, 1, 'Your complaint HMC-2026-0001 status changed to IN PROGRESS. Remarks: Assigned technician Rajesh to replace fan capacitor.', 0, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(2, 2, 'Your complaint HMC-2026-0002 has been RESOLVED! Resolution: Replaced worn-out brass washer and seal ring.', 1, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(3, 3, 'Your complaint HMC-2026-0003 status changed to ASSIGNED. Assigned to IT & Internet Infrastructure.', 0, DATE_SUB(NOW(), INTERVAL 1 DAY));
