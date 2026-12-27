package com.sujanthan.notesbuddy.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// Simple in-memory limit: slows brute-force logins and chat abuse.
// For many servers this would move to Redis; one server is fine here.
@Component
public class RateLimitFilter extends OncePerRequestFilter {
    private record Window(long start, int count) {}
    private final Map<String, Window> windows = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String path = request.getRequestURI();
        int limit = path.startsWith("/api/auth/") ? 10
                : path.equals("/api/chat/ask") ? 30 : 0;
        if (limit > 0 && "POST".equals(request.getMethod())) {
            String key = request.getRemoteAddr() + path;
            long now = System.currentTimeMillis();
            Window w = windows.compute(key, (k, old) ->
                    (old == null || now - old.start() > 60_000)
                            ? new Window(now, 1) : new Window(old.start(), old.count() + 1));
            if (w.count() > limit) {
                response.setStatus(429);
                response.setContentType("application/json");
                response.getWriter().write("{\"error\":\"Too many requests. Wait a minute and try again.\"}");
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
