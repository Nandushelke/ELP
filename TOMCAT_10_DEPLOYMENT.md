# Tomcat 10+ Deployment Guide

This guide explains how to deploy the Engineering Learning Path (ELP) application to Apache Tomcat 10+ with Jakarta EE 6.0 support.

## Prerequisites

- **Java 11** or higher
- **Apache Tomcat 10.1.13** or higher
- **MySQL 8.0** or higher
- **Maven 3.6** or higher

## Why Tomcat 10+?

Tomcat 10+ is required because:
- It supports **Jakarta EE 10** (formerly Java EE)
- Uses `jakarta.*` packages instead of `javax.*`
- Provides better performance and security
- Supports modern Java features

## Installation Steps

### 1. Install Java 11+

```bash
# Check Java version
java -version

# Should show Java 11 or higher
```

### 2. Install Tomcat 10+

#### Option A: Download from Apache
1. Go to [Apache Tomcat Downloads](https://tomcat.apache.org/download-10.cgi)
2. Download Tomcat 10.1.13 (Core zip file)
3. Extract to `C:\apache-tomcat-10.1.13`

#### Option B: Use Chocolatey (Windows)
```powershell
choco install tomcat
```

### 3. Install MySQL

```bash
# Download MySQL 8.0+ from official website
# Or use Chocolatey
choco install mysql
```

## Configuration

### 1. Database Setup

Run the database setup script:
```bash
# Using batch file
setup_database.bat

# Using PowerShell
.\setup_database.ps1
```

### 2. Tomcat Configuration

The application includes:
- `web/META-INF/context.xml` - Database connection pool
- `web.xml` - Servlet mappings and configuration
- Proper Jakarta EE 6.0 schema

### 3. Environment Variables

Set these environment variables:
```bash
JAVA_HOME=C:\Program Files\Java\jdk-11
CATALINA_HOME=C:\apache-tomcat-10.1.13
```

## Deployment

### Option 1: Automatic Deployment Scripts

#### Windows Batch
```bash
deploy_tomcat.bat
```

#### PowerShell
```powershell
.\deploy_tomcat.ps1
```

### Option 2: Manual Deployment

1. **Build the project:**
   ```bash
   mvn clean package
   ```

2. **Copy WAR file:**
   ```bash
   copy target\elp.war C:\apache-tomcat-10.1.13\webapps\
   ```

3. **Start Tomcat:**
   ```bash
   C:\apache-tomcat-10.1.13\bin\startup.bat
   ```

### Option 3: Maven Tomcat Plugin

```bash
mvn tomcat10:deploy
```

## Accessing the Application

- **URL:** http://localhost:8080/elp
- **Context Path:** /elp
- **Default Port:** 8080

## Troubleshooting

### Common Issues

1. **Port Already in Use**
   ```bash
   # Check what's using port 8080
   netstat -ano | findstr :8080
   
   # Kill the process or change port in server.xml
   ```

2. **Java Version Mismatch**
   ```bash
   # Ensure JAVA_HOME points to Java 11+
   echo %JAVA_HOME%
   java -version
   ```

3. **Database Connection Issues**
   - Verify MySQL is running
   - Check database credentials in `context.xml`
   - Ensure database `elp_db` exists

4. **ClassNotFoundException**
   - Verify all dependencies are in `WEB-INF/lib`
   - Check Maven dependencies are properly resolved

### Logs

Check Tomcat logs:
```bash
# Catalina logs
C:\apache-tomcat-10.1.13\logs\catalina.out

# Application logs
C:\apache-tomcat-10.1.13\logs\localhost.log
```

## Development

### Running with Maven

```bash
# Clean and compile
mvn clean compile

# Run with embedded Tomcat
mvn tomcat10:run

# Package for deployment
mvn package
```

### IDE Configuration

- **Eclipse:** Use Tomcat 10+ server adapter
- **IntelliJ IDEA:** Configure Tomcat 10+ application server
- **VS Code:** Use Tomcat extension

## Security Considerations

- HTTPS configuration in `server.xml`
- Database connection pooling
- Session management
- Security headers in `SessionFilter`

## Performance Tuning

- JVM memory settings in `catalina.bat`
- Database connection pool size
- Session timeout configuration
- Static resource caching

## Support

For issues:
1. Check Tomcat logs
2. Verify Java version compatibility
3. Ensure all dependencies are resolved
4. Check database connectivity

## Migration from Tomcat 9

If migrating from Tomcat 9:
1. Update `javax.*` imports to `jakarta.*`
2. Update `web.xml` schema to Jakarta EE 6.0
3. Update Maven dependencies
4. Test all functionality thoroughly
