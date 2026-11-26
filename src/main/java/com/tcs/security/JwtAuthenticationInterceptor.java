package com.tcs.security;

import com.tcs.exception.exception.ForbiddenException;
import com.tcs.exception.exception.UnauthorizedException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;

@Component
public class JwtAuthenticationInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    public JwtAuthenticationInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // Skip preflight OPTIONS requests
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            if (jwtUtil.validateToken(token)) {
                Long id = jwtUtil.extractId(token);
                String email = jwtUtil.extractEmail(token);
                String role = jwtUtil.extractRole(token);
                CurrentUser.set(id, email, role);
            }
        }

        if (handler instanceof HandlerMethod) {
            HandlerMethod handlerMethod = (HandlerMethod) handler;
            RequireRoles annotation = handlerMethod.getMethodAnnotation(RequireRoles.class);
            if (annotation == null) {
                annotation = handlerMethod.getBeanType().getAnnotation(RequireRoles.class);
            }

            if (annotation != null) {
                String currentRole = CurrentUser.getRole();
                if (currentRole == null) {
                    throw new UnauthorizedException("Authentication token is required to access this resource");
                }
                boolean allowed = Arrays.asList(annotation.value()).contains(currentRole);
                if (!allowed) {
                    throw new ForbiddenException("Access denied: role '" + currentRole + "' does not have permission");
                }
            }
        }

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        CurrentUser.clear();
    }
}
