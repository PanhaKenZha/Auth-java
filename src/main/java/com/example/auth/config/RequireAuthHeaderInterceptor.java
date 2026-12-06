package com.example.auth.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

/**
 * Rejects API POST requests that lack the header {@code X-Auth-Request: 1}.
 * Other websites cannot add a custom header to a cross-site request without the
 * server's permission, so this blocks cross-site request forgery (CSRF).
 */
public class RequireAuthHeaderInterceptor implements HandlerInterceptor {

    static final String HEADER = "X-Auth-Request";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        if (!"POST".equals(request.getMethod()) || "1".equals(request.getHeader(HEADER))) {
            return true;
        }
        response.setStatus(HttpStatus.FORBIDDEN.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"message\":\"Missing request header.\"}");
        return false;
    }
}
