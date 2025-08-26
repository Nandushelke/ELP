# Eclipse EE Setup Guide for Tomcat 10+ and Jakarta EE 6.0

This guide will help you set up the Engineering Learning Path (ELP) project in Eclipse EE with proper Tomcat 10+ and Jakarta EE 6.0 configuration.

## Prerequisites

- **Eclipse IDE for Enterprise Java Developers** (2023-12 or newer)
- **Java 11** or higher (JDK, not JRE)
- **Apache Tomcat 10.1.13** or higher
- **Maven 3.6** or higher

## Step 1: Install Required Eclipse Plugins

### 1.1 Eclipse IDE for Enterprise Java Developers
Download from: https://www.eclipse.org/downloads/packages/
- Choose "Eclipse IDE for Enterprise Java Developers"
- This includes all necessary plugins for Java EE/Jakarta EE development

### 1.2 Verify Installed Plugins
Go to **Help → About Eclipse IDE → Installation Details → Plug-ins** and ensure you have:
- **Eclipse Java Development Tools**
- **Eclipse Web Developer Tools**
- **Eclipse Java EE Developer Tools**
- **Maven Integration for Eclipse (m2e)**

## Step 2: Configure Java Runtime

### 2.1 Set Java 11 as Default
1. Go to **Window → Preferences → Java → Installed JREs**
2. Add your Java 11 JDK if not present
3. Set it as the default JRE
4. Verify the path points to JDK, not JRE

### 2.2 Configure Java Compiler
1. Go to **Window → Preferences → Java → Compiler**
2. Set **Compiler compliance level** to **11**
3. Enable **Use default compliance settings**

## Step 3: Import the Project

### 3.1 Import Existing Maven Project
1. **File → Import → Maven → Existing Maven Projects**
2. Browse to your project root directory (`C:\EngineeringLearningPath`)
3. Select the `pom.xml` file
4. Click **Finish**

### 3.2 Verify Project Structure
After import, you should see:
```
EngineeringLearningPath/
├── src/
│   ├── main/
│   │   ├── java/
│   │   └── resources/
│   └── test/
├── web/
├── target/
├── pom.xml
└── web.xml
```

## Step 4: Configure Tomcat 10+ Server

### 4.1 Add Tomcat Server
1. Go to **Window → Show View → Servers**
2. Click **Create a new server**
3. Choose **Apache → Tomcat v10.1 Server**
4. Set **Server name**: `Tomcat v10.1 Server at localhost`
5. Set **Server runtime environment**: Browse to your Tomcat installation
   - Example: `C:\apache-tomcat-10.1.13`
6. Click **Finish**

### 4.2 Configure Server Settings
1. Right-click on the server → **Open**
2. Set **Server Locations** to **Use Tomcat installation**
3. Set **Deploy path** to `webapps`
4. Set **Server Options**:
   - **Publish module contexts to separate XML files**: Checked
   - **Modules auto reload by default**: Checked

### 4.3 Configure Ports
1. Double-click on the server to open configuration
2. In **Ports** tab, verify:
   - **HTTP/1.1**: `8080`
   - **AJP/1.3**: `8009`
   - **Shutdown**: `8005`

## Step 5: Configure Project Facets

### 5.1 Verify Project Facets
1. Right-click on project → **Properties → Project Facets**
2. Ensure these facets are installed:
   - **Dynamic Web Module**: `6.0` (Jakarta EE 6.0)
   - **Java**: `11`
   - **JavaScript**: `1.0`

### 5.2 Update Project Configuration
If facets are not correct:
1. Click **Further configuration available**
2. Set **Content directory** to `web`
3. Set **Java source directory** to `src/main/java`
4. Click **OK**

## Step 6: Configure Build Path

### 6.1 Verify Source Folders
1. Right-click on project → **Properties → Java Build Path → Source**
2. Ensure these source folders exist:
   - `src/main/java` (Output: `target/classes`)
   - `src/main/resources` (Output: `target/classes`)
   - `src/test/java` (Output: `target/test-classes`)

