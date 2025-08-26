Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Engineering Learning Path - Deploy & Test" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "Step 1: Setting up database..." -ForegroundColor Yellow
Write-Host "Please ensure MySQL is running and accessible with root/root" -ForegroundColor White
Write-Host ""

Write-Host "Step 2: Setting up database schema..." -ForegroundColor Yellow
Write-Host "Run this command in MySQL:" -ForegroundColor White
Write-Host "mysql -u root -proot < database/elp_database.sql" -ForegroundColor Green
Write-Host ""

Write-Host "Step 3: Deploy to Tomcat..." -ForegroundColor Yellow
Write-Host "Copy the entire project to Tomcat webapps/elp/ directory" -ForegroundColor White
Write-Host "OR use your IDE (Eclipse) to deploy" -ForegroundColor White
Write-Host ""

Write-Host "Step 4: Test the application..." -ForegroundColor Yellow
Write-Host "1. Open web/test_login.html in your browser" -ForegroundColor White
Write-Host "2. Use the test credentials:" -ForegroundColor White
Write-Host "   - Email: test@example.com" -ForegroundColor Green
Write-Host "   - Password: test123" -ForegroundColor Green
Write-Host "3. Or use your own signup credentials" -ForegroundColor White
Write-Host ""

Write-Host "Step 5: Check for errors..." -ForegroundColor Yellow
Write-Host "- Look at Tomcat logs for any errors" -ForegroundColor White
Write-Host "- Check browser console for JavaScript errors" -ForegroundColor White
Write-Host "- Verify database connection" -ForegroundColor White
Write-Host ""

Write-Host "Press any key to continue..." -ForegroundColor Cyan
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")
