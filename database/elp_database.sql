-- =====================================================
-- Engineering Learning Path (ELP) Database Setup
-- Complete database creation script for MySQL 8.0+
-- This script creates all necessary tables for user authentication and course management
-- =====================================================

-- Drop database if exists and create fresh
DROP DATABASE IF EXISTS elp_db;
CREATE DATABASE elp_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE elp_db;

-- =====================================================
-- 1. USERS TABLE - For user authentication and profiles
-- =====================================================
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    mobile_number VARCHAR(15) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    address TEXT,
    security_question VARCHAR(255) NOT NULL,
    security_answer VARCHAR(255) NOT NULL,
    user_type ENUM('student', 'instructor', 'admin') DEFAULT 'student',
    branch VARCHAR(50),
    bio TEXT,
    profile_picture VARCHAR(255),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Add constraints for data integrity
    CONSTRAINT chk_first_name CHECK (LENGTH(TRIM(first_name)) > 0),
    CONSTRAINT chk_last_name CHECK (LENGTH(TRIM(last_name)) > 0),
    CONSTRAINT chk_mobile CHECK (LENGTH(TRIM(mobile_number)) >= 10),
    CONSTRAINT chk_email CHECK (email REGEXP '^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$'),
    CONSTRAINT chk_password CHECK (LENGTH(password) >= 6)
);

-- =====================================================
-- 2. BRANCHES TABLE - Engineering disciplines
-- =====================================================
CREATE TABLE branches (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    code VARCHAR(10) UNIQUE NOT NULL,
    description TEXT,
    course_count INT DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    CONSTRAINT chk_branch_name CHECK (LENGTH(TRIM(name)) > 0),
    CONSTRAINT chk_branch_code CHECK (LENGTH(TRIM(code)) > 0)
);

-- =====================================================
-- 3. COURSES TABLE - Course information
-- =====================================================
CREATE TABLE courses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    instructor VARCHAR(100),
    video_id VARCHAR(20),
    thumbnail VARCHAR(500),
    duration VARCHAR(20),
    views VARCHAR(20),
    branch_id INT,
    difficulty ENUM('Beginner', 'Intermediate', 'Advanced') DEFAULT 'Beginner',
    language VARCHAR(50) DEFAULT 'English',
    tags TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (branch_id) REFERENCES branches(id) ON DELETE SET NULL,
    CONSTRAINT chk_course_title CHECK (LENGTH(TRIM(title)) > 0)
);

-- =====================================================
-- 4. USER_SESSIONS TABLE - Session management
-- =====================================================
CREATE TABLE user_sessions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    session_id VARCHAR(255) UNIQUE NOT NULL,
    login_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_activity TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT TRUE,
    ip_address VARCHAR(45),
    user_agent TEXT,
    
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT chk_session_id CHECK (LENGTH(TRIM(session_id)) > 0)
);

-- =====================================================
-- 5. USER_COURSES TABLE - User progress tracking
-- =====================================================
CREATE TABLE user_courses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    course_id INT NOT NULL,
    progress_percentage DECIMAL(5,2) DEFAULT 0.00,
    status ENUM('not_started', 'in_progress', 'completed', 'paused') DEFAULT 'not_started',
    started_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP NULL,
    last_accessed TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
    UNIQUE KEY unique_user_course (user_id, course_id),
    
    CONSTRAINT chk_progress CHECK (progress_percentage >= 0.00 AND progress_percentage <= 100.00)
);

-- =====================================================
-- 6. INSERT DEFAULT ENGINEERING BRANCHES
-- =====================================================
INSERT INTO branches (name, code, description) VALUES
('Computer Science Engineering', 'CSE', 'Computer Science and Engineering with focus on software development, algorithms, and computer systems'),
('Mechanical Engineering', 'MECH', 'Mechanical Engineering covering design, manufacturing, and mechanical systems'),
('Electrical Engineering', 'EEE', 'Electrical Engineering including power systems, electronics, and control systems'),
('Civil Engineering', 'CIVIL', 'Civil Engineering covering structures, transportation, and environmental systems'),
('Chemical Engineering', 'CHEM', 'Chemical Engineering with focus on processes, reactions, and materials'),
('Biomedical Engineering', 'BME', 'Biomedical Engineering combining engineering principles with medical applications');

-- =====================================================
-- 7. INSERT SAMPLE COURSES FOR TESTING
-- =====================================================
INSERT INTO courses (title, description, instructor, video_id, thumbnail, duration, views, branch_id, difficulty, language, tags) VALUES
-- Computer Science Courses
('Introduction to Java Programming', 'Learn Java fundamentals with practical examples', 'Dr. Sarah Johnson', 'dQw4w9WgXcQ', 'https://img.youtube.com/vi/dQw4w9WgXcQ/maxresdefault.jpg', '2:30:00', '15.2K', 1, 'Beginner', 'English', 'Java,Programming,OOP'),
('Data Structures and Algorithms', 'Master essential data structures and algorithms', 'Prof. Michael Chen', '8hly31xKli0', 'https://img.youtube.com/vi/8hly31xKli0/maxresdefault.jpg', '3:45:00', '12.8K', 1, 'Intermediate', 'English', 'Algorithms,Data Structures'),
('Machine Learning Fundamentals', 'Introduction to ML concepts and applications', 'Dr. Emily Rodriguez', 'KNAWp2S3w94', 'https://img.youtube.com/vi/KNAWp2S3w94/maxresdefault.jpg', '4:20:00', '18.9K', 1, 'Advanced', 'English', 'Machine Learning,AI,Python'),

