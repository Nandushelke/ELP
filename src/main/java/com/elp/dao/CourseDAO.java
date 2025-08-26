package com.elp.dao;

import com.elp.model.Course;
import com.elp.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CourseDAO {

  public List<Course> getAllCourses() throws SQLException {
    List<Course> courses = new ArrayList<>();
    String sql = "SELECT * FROM courses WHERE is_active = TRUE ORDER BY created_at DESC";
    try (Connection conn = DatabaseUtil.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {
      while (rs.next()) {
        courses.add(mapResultSetToCourse(rs));
      }
    }
    return courses;
  }

  public List<Course> getCoursesByBranch(String branchCode) throws SQLException {
    List<Course> courses = new ArrayList<>();
    String sql = "SELECT * FROM courses WHERE branch_code = ? AND is_active = TRUE ORDER BY created_at DESC";
    try (Connection conn = DatabaseUtil.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
      stmt.setString(1, branchCode);
      try (ResultSet rs = stmt.executeQuery()) {
        while (rs.next()) {
          courses.add(mapResultSetToCourse(rs));
        }
      }
    }
    return courses;
  }

  public List<Course> getCoursesByBranchCode(String branchCode) throws SQLException {
    return getCoursesByBranch(branchCode);
  }

  public Optional<Course> getCourseById(int id) throws SQLException {
    String sql = "SELECT * FROM courses WHERE id = ? AND is_active = TRUE";
    try (Connection conn = DatabaseUtil.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
      stmt.setInt(1, id);
      try (ResultSet rs = stmt.executeQuery()) {
        if (rs.next()) {
          return Optional.of(mapResultSetToCourse(rs));
        }
      }
    }
    return Optional.empty();
  }

  public Optional<Course> getCourseByVideoId(String videoId) throws SQLException {
    String sql = "SELECT * FROM courses WHERE video_id = ? AND is_active = TRUE";
    try (Connection conn = DatabaseUtil.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
      stmt.setString(1, videoId);
      try (ResultSet rs = stmt.executeQuery()) {
        if (rs.next()) {
          return Optional.of(mapResultSetToCourse(rs));
        }
      }
    }
    return Optional.empty();
  }

  public List<Course> searchCourses(String searchTerm) throws SQLException {
    List<Course> courses = new ArrayList<>();
    String sql = "SELECT * FROM courses WHERE (title LIKE ? OR description LIKE ?) AND is_active = TRUE ORDER BY created_at DESC";
    try (Connection conn = DatabaseUtil.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
      String like = "%" + searchTerm + "%";
      stmt.setString(1, like);
      stmt.setString(2, like);
      try (ResultSet rs = stmt.executeQuery()) {
        while (rs.next()) {
          courses.add(mapResultSetToCourse(rs));
        }
      }
    }
    return courses;
  }

  public List<Course> getFeaturedCourses(int limit) throws SQLException {
    List<Course> courses = new ArrayList<>();
    String sql = "SELECT * FROM courses WHERE is_active = TRUE ORDER BY views DESC LIMIT ?";
    try (Connection conn = DatabaseUtil.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
      stmt.setInt(1, limit);
      try (ResultSet rs = stmt.executeQuery()) {
        while (rs.next()) {
          courses.add(mapResultSetToCourse(rs));
        }
      }
    }
    return courses;
  }

  public boolean addCourse(Course course) throws SQLException {
    String sql =
      "INSERT INTO courses (title, description, instructor, video_id, thumbnail, duration, branch_code, playlist_id, difficulty, language, tags) " +
      "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    try (Connection conn = DatabaseUtil.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
      stmt.setString(1, course.getTitle());
      stmt.setString(2, course.getDescription());
      stmt.setString(3, course.getInstructor());
      stmt.setString(4, course.getVideoId());
      stmt.setString(5, course.getThumbnail());
      stmt.setString(6, course.getDuration());
      stmt.setString(7, course.getBranch());
      stmt.setString(8, course.getPlaylistId());
      stmt.setString(9, course.getDifficulty());
      stmt.setString(10, course.getLanguage());
      stmt.setString(11, course.getTags() != null ? course.getTags().toString() : "[]");
      return stmt.executeUpdate() > 0;
    }
  }

  public boolean updateCourse(Course course) throws SQLException {
    String sql =
      "UPDATE courses SET title = ?, description = ?, instructor = ?, thumbnail = ?, duration = ?, branch_code = ?, " +
      "playlist_id = ?, difficulty = ?, language = ?, tags = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
    try (Connection conn = DatabaseUtil.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
      stmt.setString(1, course.getTitle());
      stmt.setString(2, course.getDescription());
      stmt.setString(3, course.getInstructor());
      stmt.setString(4, course.getThumbnail());
      stmt.setString(5, course.getDuration());
      stmt.setString(6, course.getBranch());
      stmt.setString(7, course.getPlaylistId());
      stmt.setString(8, course.getDifficulty());
      stmt.setString(9, course.getLanguage());
      stmt.setString(10, course.getTags() != null ? course.getTags().toString() : "[]");
      stmt.setInt(11, course.getId());
      return stmt.executeUpdate() > 0;
    }
  }

  public boolean deleteCourse(int id) throws SQLException {
    String sql = "UPDATE courses SET is_active = FALSE WHERE id = ?";
    try (Connection conn = DatabaseUtil.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
      stmt.setInt(1, id);
      return stmt.executeUpdate() > 0;
    }
  }

  public boolean incrementViews(int courseId) throws SQLException {
    String sql = "UPDATE courses SET views = views + 1 WHERE id = ?";
    try (Connection conn = DatabaseUtil.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
      stmt.setInt(1, courseId);
      return stmt.executeUpdate() > 0;
    }
  }

  private Course mapResultSetToCourse(ResultSet rs) throws SQLException {
    Course course = new Course();
    course.setId(rs.getInt("id"));
    course.setTitle(rs.getString("title"));
    course.setDescription(rs.getString("description"));
    course.setInstructor(rs.getString("instructor"));
    course.setVideoId(rs.getString("video_id"));
    course.setThumbnail(rs.getString("thumbnail"));
    course.setDuration(rs.getString("duration"));
    course.setViews(rs.getInt("views"));
    course.setBranch(rs.getString("branch_code"));
    course.setPlaylistId(rs.getString("playlist_id"));
    course.setActive(rs.getBoolean("is_active"));
    course.setDifficulty(rs.getString("difficulty"));
    course.setLanguage(rs.getString("language"));

    String tagsStr = rs.getString("tags");
    if (tagsStr != null && !tagsStr.isEmpty()) {
      tagsStr = tagsStr.replaceAll("[\\[\\]\"]", "");
      if (!tagsStr.isEmpty()) {
        String[] tags = tagsStr.split(",");
        for (String tag : tags) {
          course.addTag(tag.trim());
        }
      }
    }
    Timestamp cAt = rs.getTimestamp("created_at");
    if (cAt != null) course.setCreatedAt(cAt.toLocalDateTime());
    Timestamp uAt = rs.getTimestamp("updated_at");
    if (uAt != null) course.setUpdatedAt(uAt.toLocalDateTime());
    return course;
  }
}
