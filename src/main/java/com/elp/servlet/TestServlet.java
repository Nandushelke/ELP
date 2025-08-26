package com.elp.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.elp.util.DatabaseUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class TestServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        out.println("<html><head><title>Database Test</title></head><body>");
        out.println("<h1>Database Connection Test</h1>");

        try {
            // Test database connection
            out.println("<h2>Testing Database Connection...</h2>");
            Connection conn = DatabaseUtil.getConnection();
            out.println("<p style='color: green;'>✓ Database connection successful!</p>");

            // Test database metadata
            DatabaseMetaData metaData = conn.getMetaData();
            out.println("<p><strong>Database:</strong> " + metaData.getDatabaseProductName() + " " + metaData.getDatabaseProductVersion() + "</p>");
            out.println("<p><strong>Driver:</strong> " + metaData.getDriverName() + " " + metaData.getDriverVersion() + "</p>");

            // Test if tables exist
            out.println("<h2>Checking Tables...</h2>");
            ResultSet tables = metaData.getTables("elp_db", null, "%", new String[]{"TABLE"});

            boolean usersTableExists = false;
            boolean branchesTableExists = false;
            boolean coursesTableExists = false;

            while (tables.next()) {
                String tableName = tables.getString("TABLE_NAME");
                out.println("<p>✓ Table found: " + tableName + "</p>");

                if ("users".equals(tableName)) {
					usersTableExists = true;
				}
                if ("branches".equals(tableName)) {
					branchesTableExists = true;
				}
                if ("courses".equals(tableName)) {
					coursesTableExists = true;
				}
            }

            if (!usersTableExists || !branchesTableExists || !coursesTableExists) {
                out.println("<h2>Initializing Database...</h2>");
                DatabaseUtil.initializeDatabase();
                out.println("<p style='color: green;'>✓ Database initialized!</p>");
            }

            conn.close();
            out.println("<p style='color: green;'>✓ Test completed successfully!</p>");

        } catch (SQLException e) {
            out.println("<p style='color: red;'>✗ Database error: " + e.getMessage() + "</p>");
            out.println("<p><strong>SQL State:</strong> " + e.getSQLState() + "</p>");
            out.println("<p><strong>Error Code:</strong> " + e.getErrorCode() + "</p>");
            e.printStackTrace();
        } catch (Exception e) {
            out.println("<p style='color: red;'>✗ General error: " + e.getMessage() + "</p>");
            e.printStackTrace();
        }

        out.println("<br><a href='/elp'>Back to Home</a>");
        out.println("</body></html>");
    }
}
