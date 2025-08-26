package com.elp.dao;

import com.elp.model.User;
import com.elp.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserDAO {

  public Optional<User> authenticateUser(String identifier, String password) throws SQLException {
    String sql = "SELECT * FROM users WHERE (email = ? OR mobile_number = ?) AND password = ? AND is_active = TRUE";
    try (Connection conn = DatabaseUtil.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
      stmt.setString(1, identifier);
      stmt.setString(2, identifier);
      stmt.setString(3, password);
      try (ResultSet rs = stmt.executeQuery()) {
        if (rs.next()) {
          return Optional.of(mapResultSetToUser(rs));
        }
      }
    }
    return Optional.empty();
  }

  public Optional<User> getUserById(int id) throws SQLException {
    String sql = "SELECT * FROM users WHERE id = ? AND is_active = TRUE";
    try (Connection conn = DatabaseUtil.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
      stmt.setInt(1, id);
      try (ResultSet rs = stmt.executeQuery()) {
        if (rs.next()) return Optional.of(mapResultSetToUser(rs));
      }
    }
    return Optional.empty();
  }

  public Optional<User> getUserByEmail(String email) throws SQLException {
    String sql = "SELECT * FROM users WHERE email = ? AND is_active = TRUE";
    try (Connection conn = DatabaseUtil.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
      stmt.setString(1, email);
      try (ResultSet rs = stmt.executeQuery()) {
        if (rs.next()) return Optional.of(mapResultSetToUser(rs));
      }
    }
    return Optional.empty();
  }

  public boolean emailExists(String email) throws SQLException {
    String sql = "SELECT COUNT(*) FROM users WHERE email = ? AND is_active = TRUE";
    try (Connection conn = DatabaseUtil.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
      stmt.setString(1, email);
      try (ResultSet rs = stmt.executeQuery()) {
        if (rs.next()) return rs.getInt(1) > 0;
      }
    }
    return false;
  }

  public boolean mobileExists(String mobileNumber) throws SQLException {
    String sql = "SELECT COUNT(*) FROM users WHERE mobile_number = ? AND is_active = TRUE";
    try (Connection conn = DatabaseUtil.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
      stmt.setString(1, mobileNumber);
      try (ResultSet rs = stmt.executeQuery()) {
        if (rs.next()) return rs.getInt(1) > 0;
      }
    }
    return false;
  }

  public boolean addUser(User user) throws SQLException {
    String sql = "INSERT INTO users (first_name,last_name,mobile_number,email,password,address,security_question,security_answer,user_type,branch) VALUES (?,?,?,?,?,?,?,?,?,?)";
    try (Connection conn = DatabaseUtil.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
      stmt.setString(1, user.getFirstName());
      stmt.setString(2, user.getLastName());
      stmt.setString(3, user.getMobileNumber());
      stmt.setString(4, user.getEmail());
      stmt.setString(5, user.getPassword());
      stmt.setString(6, user.getAddress());
      stmt.setString(7, user.getSecurityQuestion());
      stmt.setString(8, user.getSecurityAnswer());
      stmt.setString(9, user.getUserType());
      stmt.setString(10, user.getBranch());
      return stmt.executeUpdate() > 0;
    }
  }

  public boolean updateUser(User user) throws SQLException {
    String sql = "UPDATE users SET first_name=?, last_name=?, mobile_number=?, email=?, address=?, user_type=?, branch=?, updated_at=CURRENT_TIMESTAMP WHERE id=?";
    try (Connection conn = DatabaseUtil.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
      stmt.setString(1, user.getFirstName());
      stmt.setString(2, user.getLastName());
      stmt.setString(3, user.getMobileNumber());
      stmt.setString(4, user.getEmail());
      stmt.setString(5, user.getAddress());
      stmt.setString(6, user.getUserType());
      stmt.setString(7, user.getBranch());
      stmt.setInt(8, user.getId());
      return stmt.executeUpdate() > 0;
    }
  }

  public boolean updatePassword(int userId, String newPassword) throws SQLException {
    String sql = "UPDATE users SET password = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
    try (Connection conn = DatabaseUtil.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
      stmt.setString(1, newPassword);
      stmt.setInt(2, userId);
      return stmt.executeUpdate() > 0;
    }
  }

  public Optional<User> getUserForPasswordReset(String email) throws SQLException {
    String sql = "SELECT * FROM users WHERE email = ? AND is_active = TRUE";
    try (Connection conn = DatabaseUtil.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
      stmt.setString(1, email);
      try (ResultSet rs = stmt.executeQuery()) {
        if (rs.next()) return Optional.of(mapResultSetToUser(rs));
      }
    }
    return Optional.empty();
  }

  public boolean verifySecurityAnswer(String email, String securityAnswer) throws SQLException {
    String sql = "SELECT COUNT(*) FROM users WHERE email = ? AND security_answer = ? AND is_active = TRUE";
    try (Connection conn = DatabaseUtil.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
      stmt.setString(1, email);
      stmt.setString(2, securityAnswer);
      try (ResultSet rs = stmt.executeQuery()) {
        if (rs.next()) return rs.getInt(1) > 0;
      }
    }
    return false;
  }

  public List<User> getAllUsers() throws SQLException {
    List<User> users = new ArrayList<>();
    String sql = "SELECT * FROM users WHERE is_active = TRUE ORDER BY created_at DESC";
    try (Connection conn = DatabaseUtil.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {
      while (rs.next()) {
        users.add(mapResultSetToUser(rs));
      }
    }
    return users;
  }

  public boolean deleteUser(int id) throws SQLException {
    String sql = "UPDATE users SET is_active = FALSE WHERE id = ?";
    try (Connection conn = DatabaseUtil.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
      stmt.setInt(1, id);
      return stmt.executeUpdate() > 0;
    }
  }

  public boolean updateProfilePicture(int userId, String profilePictureUrl) throws SQLException {
    String sql = "UPDATE users SET profile_picture = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
    try (Connection conn = DatabaseUtil.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
      stmt.setString(1, profilePictureUrl);
      stmt.setInt(2, userId);
      return stmt.executeUpdate() > 0;
    }
  }

  private User mapResultSetToUser(ResultSet rs) throws SQLException {
    User user = new User();
    user.setId(rs.getInt("id"));
    user.setFirstName(rs.getString("first_name"));
    user.setLastName(rs.getString("last_name"));
    user.setMobileNumber(rs.getString("mobile_number"));
    user.setEmail(rs.getString("email"));
    user.setPassword(rs.getString("password"));
    user.setAddress(rs.getString("address"));
    user.setSecurityQuestion(rs.getString("security_question"));
    user.setSecurityAnswer(rs.getString("security_answer"));
    user.setUserType(rs.getString("user_type"));
    user.setBranch(rs.getString("branch"));
    user.setProfilePicture(rs.getString("profile_picture"));
    user.setActive(rs.getBoolean("is_active"));
    Timestamp createdAt = rs.getTimestamp("created_at");
    if (createdAt != null) user.setCreatedAt(createdAt.toLocalDateTime());
    Timestamp updatedAt = rs.getTimestamp("updated_at");
    if (updatedAt != null) user.setUpdatedAt(updatedAt.toLocalDateTime());
    return user;
  }
}
