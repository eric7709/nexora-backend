package com.app.production.live;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** After any successful write, signal open browsers. New endpoints are covered automatically. */
@Component
@RequiredArgsConstructor
public class ChangeBroadcastFilter extends OncePerRequestFilter {
    private static final Set<String> WRITES = Set.of("POST", "PUT", "PATCH", "DELETE");
    private final LiveEvents events;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        chain.doFilter(request, response);
        String path = request.getRequestURI();
        // Signing in and marking your own notifications read change nothing for other people.
        if (WRITES.contains(request.getMethod()) && response.getStatus() < 300
                && !path.contains("/api/auth/") && !path.contains("/api/notifications")) {
            events.changed();
        }
    }
}
