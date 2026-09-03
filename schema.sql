CREATE DATABASE IF NOT EXISTS student_management;
USE student_management;

DROP TABLE IF EXISTS marks;
DROP TABLE IF EXISTS attendance;
DROP TABLE IF EXISTS students;
DROP TABLE IF EXISTS admin;

CREATE TABLE admin (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);

CREATE TABLE students (
    student_id VARCHAR(20) PRIMARY KEY,
    roll_number VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    dob DATE NOT NULL,
    gender VARCHAR(10) NOT NULL,
    department VARCHAR(50) NOT NULL,
    year INT NOT NULL,
    phone VARCHAR(15) NOT NULL,
    email VARCHAR(100) NOT NULL,
    address TEXT NOT NULL
);

CREATE TABLE attendance (
    attendance_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id VARCHAR(20) NOT NULL,
    attendance_date DATE NOT NULL,
    status VARCHAR(10) NOT NULL,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,
    UNIQUE KEY unique_student_date (student_id, attendance_date)
);

CREATE TABLE marks (
    mark_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id VARCHAR(20) NOT NULL,
    subject VARCHAR(100) NOT NULL,
    internal_mark DOUBLE NOT NULL,
    external_mark DOUBLE NOT NULL,
    total_mark DOUBLE NOT NULL,
    grade VARCHAR(5) NOT NULL,
    FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE
);

-- Default Admin Account (Password is hashed SHA-256 for 'admin123')
INSERT INTO admin (username, password) VALUES 
('admin', '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918');

-- Sample Students Data
INSERT INTO students VALUES 
('STU001', '21IT001', 'Aarav Sharma', '2003-05-12', 'Male', 'Information Technology', 3, '9876543210', 'aarav@gmail.com', '123 Main St, Tech City'),
('STU002', '21IT002', 'Priya Patel', '2003-08-22', 'Female', 'Information Technology', 3, '9876543211', 'priya@gmail.com', '456 Garden Ave, Metro'),
('STU003', '21CS001', 'Rohan Verma', '2002-11-04', 'Male', 'Computer Science', 4, '9876543212', 'rohan@gmail.com', '789 Park Rd, Urban'),
('STU004', '22EC001', 'Ananya Roy', '2004-01-15', 'Female', 'Electronics', 2, '9876543213', 'ananya@gmail.com', '101 Lake View, Tech Hub'),
('STU005', '21IT003', 'Vikram Singh', '2003-03-30', 'Male', 'Information Technology', 3, '9876543214', 'vikram@gmail.com', '202 Hill St, Metro'),
('STU006', '23ME001', 'Sneha Reddy', '2005-07-19', 'Female', 'Mechanical', 1, '9876543215', 'sneha@gmail.com', '303 River Side, Old City'),
('STU007', '22CS002', 'Aditya Joshi', '2004-09-08', 'Male', 'Computer Science', 2, '9876543216', 'aditya@gmail.com', '404 Valley Rd, Urban'),
('STU008', '21IT004', 'Kavya Nair', '2003-12-01', 'Female', 'Information Technology', 3, '9876543217', 'kavya@gmail.com', '505 Ocean Dr, Tech City'),
('STU009', '23EC002', 'Karan Gupta', '2005-02-14', 'Male', 'Electronics', 1, '9876543218', 'karan@gmail.com', '606 Cross St, Metro'),
('STU010', '22ME002', 'Diya Das', '2004-06-25', 'Female', 'Mechanical', 2, '9876543219', 'diya@gmail.com', '707 Station Rd, Urban');

-- Sample Attendance Data
INSERT INTO attendance (student_id, attendance_date, status) VALUES 
('STU001', '2026-03-01', 'Present'),
('STU001', '2026-03-02', 'Present'),
('STU001', '2026-03-03', 'Absent'),
('STU002', '2026-03-01', 'Present'),
('STU002', '2026-03-02', 'Present'),
('STU003', '2026-03-01', 'Absent'),
('STU003', '2026-03-02', 'Absent');

-- Sample Marks Data
INSERT INTO marks (student_id, subject, internal_mark, external_mark, total_mark, grade) VALUES 
('STU001', 'Java Programming', 38.0, 54.0, 92.0, 'A+'),
('STU001', 'Database Systems', 35.0, 48.0, 83.0, 'A'),
('STU002', 'Java Programming', 32.0, 43.0, 75.0, 'B'),
('STU003', 'Data Structures', 25.0, 30.0, 55.0, 'D');S