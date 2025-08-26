@echo off
echo ========================================
echo Engineering Learning Path - Deploy & Test
echo ========================================
echo.

echo Step 1: Setting up database...
echo Please ensure MySQL is running and accessible with root/root
echo.

echo Step 2: Setting up database schema...
echo Run this command in MySQL:
echo mysql -u root -proot < database/elp_database.sql
echo.

echo Step 3: Deploy to Tomcat...
echo Copy the entire project to Tomcat webapps/elp/ directory
echo OR use your IDE (Eclipse) to deploy
echo.

echo Step 4: Test the application...
echo 1. Open web/test_login.html in your browser
echo 2. Use the test credentials:
echo    - Email: test@example.com
echo    - Password: test123
echo 3. Or use your own signup credentials
echo.

echo Step 5: Check for errors...
echo - Look at Tomcat logs for any errors
echo - Check browser console for JavaScript errors
echo - Verify database connection
echo.

pause
