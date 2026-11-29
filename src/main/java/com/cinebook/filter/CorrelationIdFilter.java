
package com.cinebook.filter;

import com.cinebook.config.Constants;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;

@Component
public class CorrelationIdFilter extends OncePerRequestFilter {

    private static final Pattern VALID_ID =
            Pattern.compile("^[a-zA-Z0-9._-]{1,64}$");

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String correlationId =
                request.getHeader(Constants.Headers.CORRELATION_ID);

        if (correlationId == null ||
                !VALID_ID.matcher(correlationId).matches()) {

            correlationId = UUID.randomUUID().toString();
        }

        try {
            // Add correlation ID to logging context
            MDC.put(Constants.MDC.CORRELATION_ID, correlationId);

            // Return correlation ID to client
            response.setHeader(
                    Constants.Headers.CORRELATION_ID,
                    correlationId
            );

            filterChain.doFilter(request, response);

        } finally {
            // Clean MDC after request completion
            MDC.remove(Constants.MDC.CORRELATION_ID);
        }
    }
}
