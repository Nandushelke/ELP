package com.elp.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.elp.dao.UserDAO;
import com.elp.model.User;
import com.elp.util.DatabaseUtil;
import com.elp.util.GsonUtil;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Servlet for handling user authentication operations
 */
public class AuthServlet extends HttpServlet {

    private UserDAO userDAO;
    private Gson gson;

    @Override
    public void init() throws ServletException {
        userDAO = new UserDAO();
        gson = GsonUtil.getGson();

        try {
            DatabaseUtil.initializeDatabase();
        } catch (Exception e) {
            System.err.println("Warning: Could not initialize database: " + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        String pathInfo = request.getPathInfo();

        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.println(gson.toJson("Invalid endpoint"));
                return;
            }

            switch (pathInfo) {
                case "/login":
                    handleLogin(request, response, out);
                    break;
                case "/signup":
                    handleSignup(request, response, out);
                    break;
                case "/forgot-password":
                    handleForgotPassword(request, response, out);
                    break;
                case "/reset-password":
                    handleResetPassword(request, response, out);
                    break;
                case "/logout":
                    handleLogout(request, response, out);
                    break;
                case "/test-db":
                    handleTestDatabase(request, response, out);
                    break;
                case "/list-users":
                    handleListUsers(request, response, out);
                    break;
                case "/upload-profile-picture":
                    handleUploadProfilePicture(request, response, out);
                    break;
                default:
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.println(gson.toJson("Endpoint not found"));
            }

        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println(gson.toJson("Database error: " + e.getMessage()));
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println(gson.toJson("Server error: " + e.getMessage()));
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        String pathInfo = request.getPathInfo();

        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.println(gson.toJson("Invalid endpoint"));
                return;
            }

            switch (pathInfo) {
                case "/profile":
                    handleGetProfile(request, response, out);
                    break;
                case "/check-auth":
                    handleCheckAuth(request, response, out);
                    break;
                case "/refresh-session":
                    handleRefreshSession(request, response, out);
                    break;
                default:
                    response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.println(gson.toJson("Endpoint not found"));
            }

        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println(gson.toJson("Database error: " + e.getMessage()));
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println(gson.toJson("Server error: " + e.getMessage()));
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        String pathInfo = request.getPathInfo();

        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.println(gson.toJson("Invalid endpoint"));
                return;
            }

