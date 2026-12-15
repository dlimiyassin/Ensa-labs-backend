package com.ensa.labs.zBase.security.filter;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.ensa.labs.zBase.security.utils.JWTHelper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

import static com.ensa.labs.zBase.security.constant.JWTUtil.*;

/**
 * Reads the Bearer access token (if any) and populates the security context.
 * An invalid or expired token never blocks the request by itself: the request simply
 * continues anonymously, so public endpoints keep working and protected endpoints
 * answer 401 through the configured authentication entry point.
 */
public class JWTAuthorizationFilter extends OncePerRequestFilter {

    private final JWTHelper jwtHelper;

    public JWTAuthorizationFilter(JWTHelper jwtHelper) {
        this.jwtHelper = jwtHelper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String accessToken = jwtHelper.extractTokenFromHeaderIfExists(request.getHeader(AUTH_HEADER));
        if (accessToken != null) {
            try {
                DecodedJWT decodedJWT = jwtHelper.verify(accessToken, ACCESS_TOKEN_TYPE);
                if (Boolean.TRUE.equals(decodedJWT.getClaim(PASSWORD_CHANGE_CLAIM).asBoolean())
                        && !allowedBeforePasswordChange(request)) {
                    refusePasswordChangeRequired(response);
                    return;
                }
                String username = decodedJWT.getSubject();
                List<String> roles = decodedJWT.getClaim(ROLES_CLAIM).asList(String.class);
                List<SimpleGrantedAuthority> authorities = roles == null ? List.of()
                        : roles.stream().map(SimpleGrantedAuthority::new).toList();
                SecurityContextHolder.getContext().setAuthentication(
                        new UsernamePasswordAuthenticationToken(username, null, authorities));
            } catch (JWTVerificationException e) {
                logger.debug("JWT verification failed: " + e.getMessage());
                SecurityContextHolder.clearContext();
            }
        }
        filterChain.doFilter(request, response);
    }

    /**
     * What a user who must replace the password may still call with that token: the account summary,
     * the password change itself, and the login / refresh endpoints.
     */
    private static boolean allowedBeforePasswordChange(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        String method = request.getMethod();
        return path.startsWith("/api/auth/")
                || ("GET".equals(method) && path.equals("/api/account/me"))
                || ("PUT".equals(method) && path.equals("/api/account/password"))
                || "OPTIONS".equals(method);
    }

    private static void refusePasswordChangeRequired(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"code\":\"" + PASSWORD_CHANGE_REQUIRED + "\","
                + "\"message\":\"Vous devez choisir un nouveau mot de passe avant de continuer.\"}");
    }
}