-- Mechanical Engineering Courses
('Thermodynamics Principles', 'Understanding heat, energy, and thermodynamic cycles', 'Prof. David Thompson', '7KqOwJFMJ0I', 'https://img.youtube.com/vi/7KqOwJFMJ0I/maxresdefault.jpg', '2:55:00', '9.6K', 2, 'Intermediate', 'English', 'Thermodynamics,Heat Transfer'),
('Mechanical Design Basics', 'Learn fundamental mechanical design principles', 'Dr. Emily Rodriguez', 's8VOMqETdkk', 'https://img.youtube.com/vi/s8VOMqETdkk/maxresdefault.jpg', '2:15:00', '9.5K', 2, 'Beginner', 'English', 'Mechanical Design,Engineering'),

-- Electrical Engineering Courses
('Circuit Analysis Fundamentals', 'Learn electrical circuit analysis techniques', 'Dr. Lisa Wang', 's8VOMqETdkk', 'https://img.youtube.com/vi/s8VOMqETdkk/maxresdefault.jpg', '3:10:00', '11.2K', 3, 'Beginner', 'English', 'Circuit Analysis,Electronics'),
('Advanced Circuit Design', 'Design complex electronic circuits', 'Prof. David Kim', '9bZkp7q19f0', 'https://img.youtube.com/vi/9bZkp7q19f0/maxresdefault.jpg', '4:20:00', '7.3K', 3, 'Advanced', 'English', 'Circuit Design,Electronics'),

-- Civil Engineering Courses
('Structural Engineering Basics', 'Introduction to structural analysis and design', 'Prof. Robert Martinez', '9bZkp7q19f0', 'https://img.youtube.com/vi/9bZkp7q19f0/maxresdefault.jpg', '2:40:00', '8.7K', 4, 'Beginner', 'English', 'Structural Engineering,Design'),

-- Chemical Engineering Courses
('Chemical Process Design', 'Learn about chemical process design and optimization', 'Dr. Jennifer Lee', 'jNQXAC9IVRw', 'https://img.youtube.com/vi/jNQXAC9IVRw/maxresdefault.jpg', '3:25:00', '7.2K', 5, 'Advanced', 'English', 'Chemical Engineering,Process Design'),

-- Biomedical Engineering Courses
('Biomedical Instrumentation', 'Introduction to medical devices and instrumentation', 'Prof. Alex Kumar', 'kJQP7kiw5Fk', 'https://img.youtube.com/vi/kJQP7kiw5Fk/maxresdefault.jpg', '2:50:00', '6.8K', 6, 'Intermediate', 'English', 'Biomedical,Medical Devices');

-- =====================================================
-- 8. CREATE INDEXES FOR PERFORMANCE
-- =====================================================
-- User table indexes
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_mobile ON users(mobile_number);
CREATE INDEX idx_users_active ON users(is_active);
CREATE INDEX idx_users_branch ON users(branch);

-- Course table indexes
CREATE INDEX idx_courses_branch ON courses(branch_id);
CREATE INDEX idx_courses_active ON courses(is_active);
CREATE INDEX idx_courses_difficulty ON courses(difficulty);
CREATE INDEX idx_courses_title ON courses(title);

-- Session table indexes
CREATE INDEX idx_user_sessions_user ON user_sessions(user_id);
CREATE INDEX idx_user_sessions_active ON user_sessions(is_active);
CREATE INDEX idx_user_sessions_session ON user_sessions(session_id);

-- User courses table indexes
CREATE INDEX idx_user_courses_user ON user_courses(user_id);
CREATE INDEX idx_user_courses_course ON user_courses(course_id);
CREATE INDEX idx_user_courses_status ON user_courses(status);

-- =====================================================
-- 9. CREATE VIEWS FOR COMMON QUERIES
-- =====================================================
-- View for active users with their branch information
CREATE VIEW active_users_view AS
SELECT 
    u.id,
    u.first_name,
    u.last_name,
    u.email,
    u.mobile_number,
    u.user_type,
    u.branch,
    u.created_at,
    b.name as branch_name,
    b.code as branch_code
FROM users u
LEFT JOIN branches b ON u.branch = b.code
WHERE u.is_active = TRUE;

-- View for course statistics by branch
CREATE VIEW course_stats_view AS
SELECT 
    b.name as branch_name,
    b.code as branch_code,
    COUNT(c.id) as total_courses,
    COUNT(CASE WHEN c.difficulty = 'Beginner' THEN 1 END) as beginner_courses,
    COUNT(CASE WHEN c.difficulty = 'Intermediate' THEN 1 END) as intermediate_courses,
    COUNT(CASE WHEN c.difficulty = 'Advanced' THEN 1 END) as advanced_courses