            if ("/profile".equals(pathInfo)) {
                handleUpdateProfile(request, response, out);
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.println(gson.toJson("Endpoint not found"));
            }

        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println(gson.toJson("Database error: " + e.getMessage()));
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println(gson.toJson("Server error: " + e.getMessage()));
        }
    }

    /* -------------------- AUTHENTICATION HANDLERS -------------------- */

    private void handleLogin(HttpServletRequest request, HttpServletResponse response, PrintWriter out)
            throws SQLException, IOException {

        try {
            String requestBody = getRequestBody(request);
            System.out.println("🔍 LOGIN DEBUG - Request body: " + requestBody);
            
            Map<String, String> loginData = gson.fromJson(requestBody, new TypeToken<Map<String, String>>() {}.getType());
            System.out.println("🔍 LOGIN DEBUG - Parsed data: " + loginData);

            String identifier = loginData.get("identifier");
            String password = loginData.get("password");

            if (identifier == null || password == null) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.println(gson.toJson("Email/Mobile and password are required"));
                return;
            }

            System.out.println("🔍 LOGIN DEBUG - Attempting authentication for: " + identifier);
            java.util.Optional<User> userOpt = userDAO.authenticateUser(identifier, password);

            if (userOpt.isPresent()) {
                User user = userOpt.get();
                System.out.println("🔍 LOGIN DEBUG - User authenticated successfully: " + user.getEmail());
                
                HttpSession session = request.getSession(true);
                session.setMaxInactiveInterval(1800);
                session.setAttribute("userId", user.getId());
                session.setAttribute("user", user);
                session.setAttribute("loginTime", System.currentTimeMillis());
                session.setAttribute("lastActivity", System.currentTimeMillis());

                response.setHeader("Set-Cookie", "JSESSIONID=" + session.getId() + "; HttpOnly; Secure; SameSite=Strict");

                Map<String, Object> userData = new HashMap<>();
                userData.put("id", user.getId());
                userData.put("firstName", user.getFirstName());
                userData.put("lastName", user.getLastName());
                userData.put("email", user.getEmail());
                userData.put("mobileNumber", user.getMobileNumber());
                userData.put("userType", user.getUserType());
                userData.put("branch", user.getBranch());
                userData.put("sessionId", session.getId());
                userData.put("sessionTimeout", 1800);
                userData.put("message", "Login successful");

                String responseJson = gson.toJson(userData);
                System.out.println("🔍 LOGIN DEBUG - Sending response: " + responseJson);
                out.println(responseJson);
            } else {
                System.out.println("🔍 LOGIN DEBUG - Authentication failed for: " + identifier);
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                out.println(gson.toJson("Invalid credentials"));
            }
            
        } catch (Exception e) {
            // Show the actual error details
            System.err.println("🔍 LOGIN DEBUG - EXCEPTION DETAILS:");
            System.err.println("Error message: " + e.getMessage());
            System.err.println("Error type: " + e.getClass().getName());
            e.printStackTrace();
            
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println(gson.toJson("Login error: " + e.getClass().getName() + " - " + e.getMessage()));
        }
    }

    private void handleSignup(HttpServletRequest request, HttpServletResponse response, PrintWriter out)
            throws SQLException, IOException {

        try {
            String requestBody = getRequestBody(request);
            System.out.println("🔍 SIGNUP DEBUG - Request body: " + requestBody);
            
            User user = gson.fromJson(requestBody, User.class);
            System.out.println("🔍 SIGNUP DEBUG - Parsed user: " + user.getEmail());

            if (user.getFirstName() == null || user.getLastName() == null ||
                user.getEmail() == null || user.getPassword() == null ||
                user.getMobileNumber() == null || user.getSecurityQuestion() == null ||
                user.getSecurityAnswer() == null) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.println(gson.toJson("All fields are required"));
                return;
            }

            if (userDAO.emailExists(user.getEmail())) {
                response.setStatus(HttpServletResponse.SC_CONFLICT);
                out.println(gson.toJson("Email already exists"));
                return;
            }

            if (userDAO.mobileExists(user.getMobileNumber())) {
                response.setStatus(HttpServletResponse.SC_CONFLICT);
                out.println(gson.toJson("Mobile number already exists"));
                return;
            }

            System.out.println("🔍 SIGNUP DEBUG - Adding user to database...");
            boolean success = userDAO.addUser(user);
            
            if (success) {
                System.out.println("🔍 SIGNUP DEBUG - User added successfully");
                response.setStatus(HttpServletResponse.SC_CREATED);
                out.println(gson.toJson("User registered successfully"));
            } else {
                System.out.println("🔍 SIGNUP DEBUG - Failed to add user");
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.println(gson.toJson("Failed to register user"));
            }

        } catch (Exception e) {
            // Show the actual error details
            System.err.println("🔍 SIGNUP DEBUG - EXCEPTION DETAILS:");
            System.err.println("Error message: " + e.getMessage());
            System.err.println("Error type: " + e.getClass().getName());
            e.printStackTrace();
            
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println(gson.toJson("Signup error: " + e.getClass().getName() + " - " + e.getMessage()));
        }
    }

    private void handleForgotPassword(HttpServletRequest request, HttpServletResponse response, PrintWriter out)
            throws SQLException, IOException {
        Map<String, String> forgotData = gson.fromJson(request.getReader(), new TypeToken<Map<String, String>>(){}.getType());
        String email = forgotData.get("email");
        if (email == null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.println(gson.toJson("Email is required"));
            return;
        }

        java.util.Optional<User> userOpt = userDAO.getUserForPasswordReset(email);
        if (userOpt.isPresent()) {
            Map<String, String> data = new HashMap<>();
            data.put("securityQuestion", userOpt.get().getSecurityQuestion());
            data.put("message", "Security question retrieved");
            out.println(gson.toJson(data));
        } else {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            out.println(gson.toJson("User not found"));
        }
    }

    private void handleResetPassword(HttpServletRequest request, HttpServletResponse response, PrintWriter out)
            throws SQLException, IOException {

        Map<String, String> resetData = gson.fromJson(request.getReader(), new TypeToken<Map<String, String>>(){}.getType());
        String email = resetData.get("email");
        String securityAnswer = resetData.get("securityAnswer");
        String newPassword = resetData.get("newPassword");

        if (email == null || securityAnswer == null || newPassword == null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.println(gson.toJson("Email, security answer, and new password are required"));
            return;
        }

        if (userDAO.verifySecurityAnswer(email, securityAnswer)) {
            java.util.Optional<User> userOpt = userDAO.getUserForPasswordReset(email);
            if (userOpt.isPresent()) {
                boolean success = userDAO.updatePassword(userOpt.get().getId(), newPassword);
                if (success) {
                    out.println(gson.toJson("Password reset successfully"));
                } else {
                    response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    out.println(gson.toJson("Failed to reset password"));
                }
            }
        } else {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.println(gson.toJson("Incorrect security answer"));
        }
    }

    private void handleLogout(HttpServletRequest request, HttpServletResponse response, PrintWriter out) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
            response.setHeader("Set-Cookie", "JSESSIONID=; Max-Age=0; Expires=Thu, 01 Jan 1970 00:00:00 GMT");
        }
        out.println(gson.toJson("Logged out successfully"));
    }

    private void handleTestDatabase(HttpServletRequest request, HttpServletResponse response, PrintWriter out) {
        try {
            userDAO.getUserById(1);
            out.println(gson.toJson("Database connection successful"));
        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println(gson.toJson("Database connection error: " + e.getMessage()));
        }
    }
    
    private void handleListUsers(HttpServletRequest request, HttpServletResponse response, PrintWriter out) {
        try {
            List<User> users = userDAO.getAllUsers();
            Map<String, Object> result = new HashMap<>();
            result.put("count", users.size());
            result.put("users", users.stream().map(user -> {
                Map<String, Object> userInfo = new HashMap<>();
                userInfo.put("id", user.getId());
                userInfo.put("email", user.getEmail());
                userInfo.put("firstName", user.getFirstName());
                userInfo.put("lastName", user.getLastName());
                userInfo.put("isActive", user.isActive());
                userInfo.put("createdAt", user.getCreatedAt());
                return userInfo;
            }).collect(java.util.stream.Collectors.toList()));
            
            out.println(gson.toJson(result));
        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println(gson.toJson("Database error: " + e.getMessage()));
        }
    }

    private void handleGetProfile(HttpServletRequest request, HttpServletResponse response, PrintWriter out) throws SQLException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.println(gson.toJson("Not authenticated"));
            return;
        }

        session.setAttribute("lastActivity", System.currentTimeMillis());
        int userId = (Integer) session.getAttribute("userId");

        java.util.Optional<User> userOpt = userDAO.getUserById(userId);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            Map<String, Object> userData = new HashMap<>();
            userData.put("id", user.getId());
            userData.put("firstName", user.getFirstName());
            userData.put("lastName", user.getLastName());
            userData.put("email", user.getEmail());
            userData.put("mobileNumber", user.getMobileNumber());
            userData.put("address", user.getAddress());
            userData.put("userType", user.getUserType());
            userData.put("branch", user.getBranch());
            userData.put("profilePicture", user.getProfilePicture());
            userData.put("createdAt", user.getCreatedAt());
            out.println(gson.toJson(userData));
        } else {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            out.println(gson.toJson("User not found"));
        }
    }

    private void handleUpdateProfile(HttpServletRequest request, HttpServletResponse response, PrintWriter out)
            throws SQLException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.println(gson.toJson("Not authenticated"));
            return;
        }

        session.setAttribute("lastActivity", System.currentTimeMillis());
        int userId = (Integer) session.getAttribute("userId");

        User updatedUser = gson.fromJson(request.getReader(), User.class);
        updatedUser.setId(userId);

        boolean success = userDAO.updateUser(updatedUser);
        if (success) {
            java.util.Optional<User> userOpt = userDAO.getUserById(userId);
            userOpt.ifPresent(user -> session.setAttribute("user", user));
            out.println(gson.toJson("Profile updated successfully"));
        } else {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println(gson.toJson("Failed to update profile"));
        }
    }

    private void handleCheckAuth(HttpServletRequest request, HttpServletResponse response, PrintWriter out) {
        HttpSession session = request.getSession(false);
        Map<String, Object> authData = new HashMap<>();

        if (session != null && session.getAttribute("userId") != null) {
            long lastActivity = (Long) session.getAttribute("lastActivity");
            long currentTime = System.currentTimeMillis();
            long sessionTimeout = session.getMaxInactiveInterval() * 1000L;

            if (currentTime - lastActivity > sessionTimeout) {
                session.invalidate();
                authData.put("authenticated", false);
                authData.put("message", "Session expired");
            } else {
                session.setAttribute("lastActivity", currentTime);
                authData.put("authenticated", true);
                authData.put("userId", session.getAttribute("userId"));
                authData.put("sessionId", session.getId());
                authData.put("lastActivity", lastActivity);
                authData.put("sessionTimeout", session.getMaxInactiveInterval());
                authData.put("remainingTime", sessionTimeout - (currentTime - lastActivity));
            }
        } else {
            authData.put("authenticated", false);
            authData.put("message", "Not authenticated");
        }

        out.println(gson.toJson(authData));
    }

    private void handleRefreshSession(HttpServletRequest request, HttpServletResponse response, PrintWriter out) {
        HttpSession session = request.getSession(false);

        if (session != null && session.getAttribute("userId") != null) {
            long currentTime = System.currentTimeMillis();
            session.setAttribute("lastActivity", currentTime);
            session.setMaxInactiveInterval(1800);

            Map<String, Object> refreshData = new HashMap<>();
            refreshData.put("success", true);
            refreshData.put("message", "Session refreshed");
            refreshData.put("sessionId", session.getId());
            refreshData.put("lastActivity", currentTime);
            refreshData.put("sessionTimeout", session.getMaxInactiveInterval());

            out.println(gson.toJson(refreshData));
        } else {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.println(gson.toJson("Not authenticated"));
        }
    }

    private String getRequestBody(HttpServletRequest request) throws IOException {
        StringBuilder sb = new StringBuilder();
        String line;
        try (java.io.BufferedReader reader = request.getReader()) {
            while ((line = reader.readLine()) != null) {
				sb.append(line);
			}
        }
        return sb.toString();
    }

    private void handleUploadProfilePicture(HttpServletRequest request, HttpServletResponse response, PrintWriter out)
            throws SQLException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            out.println(gson.toJson("Not authenticated"));
            return;
        }

        session.setAttribute("lastActivity", System.currentTimeMillis());
        int userId = (Integer) session.getAttribute("userId");

        try {
            // For now, we'll simulate file upload by generating a placeholder URL
            // In a real implementation, you would handle multipart form data
            String profilePictureUrl = "https://via.placeholder.com/150x150/007bff/ffffff?text=U&t=" + System.currentTimeMillis();
            
            // Update user's profile picture in database
            boolean success = userDAO.updateProfilePicture(userId, profilePictureUrl);
            
            if (success) {
                Map<String, Object> result = new HashMap<>();
                result.put("success", true);
                result.put("message", "Profile picture updated successfully");
                result.put("profilePictureUrl", profilePictureUrl);
                out.println(gson.toJson(result));
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.println(gson.toJson("Failed to update profile picture"));
            }
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println(gson.toJson("Error uploading profile picture: " + e.getMessage()));
        }
    }
}
