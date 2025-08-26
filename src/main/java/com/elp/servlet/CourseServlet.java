package com.elp.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import com.elp.dao.CourseDAO;
import com.elp.model.Course;
import com.elp.util.DatabaseUtil;
import com.elp.util.GsonUtil;
import com.google.gson.Gson;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Servlet for handling course-related HTTP requests
 */
public class CourseServlet extends HttpServlet {
    private CourseDAO courseDAO;
    private Gson gson;

    @Override
    public void init() throws ServletException {
        courseDAO = new CourseDAO();
        gson = GsonUtil.getGson();

        // Initialize database schema if needed
        try {
            DatabaseUtil.initializeDatabase();
        } catch (Exception e) {
            System.err.println("Warning: Could not initialize database: " + e.getMessage());
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String pathInfo = request.getPathInfo();
        PrintWriter out = response.getWriter();

        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                // Get all courses
                List<Course> courses = courseDAO.getAllCourses();
                out.println(gson.toJson(courses));

            } else if (pathInfo.equals("/featured")) {
                // Get featured courses
                String limitParam = request.getParameter("limit");
                int limit = limitParam != null ? Integer.parseInt(limitParam) : 6;
                List<Course> featuredCourses = courseDAO.getFeaturedCourses(limit);
                out.println(gson.toJson(featuredCourses));

            } else if (pathInfo.equals("/search")) {
                // Search courses
                String searchTerm = request.getParameter("q");
                if (searchTerm != null && !searchTerm.trim().isEmpty()) {
                    List<Course> searchResults = courseDAO.searchCourses(searchTerm.trim());
                    out.println(gson.toJson(searchResults));
                } else {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    out.println(gson.toJson("Search term is required"));
                }

            } else if (pathInfo.startsWith("/branch/")) {
                // Get courses by branch
                String branchCode = pathInfo.substring(8); // Remove "/branch/" prefix
                List<Course> branchCourses = courseDAO.getCoursesByBranch(branchCode);
                out.println(gson.toJson(branchCourses));

            } else if (pathInfo.matches("/\\d+")) {
                // Get course by ID
                int courseId = Integer.parseInt(pathInfo.substring(1));
                Optional<Course> course = courseDAO.getCourseById(courseId);

                if (course.isPresent()) {
                    out.println(gson.toJson(course.get()));
                    // Increment view count
                    courseDAO.incrementViews(courseId);
                } else {
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.println(gson.toJson("Course not found"));
                }

            } else if (pathInfo.startsWith("/video/")) {
                // Get course by video ID
                String videoId = pathInfo.substring(7); // Remove "/video/" prefix
                Optional<Course> course = courseDAO.getCourseByVideoId(videoId);

                if (course.isPresent()) {
                    out.println(gson.toJson(course.get()));
                } else {
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.println(gson.toJson("Course not found"));
                }

            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.println(gson.toJson("Endpoint not found"));
            }

        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println(gson.toJson("Database error: " + e.getMessage()));
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.println(gson.toJson("Invalid ID format"));
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println(gson.toJson("Server error: " + e.getMessage()));
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        try {
            // Parse JSON request body
            Course course = gson.fromJson(request.getReader(), Course.class);

            if (course == null || course.getTitle() == null || course.getVideoId() == null) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.println(gson.toJson("Title and video ID are required"));
                return;
            }

            boolean success = courseDAO.addCourse(course);

            if (success) {
                response.setStatus(HttpServletResponse.SC_CREATED);
                out.println(gson.toJson("Course created successfully"));
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.println(gson.toJson("Failed to create course"));
            }

        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println(gson.toJson("Database error: " + e.getMessage()));
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.println(gson.toJson("Invalid request format: " + e.getMessage()));
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        try {
            String pathInfo = request.getPathInfo();

            if (pathInfo == null || !pathInfo.matches("/\\d+")) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.println(gson.toJson("Course ID is required"));
                return;
            }

            int courseId = Integer.parseInt(pathInfo.substring(1));

            // Parse JSON request body
            Course course = gson.fromJson(request.getReader(), Course.class);
            course.setId(courseId);

            boolean success = courseDAO.updateCourse(course);

            if (success) {
                out.println(gson.toJson("Course updated successfully"));
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.println(gson.toJson("Course not found or update failed"));
            }

        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println(gson.toJson("Database error: " + e.getMessage()));
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.println(gson.toJson("Invalid ID format"));
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.println(gson.toJson("Invalid request format: " + e.getMessage()));
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        try {
            String pathInfo = request.getPathInfo();

            if (pathInfo == null || !pathInfo.matches("/\\d+")) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.println(gson.toJson("Course ID is required"));
                return;
            }

            int courseId = Integer.parseInt(pathInfo.substring(1));
            boolean success = courseDAO.deleteCourse(courseId);

            if (success) {
                out.println(gson.toJson("Course deleted successfully"));
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.println(gson.toJson("Course not found or delete failed"));
            }

        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println(gson.toJson("Database error: " + e.getMessage()));
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.println(gson.toJson("Invalid ID format"));
        }
    }
}
