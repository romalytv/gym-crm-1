package com.gym.crm.rest;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.web.filter.OncePerRequestFilter;

@Slf4j
public class TransactionLoggingFilter extends OncePerRequestFilter {

    public static final String TRANSACTION_ID_HEADER = "X-Transaction-Id";
    private static final String TRANSACTION_ID_MDC_KEY = "transactionId";

    @Override
    protected void doFilterInternal(
            final HttpServletRequest request,
            final HttpServletResponse response,
            final FilterChain filterChain) throws ServletException, IOException {
        final var transactionId = transactionId(request.getHeader(TRANSACTION_ID_HEADER));
        MDC.put(TRANSACTION_ID_MDC_KEY, transactionId);
        response.setHeader(TRANSACTION_ID_HEADER, transactionId);
        try {
            log.info("REST request started method={} path={}", request.getMethod(), request.getRequestURI());
            filterChain.doFilter(request, response);
        } finally {
            final var status = response.getStatus();
            log.info(
                    "REST request completed method={} path={} status={} responseMessage={}",
                    request.getMethod(),
                    request.getRequestURI(),
                    status,
                    status < HttpServletResponse.SC_BAD_REQUEST ? "OK" : "Request failed");
            MDC.remove(TRANSACTION_ID_MDC_KEY);
        }
    }

    private static String transactionId(final String providedId) {
        if (providedId != null) {
            try {
                return UUID.fromString(providedId).toString();
            } catch (final IllegalArgumentException ignored) {
                log.warn("Ignoring malformed transaction ID header");
            }
        }
        return UUID.randomUUID().toString();
    }
}
