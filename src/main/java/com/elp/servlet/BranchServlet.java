package com.elp.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import com.elp.dao.BranchDAO;
import com.elp.model.Branch;
import com.elp.util.DatabaseUtil;
import com.elp.util.GsonUtil;
import com.google.gson.Gson;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Servlet for handling branch-related operations
 */
public class BranchServlet extends HttpServlet {
    private BranchDAO branchDAO;
    private Gson gson;

    @Override
    public void init() throws ServletException {
        branchDAO = new BranchDAO();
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
        PrintWriter out = response.getWriter();
        String pathInfo = request.getPathInfo();

        try {
            if (pathInfo == null || pathInfo.equals("/")) {
                List<Branch> branches = branchDAO.getAllBranches();
                out.println(gson.toJson(branches));
            } else {
                String branchId = pathInfo.substring(1);
                try {
                    int id = Integer.parseInt(branchId);
                    Optional<Branch> branchOpt = branchDAO.getBranchById(id);
                    if (branchOpt.isPresent()) {
                        out.println(gson.toJson(branchOpt.get()));
                    } else {
                        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                        out.println(gson.toJson("Branch not found"));
                    }
                } catch (NumberFormatException e) {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    out.println(gson.toJson("Invalid branch ID"));
                }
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
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        try {
            Branch branch = gson.fromJson(request.getReader(), Branch.class);
            if (branch.getName() == null || branch.getCode() == null) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.println(gson.toJson("Branch name and code are required"));
                return;
            }

            boolean success = branchDAO.addBranch(branch);
            if (success) {
                response.setStatus(HttpServletResponse.SC_CREATED);
                out.println(gson.toJson("Branch added successfully"));
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                out.println(gson.toJson("Failed to add branch"));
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

        if (pathInfo == null || pathInfo.equals("/")) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.println(gson.toJson("Branch ID is required"));
            return;
        }

        String branchId = pathInfo.substring(1);
        try {
            int id = Integer.parseInt(branchId);
            Branch branch = gson.fromJson(request.getReader(), Branch.class);
            branch.setId(id);

            boolean success = branchDAO.updateBranch(branch);
            if (success) {
                out.println(gson.toJson("Branch updated successfully"));
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.println(gson.toJson("Branch not found"));
            }
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.println(gson.toJson("Invalid branch ID"));
        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println(gson.toJson("Database error: " + e.getMessage()));
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println(gson.toJson("Server error: " + e.getMessage()));
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        String pathInfo = request.getPathInfo();

        if (pathInfo == null || pathInfo.equals("/")) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.println(gson.toJson("Branch ID is required"));
            return;
        }

        String branchId = pathInfo.substring(1);
        try {
            int id = Integer.parseInt(branchId);
            boolean success = branchDAO.deleteBranch(id);
            if (success) {
                out.println(gson.toJson("Branch deleted successfully"));
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                out.println(gson.toJson("Branch not found"));
            }
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.println(gson.toJson("Invalid branch ID"));
        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println(gson.toJson("Database error: " + e.getMessage()));
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.println(gson.toJson("Server error: " + e.getMessage()));
        }
    }
}
