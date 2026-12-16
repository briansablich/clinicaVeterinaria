package com.clinicaveterinaria.clinicaveterinaria.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Limitador simple de pedidos por IP (ventana fija de un minuto), para que la demo pública
 * no consuma recursos de más. Se desactiva con app.demo.rate-limit-per-minute=0.
 */
@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private final int limit;
    private final Map<String, AtomicInteger> counters = new ConcurrentHashMap<>();
    private volatile long currentWindow = 0;

    public RateLimitFilter(DemoProperties demo) {
        this.limit = demo.rateLimitPerMinute();
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return limit <= 0
                || !path.startsWith("/api/")
                || path.equals("/api/health")
                || HttpMethod.OPTIONS.matches(request.getMethod());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        long window = System.currentTimeMillis() / 60_000;
        if (window != currentWindow) {
            synchronized (this) {
                if (window != currentWindow) {
                    counters.clear();
                    currentWindow = window;
                }
            }
        }
        int count = counters.computeIfAbsent(clientIp(request), k -> new AtomicInteger()).incrementAndGet();
        if (count > limit) {
            response.setStatus(429);
            response.setHeader("Retry-After", "60");
            response.setContentType("application/problem+json;charset=UTF-8");
            response.getWriter().write("{\"title\":\"Demasiados pedidos\",\"status\":429,"
                    + "\"detail\":\"Llegaste al límite de la demo. Probá de nuevo en un minuto.\"}");
            return;
        }
        chain.doFilter(request, response);
    }

    private static String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
