-- ================================================================
-- Student Management System — SQLite Schema
-- This schema is auto-created by Hibernate (ddl-auto=update)
-- This file is for reference / manual setup only
-- ================================================================

-- Admin table
CREATE TABLE IF NOT EXISTS "admin" (
    admin_id   INTEGER PRIMARY KEY AUTOINCREMENT,
    username   TEXT NOT NULL UNIQUE,
    password   TEXT NOT NULL,
    email      TEXT UNIQUE,
    full_name  TEXT,
    created_at TEXT,
    last_login TEXT,
    is_active  INTEGER DEFAULT 1
);

-- Students table
CREATE TABLE IF NOT EXISTS "students" (
    id               INTEGER PRIMARY KEY AUTOINCREMENT,
    name             TEXT NOT NULL,
    email            TEXT NOT NULL UNIQUE,
    course           TEXT NOT NULL,
    phone            TEXT NOT NULL,
    address          TEXT,
    enrollment_date  TEXT,
    is_active        INTEGER DEFAULT 1
);

-- Attendance table
CREATE TABLE IF NOT EXISTS "attendance" (
    attendance_id INTEGER PRIMARY KEY AUTOINCREMENT,
    student_id    INTEGER NOT NULL,
    date          TEXT NOT NULL,
    status        TEXT NOT NULL CHECK(status IN ('PRESENT','ABSENT','LATE','HOLIDAY')),
    remarks       TEXT,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    UNIQUE (student_id, date)
);

-- Marks table
CREATE TABLE IF NOT EXISTS "marks" (
    marks_id       INTEGER PRIMARY KEY AUTOINCREMENT,
    student_id     INTEGER NOT NULL,
    subject        TEXT NOT NULL,
    marks_obtained INTEGER NOT NULL CHECK(marks_obtained >= 0),
    total_marks    INTEGER NOT NULL DEFAULT 100 CHECK(total_marks > 0),
    exam_type      TEXT DEFAULT 'Mid-Term',
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE
);

-- ================================================================
-- Sample Data (for testing / demo purposes)
-- ================================================================

-- Default admin (password = admin123, BCrypt encoded)
INSERT OR IGNORE INTO "admin" (username, password, email, full_name, is_active)
VALUES (
    'admin',
    '$2a$12$LQ7EKQH7jBgQXN8y2wPLz.9kTK8EbJOqzFxnG1yJBEulYIWJCIOjm',
    'admin@sms.com',
    'System Administrator',
    1
);

-- Sample students
INSERT OR IGNORE INTO "students" (name, email, course, phone, address, is_active)
VALUES
    ('Rahul Sharma',   'rahul.sharma@example.com',  'B.Tech Computer Science', '9876543210', 'New Delhi, India',    1),
    ('Priya Singh',    'priya.singh@example.com',   'BCA',                     '9123456789', 'Mumbai, India',       1),
    ('Amit Kumar',     'amit.kumar@example.com',    'MCA',                     '9012345678', 'Bangalore, India',    1),
    ('Neha Patel',     'neha.patel@example.com',    'B.Sc Mathematics',        '9765432109', 'Ahmedabad, India',    1),
    ('Rohit Gupta',    'rohit.gupta@example.com',   'B.Tech Electronics',      '9654321098', 'Hyderabad, India',    1),
    ('Anjali Verma',   'anjali.verma@example.com',  'MBA',                     '9543210987', 'Chennai, India',      1),
    ('Suresh Reddy',   'suresh.reddy@example.com',  'B.Com',                   '9432109876', 'Kolkata, India',      1),
    ('Deepika Nair',   'deepika.nair@example.com',  'B.A English',             '9321098765', 'Pune, India',         1);

-- Sample attendance
INSERT OR IGNORE INTO "attendance" (student_id, date, status)
VALUES
    (1, date('now'),          'PRESENT'),
    (1, date('now','-1 day'), 'PRESENT'),
    (1, date('now','-2 day'), 'ABSENT'),
    (2, date('now'),          'PRESENT'),
    (2, date('now','-1 day'), 'LATE'),
    (3, date('now'),          'ABSENT');

-- Sample marks
INSERT OR IGNORE INTO "marks" (student_id, subject, marks_obtained, total_marks, exam_type)
VALUES
    (1, 'Mathematics',       88, 100, 'Mid-Term'),
    (1, 'Computer Science',  92, 100, 'Mid-Term'),
    (1, 'Physics',           75, 100, 'Mid-Term'),
    (2, 'Mathematics',       70, 100, 'Mid-Term'),
    (2, 'Computer Science',  85, 100, 'Mid-Term'),
    (3, 'Mathematics',       95, 100, 'Final'),
    (3, 'Physics',           88, 100, 'Final');
