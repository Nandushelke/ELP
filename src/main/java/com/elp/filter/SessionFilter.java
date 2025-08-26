package com.elp.filter;

import java.io.IOException;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class SessionFilter implements Filter {

  private static final long SESSION_TIMEOUT = 1800; // seconds
  private static final String[] PROTECTED_PATHS = { "/profile", "/update-profile", "/refresh-session" };

  @Override
  public void init(FilterConfig filterConfig) throws ServletException { }

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {
    HttpServletRequest httpRequest = (HttpServletRequest) request;
    HttpServletResponse httpResponse = (HttpServletResponse) response;

    setSecurityHeaders(httpResponse);

    String pathInfo = httpRequest.getPathInfo(); // for /auth/* servlet, pathInfo will be "/profile", etc.
    if (isProtectedPath(pathInfo)) {
      if (!validateSession(httpRequest, httpResponse)) {
        return;
      }
    }
    chain.doFilter(request, response);
  }

  @Override
  public void destroy() { }

  private void setSecurityHeaders(HttpServletResponse response) {
    response.setHeader("X-Content-Type-Options", "nosniff");
    response.setHeader("X-Frame-Options", "DENY");
    response.setHeader("X-XSS-Protection", "1; mode=block");
    response.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
    response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
    response.setHeader("Pragma", "no-cache");
    response.setHeader("Expires", "0");
  }

  private boolean isProtectedPath(String pathInfo) {
    if (pathInfo == null) return false;
    for (String p : PROTECTED_PATHS) {
      if (pathInfo.equals(p)) return true;
    }
    return false;
  }

  private boolean validateSession(HttpServletRequest request, HttpServletResponse response) throws IOException {
    HttpSession session = request.getSession(false);
    if (session == null) {
      sendUnauthorizedResponse(response, "No session found");
      return false;
    }
    if (session.getAttribute("userId") == null) {
      sendUnauthorizedResponse(response, "User not authenticated");
      return false;
    }
    Long lastActivity = (Long) session.getAttribute("lastActivity");
    if (lastActivity == null) {
      sendUnauthorizedResponse(response, "Invalid session state");
      return false;
    }
    long now = System.currentTimeMillis();
    long timeoutMs = SESSION_TIMEOUT * 1000L;
    if (now - lastActivity > timeoutMs) {
      session.invalidate();
      sendUnauthorizedResponse(response, "Session expired");
      return false;
    }
    session.setAttribute("lastActivity", now);
    return true;
  }

  private void sendUnauthorizedResponse(HttpServletResponse response, String message) throws IOException {
    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
    response.setContentType("application/json");
    response.setCharacterEncoding("UTF-8");
    response.getWriter().write("{\"error\":\"Unauthorized\",\"message\":\"" + message + "\",\"code\":401}");
  }
}
