package com.example.carly.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * Journalise une ligne par requete HTTP : methode, chemin, statut, duree.
 * Ne journalise ni la query string, ni le corps, ni les en-tetes (donnees personnelles, tokens).
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);
    private static final long SLOW_REQUEST_MS = 2000;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String requestId = UUID.randomUUID().toString().substring(0, 8);
        response.setHeader("X-Request-Id", requestId);
        long start = System.nanoTime();

        try {
            filterChain.doFilter(request, response);
        } finally {
            long durationMs = (System.nanoTime() - start) / 1_000_000;
            int status = response.getStatus();
            String method = request.getMethod();
            String path = request.getRequestURI();

            if (status >= 500) {
                log.error("{} {} -> {} ({} ms) [{}]", method, path, status, durationMs, requestId);
            } else if (status >= 400 || durationMs > SLOW_REQUEST_MS) {
                log.warn("{} {} -> {} ({} ms) [{}]", method, path, status, durationMs, requestId);
            } else {
                log.info("{} {} -> {} ({} ms) [{}]", method, path, status, durationMs, requestId);
            }
        }
    }
}
