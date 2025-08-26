# Database Setup Guide

This guide will help you set up the database for the Engineering Learning Path (ELP) application.

## 🗄️ Database Files

- **`elp_database.sql`** - Main database setup script (use this one)
- **`test_connection.sql`** - Test script to verify database setup

## 🚀 Automatic Setup (Recommended)

### **Option 1: One-Click Setup (Fastest)**
```bash
# Double-click this file:
setup.bat
```

### **Option 2: Full Automatic Setup**
```bash
# Double-click this file:
setup_database.bat
```

### **Option 3: PowerShell Automatic Setup**
```powershell
# Run in PowerShell:
.\setup_database.ps1
```

**All scripts automatically use:**
- Username: `root`
- Password: `root`
- No prompts or manual input needed!

## 🔧 Manual Setup Methods

### **Method 1: MySQL Command Line**
```bash
# Open MySQL command line
mysql -u root -proot

# Copy and paste the content of elp_database.sql
# Or run it directly:
mysql -u root -proot < database/elp_database.sql
```

### **Method 2: MySQL Workbench**
1. Open MySQL Workbench
2. Connect to your MySQL server (root/root)
3. Open `database/elp_database.sql`
4. Execute the script

### **Method 3: phpMyAdmin (if available)**
1. Open phpMyAdmin in your browser
2. Login with root/root
3. Go to SQL tab
4. Copy content from `database/elp_database.sql`
5. Execute

## 📋 What Gets Created

The database setup script creates:

1. **Database**: `elp_db` with UTF-8 support
2. **Tables**:
   - `users` - User accounts and authentication
   - `branches` - Engineering disciplines
   - `courses` - Course information
   - `user_sessions` - Session management
   - `user_courses` - Progress tracking

3. **Sample Data**:
   - 6 engineering branches
   - 15 sample courses
   - 1 test user account

4. **Performance Features**:
   - Proper indexes
   - Views for common queries
   - Stored procedures
   - Triggers for data consistency

## 🔐 Test User Account

After setup, you can test with this account:
- **Email**: test@example.com
- **Password**: test123
- **Type**: Student
- **Branch**: Computer Science Engineering

## ⚙️ Configuration

Your `src/main/resources/database.properties` is already configured:
```properties
db.url=jdbc:mysql://localhost:3306/elp_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
db.user=root
db.password=root
db.driver=com.mysql.cj.jdbc.Driver
```

## 🧪 Testing the Setup

1. **Run the database setup script** (automatic or manual)
2. **Start your Java application**
3. **Try to sign up a new user** - should work without errors
4. **Try to login** - should authenticate successfully
5. **Check the database** - new users should appear in the `users` table

## 🔍 Troubleshooting

### Common Issues:

1. **Connection refused**:
   - Make sure MySQL is running
   - Check if port 3306 is accessible

2. **Access denied**:
   - Verify MySQL is running with root/root credentials
   - Check if root user has privileges to create databases

3. **Table doesn't exist**:
   - Run the database setup script again
   - Check if you're using the correct database

4. **Character encoding issues**:
   - Make sure MySQL is using UTF-8
   - Check connection string parameters

### Verification Commands:

```sql
-- Check if database exists
SHOW DATABASES LIKE 'elp_db';

-- Check if tables exist
USE elp_db;
SHOW TABLES;

-- Check user table structure
DESCRIBE users;

-- Check if test user exists
SELECT * FROM users WHERE email = 'test@example.com';
```

## 📊 Database Schema Overview

```
elp_db
├── users (authentication & profiles)
├── branches (engineering disciplines)
├── courses (course information)
├── user_sessions (session management)
└── user_courses (progress tracking)
```

## 🚀 Next Steps

After successful database setup:

1. **Test user registration** - Create a new account
2. **Test user login** - Authenticate with credentials
3. **Test course browsing** - View available courses
4. **Test session management** - Check if sessions persist

## 📞 Support

If you encounter issues:

1. Check the error messages in your application logs
2. Verify MySQL is running and accessible
3. Ensure the database user has proper privileges
4. Check the connection string in `database.properties`

---

**Your database is now ready for the ELP application! 🎉**

**Automatic setup available with root/root credentials!**
