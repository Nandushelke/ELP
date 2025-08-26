package com.elp.dao;

import com.elp.model.Branch;
import com.elp.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BranchDAO {

  public List<Branch> getAllBranches() throws SQLException {
    List<Branch> branches = new ArrayList<>();
    String sql = "SELECT * FROM branches WHERE is_active = TRUE ORDER BY name ASC";
    try (Connection conn = DatabaseUtil.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {
      while (rs.next()) {
        branches.add(mapResultSetToBranch(rs));
      }
    }
    return branches;
  }

  public Optional<Branch> getBranchById(int id) throws SQLException {
    String sql = "SELECT * FROM branches WHERE id = ? AND is_active = TRUE";
    try (Connection conn = DatabaseUtil.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
      stmt.setInt(1, id);
      try (ResultSet rs = stmt.executeQuery()) {
        if (rs.next()) return Optional.of(mapResultSetToBranch(rs));
      }
    }
    return Optional.empty();
  }

  public Optional<Branch> getBranchByCode(String code) throws SQLException {
    String sql = "SELECT * FROM branches WHERE code = ? AND is_active = TRUE";
    try (Connection conn = DatabaseUtil.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
      stmt.setString(1, code);
      try (ResultSet rs = stmt.executeQuery()) {
        if (rs.next()) return Optional.of(mapResultSetToBranch(rs));
      }
    }
    return Optional.empty();
  }

  public boolean addBranch(Branch branch) throws SQLException {
    String sql = "INSERT INTO branches (name, code, description, icon, color, image, difficulty, duration, is_active) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
    try (Connection conn = DatabaseUtil.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
      stmt.setString(1, branch.getName());
      stmt.setString(2, branch.getCode());
      stmt.setString(3, branch.getDescription());
      stmt.setString(4, branch.getIcon());
      stmt.setString(5, branch.getColor());
      stmt.setString(6, branch.getImage());
      stmt.setString(7, branch.getDifficulty());
      stmt.setString(8, branch.getDuration());
      stmt.setBoolean(9, branch.isActive());
      return stmt.executeUpdate() > 0;
    }
  }

  public boolean updateBranch(Branch branch) throws SQLException {
    String sql = "UPDATE branches SET name=?, code=?, description=?, icon=?, color=?, image=?, difficulty=?, duration=?, updated_at=CURRENT_TIMESTAMP WHERE id=?";
    try (Connection conn = DatabaseUtil.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
      stmt.setString(1, branch.getName());
      stmt.setString(2, branch.getCode());
      stmt.setString(3, branch.getDescription());
      stmt.setString(4, branch.getIcon());
      stmt.setString(5, branch.getColor());
      stmt.setString(6, branch.getImage());
      stmt.setString(7, branch.getDifficulty());
      stmt.setString(8, branch.getDuration());
      stmt.setInt(9, branch.getId());
      return stmt.executeUpdate() > 0;
    }
  }

  public boolean deleteBranch(int id) throws SQLException {
    String sql = "UPDATE branches SET is_active = FALSE, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
    try (Connection conn = DatabaseUtil.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
      stmt.setInt(1, id);
      return stmt.executeUpdate() > 0;
    }
  }

  public Optional<Branch> getBranchWithCourseCount(int id) throws SQLException {
    String sql = "SELECT b.*, COUNT(c.id) as course_count FROM branches b " +
      "LEFT JOIN courses c ON b.id = c.branch_id AND c.is_active = TRUE " +
      "WHERE b.id = ? AND b.is_active = TRUE GROUP BY b.id";
    try (Connection conn = DatabaseUtil.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
      stmt.setInt(1, id);
      try (ResultSet rs = stmt.executeQuery()) {
        if (rs.next()) {
          Branch branch = mapResultSetToBranch(rs);
          branch.setCourseCount(rs.getInt("course_count"));
          return Optional.of(branch);
        }
      }
    }
    return Optional.empty();
  }

  public List<Branch> getPopularBranches(int limit) throws SQLException {
    List<Branch> branches = new ArrayList<>();
    String sql = "SELECT b.*, COUNT(c.id) as course_count FROM branches b " +
      "LEFT JOIN courses c ON b.id = c.branch_id AND c.is_active = TRUE " +
      "WHERE b.is_active = TRUE GROUP BY b.id ORDER BY course_count DESC LIMIT ?";
    try (Connection conn = DatabaseUtil.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
      stmt.setInt(1, limit);
      try (ResultSet rs = stmt.executeQuery()) {
        while (rs.next()) {
          Branch branch = mapResultSetToBranch(rs);
          branch.setCourseCount(rs.getInt("course_count"));
          branches.add(branch);
        }
      }
    }
    return branches;
  }

  public List<Branch> searchBranches(String searchTerm) throws SQLException {
    List<Branch> branches = new ArrayList<>();
    String sql = "SELECT * FROM branches WHERE is_active = TRUE AND (name LIKE ? OR description LIKE ?) ORDER BY name ASC";
    try (Connection conn = DatabaseUtil.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
      String like = "%" + searchTerm + "%";
      stmt.setString(1, like);
      stmt.setString(2, like);
      try (ResultSet rs = stmt.executeQuery()) {
        while (rs.next()) {
          branches.add(mapResultSetToBranch(rs));
        }
      }
    }
    return branches;
  }

  private Branch mapResultSetToBranch(ResultSet rs) throws SQLException {
    Branch branch = new Branch();
    branch.setId(rs.getInt("id"));
    branch.setName(rs.getString("name"));
    branch.setCode(rs.getString("code"));
    branch.setDescription(rs.getString("description"));
    branch.setIcon(rs.getString("icon"));
    branch.setColor(rs.getString("color"));
    branch.setImage(rs.getString("image"));
    branch.setDifficulty(rs.getString("difficulty"));
    branch.setDuration(rs.getString("duration"));
    branch.setActive(rs.getBoolean("is_active"));
    Timestamp cAt = rs.getTimestamp("created_at");
    if (cAt != null) branch.setCreatedAt(cAt.toLocalDateTime());
    Timestamp uAt = rs.getTimestamp("updated_at");
    if (uAt != null) branch.setUpdatedAt(uAt.toLocalDateTime());
    return branch;
  }
}
