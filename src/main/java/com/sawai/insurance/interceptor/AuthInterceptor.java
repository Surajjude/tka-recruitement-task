package com.sawai.insurance.interceptor;

import com.sawai.insurance.entity.User;
import com.sawai.insurance.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.util.Optional;

/**
 * Custom middleware interceptor that validates the X-Auth-Token header
 * against the users table in the database. No hardcoded route bypassing.
 *
 * - Missing/invalid token → 401 Unauthorized
 * - AGENT attempting DELETE → 403 Forbidden
 * - Valid token with proper role → request proceeds
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Autowired
    private UserService userService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {

        // Allow preflight CORS requests
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // Extract the X-Auth-Token header
        String token = request.getHeader("X-Auth-Token");

        // Validate token against the database
        Optional<User> optionalUser = userService.validateToken(token);

        if (optionalUser.isEmpty()) {
            // Token is missing or invalid → 401 Unauthorized
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write(
                    "{\"status\":401,\"error\":\"Unauthorized\",\"message\":\"Invalid or missing X-Auth-Token\"}"
            );
            return false;
        }

        User user = optionalUser.get();

        // Check if AGENT is attempting a DELETE operation
        if ("DELETE".equalsIgnoreCase(request.getMethod()) && "AGENT".equalsIgnoreCase(user.getRole())) {
            // AGENT cannot perform DELETE → 403 Forbidden
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json");
            response.getWriter().write(
                    "{\"status\":403,\"error\":\"Forbidden\",\"message\":\"AGENT role is not authorized to perform DELETE operations\"}"
            );
            return false;
        }

        // Store user info in request attributes for downstream controllers
        request.setAttribute("authenticatedUser", user);
        request.setAttribute("userRole", user.getRole());

        return true;
    }
}
