package com.myspot.backend.security;

import com.myspot.backend.services.CustomUserDetailsService;
import com.myspot.backend.security.JwtTokenProvider;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
@Slf4j
@Component
public
class JwtAuthenticationEntryPoint implements org.springframework.security.web.AuthenticationEntryPoint {
    
    @Override
    public void commence(HttpServletRequest httpServletRequest,
                        HttpServletResponse httpServletResponse,
                        org.springframework.security.core.AuthenticationException e) throws IOException, ServletException {
        
        log.error("Responding with unauthorized error. Message - {}", e.getMessage());
        
        httpServletResponse.setContentType("application/json");
        httpServletResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        
        String jsonPayload = """
            {
              "success": false,
              "message": "Authentication required",
              "error": "You must be authenticated to access this resource",
              "errorCode": "AUTHENTICATION_REQUIRED",
              "timestamp": "%s"
            }
            """.formatted(java.time.LocalDateTime.now());
        
        httpServletResponse.getWriter().write(jsonPayload);
    }
}