### 6.2 Configure Libraries
1. Go to **Libraries** tab
2. Verify **Maven Dependencies** are present
3. Verify **JRE System Library** shows **JavaSE-11**

## Step 7: Configure Deployment Assembly

### 7.1 Verify Deployment Assembly
1. Right-click on project → **Properties → Deployment Assembly**
2. Ensure these mappings exist:
   - `src/main/java` → `WEB-INF/classes`
   - `src/main/resources` → `WEB-INF/classes`
   - `web` → `/`
   - `Maven Dependencies` → `WEB-INF/lib`

## Step 8: Configure Maven

### 8.1 Update Maven Configuration
1. Right-click on project → **Maven → Update Project**
2. Check **Force Update of Snapshots/Releases**
3. Click **OK**

### 8.2 Verify Dependencies
1. Expand **Maven Dependencies** in Project Explorer
2. Ensure these JARs are present:
   - `jakarta.servlet-api-6.0.0.jar`
   - `gson-2.10.1.jar`
   - `mysql-connector-java-8.0.33.jar`

## Step 9: Test Configuration

### 9.1 Build Project
1. **Project → Clean...**
2. Select your project
3. Click **OK**

### 9.2 Deploy to Server
1. Right-click on project → **Run As → Run on Server**
2. Choose your Tomcat 10+ server
3. Click **Finish**

### 9.3 Verify Deployment
1. Check **Console** view for deployment messages
2. Check **Servers** view for deployment status
3. Open browser to `http://localhost:8080/elp`

## Step 10: Troubleshooting

### 10.1 Common Issues

#### Project Not Building
- **Solution**: Right-click project → **Maven → Update Project**
- **Check**: Java Build Path → Libraries → Maven Dependencies

#### Server Won't Start
- **Check**: Port 8080 is not in use
- **Verify**: Tomcat installation path is correct
- **Check**: Java version compatibility

#### Deployment Errors
- **Check**: Project Facets are correct
- **Verify**: Deployment Assembly mappings
- **Check**: Server logs in Console view

#### ClassNotFoundException
- **Solution**: Clean and rebuild project
- **Check**: Maven dependencies are resolved
- **Verify**: WEB-INF/lib contains required JARs

### 10.2 Useful Eclipse Views
- **Console**: Server and application logs
- **Problems**: Compilation and deployment errors
- **Servers**: Server status and deployment
- **Project Explorer**: Project structure and files

## Step 11: Development Workflow

### 11.1 Making Changes
1. Edit Java files in `src/main/java`
2. Edit web files in `web` directory
3. Save files (auto-compile enabled)
4. Changes are automatically deployed to server

### 11.2 Debugging
1. Set breakpoints in Java code
2. Right-click on project → **Debug As → Debug on Server**
3. Use **Debug** perspective for debugging

### 11.3 Hot Reload
- Java changes: Restart server or redeploy
- Web changes (HTML, CSS, JS): Refresh browser
- JSP changes: Auto-reload (if configured)

## Step 12: Performance Optimization

### 12.1 Eclipse Settings
1. **Window → Preferences → General → Workspace**
   - Uncheck **Build automatically** (for large projects)
   - Set **Save automatically** interval

2. **Window → Preferences → Java → Editor → Save Actions**
   - Enable **Perform the selected actions on save**

### 12.2 Maven Settings
1. **Window → Preferences → Maven**
   - Enable **Download repository index updates on startup**
   - Set **Global settings** if using custom Maven

## Support

If you encounter issues:
1. Check Eclipse error log: **Window → Show View → Error Log**
2. Verify all prerequisites are installed
3. Check project configuration matches this guide
4. Ensure Tomcat 10+ is properly configured

## Next Steps

After successful setup:
1. Test the application: `http://localhost:8080/elp`
2. Test signup functionality
3. Verify database connectivity
4. Start developing new features
