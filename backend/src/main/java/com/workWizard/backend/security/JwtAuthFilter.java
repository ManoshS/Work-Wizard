package com.workWizard.backend.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.workWizard.backend.ai.AgentContext;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtService jwt;
    private final AppUserDetailsService userDetails;

    public JwtAuthFilter(JwtService jwt, AppUserDetailsService userDetails) {
        this.jwt = jwt;
        this.userDetails = userDetails;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req,
                                    HttpServletResponse res,
                                    FilterChain chain)
            throws ServletException, IOException {
        String header = req.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                String username = jwt.validateAndGetSubject(header.substring(7));
                UserDetails ud = userDetails.loadUserByUsername(username);
                if (ud.isEnabled()) {
                    var auth = new UsernamePasswordAuthenticationToken(
                            ud, null, ud.getAuthorities());
                    auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(req));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                    // Expose the acting User to MCP tool callbacks (see AgentContext).
                    if (ud instanceof AppUserDetails aud) AgentContext.set(aud.user());
                }
            } catch (JwtException | UsernameNotFoundException ignored) {
                // invalid token → leave unauthenticated; security chain returns 401/403
            }
        }
        try {
            chain.doFilter(req, res);
        } finally {
            AgentContext.clear();
        }
    }
}
