package com.hms.projectSpringBoot.security;

import com.hms.projectSpringBoot.security.service.JwtService;
import com.hms.projectSpringBoot.security.service.UserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.ApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Resolves JWT from Authorization Bearer header (API clients) or HttpOnly cookie (SPA).
 */
@Component
public class JwtFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final JwtCookieService jwtCookieService;
    private final ApplicationContext applicationContext;

    public JwtFilter(JwtService jwtService,
                     JwtCookieService jwtCookieService,
                     ApplicationContext applicationContext) {
        this.jwtService = jwtService;
        this.jwtCookieService = jwtCookieService;
        this.applicationContext = applicationContext;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        String jwt = resolveAccessToken(request);
        if (jwt == null || jwt.isBlank()) {
            filterChain.doFilter(request, response);
            return;
        }

        // Strip accidental surrounding quotes
        if (jwt.startsWith("\"") && jwt.endsWith("\"") && jwt.length() > 1) {
            jwt = jwt.substring(1, jwt.length() - 1);
        }

        try {
            String username = jwtService.extractUsername(jwt);

            if (!jwtService.isAccessToken(jwt)) {
                writeUnauthorized(response, "Refresh token cannot be used as access token");
                return;
            }

            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = applicationContext.getBean(UserService.class)
                        .loadUserByUsername(username);

                if (jwtService.validateAccessToken(jwt, userDetails)) {
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails, null, userDetails.getAuthorities());
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                } else {
                    writeUnauthorized(response, "Invalid or expired token. Please login again.");
                    return;
                }
            }
        } catch (Exception e) {
            writeUnauthorized(response, "Invalid or expired token. Please login again.");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private String resolveAccessToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7).trim();
        }
        return jwtCookieService.extractAccessToken(request);
    }

    private void writeUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write("{\"successful\":false,\"message\":\"" + message + "\"}");
    }
}
