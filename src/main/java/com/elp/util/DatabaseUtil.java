package com.elp.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class DatabaseUtil {
  private static final String CONFIG_FILE = "database.properties";
  private static Properties properties;

  static { loadProperties(); }

  private static void loadProperties() {
    properties = new Properties();
    try (InputStream input = DatabaseUtil.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
      if (input != null) {
        properties.load(input);
      } else {
        setDefaultProperties();
      }
    } catch (IOException e) {
      System.err.println("Error loading database properties: " + e.getMessage());
      setDefaultProperties();
    }
  }

  private static void setDefaultProperties() {
    properties.setProperty("db.url", "jdbc:mysql://localhost:3306/elp_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true");
    properties.setProperty("db.user", "root");
    properties.setProperty("db.password", "root");
    properties.setProperty("db.driver", "com.mysql.cj.jdbc.Driver");
  }

  public static Connection getConnection() throws SQLException {
    try {
      Class.forName(properties.getProperty("db.driver"));
      return DriverManager.getConnection(
        properties.getProperty("db.url"),
        properties.getProperty("db.user"),
        properties.getProperty("db.password")
      );
    } catch (ClassNotFoundException e) {
      throw new SQLException("Database driver not found: " + e.getMessage());
    }
  }

  public static void initializeDatabase() {
    String createBranchesTable =
      "CREATE TABLE IF NOT EXISTS branches (" +
      "id INT AUTO_INCREMENT PRIMARY KEY," +
      "name VARCHAR(100) NOT NULL," +
      "code VARCHAR(10) UNIQUE NOT NULL," +
      "description TEXT," +
      "course_count INT DEFAULT 0," +
      "is_active BOOLEAN DEFAULT TRUE," +
      "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
      "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP" +
      ")";

    String createCoursesTable =
      "CREATE TABLE IF NOT EXISTS courses (" +
      "id INT AUTO_INCREMENT PRIMARY KEY," +
      "title VARCHAR(255) NOT NULL," +
      "description TEXT," +
      "instructor VARCHAR(100)," +
      "video_id VARCHAR(64)," +
      "thumbnail VARCHAR(255)," +
      "duration VARCHAR(20)," +
      "views INT DEFAULT 0," +                    /* fixed: INT */
      "branch_id INT NULL," +
      "branch_code VARCHAR(10)," +                /* added: to match DAO code */
      "playlist_id VARCHAR(100)," +
      "difficulty ENUM('Beginner','Intermediate','Advanced') DEFAULT 'Beginner'," +
      "language VARCHAR(50) DEFAULT 'English'," +
      "tags TEXT," +
      "is_active BOOLEAN DEFAULT TRUE," +
      "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
      "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP," +
      "FOREIGN KEY (branch_id) REFERENCES branches(id) ON DELETE SET NULL" +
      ")";

    String createUsersTable =
      "CREATE TABLE IF NOT EXISTS users (" +
      "id INT AUTO_INCREMENT PRIMARY KEY," +
      "first_name VARCHAR(50) NOT NULL," +
      "last_name VARCHAR(50) NOT NULL," +
      "mobile_number VARCHAR(15) UNIQUE NOT NULL," +
      "email VARCHAR(100) UNIQUE NOT NULL," +
      "password VARCHAR(255) NOT NULL," +
      "address TEXT," +
      "security_question VARCHAR(255) NOT NULL," +
      "security_answer VARCHAR(255) NOT NULL," +
      "user_type ENUM('student','instructor','admin') DEFAULT 'student'," +
      "branch VARCHAR(50)," +
      "bio TEXT," +
      "profile_picture VARCHAR(255)," +
      "is_active BOOLEAN DEFAULT TRUE," +
      "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
      "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP" +
      ")";

    String createUserSessionsTable =
      "CREATE TABLE IF NOT EXISTS user_sessions (" +
      "id INT AUTO_INCREMENT PRIMARY KEY," +
      "user_id INT NOT NULL," +
      "session_id VARCHAR(255) UNIQUE NOT NULL," +
      "login_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
      "last_activity TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP," +
      "is_active BOOLEAN DEFAULT TRUE," +
      "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE" +
      ")";

    try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
      stmt.execute(createBranchesTable);
      stmt.execute(createUsersTable);
      stmt.execute(createCoursesTable);
      stmt.execute(createUserSessionsTable);
      insertDefaultBranches(stmt);
    } catch (SQLException e) {
      e.printStackTrace();
    }
  }

  private static void insertDefaultBranches(Statement stmt) throws SQLException {
    String insertBranches =
      "INSERT IGNORE INTO branches (name, code, description) VALUES " +
      "('Computer Science Engineering','CSE','Computer Science and Engineering with focus on software development, algorithms, and computer systems')," +
      "('Mechanical Engineering','MECH','Mechanical Engineering covering design, manufacturing, and mechanical systems')," +
      "('Electrical Engineering','EEE','Electrical Engineering including power systems, electronics, and control systems')," +
      "('Civil Engineering','CIVIL','Civil Engineering covering structures, transportation, and environmental systems')," +
      "('Chemical Engineering','CHEM','Chemical Engineering with focus on processes, reactions, and materials')," +
      "('Biomedical Engineering','BME','Biomedical Engineering combining engineering principles with medical applications')";
    stmt.execute(insertBranches);
  }

  public static String getDatabaseUrl() { return properties.getProperty("db.url"); }
  public static String getDatabaseUser() { return properties.getProperty("db.user"); }
}
