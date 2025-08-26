-- =====================================================
-- Database Connection Test Script
-- Run this to verify your database is working correctly
-- =====================================================

-- Test 1: Check if database exists
SELECT 'Testing database connection...' as status;

-- Test 2: Use the database
USE elp_db;
SELECT 'Using database elp_db' as status;

-- Test 3: Check if tables exist
SELECT 
    TABLE_NAME,
    CASE 
        WHEN TABLE_NAME IS NOT NULL THEN 'EXISTS'
        ELSE 'MISSING'
    END as status
FROM information_schema.TABLES 
WHERE TABLE_SCHEMA = 'elp_db' 
AND TABLE_NAME IN ('users', 'branches', 'courses', 'user_sessions', 'user_courses');

-- Test 4: Show current database
SELECT DATABASE() as current_database;

-- Test 5: Check user table structure
DESCRIBE users;

-- Test 6: Check if test user exists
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

-- Test 7: Check branches
SELECT 
    name as 'Engineering Branch',
    code as 'Branch Code',
    course_count as 'Course Count'
FROM branches
ORDER BY id;

-- Test 8: Check sample courses
SELECT 
    c.title as 'Course Title',
    c.instructor as 'Instructor',
    b.name as 'Branch',
    c.difficulty as 'Difficulty'
FROM courses c
JOIN branches b ON c.branch_id = b.id
WHERE c.is_active = TRUE
ORDER BY b.id, c.difficulty
LIMIT 5;

-- Test 9: Check indexes
SHOW INDEX FROM users;
SHOW INDEX FROM courses;

-- Test 10: Check views
SHOW FULL TABLES WHERE Table_type = 'VIEW';

-- Test 11: Check stored procedures
SHOW PROCEDURE STATUS WHERE Db = 'elp_db';

-- Test 12: Check triggers
SHOW TRIGGERS;

-- =====================================================
-- If all tests pass, your database is ready!
-- =====================================================