FROM branches b
LEFT JOIN courses c ON b.id = c.branch_id AND c.is_active = TRUE
GROUP BY b.id, b.name, b.code;

-- =====================================================
-- 10. CREATE STORED PROCEDURES
-- =====================================================
DELIMITER //

-- Procedure to get user profile with branch information
CREATE PROCEDURE GetUserProfile(IN user_id INT)
BEGIN
    SELECT 
        u.*,
        b.name as branch_name,
        b.description as branch_description
    FROM users u
    LEFT JOIN branches b ON u.branch = b.code
    WHERE u.id = user_id AND u.is_active = TRUE;
END //

-- Procedure to get courses by branch
CREATE PROCEDURE GetCoursesByBranch(IN branch_code VARCHAR(10))
BEGIN
    SELECT 
        c.*,
        b.name as branch_name,
        b.code as branch_code
    FROM courses c
    JOIN branches b ON c.branch_id = b.id
    WHERE b.code = branch_code AND c.is_active = TRUE
    ORDER BY c.created_at DESC;
END //

-- Procedure to update user last activity
CREATE PROCEDURE UpdateUserActivity(IN user_id INT, IN session_id VARCHAR(255))
BEGIN
    UPDATE user_sessions 
    SET last_activity = CURRENT_TIMESTAMP 
    WHERE user_id = user_id AND session_id = session_id AND is_active = TRUE;
END //

DELIMITER ;

-- =====================================================
-- 11. CREATE TRIGGERS
-- =====================================================
DELIMITER //

-- Trigger to update branch course count when courses are added/removed
CREATE TRIGGER after_course_insert
AFTER INSERT ON courses
FOR EACH ROW
BEGIN
    IF NEW.is_active = TRUE THEN
        UPDATE branches 
        SET course_count = course_count + 1 
        WHERE id = NEW.branch_id;
    END IF;
END //

CREATE TRIGGER after_course_update
AFTER UPDATE ON courses
FOR EACH ROW
BEGIN
    IF OLD.is_active != NEW.is_active THEN
        IF NEW.is_active = TRUE THEN
            UPDATE branches 
            SET course_count = course_count + 1 
            WHERE id = NEW.branch_id;
        ELSE
            UPDATE branches 
            SET course_count = course_count - 1 
            WHERE id = OLD.branch_id;
        END IF;
    END IF;
END //

CREATE TRIGGER after_course_delete
AFTER DELETE ON courses
FOR EACH ROW
BEGIN
    IF OLD.is_active = TRUE THEN
        UPDATE branches 
        SET course_count = course_count - 1 
        WHERE id = OLD.branch_id;
    END IF;
END //

DELIMITER ;

-- =====================================================
-- 12. VERIFICATION AND SUMMARY
-- =====================================================
-- Display database creation status
SELECT 'Database setup completed successfully!' as status;

-- Show created tables
SELECT 
    TABLE_NAME,
    TABLE_ROWS,
    ROUND(((DATA_LENGTH + INDEX_LENGTH) / 1024 / 1024), 2) AS 'Size (MB)'
FROM information_schema.TABLES 
WHERE TABLE_SCHEMA = 'elp_db'
ORDER BY TABLE_NAME;

-- Show branch information
SELECT 
    name as 'Engineering Branch',
    code as 'Branch Code',
    course_count as 'Course Count',
    is_active as 'Active'
FROM branches
ORDER BY id;

-- Show sample courses
SELECT 
    c.title as 'Course Title',
    c.instructor as 'Instructor',
    b.name as 'Branch',
    c.difficulty as 'Difficulty',
    c.duration as 'Duration'
FROM courses c
JOIN branches b ON c.branch_id = b.id
WHERE c.is_active = TRUE
ORDER BY b.id, c.difficulty
LIMIT 10;

-- =====================================================
-- 13. TEST DATA INSERTION (Optional - for testing)
-- =====================================================
-- Insert a test user for testing authentication
-- Password: test123 (you should change this in production)
INSERT INTO users (first_name, last_name, mobile_number, email, password, security_question, security_answer, user_type, branch) VALUES
('Test', 'User', '1234567890', 'test@example.com', 'test123', 'What was your first pet name?', 'Fluffy', 'student', 'CSE');

-- Show test user
SELECT 
    id,
    first_name,
    last_name,
    email,
    user_type,
    branch,
    created_at
FROM users 
WHERE email = 'test@example.com';

-- =====================================================
-- DATABASE SETUP COMPLETE!
-- =====================================================
-- 
-- Your database is now ready with:
-- ✅ Users table for authentication
-- ✅ Branches table for engineering disciplines  
-- ✅ Courses table for course management
-- ✅ User sessions table for session management
-- ✅ User courses table for progress tracking
-- ✅ Proper indexes for performance
-- ✅ Views for common queries
-- ✅ Stored procedures for common operations
-- ✅ Triggers for data consistency
-- ✅ Sample data for testing
-- 
-- You can now:
-- 1. Run user signup and login
-- 2. Add new courses
-- 3. Manage user sessions
-- 4. Track user progress
-- 
-- =====================================================
